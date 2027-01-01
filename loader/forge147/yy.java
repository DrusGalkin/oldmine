import java.util.*;

/** BiomeGenBase fields used by 1.4.7 biome constructors. */
public abstract class yy {
    public static final yy[] a = new yy[256];
    public static final yy b = new yy(0) {}.a("Ocean"), c = new yy(1) {}.a("Plains");
    private static yy biome(int id,String name) { return new yy(id) {}.a(name); }
    public static final yy d=biome(2,"Desert"), e=biome(3,"Extreme Hills"), f=biome(4,"Forest"),
            g=biome(5,"Taiga"), h=biome(6,"Swampland"), i=biome(7,"River"), j=biome(8,"Hell"),
            k=biome(9,"Sky"), l=biome(10,"FrozenOcean"), m=biome(11,"FrozenRiver"),
            n=biome(12,"Ice Plains"), o=biome(13,"Ice Mountains"), p=biome(14,"MushroomIsland"),
            q=biome(15,"MushroomIslandShore"), r=biome(16,"Beach"), s=biome(17,"DesertHills"),
            t=biome(18,"ForestHills"), u=biome(19,"TaigaHills"), v=biome(20,"Extreme Hills Edge"),
            w=biome(21,"Jungle"), x=biome(22,"JungleHills");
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
