package cpw.mods.fml.client;
import net.minecraft.client.Minecraft;

/** Registration-time texture context. Isolated from the actual Alpha client. */
public final class FMLClientHandler {
    private static final FMLClientHandler handler=new FMLClientHandler();
    private final Minecraft client=new Minecraft();
    public static FMLClientHandler instance() { return handler; }
    public Minecraft getClient() { return client; }
}
