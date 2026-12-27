import java.util.Random;
import forge.ITextureProvider;

final class SCPFauna {
    static final int WOOL=226, PILLAR=227;
    static ud electric;
    static void register(){
        if(lr.m[WOOL]!=null||lr.m[PILLAR]!=null||ud.a[21]!=null)throw new IllegalStateException("SCP fauna IDs");
        electric=new Shock();
        Wool wool=new Wool();ModLoader.RegisterBlock(wool);
        ModLoader.AddName(wool,"Электрическая шерсть SCP-594");
        Pillar pillar=new Pillar();ModLoader.RegisterBlock(pillar);
        ModLoader.AddName(pillar,"Столб пепла SCP-273");
    }
    static class Shock extends ud {
        Shock(){super(21);a("potion.electric");}
        public boolean a(int left,int level){return true;}
        public void a(wd victim,int level){
            if(level>0&&!victim.k.I)victim.a(je.l,level);
            victim.s=.01*level;victim.t=-.1*level;
            victim.k.a("reddust",victim.o,victim.p+.5,victim.q,1,.8,.1);
        }
    }
    static class Wool extends lr implements ITextureProvider {
        Wool(){super(WOOL,64,lr.m[35].bN);a("scpElectricWool");c(.8f);}
        public String getTextureFile(){return "/scpb/SCPblox.png";}
        public boolean g(){return true;}
        public boolean b(adg w,int x,int y,int z,int side){return true;}
        public boolean e(rv w,int x,int y,int z,int side){return side==0;}
        public void a(rv w,int x,int y,int z,sz p){
            if(!w.I&&(p.aj()==null||p.aj().c!=8601))p.a(new ade(21,10,p.aj()==null?1:0));
        }
        public void b(rv w,int x,int y,int z,kj entity){
            if(!w.I&&entity instanceof sz){
                sz p=(sz)entity;
                if(p.as.b[3]!=null&&p.as.b[3].c==306)p.a(new ade(21,100,1));
            }
        }
    }
    static boolean shear(SCPMobs.Creature c,sz p){
        ul hand=p.aj();
        if(hand==null||hand.c!=359||c.wool>0)return false;
        if(!c.k.I){
            c.wool=1+c.U.nextInt(999);c.bn="/scpb/"+c.skin()+".png";
            for(int i=1+c.U.nextInt(3);i>0;i--)c.a(new ul(WOOL,1,0),1f);
            hand.a(1,p);
            if(p.as.b[2]==null||p.as.b[2].c!=8621)p.a(new ade(21,35,0));
            c.k.a(c,"mob.sheep",1,1);
        }
        return true;
    }
    static boolean feed(SCPMobs.Creature c,sz p){
        ul food=p.aj();if(food==null)return false;
        int value,duration;String line;
        switch(food.c){
            case 282:case 260:case 297:value=7000;duration=600;line="Спасибо за еду!";break;
            case 322:case 354:value=15000;duration=1200;line="Невероятно вкусно! Спасибо!";break;
            case 320:case 364:case 366:case 350:value=7000;duration=600;line="Как вкусно!";break;
            case 319:case 363:case 365:case 349:value=2000;duration=200;line="Фу! Даже не приготовил!";break;
            case 367:value=-2000;duration=0;line="Гадость!";break;
            case 357:case 360:value=2000;duration=400;line="Ням-ням!";break;
            case 8607:value=45000;duration=2400;line="Надеюсь, я не растолстею!";break;
            default:return false;
        }
        if(!c.k.I){
            c.hunger=Math.max(0,c.hunger+value);
            if(value>0&&c.hunger>=300){c.angry=false;c.ar=null;c.a((qu)null);}
            if(duration>0)p.a(new ade(ud.n.H,duration,food.c==8607?1:0));
            else p.X=Math.max(p.X,400);
            p.as.a(p.as.c,1);
            p.b("SCP-273: "+line);
        }
        return true;
    }
    static void ashTick(SCPMobs.Creature c){
        if(c.hunger>0)c.hunger--;
        sz player=c.k.a(c,16D);
        if(c.hunger==600&&player!=null)player.b("SCP-273: Я голодна!");
        if(c.hunger<300)c.angry=true;
        if(c.hunger==0)c.a(je.f,1);
        if(c.ar!=null&&!c.ar.G()){c.ar=null;c.angry=c.hunger<300;}
    }
    static void ashes(SCPMobs.Creature c){
        rv w=c.k;int x=(int)Math.floor(c.o),y=(int)Math.floor(c.y.b),z=(int)Math.floor(c.q);
        if(y<1||y>126||!SCPRooms.replaceable(w.a(x,y,z),1))return;
        w.g(x,y,z,PILLAR);w.a(c,"fire.ignite",1,1);
        for(int i=0;i<60;i++)w.a("flame",c.o+c.U.nextDouble()-.5,c.p+c.U.nextDouble()*2,c.q+c.U.nextDouble()-.5,0,.03,0);
        for(int i=-2;i<=2;i++)for(int j=-2;j<=2;j++)
            if(w.a(x+i,y,z+j)==0&&w.g(x+i,y-1,z+j)&&c.U.nextInt(3)==0)w.g(x+i,y,z+j,51);
    }
    static class Pillar extends lr implements ITextureProvider {
        Pillar(){super(PILLAR,156,wa.b);a("scpAsh");c(1);a(.65f);a(.23f,0,.23f,.77f,1,.77f);}
        public String getTextureFile(){return "/scpb/SCPblox.png";}
        public boolean a(){return false;}
        public boolean b(){return false;}
        public int a(Random r){return 0;}
        public void a(rv w,int x,int y,int z){w.a(x,y,z,PILLAR,100);}
        public void a(rv w,int x,int y,int z,Random r){
            if(w.I||w.a(x,y,z)!=PILLAR)return;
            int stage=w.e(x,y,z);
            if(stage<2||w.a(x,y+1,z)!=0){
                w.f(x,y,z,Math.min(2,stage+1));w.a(x,y,z,PILLAR,100);return;
            }
            SCPMobs.Creature c=new SCPMobs.Creature(w,SCPMobs.Kind.ASH);
            c.c(x+.5,y+.01,z+.5,r.nextInt(360),0);
            w.g(x,y,z,0);w.a(c);
        }
    }
}
