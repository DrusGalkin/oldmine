/** Common Forge tool material, damage and efficiency. */
public class tw extends up {
    public float a;
    public int co;
    protected uq b;
    private final amq[] effective;
    protected tw(int id,int damage,uq material,amq[] effective) {
        super(id);
        this.effective=effective;
        tool=b=material;
        ck=1;
        e(material.a());
        a=material.b();
        co=damage+material.c();
        a(tj.i);
    }
    public float a(ur stack,amq block) {
        for (amq match : effective) if (block==match) return a;
        return 1f;
    }
    public float getStrVsBlock(ur stack,amq block,int meta) { return a(stack,block); }
    public int a(lq target) { return co; }
    public boolean n_() { return true; }
    public int c() { return b.e(); }
    public String g() { return b.name(); }
}
