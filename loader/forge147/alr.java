public class alr extends amq {
    private final boolean powered;
    protected alr(int id,int tile,boolean powered) {
        super(id,tile,agi.q);
        this.powered = powered;
        h(0);
        a(0,0,0,1,.125f,1);
    }
    public static boolean e(int id) { return id>=0 && id<amq.p.length && amq.p[id] instanceof alr; }
    public boolean p() { return powered; }
    public boolean c() { return false; }
    public boolean b() { return false; }
    public int d() { return 9; }
    public boolean isFlexibleRail(yc world,int x,int y,int z) { return !powered; }
    public boolean canMakeSlopes(yc world,int x,int y,int z) { return true; }
    public boolean hasPowerBit(yc world,int x,int y,int z) { return powered; }
}
