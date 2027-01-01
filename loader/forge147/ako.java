/** Slowing ground uses a recessed top and reduces horizontal motion on contact. */
public class ako extends amq {
    public ako(int id,int tile) { super(id,tile,agi.p); a(tj.b); a(0,0,0,1,.875f,1); }
    public void a(yc world,int x,int y,int z,lq actor) { actor.w*=.4; actor.y*=.4; }
}
