/** Container slot, bound to the backing inventory rather than a stack copy. */
public class sr {
    public final la f;
    public int g,h,i;
    private final int index;
    public sr(la inventory,int slot,int x,int y) {
        if (slot<0 || slot>=inventory.k_()) throw new IndexOutOfBoundsException("Slot "+slot);
        f=inventory; index=slot; h=x; i=y;
    }
    public boolean a(ur stack) { return true; }
    public ur c() { return f.a(index); }
    public boolean d() { return c()!=null; }
    public void c(ur stack) { f.a(index,stack); e(); }
    public ur a(int amount) { return f.a(index,amount); }
    public void e() { f.d(); }
    public void a(qx player,ur stack) { e(); }
    public void a(ur old,ur next) { if (old!=next) e(); }
}
