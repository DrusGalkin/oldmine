import java.util.*;

public abstract class rq {
    public final List<sr> c=new ArrayList<>();
    protected final List<rw> e=new ArrayList<>();
    protected sr a(sr slot) { slot.g=c.size(); c.add(slot); return slot; }
    public sr a(int index) { return c.get(index); }
    public void a(rw listener) {
        if (e.contains(listener)) throw new IllegalStateException("Duplicate container listener");
        e.add(listener);
    }
    public void a(la inventory) { b(); }
    private final List<ur> previous=new ArrayList<>();
    public void b() {
        for (sr slot:c) {
            if (previous.size()<=slot.g) previous.add(null);
            ur old=previous.get(slot.g), now=slot.c();
            if (old==null && now==null) continue;
            if (old!=null && now!=null && old.d==null && now.d==null && ur.b(old,now)) continue;
            previous.set(slot.g,now==null ? null : now.l());
            for (rw listener:e) listener.a(this,slot.g,now==null ? null : now.l());
        }
    }
    public void b(qx player) { e.clear(); }
    public void b(int field,int value) { throw new UnsupportedOperationException("Container field "+field); }
}
