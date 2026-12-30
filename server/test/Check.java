import java.net.*;
import java.io.*;

class Check implements AutoCloseable {
    Socket socket;
    DataInputStream in;
    DataOutputStream out;
    void send(vl p)throws Exception{vl.a(p,out);out.flush();}
    <T extends vl>T read(Class<T> type)throws Exception{
        long until=System.currentTimeMillis()+10000;
        while(System.currentTimeMillis()<until){
            vl p=vl.a(in,false);
            if(p==null||p instanceof adw)throw new IOException(p==null?"EOF":((adw)p).a);
            if(p instanceof yc)System.out.println(((yc)p).a);
            if(type.isInstance(p))return type.cast(p);
        }
        throw new IOException("Timeout "+type);
    }
    int id;
    static boolean restore;
    void waitChat(String marker)throws Exception{
        for(int i=0;i<30;i++)if(read(yc.class).a.contains(marker))return;
        throw new Error(marker);
    }
    void sneak(int action)throws Exception{
        aax event=new aax();event.a=id;event.b=action;send(event);
    }
    Check(int port,String name)throws Exception{this(port,name,true);}
    Check(int port,String name,boolean login)throws Exception{
        socket=new Socket("127.0.0.1",port);socket.setSoTimeout(10000);
        in=new DataInputStream(new BufferedInputStream(socket.getInputStream()));
        out=new DataOutputStream(socket.getOutputStream());
        send(new gy(name));read(gy.class);
        send(new xh(name,17));xh result=read(xh.class);id=result.a;
        if(result.d!=(restore?1:0))throw new Error("Session mode");
        read(cu.class);send(new yc("/scpnet018"));
        if(!login)return;
        if(!restore){
            waitChat("/pass");
            send(new yc("/pass test+& only"));
            waitChat("24");
        }else waitChat("восстановлена");
        waitChat("/help");
    }
    public void close()throws IOException{socket.close();}
    public static void main(String[] args)throws Exception{
        vl.a(230,true,false,Packet230ModLoader.class);
        if(lr.m[1]==null)throw new Error();new mod_FlanBeta();
        int port=Integer.parseInt(args[0]);
        restore=args.length>1;
        if(!restore){
            for(String name:new String[]{"Missing","x!"}){
                try(Check ignored=new Check(port,name)){throw new Error("Invalid name accepted");}
                catch(IOException e){if(!e.getMessage().contains(name.equals("Missing")?"Register":"Invalid"))throw e;}
            }
            try(Check guest=new Check(port,"Guest",false)){
                guest.waitChat("/pass");
                guest.send(new yc("/time set 500"));
                guest.waitChat("Сначала");
                guest.send(new yc("/pass incorrect"));
                guest.waitChat("Неверный");
            }
        }
        try(Check a=new Check(port,"CheckA");Check b=new Check(port,"CheckB")){
            if(!a.read(gt.class).b.equals("CheckB"))throw new Error();
            if(args.length==1){
                a.send(new cu(5,64,65.62,.5,0,0,false));
                a.sneak(1);
                a.send(new a(a.id,b.id,0));
                a.waitChat("трёх блоков");
                a.send(new cu(.5,64,65.62,.5,0,0,false));
                a.send(new a(a.id,b.id,0));
                if(b.read(xa.class).b!=a.id)throw new Error("Pickup");
                b.sneak(1);
                if(b.read(xa.class).b!=-1)throw new Error("Dismount");
                b.sneak(2);
                a.send(new a(a.id,b.id,0));
                if(b.read(xa.class).b!=a.id)throw new Error("Second pickup");
                a.send(new yc("/throw"));
                if(b.read(xa.class).b!=-1)throw new Error("Throw");
                sr speed=b.read(sr.class);
                if(speed.a!=b.id||speed.b!=0||speed.c!=2800||speed.d!=10000)throw new Error("Velocity");
                a.sneak(2);
                try(Check c=new Check(port,"CheckC")){
                    a.sneak(1);
                    a.send(new a(a.id,c.id,0));
                    if(c.read(xa.class).b!=a.id)throw new Error("Third pickup");
                    a.send(new a(a.id,b.id,0));
                    a.send(new yc("/list"));a.waitChat("CheckC");
                }
                if(b.read(xa.class).b!=a.id||b.read(xa.class).b!=-1)throw new Error("Detach on exit");
                a.sneak(2);
                System.out.println("PASS range, carry, sneak, throw, capacity and exit");
                a.send(new yc("/gamemode 0"));
                qc gm=a.read(qc.class);if(gm.b!=3||gm.c!=0)throw new Error("survival");
                a.send(new yc("gamemode creative"));
                if(a.read(qc.class).c!=1)throw new Error("creative");
                a.send(new yc("time set 18000"));
                while(b.read(th.class).a<18000){}
                a.send(new yc("/time set 0"));
                while(b.read(th.class).a>=18000){}
                a.send(new yc("/effect give @s speed 10 1"));
                qx potion=a.read(qx.class);if(potion.b!=1||potion.c!=1||potion.d!=200)throw new Error("speed");
                a.send(new yc("/effect clear"));
                if(a.read(ww.class).b!=1)throw new Error("clear");
                System.out.println("COMMAND PASS modes, shared time and effects");
                a.send(new dv(2,63,0,1,new ul(191,1,0)));
                b.chunk(2,64,0,191);
                a.send(new fi(0,2,64,0,1));b.chunk(2,64,0,0);
                a.send(new dv(2,63,0,1,new ul(191,1,0)));b.chunk(2,64,0,191);
                a.send(new dv(2,64,0,1,new ul(225,1,0)));b.chunk(2,65,0,225);
                a.send(new dv(2,65,0,1,null));
                if(a.read(Packet230ModLoader.class).packetType!=225)throw new Error("Coffee GUI");
                a.send(new yc("/select 0"));
                ei cup=a.read(ei.class);if(cup.c==null||cup.c.c!=8630)throw new Error("Cup");
                a.send(new dv(-1,255,-1,255,cup.c));a.read(qx.class);
                a.send(new dv(-1,255,-1,255,new ul(8671,1,0)));
                while(!a.read(yc.class).a.contains("Лечит")){}
                a.send(new dv(-1,255,-1,255,new ul(8602,1,0)));
                Packet230ModLoader book=a.read(Packet230ModLoader.class);
                if(book.packetType!=1025||book.modId!="mod_SCPNet SCPNet 0.18".hashCode())throw new Error("Book");
                a.send(new yc("/select 6"));
                if(a.read(qx.class).b!=26)throw new Error("Shake");
                a.send(new dv(-1,255,-1,255,new ul(8600,1,0)));
                if(a.read(ww.class).b!=26)throw new Error("Cure");
                a.send(new dv(1,63,1,1,new ul(84,1,0)));b.chunk(1,64,1,84);
                a.send(new dv(1,64,1,1,new ul(8664,1,0)));
                de start=b.read(de.class);
                if(start.a!=1005||start.b!=8664)throw new Error("Disc");
                a.send(new dv(1,64,1,1,null));
                if(b.read(de.class).b!=0)throw new Error("Eject");
                a.send(new dv(3,63,1,1,new ul(239,1,0)));b.chunk(3,64,1,239);
                a.send(new dv(3,64,1,1,new ul(8275,1,0)));b.meta(3,64,1,4);
                a.send(new dv(4,63,1,1,new ul(251,1,0)));b.chunk(4,65,1,251);
                a.send(new dv(4,63,2,1,new ul(249,1,0)));b.chunk(4,64,2,249);
                a.send(new dv(4,64,2,1,null));b.meta(4,64,1,4);
                a.send(new dv(2,64,0,3,new ul(8670,1,0)));
                rk poster=b.origin();int id=poster.g[2*2048+128+64]&255;
                if(id<244||id>248)throw new Error("Poster "+id);
                System.out.println("PASS notes, effects, disc, shelf, door panel, poster");
                a.send(new dv(0,63,4,1,new ul(8401,1,0)));
            }
            ut mob=b.read(ut.class);
            if(mob.b!=-2)throw new Error("Mob "+mob.b);
            System.out.println("PASS "+mob.a+" type "+mob.b);
            if(args.length>1){
                a.send(new dv(3,64,1,1,null));
                ei card=a.read(ei.class);
                if(card.c==null||card.c.c!=8275)throw new Error("Shelf reload");
                a.send(new dv(1,63,2,1,new ul(254,1,0)));b.chunk(1,64,2,254);
                a.send(new fi(0,1,64,2,1));
                if(b.read(ut.class).b!=-22)throw new Error("Nest");
                System.out.println("PASS shelf reload and SCP-019-2");
                int[] types={90,52,54,92,50,-24};
                for(int i=0;i<6;i++){
                    a.send(new dv(i-3,63,-6,1,new ul(8649+i,1,0)));
                    ut created=b.read(ut.class);
                    if(created.b!=types[i])throw new Error("DNA "+i+" type "+created.b);
                    qx effect=b.read(qx.class);
                    if(effect.a!=created.a||effect.b!=23||effect.d<30000)throw new Error("217 sync "+i);
                }
                try(Check late=new Check(port,"CheckC")){
                    java.util.Set<Integer> ids=new java.util.HashSet<>();
                    for(int i=0;i<6;i++){
                        qx effect=late.read(qx.class);
                        if(effect.b!=23||!ids.add(effect.a))throw new Error("Missing infection on join");
                    }
                }
                System.out.println("PASS six DNA samples, remote infection effects and reconnect");
            }
            a.send(new yc("/flan04"));b.send(new yc("/flan04"));
            a.flan(8800);b.flan(8800);
            if(!restore){
                a.send(new dv(-1,255,-1,255,new ul(8944,1,0)));
                ot helmet=b.read(ot.class);
                if(helmet.a!=a.id||helmet.b!=4||helmet.c!=8944)throw new Error("Remote helmet");
                a.send(new cu(-19.5,64,65.62,.5,0,18,false));
                a.send(new dv(-20,63,3,1,new ul(9030,1,0)));
                Packet230ModLoader ride=b.flan(8801);
                if(ride.dataInt[1]!=9030||ride.dataInt[2]!=300)throw new Error("Jeep spawn");
                a.send(new dv(-1,255,-1,255,new ul(8804,1,0)));
                a.send(new yc("/fb 1"));
                if(b.flan(8802).dataInt[1]!=8804)throw new Error("Fire");
                a.send(new yc("/fb 0"));
                if(b.flan(8801).dataInt[2]>=300)throw new Error("Jeep hit");
                a.send(new a(a.id,ride.dataInt[0],0));
                a.send(new yc("/fb 4"));
                for(int n=0;n<12;n++){
                    Packet230ModLoader moved=b.flan(8801);
                    if(moved.dataInt[4]==a.id&&moved.dataFloat[2]>3.51)break;
                    if(n==11)throw new Error("Driving");
                }
                a.sneak(1);
                a.send(new dv(-1,255,-1,255,new ul(9013,1,0)));
                if(a.flan(8803).dataInt[0]!=9013)throw new Error("Box");
                a.send(new yc("/fb buy 0"));a.waitChat("Готово");
                System.out.println("FLAN NET PASS 2 peers, armor, shot, damage, mount, driving, shop");
            }else{
                Packet230ModLoader ride=b.flan(8801);
                if(ride.dataInt[1]!=9030||ride.dataInt[2]>=300||ride.dataInt[4]!=-1)throw new Error("Jeep persistence");
                System.out.println("FLAN NET PASS restored ride and damage");
            }
        }
    }
    Packet230ModLoader flan(int type)throws Exception{
        for(int i=0;i<100;i++){
            Packet230ModLoader p=read(Packet230ModLoader.class);
            if(p.packetType==type)return p;
        }
        throw new Error("Missing Flan packet "+type);
    }
    rk origin()throws Exception{
        for(int i=0;i<100;i++){
            rk chunk=read(rk.class);
            if(chunk.a==0&&chunk.c==0)return chunk;
        }
        throw new Error("Missing chunk");
    }
    void meta(int x,int y,int z,int mask)throws Exception{
        int index=x*2048+z*128+y;
        rk chunk=origin();
        if(((chunk.g[32768+index/2]>>((index&1)*4))&mask)==0)throw new Error("Metadata "+x);
    }
    void chunk(int x,int y,int z,int id)throws Exception{
        for(int i=0;i<100;i++){
            rk chunk=read(rk.class);
            if(chunk.a==0&&chunk.c==0&&(chunk.g[x*2048+z*128+y]&255)==id)return;
        }
        throw new Error();
    }
}
