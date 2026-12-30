import java.util.Random;

/** Version-specific adapter. The a1.1.0 game classes live in the default package. */
public final class Realmite {
    // a1.1.0 reads signed block bytes. 228 from the 1.4.7 config is not usable.
    public static final int ORE = 100, INGOT = 5169, SWORD = 5077;
    public static final int ROCK_TILE = 222, BAR_TILE = 224, BLADE_TILE = 225;

    public static void register() {
        if (ly.n[ORE] != null || di.c[ORE] != null || di.c[INGOT] != null || di.c[SWORD] != null)
            throw new IllegalStateException("Realmite registry collision");
        new gw(ORE, ROCK_TILE).c(3.5F).b(5F).a(ly.i);
        new av(ORE - 256);
        new di(INGOT - 256).a(BAR_TILE);
        new iu(SWORD - 256, 2).a(BLADE_TILE);
        System.out.println("[Realmite] ore, ingot and sword registered");
    }

    public static void recipes(dw recipes) {
        recipes.a(new ev(di.c[SWORD]), "R", "R", "S", 'R', di.c[INGOT], 'S', di.B);
    }

    public static int smelt(int id) {
        return id == ORE ? INGOT : -1;
    }

    // Use gold ore's harvest level and mining speed without changing the block drop.
    public static ly toolTarget(ly block) {
        return block == ly.n[ORE] ? ly.H : block;
    }

    /** Called only by the terrain generator, never by the chunk reader. */
    public static void generate(ga chunk) {
        long seed = chunk.d.u ^ 0x5245414c4dL ^ (chunk.j * 341873128712L) ^ (chunk.k * 132897987541L);
        Random rng = new Random(seed);
        for (int vein = 0; vein < 4; vein++) {
            int x = 1 + rng.nextInt(14), z = 1 + rng.nextInt(14), y = 6 + rng.nextInt(19);
            int size = 3 + rng.nextInt(4);
            for (int i = 0; i < size; i++) {
                int index = (x << 11) | (z << 7) | y;
                if (chunk.b[index] == 1) chunk.b[index] = ORE;
                int direction = rng.nextInt(6);
                int delta = (direction & 1) == 0 ? -1 : 1;
                if (direction < 2) x = clamp(x + delta, 0, 15);
                else if (direction < 4) z = clamp(z + delta, 0, 15);
                else y = clamp(y + delta, 6, 24);
            }
        }
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(value, max));
    }
}
