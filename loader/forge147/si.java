/** Merchant inputs and output, without a network trade session. */
public class si extends ld {
    protected final qx player;
    protected final xs merchant;
    protected int selected;
    public si(qx player,xs merchant) {
        super("merchant",3);
        this.player=player; this.merchant=merchant;
    }
    public void c(int index) { selected=index; g(); }
    public void g() { a(2,null); }
}
