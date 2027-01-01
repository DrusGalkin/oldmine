public class wq implements wp {
    private final ur result;
    final Object[] pattern;
    wq(ur result,Object[] pattern) { this.result=result; this.pattern=pattern.clone(); }
    public ur b() { return result; }
}
