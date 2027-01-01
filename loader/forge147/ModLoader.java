import java.util.*;

/** Old ModLoader installs overrides after registering the blocks. Defer until load returns. */
public final class ModLoader {
    // At early initialization there is no client instance yet. G2 calls the static Minecraft.b().
    public static net.minecraft.client.Minecraft getMinecraftInstance() { return null; }
    private static final List<amq> blocks=new ArrayList<>();
    private static final List<Runnable> recipes=new ArrayList<>();
    public static void registerBlock(amq block) { blocks.add(block); }
    public static void addName(Object object,String name) { ForgeRegistry.addName(object,name); }
    public static int addOverride(String dest,String src) {
        if (!dest.equals("/terrain.png") && !dest.equals("/gui/items.png"))
            throw new IllegalArgumentException(dest);
        return AlphaTextures.tile(dest.equals("/terrain.png"),src,0);
    }
    public static void addRecipe(ur output,Object... args) {
        recipes.add(()->AlphaRecipes.addRecipe(output,args));
    }
    public static void addSmelting(int id,ur result,float xp) {
        recipes.add(()->AlphaRecipes.addSmelting(id,result,xp));
    }
    public static void start(Class<?> entry) throws Exception {
        BaseMod mod=entry.asSubclass(BaseMod.class).getConstructor().newInstance();
        if (!"1.4.7".equals(mod.getVersion())) throw new UnsupportedOperationException(mod.getVersion());
        mod.load();
        for(amq block:blocks) {
            ForgeRegistry.registerBlockAtTile(block,block.name,block.cl);
            int fuel=mod.addFuel(block.cm,0);
            if(fuel>0) AlphaContent.registerFuel(AlphaContent.resolve(block.cm),fuel);
        }
        for(Runnable recipe:recipes) recipe.run();
    }
}
