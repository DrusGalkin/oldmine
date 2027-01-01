import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.registry.GameRegistry;

@Mod(modid="FixtureBase",version="2.1",acceptedMinecraftVersions="[1.4.7]")
public class FixtureBase {
    public up sample;
    @Mod.Init public void init(FMLInitializationEvent event) {
        sample=new up(12000-256).b("sample").setTextureFile("/sample.png");
        GameRegistry.registerItem(sample,"sample");
    }
}
