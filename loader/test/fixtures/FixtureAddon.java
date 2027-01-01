import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.registry.GameRegistry;

@Mod(modid="FixtureAddon",version="1",dependencies="required-after:FixtureBase@[2.0,3.0)")
public class FixtureAddon {
    @Mod.Instance("FixtureBase") public static FixtureBase base;
    @Mod.Init public void init(FMLInitializationEvent event) {
        if (base.sample==null) throw new IllegalStateException("Missing dependency item");
        amq block=new amq(1147,1,agi.e).b("sampleBlock").c(1.5f);
        GameRegistry.registerBlock(block,"sampleBlock");
        GameRegistry.addShapelessRecipe(new ur(block),base.sample,base.sample);
        GameRegistry.addSmelting(block.cm,new ur(base.sample),0f);
    }
}
