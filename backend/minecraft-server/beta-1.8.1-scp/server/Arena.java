import java.io.File;
import java.util.Arrays;

final class Arena extends rv {
    Arena(File root){
        super(new ed(root).a("arena",false),"arena",new dx(173096L,1,false));
        v=2;
        a(false,false);
    }
    public void a(kj src,String sound,float volume,float pitch){
        a(src.o,src.p-src.H,src.q,sound,volume,pitch);
    }
    public void a(double x,double y,double z,String sound,float volume,float pitch){
        if(sound==null||!sound.startsWith("scpb."))return;
        Packet230ModLoader packet=Server.custom(1);
        packet.dataFloat=new float[]{(float)x,(float)y,(float)z,volume,pitch};
        packet.dataString=new String[]{sound};
        for(Server.Peer peer:Server.online)if(peer.ready)peer.send(packet);
    }
    public void a(sz source,int event,int x,int y,int z,int value){
        if(event!=1005)return;
        de packet=new de();
        packet.a=event;packet.b=value;packet.c=x;packet.d=y;packet.e=z;
        Server.sendAll(packet,null);
    }
    protected bf d(){return new ic(this,B.a(y),new Flat());}
    protected void i(){a(new ps(0,64,0));}
    class Flat implements bf {
        public boolean a(int x,int z){return true;}
        public vy b(int x,int z){
            byte[] blocks=new byte[32768];
            for(int i=0;i<blocks.length;i+=128){
                blocks[i]=7;
                Arrays.fill(blocks,i+1,i+60,(byte)1);
                Arrays.fill(blocks,i+60,i+63,(byte)3);
                blocks[i+63]=2;
            }
            vy chunk=new vy(Arena.this,blocks,x,z);
            chunk.c();
            return chunk;
        }
        public vy c(int x,int z){return b(x,z);}
        public void a(bf provider,int x,int z){}
        public boolean a(boolean all,ny progress){return true;}
        public boolean a(){return false;}
        public boolean b(){return true;}
        public String c(){return "SCP";}
    }
}
