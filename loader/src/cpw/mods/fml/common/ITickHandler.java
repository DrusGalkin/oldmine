package cpw.mods.fml.common;
import java.util.EnumSet;
public interface ITickHandler {
    void tickStart(EnumSet<TickType> type, Object... data);
    void tickEnd(EnumSet<TickType> type, Object... data);
    EnumSet<TickType> ticks();
    String getLabel();
}
