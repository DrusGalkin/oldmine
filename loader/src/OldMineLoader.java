import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.*;
import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.io.File;
import java.io.InputStream;
import java.lang.reflect.Method;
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
        ForgeClasses(URL bridge) { super(new URL[]{bridge}, OldMineLoader.class.getClassLoader()); }
        @Override protected synchronized Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
            if (name.indexOf('.') >= 0 || findResource(name+".class") == null)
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
        Set<String> ids = new HashSet<>();
        for (File file : files) {
            List<String> entries = discover(file);
            if (entries.isEmpty()) throw new IllegalArgumentException("No @Mod in " + file);
            // Ordinary delegation to the game's API classes, no bytecode transformer for mods.
            URL url = file.toURI().toURL();
            // Items can execute mod code long after init. Keep their defining loader alive.
            URLClassLoader mods = new URLClassLoader(new URL[]{url}, api);
            try (JarFile resources = new JarFile(file)) {
                for (String name : entries) {
                    Class<?> type = Class.forName(name, false, mods);
                    if (type.getClassLoader() != mods || !url.equals(type.getProtectionDomain().getCodeSource().getLocation()))
                        throw new IllegalStateException("Shadowed mod class " + name);
                    Mod mod = type.getAnnotation(Mod.class);
                    if (mod.modid().isEmpty() || !ids.add(mod.modid()))
                        throw new IllegalArgumentException("Missing or duplicate mod ID " + mod.modid());
                    if (!mod.dependencies().isEmpty() || !mod.acceptedMinecraftVersions().isEmpty())
                        throw new UnsupportedOperationException("Dependency/version constraints: " + mod.modid());
                    AlphaContent.begin(mod.modid(), resources);
                    try {
                        initialize(type, file, new File(directory.getParentFile(), "config"));
                    } finally {
                        AlphaContent.end();
                    }
                    System.out.println("[OldMine] @Mod.Init OK " + mod.modid() + " " + mod.version() + " from " + file);
                }
            }
        }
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

    static void initialize(Class<?> type, File source, File config) throws Exception {
        String id = type.getAnnotation(Mod.class).modid();
        if (!id.matches("[A-Za-z0-9_.-]+")) throw new IllegalArgumentException("Invalid mod ID " + id);
        java.nio.file.Files.createDirectories(config.toPath());
        Object mod = type.getConstructor().newInstance();
        for (Field field : type.getDeclaredFields()) {
            SidedProxy proxy = field.getAnnotation(SidedProxy.class);
            if (proxy != null) {
                if (!Modifier.isStatic(field.getModifiers())) throw new IllegalArgumentException(field.toString());
                Class<?> client = type.getClassLoader().loadClass(proxy.clientSide()).asSubclass(field.getType());
                field.setAccessible(true);
                field.set(null, client.getConstructor().newInstance());
            }
            Mod.Instance binding = field.getAnnotation(Mod.Instance.class);
            if (binding == null) continue;
            if (!binding.value().isEmpty() && !binding.value().equals(id))
                throw new UnsupportedOperationException("Cross-mod injection: " + binding.value());
            if (!Modifier.isStatic(field.getModifiers())) throw new IllegalArgumentException(field.toString());
            field.setAccessible(true);
            field.set(null, mod);
        }
        dispatch(mod, Mod.PreInit.class, new FMLPreInitializationEvent(source, config, id));
        if (!dispatch(mod, Mod.Init.class, new FMLInitializationEvent()))
            throw new IllegalArgumentException("Missing @Mod.Init in " + type);
        dispatch(mod, Mod.PostInit.class, new FMLPostInitializationEvent());
    }

    private static boolean dispatch(Object mod, Class<? extends Annotation> phase, Object event) throws Exception {
        boolean invoked = false;
        for (Method method : mod.getClass().getDeclaredMethods()) {
            if (!method.isAnnotationPresent(phase)) continue;
            if (method.getReturnType() != void.class ||
                    !Arrays.equals(method.getParameterTypes(), new Class<?>[]{event.getClass()}))
                throw new IllegalArgumentException("Invalid " + phase.getSimpleName() + " " + method);
            method.setAccessible(true);
            method.invoke(mod, event);
            System.out.println("[OldMine] " + phase.getSimpleName() + " completed: " + method.getName());
            invoked = true;
        }
        return invoked;
    }
}
