/** WorldChunkManagerHell-style fixed biome selection. */
public class zg extends zd {
    private final yy biome;
    public final float temperature,rainfall;
    public zg(yy biome,float temperature,float rainfall) {
        this.biome=java.util.Objects.requireNonNull(biome);
        this.temperature=temperature;
        this.rainfall=rainfall;
    }
    @Override public yy a(int x,int z) { return biome; }
}
