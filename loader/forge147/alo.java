public class alo extends amq {
    private final alp trigger;
    protected alo(int id,int tile,alp trigger,agi material) {
        super(id,tile,material);
        this.trigger = trigger;
        a(.0625f,0,.0625f,.9375f,.0625f,.9375f);
        h(0);
    }
    public boolean c() { return false; }
    public boolean b() { return false; }
}
