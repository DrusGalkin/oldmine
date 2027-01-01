import java.util.ArrayList;

public class by extends cd {
    private final ArrayList<cd> entries=new ArrayList<>();
    public by() { this(""); }
    public by(String name) { super(name); }
    public byte a() { return 9; }
    public int c() { return entries.size(); }
    public void a(cd tag) {
        if (!entries.isEmpty() && tag.a()!=entries.get(0).a())
            throw new IllegalArgumentException("Mixed NBT list types");
        entries.add(tag);
    }
    public cd a(int index) { return entries.remove(index); }
    public cd b(int index) { return entries.get(index); }
    public cd b() {
        by copy=new by(e());
        for (cd entry : entries) copy.a(entry.b());
        return copy;
    }
    ki alpha() {
        ki list=new ki();
        for (cd entry : entries) list.a(entry.alpha());
        return list;
    }
}
