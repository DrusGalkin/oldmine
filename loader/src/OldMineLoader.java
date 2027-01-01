import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.*;
import net.minecraft.launchwrapper.VanillaTweaker;

/** Forge 6.6 subset for trusted, independent mods. */
public final class OldMineLoader {
    // In Alpha md is a vanilla item. In 1.4.7 it is EntityLiving.
    static final class ForgeClasses extends URLClassLoader {
        boolean legacyClient;
        ForgeClasses(URL bridge) { super(new URL[]{bridge}, OldMineLoader.class.getClassLoader()); }
        @Override protected synchronized Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
            boolean client = legacyClient && name.equals("net.minecraft.client.Minecraft");
            if (!client && (name.indexOf('.') >= 0 || findResource(name+".class") == null))
                return super.loadClass(name, resolve);
            Class<?> type = findLoadedClass(name);
            if (type == null) type = findClass(name);
            if (resolve) resolveClass(type);
            return type;
        }
    }

    public static void main(String[] args) throws Exception {
        if (System.getProperty("oldmine.pack")!=null) FourMods.load(VanillaTweaker.gameDir);
        else load(new File(VanillaTweaker.gameDir, "mods"));
        net.minecraft.client.Minecraft.main(args);
    }

    public static void load(File directory) throws Exception {
        AlphaContent.reserveExisting(directory.getParentFile());
        if (ly.n[1] == null) throw new IllegalStateException("Alpha block registry unavailable");
        FmlLifecycle lifecycle=new FmlLifecycle(new File(directory.getParentFile(),"config"));
        discover(directory,lifecycle);
        lifecycle.run();
        AlphaContent.validateProfile(directory.getParentFile());
    }

    static void discover(File directory,FmlLifecycle lifecycle) throws Exception {
        List<ModDiscovery> mods=ModDiscovery.directory(directory);
        if (mods.isEmpty()) return;
        URL bridge=new File(System.getProperty("oldmine.bridge")).toURI().toURL();
        // Share one API and mod class space for typed references between ordinary FML archives.
        Set<URL> roots=new LinkedHashSet<>();
        for (ModDiscovery mod:mods) if (!mod.legacy) roots.add(mod.root());
        URLClassLoader shared=new URLClassLoader(roots.toArray(new URL[0]),new ForgeClasses(bridge));
        for (ModDiscovery mod:mods) {
            if (mod.legacy) {
                ForgeClasses api=new ForgeClasses(bridge);
                Class<?> type=mod.resolve(new URLClassLoader(new URL[]{mod.root()},api));
                mod.startLegacy(api,type,mod.name);
            } else lifecycle.add(new FmlLifecycle.Entry(mod.resolve(shared),mod.source,mod.prefix));
        }
    }
}
