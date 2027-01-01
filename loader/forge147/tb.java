/** Bow use maps to Alpha's immediate shot. The callback sees 20 ticks of draw. */
public class tb extends up {
    public tb(int index) { super(index); ck=1; e(384); a(tj.j); }
    public int c_(ur item) { return 72000; }
    public vs b_(ur item) { return vs.e; }
    public int c() { return 1; }
    public void a(ur stack,yc world,qx player,int remaining) {
        net.minecraftforge.event.entity.player.ArrowLooseEvent event =
                new net.minecraftforge.event.entity.player.ArrowLooseEvent(player,stack,c_(stack)-remaining);
        if (net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(event) || event.charge < 1) return;
        if (world.d(new qz(world,player,1f))) stack.a(1,player);
    }
    void shoot(ev stack,cn world,dm player) {
        int ammo=-1;
        for (int i=0;i<player.b.a.length;i++) {
            ev slot=player.b.a[i];
            if (slot != null && slot.c==262 && slot.a>0) { ammo=i; break; }
        }
        if (ammo<0) return;
        yc context = new ayp(world);
        qx actor = new qx(context,player);
        ur copy = new ur(this,stack.a,stack.d);
        net.minecraftforge.event.entity.player.ArrowNockEvent event =
                new net.minecraftforge.event.entity.player.ArrowNockEvent(actor,copy);
        if (net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(event)) return;
        a(copy,context,actor,c_(copy)-20);
        if (!context.fired) return;
        if (--player.b.a[ammo].a == 0) player.b.a[ammo]=null;
        stack.a=copy.a;
        stack.d=copy.j();
    }
}
