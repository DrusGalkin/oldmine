package cpw.mods.fml.common;

import cpw.mods.fml.relauncher.Side;

public final class FMLCommonHandler {
    private static final FMLCommonHandler INSTANCE = new FMLCommonHandler();
    public static FMLCommonHandler instance() { return INSTANCE; }
    public Side getSide() { return Side.CLIENT; }
}
