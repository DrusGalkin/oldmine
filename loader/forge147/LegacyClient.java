import cpw.mods.fml.client.FMLClientHandler;
import net.minecraft.client.Minecraft;

public class LegacyClient implements AlphaClient.View {
    private final aul menu=new aul();
    public aul r=menu;
    public final atr v=new atr();
    public ays g;
    public ayp e;
    public final bba o=new bba();
    public static Minecraft x() { return FMLClientHandler.instance().getClient(); }
    public void sync(cn world,dm player,boolean gui) {
        r=gui || player==null || world==null ? menu : null;
        if (world==null || player==null) { e=null; g=null; return; }
        if (e==null || e.world!=world) e=new ayp(world);
        if (g==null || g.entity!=player || g.p!=e) g=new ays(e,player);
        g.attach(player);
        g.bJ.read(player);
    }
    public int armor(int slot) { return g==null || g.bJ.b[slot]==null ? 0 : g.bJ.b[slot].c; }
    public int speedUpdates() { return g==null ? 0 : g.cd.updates; }
}
