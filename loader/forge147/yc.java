import java.util.Arrays;

/** Defer spawner placement until the mod supplies a mob supported by Alpha. */
public class yc implements ym {
    final cn world;
    private int x, y, z;
    private ans spawner;
    private String sound;
    private float volume, pitch;

    private final ga chunk;
    public final aaq u;
    public final boolean I = false;
    public int s;
    boolean fired;
    yc(cn world) { this(world,null); }
    yc(ga chunk) { this(chunk.d,chunk); }
    private yc(cn world, ga chunk) {
        this.world = world;
        s = world.l;
        this.chunk = chunk;
        u = ForgeDimensions.createProviderFor(AlphaDimensions.id(world));
        u.a = this;
    }
    public yy a(int x, int z) { return u.getBiomeGenForCoords(x,z); }
    public long E() { return world.u; }
    public void a(String particle,double x,double y,double z,double vx,double vy,double vz) {
        if (chunk==null) world.a(particle,x,y,z,vx,vy,vz);
    }
    public long G() { return world.c; }
    public xx a(lq source,double x,double y,double z,float power,boolean fire) {
        if (chunk!=null || fire) throw new UnsupportedOperationException("Unsupported explosion");
        world.a(source==null ? null : source.entity,x,y,z,power);
        return new xx(this,source,x,y,z,power);
    }
    public boolean d(lq entity) {
        if (chunk != null || entity.p != this || entity.entity != null) return false;
        if (entity instanceof ri) {
            if (entity.L) return false;
            kg carrier=((ri)entity).carrier();
            if (!world.a(carrier)) return false;
            entity.entity=carrier;
            return true;
        }
        if (entity instanceof qz) {
            if (fired) return false;
            kg arrow = ((qz)entity).arrow();
            if (!world.a(arrow)) return false;
            entity.entity=arrow;
            fired=true;
            return true;
        }
        if (!(entity instanceof px)) throw new UnsupportedOperationException("Unsupported entity spawn");
        dx drop = ((px)entity).drop();
        if (!world.a(drop)) return false;
        entity.entity = drop;
        return true;
    }
    public int a(int x, int y, int z) {
        if (chunk == null) return world.a(x, y, z);
        if (y < 0 || y > 127 || (x >> 4) != chunk.j || (z >> 4) != chunk.k) return 0;
        return chunk.b[index(x,y,z)] & 255;
    }
    boolean insideChunk(int x,int z) {
        return chunk!=null && (x>>4)==chunk.j && (z>>4)==chunk.k;
    }
    void treeBlock(int x,int y,int z,int id) {
        if (!insideChunk(x,z) || y<0 || y>127 || (id!=3 && id!=17 && id!=18))
            throw new IllegalArgumentException("Invalid tree block");
        chunk.b[index(x,y,z)]=(byte)id;
    }
    private int index(int x, int y, int z) { return ((x & 15) << 11) | ((z & 15) << 7) | y; }
    public void a(double x, double y, double z, String sound, float volume, float pitch) {
        this.sound = sound;
        this.volume = volume;
        this.pitch = pitch;
    }
    public boolean e(int x, int y, int z, int id) {
        if (chunk != null) {
            if (a(x,y,z) != 1) return false;
            chunk.b[index(x,y,z)] = (byte) AlphaContent.ore(id);
            return true;
        }
        if (id != 52 || spawner != null) throw new UnsupportedOperationException("Unsupported placement");
        this.x = x;
        this.y = y;
        this.z = z;
        spawner = new ans();
        return true;
    }
    public any q(int x, int y, int z) {
        return this.x == x && this.y == y && this.z == z ? spawner : null;
    }
    boolean commit() {
        if (spawner == null) return true;
        if (!Arrays.asList("Pig", "Sheep", "Cow", "Chicken", "Creeper", "Spider", "Skeleton",
                "Slime", "Zombie", "Giant").contains(spawner.mob)) return false;
        if (world.a(x, y, z) != 0 || !world.a(52, x, y, z, false) || !world.d(x, y, z, 52)) return false;
        bd tile = (bd) world.b(x, y, z);
        tile.b = spawner.mob;
        tile.j_();
        if (sound != null) world.a(x + .5, y + .5, z + .5, sound, volume, pitch);
        return true;
    }
}
