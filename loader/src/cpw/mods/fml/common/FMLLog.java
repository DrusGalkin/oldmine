package cpw.mods.fml.common;

import java.util.logging.*;

public final class FMLLog {
    private static final Logger main = Logger.getLogger("ForgeModLoader");
    public static Logger getLogger() { return main; }
    public static void log(String name, Level level, Throwable err, String fmt, Object... args) {
        Logger.getLogger(name).log(level, String.format(fmt,args), err);
    }
    public static void log(String name, Level level, String fmt, Object... args) { log(name,level,null,fmt,args); }
    public static void log(Level level, Throwable err, String fmt, Object... args) { log(main.getName(),level,err,fmt,args); }
    public static void log(Level level, String fmt, Object... args) { log(main.getName(),level,null,fmt,args); }
    public static void severe(String fmt,Object... args) { log(Level.SEVERE,fmt,args); }
    public static void warning(String fmt,Object... args) { log(Level.WARNING,fmt,args); }
    public static void info(String fmt,Object... args) { log(Level.INFO,fmt,args); }
    public static void fine(String fmt,Object... args) { log(Level.FINE,fmt,args); }
    public static void finer(String fmt,Object... args) { log(Level.FINER,fmt,args); }
    public static void finest(String fmt,Object... args) { log(Level.FINEST,fmt,args); }
}
