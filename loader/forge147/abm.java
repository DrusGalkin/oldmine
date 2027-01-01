import java.util.Random;

/** Feature generators run inside the current chunk's protected write view. */
public abstract class abm {
    public abm() { this(false); }
    public abm(boolean notify) {}
    public abstract boolean a(yc world, Random rng, int x, int y, int z);
    protected void a(yc world, int x, int y, int z, int block) { world.e(x,y,z,block); }
    protected void a(yc world, int x, int y, int z, int block, int meta) {
        if (meta != 0) throw new UnsupportedOperationException("Generator metadata");
        a(world,x,y,z,block);
    }
}
