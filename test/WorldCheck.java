import java.io.File;

/** a1.1.0 world I/O. Run write and read in separate JVMs, never on a player's saves. */
public final class WorldCheck {
    public static void main(String[] args) {
        boolean write = args[0].equals("write");
        File saves = new File(args[1], "saves");
        File dir = new File(saves, "World1");
        File level = new File(dir, "level.dat");
        if (write ? dir.exists() : !level.isFile()) throw new AssertionError(dir);
        long seed = 11812010L;
        int marker = Integer.parseInt(args[2]);
        boolean rpg = marker == 100;
        if (ly.n[marker] == null || (ly.n[100] != null) != rpg)
            throw new AssertionError("incorrect profile");
        cn world = new cn(saves, "World1", write ? seed : -1L);
        if (write) {
            if (!world.a(3, 110, -5, marker)) throw new AssertionError("set block");
            if (!world.a(3, 111, -5, 54)) throw new AssertionError("set chest");
            fe chest = (fe) world.b(3, 111, -5);
            chest.a(0, new ev(rpg ? 5169 : 265, 13));
            chest.a(1, new ev(rpg ? 5077 : 267, 1, 7));
            world.c = 12345L;
            world.a(true, null);
        }
        int block = world.a(3, 110, -5);
        fe chest = (fe) world.b(3, 111, -5);
        ev ingots = chest.c(0), sword = chest.c(1);
        if (ingots.c != (rpg ? 5169 : 265) || ingots.a != 13 || sword.c != (rpg ? 5077 : 267)
                || sword.a != 1 || sword.d != 7 || !(sword.a() instanceof iu))
            throw new AssertionError("chest inventory mismatch");
        System.out.printf("chest ingots=%dx%d sword=%d damage=%d%n", ingots.a, ingots.c, sword.c, sword.d);
        System.out.printf("%s seed=%d time=%d block(3,110,-5)=%d level.dat=%d%n",
                args[0], world.u, world.c, block, level.length());
        if (world.u != seed || world.c != 12345 || block != marker || level.length() == 0)
            throw new AssertionError("world state mismatch");
    }
}
