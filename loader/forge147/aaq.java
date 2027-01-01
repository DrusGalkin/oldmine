public abstract class aaq {
    public yc a;
    public zd d;
    public final float[] g=new float[16];
    public int h;
    public boolean e, f;
    public void setDimension(int id) { h = id; }
    public abstract String l();
    public String getSaveFolder() { return h == 0 ? null : "DIM" + h; }
    public long getSeed() { return a.world.u; }
    public void b() { d=new zd(); }
    public yy getBiomeGenForCoords(int x, int z) {
        return d==null ? ForgeDimensions.biome(getSeed(),x,z) : d.a(x,z);
    }
}
