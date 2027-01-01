public class ba extends bj {
    private final Object fallback;
    public ba(Object fallback) { this.fallback=fallback; }
    public Object a(Object key) { return a.getOrDefault(key,fallback); }
}
