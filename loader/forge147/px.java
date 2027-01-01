/** Item entity, including age and pickup delay. */
public class px extends lq {
    public int a,b;
    public int lifespan=6000;
    private ur stack;
    public px(yc world) { super(world); }
    public px(yc world,double x,double y,double z) { this(world); t=x; u=y; v=z; }
    public px(yc world,double x,double y,double z,ur stack) { this(world,x,y,z); a(stack); }
    public ur d() { return stack; }
    public void a(ur value) { stack=value; }
    dx drop() {
        int id = AlphaContent.resolve(stack.c);
        if (id < 0 || stack.a < 1 || stack.a > di.c[id].b() || stack.damage < 0 ||
                stack.damage > di.c[id].aT) throw new IllegalArgumentException("Invalid item entity");
        ev item = new ev(id,stack.a);
        item.d = stack.damage;
        dx result = new dx(p.world,t,u,v,item);
        result.b=a;
        result.c=b;
        return result;
    }
}
