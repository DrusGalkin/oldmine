import java.io.File;
class Rooms {
    @SuppressWarnings("unchecked")
    public static void main(String[] args)throws Exception {
        if(lr.m[1]==null)throw new Error();
        new mod_SCPBeta();
        Server.world=new Arena(new File(args[0]));
        Arena w=Server.world;
        Server.Player p=new Server.Player(new Server.Peer(null),"Tester");
        w.i.add(p);
        int n=0;
        for(SCPRooms.Plan plan:SCPRooms.plans){
            int x=n%7*32-96,z=n/7*32-96;
            for(int i=-1;i<=1;i++)for(int j=-1;j<=1;j++)w.c((x>>4)+i,(z>>4)+j);
            p.c(x+.5,64,z-3,0,0);
            if(!SCPRooms.place(plan,w,p,x,64,z))throw new Error(plan.code);
            System.out.print(plan.code+" ");
            n++;
        }
        for(int i=0;i<80;i++){ax.b();rp.b();w.c();w.l();}
        w.a(true,null);
        System.out.println("PASS "+n+" plans, "+w.g.size()+" entities");
    }
}
