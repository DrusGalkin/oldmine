/** Adapter for a single native Alpha arrow. */
public class qz extends lq implements rf {
    public int a,b;
    public lq c;
    private double damage=2;
    private float speed, spread;
    private boolean aimed, critical;
    public qz(yc world) { super(world); }
    public qz(yc world,double x,double y,double z) { this(world); t=x; u=y; v=z; }
    public qz(yc world,md shooter,float speed) { this(world); c=shooter; this.speed=speed; }
    public void c(double x,double y,double z,float speed,float spread) {
        w=x; this.x=y; this.y=z; this.speed=speed; this.spread=spread; aimed=true;
    }
    public void b(double value) { damage=value; }
    public double c() { return damage; }
    public void e(boolean value) { critical=value; }
    public boolean d() { return critical; }
    kg arrow() {
        if (critical || damage!=2 || getClass()!=qz.class)
            throw new UnsupportedOperationException("Custom arrow behavior");
        kg result;
        if (c!=null && c.entity instanceof ge) {
            result=new kg(p.world,(ge)c.entity);
            result.an*=speed; result.ao*=speed; result.ap*=speed;
        } else {
            if (!aimed) throw new IllegalStateException("Arrow without shooter or direction");
            result=new kg(p.world);
            result.c(t,u,v,0,0);
        }
        if (aimed) result.a(w,x,y,speed,spread);
        return result;
    }
}
