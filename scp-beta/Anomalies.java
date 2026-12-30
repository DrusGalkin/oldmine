import java.util.ArrayDeque;
import java.util.Map;
import java.util.Random;
import forge.ITextureProvider;

final class Anomalies {
    static final int ICE=210, QUARTZ=217, GRANITE=206, SERUM=8628, WAVES=4;
    static final String SKIN="/scpb/SCP409Overlay.png";
    static Crystal crystal;
    static void register(){
        if(sv.f[SERUM]!=null || ud.a[20]!=null)throw new IllegalStateException("Occupied SCP item/effect ID");
        crystal=new Crystal();
        ModLoader.AddName(new Serum(),"Антидот SCP-009");
        mod_SCPBeta.recipe(SERUM,1,"R","C","G",'R',331,'C',263,'G',20);
    }
    static final class Serum extends sv implements ITextureProvider {
        Serum(){super(SERUM-256);d(41);e(16);a("scp009serum");}
        public String getTextureFile(){return mod_SCPBeta.ATLAS;}
        public boolean a(ul stack,sz p,rv w,int x,int y,int z,int side){
            if(w.a(x,y,z)!=ICE)return false;
            if(w.I)return true;
            Purge job=cleaning.get(w);
            if(job==null){job=new Purge();cleaning.put(w,job);}
            job.erase(w,x,y,z);
            if(!ModLoader.getMinecraftInstance().c.h())p.as.a(p.as.c,1);
            w.a(x+.5,y+.5,z+.5,"random.fizz",.7f,1.3f);
            p.b("Антидот SCP-009 действует. Оставайтесь рядом.");
            clean(w,p);
            return true;
        }
    }
    // Keep an independent frontier per open world. Do not retain unloaded worlds.
    static final java.util.WeakHashMap<rv,Purge> cleaning=new java.util.WeakHashMap<rv,Purge>();
    static final class Purge {
        final ArrayDeque<int[]> queue=new ArrayDeque<int[]>();
        int count;
        void erase(rv w,int x,int y,int z){
            if(w.a(x,y,z)==ICE && w.g(x,y,z,0)){
                queue.add(new int[]{x,y,z});count++;
            }
        }
        void advance(rv w,int budget,long deadline){
            while(!queue.isEmpty()&&budget-->0){
                int[] p=queue.remove();
                // Reverse the growth offsets in both directions. Removal marks a visited cell.
                for(int u=p[0]-1;u<=p[0]+1;u++)for(int v=p[2]-1;v<=p[2]+1;v++){
                    if(!w.d(u,p[1],v))continue;
                    for(int h=Math.max(0,p[1]-3);h<=Math.min(127,p[1]+3);h++)erase(w,u,h,v);
                }
                if(System.nanoTime()>=deadline)break;
            }
        }
    }
    static void clean(rv w,sz player){
        Purge job=cleaning.get(w);
        if(job==null)return;
        job.advance(w,256,System.nanoTime()+3500000L);
        if(job.queue.isEmpty()){
            cleaning.remove(w);
            player.b("SCP-009: удалено блоков льда: "+job.count);
        }
    }
    static void spread(rv w,int x,int y,int z,int id,Random rng){
        if(w.I||w.a(x,y,z)!=id)return;
        // Zero is the old 0.9 metadata. Never restart an entire legacy ice field.
        int generation=w.e(x,y,z)-1;
        if(generation<0)return;
        if(id==ICE){
            if(generation>=WAVES)return;
            // Spend this block's single pulse, including after reloading the world.
            w.f(x,y,z,15);
        }
        for(int i=0;i<100;i++){
            int u=x+rng.nextInt(3)-1,h=y+rng.nextInt(5)-3,v=z+rng.nextInt(3)-1;
            if(h<0||h>=128)continue;
            int block=w.a(u,h,v);
            if(id==ICE){
                if(block==0)w.d(u,h,v,ICE,generation+2);
            }else if(block!=0&&block!=QUARTZ&&block!=GRANITE&&block!=7&&block!=54&&w.b(u,h,v)==null){
                w.d(u,h,v,QUARTZ,1);
            }
        }
    }
    static final class Crystal extends ud {
        Crystal(){super(20);a("potion.scp409");}
        public boolean a(int left,int level){return true;}
        public void a(wd mob,int level){
            mob.r=mob.t=0;
            mob.s=Math.min(0,mob.s);
            mob.cb=mob.cc=0;mob.ce=false;
        }
    }
    static void touch(rv w,int x,int y,int z,kj entity){
        if(w.e(x,y,z)==0)return;
        if(w.I||!(entity instanceof wd)||!entity.G())return;
        wd mob=(wd)entity;
        if(mob instanceof sz){
            sz p=(sz)mob;
            boolean armored=true;
            for(int n=0;n<4;n++){
                ul piece=p.as.b[n];
                if(piece==null||piece.c!=8627-n)armored=false;
            }
            if(armored)return;
            if(!p.a(crystal))p.b("SCP-409: кристаллизация!");
        }
        if(!mob.a(crystal)||mob.b(crystal).b()<150){
            mob.a(new ade(crystal.H,160,0));
            mob.a(new ade(ud.d.H,160,5));
        }
    }
    static void renderers(Map<Class<? extends kj>,px> map){
        SCPMobs.Model infected=new SCPMobs.Model(true);
        for(Class<? extends kj> kind:java.util.Arrays.asList(py.class,mx.class,bx.class,ni.class,ss.class,adj.class,bh.class,sn.class,abq.class)){
            px base=map.get(kind);
            if(base instanceof dt)map.put(kind,new Frozen((dt)base,infected));
        }
    }
    // Preserve vanilla animation, wool, saddle and wolf skins when the effect expires.
    static final class Frozen extends dt {
        final dt normal;String texture;
        final fo infected;
        Frozen(dt normal,fo infected){super(normal.a,normal.f);this.infected=infected;this.normal=normal;g=normal.g;}
        public void a(aam manager){super.a(manager);normal.a(manager);}
        public void a(wd mob,double x,double y,double z,float yaw,float frame){
            texture=mob.a(crystal)?SKIN:mob.a(SCPExtras.clockwork)&&SCPExtras.skin(mob)!=null?"/scpb/SCP"+SCPExtras.skin(mob)+".png":null;
            if(texture==null){normal.a((kj)mob,x,y,z,yaw,frame);return;}
            // The six 217 atlases have their own UV layouts and geometry.
            if(!mob.a(crystal))a=infected;
            try{super.a(mob,x,y,z,yaw,frame);}
            finally{a=normal.a;texture=null;}
        }
        protected boolean a(String url,String fallback){a(texture);return true;}
        protected boolean a(wd mob,int pass,float frame){
            if(pass==0 && mob instanceof bx && !((bx)mob).q()){
                a(normal.b);a(SKIN);return true;
            }
            return false;
        }
    }
}
