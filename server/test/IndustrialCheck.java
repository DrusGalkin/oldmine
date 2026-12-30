import java.io.File;
class IndustrialCheck extends Check {
    IndustrialCheck(int port,String name)throws Exception{super(port,name);}
    int open(int x,int gui)throws Exception{
        send(new dv(x,64,3,1,null));
        int[] data=flan(9100).dataInt;
        if(data[0]!=gui||data[2]!=x)throw new Error("GUI "+data[0]);
        return data[1];
    }
    void insert(int x,int gui,int input,int item,int slots)throws Exception{
        send(new cd(37,item,1,0));
        int window=open(x,gui);
        send(new zd(window,slots+28,0,false,null,(short)1));
        send(new zd(window,input,0,false,null,(short)2));
        slot(window,input,item);
        send(new wl(window));
    }
    void slot(int window,int slot,int item)throws Exception{
        for(int i=0;i<100;i++){
            ei change=read(ei.class);
            if(change.a==window&&change.b==slot&&change.c!=null&&change.c.c==item)return;
        }
        throw new Error("Missing "+item);
    }
    @SuppressWarnings("unchecked")
    static void variants(File root){
        Server.world=new Arena(root,"variants",173096L);
        Arena w=Server.world;
        Server.Player p=new Server.Player(new Server.Peer(null),"Tester");
        w.i.add(p);
        int n=0;
        for(int[] row:new int[][]{{146,6},{127,6},{150,16},{123,2},{125,2},{124,4},{128,11}}){
            for(int m=0;m<row[1];m++){
                int x=n%8*3,z=n/8*3;n++;
                w.b(x,64,z,row[0],m);
                if(w.a(x,64,z)!=row[0]||w.e(x,64,z)!=m)throw new Error("IC2 variant "+row[0]+":"+m);
                ij t=w.b(x,64,z);
                if(t instanceof ic2.common.IHasGuiContainer)((ic2.common.IHasGuiContainer)t).getGuiContainer(p.as).a();
            }
        }
        for(int i=0;i<120;i++){w.c();w.l();mod_IC2.OnTickInGame(w.i,w);}
        w.a(true,null);
        System.out.println("IC2 PASS "+n+" variants, containers, 120 ticks");
    }
    public static void main(String[] args)throws Exception{
        if(lr.m[1]==null)throw new Error();
        Industrial.init();
        if(args[0].equals("ores")){
            variants(new File(args[1]));
            Arena w=new Arena(new File(args[1]));
            int cx=w.u().a>>4,cz=w.u().c>>4;
            for(int i=-4;i<=4;i++)for(int j=-4;j<=4;j++)w.c(cx+i,cz+j);
            int[] counts=new int[3];
            for(int x=-40;x<40;x++)for(int z=-40;z<40;z++)for(int y=1;y<80;y++){
                int id=w.a(cx*16+x,y,cz*16+z);
                if(id>=147&&id<=149)counts[id-147]++;
            }
            for(int n:counts)if(n==0)throw new Error("Missing ores");
            System.out.println("IC2 PASS uranium, tin, copper "+java.util.Arrays.toString(counts));
            return;
        }
        vl.a(230,true,false,Packet230ModLoader.class);
        restore=args[1].equals("restart");
        int port=Integer.parseInt(args[0]);
        try(IndustrialCheck a=new IndustrialCheck(port,"FactoryA");IndustrialCheck b=new IndustrialCheck(port,"FactoryB")){
            if(!restore){
                a.send(new dv(3,63,3,1,new ul(146,1,0)));b.chunk(3,64,3,146);
                a.send(new dv(4,63,3,1,new ul(30184,1,0)));b.chunk(4,64,3,128);
                a.send(new dv(5,63,3,1,new ul(150,1,2)));b.chunk(5,64,3,150);
                a.insert(3,19,1,263,2);
                a.insert(5,5,0,15,3);
                a.send(new dv(2,63,3,1,new ul(58,1,0)));
                a.send(new cd(37,30248,9,0));
                int table=a.open(2,-1);
                a.send(new zd(table,38,0,false,null,(short)1));
                for(int slot=1;slot<=9;slot++)a.send(new zd(table,slot,1,false,null,(short)(slot+1)));
                a.slot(table,0,124);
                a.send(new zd(table,0,0,false,null,(short)11));
                a.slot(-1,-1,124);
                a.send(new wl(table));
                System.out.println("IC2 NET PASS copper block crafting");
            }
            int window=b.open(5,5);
            b.slot(window,2,265);
            if(restore){
                b.send(new zd(window,2,0,false,null,(short)1));
                b.slot(-1,-1,265);
            }
            b.send(new wl(window));
            System.out.println("IC2 NET PASS "+(restore?"saved ingot":"generator, cable, electric furnace, remote output"));
        }
    }
}
