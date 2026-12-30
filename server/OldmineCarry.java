// Beta packets 39 (mount) and 28 (velocity) are understood by the stock client.
final class OldmineCarry {
    final Server.Peer peer;
    OldmineCarry carrier,passenger;
    boolean sneaking;
    OldmineCarry(Server.Peer peer){this.peer=peer;}
    boolean free(){
        return peer.auth.active()&&peer.player.bz>0&&carrier==null&&passenger==null&&peer.seat==null&&peer.player.j==null;
    }
    xa mount(int vehicle){
        xa packet=new xa();packet.a=peer.player.f;packet.b=vehicle;return packet;
    }
    void sneak(boolean down){
        sneaking=down;
        if(down&&carrier!=null)detach();
    }
    void pick(int id){
        if(!sneaking||!free())return;
        Server.Player p=peer.player;
        for(Server.Peer other:Server.online){
            if(other==peer||!other.auth.active()||other.player.f!=id||!other.carry.free())continue;
            Server.Player q=other.player;
            double x=p.o-q.o,y=p.p-q.p,z=p.q-q.q;
            if(x*x+y*y+z*z>9){p.b("Подойдите на расстояние до трёх блоков.");return;}
            passenger=other.carry;passenger.carrier=this;
            follow();
            Server.sendAll(passenger.mount(p.f),null);
            p.b("Вы подняли "+q.aD+". Бросить игрока — /throw");
            q.b(p.aD+" поднял вас. Нажмите Shift, чтобы спрыгнуть.");
            return;
        }
    }
    void follow(){
        if(passenger==null)return;
        Server.Player p=peer.player,q=passenger.peer.player;
        if(!peer.auth.active()||!passenger.peer.auth.active()||p.bz<=0||q.bz<=0){detach();return;}
        q.c(p.o,p.p+1.35,p.q,q.u,q.v);
    }
    void detach(){
        if(carrier!=null){carrier.detach();return;}
        if(passenger==null)return;
        OldmineCarry rider=passenger;
        passenger=null;rider.carrier=null;
        Server.sendAll(rider.mount(-1),null);
        if(!rider.peer.socket.isClosed()&&rider.peer.auth.active())rider.peer.teleport();
    }
    void launch(){
        if(passenger==null||!passenger.peer.auth.active()){
            peer.player.b("Вы никого не несёте.");return;
        }
        Server.Player p=peer.player,q=passenger.peer.player;
        double yaw=Math.toRadians(p.u),pitch=Math.toRadians(p.v),speed=1.25*Math.cos(pitch);
        detach();
        Server.sendAll(new sr(q.f,-Math.sin(yaw)*speed,Math.max(.35,.3-1.25*Math.sin(pitch)),Math.cos(yaw)*speed),null);
    }
}
