import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.zip.DeflaterOutputStream;

// The world and entity registry are accessed only on the tick thread.
public final class Server {
    static final int LIMIT=8, RADIUS=5;
    static final List<Peer> online=new ArrayList<>();
    static final Queue<Peer> incoming=new ConcurrentLinkedQueue<>();
    static final Semaphore slots=new Semaphore(LIMIT+4);
    static final List<Tile> tiles=new ArrayList<>();
    static final Map<Integer,wd> mobs=new HashMap<>();
    static final Set<Integer> infected=new HashSet<>();
    static Arena world;
    static java.util.function.Function<File,Arena> loadWorld=Arena::new;
    static ps spawnPoint=new ps(0,64,0);
    static void prepareMap()throws IOException{
        ps origin=world.u();
        int cx=origin.a>>4,cz=origin.c>>4;
        for(int x=-RADIUS;x<=RADIUS;x++)for(int z=-RADIUS;z<=RADIUS;z++)
            world.c(cx+x,cz+z);
        // Keep the original spawn column when safe, otherwise find the nearest dry surface.
        search:for(int r=0;r<=24;r++)for(int dx=-r;dx<=r;dx++)for(int dz=-r;dz<=r;dz++){
            if(Math.max(Math.abs(dx),Math.abs(dz))!=r)continue;
            int x=origin.a+dx,z=origin.c+dz,y=127;
            while(y>0&&world.a(x,y,z)==0)y--;
            int id=world.a(x,y,z);
            if(y<125&&id!=18&&id!=81&&id!=51&&world.g(x,y,z)){
                spawnPoint=new ps(x,y+1,z);
                break search;
            }
        }
        if(spawnPoint==null)throw new IOException("No safe spawn");
        world.a(spawnPoint);
        cx=spawnPoint.a>>4;cz=spawnPoint.c>>4;
        for(int x=-RADIUS;x<=RADIUS+1;x++)for(int z=-RADIUS;z<=RADIUS+1;z++)
            world.c(cx+x,cz+z);
        for(int x=-RADIUS;x<=RADIUS;x++)for(int z=-RADIUS;z<=RADIUS;z++)
            tiles.add(new Tile(cx+x,cz+z));
        world.a(true,null);
        System.out.println("Seed "+world.s()+" | spawn "+spawnPoint.a+" "+spawnPoint.b+" "+spawnPoint.c);
    }
    static int tick;
    static volatile boolean running=true;

    static Packet230ModLoader custom(int type){
        Packet230ModLoader packet=new Packet230ModLoader();
        packet.modId="mod_SCPNet SCPNet 0.18".hashCode();
        packet.packetType=type;
        return packet;
    }
    static byte[] encode(vl packet){
        ByteArrayOutputStream bytes=new ByteArrayOutputStream();
        vl.a(packet,new DataOutputStream(bytes));
        return bytes.toByteArray();
    }
    static void sendAll(vl packet,Peer except){
        byte[] bytes=encode(packet);
        for(Peer peer:online)if(peer.auth.active()&&peer!=except)peer.offer(bytes);
    }
    static void chat(String msg){
        System.out.println(msg);
        sendAll(new yc(msg),null);
    }
    static zu remove(int id){zu packet=new zu();packet.a=id;return packet;}
    static ut spawn(wd mob){
        ut packet=new ut(mob);
        if(mob instanceof SCPMobs.Creature)packet.b=(byte)(-1-((SCPMobs.Creature)mob).type.ordinal());
        return packet;
    }
    static vl virus(wd mob,boolean present){
        if(!present){
            ww clear=new ww();clear.a=mob.f;clear.b=(byte)SCPExtras.clockwork.H;
            return clear;
        }
        // Packet 41 only carries a signed short. Refresh long effects before expiry.
        qx effect=new qx();effect.a=mob.f;effect.b=(byte)SCPExtras.clockwork.H;
        effect.d=(short)Math.min(Short.MAX_VALUE,mob.b(SCPExtras.clockwork).b());
        return effect;
    }
    static class Tile {
        final vy chunk;
        byte[] data;
        final byte[] blocks=new byte[32768],meta=new byte[16384];
        Tile(int x,int z)throws IOException{
            chunk=world.c(x,z);
            refresh();
        }
        // Packet 51 stores blocks, metadata, block light and sky light in that order.
        void refresh()throws IOException{
            if(data!=null&&Arrays.equals(chunk.b,blocks)&&Arrays.equals(chunk.g.a,meta))return;
            System.arraycopy(chunk.b,0,blocks,0,blocks.length);
            System.arraycopy(chunk.g.a,0,meta,0,meta.length);
            ByteArrayOutputStream compressed=new ByteArrayOutputStream();
            try(DeflaterOutputStream out=new DeflaterOutputStream(compressed)){
                out.write(blocks);out.write(meta);out.write(chunk.i.a);out.write(chunk.h.a);
            }
            ByteArrayOutputStream bytes=new ByteArrayOutputStream();
            DataOutputStream out=new DataOutputStream(bytes);
            out.writeByte(51);out.writeInt(chunk.l*16);out.writeShort(0);out.writeInt(chunk.m*16);
            out.writeByte(15);out.writeByte(127);out.writeByte(15);
            out.writeInt(compressed.size());compressed.writeTo(out);
            boolean changed=data!=null;
            data=bytes.toByteArray();
            if(changed)for(Peer peer:online)if(peer.auth.active())peer.offer(data);
        }
        void load(Peer peer){
            zx start=new zx();start.a=chunk.l;start.b=chunk.m;start.c=true;
            peer.send(start);peer.offer(data);
        }
    }

