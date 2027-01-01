/** Food properties. Alpha consumes food immediately and restores health. */
public class uk extends up {
    public final int a=32;
    private final int value;
    private final float saturation;
    private final boolean meat;
    boolean always;
    int potion,seconds,amplifier;
    float chance;
    public uk a(int potion,int seconds,int amplifier,float chance) {
        this.potion=potion;
        this.seconds=seconds;
        this.amplifier=amplifier;
        this.chance=chance;
        return this;
    }
    public uk(int id,int points,float modifier,boolean meat) {
        super(id); value=points; saturation=modifier; this.meat=meat; a(tj.h);
    }
    public uk(int id,int points,boolean meat) { this(id,points,.6f,meat); }
    public int g() { return value; }
    public float h() { return saturation; }
    public boolean i() { return meat; }
    public uk j() { always=true; return this; }
    public int c_(ur item) { return a; }
    public vs b_(ur item) { return vs.b; }
}
