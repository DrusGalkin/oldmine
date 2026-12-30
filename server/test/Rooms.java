import java.io.File;
class Rooms {
    @SuppressWarnings("unchecked")
    public static void main(String[] args)throws Exception {
        if(lr.m[1]==null)throw new Error();
        new mod_SCPBeta();
        Server.world=new Arena(new File(args[0]),"arena",173096L);
        Arena w=Server.world;
        Server.Player p=new Server.Player(new Server.Peer(null),"Tester");
        w.i.add(p);
        for(int turn=0;turn<4;turn++){
            w.b(4,90,4,211,turn);
            rp box=lr.m[211].c(w,4,90,4);
            if(Math.abs(box.e-box.b-1.62)>.001||Math.abs(box.d-box.a-(turn%2==0?1.11:.49))>.001||
                Math.abs(box.f-box.c-(turn%2==0?.49:1.11))>.001)throw new Error("019 bounds "+turn);
        }
        w.b(4,90,4,0,0);
        wd[] check={new mx(w),new bh(w),new abq(w),new py(w),new sn(w),
            new SCPMobs.Creature(w,SCPMobs.Kind.HUMAN),new SCPMobs.Creature(w,SCPMobs.Kind.VASE)};
        double[] widths={.9,1.4,.6,.9,.6,.6,.2},heights={.9,.9,1.8,1.3,1.8,1.8,.2};
        for(int i=0;i<check.length;i++){
            wd mob=check[i];mob.c(4.5,90,4.5,0,0);
            if(i<6&&!SCPExtras.infect(mob))throw new Error("217 infection "+i);
            xb tag=new xb();mob.b(tag);mob.a(tag);
            rp box=mob.y;
            if(Math.abs(box.d-box.a-widths[i])>.001||Math.abs(box.e-box.b-heights[i])>.001||
                i<6&&!mob.a(SCPExtras.clockwork))throw new Error("217/019-2 bounds "+i);
        }
        p.peer.player=p;
        p.c(.5,64,.5,0,0);
        py cow=new py(w);cow.c(2.5,64,.5,0,0);
        Server.mobs.put(cow.f,cow);
        p.aW.d=false;p.as.a[0]=new ul(8608,2,0);
        p.peer.interact(new a(p.f,cow.f,0));
        p.peer.interact(new a(p.f,cow.f,0));
        if(!cow.a(SCPExtras.clockwork)||p.aj().a!=1)throw new Error("217 interaction");
        Server.mobs.clear();p.aW.d=true;p.as.a[0]=null;
        System.out.println("PASS 019 vase rotations, 019-2, six 217 hitboxes and right-click infection");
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
