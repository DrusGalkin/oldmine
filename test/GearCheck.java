import java.awt.image.BufferedImage;
import java.io.File;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import javax.imageio.ImageIO;

/** Exercise a1.1.0 crafting, equipment slots and world persistence with the packaged agent. */
public final class GearCheck {
    private static final int[] IDS = {5077, 5075, 5074, 5076, 5600, 5037, 5038, 5039, 5040};
    private static final int[] IRON = {267, 257, 258, 256, 292, 306, 307, 308, 309};
    private static final String[] GRIDS = {
        ".R..R..S.", "RRR.S..S.", "RR.RS..S.", ".R..S..S.", "RR..S..S.",
        "...RRRR.R", "R.RRRRRRR", "RRRR.RR.R", "...R.RR.R"
    };

    private static void check(boolean ok, String label) {
        if (!ok) throw new AssertionError(label);
    }

    private static ev craft(int i) {
        int[] grid = new int[9];
        for (int j = 0; j < 9; j++) {
            char symbol = GRIDS[i].charAt(j);
            grid[j] = symbol == 'R' ? 5169 : symbol == 'S' ? 280 : -1;
        }
        ev result = dw.a().a(grid);
        check(result != null && result.c == IDS[i] && result.a == 1 && result.d == 0, "recipe " + IDS[i]);
        check(result.c() == 1 && result.d() == new ev(IRON[i], 1).d(), "durability " + IDS[i]);
        int[] mirrored = new int[9];
        for (int j = 0; j < 9; j++) mirrored[j] = grid[j / 3 * 3 + 2 - j % 3];
        ev mirror = dw.a().a(mirrored);
        check(mirror != null && mirror.c == IDS[i], "mirror " + IDS[i]);
        int first = 0;
        while (grid[first] != 5169) first++;
        grid[first] = -1;
        ev partial = dw.a().a(grid);
        check(partial == null || partial.c != IDS[i], "missing ingot " + IDS[i]);
        for (int j = 0; j < 9; j++) if (grid[j] == 5169 || j == first) grid[j] = 265;
        ev iron = dw.a().a(grid);
        check(iron != null && iron.c == IRON[i], "vanilla recipe " + IRON[i]);
        return result;
    }

    private static void art() throws Exception {
        Field prefixes = bu.class.getDeclaredField("i");
        prefixes.setAccessible(true);
        String[] names = (String[]) prefixes.get(null);
        check(Arrays.equals(names, new String[]{"cloth", "chain", "iron", "diamond", "gold", "realmite"}), "armor renderer");
        for (int layer = 1; layer <= 2; layer++) {
            BufferedImage image = ImageIO.read(bu.class.getResource("/armor/" + names[5] + "_" + layer + ".png"));
            check(image.getWidth() == 64 && image.getHeight() == 32, "armor UV");
            check(image.getRGB(11, 12) == 0, "visor clear");
            check(image.getRGB(5, 30) != 0, "leg UV");
            if (layer == 1) check(image.getRGB(11, 9) != 0 && image.getRGB(24, 24) != 0, "helmet and chest");
        }
        BufferedImage items = ImageIO.read(RealmiteArt.open(ly.class, "/gui/items.png"));
        Set<Integer> slots = new HashSet<>();
        for (int id : IDS) {
            int tile = new ev(id, 1).b();
            check(tile >= 225 && tile <= 233 && slots.add(tile), "duplicate tile " + id);
            int pixels = 0;
            for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++)
                if (items.getRGB(tile % 16 * 16 + x, tile / 16 * 16 + y) != 0) pixels++;
            check(pixels > 30, "empty tile " + id);
        }
    }

    public static void main(String[] args) throws Exception {
        boolean write = args[0].equals("write");
        check(ly.n[100] != null, "mod initialization");
        File saves = new File(args[1], "saves");
        File dir = new File(saves, "World1");
        check(write ? !dir.exists() : new File(dir, "level.dat").isFile(), "test world");
        cn world = new cn(saves, "World1", write ? 11812010L : -1L);
        dm player = new dm(world);
        world.a(player);
        eu inventory = player.b;
        if (write) {
            art();
            world.a(3, 110, -5, 54);
            fe chest = (fe) world.b(3, 110, -5);
            for (int i = 0; i < IDS.length; i++) {
                ev item = craft(i);
                ev spare = craft(i);
                spare.b(10 + i);
                chest.a(i, spare);
                if (i < 5) {
                    item.b(i + 1);
                    inventory.a[i] = item;
                } else {
                    mq armor = (mq) item.a();
                    check(armor.aW == i - 5 && armor.aY == 5, "armor slot " + item.c);
                    inventory.b[3 - armor.aW] = item;
                }
            }
            check(inventory.f() == 20, "full armor");
            inventory.e(3);
            check(inventory.a[1].b(ly.n[100]) && inventory.a[1].a(ly.n[100]) > 1, "mine Realmite");
            check(inventory.a[2].a(ly.n[17]) > 1, "cut logs");
            check(inventory.a[3].a(ly.n[3]) > 1, "dig dirt");
            world.a(6, 105, -5, 3);
            check(inventory.a[4].a(player, world, 6, 105, -5, 1) && world.a(6, 105, -5) == 60, "till dirt");
            world.a(true, null);
        }
        fe chest = (fe) world.b(3, 110, -5);
        check(world.u == 11812010L && inventory.f() == 19, "save seed and worn protection");
        for (int i = 0; i < IDS.length; i++) {
            ev item = i < 5 ? inventory.a[i] : inventory.d(8 - i);
            int wear = i < 4 ? i + 1 : i == 4 ? 6 : 3;
            check(item != null && item.c == IDS[i] && item.a == 1 && item.d == wear, "player " + IDS[i]);
            ev spare = chest.c(i);
            check(spare != null && spare.c == IDS[i] && spare.a == 1 && spare.d == 10 + i, "chest " + IDS[i]);
        }
        System.out.println("PASS gear " + args[0] + ": 5 tools, 4 equipped armor pieces, 9 chest items, wear");
    }
}
