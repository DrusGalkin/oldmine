import java.awt.image.BufferedImage;
import java.io.*;
import java.net.*;
import java.nio.ByteBuffer;
import java.nio.file.*;
import javax.imageio.ImageIO;

/** Runs on Alpha's texture worker. Only public player PNGs use the OldMine API. */
public final class OldmineSkins {
    static final String PREFIX = "oldmine:skin/";
    private static final int LIMIT = 1024 * 1024;

    private static BufferedImage decode(InputStream in) throws IOException {
        ByteArrayOutputStream data = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        for (int n; (n = in.read(buffer)) != -1;) {
            if (data.size() + n > LIMIT) throw new IOException("skin exceeds 1 MiB");
            data.write(buffer, 0, n);
        }
        byte[] bytes = data.toByteArray();
        ByteBuffer header = ByteBuffer.wrap(bytes);
        if (bytes.length < 24 || header.getLong(0) != 0x89504e470d0a1a0aL ||
            header.getInt(8) != 13 || header.getInt(12) != 0x49484452 ||
            header.getInt(16) != 64 || (header.getInt(20) != 32 && header.getInt(20) != 64))
            throw new IOException("expected a 64x32 or 64x64 PNG");
        BufferedImage image = ImageIO.read(new ByteArrayInputStream(bytes));
        if (image == null) throw new IOException("invalid skin");
        // Alpha mirrors the right limbs and only supports the upper half of modern skins.
        return image.getSubimage(0, 0, 64, 32);
    }

    private static void cache(Path file, BufferedImage image) throws IOException {
        Files.createDirectories(file.getParent());
        Path tmp = Files.createTempFile(file.getParent(), "skin-", ".tmp");
        try {
            ImageIO.write(image, "png", tmp.toFile());
            Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(tmp);
        }
    }

    static BufferedImage fetch(String key, String api, Path folder) {
        if (key == null || !key.startsWith(PREFIX)) return null;
        String file = key.substring(PREFIX.length());
        if (!file.matches("[A-Za-z0-9_]{3,16}\\.png")) return null;
        Path saved = folder.resolve(file);
        HttpURLConnection conn = null;
        try {
            URL url = new URL(api + "/skins/uploads/" + file);
            conn = (HttpURLConnection)url.openConnection(Proxy.NO_PROXY);
            conn.setInstanceFollowRedirects(false);
            conn.setConnectTimeout(2000);
            conn.setReadTimeout(3000);
            conn.setUseCaches(false);
            int status = conn.getResponseCode();
            if (status == 404 || status == 410) {
                try { Files.deleteIfExists(saved); }
                catch (IOException e) { System.err.println("[Skins] " + e); }
                return null;
            }
            if (status != 200) throw new IOException("HTTP " + status);
            BufferedImage image;
            try (InputStream input = conn.getInputStream()) { image = decode(input); }
            try { cache(saved, image); }
            catch (IOException e) { System.err.println("[Skins] " + e); }
            System.out.println("[Skins] OldMine " + file);
            return image;
        } catch (IOException e) {
            System.err.println("[Skins] " + file + ": " + e.getMessage());
            try (InputStream input = Files.newInputStream(saved)) { return decode(input); }
            catch (IOException ignored) { return null; }
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    public static void load(cc texture, String key, hb processor) {
        String api = System.getenv("OLDMINE_API_URL");
        if (api == null || api.isEmpty()) api = "http://localhost:4000/api";
        BufferedImage skin = fetch(key, api.replaceFirst("/+$",""),
            Paths.get(System.getProperty("user.home"), ".minecraft", "skins"));
        if (skin != null) texture.a = processor == null ? skin : processor.a(skin);
    }
}
