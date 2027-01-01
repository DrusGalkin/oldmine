import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.util.*;
import java.util.jar.*;
import java.util.stream.Stream;
import org.objectweb.asm.*;

/** Read class names and entry points without initializing mod code. */
final class ModDiscovery {
    final File source;
    final String name,prefix;
    final boolean legacy;

    private ModDiscovery(File source,String path,ClassReader reader,boolean legacy) throws IOException {
        this.source=source;
        this.legacy=legacy;
        name=reader.getClassName().replace('/','.');
        String suffix=reader.getClassName()+".class";
        if (!path.endsWith(suffix)) throw new IOException("Wrong entry path "+path);
        prefix=path.substring(0,path.length()-suffix.length());
        if (!prefix.isEmpty() && (!prefix.endsWith("/") || prefix.contains("..") || prefix.startsWith("/")))
            throw new IOException("Invalid archive prefix "+prefix);
    }
    URL root() throws IOException {
        URL url=source.toURI().toURL();
        if (prefix.isEmpty()) return url;
        if (source.isDirectory()) return new File(source,prefix).toURI().toURL();
        return new URL("jar:"+url+"!/"+prefix);
    }
    Class<?> resolve(ClassLoader loader) throws Exception {
        Class<?> type=Class.forName(name,false,loader);
        URL origin=type.getProtectionDomain().getCodeSource().getLocation();
        if (type.getClassLoader()!=loader || !root().equals(origin) && !source.toURI().toURL().equals(origin))
            throw new IOException("Shadowed entry "+name+" from "+source);
        return type;
    }
    private static void inspect(File source,String path,InputStream input,List<ModDiscovery> found) throws IOException {
        try {
            ClassReader reader=new ClassReader(input);
            boolean legacy="BaseMod".equals(reader.getSuperName()) && reader.getClassName().startsWith("mod_");
            boolean[] annotated={false};
            reader.accept(new ClassVisitor(Opcodes.ASM4) {
                @Override public AnnotationVisitor visitAnnotation(String desc,boolean visible) {
                    if (visible && desc.equals("Lcpw/mods/fml/common/Mod;")) annotated[0]=true;
                    return null;
                }
            },ClassReader.SKIP_CODE|ClassReader.SKIP_DEBUG|ClassReader.SKIP_FRAMES);
            if (legacy || annotated[0]) found.add(new ModDiscovery(source,path,reader,legacy && !annotated[0]));
        } catch (RuntimeException ex) {
            throw new IOException("Cannot scan "+source+"!/"+path+" (expected Java 7 or earlier)",ex);
        }
    }
    static List<ModDiscovery> scan(File file) throws IOException {
        List<ModDiscovery> found=new ArrayList<>();
        if (file.isDirectory()) {
            Path root=file.toPath();
            try (Stream<Path> paths=Files.walk(root)) {
                for (Path path:(Iterable<Path>)paths.filter(p->p.toString().endsWith(".class"))::iterator)
                    try (InputStream input=Files.newInputStream(path)) {
                        inspect(file,root.relativize(path).toString().replace(File.separatorChar,'/'),input,found);
                    }
            }
        } else try (JarFile jar=new JarFile(file)) {
            for (JarEntry entry:Collections.list(jar.entries())) {
                if (!entry.getName().endsWith(".class")) continue;
                try (InputStream input=jar.getInputStream(entry)) {
                    inspect(file,entry.getName(),input,found);
                }
            }
        }
        if (found.isEmpty()) throw new IOException("No @Mod or mod_* BaseMod in "+file);
        found.sort(Comparator.comparing(e->e.name));
        return found;
    }
    static List<ModDiscovery> directory(File directory) throws IOException {
        File[] files=directory.listFiles(f->f.isFile() && f.getName().matches("(?i).+\\.(jar|zip)"));
        if (files==null) throw new IOException("Cannot read "+directory);
        Arrays.sort(files);
        List<ModDiscovery> result=new ArrayList<>();
        for (File file:files) result.addAll(scan(file));
        return result;
    }
    void startLegacy(ClassLoader bridge,Class<?> type,String id) throws Exception {
        try (JarFile jar=new JarFile(source)) {
            AlphaContent.begin(id,jar);
            AlphaTextures.prefix=prefix;
            try { bridge.loadClass("ModLoader").getMethod("start",Class.class).invoke(null,type); }
            finally { AlphaTextures.prefix=""; AlphaContent.end(); }
        }
    }
}
