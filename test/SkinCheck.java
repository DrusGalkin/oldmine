import com.sun.net.httpserver.HttpServer;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.net.InetSocketAddress;
import java.nio.file.*;
import javax.imageio.ImageIO;

public final class SkinCheck {
    private static void check(boolean ok, String label) {
        if (!ok) throw new AssertionError(label);
    }

    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory(Paths.get(args[0]), "skin-check-");
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        String api = "http://127.0.0.1:" + server.getAddress().getPort() + "/api";
        String key = OldmineSkins.PREFIX + "Tester.png";
        Path file = dir.resolve("Tester.png");
        int[] response = {64};
        server.createContext("/api/skins/uploads/Tester.png", exchange -> {
            int height = response[0];
            try {
                if (height >= 400) {
                    exchange.sendResponseHeaders(height, -1);
                } else {
                    BufferedImage img = new BufferedImage(64, height, BufferedImage.TYPE_INT_ARGB);
                    img.setRGB(1, 2, 0xff110000 | height);
                    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                    ImageIO.write(img, "png", bytes);
                    exchange.sendResponseHeaders(200, bytes.size());
                    bytes.writeTo(exchange.getResponseBody());
                }
            } finally { exchange.close(); }
        });
        server.start();
        try {
            for (int height : new int[]{64,32}) {
                response[0] = height;
                BufferedImage skin = OldmineSkins.fetch(key,api,dir);
                check(skin.getHeight()==32 && skin.getRGB(1,2)==(0xff110000|height), "skin update");
            }
            response[0] = 503;
            check(OldmineSkins.fetch(key,api,dir).getRGB(1,2)==0xff110020,"offline cache");
            response[0] = 404;
            check(OldmineSkins.fetch(key,api,dir)==null && !Files.exists(file),"deleted");
            response[0] = 16;
            check(OldmineSkins.fetch(key,api,dir)==null && !Files.exists(file),"dimensions");
            check(OldmineSkins.fetch(OldmineSkins.PREFIX+"../Tester.png",api,dir)==null,"path");
        } finally { server.stop(0); }
        check(OldmineSkins.fetch(key,api,dir)==null,"offline default");
        Files.delete(dir);
        System.out.println("PASS skins");
    }
}
