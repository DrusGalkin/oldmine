import java.awt.image.BufferedImage;
import java.io.*;
import java.net.*;
import java.util.regex.*;
import javax.imageio.ImageIO;

// Beta's cm starts this worker for both local and remote player textures.
// Keep the original URL as the renderer cache key, resolve only at download time.
final class aao extends Thread {
    private static final Pattern PLAYER = Pattern.compile(
        "http://s3\\.amazonaws\\.com/(MinecraftSkins|MinecraftCloaks)/([\\p{L}\\p{N}_-]{1,32})\\.png");
    private final cm target;
    private final String key;
    private final hk filter;

    aao(cm target, String key, hk filter) {
        super("OldMine textures");
        this.target = target;
        this.key = key;
        this.filter = filter;
        setDaemon(true);
    }

    static URL resolve(String key) throws IOException {
        Matcher match = PLAYER.matcher(key);
        if (!match.matches()) throw new MalformedURLException("Invalid player texture");
        String base = System.getenv("OLDMINE_GATEWAY");
        if (base == null || base.trim().isEmpty()) base = "http://localhost:4000";
        String file = URLEncoder.encode(match.group(2), "UTF-8") + ".png";
        return new URL(base.trim().replaceAll("/+$", "") + "/" + match.group(1) + "/" + file);
    }

    static BufferedImage decode(InputStream input, boolean cloak) throws IOException {
        DataInputStream in = new DataInputStream(input);
        ByteArrayOutputStream data = new ByteArrayOutputStream();
        byte[] buf = new byte[4096];
        in.readFully(buf, 0, 24);
        data.write(buf, 0, 24);
        DataInputStream header = new DataInputStream(new ByteArrayInputStream(buf));
        if (header.readLong()!=0x89504e470d0a1a0aL || header.readInt()!=13 ||
            header.readInt()!=0x49484452) return null;
        int w = header.readInt(), h = header.readInt();
        if (!(w==64 && (h==32 || h==64)) && !(cloak && w==22 && h==17)) return null;
        for (int n; (n=in.read(buf))!=-1;) {
            if (data.size()+n > 512*1024) return null;
            data.write(buf,0,n);
        }
        return ImageIO.read(new ByteArrayInputStream(data.toByteArray()));
    }

    public void run() {
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection)resolve(key).openConnection();
            conn.setInstanceFollowRedirects(false);
            conn.setConnectTimeout(2500);
            conn.setReadTimeout(4000);
            conn.setUseCaches(false);
            if (conn.getResponseCode()!=200) return;
            try (InputStream stream = conn.getInputStream()) {
                BufferedImage image = decode(stream, key.contains("/MinecraftCloaks/"));
                // jw places the cloak at the origin of Beta's 64x32 texture.
                if (image!=null) target.a = filter==null ? image : filter.a(image);
            }
        } catch (IOException | RuntimeException unavailable) {
            // Missing or malformed textures leave the default player model intact.
        } finally {
            if (conn!=null) conn.disconnect();
        }
    }
}
