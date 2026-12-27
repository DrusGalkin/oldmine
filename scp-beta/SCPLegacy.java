import java.util.*;

final class SCPLegacy {
    static boolean immune(SCPMobs.Creature c,je source,int damage){
        kj hit=source.a();
        switch(c.type){
            case CAIN:
                if(hit instanceof wd&&hit!=c){
                    hit.a(je.l,damage);
                    if(hit instanceof sz)((sz)hit).b("SCP-073: Пожалуйста, не делайте так. Мне больно.");
                }
                return true;
            case CHILD:
                if(hit instanceof wd)((wd)hit).a(new ade(ud.u.H,400,2));
                return true;
            case SHADOW:case SLEEP:case PERIPHERAL:case EYE472:case BELLS:
            case RANCH:case ORGANIC:case OLD:case SHY:return true;
            case WANDERER:
                if(hit instanceof wd){hit.a(je.l,Math.min(10,damage));c.k.a(c,"random.hurt",1,.7f);}
                return true;
            case ROBOT:if(hit instanceof sz&&c.owner.equals(((sz)hit).aD))return true;break;
            default:break;
        }
        return false;
    }
    static boolean looking(sz p,kj c,double minimum){
        if(p==null||!p.G()||!p.i(c))return false;
        ax look=p.h(1);
        double dx=c.o-p.o,dy=c.y.b+c.J*.65-p.p-p.B(),dz=c.q-p.q;
        return dx*look.a+dy*look.b+dz*look.c>minimum*Math.sqrt(dx*dx+dy*dy+dz*dz);
    }
    static boolean glasses(sz p){return p!=null&&p.as.b[3]!=null&&p.as.b[3].c==SCPExtras.IR;}
    static boolean click(SCPMobs.Creature c,sz p){
        ul hand=p.aj();int id=hand==null?0:hand.c;
        switch(c.type){
            case PERIPHERAL:case BELLS:
                if(id!=SCPExtras.ARC)return false;
                c.k.a("largeexplode",c.o,c.p+.5,c.q,0,0,0);c.v();hand.a(1,p);return true;
            case DOCTOR:
                if(id!=8609)return false;
                p.b("SCP-049: Лечение завершено.");p.f(ud.u.H);p.f(ud.t.H);p.f(ud.d.H);p.f(ud.f.H);p.f(25);return true;
            case ROBOT:
                if(!c.owner.isEmpty()&&!c.owner.equals(p.aD))return false;
                if(id==SCPExtras.WRENCH||id==8659){
                    c.owner=p.aD;c.e(id==8659?30:10);if(id!=8659)hand.a(1,p);c.k.a(c,"random.click",1,1);
                    p.b("SCP-629: Спасибо за ремонт!");return true;
                }
                if(c.owner.isEmpty()){p.b("SCP-629: Мне нужен гаечный ключ.");return true;}
                if(id==267||id==0&&c.armed){
                    if(c.armed){SCPExtras.give(p,new ul(267,1,0));c.armed=false;}
                    else{p.as.a(p.as.c,1);c.armed=true;}
                    c.bn=c.armed?"/scpb/629.png":"/scpb/629UnArmed.png";return true;
                }
                c.stay=!c.stay;c.ar=null;c.a((qu)null);p.b(c.stay?"SCP-629 ждёт.":"SCP-629 следует за вами.");return true;
            case SOLDIER:
                if(id==331){c.owner=p.aD;p.as.a(p.as.c,1);c.k.a(c,"random.click",1,1);return true;}
                if(c.owner.equals(p.aD)){c.stay=!c.stay;return true;}return false;
            case BUTLER:SCPExtras.menu(p,662,c);return true;
            case REPTILE:
                if(id==265){c.e(12);p.as.a(p.as.c,1);return true;}return false;
            default:return false;
        }
    }
    static void strike(SCPMobs.Creature c,kj victim,float range,int damage){
        if(c.k.v>0&&victim!=null&&victim.G()&&c.bF<=0&&c.d(victim)<range&&c.i(victim)){
            victim.a(je.a(c),damage);c.bF=20;
        }
    }
    static int count(rv w,double x,double y,double z,int r,SCPMobs.Kind kind){
        int count=0;
        for(Object obj:w.a(SCPMobs.Creature.class,rp.b(x-r,y-r,z-r,x+r,y+r,z+r)))
            if(((SCPMobs.Creature)obj).type==kind&&((kj)obj).G())count++;
        return count;
    }
    static boolean spawn(rv w,int x,int y,int z,SCPMobs.Kind kind){
        if(y<1||y+kind.height>127)return false;
        SCPMobs.Creature m=new SCPMobs.Creature(w,kind);
        m.c(x+.5,y+.03,z+.5,m.U.nextInt(360),0);
        return w.a(m,m.y).isEmpty()&&w.a(kj.class,m.y).isEmpty()&&w.a(m);
    }
    static void around(wd c,int x,int y,int z,SCPMobs.Kind kind,int max){
        if(count(c.k,x,y,z,10,kind)>=max)return;
        for(int i=0;i<8;i++){
            int u=x+c.U.nextInt(7)-3,v=z+c.U.nextInt(7)-3;
            if(PocketMaze.safe(c.k,u,y,v)&&spawn(c.k,u,y,v,kind))break;
        }
    }
    static void repel(SCPMobs.Creature c,sz p){
        double dist=Math.max(.5,c.d(p));c.ar=null;c.a((qu)null);
        c.r=(c.o-p.o)*.45/dist;c.t=(c.q-p.q)*.45/dist;c.ce=c.A;
    }
    static void status(wd p,ud effect,int ticks,int strength){
        if(!p.a(effect)||p.b(effect).b()<ticks/2)p.a(new ade(effect.H,ticks,strength));
    }
    static final class Jet {
        double x,y,z,dx,dy,dz;
        int life=34;
        Jet(SCPMobs.Creature c,sz p){
            x=c.o;y=c.y.b+1;z=c.q;
            dx=p.o-x;dy=p.y.b+.9-y;dz=p.q-z;
            double length=Math.max(.01,Math.sqrt(dx*dx+dy*dy+dz*dz));
            dx*=.55/length;dy*=.55/length;dz*=.55/length;
        }
        boolean advance(SCPMobs.Creature c,sz player){
            rv w=c.k;
            for(int i=0;i<3;i++){
                x+=dx/3;y+=dy/3;z+=dz/3;
                if(w.g((int)Math.floor(x),(int)Math.floor(y),(int)Math.floor(z))){
                    w.a("largesmoke",x,y,z,0,.03,0);return false;
                }
                w.a("splash",x,y,z,dx*.2,dy*.2,dz*.2);
                if(player!=null&&Math.abs(player.o-x)<.48&&Math.abs(player.q-z)<.48&&Math.abs(player.y.b+.9-y)<1){
                    player.a(je.a(c),2);
                    if(player.as.b[3]==null||player.as.b[3].c!=8620)SCPFacility.splash(w,player);
                    return false;
                }
            }
            return --life>0;
        }
    }
    static boolean tick(SCPMobs.Creature c){
        rv w=c.k;int age=c.ticks;
        int x=(int)Math.floor(c.o),y=(int)Math.floor(c.y.b),z=(int)Math.floor(c.q);
        sz p=w.a(c,16D);
        boolean danger=p!=null&&p.G()&&!p.aW.a&&w.v>0;
        switch(c.type){
            case DOG:case CHILD:
                if(danger&&age%10==1&&looking(p,c,.975)){
                    if(c.type==SCPMobs.Kind.DOG)p.a(je.l,6);
                    else status(p,ud.k,144,0);
                }
                break;
            case CAIN:case ABLE:
                if(c.type==SCPMobs.Kind.CAIN&&age%5==1){
                    int id=w.a(x,y-1,z);if(id==2||id==60)w.g(x,y-1,z,3);
                    id=w.a(x,y,z);if(id==31||id==37||id==38||id==59||id==6)w.g(x,y,z,0);
                }
                SCPMobs.Creature enemy=c.nearby(c.type==SCPMobs.Kind.CAIN?SCPMobs.Kind.ABLE:SCPMobs.Kind.CAIN);
                if(enemy!=null){c.ar=enemy;strike(c,enemy,2,6);}
                if(c.type==SCPMobs.Kind.ABLE&&c.ar!=null&&c.ar.G()&&c.z&&c.d(c.ar)>2&&c.d(c.ar)<6&&age%20==1){
                    c.s=.4;c.r=(c.ar.o-c.o)*.12;c.t=(c.ar.q-c.q)*.12;
                }
                break;
            case SHADOW:
                if(danger&&c.d(p)<5&&c.i(p))status(p,ud.q,40,0);
                if(age%4==0)w.a("largesmoke",c.o,c.p+1,c.q,0,.03,0);
                return SCPThreats.shadow(c,p);
            case PERIPHERAL:
                if(p!=null&&looking(p,c,.68)){
                    if(age%20==1)w.a(c,"scpb.rustle",1,1);
                    c.exposure++;repel(c,p);if(danger&&c.exposure>1500)strike(c,p,2,4);return true;
                }
                break;
            case BELLS:
                if(p!=null){
                    boolean seen=looking(p,c,.72);
                    c.bn=seen?"/scpb/513B.png":"/scpb/513.png";
                    if(seen){repel(c,p);return true;}
                    if(age%100==0&&c.d(p)>7)PocketMaze.follow(c,p);
                }
                break;
            case SLEEP:
                c.bn=glasses(p)?"/scpb/966.png":"/scpb/966Invis.png";
                if(danger&&c.d(p)<6&&c.i(p)&&age%40==0)status(p,ud.f,100,0);
                break;
            case EYE472:
                c.stop();
                if(p!=null&&c.d(p)<9&&age%20==1){
                    if(looking(p,c,.9)){
                        c.exposure=Math.min(100,c.exposure+5);
                        w.a(c,c.exposure>=40?"scpb.whispers":"scpb.heartbeat",1,1);
                        if(danger){
                            status(p,ud.d,60,1);
                            if(c.exposure>=20)status(p,ud.k,120,0);
                            if(c.exposure>=40)status(p,ud.q,80,0);
                            if(c.exposure>=60)status(p,ud.a[28],200,0);if(c.exposure>=80)p.a(je.l,2);
                        }
                    }else c.exposure=Math.max(0,c.exposure-5);
                }
                return true;
            case RANCH:
                if(age%10==1)for(Object obj:w.a(wd.class,c.y.b(16,6,16))){
                    wd animal=(wd)obj;
                    if((animal instanceof py||animal instanceof bx||animal instanceof mx||animal instanceof ni)&&c.d(animal)>2){
                        animal.r+=(c.o-animal.o)*.035;animal.t+=(c.q-animal.q)*.035;
                        if(animal.A&&animal.z)animal.s=.42;
                    }
                }
                c.u=c.v=0;c.stop();return true;
            case ORGANIC:c.stop();return true;
            case FIRE:
                if(c.A()){if(age%10==0)c.a(je.l,3);return false;}
                if(age%2==0)w.a("flame",c.o+c.U.nextDouble()-.5,c.p+c.U.nextDouble()*2,c.q+c.U.nextDouble()-.5,0,.04,0);
                if(age%20==1&&w.a(x,y,z)==0&&w.g(x,y-1,z))w.g(x,y,z,51);
                break;
            case WANDERER:
                if(age%40==1){
                    int u=x+c.U.nextInt(5)-2,v=z+c.U.nextInt(5)-2;
                    int h=y+c.U.nextInt(3)-1,id=w.a(u,h,v);
                    if(id==5||id==20||id==4||id==45||id==98||id==191||id>=200&&id<=203){
                        w.f(2001,u,h,v,id);w.g(u,h,v,0);
                    }
                }
                break;
            case HUMAN:
                if(c.vermin&&danger&&age%20==1&&c.d(p)<2)status(p,ud.a[SCPEffects.VERMIN],220,0);
                if(c.vermin&&age%100==1)around(c,x,y,z,SCPMobs.Kind.RAT,12);
                break;
            case PIPE:
                c.bn=c.bz<c.type.health/2?"/scpb/015BossPhaseHalf.png":"/scpb/015.png";
                if(age%4==0)w.a("smoke",c.o,c.p+1,c.q,0,.04,0);
                if(danger&&age%(c.bz<30?40:60)==1&&c.i(p)){
                    c.jet=new Jet(c,p);w.a(c,"random.click",1,.6f);
                }
                if(c.jet!=null&&!c.jet.advance(c,danger?p:null))c.jet=null;
                break;
            case SOLDIER:case ROBOT:case BUTLER:
                if(c.owner.isEmpty())break;
                if(c.stay){c.stop();return true;}
                sz owner=w.a(c.owner);if(owner==null)return false;
                if(c.armed||c.type==SCPMobs.Kind.SOLDIER){
                    for(Object obj:w.a(tb.class,c.y.b(8,4,8))){
                        kj target=(kj)obj;if(!target.G()||!c.i(target))continue;
                        c.ar=target;strike(c,target,2,6);return false;
                    }
                }
                if(c.d(owner)>12&&PocketMaze.follow(c,owner))return true;
                if(c.d(owner)<2.5){c.stop();c.ar=null;return true;}
                c.ar=owner;break;
            case MERC:
                if(age>1200){c.v();return true;}
                for(Object obj:w.a(tb.class,c.y.b(12,5,12))){
                    kj m=(kj)obj;if(m.G()&&c.i(m)){c.ar=m;strike(c,m,12,10);break;}
                }break;
            default:break;
        }
        return false;
    }
}
