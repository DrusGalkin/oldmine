import java.util.HashSet;
import java.util.Set;

/** Forge 6.6 shaped recipes -> Alpha 1.1.0 crafting manager. */
public final class AlphaRecipes {
    private static int ingredient(Object value) {
        ur stack;
        if (value instanceof up) stack = new ur((up) value);
        else if (value instanceof amq) stack = new ur((amq) value);
        else if (value instanceof ur) stack = (ur) value;
        else throw new IllegalArgumentException("Unsupported ingredient " + value);
        if (AlphaContent.chocolate() && stack.damage!=0) return -1;
        if (stack.a != 1 || stack.damage != 0) throw new IllegalArgumentException("Unsupported ingredient stack");
        return AlphaContent.resolve(stack.c);
    }

    private static ev result(ur value) {
        int id = AlphaContent.resolve(value.c);
        if (id < 0 || value.damage != 0 || value.a < 1 || value.a > di.c[id].b())
            throw new IllegalArgumentException("Unsupported output " + value.c);
        return new ev(id, value.a);
    }

    public static void addSmelting(int input, ur output, float experience) {
        if (wn.a().stageSmelting(input,output,experience)) return;
        AlphaContent.smelt(AlphaContent.resolve(input), result(output));
    }

    public static void addShapelessRecipe(ur output, Object... args) {
        if (wn.a().stage(output,args,false)) return;
        if (!AlphaContent.available(output.c)) return;
        if (args.length < 1 || args.length > 9) throw new IllegalArgumentException("Invalid shapeless size");
        int[] ids = new int[args.length];
        for (int i = 0; i < ids.length; ++i) {
            ids[i] = ingredient(args[i]);
            if (ids[i] < 0) return;
        }
        AlphaContent.shapeless(ids, result(output));
    }

    public static void addRecipe(ur output, Object... args) {
        if (wn.a().stage(output,args,true)) return;
        if (!AlphaContent.available(output.c)) return;
        ev result = result(output);
        Object[] recipe = args.clone();
        int i = 0, width = 0;
        Set<Character> needed = new HashSet<>();
        while (i < args.length && args[i] instanceof String) {
            String row = (String) args[i++];
            if (i == 1) width = row.length();
            if (width < 1 || width > 3 || row.length() != width || i > 3)
                throw new IllegalArgumentException("Malformed shaped recipe");
            for (char key : row.toCharArray()) if (key != ' ') needed.add(key);
        }
        if (needed.isEmpty()) throw new IllegalArgumentException("Missing recipe pattern");
        for (; i < args.length; i += 2) {
            if (i + 1 >= args.length || !(args[i] instanceof Character) || !needed.remove(args[i]))
                throw new IllegalArgumentException("Expected a symbol and a single ItemStack");
            int id = ingredient(args[i + 1]);
            if (id < 0) return;
            recipe[i + 1] = di.c[id];
        }
        if (!needed.isEmpty()) throw new IllegalArgumentException("Missing ingredients " + needed);
        AlphaContent.shaped(result, recipe);
    }
}
