import java.util.*;

/** BiomeGenBase fields used by 1.4.7 biome constructors. */
public abstract class yy {
    public static final yy[] a = new yy[256];
    public static final yy b = new yy(0) {}.a("Ocean"), c = new yy(1) {}.a("Plains");
    public final int N;
    public String y;
    public int z, C, H = 0xffffff;
    public byte A = 2, B = 3;
    public float D = .1f, E = .3f, F = .5f, G = .5f;
    protected List J = new ArrayList(), K = new ArrayList(), L = new ArrayList(), M = new ArrayList();
    protected acg R=new acg();
    boolean rain = true, snow;
    public yy(int id) {
        if (id < 0 || id >= a.length || a[id] != null) throw new IllegalArgumentException("Invalid biome ID " + id);
        a[N = id] = this;
    }
    public yy a(String name) { y = name; return this; }
    public yy a(float temp, float moisture) { F = temp; G = moisture; return this; }
    public yy b(float base, float variation) { D = base; E = variation; return this; }
    public yy a(int color) { C = color; return this; }
    public yy b(int color) { z = color; return this; }
    public yy b() { snow = true; return this; }
    public yy m() { rain = false; return this; }
}
