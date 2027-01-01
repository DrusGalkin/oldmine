import java.awt.image.BufferedImage;
import java.util.*;

/** Texture requests during class-only startup. No GL context or donor assets are required. */
public final class bba {
    private final Map<String,BufferedImage> missing=new LinkedHashMap<>();
    public BufferedImage image(String path) {
        if (!path.endsWith(".png") || path.contains("..")) throw new IllegalArgumentException(path);
        return missing.computeIfAbsent(path, key -> {
            BufferedImage tile=new BufferedImage(16,16,BufferedImage.TYPE_INT_ARGB);
            for (int y=0;y<16;y++) for (int x=0;x<16;x++)
                tile.setRGB(x,y,((x^y)&8)==0 ? 0xff191919 : 0xffaf39ad);
            return tile;
        });
    }
    public int size() { return missing.size(); }
}
