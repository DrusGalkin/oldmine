package cpw.mods.fml.common.network;
import java.util.*;

public final class NetworkRegistry {
    private static final NetworkRegistry registry=new NetworkRegistry();
    private final Map<Object,IGuiHandler> handlers=new IdentityHashMap<>();
    public static NetworkRegistry instance() { return registry; }
    public void registerGuiHandler(Object owner, IGuiHandler handler) {
        handlers.put(Objects.requireNonNull(owner),Objects.requireNonNull(handler));
    }
    public IGuiHandler getGuiHandler(Object owner) { return handlers.get(owner); }
    public int size() { return handlers.size(); }
}
