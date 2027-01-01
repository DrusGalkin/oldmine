package cpw.mods.fml.common.registry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.common.*;
import java.util.*;
public final class TickRegistry {
    private static final Map<Side,List<ITickHandler>> handlers = new EnumMap<>(Side.class);
    public static void registerTickHandler(ITickHandler handler, Side side) {
        handlers.computeIfAbsent(side, key -> new ArrayList<>()).add(handler);
    }
    /** A mod whose Init stopped early must not receive ticks from Alpha. */
    public static void discard(ClassLoader mod) {
        for (List<ITickHandler> list : handlers.values()) {
            list.removeIf(handler -> handler.getClass().getClassLoader() == mod);
        }
    }
    public static void client(boolean start) {
        for (ITickHandler handler : handlers.getOrDefault(Side.CLIENT,Collections.emptyList())) {
            if (!handler.ticks().contains(TickType.CLIENT)) continue;
            if (start) handler.tickStart(EnumSet.of(TickType.CLIENT));
            else handler.tickEnd(EnumSet.of(TickType.CLIENT));
        }
    }
}
