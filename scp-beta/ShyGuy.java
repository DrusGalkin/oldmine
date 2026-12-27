// Port of the three SCPCraft 1.2 states. Negative Rage counts down distress,
// zero is docile, positive values count the chase ticks (including old saves).
final class ShyGuy {
    static final int DISTRESS=620;
    private static final boolean[] fragile=new boolean[256];
    static {
        // Original SCPEntity096Mad list, mapped to blocks available in this pack.
        for(int id:new int[]{1,2,3,4,5,6,12,13,14,15,16,17,18,20,22,23,24,26,31,35,
                37,38,41,42,43,44,45,47,48,49,50,53,54,56,57,59,61,62,64,65,67,
                70,71,72,73,77,78,79,80,81,82,83,84,85,86,89,91,92,96,97,98,101,
                102,106,107,108,109,194,196,200,201,202,203,204,205,206,207,208,209,214,222})
            fragile[id]=true;
    }
    private static final int[] DX={1,-1,0,0}, DZ={0,0,1,-1};

    static boolean noticed(SCPMobs.Creature c,sz target){
        if(target==null || !target.G() || !target.i(c))return false;
        ax look=target.h(1F);
        double x=c.o-target.o+1, y=c.y.b+c.J*.5-target.p-target.B(), z=c.q-target.q+1;
        double distance=Math.sqrt(x*x+y*y+z*z);
        return x*look.a+y*look.b+z*look.c>.6*distance-.025;
    }

    static void smash(rv world,int x,int y,int z,int start){
        for(int dy=start;dy<=3;dy++){
            if(y+dy<0 || y+dy>=128)continue;
            for(int i=0;i<4;i++){
                int xx=x+DX[i],zz=z+DZ[i],yy=y+dy;
                int id=world.a(xx,yy,zz);
                if(id<=0||id>=fragile.length||!fragile[id])continue;
                int meta=world.e(xx,yy,zz);
                // Beta packs metadata above bit 7, unlike the 1.4.6 event.
                world.f(2001,xx,yy,zz,id|(meta<<8));
                world.g(xx,yy,zz,0);
            }
        }
    }

    static void tick(SCPMobs.Creature c,sz target){
        if(c.k.I)return;
        if(c.rage==0){
            c.stop();c.ar=null;
            if((c.ticks-1)%340==0)c.k.a(c,"scpb.096cry",5F,1F);
            if(!noticed(c,target))return;
            c.rage=-DISTRESS;
            c.k.a(c,"scpb.096seen",5F,1F);
        }
        if(target!=null && !target.G()){
            c.rage=0;c.ar=null;c.stop();return;
        }
        if(c.rage<0){
            c.stop();
            if(target!=null)c.a(target,20F,15F);
            double angle=Math.toRadians(c.u);
            for(int side=-1;side<=1;side+=2){
                double dx=side*.095*Math.cos(angle)-.23*Math.sin(angle);
                double dz=side*.095*Math.sin(angle)+.23*Math.cos(angle);
                c.k.a("splash",c.o+dx,c.y.b+1.93,c.q+dz,dx*.08,-.12,dz*.08);
            }
            if(++c.rage==0)c.rage=1;
            return;
        }
        if(target==null){c.stop();return;}
        c.ar=target;
        if((c.rage-1)%90==0)c.k.a(c,"scpb.096scream",5F,1F);
        c.rage=c.rage==Integer.MAX_VALUE?2:c.rage+1;
        int feet=(int)Math.floor(c.y.b);
        int start=(int)Math.floor(target.y.b)==feet?0:1;
        smash(c.k,(int)Math.floor(c.o),feet,(int)Math.floor(c.q),start);
        // Keep pursuing behind opaque walls. Beta's normal mob AI drops unseen targets.
        c.a(target,180F,45F);
        c.cb=c.cd=0;
        double x=target.o-c.o,z=target.q-c.q;
        double range=Math.sqrt(x*x+z*z);
        if(--c.veerTicks<=0){
            c.veerTicks=4+c.U.nextInt(7);
            c.veer=(c.veer>0?-1:1)*(.35f+c.U.nextFloat()*.77f);
        }
        // Alternate short lateral bursts, converging for the final lunge.
        float side=c.veer*(float)Math.min(1,Math.max(0,(range-2)/6));
        c.u+=side*48;
        c.cc=range>.7?1F:0F;
        c.bv=.168f;
        c.bw=.032f;
        c.ce=c.A || c.A() || target.y.b>c.y.b+.65;
        if(c.i(target))c.a(target,c.d(target));
    }
}
