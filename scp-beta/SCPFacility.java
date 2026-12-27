import java.util.*;

final class SCPFacility {
    static ax eyes(sz p){return ax.a(p.o,p.p+p.B(),p.q);}
    static final int CACTUS=228,LEAVES=229,PLANKS=230;
    // Vanilla flower geometry supplies crossed, alpha-tested faces and no collision.
    static final class Sapling extends ms implements forge.ITextureProvider {
        Sapling(int id,int icon){
            super(id,icon);a("scpBeta"+id);c(0f);a(lr.g);
            a(.1f,0,.1f,.9f,.8f,.9f);
        }
        public String getTextureFile(){return "/scpb/SCPblox.png";}
        public boolean g(rv w,int x,int y,int z){return b_(w.a(x,y-1,z));}
        public void a(rv w,int x,int y,int z,Random rng){
            if(w.I)return;
            super.a(w,x,y,z,rng);
            if(w.a(x,y,z)!=bA||y>=127||w.n(x,y+1,z)<9||rng.nextInt(7)!=0)return;
            if((w.e(x,y,z)&8)==0)w.f(x,y,z,8);
            else tree(w,x,y,z);
        }
        public boolean b(rv w,int x,int y,int z,sz p){return SCPRooms.use(bA,w,x,y,z,p);}
    }
    static final class Leaves extends mod_SCPBeta.Machine {
        Leaves(int id,int icon){super(id,icon);c(.2f);a(lr.g);}
        public boolean b(){return false;}
        public boolean a(){return false;}
    }
    static void register(){
        for(int i=228;i<=230;i++)if(lr.m[i]!=null||sv.f[i]!=null)throw new IllegalStateException("SCP block "+i);
        mod_SCPBeta.block(CACTUS,67,"Кактус-мина SCP-822");
        mod_SCPBeta.block(LEAVES,1,"Листья SCP-143");
        mod_SCPBeta.block(PLANKS,2,"Доски SCP-143");
        mod_SCPBeta.recipe(PLANKS,4,"L",'L',222);
    }
    static void splash(rv w,sz player){
        ud[] effects={ud.q,ud.s,ud.k,ud.f,ud.d,ud.t,ud.u,ud.k,ud.i};
        ud effect=effects[player.U.nextInt(effects.length)];
        player.a(new ade(effect.H,200,0));
        for(int n=0;n<12;n++)w.a("splash",player.o+player.U.nextDouble()-.5,player.y.b+1,player.q+player.U.nextDouble()-.5,0,.1,0);
    }
    static boolean tree(rv w,int x,int y,int z){
        if(y>121)return false;
        for(int h=1;h<=5;h++){
            int r=h<3?0:h==5?1:2;
            for(int i=-r;i<=r;i++)for(int j=-r;j<=r;j++){
                if(i*i+j*j>5)continue;
                int id=w.a(x+i,y+h,z+j);
                if(id!=0&&id!=18&&id!=31&&id!=LEAVES)return false;
            }
        }
        for(int h=0;h<=5;h++){
            int r=h<3?0:h==5?1:2;
            for(int i=-r;i<=r;i++)for(int j=-r;j<=r;j++)
                if(i*i+j*j<=5)w.g(x+i,y+h,z+j,h<5&&i==0&&j==0?222:LEAVES);
        }
        return true;
    }
    static boolean spawner(rv w,int x,int y,int z,int id,Random rng){
        SCPMobs.Kind kind=id==211?SCPMobs.Kind.VASE:id==212?SCPMobs.Kind.ABLE:SCPMobs.Kind.BELLS;
        if(SCPLegacy.count(w,x,y,z,id==212?24:12,kind)>=(id==211?6:1))return false;
        for(int n=0;n<14;n++){
            int u=x+(n==0?0:rng.nextInt(7)-3),v=z+(n==0?0:rng.nextInt(7)-3);
            int h=n==0?y+1:y;
            if(w.g(u,h-1,v)&&SCPLegacy.spawn(w,u,h,v,kind)){
                if(id!=211)w.a(x+.5,y+.5,z+.5,id==212?"scpb.stonedooropen":"scpb.cowbell",1,1);
                return true;
            }
        }
        return false;
    }
    static boolean timed(int id){return id==207||id==211||id==212||id==215||id==219;}
    static int delay(int id){return id==211?200:id==212?600:id==219?180:id==207?100:20;}
    static void tick(rv w,int x,int y,int z,int id,Random rng){
        if(w.I||id!=w.a(x,y,z))return;
        if(id==CACTUS){
            int stage=w.e(x,y,z);if(stage<15)w.f(x,y,z,stage+1);
            return;
        }
        if(!timed(id))return;
        w.a(x,y,z,id,delay(id));
        sz p=w.a(x+.5,y+.5,z+.5,id==207?2.5:16D);
        if(p==null)return;
        if(id==211||id==212){if(w.v>0)spawner(w,x,y,z,id,rng);return;}
        if(id==219){w.a(x+.5,y+.5,z+.5,"scpb.scp789j",.55f,1);return;}
        if(p.aW.a)return;
        if(id==207){
            if(w.a(x,y+1,z)==0&&p.y.b>=y&&p.y.b<y+2&&Math.abs(p.o-x-.5)<1&&Math.abs(p.q-z-.5)<1){
                p.a(new ade(ud.d.H,100,2));p.a(je.l,1);
                w.a(p,"scpb.munch",.75f,.8f);
            }
        }else if(id==215){
            ax look=p.h(1);double dx=x+.5-p.o,dy=y+.5-p.p-p.B(),dz=z+.5-p.q;
            double range=Math.sqrt(dx*dx+dy*dy+dz*dz);
            if(range>0&&(dx*look.a+dy*look.b+dz*look.c)>.986*range){
                for(int n=1;n<range*2-1;n++){
                    double t=n/(range*2);
                    if(w.g((int)Math.floor(p.o+t*dx),(int)Math.floor(p.p+p.B()+t*dy),(int)Math.floor(p.q+t*dz)))return;
                }
                p.a(je.l,2);
            }
        }
    }
    static void touch(rv w,int x,int y,int z,int id,kj mob){
        if(w.I||!(mob instanceof wd)||!mob.G())return;
        if(id==LEAVES)mob.a(je.g,1);
        if(id==219&&mob instanceof sz){
            ((wd)mob).a(new ade(ud.k.H,120,0));mob.a(je.l,2);
        }
        if(id==CACTUS&&w.a(x,y,z)==id){
            if(w.e(x,y,z)<15){mob.a(je.g,1);return;}
            if(mob instanceof sz&&((sz)mob).aW.d)return;
            w.g(x,y,z,0);w.a(null,x+.5,y+.5,z+.5,3f);
        }
    }
}
