import java.awt.image.BufferedImage;
import java.io.*;
import javax.imageio.ImageIO;

/** Original 16x16 pixel patterns. Only the two live client atlases are decorated. */
public final class RealmiteArt {
    private static final int[] COLORS = {
        0, 0xff221a20, 0xff65372c, 0xffa4562d, 0xffdd8841, 0xffffc563, 0xffffedaa,
        0xff254348, 0xff419d8a, 0xff90ebc8, 0xff54505b, 0xff67636a, 0xff77747a, 0xff90888a
    };
    private static final String[] SKEWER = {
        "..............1.",".............1d1","..........111d1.",".........165411.",
        "........1745431.",".......11834321.","......16541211..",".....1745431....",
        "....11834321....","...16541211.....","..1745431.......","..1834321.......",
        "..1d1211........",".1d1............","1d1.............",".1.............."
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

    private static final String[] PICK = {
        "........1111....",".....11165541...","...1165544431...","..165443198341..",
        ".154321.1791541.","15321...171.131.","131....181...11.","11....171.......",
        ".....121........","....131.........","...121..........","..181...........",
        ".171............","191.............","11..............","................"
    };
    private static final String[] AXE = {
        "........11......",".......16511....","......1655411...",".....165443181..",
        "....1654432791..","....154432171...","....14332181....","....1321171.....",
        "....111.171.....",".......181......","......171.......",".....131........",
        "....121.........","...181..........","..191...........","..11............"
    };
    private static final String[] SHOVEL = {
        "..........1111..",".........165541.","........1654431.",".......16544431.",
        ".......15444321.",".......1343321..",".......112221...","......181111....",
        ".....171........","....131.........","...121..........","..181...........",
        ".171............","191.............","11..............","................"
    };
    private static final String[] HOE = {
        "...........11...",".........11981..",".......1165781..",".....116544321..",
        "....165432171...","...154321181....","..13211.171.....","..111..181......",
        "......171.......",".....131........","....121.........","...181..........",
        "..171...........",".191............",".11.............","................"
    };
    private static final String[] HELMET = {
        "................","................","....11111111....","...1655555441...",
        "..165443344431..",".16544988944331.",".15543899843321.",".14432187122331.",
        ".13111111111321.",".131........121.",".141........131.",".141........131.",
        ".121........121.",".11..........11.","................","................"
    };
    private static final String[] CHEST = {
        "................","..1111....1111..",".165431..154431.","1655433115444331",
        "1544555445544431","1433444994433321","1113449889432111","..1544388734321.",
        "..1444322343321.","..1344444433221.","..1233333333221.","..1777777777771.",
        "..1788889988871.","..1333333333321.","...11111111111..","................"
    };
    private static final String[] LEGS = {
        "................","..111111111111..","..178889988871..","..177778877771..",
        "..155554444431..","..144431133321..","..15431..14321..","..14431..14321..",
        "..13321..13321..","..15841..15841..","..14931..14931..","..13321..13221..",
        "..14431..14321..","..13221..13221..","..11111..11111..","................"
    };
    private static final String[] BOOTS = {
        "................","................","................","..11111..11111..",
        "..16541..15441..","..14431..14331..","..13431..14321..","..17871..17871..",
        "..18971..17981..",".154431..134451.","1655431..1344551","1544331..1334441",
        "1222221..1222221","1111111..1111111","................","................"
    };

    public static String[] armorNames(String[] vanilla) {
        if (vanilla.length != Realmite.ARMOR_TEXTURE) throw new IllegalStateException("Armor texture collision");
        String[] names = java.util.Arrays.copyOf(vanilla, vanilla.length + 1);
        names[Realmite.ARMOR_TEXTURE] = "realmite";
        return Divine.armorNames(names);
    }

    public static InputStream open(Class<?> owner, String path) throws IOException {
        InputStream imported = Divine.image(path);
        if (imported != null) return imported;
        InputStream input = owner.getResourceAsStream(path);
        boolean terrain = "/terrain.png".equals(path);
        if (input == null || (!terrain && !"/gui/items.png".equals(path))) return input;
        try (InputStream stream = input) {
            BufferedImage atlas = ImageIO.read(stream);
            if (atlas.getWidth() != 256 || atlas.getHeight() != 256)
                throw new IOException("Expected a 256x256 a1.1.0 atlas");
            if (terrain) { paint(atlas, Realmite.ROCK_TILE, ORE); DivineBlocks.paint(atlas); }
            else {
                if (System.getProperty("oldmine.pack")==null) DivineSummon.paint(atlas);
                paint(atlas, Realmite.RAW_TILE, SKEWER);
                paint(atlas, Realmite.COOKED_TILE, SKEWER);
                paint(atlas, Realmite.BAR_TILE, BAR);
                paint(atlas, Realmite.BLADE_TILE, BLADE);
                paint(atlas, Realmite.PICK_TILE, PICK);
                paint(atlas, Realmite.AXE_TILE, AXE);
                paint(atlas, Realmite.SHOVEL_TILE, SHOVEL);
                paint(atlas, Realmite.HOE_TILE, HOE);
                paint(atlas, Realmite.HELMET_TILE, HELMET);
                paint(atlas, Realmite.CHEST_TILE, CHEST);
                paint(atlas, Realmite.LEGS_TILE, LEGS);
                paint(atlas, Realmite.BOOTS_TILE, BOOTS);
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
                if (slot == Realmite.RAW_TILE) {
                    if (color == COLORS[3]) color = 0xffb3454b;
                    if (color == COLORS[4]) color = 0xfff07770;
                    if (color == COLORS[5]) color = 0xffffb1a1;
                }
                atlas.setRGB(slot % 16 * 16 + x, slot / 16 * 16 + y, color);
            }
        }
    }

    // a1.1.0 uses a mirrored 64x32 biped layout. The leggings have their own layer.
    private static void panel(BufferedImage image, int x, int y, String... pattern) {
        for (int row = 0; row < pattern.length; row++) {
            String line = pattern[row];
            for (int i = 0; i < line.length(); i++)
                image.setRGB(x + i, y + row, COLORS[".123456789abcd".indexOf(line.charAt(i))]);
        }
    }

    private static void band(BufferedImage image, int x, int y, int width, String colors) {
        for (int row = 0; row < colors.length(); row++) {
            int color = COLORS[".123456789abcd".indexOf(colors.charAt(row))];
            for (int i = 0; i < width; i++) image.setRGB(x + i, y + row, color);
        }
    }

    private static void armor(File dir) throws IOException {
        if (!dir.isDirectory() && !dir.mkdirs()) throw new IOException(dir.toString());
        BufferedImage outer = new BufferedImage(64, 32, BufferedImage.TYPE_INT_ARGB);
        band(outer, 8, 0, 8, "34455443");
        band(outer, 0, 8, 32, "54432332");
        panel(outer, 8, 8, "45566554","54488445","33988933","22588522",
                           "3......3","4......4","3......3","2......2");
        panel(outer, 24, 8, "45544554","34455443","23344332","77233277","88777788");
        band(outer, 20, 16, 16, "5443");
        band(outer, 16, 20, 24, "54433243322.");
        panel(outer, 20, 20, "45....54","34566543","54488445","34988943",
                             "23499432","54377345","34533543","23455432","43233234","34444443","22222222");
        panel(outer, 32, 20, "54455445","35444453","23544532","42355324","34233243","23422432");
        band(outer, 44, 16, 8, "4554");
        band(outer, 40, 20, 16, "54432...7872");
        panel(outer, 44, 20, "5665","4554","3883","2992","1771");
        band(outer, 0, 27, 16, "58432");
        band(outer, 8, 16, 4, "2222");
        panel(outer, 4, 27, "5665","7997","3443","4554","2222");
        BufferedImage inner = new BufferedImage(64, 32, BufferedImage.TYPE_INT_ARGB);
        band(inner, 16, 29, 24, "787");
        panel(inner, 22, 29, "4554","5995","4554");
        band(inner, 4, 16, 4, "3333");
        band(inner, 0, 20, 16, "433234332332");
        panel(inner, 4, 20, "5443","4432","3322","2343","4554","5885","4994","2332");
        ImageIO.write(outer, "png", new File(dir, "realmite_1.png"));
        ImageIO.write(inner, "png", new File(dir, "realmite_2.png"));
    }

    /** Generate the mod resources and optional window icons from our patterns. */
    public static void main(String[] args) throws IOException {
        armor(new File(args[1]));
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
