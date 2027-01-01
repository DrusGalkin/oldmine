/** Player capabilities seen by the Forge tick handler. Do not write unported
 * equipment bonuses or creative flight back to a survival save. */
public final class qv {
    public boolean c,d;
    private float walkSpeed=.1f;
    int updates;
    public void b(float value) {
        if (!Float.isFinite(value) || value<0) throw new IllegalArgumentException("Invalid walk speed");
        walkSpeed=value;
        updates++;
    }
    public float b() { return walkSpeed; }
}
