import java.awt.image.BufferedImage;
import java.util.*;

public class TextureService {
    static final List<bdg> animations=new ArrayList<>();
    public void addAnimation(bdg animation) { animations.add(Objects.requireNonNull(animation)); }
    public BufferedImage loadImageFromTexturePack(bba textures,String path) { return textures.image(path); }
}
