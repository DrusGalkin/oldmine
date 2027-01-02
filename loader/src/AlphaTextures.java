import java.awt.image.BufferedImage;
import java.io.*;
import java.util.*;
import java.util.jar.*;
import javax.imageio.ImageIO;

/** Resolve textures only inside the active mod archive. Retain decoded tiles for reloads. */
public final class AlphaTextures {
    static JarFile archive;
    static String prefix="";
    public static final class MissingAtlas extends UnsupportedOperationException {
        MissingAtlas(String name) { super(name); }
    }
    private static final Map<Integer,BufferedImage> blocks = new LinkedHashMap<>();
    private static final Map<Integer,BufferedImage> items = new LinkedHashMap<>();
    private static final Map<String,Integer> slots = new HashMap<>();
    private static final Map<String,byte[]> skins = new HashMap<>();

    public static String skin(Class<?> source, String path) throws IOException {
        if (path == null || !path.startsWith("/") || !path.endsWith(".png") || path.contains("..")) return null;
        if (ey.class.getResource(path) != null) return path;
        String key = "/oldmine-skins/" + source.getName() + path;
        if (skins.containsKey(key)) return key;
        try (InputStream input = source.getResourceAsStream(path)) {
            if (input == null) throw new FileNotFoundException(path);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            for (int n; (n=input.read(buf))!=-1;) {
                if (out.size()+n>1048576) throw new IOException("Oversized skin " + path);
                out.write(buf,0,n);
            }
            byte[] image = out.toByteArray();
            DataInputStream header = new DataInputStream(new ByteArrayInputStream(image));
            if (header.readLong()!=0x89504e470d0a1a0aL || header.readInt()!=13 || header.readInt()!=0x49484452 ||
                    header.readInt()!=64 || header.readInt()!=32) throw new IOException("Expected a 64x32 skin " + path);
            skins.put(key,image);
            return key;
        }
    }

    // Validate a request without reserving any of the limited Alpha atlas slots.
    public static void preloadTexture(String path) {
        String name=prefix+(path.startsWith("/") ? path.substring(1) : path);
        if (archive==null) throw new MissingAtlas(name);
        JarEntry entry=archive.getJarEntry(name);
        if (entry==null || entry.getSize()<24 || entry.getSize()>1048576)
            throw new IllegalArgumentException("Missing or invalid texture " + name);
        try (DataInputStream data=new DataInputStream(archive.getInputStream(entry))) {
            if (data.readLong()!=0x89504e470d0a1a0aL || data.readInt()!=13 || data.readInt()!=0x49484452)
                throw new IOException("Expected PNG " + name);
            int width=data.readInt(), height=data.readInt();
            if (width<=0 || width>4096 || height<=0 || height>4096)
                throw new IOException("Invalid dimensions " + name);
        } catch (IOException e) { throw new UncheckedIOException(e); }
    }

    public static int tile(boolean terrain, String path, int index) {
        if (path == null) {
            if (index < 0 || index > 255) throw new IllegalArgumentException("Invalid tile");
            return index;
        }
        String name = prefix+(path.startsWith("/") ? path.substring(1) : path);
        if (archive == null) throw new UnsupportedOperationException("No texture archive for " + name);
        String key = archive.getName() + "|" + terrain + "|" + name + "|" + index;
        if (slots.containsKey(key)) return slots.get(key);
        JarEntry entry = archive.getJarEntry(name);
        if (entry == null || entry.getSize() < 24 || entry.getSize() > 1048576)
            throw new IllegalArgumentException("Missing or invalid texture " + name);
        Map<Integer,BufferedImage> tiles = terrain ? blocks : items;
        // Outside vanilla faces, fire and animated 2x2 fluid tiles.
        // 168..223 are empty in the pinned Alpha item atlas. Reserve 224..243 for client art.
        int slot = (terrain ? 165 : 168) + tiles.size();
        if (!terrain && slot>=224) slot+=20;
        if (slot >= (terrain ? 192 : 256)) throw new IllegalStateException("Alpha atlas full");
        try (InputStream input = archive.getInputStream(entry);
             DataInputStream header = new DataInputStream(new BufferedInputStream(input))) {
            header.mark(24);
            if (header.readLong() != 0x89504e470d0a1a0aL || header.readInt() != 13 || header.readInt() != 0x49484452)
                throw new IOException("Expected PNG " + name);
            int size = header.readInt();
            if ((size != 16 && size != 256) || header.readInt() != size || index < 0 || index >= size * size / 256)
                throw new IOException("Expected 16x16 tile or 256x256 sheet: " + name + " #" + index);
            header.reset();
            BufferedImage image = ImageIO.read(header);
            if (image == null) throw new IOException(name);
            tiles.put(slot, image.getSubimage(index % 16 * 16, index / 16 * 16, 16, 16));
            slots.put(key, slot);
            return slot;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static InputStream open(Class<?> owner, String path) throws IOException {
        if (path.startsWith("/oldmine/items-")) return ItemPages.open(path);
        if (skins.containsKey(path)) return new ByteArrayInputStream(skins.get(path));
        InputStream input = System.getProperty("oldmine.pack")!=null ?
                RealmiteArt.open(owner,path) : owner.getResourceAsStream(path);
        Map<Integer,BufferedImage> tiles = "/terrain.png".equals(path) ? blocks :
                "/gui/items.png".equals(path) ? items : null;
        if (input == null || tiles == null || tiles.isEmpty()) return input;
        try (InputStream stream = input) {
            BufferedImage atlas = ImageIO.read(stream);
            if (atlas.getWidth() != 256 || atlas.getHeight() != 256) throw new IOException(path);
            tiles.forEach((slot, tile) -> atlas.setRGB(slot % 16 * 16, slot / 16 * 16, 16, 16,
                    tile.getRGB(0, 0, 16, 16, null, 0, 16), 0, 16));
            ByteArrayOutputStream result = new ByteArrayOutputStream();
            ImageIO.write(atlas, "png", result);
            System.out.printf("[OldMine] %s loaded %d tiles%n", path, tiles.size());
            return new ByteArrayInputStream(result.toByteArray());
        }
    }
}
