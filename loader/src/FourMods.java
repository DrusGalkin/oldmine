import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.security.*;
import java.util.*;
import java.util.stream.*;

/** Pinned regression pack plus an explicit directory of trusted user mods. */
public final class FourMods {
    private static final String[] SOURCES={"Compacted_Blocks_1.4.7_V1.2.zip","ChocolateMod_Forge_1.4.7_v8.zip",
            "CraftableSpawners_G2-1.4.7.zip","DivineRPG"};
    private static final String[] HASHES={
        "9358AEAD3C105B0AC2399183C337D471EE1DC72A4A964C9BD33EC5418B820E7E",
        "3ACD8C8CE50BCCD7B9C5D596DA116D65F4172E5F5F30D5383F66E6E3BA293BC4",
        "CADE4DD54D65D8B18811F66A94266AA34F7452DCD31B063490A34AD6C10464BA",
        "F9EF133594FDABDB8914B35458E9FB27741E96410879871AF6A1AA7C2A6E01A2"};
    private static String hash(Path file) throws Exception {
        MessageDigest digest=MessageDigest.getInstance("SHA-256");
        if (Files.isDirectory(file,LinkOption.NOFOLLOW_LINKS)) {
            try(Stream<Path> files=Files.walk(file)) {
                String[] entries=files.filter(p->!Files.isDirectory(p,LinkOption.NOFOLLOW_LINKS))
                        .map(p->file.relativize(p).toString().replace(File.separatorChar,'/')).sorted().toArray(String[]::new);
                for(String entry:entries) {
                    Path child=file.resolve(entry);
                    if (!entry.endsWith(".class") || !Files.isRegularFile(child,LinkOption.NOFOLLOW_LINKS))
                        throw new IOException("Expected original class files only: "+child);
                    digest.update(entry.getBytes("UTF-8"));
                    digest.update(Files.readAllBytes(child));
                }
            }
        } else try(InputStream input=Files.newInputStream(file)) {
            byte[] buffer=new byte[65536];
            for(int n;(n=input.read(buffer))!=-1;) digest.update(buffer,0,n);
        }
        return String.format("%064X",new java.math.BigInteger(1,digest.digest()));
    }

    // Hash order preserves the original Alpha ID allocation even if an archive is renamed.
    private static List<File> pinned(Path dir) throws Exception {
        File[] selected=new File[HASHES.length];
        try(DirectoryStream<Path> paths=Files.newDirectoryStream(dir)) {
            for(Path path:paths) {
                if (Files.isSymbolicLink(path)) continue;
                String name=path.getFileName().toString();
                if (!(Files.isDirectory(path) ? name.equals("DivineRPG") :
                        Files.isRegularFile(path) && name.matches("(?i).+\\.(jar|zip)"))) continue;
                int index=Arrays.asList(HASHES).indexOf(hash(path));
                if (index<0) continue;
                if (selected[index]!=null) throw new IOException("Duplicate pinned mod: "+path);
                selected[index]=path.toFile();
            }
        }
        for(int i=0;i<selected.length;i++) if (selected[i]==null)
            throw new IOException("Missing or modified base mod: "+SOURCES[i]);
        return Arrays.asList(selected);
    }

    static void load(File game) throws Exception {
        Path dir=Paths.get(System.getProperty("oldmine.pack")).toAbsolutePath();
        List<File> sources=pinned(dir);
        AlphaContent.reserveExisting(game);
        if (ly.n[1]==null) throw new IllegalStateException("Alpha block registry unavailable");
        FmlLifecycle lifecycle=new FmlLifecycle(new File(game,"config"));
        for (File source:sources) {
            List<ModDiscovery> entries=ModDiscovery.scan(source);
            if (entries.size()!=1) throw new IOException("Expected one entry in "+source);
            ModDiscovery mod=entries.get(0);
            OldMineLoader.ForgeClasses bridge=new OldMineLoader.ForgeClasses(
                    new File(System.getProperty("oldmine.bridge")).toURI().toURL());
            bridge.legacyClient=source.isDirectory();
            Class<?> type=mod.resolve(new URLClassLoader(new URL[]{mod.root()},bridge));
            if (mod.legacy) mod.startLegacy(bridge,type,"CompactedBlocks");
            else if (bridge.legacyClient) lifecycle.add(new DivineEntry(type,source,bridge));
            else lifecycle.add(new FmlLifecycle.Entry(type,source,mod.prefix));
        }
        File extras=new File(game,"mods");
        Files.createDirectories(extras.toPath());
        OldMineLoader.discover(extras,lifecycle);
        lifecycle.run();
        if (!sources.equals(pinned(dir))) throw new IOException("Base mod files changed during startup");
        AlphaContent.validateProfile(game);
        LoaderItems.install(AlphaContent.names);
        writeReport(game);
        System.out.println("[Loader] PASS base pack SHA-256 verified");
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
