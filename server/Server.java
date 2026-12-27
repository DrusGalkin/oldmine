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
    static final Map<Integer,SCPMobs.Creature> mobs=new HashMap<>();
    static Arena world;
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
        for(Peer peer:online)if(peer.player!=null&&peer!=except)peer.offer(bytes);
    }
    static void chat(String msg){
        System.out.println(msg);
        sendAll(new yc(msg),null);
    }
    static zu remove(int id){zu packet=new zu();packet.a=id;return packet;}
    static ut spawn(SCPMobs.Creature mob){
        ut packet=new ut(mob);
        packet.b=(byte)(-1-mob.type.ordinal());
        return packet;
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
            if(changed)for(Peer peer:online)if(peer.player!=null)peer.offer(data);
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
            c(.5,64,.5,0,0);
        }
        public void s(){}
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
                bz=20;aa=60;X=0;at().a(20);at().b(5f);
                for(Object id:new ArrayList<Object>(bR.keySet()))f((Integer)id);
                c(.5,64,.5,0,0);peer.teleport();b("Возрождение в центре арены");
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
        Player player;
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
                        if(packet==null||!input.offer(packet))break;
                    }
                }catch(Exception ignored){}finally{close();}
            },"SCP-read").start();
        }
        void teleport(){
            send(new cu(player.o,player.p+1.62,player.p,player.q,player.u,player.v,false));
        }
        @SuppressWarnings("unchecked")
        void login(xh login){
            String name=login.b;
            if(!hello||login.a!=17||!name.matches("[\\p{L}0-9_]{1,16}")){
                send(new adw("Use Beta 1.8.1 and a valid nickname"));return;
            }
            if(world.i.size()>=LIMIT){send(new adw("Server full"));return;}
            for(Peer peer:online)if(peer.player!=null&&name.equalsIgnoreCase(peer.player.aD)){
                send(new adw("Nickname already in use"));return;
            }
            player=new Player(this,name);
            world.i.add(player);
            xh result=new xh("",player.f);
            result.c=173096L;result.d=1;result.f=2;result.g=(byte)128;result.h=LIMIT;
            send(result);
            zi pos=new zi();pos.b=64;send(pos);
            for(Tile tile:tiles)tile.load(this);
            teleport();
            for(Peer peer:online)if(peer!=this&&peer.player!=null){
                send(new gt(peer.player));
                for(Object effect:peer.player.bR.values())send(peer.player.effectPacket((ade)effect));
            }
            sendAll(new gt(player),this);
            chat("+ "+name);
            player.b("SCPBeta 0.18 | /help | /doc 173 | /spawn");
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

            if(text.equals("/scpnet018")||text.equals("/scpnet017")){
                legacy=text.equals("/scpnet017");
                if(legacy)player.b("Обновите SCPNet.jar до 0.18 для новых меню и стульев.");
                if(!ready){ready=true;for(SCPMobs.Creature mob:mobs.values())send(spawn(mob));}
                return;
            }
            if(text.equals("/spawn")){player.c(.5,64,.5,0,0);teleport();return;}
            if(text.startsWith("/doc ")){
                for(int i=0;i<SCPRooms.plans.size();i++)if(SCPRooms.plans.get(i).code.equalsIgnoreCase(text.substring(5))){
                    player.as.a[player.as.c]=new ul(8400+i,1,0);syncBar();return;
                }
                player.b("Нет такой схемы. Пример /doc 173");return;
            }
            if(text.equals("/list")){
                for(Peer p:online)if(p.player!=null)player.b(p.player.aD);return;
            }
            if(text.startsWith("/")){player.b("/doc 173 | /spawn | /list | /gamemode 0/1 | /time set 0 | /effect clear");return;}
            chat("<"+player.aD+"> "+text);
        }
        boolean near(int x,int y,int z){
            double dx=x+.5-player.o,dy=y+.5-player.p-1.62,dz=z+.5-player.q;
            return y>0&&y<128&&Math.abs(x)<=72&&Math.abs(z)<=72&&dx*dx+dy*dy+dz*dz<64;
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
            if(!(item instanceof Coffee.Cup||item instanceof SCPItems.Item||id==8660||id==8644))return;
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
            player.as.a[player.as.c]=held;
            if(side==255){useAir(held);return;}
            int target=world.a(x,y,z);
            int nx=x+(side==5?1:side==4?-1:0),ny=y+(side==1?1:side==0?-1:0),nz=z+(side==3?1:side==2?-1:0);
            try{
                if(item>=8400&&item<8400+SCPRooms.plans.size()){
                    if(tick-action<10||Math.abs(nx)>48||Math.abs(nz)>48||mobs.size()>=100){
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
                    if(!legacy&&!world.g(x,y+1,z))open(236,x,y,z);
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
                if(target>=191&&target<=254&&lr.m[target].b(world,x,y,z,player)){
                    syncBar();return;
                }
                if(target==64||target==69||target==77||target==96||target==107){
                    lr.m[target].b(world,x,y,z,player);return;
                }
                if(held!=null&&ny>0&&ny<128&&(held.a() instanceof qi||held.a() instanceof aau||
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
                if(packet instanceof qw)send(new adw("SCPBeta 0.18\u00a7"+world.i.size()+"\u00a7"+LIMIT));
                else if(packet instanceof gy){hello=true;send(new gy("-"));}
                else if(packet instanceof xh)login((xh)packet);
                return;
            }
            if(packet instanceof ep){
                ep move=(ep)packet;
                if(move.i&&Float.isFinite(move.e)&&Float.isFinite(move.f)){player.u=move.e;player.v=move.f;}
                if(move.h){
                    // Beta sends two -999 coordinates for mounted movement.
                    if(move.b==-999&&move.d==-999)return;
                    if(!(Math.abs(move.a)<70&&Math.abs(move.c)<70&&move.b>0&&move.b<160)){
                        teleport();return;
                    }
                    player.c(move.a,move.b,move.c,player.u,player.v);
                }
            }else if(packet instanceof yc)message(((yc)packet).a.trim());
            else if(packet instanceof tm){
                int slot=((tm)packet).a;if(slot>=0&&slot<9)player.as.c=slot;
            }else if(packet instanceof cd){
                cd edit=(cd)packet;
                if(player.aW.d&&edit.a>=36&&edit.a<45&&(edit.b==-1||edit.b>0&&edit.b<sv.f.length&&sv.f[edit.b]!=null))
                    player.as.a[edit.a-36]=edit.b<0?null:new ul(edit.b,edit.c,edit.d);
            }else if(packet instanceof dv)place((dv)packet);
            else if(packet instanceof a){
                a hit=(a)packet;
                SCPMobs.Creature mob=mobs.get(hit.b);
                if(hit.c==1&&mob!=null&&mob.d(player)<7)mob.a(je.a(player),EffectRules.attack(6,player));
            }
            else if(packet instanceof fi){
                fi dig=(fi)packet;
                if((dig.e==0&&player.aW.d||dig.e==2)&&near(dig.a,dig.b,dig.c)){
                    int x=dig.a,y=dig.b,z=dig.c;
                    lr old=lr.m[world.a(x,y,z)];
                    int meta=world.e(x,y,z);
                    if(old!=null&&world.g(x,y,z,0))old.b(world,x,y,z,meta);
                    block(x,y,z);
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
            if(peer.socket.isClosed()||tick-peer.last>600){
                peer.close();it.remove();slots.release();
                if(peer.player!=null){
                    world.i.remove(peer.player);sendAll(remove(peer.player.f),null);
                    chat("- "+peer.player.aD);
                }
                continue;
            }
            for(int n=0;n<40;n++){
                vl packet=peer.input.poll();if(packet==null)break;
                try{peer.handle(packet);}catch(Exception e){e.printStackTrace();peer.close();break;}
            }
        }
        if(!world.i.isEmpty()){
            world.c();world.l();
            for(Peer peer:online)if(peer.player!=null)peer.player.updatePlayer();
            Anomalies.clean(world,(sz)world.i.get(0));
            if(tick%2==0){
                for(Tile tile:tiles)tile.refresh();
                Set<Integer> gone=new HashSet<>(mobs.keySet());
                for(Object entity:world.g)if(entity instanceof SCPMobs.Creature){
                    SCPMobs.Creature mob=(SCPMobs.Creature)entity;
                    gone.remove(mob.f);
                    boolean fresh=mobs.put(mob.f,mob)==null;
                    vl packet=fresh?spawn(mob):new jr(mob);
                    for(Peer p:online)if(p.ready)p.send(packet);
                }
                for(int id:gone){mobs.remove(id);sendAll(remove(id),null);}
                for(Peer p:online)if(p.player!=null)sendAll(new jr(p.player),p);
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
        root.mkdirs();
        try(RandomAccessFile file=new RandomAccessFile(new File(root,"server.lock"),"rw");
            java.nio.channels.FileLock lock=file.getChannel().tryLock();
            ServerSocket listener=new ServerSocket(port,16,InetAddress.getByName(ip))){
            if(lock==null)throw new IOException("Этот мир уже открыт");
            if(lr.m[1]==null)throw new IllegalStateException();
            vl.a(230,true,false,Packet230ModLoader.class);
            new mod_SCPBeta();
            world=new Arena(root);
            for(int x=-RADIUS;x<RADIUS;x++)for(int z=-RADIUS;z<RADIUS;z++)tiles.add(new Tile(x,z));
            CountDownLatch finished=new CountDownLatch(1);
            Runtime.getRuntime().addShutdownHook(new Thread(()->{
                running=false;
                try{finished.await(15,TimeUnit.SECONDS);}catch(InterruptedException ignored){}
            }));
            listener.setSoTimeout(50);
            Thread accept=new Thread(()->{
                while(running)try{
                    Socket socket=listener.accept();
                    socket.setTcpNoDelay(true);socket.setSoTimeout(30000);
                    if(!slots.tryAcquire()){socket.close();continue;}
                    Peer p=new Peer(socket);p.start();incoming.add(p);
                }catch(SocketTimeoutException ignored){}catch(IOException e){if(running)e.printStackTrace();}
            });
            accept.setDaemon(true);accept.start();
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
