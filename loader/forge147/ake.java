/** Fence properties. Native connected hitboxes are not provided. */
public class ake extends amq {
    public ake(int id,int tile) { this(id,tile,agi.d); }
    public ake(int id,int tile,agi material) { super(id,tile,material); a(tj.c); }
    public boolean c() { return false; }
    public boolean b() { return false; }
    public int d() { return 11; }
    public boolean d(ym world,int x,int y,int z) {
        int id = world.a(x,y,z);
        return id == cm || id == 1 || id==4;
    }
}
