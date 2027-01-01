import java.util.*;

/** Optional two-phase recipe registration. A mod can edit its pending recipes before
 * the probe imports a selected subset. Never expose the vanilla Alpha recipe list. */
public class wn {
    private static final wn manager=new wn();
    private final List<wp> pending=new ArrayList<>();
    private final List<Runnable> furnace=new ArrayList<>();
    private Set<Integer> selected;
    public static wn a() { return manager; }
    public List<wp> b() {
        if (selected==null) throw new UnsupportedOperationException("No active recipe batch");
        return pending;
    }
    public void begin(int[] outputs) {
        if (selected!=null) throw new IllegalStateException("Recipe batch already active");
        selected=new HashSet<>();
        for (int id : outputs) selected.add(id);
    }
    boolean stage(ur output,Object[] recipe,boolean shaped) {
        if (selected==null) return false;
        pending.add(shaped ? new wq(output,recipe) : new wr(output,recipe));
        return true;
    }
    boolean stageSmelting(int input,ur output,float xp) {
        if (selected==null) return false;
        if (selected.contains(output.c)) furnace.add(()->AlphaRecipes.addSmelting(input,output,xp));
        return true;
    }
    public void finish(boolean commit) {
        Set<Integer> outputs=selected;
        selected=null;
        try {
            if (!commit) return;
            for (wp recipe : pending) {
                if (!outputs.contains(recipe.b().c)) continue;
                if (recipe instanceof wq) AlphaRecipes.addRecipe(recipe.b(),((wq)recipe).pattern);
                else AlphaRecipes.addShapelessRecipe(recipe.b(),((wr)recipe).ingredients);
            }
            for (Runnable action : furnace) action.run();
        } finally {
            pending.clear();
            furnace.clear();
        }
    }
}
