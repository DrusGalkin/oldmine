/** Throwable with native Alpha ray tracing. The transient carrier uses the arrow renderer. */
public abstract class ri extends lq implements rf {
    protected boolean a;
    public int b;
    private md shooter;
    private int age;

    public ri(yc world) { super(world); a(.25f,.25f); }
    public ri(yc world,double x,double y,double z) { this(world); t=x; u=y; v=z; }
    public ri(yc world,md shooter) {
        this(world);
        this.shooter=shooter;
        z=shooter.z;
        A=shooter.A;
        double yaw=Math.toRadians(z), pitch=Math.toRadians(A);
        t=shooter.t-.16*Math.cos(yaw);
        u=shooter.u+(shooter.entity instanceof dm ? 0 : shooter.O*.85)-.1;
        v=shooter.v-.16*Math.sin(yaw);
        c(-Math.sin(yaw)*Math.cos(pitch),-Math.sin(pitch+Math.toRadians(d())),
                Math.cos(yaw)*Math.cos(pitch),c(),1);
    }
    protected float c() { return 1.5f; }
    protected float d() { return 0; }
    protected float g() { return .03f; }
    public md h() { return shooter; }
    protected abstract void a(aoh hit);
    public void h(double dx,double dy,double dz) { w=dx; x=dy; y=dz; }
    public void c(double dx,double dy,double dz,float speed,float spread) {
        aoj unit=aoj.a(dx,dy,dz).a();
        java.util.Random rng=p.world.n;
        double noise=.0075*spread;
        h((unit.c+noise*rng.nextGaussian())*speed,(unit.d+noise*rng.nextGaussian())*speed,
                (unit.e+noise*rng.nextGaussian())*speed);
    }

    private aoh trace() {
        mf wall=p.world.a(aj.a(t,u,v),aj.a(t+w,u+x,v+y));
        aoh hit=wall==null ? null : new aoh(wall.b,wall.c,wall.d,wall.e,aoj.a(wall.f.a,wall.f.b,wall.f.c));
        if (entity==null) return hit;
        aj start=aj.a(t,u,v), end=wall==null ? aj.a(t+w,u+x,v+y) : wall.f;
        double nearest=Double.POSITIVE_INFINITY;
        for (Object candidate : p.world.b(entity,entity.au.a(w,x,y).b(1,1,1))) {
            kh target=(kh)candidate;
            if (!target.c_() || (age<5 && shooter!=null && target==shooter.entity)) continue;
            mf collision=target.au.b(.3,.3,.3).a(start,end);
            if (collision==null) continue;
            double distance=collision.f.d(t,u,v);
            if (distance>=nearest) continue;
            nearest=distance;
            lq other;
            if (shooter!=null && target==shooter.entity) other=shooter;
            else if (target instanceof dm) other=new qx(p,(dm)target);
            else if (target instanceof ge) other=new md(p,(ge)target);
            else { other=new lq(p); other.attach(target); }
            hit=new aoh(other);
        }
        return hit;
    }

    public void j_() {
        if (L) return;
        age++;
        q=t; r=u; s=v;
        aoh impact=trace();
        if (impact!=null) a(impact);
        if (L) return;
        t+=w; u+=x; v+=y;
        w*=.99; x=x*.99-g(); y*=.99;
    }

    kg carrier() {
        kg result=new kg(p.world) {
            @Override public void e_() {
                if (aA) return;
                ri.this.j_();
                if (ri.this.L) { E(); return; }
                a(ri.this.t,ri.this.u,ri.this.v);
                an=ri.this.w; ao=ri.this.x; ap=ri.this.y;
                aq=(float)Math.toDegrees(Math.atan2(an,ap));
                ar=(float)Math.toDegrees(Math.atan2(ao,Math.hypot(an,ap)));
            }
        };
        result.c(t,u,v,z,A);
        result.a(t,u,v);
        return result;
    }
}