    static class Player extends sz {
        final Peer peer;
        Player(Peer peer,String name){
            super(world);
            this.peer=peer;aD=name;H=0;aW.a=aW.c=aW.d=true;
            c(spawnPoint.a+.5,spawnPoint.b,spawnPoint.c+.5,0,0);
        }
        public void s(){}
        public float B(){return 1.62f;} // Network coordinates are measured from the feet.
        int sentHealth=-1,sentFood=-1;
        qx effectPacket(ade active){
            qx packet=new qx();packet.a=f;packet.b=(byte)active.a();packet.c=(byte)active.c();
            packet.d=(short)Math.min(32767,active.b());return packet;
        }
        protected void b(ade active){sendAll(effectPacket(active),null);}
        protected void c(ade active){sendAll(effectPacket(active),null);}
        protected void d(ade expired){removeEffect(expired.a());}
        void removeEffect(int id){ww packet=new ww();packet.a=f;packet.b=(byte)id;sendAll(packet,null);}
        public void f(int id){if(bR.containsKey(id))removeEffect(id);super.f(id);}
        @SuppressWarnings("unchecked")
        void updatePlayer(){
            if(aa>0)aa--;
            for(int n=0;n<9;n++){
                ul stack=as.a[n];
                if(stack!=null&&stack.c==8609&&stack.i()>0){
                    stack.a().a(stack,k,this,n,n==as.c);
                    if(stack.i()%20==0)peer.syncBar();
                }
            }
            aD();
            if(!aW.d)at().a(this);
            if(bz<=0){
                peer.flan.leave();peer.carry.detach();peer.seat=null;
                bz=20;aa=60;X=0;at().a(20);at().b(5f);
                for(Object id:new ArrayList<Object>(bR.keySet()))f((Integer)id);
                c(spawnPoint.a+.5,spawnPoint.b,spawnPoint.c+.5,0,0);peer.teleport();b("Возрождение в центре арены");
            }
            if(sentHealth!=bz||sentFood!=at().a()){
                cs health=new cs();health.a=sentHealth=bz;health.b=sentFood=at().a();health.c=at().d();
                peer.send(health);
            }
        }
        public void b(String message){peer.send(new yc(message));}
    }

