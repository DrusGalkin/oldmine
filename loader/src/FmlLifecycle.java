import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.*;
import java.io.File;
import java.lang.annotation.Annotation;
import java.lang.reflect.*;
import java.nio.file.Files;
import java.util.*;
import java.util.jar.JarFile;

/** One global phase at a time. Only the current mod owns Alpha registration calls. */
final class FmlLifecycle {
    private final Map<String,Entry> entries=new LinkedHashMap<>();
    private enum Phase { CONSTRUCT, INJECT, PRE, INIT, POST }
    private final File config;

    FmlLifecycle(File config) { this.config=config; }

    static class Entry {
        final Class<?> type;
        final File source;
        final String prefix,id;
        private Object instance;

        Entry(Class<?> type,File source,String prefix) {
            this.type=type;
            this.source=source;
            this.prefix=prefix;
            id=type.getAnnotation(Mod.class).modid();
            if (!id.matches("[A-Za-z0-9_.-]+")) throw new IllegalArgumentException("Invalid mod ID "+id);
        }
        void beforeConstruction() throws Exception {}
        void afterPostInit() throws Exception {}

        private void dispatch(Class<? extends Annotation> phase,Object event) throws Exception {
            for (Method method:type.getDeclaredMethods()) {
                if (!method.isAnnotationPresent(phase)) continue;
                if (method.getReturnType()!=void.class ||
                        !Arrays.equals(method.getParameterTypes(),new Class<?>[]{event.getClass()}))
                    throw new IllegalArgumentException("Invalid "+phase.getSimpleName()+" "+method);
                method.setAccessible(true);
                method.invoke(instance,event);
                System.out.printf("[OldMine] %s %s completed: %s%n",id,phase.getSimpleName(),method.getName());
            }
        }
    }

    void add(Entry entry) {
        if (entries.putIfAbsent(entry.id,entry)!=null)
            throw new IllegalArgumentException("Duplicate mod ID "+entry.id);
    }

    private void inject(Entry entry) throws Exception {
        for (Field field:entry.type.getDeclaredFields()) {
            SidedProxy proxy=field.getAnnotation(SidedProxy.class);
            Mod.Instance binding=field.getAnnotation(Mod.Instance.class);
            if (proxy==null && binding==null) continue;
            if (!Modifier.isStatic(field.getModifiers()) || (proxy!=null && binding!=null))
                throw new IllegalArgumentException("Invalid FML binding "+field);
            Object value;
            if (proxy!=null) {
                Class<?> client=entry.type.getClassLoader().loadClass(proxy.clientSide()).asSubclass(field.getType());
                value=client.getConstructor().newInstance();
            } else {
                Entry target=binding.value().isEmpty() ? entry : entries.get(binding.value());
                if (target==null) throw new IllegalArgumentException("Missing mod "+binding.value()+" for "+field);
                value=target.instance;
            }
            field.setAccessible(true);
            field.set(null,value);
        }
    }

    void run() throws Exception {
        Files.createDirectories(config.toPath());
        List<Entry> order=Dependencies.order(entries);
        for (Entry entry:order) {
            Mod mod=entry.type.getAnnotation(Mod.class);
            System.out.printf("[Loader] %s version=%s dependencies=%s source=%s%n",
                    entry.id,mod.version(),mod.dependencies(),entry.source.getName());
        }
        for (Phase phase:Phase.values()) for (Entry entry:order) {
            try (JarFile jar=entry.source.isDirectory() ? null : new JarFile(entry.source)) {
                AlphaContent.begin(entry.id,jar);
                AlphaTextures.prefix=entry.prefix;
                try {
                    switch (phase) {
                        case CONSTRUCT:
                            entry.beforeConstruction();
                            entry.instance=entry.type.getConstructor().newInstance();
                            break;
                        case INJECT:
                            inject(entry);
                            break;
                        case PRE:
                            entry.dispatch(Mod.PreInit.class,new FMLPreInitializationEvent(entry.source,config,entry.id));
                            break;
                        case INIT:
                            entry.dispatch(Mod.Init.class,new FMLInitializationEvent());
                            break;
                        case POST:
                            entry.dispatch(Mod.PostInit.class,new FMLPostInitializationEvent());
                            entry.afterPostInit();
                            break;
                    }
                } catch (InvocationTargetException ex) {
                    throw new IllegalStateException(entry.id+" "+phase+" ("+entry.source+"): "+ex.getCause(),ex.getCause());
                } catch (LinkageError ex) {
                    throw new IllegalStateException(entry.id+" "+phase+" ("+entry.source+"): "+ex,ex);
                } finally {
                    AlphaTextures.prefix="";
                    AlphaContent.end();
                }
            }
        }
    }
}
