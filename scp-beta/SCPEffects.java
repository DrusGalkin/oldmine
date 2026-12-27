import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.GL11;

final class SCPEffects extends lf {
    static final SCPEffects panel=new SCPEffects();
    static final int DARK=24,PLAGUE=25,SHAKE=26,STICKY=27,BLOOD=28,BONE=29,VERMIN=30,CONTROL=31;
    static final class Extra extends ud {
        Extra(int id){super(id);a("potion."+SCPCommands.types[id]);}
        public boolean a(int left,int level){return true;}
        public void a(wd victim,int level){
            int ticks=victim.b(this).b();
            switch(H){
                case STICKY:victim.r*=.36;victim.t*=.36;if(victim.s>0)victim.s*=.5;break;
                case SHAKE:victim.r+=.032*Math.sin(ticks*2);victim.t+=.032*Math.cos(ticks*2);break;
                case CONTROL:victim.cb=victim.cc=0;victim.r=victim.t=0;victim.ce=false;break;
                case BLOOD:if(ticks%80==0&&!victim.k.I){
                    victim.k.a(victim,"scpb.heartbeat",.6f,1);
                    if(victim.bz>1)victim.a(je.l,1);
                }break;
                case VERMIN:if(!victim.k.I&&ticks%100==0)SCPLegacy.around(victim,(int)Math.floor(victim.o),(int)Math.floor(victim.y.b),(int)Math.floor(victim.q),SCPMobs.Kind.RAT,12);break;
                case BONE:if(ticks%10==0)victim.k.a("smoke",victim.o,victim.p,victim.q,0,.03,0);break;
            }
        }
    }
    static void register(){
        for(int i=DARK;i<32;i++){
            if(ud.a[i]!=null)throw new IllegalStateException("Effect "+i+" occupied");
            new Extra(i);
        }
    }
    static void apply(sz p,int id,int ticks,int level){
        if(id==6||id==7){
            ud.a[id].a(p,Math.min(5,level));ticks=1;
        }
        if(id==PLAGUE)for(ud part:new ud[]{ud.u,ud.d,ud.t,ud.f})p.a(new ade(part.H,ticks,level));
        p.a(new ade(id,ticks,level));
    }
    static void cure(sz p){
        for(int id:new int[]{2,4,9,15,17,18,19,20,21,22,24,25,26,27,28,30,31})p.f(id);
    }
    static String time(int ticks){
        if(ticks>1200000)return "--:--";
        int sec=(ticks+19)/20;
        return sec/60+":"+(sec%60<10?"0":"")+sec%60;
    }
    static final String[] roman={""," II"," III"," IV"," V"," VI"," VII"," VIII"," IX"," X"};
    static final int[] icons={0,0,1,2,3,4,6,6,10,9,7,14,15,16,8,13,12,17,5,6,14,2,1,3,13,6,9,1,7,4,17,13};
    static boolean bad(int id){return (0x000e8294&(1<<id))!=0||id==7||id==9||id>=20&&id!=BONE;}
    void draw(Minecraft mc,sz p,int width,int height){
        if(p.bR.isEmpty())return;
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GL11.glDisable(GL11.GL_DEPTH_TEST);GL11.glDisable(GL11.GL_LIGHTING);
        if(p.a(ud.q)||p.a(ud.a[DARK])){
            int ticks=p.b(p.a(ud.a[DARK])?ud.a[DARK]:ud.q).b();
            int alpha=(int)((138+34*Math.sin(ticks*.11))*Math.min(1,ticks/30f));
            if(p.a(SCPLake.lock))alpha=225;
            a(0,0,width,height,alpha<<24);
        }
        if(p.a(ud.u)||p.a(ud.a[BLOOD])||p.a(Anomalies.crystal)){
            int tint=p.a(Anomalies.crystal)?0x72dfff:p.a(ud.u)?0x8ac141:0xbd1120;
            int edge=Math.min(width,height)/10;
            a(0,0,width,edge,0x50000000|tint,tint);
            a(0,height-edge,width,height,tint,0x50000000|tint);
        }
        int count=0;
        for(int i=1;i<32;i++)if(ud.a[i]!=null&&p.a(ud.a[i])&&p.b(ud.a[i]).b()>0)count++;
        int rows=Math.max(1,(height-54)/24),n=0;
        boolean compact=count>rows;
        for(int id=1;id<32;id++){
            if(ud.a[id]==null||!p.a(ud.a[id]))continue;
            ade status=p.b(ud.a[id]);int left=status.b();
            if(left<=0)continue;
            int x=5+n/rows*58,y=5+n%rows*24;n++;
            int color=bad(id)?0xffad6c:0x97e9f4;
            int icon=icons[id],level=status.c();
            String title=SCPCommands.labels[id]+(level<roman.length?roman[level]:" "+(level+1));
            String clock=time(left);
            int w=compact?56:Math.max(84,mc.q.a(title)+30);
            a(x,y,x+w,y+22,0xc412151c);
            a(x,y,x+2,y+22,0xff000000|color);
            GL11.glColor4f(1,1,1,1);GL11.glEnable(GL11.GL_TEXTURE_2D);
            GL11.glBindTexture(GL11.GL_TEXTURE_2D,mc.p.b("/scpb/effects.png"));
            b(x+3,y+2,18*(icon%8),198+18*(icon/8),18,18);
            mc.q.a(compact?"x"+(level+1):title,x+24,y+3,color);
            mc.q.a(clock,x+24,y+13,left<100&&left%20<10?0xff785c:0xe1e6ea);
        }
        GL11.glPopAttrib();
    }
}
