public class qr extends qj {
    private boolean child;
    public qr(yc world) { super(world); aG = "/mob/zombie.png"; }
    public boolean m() { return child; }
    public void f(boolean value) { child = value; }
    @Override public int c(lq target) { return 4; }
}
