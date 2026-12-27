import java.util.Random;
import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.GL11;

final class PocketMaze extends lf {
    static final int FLOOR=119, SIZE=15;
    static final int[] DX={1,0,-1,0},DZ={0,1,0,-1};
    static final PocketMaze hud=new PocketMaze();
    // Recursive backtracking carves a spanning tree of the 7x7 cells.
    static void carve(boolean[][] open,int x,int z,Random rng){
        open[x][z]=true;
        int start=rng.nextInt(4),step=rng.nextBoolean()?1:3;
        for(int i=0;i<4;i++){
            int d=(start+step*i)%4,u=x+2*DX[d],v=z+2*DZ[d];
            if(u<=0||v<=0||u>=SIZE-1||v>=SIZE-1||open[u][v])continue;
            open[x+DX[d]][z+DZ[d]]=true;
            carve(open,u,v,rng);
        }
    }
    static void move(kj mob,int x,int y,int z){
        mob.r=mob.s=mob.t=0;
        mob.M=0;
        mob.c(x+.5,y+.01,z+.5,mob.u,0);
    }
    static boolean safe(rv w,int x,int y,int z){
        return y>0 && y<127 && w.g(x,y-1,z) && w.a(x,y-1,z)!=81 &&
            w.a(x,y,z)==0 && w.a(x,y+1,z)==0;
    }
    static boolean follow(kj eye,sz p){
        int y=(int)Math.floor(p.y.b);
        for(int dx=-2;dx<=2;dx++)for(int dz=-2;dz<=2;dz++){
            int x=(int)Math.floor(p.o)+dx,z=(int)Math.floor(p.q)+dz;
            if((Math.abs(dx)==2||Math.abs(dz)==2)&&safe(p.k,x,y,z)){
                move(eye,x,y,z);return true;
            }
        }
        return false;
    }
    // The anchor belongs to the individual 106 and is saved with the entity.
    static final class Hunt {
        int x,y,z,delay;
        String victim="";
        boolean waiting;
        void save(xb n){
            n.a("MazeX",x);n.a("MazeFloor",y);n.a("MazeZ",z);
            n.a("MazeVictim",victim);n.a("MazeWait",waiting);n.a("MazeDelay",delay);
        }
        void load(xb n){
            x=n.e("MazeX");y=n.e("MazeFloor");z=n.e("MazeZ");
            victim=n.i("MazeVictim");waiting=n.m("MazeWait");delay=n.e("MazeDelay");
        }
        boolean usable(rv w){
            return y>0 && y<122 && safe(w,x+1,y+1,z+1) && safe(w,x+13,y+1,z+13)
                && safe(w,x+14,y+1,z+13) && w.a(x+14,y,z+13)==41
                && safe(w,x+13,y+5,z+13);
        }
        boolean build(rv w,int ox,int oz){
            int start=w.w.nextInt(8);
            for(int ring=3;ring<=6;ring++){
                for(int n=0;n<8*ring;n++){
                    int side=(start*ring+n)%(8*ring),a=side/(2*ring),b=side%(2*ring)-ring;
                    int u=ox+16*(a==0?b:a==1?ring:a==2?-b:-ring);
                    int v=oz+16*(a==0?-ring:a==1?b:a==2?ring:-b);
                    if(site(w,u,v))return true;
                }
            }
            return false;
        }
        boolean site(rv w,int u,int v){
            // Only build in free space above natural ground. Include the exit ramp.
            int[][] base=new int[SIZE+6][SIZE];
            int top=0,bottom=128;
            for(int i=0;i<base.length;i++)for(int j=0;j<SIZE;j++){
                if(i>=SIZE && j!=13)continue;
                int h=w.f(u+i,v+j);
                if(h<1||h>121)return false;
                int id=w.a(u+i,h-1,v+j);
                if(id!=1&&id!=2&&id!=3&&id!=12&&id!=13&&id!=24&&id!=87&&id!=80)return false;
                base[i][j]=h;
                top=Math.max(top,h);bottom=Math.min(bottom,h);
                if(top-bottom>5)return false;
            }
            if(!w.a(kj.class,rp.b(u,bottom,v,u+SIZE+6,top+7,v+SIZE)).isEmpty())return false;
            for(int i=0;i<base.length;i++)for(int j=0;j<SIZE;j++){
                if(base[i][j]==0)continue;
                for(int h=base[i][j];h<=top+6;h++){
                    int id=w.a(u+i,h,v+j);
                    if(id!=0 && id!=31 && id!=78)return false;
                }
            }
            x=u;y=top;z=v;
            boolean[][] open=new boolean[SIZE][SIZE];
            carve(open,1,1,w.w);
            open[14][13]=true;
            for(int i=0;i<SIZE;i++)for(int j=0;j<SIZE;j++){
                boolean gate=i==14&&j==13;
                for(int h=base[i][j];h<=y;h++)w.b(x+i,h,z+j,gate&&h==y?41:48,0);
                if(!open[i][j])for(int dy=1;dy<=3;dy++)w.b(x+i,y+dy,z+j,48,0);
                w.b(x+i,y+4,z+j,open[i][j]&&(gate||(i+j)%4==2)?89:48,0);
            }
            // Descend by at most one block per step, even on uneven terrain.
            int stair=y;
            for(int i=SIZE;i<base.length;i++){
                int level=base[i][13];
                if(level>stair)break;
                for(int h=level;h<=stair;h++)w.b(x+i,h,z+13,48,0);
                stair--;
            }
            w.c(x,bottom,z,x+SIZE+5,y+4,z+14);
            return true;
        }
        boolean inside(sz p){
            return p.o>=x && p.o<x+SIZE && p.q>=z && p.q<z+SIZE && p.y.b>=y && p.y.b<y+5;
        }
        boolean tick(SCPMobs.Creature c,sz near){
            rv w=c.k;
            if(w.I)return false;
            if(delay>0)delay--;
            sz p=victim.isEmpty()?null:w.a(victim);
            if((waiting||!victim.isEmpty()) && (p==null||!p.G())){
                victim="";waiting=false;c.ar=null;c.a((qu)null);
            }
            if(waiting){
                c.stop();
                if(inside(p))return true;
                waiting=false;delay=60;p.f(ud.q.H);p.f(24);
                if(safe(w,x+13,y+1,z+13))move(c,x+13,y+1,z+13);
                else follow(c,p);
                p.b("SCP-106 вышел за вами. Бегите!");
                w.a(c,"scpb.oldman",1F,.85F);
            }
            if(p==null)p=near;
            if(p==null||!p.G())return false;
            if(y==0 && delay==0 && !build(w,(int)Math.floor(c.o)&~15,(int)Math.floor(c.q)&~15)){
                delay=1200;
                p.b("SCP-106: нет свободного места для лабиринта.");
            }
            if(delay==0 && c.y.b(.12,0,.12).a(p.y)){
                if(!usable(w) && !build(w,(int)Math.floor(c.o)&~15,(int)Math.floor(c.q)&~15)){
                    delay=200;return false;
                }
                victim=p.aD;waiting=true;
                c.ar=null;c.a((qu)null);c.stop();
                move(c,x+13,y+5,z+13);
                move(p,x+1,y+1,z+1);
                p.a(new ade(ud.q.H,400,0));p.a(new ade(24,400,0));
                p.b("SCP-106: найдите выход с золотым порогом.");
                return true;
            }
            if(victim.isEmpty())return false;
            c.ar=p;
            if(c.i(p)){
                c.a(p,60,45);c.cb=c.cd=0;c.cc=.94F;
                c.ce=c.A||c.A()||p.y.b>c.y.b+.65;
                return true;
            }
            if(c.ticks%12==0||!c.ae()&&c.ticks%4==0)c.a(w.a(c,p,32F));
            return false;
        }
    }
    // Return pads from sky mazes generated in 0.8.
    static boolean exit(sz p){
        rv w=p.k;
        if(p.y.b<FLOOR+1 || p.y.b>FLOOR+1.25)return false;
        int x=(int)Math.floor(p.o),z=(int)Math.floor(p.q);
        if(w.a(x,FLOOR,z)!=41)return false;
        ij tile=w.b(x,FLOOR-1,z);
        if(!(tile instanceof od))return false;
        String[] lines=((od)tile).a;
        if(!"SCP-106".equals(lines[0]))return false;
        int ox,oy,oz;
        try{ox=Integer.parseInt(lines[1]);oy=Integer.parseInt(lines[2]);oz=Integer.parseInt(lines[3]);}
        catch(NumberFormatException ex){return false;}
        if(Math.abs((long)ox-x)>96||Math.abs((long)oz-z)>96||oy<0||oy>127)return false;
        for(int r:new int[]{5,6,7,8,4,3,2,1,0})for(int h=0;h<19;h++){
            int y=oy+(h%2==0?h/2:-(h+1)/2);
            for(int u=-r;u<=r;u++)for(int v=-r;v<=r;v++){
                if(Math.max(Math.abs(u),Math.abs(v))!=r||!safe(w,ox+u,y,oz+v))continue;
                move(p,ox+u,y,oz+v);p.f(ud.q.H);p.f(24);
                // Old saves only record the point of capture, not the captor.
                SCPMobs.Creature closest=null;
                for(Object obj:w.a(SCPMobs.Creature.class,p.y.b(32,16,32))){
                    SCPMobs.Creature c=(SCPMobs.Creature)obj;
                    if(c.type==SCPMobs.Kind.OLD && c.G() && !c.hunt.waiting &&
                        (closest==null||c.d(p)<closest.d(p)))closest=c;
                }
                if(closest!=null){
                    closest.hunt.victim=p.aD;closest.hunt.delay=60;closest.ar=p;
                    p.b("SCP-106 преследует вас!");
                }else p.b("Вы выбрались из лабиринта SCP-106.");
                return true;
            }
        }
        return false;
    }
    void render(Minecraft mc){
        sz p=mc.h;
        if(p==null||mc.f==null||!p.G())return;
        if(mc.r==null&&!mc.f.I)exit(p);
        if(mc.r!=null)return;
        za size=new za(mc.z,mc.d,mc.e);
        SCPEffects.panel.draw(mc,p,size.a(),size.b());
    }
}
