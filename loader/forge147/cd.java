/** 1.4.7 NBT base. Use the Alpha writer for the shared subset of tags. */
public abstract class cd {
    private String name;
    protected cd(String name) { this.name=name; }
    public cd p(String name) { this.name=name; return this; }
    public String e() { return name; }
    public abstract byte a();
    public abstract cd b();
    abstract el alpha();
}
