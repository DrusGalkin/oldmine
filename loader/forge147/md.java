/** EntityLiving marker, isolated from Alpha's unrelated md item. */
public class md extends lq {
    protected String aG;
    protected float bH;
    protected int bd;
    protected int aR;
    public String O() { return aG; }
    md(yc world, ge target) { this(world); attach(target); }
    public int aU() { return entity == null ? aR : ((ge)entity).E; }
    public void j(int health) {
        int bounded = Math.max(0,Math.min(health,aT()));
        if (entity == null) aR = bounded;
        else ((ge)entity).E = bounded;
    }
    public void i(int amount) { if (aU() > 0) j(aU()+amount); }
    public md() {}
    public md(yc world) { super(world); }
    public int aT() { return 20; }
}