    static class Peer {
        final Socket socket;
        final BlockingQueue<vl> input=new ArrayBlockingQueue<>(256);
        final BlockingQueue<byte[]> output=new ArrayBlockingQueue<>(768);
        final Industrial.Window machine=new Industrial.Window(this);
        final OldmineAuth auth=new OldmineAuth(this);
        final FlanNetwork flan=new FlanNetwork(this);
        final OldmineCarry carry=new OldmineCarry(this);
        Player player;
        ps seat;
        boolean closing,networkRequested;
        void kick(String reason){
            if(closing)return;
            closing=true;
            send(new adw(reason));
        }
        boolean ready,hello,legacy;
        int last=tick,action=-100;
        Peer(Socket socket){this.socket=socket;}
        void close(){try{socket.close();}catch(IOException ignored){}}
        void offer(byte[] bytes){if(!output.offer(bytes))close();}
        void send(vl packet){
            // Older clients still use the 0.17 ModLoaderMP routing ID.
            if(legacy&&packet instanceof Packet230ModLoader){
                Packet230ModLoader custom=(Packet230ModLoader)packet;
                int id=custom.modId;
                try{custom.modId="mod_SCPNet SCPNet 0.17".hashCode();offer(encode(custom));}
                finally{custom.modId=id;}
            }else offer(encode(packet));
        }
        void start(){
            new Thread(()->{
                try{
                    OutputStream out=new BufferedOutputStream(socket.getOutputStream());
                    while(!socket.isClosed()){
                        byte[] bytes=output.poll(1,TimeUnit.SECONDS);
                        if(bytes==null)continue;
                        out.write(bytes);
                        if(output.isEmpty()||bytes[0]==-1)out.flush();
                        if(bytes[0]==-1)break;
                    }
                }catch(Exception ignored){}finally{close();}
            },"SCP-write").start();
            new Thread(()->{
                try{
                    DataInputStream in=new DataInputStream(new BufferedInputStream(socket.getInputStream()));
                    while(!socket.isClosed()){
                        vl packet=vl.a(in,true);
                        if(packet==null)break;
                        // Initial IC2 tile requests can arrive in bursts for a whole factory.
                        // State already follows each chunk, including for late joiners.
                        if(packet instanceof Packet230ModLoader&&((Packet230ModLoader)packet).packetType==0)continue;
                        if(!input.offer(packet))break;
                    }
                }catch(Exception ignored){}finally{close();}
            },"SCP-read").start();
        }
        void teleport(){
            send(new cu(player.o,player.p+1.62F,player.p,player.q,player.u,player.v,false));
        }
        void login(xh login){
            if(!hello||login.a!=17){kick("Use Minecraft Beta 1.8.1");return;}
            int count=0;
            for(Peer other:online)if(other.auth.name!=null)count++;
            if(count>=LIMIT){kick("Server full");return;}
            auth.begin(login.b);
        }
        void welcome(){
            player=new Player(this,auth.name);
            xh result=new xh("",player.f);
            result.c=world.s();result.d=auth.active()?1:0;result.f=2;result.g=(byte)128;result.h=LIMIT;
            send(result);
            zi pos=new zi();pos.a=spawnPoint.a;pos.b=spawnPoint.b;pos.c=spawnPoint.c;send(pos);
            if(!auth.active()){
                for(Tile tile:tiles)if(tile.chunk.l==(spawnPoint.a>>4)&&tile.chunk.m==(spawnPoint.c>>4))tile.load(this);
                teleport();
            }
        }
        @SuppressWarnings("unchecked")
        void enter(String notice){
            world.i.add(player);
            qc mode=new qc();mode.b=3;mode.c=1;send(mode);
            for(Tile tile:tiles)tile.load(this);
            teleport();
            for(Peer peer:online)if(peer!=this&&peer.auth.active()){
                send(new gt(peer.player));
                for(Object effect:peer.player.bR.values())send(peer.player.effectPacket((ade)effect));
            }
            for(Peer peer:online)if(peer.auth.active()&&peer.carry.carrier!=null)
                send(peer.carry.mount(peer.carry.carrier.peer.player.f));
            sendAll(new gt(player),this);
            chat("+ "+auth.name);
            player.b(notice);
            player.b("SCPBeta 0.18 | /help | /doc 173 | /spawn");
            if(networkRequested)enableNetwork();
        }
        void enableNetwork(){
            if(ready)return;
            ready=true;flan.enable();
            for(Tile chunk:tiles)Industrial.state(chunk,this,true);
            for(wd mob:mobs.values()){
                send(spawn(mob));
                if(mob.a(SCPExtras.clockwork))send(virus(mob,true));
            }
        }
        void receiveChat(String text){
            if(auth.command(text))return;
            text=text.trim();
            if(text.equals("/scpnet018")||text.equals("/scpnet017")){
                legacy=text.equals("/scpnet017");networkRequested=true;
                if(auth.active())enableNetwork();
                return;
            }
            if(text.equals("/flan04")){flan.requested=true;flan.enable();return;}
            if(!auth.active()){player.b("Сначала войдите через /pass <пароль>");return;}
            if(text.startsWith("/fb ")){flan.command(text);return;}
            message(text);
        }
        void syncBar(){
            for(int i=0;i<9;i++){
                ei slot=new ei();slot.a=0;slot.b=36+i;slot.c=player.as.a[i];send(slot);
            }
        }
        int menu,mx,my,mz;
        void select(int option){
            if(menu==1025){
                menu=0;
                if(option<SCPExtras.illnesses.length&&player.aj()!=null&&player.aj().c==8602){
                    new SCPExtras(player,1025,null).illness(option);
                    player.b("SCP-1025: "+SCPExtras.illnesses[option]);
                }
                return;
            }
            if(!near(mx,my,mz)||world.a(mx,my,mz)!=menu)return;
            if(menu==192&&option<5){
                world.f(mx,my,mz,option);
                player.b("914 "+mod_SCPBeta.modes[option]);
            }else if(menu==225&&option<Coffee.names.length){
                new Coffee(world,mx,my,mz).brew(player,option);
                syncBar();
            }
            menu=0;
        }
        void message(String text){
            String[] args=SCPCommands.parse(text);
            if(SCPCommands.recognized(args)){
                boolean creative=player.aW.d;
                SCPCommands.run(null,player,text);
                if(creative!=player.aW.d){
                    qc packet=new qc();packet.b=3;packet.c=player.aW.d?1:0;send(packet);
                }
                if(args[0].equals("time")){th packet=new th();packet.a=world.t();sendAll(packet,null);}
                return;
            }
            if(text.matches("/select [0-9]{1,2}")){select(Integer.parseInt(text.substring(8)));return;}

            if(text.equalsIgnoreCase("/throw")){carry.launch();return;}
            if(text.equals("/spawn")){flan.leave();carry.detach();seat=null;player.c(spawnPoint.a+.5,spawnPoint.b,spawnPoint.c+.5,0,0);teleport();return;}
            if(text.startsWith("/doc ")){
                for(int i=0;i<SCPRooms.plans.size();i++)if(SCPRooms.plans.get(i).code.equalsIgnoreCase(text.substring(5))){
                    player.as.a[player.as.c]=new ul(8400+i,1,0);syncBar();return;
                }
                player.b("Нет такой схемы. Пример /doc 173");return;
            }
            if(text.equals("/list")){
                for(Peer p:online)if(p.auth.active())player.b(p.player.aD);return;
            }
            if(text.startsWith("/")){player.b("/throw | /doc 173 | /spawn | /list | /gamemode 0/1 | /time set 0 | /effect clear");return;}
            chat("<"+player.aD+"> "+text);
        }
        boolean near(int x,int y,int z){
            double dx=x+.5-player.o,dy=y+.5-player.p-1.62,dz=z+.5-player.q;
            return y>0&&y<128&&Math.abs(x-spawnPoint.a)<=72&&Math.abs(z-spawnPoint.c)<=72&&dx*dx+dy*dy+dz*dz<64;
        }
        void block(int x,int y,int z){
            if(y<0||y>=128)return;
            lc change=new lc();change.a=x;change.b=y;change.c=z;
            change.d=world.a(x,y,z);change.e=world.e(x,y,z);send(change);
        }
        void open(int type,int x,int y,int z){
            if(!ready){player.b("Установите SCPNet.jar");return;}
            menu=type;mx=x;my=y;mz=z;
            Packet230ModLoader gui=custom(type);
            gui.dataInt=new int[]{x,y,z};send(gui);
        }
        void useAir(ul held){
            if(held==null)return;
            int id=held.c;
            sv item=held.a();
            if(item instanceof SCPItems.Note){held.a(world,player);return;}
            if(id==8602||id==8604){open(id==8602?1025:1000,0,0,0);return;}
            if(!(Industrial.item(id)||item instanceof Coffee.Cup||item instanceof SCPItems.Item||id==8660||id==8644))return;
            ul result=held.a(world,player);
            if(player.aW.d&&result==held&&held.a<=0)held.a=1;
            player.as.a[player.as.c]=result==null||result.a<=0?null:result;
            syncBar();
        }
        void place(dv use){
            int x=use.a,y=use.b,z=use.c,side=use.d;
            ul held=use.e;
            int item=held==null?0:held.c;
            if(held!=null&&(item<=0||item>=sv.f.length||sv.f[item]==null||held.a<1||held.a>64))return;
            if(side!=255&&(side<0||side>5||!near(x,y,z)))return;
            if(!Industrial.valid(held))return;
            if(item>=8800&&item<=9044){flan.use(use);return;}
            if(!player.aW.d&&player.aj()!=null&&player.aj().c>=8800&&player.aj().c<=9044)return;
            player.as.a[player.as.c]=held;
            if(side==255){useAir(held);return;}
            int target=world.a(x,y,z);
            int nx=x+(side==5?1:side==4?-1:0),ny=y+(side==1?1:side==0?-1:0),nz=z+(side==3?1:side==2?-1:0);
            try{
                if(item>=8400&&item<8400+SCPRooms.plans.size()){
                    if(tick-action<10||Math.abs(nx-spawnPoint.a)>48||Math.abs(nz-spawnPoint.c)>48||mobs.size()>=100){
                        player.b("Стройте ближе к центру. Лимит 100 существ.");return;
                    }
                    action=tick;
                    SCPRooms.Plan plan=SCPRooms.plans.get(item-8400);
                    if(side==0&&plan.blocks.isEmpty())ny=y-(int)Math.ceil(plan.spawns.get(0).kind.height);
                    double ox=player.o,oy=player.p,oz=player.q;
                    if(SCPRooms.place(plan,world,player,nx,ny,nz)&&!player.aW.d){
                        player.as.a(player.as.c,1);syncBar();
                    }
                    if(ox!=player.o||oy!=player.p||oz!=player.q)teleport();
                    return;
                }
                if(target==192&&held==null||target==225||target==213){
                    open(target,x,y,z);return;
                }
                if(target==220||target>=236&&target<=238){
                    if(!legacy&&ready&&carry.carrier==null&&carry.passenger==null&&!world.g(x,y+1,z)){
                        seat=seat==null?new ps(x,y,z):null;
                        open(236,x,y,z);
                    }
                    return;
                }
                if(target==lr.aZ.bA){
                    ck box=(ck)world.b(x,y,z);
                    if(box!=null&&box.a!=0){
                        int disc=box.a;
                        box.a=0;box.l();world.f(x,y,z,0);
                        world.f(1005,x,y,z,0);
                        SCPExtras.give(player,new ul(disc,1,0));syncBar();return;
                    }
                }
                if(target==210&&item==Anomalies.SERUM){
                    Anomalies.Purge job=Anomalies.cleaning.computeIfAbsent(world,k->new Anomalies.Purge());
                    job.erase(world,x,y,z);
                    return;
                }
                if(Industrial.item(item)&&held.a() instanceof forge.IUseItemFirst){
                    ul tool=player.aW.d?held.k():held;
                    if(((forge.IUseItemFirst)held.a()).onItemUseFirst(tool,player,world,x,y,z,side)){
                        if(held.a<=0)player.as.a[player.as.c]=null;
                        syncBar();return;
                    }
                }
                if(target==58&&ready){
                    machine.open(new uf(player.as,world,x,y,z),-1,x,y,z,null);return;
                }
                if(Industrial.block(target)&&lr.m[target].b(world,x,y,z,player)){syncBar();return;}
                if(target>=191&&target<=254&&lr.m[target].b(world,x,y,z,player)){
                    syncBar();return;
                }
                if(target==64||target==69||target==77||target==96||target==107){
                    lr.m[target].b(world,x,y,z,player);return;
                }
                boolean dna=item>=SCPExtras.DNA&&item<SCPExtras.DNA+6;
                if(dna&&mobs.size()>=100){player.b("Лимит 100 существ.");return;}
                if(held!=null&&ny>0&&ny<128&&(dna||Industrial.item(item)||held.a() instanceof qi||held.a() instanceof aau||
                        held.a() instanceof SCPItems.Poster||item==8603)){
                    ul stack=player.aW.d?held.k():held;
                    if(stack.a(player,world,x,y,z,side)&&!player.aW.d){
                        if(stack.a<=0)player.as.a[player.as.c]=null;
                        syncBar();
                    }
                }
            }finally{block(x,y,z);block(nx,ny,nz);}
        }
        void handle(vl packet){
            last=tick;
            if(packet instanceof adw){close();return;}
            if(player==null){
                if(packet instanceof qw)kick("SCPBeta 0.18\u00a7"+world.i.size()+"\u00a7"+LIMIT);
                else if(packet instanceof gy){hello=true;send(new gy("-"));}
                else if(packet instanceof xh)login((xh)packet);
                return;
            }
            if(packet instanceof yc){receiveChat(((yc)packet).a);return;}
            if(!auth.active()){
                if(packet instanceof ep&&((ep)packet).h){
                    ep move=(ep)packet;
                    if(Math.abs(move.a-player.o)>.001||Math.abs(move.c-player.q)>.001||
                            Math.abs(move.b-player.p)>.001)teleport();
                }
                return;
            }
            if(packet instanceof Packet230ModLoader){Industrial.event(this,(Packet230ModLoader)packet);return;}
            if(packet instanceof wl){if(((wl)packet).a==machine.serial)machine.close();return;}
            if(packet instanceof zd){machine.click((zd)packet);return;}
            if(machine.menu!=null&&(packet instanceof cd||packet instanceof dv||packet instanceof fi))return;
            if(packet instanceof aax){
                int action=((aax)packet).b;
                if(action==1||action==2){
                    carry.sneak(action==1);
                    if(action==1){seat=null;flan.leave();}
                }
                return;
            }
            if(packet instanceof ep){
                ep move=(ep)packet;
                if(move.i&&Float.isFinite(move.e)&&Float.isFinite(move.f)){player.u=move.e;player.v=move.f;}
                if(move.h&&carry.carrier==null&&player.j==null){
                    // Beta sends two -999 coordinates for mounted movement.
                    if(move.b==-999&&move.d==-999)return;
                    if(!(Math.abs(move.a-spawnPoint.a)<70&&Math.abs(move.c-spawnPoint.c)<70&&move.b>0&&move.b<160)){
                        teleport();return;
                    }
                    if(seat!=null&&(Math.abs(move.a-seat.a) > 1.5||Math.abs(move.c-seat.c)>1.5))seat=null;
                    player.c(move.a,move.b,move.c,player.u,player.v);
                    carry.follow();
                }
            }
            else if(packet instanceof tm){
                int slot=((tm)packet).a;if(slot>=0&&slot<9)player.as.c=slot;
            }else if(packet instanceof cd){
                cd edit=(cd)packet;
                if(edit.b>0&&!Industrial.valid(new ul(edit.b,edit.c,edit.d)))return;
                if(player.aW.d&&edit.a>=9&&edit.a<36&&(edit.b==-1||edit.b>0&&edit.b<sv.f.length&&sv.f[edit.b]!=null))
                    player.as.a[edit.a]=edit.b<0?null:new ul(edit.b,edit.c,edit.d);
                if(player.aW.d&&edit.a>=5&&edit.a<=8&&edit.b==-1){
                    player.as.b[8-edit.a]=null;return;
                }
                if(player.aW.d&&edit.a>=5&&edit.a<=8&&Industrial.item(edit.b)&&sv.f[edit.b] instanceof mt&&((mt)sv.f[edit.b]).b==edit.a-5){
                    player.as.b[8-edit.a]=new ul(edit.b,1,edit.d);return;
                }
                if(player.aW.d&&flan.enabled&&edit.a>=5&&edit.a<=8){
                    if(edit.b>=8942&&edit.b<=8979&&sv.f[edit.b] instanceof mod_FlanBeta.Suit
                            &&mod_FlanBeta.catalog.get(edit.b).number("Slot")==edit.a-5)
                        player.as.b[8-edit.a]=new ul(edit.b,1,0);
                }
                if(player.aW.d&&edit.a>=36&&edit.a<45&&(edit.b==-1||edit.b>0&&edit.b<sv.f.length&&sv.f[edit.b]!=null))
                    player.as.a[edit.a-36]=edit.b<0?null:new ul(edit.b,edit.c,edit.d);
            }else if(packet instanceof dv)place((dv)packet);
            else if(packet instanceof a){
                a hit=(a)packet;
                interact(hit);
            }
            else if(packet instanceof fi){
                fi dig=(fi)packet;
                if((dig.e==0&&player.aW.d||dig.e==2)&&near(dig.a,dig.b,dig.c)){
                    int x=dig.a,y=dig.b,z=dig.c;
                    lr old=lr.m[world.a(x,y,z)];
                    int meta=world.e(x,y,z);
                    ij tile=world.b(x,y,z);
                    if(tile instanceof ic2.common.IPersonalBlock&&!((ic2.common.IPersonalBlock)tile).canAccess(player)){
                        block(x,y,z);return;
                    }
                    ul tool=player.aj();
                    boolean harvest=old!=null&&!player.aW.d&&(Industrial.block(old.bA)||tool!=null&&Industrial.item(tool.c));
                    boolean drops=harvest&&player.b(old);
                    if(old!=null&&world.g(x,y,z,0)){
                        old.b(world,x,y,z,meta);
                        if(harvest&&tool!=null){
                            tool.a(old.bA,x,y,z,player);
                            if(tool.a<=0)player.as.a[player.as.c]=null;
                            syncBar();
                        }
                        if(drops)old.a(world,player,x,y,z,meta);
                    }
                    block(x,y,z);
                }
            }
        }
        void interact(a hit){
            if(flan.interact(hit))return;
            wd mob=mobs.get(hit.b);
            if(mob==null){if(hit.c==0)carry.pick(hit.b);return;}
            if(!mob.G()||mob.d(player)>=7)return;
            if(hit.c==1)mob.a(je.a(player),EffectRules.attack(6,player));
            else if(hit.c==0){
                ul stack=player.aj();
                if(stack!=null&&stack.c==8608&&stack.a>0&&SCPExtras.infect(mob)&&!player.aW.d){
                    player.as.a(player.as.c,1);syncBar();
                }
            }
        }
    }

