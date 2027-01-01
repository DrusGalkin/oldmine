/** Particle state in world coordinates. Rendering custom particle layers is not supported. */
public class azq extends lq {
    private int tile;
    protected int d, e=20;
    protected float f=1, g, h=1, i=1, j=1, at=1;
    protected azq(yc world,double x,double y,double z) {
        super(world);
        t=x; u=y; v=z;
        a(.2f,.2f);
    }
    public azq(yc world,double x,double y,double z,double vx,double vy,double vz) {
        this(world,x,y,z);
        w=vx; this.x=vy; this.y=vz;
    }
    public azq e(float speed) { w*=speed; x*=speed; y*=speed; return this; }
    public azq f(float size) { f*=size; a(size*.2f,size*.2f); return this; }
    public void b(float red,float green,float blue) { h=red; i=green; j=blue; }
    public void g(float alpha) { at=alpha; }
    public float c() { return h; }
    public float d() { return i; }
    public float f() { return j; }
    public void i(int texture) { tile=texture; }
    public int h() { return tile; }
    public void j_() {
        if (d++>=e) { L=true; return; }
        q=t; r=u; s=v;
        x-=g*.04;
        t+=w; u+=x; v+=y;
        w*=.98; x*=.98; y*=.98;
    }
}
