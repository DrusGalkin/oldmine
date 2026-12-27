import java.util.*;
import forge.*;

final class SCPLake extends zp implements IBucketHandler {
    static final int ID=224,BUCKET=8629;
    static final int[] DX={1,-1,0,0},DZ={0,0,1,-1};
    static final WeakHashMap<sz,double[]> trapped=new WeakHashMap<sz,double[]>();
    static ud lock;
    static void register(){
        if(sv.f[BUCKET]!=null||ud.a[22]!=null)throw new IllegalStateException("SCP-354 IDs");
        SCPLake spring=new SCPLake(223);ModLoader.RegisterBlock(spring);
        ModLoader.AddName(spring,"Источник SCP-006");
        MinecraftForge.registerCustomBucketHandler(spring);
        if(sv.f[8640]!=null)throw new IllegalStateException("Spring bucket");
        ModLoader.AddName(new Bucket(8640,223),"Ведро SCP-006");
        SCPLake block=new SCPLake(ID);ModLoader.RegisterBlock(block);
        ModLoader.AddName(block,"Красное озеро SCP-354");
        ModLoader.AddName(new Bucket(BUCKET,ID),"Ведро SCP-354");
        MinecraftForge.registerCustomBucketHandler(block);
        if(sv.f[8655]!=null||sv.f[8656]!=null||sv.f[8657]!=null||sv.f[8658]!=null)throw new IllegalStateException("143 bucket");
        ModLoader.AddName(new Wooden(8655,0),"Ведро SCP-143");
        ModLoader.AddName(new Wooden(8656,8),"Ведро SCP-143 с водой");
        ModLoader.AddName(new Wooden(8657,223),"Ведро SCP-143 с SCP-006");
        ModLoader.AddName(new Wooden(8658,224),"Ведро SCP-143 с SCP-354");
        lock=new Lock();
    }
    static class Bucket extends ap implements ITextureProvider {
        Bucket(int item,int id){super(item-256,id);d(id==223?15:14);a("scpBucket"+id);}
        public String getTextureFile(){return SCPMobs.SHEET;}
    }
    static class Wooden extends Bucket {
        Wooden(int item,int fluid){super(item,fluid);d(fluid==0?14:15);}
        public ul a(ul stack,rv w,sz p){
            if(br==8655){
                ax from=SCPFacility.eyes(p),look=p.h(1);
                ma hit=w.a(from,from.c(look.a*5,look.b*5,look.c*5),true);
                if(hit==null||hit.a!=up.a||!p.e(hit.b,hit.c,hit.d)||w.e(hit.b,hit.c,hit.d)!=0)return stack;
                int id=w.a(hit.b,hit.c,hit.d);
                if(id!=223&&id!=224&&id!=8&&id!=9)return stack;
                if(w.g(hit.b,hit.c,hit.d,0))return new ul(id==223?8657:id==224?8658:8656,1,0);
                return stack;
            }
            ul result=super.a(stack,w,p);
            return result.c==325?new ul(8655,1,0):result;
        }
    }
    SCPLake(int id){super(id,wa.g);a("scpLake"+id);c(100);a(true);}
    public int b(adg w,int x,int y,int z){return bA==223?32767:0xBB070B;}
    public int i(){return bA==223?32767:0xBB070B;}
    public ul fillCustomBucket(rv w,int x,int y,int z){
        if(w.a(x,y,z)!=bA||w.e(x,y,z)!=0)return null;
        return w.g(x,y,z,0)?new ul(bA==223?8640:BUCKET,1,0):null;
    }
    public void a(rv w,int x,int y,int z){w.a(x,y,z,bA,5);}
    public void a(rv w,int x,int y,int z,int neighbor){w.a(x,y,z,bA,5);}
    // Keep source, falling and flowing levels in one ID so old saved lakes stay valid.
    public void a(rv w,int x,int y,int z,Random r){
        if(w.I||w.a(x,y,z)!=bA)return;
        int level=w.e(x,y,z);
        if(level!=0){
            int next=9;
            if(w.a(x,y+1,z)==bA)next=8;
            else for(int i=0;i<4;i++){
                int u=x+DX[i],v=z+DZ[i];
                if(w.a(u,y,v)==bA)next=Math.min(next,(w.e(u,y,v)&7)+1);
            }
            if(next>=8&&w.a(x,y+1,z)!=bA){w.g(x,y,z,0);return;}
            if(level!=next){w.d(x,y,z,bA,next);level=next;w.a(x,y,z,bA,5);}
        }else if(bA==224&&w.v>0&&r.nextInt(150)==0)emerge(w,x,y,z,r.nextInt(4));
        if(y>1&&w.a(x,y-1,z)==0){w.d(x,y-1,z,bA,8);return;}
        if(level!=0&&w.a(x,y-1,z)==bA)return;
        int side=(level&7)+1;
        if(side<=7)for(int i=0;i<4;i++){
            int u=x+DX[i],v=z+DZ[i];
            if(w.a(u,y,v)==0)w.d(u,y,v,bA,side);
        }
    }
    static boolean emerge(rv w,int x,int y,int z,int kind){
        if(w.v==0||w.a(x,y,z)!=ID||w.e(x,y,z)!=0||y>123||w.a(x,y+1,z)!=0||
           w.a(x+.5,y+1,z+.5,32)==null||w.a(tb.class,rp.b(x-12,y-6,z-12,x+13,y+8,z+13)).size()>=6)return false;
        wd mob=kind==0?new gz(w):kind==1?new se(w):kind==2?new adn(w):new abq(w);
        mob.c(x+.5,y+1.01,z+.5,0,0);
        if(!w.a(mob,mob.y).isEmpty())return false;
        mob.s=.38;mob.r=(kind%2==0?.23:-.23);mob.t=(kind<2?.23:-.23);
        if(!w.a(mob))return false;
        w.a(mob,"random.splash",1,.7f);return true;
    }
    static void freeze(sz p){
        double[] pos=trapped.get(p);
        if(pos==null||Math.abs(pos[0]-p.o)>1||Math.abs(pos[1]-p.p)>1||Math.abs(pos[2]-p.q)>1)return;
        p.r=p.s=p.t=0;p.cb=p.cc=0;p.ce=false;
        p.d(pos[0],pos[1],pos[2]);
    }
    static class Lock extends ud {
        Lock(){super(22);a("potion.redlake");}
        public boolean a(int left,int level){return true;}
        public void a(wd victim,int level){if(victim instanceof sz)freeze((sz)victim);}
    }
    public void a(rv w,int x,int y,int z,kj entity){
        if(w.I||!(entity instanceof sz)||entity.y.b>=y+1-zp.d(w.e(x,y,z)))return;
        sz p=(sz)entity;
        if(bA==223){SCPLegacy.status(p,ud.l,40,1);return;}
        if(p.aW.d||!p.G())return;
        if(!p.a(lock)||!trapped.containsKey(p)||p.g(trapped.get(p)[0],trapped.get(p)[1],trapped.get(p)[2])>1)trapped.put(p,new double[]{p.o,p.p,p.q});
        freeze(p);p.a(new ade(22,3,0));
        if(!p.a(ud.q)||p.b(ud.q).b()<180)p.a(new ade(ud.q.H,200,0));
        if(!p.a(ud.u)||p.b(ud.u).b()<180)p.a(new ade(ud.u.H,200,0));
        p.a(je.l,1);
    }
}
