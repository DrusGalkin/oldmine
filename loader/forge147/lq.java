public class lq {
    protected lq() {}
    public yc p;
    public int aq;
    public double q,r,s,t,u,v,w,x,y;
    public float z,A;
    public void x() {
        L=true;
        if (entity!=null) entity.E();
    }
    public boolean a(lh source,int amount) {
        if (entity==null) return false;
        lq attacker=source.owner!=null ? source.owner : source.direct;
        return entity.a(attacker==null ? null : attacker.entity,amount);
    }
    void attach(kh target) {
        entity=target;
        t=target.ak; u=target.al; v=target.am;
        z=target.aq; A=target.ar;
    }
    public boolean L;
    public lq o,n;
    public float N = .6f, O = 1.8f;
    protected void a(float width,float height) { N=width; O=height; }
    kh entity;
    Integer destination;
    public lq(yc world) { p = world; aq = world.u.h; }
    public void b(int dimension) { destination = dimension; }
    public void c(int seconds) {
        if (entity == null) throw new UnsupportedOperationException("Fire requires a live entity");
        entity.aT = Math.max(entity.aT, Math.multiplyExact(seconds,20));
    }
}
