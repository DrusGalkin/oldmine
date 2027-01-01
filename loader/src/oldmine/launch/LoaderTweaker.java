package oldmine.launch;

import net.minecraft.launchwrapper.VanillaTweaker;

/** Keep the stock 1.5 launch setup, running our entry point inside the game class loader. */
public final class LoaderTweaker extends VanillaTweaker {
    @Override public String getLaunchTarget() {
        return "OldMineLoader";
    }
}
