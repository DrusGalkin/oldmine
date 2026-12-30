import java.awt.image.BufferedImage;
import java.io.*;
import javax.imageio.ImageIO;

/** Original 16x16 pixel patterns. Only the two live client atlases are decorated. */
public final class RealmiteArt {
    private static final int[] COLORS = {
        0, 0xff221a20, 0xff65372c, 0xffa4562d, 0xffdd8841, 0xffffc563, 0xffffedaa,
        0xff254348, 0xff419d8a, 0xff90ebc8, 0xff54505b, 0xff67636a, 0xff77747a, 0xff90888a
    };
    private static final String[] ORE = {
        "bbccddcbbabbcccb", "cdccbbbbaaccddcc", "cccba112bcccbcbb", "bbaa16531bbaabba",
        "abcc1542abb112bb", "ccdbb32abb16542c", "bccbbaabcc1432ac", "abaabccddcb22abb",
        "bbc112acccbaabcc", "cc16541bbbcbbccd", "db15432aabccbcbb", "cb2422abbba112aa",
        "bbaaabccdb16532b", "abcccddccb1532ac", "bbccbbbcbb22abcc", "ccbaaabbcccbbbbb"
    };
    private static final String[] BAR = {
        "................","................","................","......11111111..",
        ".....1655555551.","....16444444441.","...165554455531.","..1111111111331.",
        ".16555555551331.",".1544489444131..",".1433378333121..",".133333333121...",
        "..1111111111....","................","................","................"
    };
    private static final String[] BLADE = {
        ".............111","............1651","...........16431","..........164321",
        ".........164321.","........164321..",".......164321...","..11..164321....",
        "..181164321.....","...1894321......","....19711.......","...1711811......",
        "..171..171......",".181....11......","151.............","11.............."
    };

    public static InputStream open(Class<?> owner, String path) throws IOException {
        InputStream input = owner.getResourceAsStream(path);
        boolean terrain = "/terrain.png".equals(path);
        if (input == null || (!terrain && !"/gui/items.png".equals(path))) return input;
        try (InputStream stream = input) {
            BufferedImage atlas = ImageIO.read(stream);
            if (atlas.getWidth() != 256 || atlas.getHeight() != 256)
                throw new IOException("Expected a 256x256 a1.1.0 atlas");
            if (terrain) paint(atlas, Realmite.ROCK_TILE, ORE);
            else {
                paint(atlas, Realmite.BAR_TILE, BAR);
                paint(atlas, Realmite.BLADE_TILE, BLADE);
            }
            ByteArrayOutputStream result = new ByteArrayOutputStream();
            ImageIO.write(atlas, "png", result);
            System.out.println("[Realmite] loaded " + path);
            return new ByteArrayInputStream(result.toByteArray());
        }
    }

    private static void paint(BufferedImage atlas, int slot, String[] rows) {
        for (int y = 0; y < 16; y++) {
            if (rows[y].length() != 16) throw new IllegalStateException("Invalid row " + y);
            for (int x = 0; x < 16; x++) {
                int color = COLORS[".123456789abcd".indexOf(rows[y].charAt(x))];
                atlas.setRGB(slot % 16 * 16 + x, slot / 16 * 16 + y, color);
            }
        }
    }

    /** Supply LaunchWrapper's optional window icons using only our blade pattern. */
    public static void main(String[] args) throws IOException {
        File directory = new File(args[0]);
        if (!directory.isDirectory() && !directory.mkdirs()) throw new IOException(directory.toString());
        BufferedImage blade = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        paint(blade, 0, BLADE);
        for (int size : new int[] {16, 32}) {
            BufferedImage icon = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
            for (int y = 0; y < size; y++)
                for (int x = 0; x < size; x++)
                    icon.setRGB(x, y, blade.getRGB(x * 16 / size, y * 16 / size));
            ImageIO.write(icon, "png", new File(directory, "icon_" + size + "x" + size + ".png"));
        }
    }
}
