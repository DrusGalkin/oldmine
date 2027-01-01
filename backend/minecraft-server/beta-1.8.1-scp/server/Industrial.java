import java.io.File;
import java.nio.file.*;
public class Industrial {
    static mod_IC2 mod;
    static File dir;
    static void init()throws Exception{
        // IC2 rewrites its config on startup. Keep that copy local to this process.
        Path root=Files.createTempDirectory("scpnet-ic2");
        dir=root.toFile();dir.deleteOnExit();
        Path cfg=Files.createDirectory(root.resolve("config"));cfg.toFile().deleteOnExit();
        Files.copy(Paths.get("1.8.1/data/.minecraft/config/IC2.cfg"),cfg.resolve("IC2.cfg")).toFile().deleteOnExit();
        mod=new mod_IC2();
        System.out.println("IndustrialCraft 2 "+mod.Version());
    }
    public static File getMinecraftDir(){return dir;}
    public static void messagePlayer(sz p,String text){p.b(text);}
    public static boolean launchGUI(sz p,ij tile,Integer gui){
        if(!(p instanceof Server.Player)||tile==null||gui==null)return false;
        Server.Peer peer=((Server.Player)p).peer;
        if(!peer.ready||!peer.near(tile.j,tile.k,tile.l))return false;
        cf container;
        if(gui==0&&tile instanceof ic2.common.TileEntityPersonalChest){
            if(!((ic2.common.TileEntityPersonalChest)tile).canAccess(p))return true;
            container=new az(p.as,(gl)tile);
        }else if(tile instanceof ic2.common.IHasGuiContainer){
            container=((ic2.common.IHasGuiContainer)tile).getGuiContainer(p.as);
        }else return false;
        peer.machine.open(container,gui,tile.j,tile.k,tile.l,tile);
        return true;
    }

    static void event(Server.Peer peer,Packet230ModLoader packet){
        if(!peer.ready||packet.modId!=mod.getId())return;
        int[] data=packet.dataInt;
        // Initial state (type 0) is already sent with the chunk and on login.
        if(packet.packetType!=1||data.length!=3||data[2]<0)return;
        boolean laser=data[0]==30208;
        if(laser?data[2]>1:((data[0]!=30209&&data[0]!=30210)||data[2]>3))return;
        ul stack=laser?peer.player.aj():peer.player.as.b[2];
        if(stack!=null&&stack.c==data[0]&&stack.a() instanceof ic2.common.INetworkItemEventListener)
            ((ic2.common.INetworkItemEventListener)stack.a()).onNetworkEvent(stack.i(),peer.player,data[2]);
    }
    static void pickup(ee drop){
        if(drop.G||drop.c>0||drop.a==null)return;
        for(Server.Peer peer:Server.online){
            if(!peer.auth.active()||peer.machine.menu!=null)continue;
            Server.Player p=peer.player;
            double dx=p.o-drop.o,dy=p.p+.8-drop.p,dz=p.q-drop.q;
            if(dx*dx+dy*dy+dz*dz>3.24)continue;
            int before=drop.a.a;
            drop.a_(p);
            if(drop.a.a!=before)peer.flan.syncInventory();
            if(drop.G)break;
        }
    }
    static void leave(sz player){
        ic2.common.ItemArmorJetpack.playerIsjumping.remove(player);
        ic2.common.ItemArmorJetpack.hoverMode.remove(player);
        ic2.common.ItemToolMiningLaser.playerToObjDataMap.remove(player.aD);
    }
    static boolean block(int id){return id>=120&&id<=150&&id!=138;}
    static boolean item(int id){return id>=30130&&id<=30256;}
    static boolean valid(ul stack){
        if(stack==null)return true;
        int id=stack.c,m=stack.i();
        if(!block(id)&&!item(id))return true;
        if(m<0||stack.a<1||stack.a>64)return false;
        switch(id){
            case 150:return m<16;
            case 127:case 146:return m<6;
            case 123:case 125:return m<2;
            case 124:return m<4;
            case 30184:return m<11;
            case 128:case 129:case 135:case 136:case 140:case 144:return false;
            default:return item(id)||m==0;
        }
    }

