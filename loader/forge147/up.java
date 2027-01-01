/** Item in the obfuscated 1.4.7 API. */
public class up implements AlphaContent.Use {
    public static final up[] e = new up[32000];
    public static final up l = vanilla(262), n = vanilla(264), o = vanilla(265), K = vanilla(287),
            M = vanilla(289), N = vanilla(290), aq = vanilla(319), aD = vanilla(332), aG = vanilla(335),
            aM = vanilla(341), aU = vanilla(349), aW = vanilla(351), aX = vanilla(352), bi = vanilla(363),
            bk = vanilla(365), bm = vanilla(367), bn = vanilla(368), bo = vanilla(369), bp = vanilla(370),
            bq = vanilla(371), bt = vanilla(374), bu = vanilla(375), bx = vanilla(378), bS = vanilla(399);
    public static final up m=vanilla(263), p=vanilla(266), z=vanilla(276), F=vanilla(282),
            L=vanilla(288), T=vanilla(296), U=vanilla(297), ad=vanilla(306), ae=vanilla(307),
            af=vanilla(308), ag=vanilla(309), ah=vanilla(310), ai=vanilla(311), aj=vanilla(312),
            ak=vanilla(313), ap=vanilla(318), aC=vanilla(331), aL=vanilla(340), aP=vanilla(344),
            aS=vanilla(347), aT=vanilla(348), bf=vanilla(360), bw=vanilla(377), bA=vanilla(381);
    public static final up aw = vanilla(325), ax = vanilla(326), ay = vanilla(327);
    public static final va bs = new va();
    public static final up j=vanilla(260), aY=vanilla(353);
    public static final up D = vanilla(280);
    AlphaContent.Gear gear;
    uq tool;
    int wear;
    public final int cj;
    public int cl, ck = 64;
    String name, texture;
    private static up vanilla(int id) { return new up(id - 256); }
    public up(int index) {
        cj = index + 256;
        net.minecraftforge.common.Configuration.reserveId(cj);
        if (e[cj] == null) e[cj] = this;
    }
    public up b(String key) { name = key; return this; }
    public up c(int index) { cl = index; return this; }
    public int b(int damage) { return cl; }
    public up b(int x, int y) { return c(x + 16 * y); }
    public up e(int durability) { wear = durability; return this; }
    public int m() { return wear; }
    public int a(lq target) { return 1; }
    public int k() { return ck; }
    public up d(int limit) { ck = limit; return this; }
    public up a(tj tab) { return this; }
    public up setTextureFile(String path) { texture = path; return this; }
    public String getTextureFile() { return texture; }

    public boolean a(ur stack, qx player, yc world, int x, int y, int z, int side, float hx, float hy, float hz) {
        return false;
    }

    @Override public final boolean apply(ev stack, dm player, cn world, int x, int y, int z, int side) {
        if (stack.a <= 0) return false;
        ur copy = new ur(this, stack.a, stack.d);
        yc context = new yc(world);
        if (!a(copy, new qx(), context, x, y, z, side, .5f, .5f, .5f)) return false;
        if (copy.a < 0 || copy.a > stack.a || !context.commit()) return false;
        stack.a = copy.a;
        return true;
    }
}
