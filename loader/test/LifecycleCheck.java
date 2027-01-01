import java.io.File;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.*;

public final class LifecycleCheck {
    private static final StringBuilder trace=new StringBuilder();

    @Mod(modid="first")
    public static class First {
        @Mod.Instance("second") static Second peer;
        @Mod.PreInit public void pre(FMLPreInitializationEvent event) {
            if (peer==null || peer!=Second.self) throw new AssertionError("Cross-mod binding");
            trace.append('a');
        }
        @Mod.Init public void init(FMLInitializationEvent event) { trace.append('c'); }
        @Mod.PostInit public void post(FMLPostInitializationEvent event) { trace.append('e'); }
    }

    @Mod(modid="second")
    public static class Second {
        @Mod.Instance static Second self;
        @Mod.PreInit public void pre(FMLPreInitializationEvent event) { trace.append('b'); }
        @Mod.Init public void init(FMLInitializationEvent event) { trace.append('d'); }
        @Mod.PostInit public void post(FMLPostInitializationEvent event) { trace.append('f'); }
    }

    static void run(File game) throws Exception {
        FmlLifecycle batch=new FmlLifecycle(new File(game,"config"));
        batch.add(new FmlLifecycle.Entry(First.class,game,""));
        batch.add(new FmlLifecycle.Entry(Second.class,game,""));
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
