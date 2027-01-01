/** Wall-mounted block, ladder render type. */
public class aks extends amq {
    protected aks(int id,int tile) { super(id,tile,agi.q); a(tj.c); }
    public boolean c() { return false; }
    public boolean b() { return false; }
    public int d() { return 8; }
    public boolean isLadder(yc world,int x,int y,int z) { return true; }
    @Override public boolean b(yc world,int x,int y,int z) {
        return world.a(x-1,y,z)>0 || world.a(x+1,y,z)>0 || world.a(x,y,z-1)>0 || world.a(x,y,z+1)>0;
    }
}
