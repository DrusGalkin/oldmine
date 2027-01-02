import java.io.*;
import java.util.*;
import java.util.jar.JarFile;
import java.nio.file.*;

/** All writes to the native Alpha registries stay in the game's class loader. */
public final class AlphaContent {
    public interface Use {
        boolean apply(ev stack, dm player, cn world, int x, int y, int z, int side);
    }
    private static final Map<Integer,Integer> ids = new HashMap<>();
    private static final Map<Integer,Integer> smelting = new HashMap<>();
    private static final Map<Integer,Integer> amounts = new HashMap<>(), fuels = new HashMap<>();
    private static final Map<String,ev> loose = new HashMap<>();
    static final SortedMap<String,Integer> names = new TreeMap<>();
    public static int registeredId(String owner,String name) {
        Integer id=names.get(owner+":"+name);
        if (id==null) throw new IllegalStateException("Missing Alpha export "+owner+":"+name);
        return id;
    }
    public static boolean chocolate() { return "Saphir09_Chocolate".equals(owner); }
    private static final Set<Integer> unavailable = new HashSet<>();
    private static final Set<Integer> missing = new TreeSet<>();
    private static String owner;
    private static int skipped, recipes;
    public enum Gear { SWORD, PICK, AXE, SHOVEL, HOE, ARMOR }
    private static final Set<Integer> rock = new HashSet<>();
    private static final Set<String> entityIds = new HashSet<>();
    public interface Generator { void generate(Random rng, ga chunk); }
    private static final List<Generator> generators = new ArrayList<>();
    private static java.util.function.Consumer<ga> surface;
    public static void surface(java.util.function.Consumer<ga> value) { surface = value; }
    public static void identity(String name, int id) {
        if (owner == null || name.contains("\n") || name.contains("\r") ||
                names.putIfAbsent(owner + ":" + name, id) != null)
            throw new IllegalArgumentException("Invalid registration " + name);
    }

    public static void generator(Generator gen) {
        if (owner == null) throw new IllegalStateException("World generator outside mod init");
        generators.add(gen);
    }

    public static void generate(ga chunk) {
        if (surface != null) surface.accept(chunk);
        long seed = chunk.d.u ^ (chunk.j * 341873128712L) ^ (chunk.k * 132897987541L);
        for (Generator gen : generators) gen.generate(new Random(seed), chunk);
    }

    public static int ore(int source) {
        Integer mapped = ids.get(source);
        if (!rock.contains(mapped)) throw new IllegalArgumentException("Unregistered ore " + source);
        return mapped;
    }

    static String mob(String name, int local, int id) {
        if (owner == null || !name.matches("[A-Za-z0-9_.-]+") || local < 0 || !entityIds.add(owner + ":" + local) ||
                names.putIfAbsent(owner + ":entity/" + local + "/" + name, id) != null)
            throw new IllegalArgumentException("Invalid entity " + name);
        return owner + "." + name;
    }

    public static ly toolTarget(ly block) {
        return block != null && rock.contains(block.bc) ? ly.u : block;
    }

    private static void reserveGear(int id, String name, int wear) {
        if (id < 256 || id >= di.c.length || wear < 1 || wear > Short.MAX_VALUE)
            throw new IllegalArgumentException("Invalid equipment " + name);
        reserve(id, id, name);
    }

    public interface Shot { void shoot(ev stack,cn world,dm player); }
    public static void nativeBow(int id,String name,int tile,int wear) {
        reserveGear(id,name,wear);
        jg bow=new jg(id-256);
        bow.aT=wear;
        bow.a(tile);
    }
    public static void material(int id,String name,int tile,int limit) {
        reserve(id,id,name);
        new di(id-256) { { aS=limit; aT=0; a(tile); } };
    }
    public static void food(int id, String name, int tile, int points, boolean always,int limit) {
        if (id<256 || id>=di.c.length || points<0) throw new IllegalArgumentException("Invalid food item");
        reserve(id,id,name);
        new oi(id-256,points) {
            { aS=Math.max(1,Math.min(64,limit)); }
            public ev a(ev stack,cn world,dm player) {
                if (stack.a<1 || player.E<=0 || (!always && player.E>=20)) return stack;
                return super.a(stack,world,player);
            }
        }.a(tile);
    }
    public static void bow(int id, String name, int tile, int wear, Shot action) {
        reserveGear(id,name,wear==-1 ? 1 : wear);
        jg bow = new jg(id-256) {
            @Override public ev a(ev stack,cn world,dm player) {
                if (stack.a>0) action.shoot(stack,world,player);
                return stack;
            }
        };
        bow.aT=Math.max(0,wear);
        bow.a(tile);
    }

