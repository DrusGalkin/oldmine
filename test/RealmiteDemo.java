import java.io.File;
import java.nio.file.Files;

/** A disposable survival world with a workshop near spawn for hands-on testing. */
public final class RealmiteDemo {
    public static void main(String[] args) throws Exception {
        File saves = new File(args[0], "saves");
        String name = args[2];
        if (!name.matches("World[1-5]")) throw new IllegalArgumentException(name);
        File slot = new File(saves, name);
        boolean create = "create".equals(args[1]);
        if (ly.n[Realmite.ORE] == null) throw new AssertionError("Realmite required");
        if (create) {
            Files.createDirectories(saves.toPath());
            Files.createDirectory(slot.toPath()); // Never reuse an existing world.
        } else if (!new File(slot, "level.dat").isFile()) {
            throw new AssertionError("No demo level");
        }
        cn world = new cn(saves, slot.getName(), 11812010L);
        int x = world.o, z = world.q;
        if (create) {
            int floor = Math.max(64, world.e(x, z));
            if (floor > 120) throw new AssertionError("Unexpected spawn height");
            world.p = floor + 1;
            for (int dx = -4; dx <= 4; dx++) {
                for (int dz = -4; dz <= 4; dz++) {
                    world.a(x + dx, floor, z + dz, 5);
                    for (int h = 1; h <= 4; h++) world.a(x + dx, floor + h, z + dz, 0);
                }
            }
            world.a(x, world.p, z + 2, 54);
            world.a(x - 1, world.p, z + 2, 61);
            world.a(x + 1, world.p, z + 2, 58);
            for (int i = -1; i <= 1; i++) world.a(x + i, world.p, z - 2, Realmite.ORE);
            fe chest = (fe) world.b(x, world.p, z + 2);
            int[] ids = {257, 263, 280, Realmite.ORE, Realmite.INGOT};
            int[] counts = {1, 8, 9, 8, 35};
            for (int i = 0; i < ids.length; i++) chest.a(i, new ev(ids[i], counts[i]));
            int[] gear = {Realmite.SWORD, Realmite.PICKAXE, Realmite.AXE, Realmite.SHOVEL, Realmite.HOE,
                    Realmite.HELMET, Realmite.CHESTPLATE, Realmite.LEGGINGS, Realmite.BOOTS};
            for (int i = 0; i < gear.length; i++) chest.a(9 + i, new ev(gear[i], 1));
            world.a(true, null);
        }
        fe chest = (fe) world.b(x, world.p, z + 2);
        if (world.a(x, world.p, z - 2) != Realmite.ORE || chest.c(9).c != Realmite.SWORD ||
                chest.c(17).c != Realmite.BOOTS || chest.c(4).a != 35 || chest.c(2).a != 9 ||
                world.a(x - 1, world.p, z + 2) != 61 || world.a(x + 1, world.p, z + 2) != 58)
            throw new AssertionError("Workshop not loaded");
        System.out.printf("%s %s OK. Chest at %d %d %d%n", name, args[1], x, world.p, z + 2);
    }
}