    static void update()throws IOException{
        tick++;ax.b();rp.b();
        Peer next;
        while((next=incoming.poll())!=null)online.add(next);
        for(Iterator<Peer> it=online.iterator();it.hasNext();){
            Peer peer=it.next();
            if(peer.socket.isClosed()||tick-peer.last>1500){
                peer.machine.close();peer.close();it.remove();slots.release();
                peer.flan.leave();peer.carry.detach();
                if(peer.player!=null&&world.i.remove(peer.player)){
                    Industrial.leave(peer.player);
                    sendAll(remove(peer.player.f),null);
                    chat("- "+peer.player.aD);
                }
                continue;
            }
            peer.auth.poll(System.currentTimeMillis());
            if(!peer.auth.active()&&peer.player!=null&&tick%100==0)peer.send(new wh(tick));
            for(int n=0;!peer.closing&&n<40;n++){
                vl packet=peer.input.poll();if(packet==null)break;
                try{peer.handle(packet);}catch(Exception e){e.printStackTrace();peer.close();break;}
            }
        }
        if(!world.i.isEmpty()){
            for(Peer peer:online)if(peer.auth.active())peer.flan.update();
            world.c();world.l();
            mod_IC2.OnTickInGame(world.i,world);
            for(Peer peer:online)if(peer.auth.active()){peer.machine.tick();peer.player.updatePlayer();peer.carry.follow();}
            Anomalies.clean(world,(sz)world.i.get(0));
            if(tick%2==0){
                FlanNetwork.sync();
                for(Tile tile:tiles){byte[] before=tile.data;tile.refresh();Industrial.state(tile,null,before!=tile.data);}
                Set<Integer> gone=new HashSet<>(mobs.keySet());
                for(Object entity:world.g){
                    if(entity instanceof ee){Industrial.pickup((ee)entity);continue;}
                    if(!(entity instanceof wd))continue;
                    wd mob=(wd)entity;
                    if(!(mob instanceof SCPMobs.Creature)&&SCPExtras.skin(mob)==null)continue;
                    gone.remove(mob.f);
                    boolean fresh=mobs.put(mob.f,mob)==null;
                    vl packet=fresh?spawn(mob):new jr(mob);
                    boolean active=mob.a(SCPExtras.clockwork);
                    boolean changed=active?infected.add(mob.f):infected.remove(mob.f);
                    vl status=changed||active&&(fresh||tick%12000==0)?virus(mob,active):null;
                    for(Peer p:online)if(p.ready){
                        p.send(packet);
                        if(status!=null)p.send(status);
                    }
                }
                for(int id:gone){mobs.remove(id);infected.remove(id);sendAll(remove(id),null);}
                for(Peer p:online)if(p.auth.active()&&p.carry.carrier==null)sendAll(new jr(p.player),p);
            }
            if(tick%40==0){
                sendAll(new wh(tick),null);th time=new th();time.a=world.t();sendAll(time,null);
            }
        }
        if(tick%600==0)world.a(true,null);
    }

