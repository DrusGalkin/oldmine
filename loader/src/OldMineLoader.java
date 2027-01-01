import cpw.mods.fml.common.Mod;
import java.io.File;
import java.io.InputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.*;
import java.util.jar.*;
import net.minecraft.launchwrapper.VanillaTweaker;
import org.objectweb.asm.*;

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
        if (ly.n[1] == null) throw new IllegalStateException("Alpha block registry unavailable");
        File bridge = new File(System.getProperty("oldmine.bridge"));
        if (!bridge.isFile()) throw new IllegalArgumentException("Missing Forge bridge " + bridge);
        ForgeClasses api = new ForgeClasses(bridge.toURI().toURL());
        File[] files = directory.listFiles(f -> f.isFile() && f.getName().matches("(?i).+\\.(jar|zip)"));
        if (files == null) throw new IllegalArgumentException("Cannot read " + directory);
        Arrays.sort(files);
        FmlLifecycle lifecycle=new FmlLifecycle(new File(directory.getParentFile(),"config"));
        for (File file : files) {
            List<String> entries = discover(file);
            if (entries.isEmpty()) throw new IllegalArgumentException("No @Mod in " + file);
            // Ordinary delegation to the game's API classes, no bytecode transformer for mods.
            URL url = file.toURI().toURL();
            // Items can execute mod code long after init. Keep their defining loader alive.
            URLClassLoader mods = new URLClassLoader(new URL[]{url}, api);
            for (String name : entries) {
                Class<?> type = Class.forName(name, false, mods);
                if (type.getClassLoader() != mods || !url.equals(type.getProtectionDomain().getCodeSource().getLocation()))
                    throw new IllegalStateException("Shadowed mod class " + name);
                Mod mod = type.getAnnotation(Mod.class);
                if (!mod.dependencies().isEmpty() || !mod.acceptedMinecraftVersions().isEmpty())
                    throw new UnsupportedOperationException("Dependency/version constraints: " + mod.modid());
                lifecycle.add(new FmlLifecycle.Entry(type,file,""));
            }
        }
        lifecycle.run();
        AlphaContent.validateProfile(directory.getParentFile());
    }

    private static List<String> discover(File file) throws Exception {
        List<String> found = new ArrayList<>();
        try (JarFile jar = new JarFile(file)) {
            for (JarEntry entry : Collections.list(jar.entries())) {
                if (!entry.getName().endsWith(".class")) continue;
                try (InputStream input = jar.getInputStream(entry)) {
                    ClassReader reader = new ClassReader(input);
                    reader.accept(new ClassVisitor(Opcodes.ASM4) {
                        @Override public AnnotationVisitor visitAnnotation(String desc, boolean visible) {
                            if (visible && desc.equals(Type.getDescriptor(Mod.class)))
                                found.add(reader.getClassName().replace('/', '.'));
                            return null;
                        }
                    }, ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
                }
            }
        }
        return found;
    }
}
