import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Arrays;
import java.util.Random;
import javax.imageio.ImageIO;

public final class RealmiteCheck {
    private static void check(boolean ok, String label) {
        if (!ok) throw new AssertionError(label);
    }

    public static void main(String[] args) throws Exception {
        ly ore = ly.n[Realmite.ORE];
        check(ore != null && ore.a(0, new Random(1)) == Realmite.ORE, "ore drop");
        check(!di.c[274].a(ore) && di.c[257].a(ore), "stone vs iron pickaxe");
        ke furnace = new ke();
        furnace.a(0, new ev(ore, 2));
        furnace.i();
        furnace.i();
        check(furnace.c(0) == null && furnace.c(2).c == Realmite.INGOT && furnace.c(2).a == 2, "smelt");
        int r = furnace.c(2).c;
        ev sword = dw.a().a(new int[] {-1,r,-1, -1,r,-1, -1,di.B.aR,-1});
        check(sword != null && sword.c == Realmite.SWORD && sword.a() instanceof iu, "craft");
        check(new ev(sword.a(new hm())).c == Realmite.SWORD, "sword NBT");
        check(dw.a().a(new int[] {-1,r,-1, -1,-1,-1, -1,di.B.aR,-1}) == null, "incomplete recipe");
        ke iron = new ke();
        iron.a(0, new ev(ly.I));
        iron.i();
        check(iron.c(2).c == di.m.aR, "vanilla iron");
        cn world = new cn(new File(args[0]), "Terrain", 11812010L);
        ga chunk = new nv(world, world.u).b(-3, 5);
        ga repeat = new nv(world, world.u).b(-3, 5);
        check(Arrays.equals(chunk.b, repeat.b), "deterministic terrain");
        int count = 0;
        for (int i = 0; i < chunk.b.length; i++) {
            if (chunk.b[i] != Realmite.ORE) continue;
            check((i & 127) >= 6 && (i & 127) <= 24, "height");
            count++;
        }
        check(count > 0, "generation");
        BufferedImage blocks = ImageIO.read(RealmiteArt.open(ly.class, "/terrain.png"));
        BufferedImage items = ImageIO.read(RealmiteArt.open(ly.class, "/gui/items.png"));
        check(blocks.getRGB(224, 208) == 0xff67636a, "ore tile");
        check(items.getRGB(7, 233) == 0xff90ebc8, "ingot tile");
        check(items.getRGB(29, 225) == 0xffffedaa, "sword tile");
        BufferedImage original = ImageIO.read(ly.class.getResourceAsStream("/gui/items.png"));
        for (int y = 0; y < 256; y++) {
            for (int x = 0; x < 256; x++) {
                if (original.getRGB(x, y) >>> 24 != 0)
                    check(original.getRGB(x, y) == items.getRGB(x, y), "vanilla item changed");
            }
        }
        System.out.println("PASS ore=" + count + ", tools, furnace, sword, NBT, vanilla iron, tiles");
    }
}
