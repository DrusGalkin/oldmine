import java.io.File;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.*;

public final class LifecycleCheck {
    private static final StringBuilder trace=new StringBuilder();

    @Mod(modid="first",version="2.1",acceptedMinecraftVersions="[1.4.6,1.5)")
    public static class First {
        @Mod.Instance("second") static Second peer;
        @Mod.PreInit public void pre(FMLPreInitializationEvent event) {
            if (peer==null || peer!=Second.self) throw new AssertionError("Cross-mod binding");
            trace.append('a');
        }
        @Mod.Init public void init(FMLInitializationEvent event) { trace.append('c'); }
        @Mod.PostInit public void post(FMLPostInitializationEvent event) { trace.append('e'); }
    }

    @Mod(modid="second",dependencies="required-after:first@[2.0,3.0);before:absent")
    public static class Second {
        @Mod.Instance static Second self;
        @Mod.PreInit public void pre(FMLPreInitializationEvent event) { trace.append('b'); }
        @Mod.Init public void init(FMLInitializationEvent event) { trace.append('d'); }
        @Mod.PostInit public void post(FMLPostInitializationEvent event) { trace.append('f'); }
    }

    @Mod(modid="loop",dependencies="after:loop")
    public static class Cycle {}
    @Mod(modid="wrong",acceptedMinecraftVersions="[1.5,1.6)")
    public static class Wrong {}
    private static void reject(File game,Class<?> type,String reason) throws Exception {
        FmlLifecycle batch=new FmlLifecycle(new File(game,"config"));
        batch.add(new FmlLifecycle.Entry(type,game,""));
        try {
            batch.run();
            throw new AssertionError("Expected "+reason);
        } catch (IllegalArgumentException ex) {
            if (!ex.getMessage().contains(reason)) throw ex;
        }
    }
    static void run(File game) throws Exception {
        reject(game,Second.class,"needs first");
        reject(game,Cycle.class,"cycle");
        reject(game,Wrong.class,"requires Minecraft");
        if (Dependencies.accepts("[2.0,3.0)","3.0") || !Dependencies.accepts("[2.0,3.0)","2.10"))
            throw new AssertionError("Version range");
        System.out.println("PASS missing dependency, cycle, Minecraft target and version ranges");
        FmlLifecycle batch=new FmlLifecycle(new File(game,"config"));
        batch.add(new FmlLifecycle.Entry(Second.class,game,""));
        batch.add(new FmlLifecycle.Entry(First.class,game,""));
        try {
            batch.add(new FmlLifecycle.Entry(Second.class,game,""));
            throw new AssertionError("Duplicate FML mod ID accepted");
        } catch (IllegalArgumentException expected) {
            if (!expected.getMessage().contains("Duplicate mod ID")) throw expected;
        }
        batch.run();
        if (!"abcdef".equals(trace.toString())) throw new AssertionError("Phase order "+trace);
        System.out.println("PASS FML cross-mod injection, duplicate detection and global phase order");
    }
}
