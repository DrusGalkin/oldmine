public abstract class aaq {
    public yc a;
    public int h;
    public boolean e, f;
    public void setDimension(int id) { h = id; }
    public abstract String l();
    public String getSaveFolder() { return h == 0 ? null : "DIM" + h; }
    public long getSeed() { return a.world.u; }
    public yy getBiomeGenForCoords(int x, int z) { return ForgeDimensions.biome(getSeed(), x, z); }
}
