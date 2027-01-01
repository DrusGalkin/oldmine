/** Snowball. Alpha has no native Blaze damage exception. */
public class rh extends ri {
    public rh(yc world) { super(world); }
    public rh(yc world,md shooter) { super(world,shooter); }
    public rh(yc world,double x,double y,double z) { super(world,x,y,z); }
    protected void a(aoh hit) {
        if (hit.g!=null) hit.g.a(lh.a(this,h()),0);
        for (int i=0;i<8;i++) p.a("snowballpoof",t,u,v,0,0,0);
        x();
    }
}
