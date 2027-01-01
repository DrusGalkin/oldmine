import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.security.*;
import java.util.*;
import java.util.jar.*;
import java.util.stream.*;
import cpw.mods.fml.common.Mod;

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
        for (int i=0;i<SOURCES.length;i++) {
            File source=dir.resolve(SOURCES[i]).toFile();
            String prefix=i==1 ? "ChocolateMod_Forge_1.4.7_v8/" : "";
            URL url=source.toURI().toURL();
            if (!prefix.isEmpty()) url=new URL("jar:"+url+"!/"+prefix);
            // Give each 1.4.7 mod its own vanilla ID space. Alpha checks the merged registry.
            OldMineLoader.ForgeClasses bridge=new OldMineLoader.ForgeClasses(
                    new File(System.getProperty("oldmine.bridge")).toURI().toURL());
            URLClassLoader classes=new URLClassLoader(new URL[]{url},bridge);
            Class<?> type=Class.forName(ENTRIES[i],false,classes);
            if(type.getClassLoader()!=classes) throw new IOException("Shadowed mod: "+type);
            String owner=i==0 ? "CompactedBlocks" : type.getAnnotation(Mod.class).modid();
            try(JarFile jar=i==3 ? null : new JarFile(source)) {
                AlphaContent.begin(owner,jar);
                AlphaTextures.prefix=prefix;
                try {
                    if(i==0) bridge.loadClass("ModLoader").getMethod("start",Class.class).invoke(null,type);
                    else if(i==3) divine(bridge,type,source,game);
                    else OldMineLoader.initialize(type,source,new File(game,"config"));
                } finally {
                    AlphaTextures.prefix="";
                    AlphaContent.end();
                }
            }
        }
        verify(dir);
        AlphaContent.validateProfile(game);
        LoaderItems.install(AlphaContent.names);
        System.out.println("[Loader] PASS four mod item profile, SHA-256 verified");
    }

    private static void divine(ClassLoader bridge,Class<?> type,File source,File game) throws Exception {
        try {
            OldMineLoader.initialize(type,source,new File(game,"config"));
            throw new IllegalStateException("Unexpected end of DivineRPG Init");
        } catch(java.lang.reflect.InvocationTargetException e) {
            if (!(e.getCause() instanceof AlphaTextures.MissingAtlas) ||
                    !"Xolovon.png".equals(e.getCause().getMessage())) throw e;
            cpw.mods.fml.common.registry.TickRegistry.discard(type.getClassLoader());
            System.out.println("[Loader] DivineRPG item subset only, stopped at first missing atlas");
        }
        bridge.loadClass("RealmiteImport").getMethod("install",Class.class).invoke(null,type);
    }
}
