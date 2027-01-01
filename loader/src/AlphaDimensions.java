import java.io.File;
import java.util.*;
import net.minecraft.client.Minecraft;

/** A single-player portal opens a nested save below the originating world.
 * Each save owns its player and inventory. No transfer or overwriting of player NBT. */
public final class AlphaDimensions {
    private static final Map<Integer,String> labels = new HashMap<>();
    private static cn pending;
    private static int destination, gate;

    public static void register(int id, String provider, String label) {
        if (id == 0 || label == null || labels.putIfAbsent(id,label) != null)
            throw new IllegalArgumentException("Invalid dimension " + id);
        AlphaContent.identity("dimension/" + id + "/" + provider, id);
    }
    public static int id(cn world) {
        if (world.t == null) return 0;
        String name = world.t.getName();
        for (int id : labels.keySet()) if (name.equals("DIM"+id)) return id;
        return 0;
    }
    public static void request(cn from, int to, int portal) {
        if (from.t == null || pending != null || (to != 0 && !labels.containsKey(to)) ||
                (id(from) == 0) == (to == 0)) throw new IllegalStateException("Invalid portal route " + to);
        pending = from;
        destination = to;
        gate = portal;
    }
    public static void tick(Minecraft client) {
        if (pending == null) return;
        if (pending != client.e) { pending = null; return; }
        cn target = open(client.e);
        client.a(target, labels.getOrDefault(destination, "Overworld"));
    }
    static cn open(cn from) {
        if (pending != from) throw new IllegalStateException("Missing portal request");
        pending = null;
        File root = id(from) == 0 ? from.t : from.t.getParentFile();
        File target = destination == 0 ? root : new File(root, "DIM" + destination);
        if (java.nio.file.Files.isSymbolicLink(target.toPath())) throw new IllegalStateException("Linked dimension");
        boolean fresh = !target.exists();
        if ((destination == 0 && fresh) || (!fresh && !new File(target,"level.dat").isFile()))
            throw new IllegalStateException("Missing dimension save " + target);
        from.a(true, null);
        cn world = new cn(target.getParentFile(), target.getName(), from.u ^ (341873128712L * destination));
        if (fresh) {
            int x = world.o, z = world.q;
            int y = Math.max(66,Math.min(124,world.e(x,z)+1));
            world.p = y;
            for (int dx = -2; dx <= 2; ++dx) for (int dz = -2; dz <= 2; ++dz) {
                world.a(x+dx,y-1,z+dz,4);
                for (int h = 0; h <= 2; h++) world.a(x+dx,y+h,z+dz,0);
            }
            world.a(x+1,y,z,gate);
            world.a(true, null);
        }
        return world;
    }
}
