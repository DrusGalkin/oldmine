/** Tameable entity state, separate from the unrelated Alpha class ml. */
public abstract class ml extends ox {
    private boolean tamed,sitting;
    private String owner="";
    public ml(yc world) { super(world); }
    public boolean m() { return tamed; }
    public void g(boolean value) { tamed=value; }
    public boolean n() { return sitting; }
    public void h(boolean value) { sitting=value; }
    public String o() { return owner; }
    public void a(String name) { owner=name; }
}
