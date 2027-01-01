/** Liquid block properties. Simulation requires an Alpha flow adapter. */
public abstract class akx extends amq {
    protected akx(int id,agi material) {
        super(id,material==agi.i ? 237 : 205,material);
        b(true);
        h(0);
    }
    public static float e(int level) { return ((level >= 8 ? 0 : level)+1)/9f; }
    public boolean c() { return false; }
    public boolean b() { return false; }
    public int d() { return 4; }
    public int r_() { return cB==agi.h ? 5 : cB==agi.i ? 30 : 0; }
    public int a(int side) { return side < 2 ? cl : cl+1; }
    public int a(int meta,java.util.Random random,int fortune) { return 0; }
    public int a(java.util.Random random) { return 0; }
}