    // Window transactions use Beta's own containers, slot rules and progress listeners.
    static final class Window implements rg {
        final Server.Peer peer;
        cf menu;
        ij tile;
        int serial,x,y,z;
        Window(Server.Peer peer){this.peer=peer;}
        @SuppressWarnings("unchecked")
        void open(cf next,int gui,int x,int y,int z,ij tile){
            if(menu!=null||next==null)return;
            this.tile=tile;this.x=x;this.y=y;this.z=z;
            menu=next;menu.f=serial=serial%100+1;
            peer.player.au=menu;
            Packet230ModLoader packet=Server.custom(9100);
            packet.dataInt=new int[]{gui,serial,x,y,z};
            peer.send(packet);
            menu.g.add(this);
            menu.a();
            cursor();
        }
        public void a(cf menu,int slot,ul stack){
            ei p=new ei();p.a=menu.f;p.b=slot;p.c=stack;peer.send(p);
        }
        public void a(cf menu,int key,int value){
            hf p=new hf();p.a=menu.f;p.b=key;p.c=value;peer.send(p);
        }
        void cursor(){
            ei p=new ei();p.a=p.b=-1;p.c=peer.player.as.j();peer.send(p);
        }
        boolean usable(){
            return peer.near(x,y,z)&&(tile==null?Server.world.a(x,y,z)==58:Server.world.b(x,y,z)==tile)
                    &&menu.b(peer.player);
        }
        void tick(){
            if(menu==null)return;
            if(usable())menu.a();
            else {peer.send(new wl(serial));close();}
        }
        void close(){
            if(menu==null)return;
            Server.Player p=peer.player;
            ul held=p.as.j();
            if(held!=null&&p.as.a(held))p.as.b((ul)null);
            menu.a(p);menu=null;tile=null;p.au=p.at;
            peer.flan.syncInventory();
        }
        void click(zd click){
            if(menu==null||click.a!=serial||!usable()||click.c<0||click.c>1||
                click.b<0||click.b>=menu.e.size())return;
            menu.a(click.b,click.c,click.f,peer.player);
            id ack=new id();ack.a=serial;ack.b=click.d;ack.c=true;peer.send(ack);
            menu.a();cursor();
            a(menu,click.b,menu.b(click.b).a());
        }
    }

    // Chunk packets contain block IDs and metadata, but not IC2 tile fields.
    static void state(Server.Tile chunk,Server.Peer receiver,boolean force){
        int[] batch=null;
        int used=0;
        for(Object obj:chunk.chunk.n.values()){
            if(!(obj instanceof ic2.common.TileEntityBlock))continue;
            ic2.common.TileEntityBlock t=(ic2.common.TileEntityBlock)obj;
            int bits=t.getFacing()|(t.getActive()?8:0);
            if(t instanceof ic2.common.TileEntityCable){
                ic2.common.TileEntityCable c=(ic2.common.TileEntityCable)t;
                bits|=(c.cableType&255)<<8|(c.color&255)<<16;
            }
            if(receiver==null){
                Integer previous=last.put(t,bits);
                if(!force&&previous!=null&&previous==bits)continue;
            }
            if(batch==null)batch=new int[Math.min(1024,chunk.chunk.n.size()*4)];
            batch[used++]=t.j;batch[used++]=t.k;batch[used++]=t.l;batch[used++]=bits;
            if(used==batch.length){sendState(receiver,batch);batch=null;used=0;}
        }
        if(used>0)sendState(receiver,java.util.Arrays.copyOf(batch,used));
    }
    private static void sendState(Server.Peer receiver,int[] data){
        Packet230ModLoader packet=Server.custom(9101);
        packet.dataInt=data;
        if(receiver!=null)receiver.send(packet);
        else for(Server.Peer p:Server.online)if(p.ready&&p.auth.active())p.send(packet);
    }
    static final java.util.Map<ij,Integer> last=new java.util.WeakHashMap<>();
}
