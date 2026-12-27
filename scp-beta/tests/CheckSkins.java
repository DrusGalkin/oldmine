import java.awt.image.BufferedImage;
import java.net.*;
import javax.imageio.ImageIO;

public class CheckSkins {
    static void check(String nick, boolean cloak) throws Exception {
        String path = (cloak ? "/MinecraftCloaks/" : "/MinecraftSkins/")+nick+".png";
        String key = "http://s3.amazonaws.com"+path;
        URL url = aao.resolve(key);
        if (!url.getPath().equals(path)) throw new AssertionError(url);
        BufferedImage expected = new jw().a(ImageIO.read(url));
        cm texture = new cm(key, new jw());
        for (int i=0; texture.a==null && i<150; i++) Thread.sleep(50);
        BufferedImage got = texture.a;
        if (got==null || got.getWidth()!=64 || got.getHeight()!=32) throw new AssertionError(path);
        for (int y=0;y<32;y++) for (int x=0;x<64;x++)
            if (got.getRGB(x,y)!=expected.getRGB(x,y)) throw new AssertionError(path);
        System.out.println("PASS "+path+" 64x32");
    }
    public static void main(String[] args) throws Exception {
        for (String nick:args) {check(nick,false); check(nick,true);}
        try {
            aao.resolve("http://s3.amazonaws.com/MinecraftSkins/../bad.png");
            throw new AssertionError();
        } catch (MalformedURLException expected) {}
    }
}
