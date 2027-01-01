import java.util.*;

public final class AlphaCombat {
    public static boolean clientPlayer(dm player) { return player instanceof bi; }
    public static cn world(kh entity) { return entity.ag; }
    public interface Hit { void apply(ev stack, ge target, dm attacker); }
    public interface Shield {
        double absorption(ev stack, dm player, int damage, int slot);
        void wear(ev stack, dm player, int damage, int slot);
    }
    private static final Map<Integer,Hit> hits = new HashMap<>();
    private static final Map<Integer,Shield> shields = new HashMap<>();
    public static void weapon(int id, Hit hit) { hits.put(id,hit); }
    public static void armor(int id, Shield effect) { shields.put(id,effect); }

    public static void hit(ev stack, ge target, dm attacker) {
        Hit effect = hits.get(stack.c);
        if (effect == null) stack.a(target);
        else effect.apply(stack,target,attacker);
    }

    // Alpha carries fractional damage in twenty-fifths between hits.
    public static int mitigate(int damage, int factor, dm player) {
        eu ordinary = null;
        double absorbed = 0;
        for (int i = 0; i < player.b.b.length; i++) {
            ev piece = player.b.b[i];
            Shield effect = piece == null ? null : shields.get(piece.c);
            if (effect == null) continue;
            if (ordinary == null) {
                ordinary = new eu(player);
                ordinary.b = player.b.b.clone();
            }
            ordinary.b[i] = null;
            absorbed += effect.absorption(piece,player,damage,i);
        }
        if (ordinary == null) return damage*factor;
        return (int)Math.round(Math.max(0, damage-absorbed)*(25-ordinary.f()));
    }

    public static void wear(eu inventory, int damage, dm player) {
        if (shields.isEmpty()) { inventory.e(damage); return; }
        eu regular = new eu(player);
        regular.b = inventory.b.clone();
        for (int i = 0; i < inventory.b.length; i++) {
            ev piece = inventory.b[i];
            Shield effect = piece == null ? null : shields.get(piece.c);
            if (effect != null) {
                effect.wear(piece,player,damage,i);
                regular.b[i] = null;
            }
        }
        regular.e(damage);
        for (int i = 0; i < inventory.b.length; i++)
            if (inventory.b[i] != null && inventory.b[i].a <= 0) inventory.b[i] = null;
    }
}
