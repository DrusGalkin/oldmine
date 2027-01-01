public class amx extends amq {
    protected amx(int id,int tile) { super(id,tile,agi.q); a(tj.c); b(true); }
    public boolean c() { return false; }
    public boolean b() { return false; }
    public int d() { return 2; }
    @Override public boolean b(yc world,int x,int y,int z) {
        return world.a(x,y-1,z)>0 || world.a(x-1,y,z)>0 || world.a(x+1,y,z)>0 ||
                world.a(x,y,z-1)>0 || world.a(x,y,z+1)>0;
    }
}
