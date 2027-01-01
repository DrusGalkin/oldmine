/** Destination placement for local transfers. Forge subclasses can override the landing search. */
public class yq {
    protected final in destination;
    public yq(in world) { destination=world; }
    public void a(lq actor,double x,double y,double z,float yaw) {
        if (!b(actor,x,y,z,yaw) && (!a(actor) || !b(actor,x,y,z,yaw)))
            throw new IllegalStateException("No portal landing");
    }
    public boolean b(lq actor,double x,double y,double z,float yaw) {
        cn world = destination.world;
        if (actor.p != destination || actor.entity == null) return false;
        int px=world.o, py=world.p, pz=world.q;
        if (world.a(px,py,pz)!=0 || world.a(px,py+1,pz)!=0 || world.a(px,py-1,pz)==0) return false;
        actor.entity.c(px+.5,py+1,pz+.5,yaw,0);
        return true;
    }
    public boolean a(lq actor) { return false; }
}