    public static void main(String[] args)throws Exception{
        String ip=args.length>0?args[0]:"127.0.0.1";
        int port=args.length>1?Integer.parseInt(args[1]):25565;
        File root=new File(args.length>2?args[2]:"server/worlds");
        InetAddress local=InetAddress.getByName(ip);
        if(!local.isLoopbackAddress())throw new IOException("OldmineAuth: only loopback connections are allowed");
        root.mkdirs();
        OldmineAuth.sessions=root.toPath().resolve("OldmineAuth");
        try(RandomAccessFile file=new RandomAccessFile(new File(root,"server.lock"),"rw");
            java.nio.channels.FileLock lock=file.getChannel().tryLock();
            ServerSocket listener=new ServerSocket(port,16,local)){
            if(lock==null)throw new IOException("Этот мир уже открыт");
            if(lr.m[1]==null)throw new IllegalStateException();
            vl.a(230,true,true,Packet230ModLoader.class);
            Industrial.init();
            new mod_SCPBeta();
            System.out.println(new mod_FlanBeta().Version()+" | "+(mod_FlanBeta.catalog.size()+4)+" items");
            world=loadWorld.apply(root);
            spawnPoint=null;prepareMap();
            CountDownLatch finished=new CountDownLatch(1);
            Runtime.getRuntime().addShutdownHook(new Thread(()->{
                running=false;
                try{finished.await(15,TimeUnit.SECONDS);}catch(InterruptedException ignored){}
            }));
            listener.setSoTimeout(50);
            Thread accept=new Thread(()->{
                while(running)try{
                    Socket socket=listener.accept();
                    if(!socket.getInetAddress().isLoopbackAddress()){socket.close();continue;}
                    socket.setTcpNoDelay(true);socket.setSoTimeout(75000);
                    if(!slots.tryAcquire()){socket.close();continue;}
                    Peer p=new Peer(socket);p.start();incoming.add(p);
                }catch(SocketTimeoutException ignored){}catch(IOException e){if(running)e.printStackTrace();}
            });
            accept.setDaemon(true);accept.start();
            System.out.println("OldmineAuth + OldmineCarry enabled (loopback only)");
            System.out.println("SCPBeta 0.18 | "+ip+":"+listener.getLocalPort()+" | "+root.getCanonicalPath());
            try{
                while(running){
                    long start=System.nanoTime();update();
                    Thread.sleep(Math.max(1,50-(System.nanoTime()-start)/1000000));
                }
            }finally{
                running=false;
                try{world.a(true,null);}finally{finished.countDown();}
            }
        }
    }
}
