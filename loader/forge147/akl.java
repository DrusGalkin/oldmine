public abstract class akl extends amq {
    private final boolean full;
    public akl(int id,boolean full,agi material) {
        super(id,6,material);
        this.full=full;
        if (!full) a(0,0,0,1,.5f,1);
    }
    public boolean c() { return full; }
    public boolean b() { return full; }
    public int a(java.util.Random random) { return full ? 2 : 1; }
    public int b(int meta) { return meta & 7; }
    public abstract String d(int meta);

    static akl stone(int id,boolean full) {
        return new akl(id,full,agi.e) {
            public String d(int meta) {
                String[] kinds = {"stone","sand","wood","cobble","brick","smoothStone","netherBrick"};
                int kind=b(meta);
                return "tile.stoneSlab."+kinds[kind<kinds.length ? kind : 0];
            }
        };
    }
}