    public static void sword(int id, String name, int tile, int wear, int tier, java.util.function.IntSupplier damage) {
        boolean infinite = wear == -1;
        reserveGear(id, name, infinite ? 1 : wear);
        iu blade = new iu(id - 256, Math.min(3, Math.max(0, tier))) {
            public int a(kh target) { return damage.getAsInt(); }
            public void a(ev stack, ge entity) { if (!infinite) super.a(stack, entity); }
            public void a(ev stack, int x, int y, int z, int side) { if (!infinite) super.a(stack,x,y,z,side); }
        };
        blade.aT = infinite ? 0 : wear;
        blade.a(tile);
    }

    public static void tool(int id, String name, int tile, Gear kind, int wear, int tier, float speed) {
        int level = Math.min(3, Math.max(0, tier)), index = id - 256;
        reserveGear(id, name, wear);
        di gear;
        switch (kind) {
            case PICK: gear = new y(index, level) {
                public float a(ev stack, ly block) { return super.a(stack, block) > 1 ? speed : 1; }
            }; break;
            case AXE: gear = new ks(index, level) {
                public float a(ev stack, ly block) { return super.a(stack, block) > 1 ? speed : 1; }
            }; break;
            case SHOVEL: gear = new mr(index, level) {
                public float a(ev stack, ly block) { return super.a(stack, block) > 1 ? speed : 1; }
            }; break;
            case HOE: gear = new fu(index, level); break;
            default: throw new IllegalArgumentException("Unsupported tool " + kind);
        }
        gear.aT = wear;
        gear.a(tile);
    }

    public static void armor(int id, String name, int tile, int wear, int renderer, int slot) {
        if (slot < 0 || slot > 3 || renderer < 0 || renderer > 4)
            throw new IllegalArgumentException("Unsupported armor slot or renderer");
        reserveGear(id, name, wear);
        mq piece = new mq(id - 256, renderer, renderer, slot);
        piece.aT = wear;
        piece.a(tile);
    }

    static void begin(String modid, JarFile jar) {
        owner = modid;
        skipped = recipes = 0;
        missing.clear();
        AlphaTextures.archive = jar;
    }
    static void end() {
        if (recipes!=0 || skipped!=0 || !missing.isEmpty())
            System.out.printf("[OldMine] %s recipes=%d skipped=%d missing ingredients=%s%n", owner, recipes, skipped, missing);
        AlphaTextures.archive = null;
        owner = null;
    }

    private static void reserve(int source, int target, String name) {
        if (owner == null || name == null || name.isEmpty() || ids.containsKey(source)
                || di.c[target] != null || names.putIfAbsent(owner + ":" + name, target) != null)
            throw new IllegalArgumentException("Invalid or occupied ID " + source + " for " + owner + ":" + name);
        ids.put(source, target);
    }

    public static boolean supportedItem(int id,String name) {
        if (!"CraftableSpawners".equals(owner) ||
                name.matches("spawner(Pig|Sheep|Skeleton|Slime|Creeper)")) return true;
        unavailable.add(id);
        return false;
    }
    public static void registerItem(int id, String name, int tile, int limit, Use use) {
        if (id < 256 || id >= di.c.length || limit < 1 || limit > 64)
            throw new IllegalArgumentException("Invalid item ID or stack limit " + id);
        reserve(id, id, name);
        new di(id - 256) {
            { aS = limit; aT = 0; a(tile); }
            @Override public boolean a(ev stack, dm player, cn world, int x, int y, int z, int side) {
                return use.apply(stack, player, world, x, y, z, side);
            }
        };
    }

    public interface Activate { boolean use(cn world, int x, int y, int z, dm player); }
    public static void lighting(int source, int opacity, int brightness) {
        int id = ids.get(source);
        ly.n[id].d(opacity).a(brightness/15f);
    }
    private static final Map<String,Integer> savedBlocks=new HashMap<>();
    static void reserveExisting(File game) throws IOException {
        Path file=game.toPath().resolve("oldmine-ids.txt");
        if (!Files.exists(file)) return;
        for (String line:Files.readAllLines(file)) {
            int split=line.lastIndexOf('=');
            if (split<=0) throw new IOException("Invalid ID record: "+line);
            String key=line.substring(0,split);
            int id=Integer.parseInt(line.substring(split+1));
            if (id<101 || id>127 || key.matches("[^:]+:(entity|dimension|biome)/.*")) continue;
            if (savedBlocks.containsValue(id) || savedBlocks.putIfAbsent(key,id)!=null)
                throw new IOException("Duplicate saved block ID: "+line);
        }
    }
    public static void registerBlock(int source, String name, int tile, float hardness, float resistance,
                                     boolean glass, boolean inside, Activate action) {
        // 1.4.7 terrain generation also permits IDs above the vanilla anvil (145) below 256.
        if (source < 146 || source > 4095) throw new IllegalArgumentException("Expected Forge block ID 146..4095");
        Integer prior=savedBlocks.get(owner+":"+name);
        int id=prior==null ? 101 : prior;
        if (prior==null)
            while (id<128 && (ly.n[id]!=null || di.c[id]!=null || savedBlocks.containsValue(id))) id++;
        if (id<128 && ly.n[id]!=null) throw new IllegalStateException("Occupied saved block ID "+id);
        if (id == 128) throw new IllegalStateException("No free signed Alpha block IDs");
        reserve(source, id, name);
        if (glass) {
            new ly(id, tile, ly.n[20].bn) {
                public boolean a(cn world, int x, int y, int z, dm player) { return action.use(world,x,y,z,player); }
                public boolean c() { return false; }
                public boolean c(nl world, int x, int y, int z, int side) {
                    return (inside || world.a(x,y,z) != bc) && super.c(world,x,y,z,side);
                }
            }.c(hardness).b(resistance).a(ly.n[20].bl);
        } else {
            new ly(id, tile, gb.d) {
                public boolean a(cn world, int x, int y, int z, dm player) { return action.use(world,x,y,z,player); }
            }.c(hardness).b(resistance).a(ly.j);
            rock.add(id);
        }
        new av(id - 256);
        System.out.println("[OldMine] " + name + " block " + source + " -> " + id);
    }

