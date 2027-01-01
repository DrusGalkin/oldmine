public class amy extends amq {
    protected boolean c;
    protected amy(int id,int tile,agi material,boolean transparent) {
        super(id,tile,material);
        c = transparent;
        h(0);
    }
    public boolean c() { return false; }
    public boolean a(ym world,int x,int y,int z,int side) { return c || world.a(x,y,z)!=cm; }
}
