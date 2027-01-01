/** Container factory. Native tile persistence is not implemented. */
public abstract class akb extends amq {
    protected akb(int id, agi material) { super(id,material); }
    protected akb(int id, int tile, agi material) { super(id,tile,material); }
    public abstract any a(yc world);
    public any createNewTileEntity(yc world, int metadata) { return a(world); }
}