    // Reject registry drift before an existing world can be opened with different IDs.
    static void validateProfile(File game) throws IOException {
        Path file = game.toPath().resolve("oldmine-ids.txt");
        List<String> lines = new ArrayList<>();
        names.forEach((key, id) -> lines.add(key + "=" + id));
        if (Files.exists(file)) {
            List<String> old=Files.readAllLines(file);
            if (old.equals(lines)) return;
            if (lines.size()<=old.size() || !new HashSet<>(lines).containsAll(old) || old.isEmpty())
                throw new IllegalStateException("Missing or changed mod IDs. Restore the previous mods: " + file);
            // Only append registrations when every old name still has its original ID.
            Path temp=Files.createTempFile(game.toPath(),".ids-",".tmp");
            try {
                Files.write(temp,lines);
                Files.move(temp,file,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
            } finally { Files.deleteIfExists(temp); }
        } else if (!lines.isEmpty()) {
            Files.write(file, lines, StandardOpenOption.CREATE_NEW);
        }
    }

    public static boolean packCube(int id) {
        return "CompactedBlocks".equals(owner) || (chocolate() && id>=500 && id<=503);
    }
    public static void unsupported(int id) { unavailable.add(id); }
    public static int resolve(int source) {
        if (unavailable.contains(source)) { skipped++; return -1; }
        Integer mapped = ids.get(source);
        if (mapped != null) return mapped;
        switch (source) {
            case 1: case 3: case 4: case 5: case 12: case 13: case 20: case 35: case 40: case 42: case 48: case 52:
            case 260: case 262: case 263: case 264: case 265: case 280: case 287: case 289: case 331:
            case 290: case 296: case 318: case 319: case 332: case 335: case 341:
                if (di.c[source] != null) return source;
                break;
            case 344: case 349: case 351: case 352: case 353: case 363: case 365: case 367: case 368:
            case 369: case 370: case 371: case 373: case 374: case 375: case 378: case 399:
                break;
            default: throw new IllegalArgumentException("Unmapped 1.4.7 item " + source);
        }
        skipped++;
        missing.add(source);
        return -1;
    }

    public static boolean available(int output) {
        if (!unavailable.contains(output)) return true;
        skipped++;
        return false;
    }

    public static void shaped(ev result, Object[] pattern) {
        dw.a().a(result, pattern);
        recipes++;
    }

    private static String key(int[] grid) {
        int[] values = Arrays.stream(grid).filter(id -> id != -1).sorted().toArray();
        return Arrays.toString(values);
    }

    public static void shapeless(int[] grid, ev result) {
        if (loose.putIfAbsent(key(grid), result) != null)
            throw new IllegalArgumentException("Duplicate shapeless recipe " + key(grid));
        recipes++;
    }
    public static ev fallback(int[] grid) {
        if (loose.isEmpty()) return null;
        ev result = loose.get(key(grid));
        return result == null ? null : result.e();
    }
    public static void smelt(int input, ev output) {
        if (input < 0 || output.a < 1 || output.a>output.c() || smelting.putIfAbsent(input, output.c) != null)
            throw new IllegalArgumentException("Unsupported or duplicate smelting recipe " + input);
        amounts.put(input,output.a);
        recipes++;
    }
    public static void registerFuel(int input,int ticks) {
        if(input<0 || ticks<1 || ticks>Short.MAX_VALUE || fuels.putIfAbsent(input,ticks)!=null)
            throw new IllegalArgumentException("Invalid fuel "+input);
    }
    public static int fuel(ev input) { return input==null ? 0 : fuels.getOrDefault(input.c,0); }
    public static int yieldCount(ke furnace) {
        return amounts.getOrDefault(furnace.c(0).c,1);
    }
    public static int checkCapacity(int output,ke furnace) {
        ev slot=furnace.c(2);
        if (output>=0 && slot!=null && yieldCount(furnace)>Math.min(furnace.e(),slot.c())-slot.a)
            return -1;
        return output;
    }
    public static int furnace(int input) { return smelting.getOrDefault(input, -1); }
}
