import java.util.*;

public abstract class axa {
    public float p;
    public boolean q, s = true;
    public List<ayf> r = new ArrayList<>();
    public int t = 64, u = 32;
    public void a(lq entity, float phase, float stride, float time, float yaw, float pitch, float scale) {}
    public void a(float phase, float stride, float time, float yaw, float pitch, float scale, lq entity) {}
    public void a(md entity, float phase, float stride, float partial) {}
    public ayf a(Random rng) { return r.get(rng.nextInt(r.size())); }
}
