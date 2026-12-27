final class SCPThreats {
    static boolean heart(SCPMobs.Creature c,sz target){
        if(c.ticks%55==1||c.ticks%55==11)c.k.a(c,"scpb.heartbeat",1,.95f);
        if(c.cooldown>0)c.cooldown--;
        if(c.face!=null){
            sz p=c.face;
            if(--c.grip>0&&p.G()&&p.k==c.k&&c.d(p)<3&&c.k.v>0){
                ax look=p.h(1);
                double x=p.o+look.a*.61,y=p.p+p.B()+look.b*.61-.28,z=p.q+look.c*.61;
                if(c.k.a(c,rp.b(x-.35,y,z-.35,x+.35,y+.71,z+.35)).isEmpty()){
                    c.stop();c.s=0;c.c(x,y,z,p.u+180,-p.v);
                    if(c.grip==12)p.a(je.a(c),2);
                    return true;
                }
            }
            c.face=null;c.cooldown=36;c.s=.19;c.r=-.2*Math.sin(Math.toRadians(p.u));c.t=.2*Math.cos(Math.toRadians(p.u));
            return true;
        }
        if(target==null||!target.G()||c.k.v==0||target.aW.a){c.flight=0;return false;}
        double dx=target.o-c.o,dz=target.q-c.q,range=Math.sqrt(dx*dx+dz*dz);
        if(c.flight>0){
            c.flight--;
            if(range<1.1&&Math.abs(target.p+target.B()-c.p-.28)<.84&&c.i(target)){
                c.face=target;c.grip=26;c.flight=0;c.stop();c.s=0;target.a(je.a(c),6);
            }
            return true;
        }
        if(c.cooldown==0&&c.z&&range<6&&Math.abs(c.y.b-target.y.b)<1.5&&c.i(target)){
            c.ar=target;c.a(target,180,90);c.flight=12;c.cooldown=30;
            c.cb=c.cc=0;c.ce=false;c.s=.52;c.r=dx*.153;c.t=dz*.153;
            c.k.a(c,"mob.spider",.8f,1.3f);
            return true;
        }
        return false;
    }
    static void stairs(SCPMobs.Creature c,sz p){
        int x=(int)Math.floor(c.o),y=(int)Math.floor(c.y.b),z=(int)Math.floor(c.q);
        if(c.ticks%5==1)for(int u=x-2;u<=x+2;u++)for(int h=Math.max(1,y-2);h<=Math.min(127,y+3);h++)
            for(int v=z-2;v<=z+2;v++){
                int id=c.k.a(u,h,v);
                if(id!=50&&id!=76&&id!=89&&id!=91&&id!=51&&id!=216)continue;
                int meta=c.k.e(u,h,v);
                c.k.f(2001,u,h,v,id|(meta<<8));
                lr.m[id].g(c.k,u,h,v,meta);
                c.k.g(u,h,v,0);
            }
        c.M=0;
        if(p!=null&&c.k.v>0&&c.i(p)){
            c.ar=p;c.cg=1.15f;
            if(p.y.b>c.y.b+.5)c.s=.24;
            else if(p.y.b<c.y.b-.6)c.s=-.2;
            else c.s=0;
        }else{c.cg=.3f;c.s=0;}
    }
    static boolean bright(rv w,int x,int y,int z){
        return w.k()&&w.l(x,y,z)||w.b(rf.b,x,y,z)>6;
    }
    static boolean vanish(SCPMobs.Creature c,int x,int y,int z){
        rv w=c.k;
        if(y<1||y>124||!w.d(x,y,z)||bright(w,x,y,z)||!PocketMaze.safe(w,x,y,z)
            ||w.a(x,y+2,z)!=0||!w.a(c,rp.b(x+.05,y,z+.05,x+.95,y+2.12,z+.95)).isEmpty())return false;
        w.a(c,"scpb.stairs",.65f,.7f);
        for(int i=0;i<16;i++)w.a("largesmoke",c.o,c.p+c.U.nextDouble()*2,c.q,0,.03,0);
        PocketMaze.move(c,x,y,z);c.a((qu)null);c.ar=null;
        return true;
    }
    static boolean shadow(SCPMobs.Creature c,sz p){
        int x=(int)Math.floor(c.o),y=(int)Math.floor(c.y.b),z=(int)Math.floor(c.q);
        if(c.cooldown>0)c.cooldown--;
        if(bright(c.k,x,y,z)){
            c.ar=null;c.stop();c.a((qu)null);
            if(c.ticks%10==1){
                for(int n=0;n<40;n++){
                    int u=x+c.U.nextInt(21)-10,v=z+c.U.nextInt(21)-10;
                    for(int h=0;h<=8;h++){
                        if(vanish(c,u,y+(h%2==0?h/2:-(h+1)/2),v)){c.cooldown=50;return true;}
                    }
                }
            }
            return true;
        }
        if(p!=null&&c.k.v>0&&!p.aW.a&&c.i(p)){
            c.ar=p;
            if(c.cooldown==0&&c.d(p)>5){
                c.cooldown=60;
                for(int n=0;n<20;n++){
                    double a=Math.toRadians(p.u)+(c.U.nextDouble()-.5)*2;
                    if(vanish(c,(int)Math.floor(p.o+Math.sin(a)*3),(int)Math.floor(p.y.b),(int)Math.floor(p.q-Math.cos(a)*3)))break;
                }
            }
        }
        return false;
    }
}
