public class rg extends rb {
    private md shooter;
    private double ax,ay,az;
    public rg(yc world) { super(world); }
    public rg(yc world,md shooter,double dx,double dy,double dz) {
        this(world,shooter.u,shooter.v,shooter.w,dx,dy,dz);
        this.shooter=shooter;
    }
    public rg(yc world,double x,double y,double z,double dx,double dy,double dz) {
        this(world);
        u=x; v=y; w=z;
        double length=Math.sqrt(dx*dx+dy*dy+dz*dz);
        if (length>0) { ax=.1*dx/length; ay=.1*dy/length; az=.1*dz/length; }
    }
}
