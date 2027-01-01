/** Full cube subset of 1.4.7 Block. */
public class amq {
    public static final amq[] p = new amq[4096];
    public static final int[] r = new int[4096], t = new int[4096];
    public static final boolean[] u = new boolean[4096];
    final float[] bounds = {0,0,0,1,1,1};
    public void a(float minX,float minY,float minZ,float maxX,float maxY,float maxZ) {
        bounds[0]=minX; bounds[1]=minY; bounds[2]=minZ;
        bounds[3]=maxX; bounds[4]=maxY; bounds[5]=maxZ;
    }
    public amq r() { u[cm]=true; return this; }
    public static final amu d = new amu("stone"), e = new amu("wood"), f = new amu("gravel"),
            g = new amu("grass"), h = new amu("stone"), i = new amu("metal"), j = new amu("glass"),
            k = new amu("cloth"), l = new amu("sand"), m = new amu("snow"), n = new amu("ladder");
    public static final amq w = new amq(1, agi.e), y = new amq(3,agi.c), z = new amq(4,agi.e),
            A = new amq(5,agi.d), H = new amq(12,18,agi.p), I = new amq(13,19,agi.p), ae = new amq(35, agi.e),
            al = new amq(42, agi.e), ar = new amq(48, agi.e), av = new amq(52, agi.e);
    public static final amq M = new amq(17,20,agi.d), aq = new amq(47,35,agi.d),
            ax = new amq(54,26,agi.d), bd = new amq(86,102,agi.A), bi = new amq(91,102,agi.A).a(1f);
    public static final akl am = akl.stone(43,true), an = akl.stone(44,false);
    public static final amq C=new amq(7,17,agi.e), P=new aki(20,49,agi.r,false),
            ak=new amq(41,23,agi.f), ao=new amq(45,7,agi.e), as=new amq(49,37,agi.e),
            az=new amq(56,50,agi.e), aQ=new amq(73,51,agi.e), aT=new amq(76,99,agi.q),
            aW=new amq(79,67,agi.t), bb=new amq(84,74,agi.d), be=new amq(87,103,agi.e),
            bf=new amq(88,104,agi.p), bg=new amq(89,105,agi.r), bp=new amq(98,54,agi.e);
    public static final amq Z = new amq(30,11,agi.E).h(1).c(4);
    // Vanilla references read by 1.4.7 tool efficiency tables.
    public static final amq J=new amq(14,agi.e), K=new amq(15,agi.e), L=new amq(16,agi.e),
            Q=new amq(21,agi.e), R=new amq(22,agi.e), T=new amq(24,agi.e),
            W=new amq(27,agi.q), X=new amq(28,agi.q), aJ=new amq(66,agi.q),
            aA=new amq(57,agi.f), aR=new amq(74,agi.e), aV=new amq(78,agi.s),
            aX=new amq(80,agi.u), aZ=new amq(82,agi.v), bU=new amq(129,agi.e), bY=new amq(133,agi.f);
    public static final alg bB=new alg(110);
    public static final akj x = new akj(2);
    public static final akf au = (akf)new akf(51,31).a(1f).c(0);
    public static final amq aD = new amq(60,87,agi.c), aY = new amq(81,70,agi.w);
    public static final aje aj = new aje();
    public final int cm;
    public int cl;
    public amu cz = new amu();
    public final agi cB;
    public float cA=1, cC=.6f;
    tj tab;
    boolean randomTicks;
    protected boolean cq=true;
    protected amq D() { cq=false; return this; }
    public int a(int side) { return cl; }
    String texture, name;
    float hardness = 1.5f, resistance = 5f;
    public amq(int id, agi material) { this(id, 0, material); }
    public amq(int id, int tile, agi material) {
        if (id < 0 || id >= p.length || p[id] != null) throw new IllegalArgumentException("Invalid block ID " + id);
        this.cB = material;
        cm = id;
        cl = tile;
        p[id] = this;
        net.minecraftforge.common.Configuration.reserveId(id);
        r[id] = this instanceof akm ? 0 : 255;
    }
    public amq b(String key) { name = key; return this; }
    public amq a(tj value) { tab = value; return this; }
    public amq a(amu sound) { cz = sound; return this; }
    public amq b(boolean tick) { randomTicks = tick; return this; }
    public amq a(float level) { t[cm] = Math.max(0,Math.min(15,(int)(level*15))); return this; }
    public amq h(int opacity) { r[cm] = opacity; return this; }
    public amq b(float value) { resistance = value; return this; }
    public amq c(float value) { hardness = value; return this; }
    public amq s() { return c(-1f); }
    public amq setTextureFile(String path) { texture = path; return this; }
    public String getTextureFile() { return texture; }
    public boolean a(yc world, int x, int y, int z, qx player, int side, float hx, float hy, float hz) {
        return false;
    }
    public boolean b(yc world, int x, int y, int z) {
        return cm == 52 && y >= 0 && y < 128 && world.world.a(cm, x, y, z, false);
    }
}
