/** Stairs retain the material and tile of their source block. */
public class amh extends amq {
    final amq base;
    final int metadata;
    protected amh(int id,amq block,int meta) {
        super(id,block.cl,block.cB);
        base=block; metadata=meta;
        c(block.hardness); b(block.resistance); a(block.cz); a(tj.b);
    }
    public boolean c() { return false; }
    public boolean b() { return false; }
    public int d() { return 10; }
    public static boolean e(int id) { return id>=0 && id<p.length && p[id] instanceof amh; }
}
