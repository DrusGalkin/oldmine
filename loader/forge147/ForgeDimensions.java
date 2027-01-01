import java.util.*;

public final class ForgeDimensions {
    private static final Map<Integer,Class<? extends aaq>> providers = new HashMap<>();
    private static final Map<Integer,Integer> dimensions = new HashMap<>();
    private static final Set<Integer> persistentProviders = new HashSet<>();
    private static final List<yy> biomes = new ArrayList<>();

    public static boolean registerProviderType(int id, Class<?> type, boolean keepLoaded) {
        if (id==0 || providers.putIfAbsent(id,type.asSubclass(aaq.class))!=null) return false;
        if (keepLoaded) persistentProviders.add(id);
        return true;
    }
    public static boolean shouldLoadSpawn(int dimension) {
        return dimension==0 || persistentProviders.contains(getProviderType(dimension));
    }
    public static void registerDimension(int id, int provider) {
        if (!providers.containsKey(provider) || id == 0 || dimensions.putIfAbsent(id,provider) != null)
            throw new IllegalArgumentException("Invalid dimension " + id);
        if (!ForgeCatalog.active) {
            aaq value = createProviderFor(id);
            AlphaDimensions.register(id, value.getClass().getName(), value.l());
        }
    }
    static int size() { return dimensions.size(); }
    static Map<Integer,Class<?>> dimensionTypes() {
        Map<Integer,Class<?>> result=new TreeMap<>();
        dimensions.forEach((id,provider)->result.put(id,providers.get(provider)));
        return result;
    }
    public static int getProviderType(int id) {
        Integer provider = dimensions.get(id);
        if (provider == null) throw new IllegalArgumentException("Unknown dimension " + id);
        return provider;
    }
    public static aaq createProviderFor(int id) {
        try {
            aaq value = id == 0 ? new aaq() { public String l() { return "Overworld"; } }
                    : providers.get(getProviderType(id)).getConstructor().newInstance();
            value.setDimension(id);
            return value;
        } catch (ReflectiveOperationException ex) { throw new IllegalArgumentException("World provider", ex); }
    }

    public static yy biome(long seed, int x, int z) {
        if (biomes.isEmpty()) return yy.c;
        // Jittered Voronoi regions with a plains fallback. No mutable RNG or chunk requests.
        int cx = x >> 6, cz = z >> 6;
        int closest = Integer.MAX_VALUE;
        yy selected = yy.c;
        for (int i = cx-1; i <= cx+1; i++) for (int j = cz-1; j <= cz+1; j++) {
            Random rng = new Random(seed ^ (i*341873128712L) ^ (j*132897987541L));
            int dx = i*64 + 12 + rng.nextInt(40) - x, dz = j*64 + 12 + rng.nextInt(40) - z;
            int distance = dx*dx + dz*dz;
            if (distance < closest) {
                closest = distance;
                int index = rng.nextInt(biomes.size()+1);
                selected = index == 0 ? yy.c : biomes.get(index-1);
            }
        }
        return selected;
    }

    public static void addBiome(yy value) {
        if (value.y == null || biomes.contains(value)) throw new IllegalArgumentException("Invalid biome");
        AlphaContent.identity("biome/" + value.y, value.N);
        if (biomes.isEmpty()) AlphaContent.surface(ForgeDimensions::surface);
        biomes.add(value);
    }

    static void surface(ga chunk) {
        yc view = new yc(chunk);
        for (int x = 0; x < 16; ++x) for (int z = 0; z < 16; ++z) {
            yy region = view.a(chunk.j*16+x, chunk.k*16+z);
            if (region == yy.c) continue;
            int top = region.A & 255, fill = region.B & 255;
            if (!safe(top) || !safe(fill)) throw new UnsupportedOperationException("Biome surface " + region.y);
            int i = (x << 11) | (z << 7) | 127;
            while ((i & 127) > 0 && chunk.b[i] == 0) --i;
            if (chunk.b[i] != 2) continue;
            chunk.b[i] = (byte) top;
            for (int n = 1; n <= 3 && n <= (i & 127) && chunk.b[i-n] == 3; n++) chunk.b[i-n] = (byte) fill;
        }
    }
    private static boolean safe(int block) { return block == 1 || block == 2 || block == 3 || block == 4 || block == 13; }
}
