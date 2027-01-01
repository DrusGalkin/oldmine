import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.security.*;
import java.util.*;
import java.util.jar.*;
import java.util.stream.*;

/** Reproducible, fail-closed four-mod profile. Only start the pinned files. */
public final class FourMods {
    private static final String[] SOURCES={"Compacted_Blocks_1.4.7_V1.2.zip","ChocolateMod_Forge_1.4.7_v8.zip",
            "CraftableSpawners_G2-1.4.7.zip","DivineRPG"};
    private static final String[] HASHES={
        "9358AEAD3C105B0AC2399183C337D471EE1DC72A4A964C9BD33EC5418B820E7E",
        "3ACD8C8CE50BCCD7B9C5D596DA116D65F4172E5F5F30D5383F66E6E3BA293BC4",
        "CADE4DD54D65D8B18811F66A94266AA34F7452DCD31B063490A34AD6C10464BA",
        "F9EF133594FDABDB8914B35458E9FB27741E96410879871AF6A1AA7C2A6E01A2"};
    private static final String[] ENTRIES={"mod_Compression","chocolate.chocolate",
            "boo.mods.cms.common.CraftableSpawners","xolova.blued00r.divinerpg.DivineRPG"};

    private static void verify(Path dir) throws Exception {
        for(int i=0;i<SOURCES.length;i++) {
            Path file=dir.resolve(SOURCES[i]);
            MessageDigest digest=MessageDigest.getInstance("SHA-256");
            if (i==3) {
                try(Stream<Path> files=Files.walk(file)) {
                    String[] entries=files.filter(p->!Files.isDirectory(p,LinkOption.NOFOLLOW_LINKS))
                            .map(p->file.relativize(p).toString().replace(File.separatorChar,'/')).sorted().toArray(String[]::new);
                    for(String entry:entries) {
                        Path child=file.resolve(entry);
                        if (!entry.endsWith(".class") || Files.isSymbolicLink(child))
                            throw new IOException("Expected original class files only: "+child);
                        digest.update(entry.getBytes("UTF-8"));
                        digest.update(Files.readAllBytes(child));
                    }
                }
            } else digest.update(Files.readAllBytes(file));
            if (!String.format("%064X",new java.math.BigInteger(1,digest.digest())).equals(HASHES[i]))
                throw new IOException("Unexpected version or modified mod: "+file);
        }
    }

    static void load(File game) throws Exception {
        Path dir=Paths.get(System.getProperty("oldmine.pack")).toAbsolutePath();
        verify(dir);
        if (ly.n[1]==null) throw new IllegalStateException("Alpha block registry unavailable");
        FmlLifecycle lifecycle=new FmlLifecycle(new File(game,"config"));
        for (int i=0;i<SOURCES.length;i++) {
            File source=dir.resolve(SOURCES[i]).toFile();
            String prefix=i==1 ? "ChocolateMod_Forge_1.4.7_v8/" : "";
            URL url=source.toURI().toURL();
            if (!prefix.isEmpty()) url=new URL("jar:"+url+"!/"+prefix);
            // Give each 1.4.7 mod its own vanilla ID space. Alpha checks the merged registry.
            OldMineLoader.ForgeClasses bridge=new OldMineLoader.ForgeClasses(
                    new File(System.getProperty("oldmine.bridge")).toURI().toURL());
            bridge.legacyClient=i==3;
            URLClassLoader classes=new URLClassLoader(new URL[]{url},bridge);
            Class<?> type=Class.forName(ENTRIES[i],false,classes);
            if(type.getClassLoader()!=classes) throw new IOException("Shadowed mod: "+type);
            if (i==0) {
                // ModLoader uses a single load callback, before the FML lifecycle.
                try (JarFile jar=new JarFile(source)) {
                    AlphaContent.begin("CompactedBlocks",jar);
                    try { bridge.loadClass("ModLoader").getMethod("start",Class.class).invoke(null,type); }
                    finally { AlphaContent.end(); }
                }
            } else if (i==3) lifecycle.add(new DivineEntry(type,source,bridge));
            else lifecycle.add(new FmlLifecycle.Entry(type,source,prefix));
        }
        lifecycle.run();
        verify(dir);
        AlphaContent.validateProfile(game);
        LoaderItems.install(AlphaContent.names);
        writeReport(game);
        System.out.println("[Loader] PASS four mod item profile, SHA-256 verified");
    }

    static Map<String,Integer> registrations;
    static ClassLoader divineClasses;
    private static void writeReport(File game) throws Exception {
        Class<?> catalog=divineClasses.loadClass("ForgeCatalog");
        @SuppressWarnings("unchecked")
        List<String> rows=(List<String>)catalog.getMethod("report",String.class).invoke(null,"DivineRPG");
        Path tmp=Files.createTempFile(game.toPath(),".registry-",".tmp");
        try {
            Files.write(tmp,rows);
            Files.move(tmp,game.toPath().resolve("divinerpg-registry.tsv"),StandardCopyOption.REPLACE_EXISTING);
        } finally { Files.deleteIfExists(tmp); }
    }
    private static int loadDefinitions(Path root,ClassLoader loader) throws Exception {
        // Resolve inheritance and interfaces without running arbitrary static initializers.
        try (Stream<Path> paths=Files.walk(root)) {
            String[] names=paths.filter(p->p.toString().endsWith(".class"))
                    .map(p->root.relativize(p).toString().replace(File.separatorChar,'.'))
                    .sorted().toArray(String[]::new);
            Set<String> definitions=new HashSet<>();
            for (String file:names) {
                String name=file.substring(0,file.length()-6);
                byte[] bytes=Files.readAllBytes(root.resolve(name.replace('.','/')+".class"));
                String declared=new org.objectweb.asm.ClassReader(bytes).getClassName().replace('/','.');
                // Some legacy archives contain byte-identical copies under stale paths.
                // Accept only if the canonical entry is present and matches exactly.
                if (!name.equals(declared)) {
                    if (Arrays.binarySearch(names,declared+".class")<0 ||
                            !Arrays.equals(bytes,Files.readAllBytes(root.resolve(declared.replace('.','/')+".class"))))
                        throw new IOException("Wrong class name "+name+" -> "+declared);
                    System.out.println("[Loader] Identical duplicate "+name+" -> "+declared);
                    continue;
                }
                if (Class.forName(name,false,loader).getClassLoader()!=loader)
                    throw new IOException("Shadowed mod class "+name);
                definitions.add(name);
            }
            return definitions.size();
        }
    }
    private static final class DivineEntry extends FmlLifecycle.Entry {
        private final ClassLoader bridge;
        private int definitions;
        DivineEntry(Class<?> type,File source,ClassLoader bridge) {
            super(type,source,"");
            this.bridge=bridge;
        }
        @Override void beforeConstruction() throws Exception {
            divineClasses=type.getClassLoader();
            definitions=loadDefinitions(source.toPath(),divineClasses);
            bridge.loadClass("ForgeCatalog").getMethod("begin").invoke(null);
        }
        @Override void afterPostInit() throws Exception {
            bridge.loadClass("RealmiteImport").getMethod("install",Class.class).invoke(null,type);
            @SuppressWarnings("unchecked")
            Map<String,Integer> counts=(Map<String,Integer>)bridge.loadClass("ForgeCatalog").getMethod("counts").invoke(null);
            counts.put("classDefinitions",definitions);
            registrations=Collections.unmodifiableMap(counts);
            System.out.println("[Loader] DivineRPG registrations "+counts);
        }
    }
}
