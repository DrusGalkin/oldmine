import java.util.*;

// All simulation runs on the world thread. Clients only send input and shop choices.
final class FlanNetwork {
    static final Map<Integer,kj> active=new HashMap<>();
    final Server.Peer peer;
    boolean requested,enabled;
    int buttons,expires,lastPlace=-20;
    mod_FlanBeta.State control;
    FlanMarker selected;
    FlanNetwork(Server.Peer peer){this.peer=peer;}
    void enable(){
        if(enabled||!requested||!peer.ready||!peer.auth.active())return;
        enabled=true;
        control=new mod_FlanBeta.State(peer.player);
        peer.send(Server.custom(8800));
        for(Server.Peer other:Server.online)
            if(other!=peer&&other.flan.enabled)other.flan.equipment(peer);
    }
    final int[] shown=new int[5];
    void equipment(Server.Peer joining){
        Server.Player p=peer.player;
        for(int slot=0;slot<=4;slot++){
            ul item=slot==0?p.aj():p.as.b[slot-1];
            int id=item!=null&&((item.c>=8800&&item.c<=9044)||Industrial.item(item.c)||Industrial.block(item.c))?item.c:0;
            if(joining==null?shown[slot]==id:id==0)continue;
            ot packet=new ot();packet.a=p.f;packet.b=slot;packet.c=id==0?-1:id;
            packet.d=id==0?0:item.i();
            if(joining!=null)joining.send(packet);
            else{
                shown[slot]=id;
                for(Server.Peer other:Server.online)
                    if(other!=peer&&other.flan.enabled)other.send(packet);
            }
        }
    }
    void command(String cmd){
        if(!enabled)return;
        Server.Player p=peer.player;
        if(cmd.matches("/fb [0-9]{1,2}")){
            buttons=Integer.parseInt(cmd.substring(4))&31;
            expires=Server.tick+10;
        }else if(cmd.matches("/fb buy [0-9]{1,3}")&&p.aj()!=null){
            List<FlanShop.Offer> offers=FlanShop.offers.get(p.aj().c);
            int n=Integer.parseInt(cmd.substring(8));
            if(offers!=null&&n<offers.size()){
                p.b(offers.get(n).buy(p)?"Готово":"Не хватает материалов");
                syncInventory();
            }
        }
    }
    void syncInventory(){
        peer.syncBar();
        for(int i=9;i<36;i++){
            ei slot=new ei();slot.a=0;slot.b=i;slot.c=peer.player.as.a[i];peer.send(slot);
        }
    }
    void update(){
        if(!enabled)return;
        Server.Player p=peer.player;
        if(Server.tick>=expires)buttons=0;
        equipment(null);
        p.V=Server.tick;
        ul stack=p.aj();
        boolean down=(buttons&1)!=0;
        int spent=stack==null?0:stack.i(),ready=control.ready;
        ul loading=control.loading;
        control.update(stack,down,(buttons&2)!=0);
        if(down&&!control.right&&stack!=null&&stack.a() instanceof mod_FlanBeta.Gun)
            control.trigger(stack,(mod_FlanBeta.Gun)stack.a());
        if(control.ready!=ready){
            Packet230ModLoader shot=Server.custom(8802);
            shot.dataInt=new int[]{p.f,stack.c};
            shot.dataFloat=new float[]{(float)p.o,(float)p.p+1.62f,(float)p.q};
            broadcast(shot);
        }
        if(loading!=null&&control.loading==null)syncInventory();
        else if(stack!=null&&spent!=stack.i())peer.syncBar();
        if(p.j instanceof FlanRide){
            FlanRide ride=(FlanRide)p.j;
            p.cc=((buttons&4)!=0?1:0)-((buttons&8)!=0?1:0);
            ride.remoteLift=(buttons&16)!=0;
            if(ride.G||Math.abs(ride.o-Server.spawnPoint.a)>68||Math.abs(ride.q-Server.spawnPoint.c)>68||ride.p>125||ride.p<1){
                ride.c(Server.spawnPoint.a+.5,Server.spawnPoint.b+3,Server.spawnPoint.c+.5,0,0);
                ride.r=ride.s=ride.t=0;
                leave();
            }else p.d(ride.o,ride.p+ride.h(),ride.q);
        }
    }
    void leave(){
        if(peer.player!=null&&peer.player.j instanceof FlanRide){
            Server.Player p=peer.player;
            ((FlanRide)p.j).remoteLift=false;
            p.cc=0;p.g(null);
            if(!peer.socket.isClosed())peer.teleport();
        }
    }
    void use(dv use){
        if(!enabled)return;
        Server.Player p=peer.player;
        ul stack=p.aj();
        if(p.aW.d&&(stack==null||stack.c!=use.e.c)){
            stack=new ul(use.e.c,1,0);p.as.a[p.as.c]=stack;
        }
        if(stack==null||stack.c!=use.e.c||stack.a<1)return;
        int id=stack.c;
        if(stack.a() instanceof mod_FlanBeta.Suit){
            int slot=mod_FlanBeta.catalog.get(id).number("Slot");
            ul old=p.as.b[3-slot];
            p.as.b[3-slot]=stack;p.as.a[p.as.c]=old;
            ei armor=new ei();armor.a=0;armor.b=5+slot;armor.c=stack;peer.send(armor);peer.syncBar();
        }else if(FlanShop.offers.containsKey(id)){
            Packet230ModLoader menu=Server.custom(8803);menu.dataInt=new int[]{id};peer.send(menu);
        }else if(id>=8906&&id<=8909&&p.j instanceof FlanRide){
            stack.a(Server.world,p);
            if(stack.a<=0)p.as.a[p.as.c]=null;
            peer.syncBar();
        }else if(use.d==1&&use.b<126&&Server.tick-lastPlace>=5&&active.size()<64&&
                (id>=9022&&id<=9033||id>=9041&&id<=9044)){
            lastPlace=Server.tick;
            ((mod_FlanBeta.Kit)stack.a()).a(stack,p,Server.world,use.a,use.b,use.c,use.d);
            if(stack.a<=0)p.as.a[p.as.c]=null;
            peer.syncBar();
        }
    }
    boolean interact(a hit){
        kj entity=active.get(hit.b);
        if(entity==null)return false;
        Server.Player p=peer.player;
        if(!enabled||entity.G||entity.d(p)>=7)return true;
        if(entity instanceof FlanRide){
            FlanRide ride=(FlanRide)entity;
            if(hit.c==1)ride.a(je.a(p),1);
            else if(p.j==ride)leave();
            else if(p.j==null&&peer.carry.free())ride.b(p);
        }else if(hit.c==0){
            FlanMarker.pending=selected;
            try{((FlanMarker)entity).b(p);selected=FlanMarker.pending;}
            finally{FlanMarker.pending=null;}
        }
        syncInventory();
        return true;
    }
    static void broadcast(vl packet){
        for(Server.Peer peer:Server.online)if(peer.flan.enabled)peer.send(packet);
    }
    static void sync(){
        Set<Integer> gone=new HashSet<>(active.keySet());
        for(Object obj:Server.world.g){
            if(!(obj instanceof FlanRide||obj instanceof FlanMarker))continue;
            kj e=(kj)obj;if(e.G)continue;
            gone.remove(e.f);active.put(e.f,e);
            Packet230ModLoader packet=Server.custom(8801);
            if(e instanceof FlanRide){
                FlanRide r=(FlanRide)e;
                packet.dataInt=new int[]{e.f,r.id,r.health,r.fuel,e.i==null?-1:e.i.f};
            }else{
                FlanMarker m=(FlanMarker)e;
                packet.dataInt=new int[]{e.f,m.id,m.team,m.cooldown,-1};
            }
            packet.dataFloat=new float[]{(float)e.o,(float)e.p,(float)e.q,e.u};
            broadcast(packet);
        }
        for(int id:gone){active.remove(id);broadcast(Server.remove(id));}
    }
}
