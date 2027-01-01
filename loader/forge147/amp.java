/** Pane descriptor. Connected shapes need a separate Alpha renderer. */
public class amp extends amq {
    private final int edge;
    private final boolean drops;
    protected amp(int id,int tile,int edge,agi material,boolean drops) {
        super(id,tile,material);
        this.edge = edge;
        this.drops = drops;
        h(0);
    }
    public int p() { return edge; }
    public int a(int meta,java.util.Random random,int fortune) { return drops ? cm : 0; }
    public boolean c() { return false; }
    public boolean b() { return false; }
    public int d() { return 18; }
}
