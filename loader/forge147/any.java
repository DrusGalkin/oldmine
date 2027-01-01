/** Common tile position persisted before a mod's inventory and progress. */
public class any {
    public yc k;
    public int l,m,n;
    public void a(bq tag) { l=tag.e("x"); m=tag.e("y"); n=tag.e("z"); }
    public void b(bq tag) { tag.a("x",l); tag.a("y",m); tag.a("z",n); }
    private boolean dirty;
    public void d() { dirty=true; }
    public boolean dirty() { return dirty; }
}
