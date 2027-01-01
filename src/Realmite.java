import java.util.Random;

/** Version-specific adapter. The a1.1.0 game classes live in the default package. */
public final class Realmite {
    // a1.1.0 reads signed block bytes. 228 from the 1.4.7 config is not usable.
    public static final int ORE = 100, INGOT = 5169, SWORD = 5077;
    public static final int AXE = 5074, PICKAXE = 5075, SHOVEL = 5076, HOE = 5600;
    public static final int HELMET = 5037, CHESTPLATE = 5038, LEGGINGS = 5039, BOOTS = 5040;
    // Flowing water updates the 2x2 area at 206, including 222, on every frame.
    public static final int ROCK_TILE = 164, BAR_TILE = 224, BLADE_TILE = 225;
    public static final int PICK_TILE = 226, AXE_TILE = 227, SHOVEL_TILE = 228, HOE_TILE = 229;
    public static final int HELMET_TILE = 230, CHEST_TILE = 231, LEGS_TILE = 232, BOOTS_TILE = 233;
    public static final int ARMOR_TEXTURE = 5;
    public static final int RAW_SKEWER = 5601, SHASHLIK = 5602;
    public static final int RAW_TILE = 234, COOKED_TILE = 235;
    private static final int IRON_TIER = 2;

    public static void register() {
        if (ly.n[ORE] != null) throw new IllegalStateException("Occupied block " + ORE);
        for (int id : new int[] {RAW_SKEWER, SHASHLIK, ORE, INGOT, SWORD, PICKAXE, AXE, SHOVEL, HOE, HELMET, CHESTPLATE, LEGGINGS, BOOTS}) {
            if (di.c[id] != null) throw new IllegalStateException("Occupied item " + id);
        }
        new di(RAW_SKEWER - 256).a(RAW_TILE);
        new oi(SHASHLIK - 256, 10).a(COOKED_TILE);
        new gw(ORE, ROCK_TILE).c(3.5F).b(5F).a(ly.i);
        new av(ORE - 256);
        new di(INGOT - 256).a(BAR_TILE);
        new iu(SWORD - 256, IRON_TIER).a(BLADE_TILE);
        new y(PICKAXE - 256, IRON_TIER).a(PICK_TILE);
        new ks(AXE - 256, IRON_TIER).a(AXE_TILE);
        new mr(SHOVEL - 256, IRON_TIER).a(SHOVEL_TILE);
        new fu(HOE - 256, IRON_TIER).a(HOE_TILE);
        new mq(HELMET - 256, IRON_TIER, ARMOR_TEXTURE, 0).a(HELMET_TILE);
        new mq(CHESTPLATE - 256, IRON_TIER, ARMOR_TEXTURE, 1).a(CHEST_TILE);
        new mq(LEGGINGS - 256, IRON_TIER, ARMOR_TEXTURE, 2).a(LEGS_TILE);
        new mq(BOOTS - 256, IRON_TIER, ARMOR_TEXTURE, 3).a(BOOTS_TILE);
        Divine.register();
        System.out.println("[Realmite] ore, ingot, five tools and four armor pieces registered");
    }

    public static void recipes(dw recipes) {
        recipes.a(new ev(di.c[RAW_SKEWER]), "P", "P", "S", 'P', di.c[319], 'S', di.B);
        di bar = di.c[INGOT];
        recipes.a(new ev(di.c[SWORD]), "R", "R", "S", 'R', bar, 'S', di.B);
        recipes.a(new ev(di.c[PICKAXE]), "RRR", " S ", " S ", 'R', bar, 'S', di.B);
        recipes.a(new ev(di.c[AXE]), "RR", "RS", " S", 'R', bar, 'S', di.B);
        recipes.a(new ev(di.c[SHOVEL]), "R", "S", "S", 'R', bar, 'S', di.B);
        recipes.a(new ev(di.c[HOE]), "RR", " S", " S", 'R', bar, 'S', di.B);
        recipes.a(new ev(di.c[HELMET]), "RRR", "R R", 'R', bar);
        recipes.a(new ev(di.c[CHESTPLATE]), "R R", "RRR", "RRR", 'R', bar);
        recipes.a(new ev(di.c[LEGGINGS]), "RRR", "R R", "R R", 'R', bar);
        recipes.a(new ev(di.c[BOOTS]), "R R", "R R", 'R', bar);
        DivineRecipes.register(recipes);
    }

    public static int smelt(int id) {
        if (id == RAW_SKEWER) return SHASHLIK;
        return id == ORE ? INGOT : DivineRecipes.smelt(id);
    }

    // Use gold ore's harvest level and mining speed without changing the block drop.
    public static ly toolTarget(ly block) {
        return block == ly.n[ORE] || (block != null && DivineBlocks.ore(block.bc)) ? ly.H : block;
    }

    /** Called only by the terrain generator, never by the chunk reader. */
    public static void generate(ga chunk) {
        DivineBlocks.generate(chunk);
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
