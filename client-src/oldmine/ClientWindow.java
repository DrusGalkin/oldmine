package oldmine;

import java.awt.AWTEvent;
import java.awt.Frame;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;

public final class ClientWindow {
    public static void main(String[] args) {
        try {
            BufferedImage apple = ImageIO.read(new File("icons/apple.png"));
            if (apple != null) {
                installIcon(apple);
            }
        } catch (IOException error) {
            System.err.println("Could not load the Oldmine window icon: " + error.getMessage());
        }

        Minecraft.main(args);
    }

    private static void installIcon(BufferedImage apple) {
        List<Image> icons = new ArrayList<>();
        for (int size : new int[] {16, 32, 48, 64}) {
            BufferedImage icon = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
            Graphics2D graphics = icon.createGraphics();
            try {
                graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                        RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
                graphics.drawImage(apple, 0, 0, size, size, null);
            } finally {
                graphics.dispose();
            }
            icons.add(icon);
        }

        Toolkit.getDefaultToolkit().addAWTEventListener(event -> {
            if (event.getID() == WindowEvent.WINDOW_OPENED && event.getSource() instanceof Frame) {
                Frame window = (Frame) event.getSource();
                if ("Minecraft".equals(window.getTitle())) {
                    window.setIconImages(icons);
                }
            }
        }, AWTEvent.WINDOW_EVENT_MASK);
    }
}
