import java.util.*;

/** Keep the Forge recipe list separate from Alpha. Publish only supported outputs
 * once the mod has finished editing recipes in its actual lifecycle methods. */
public class wn {
    private static final wn manager=new wn();
    private final List<wp> pending=new ArrayList<>();
    private final List<java.util.function.Consumer<Set<Integer>>> furnace=new ArrayList<>();
    private boolean collecting;
    public static wn a() { return manager; }
    public List<wp> b() {
        if (!ForgeCatalog.active) throw new UnsupportedOperationException("No Forge catalog");
        return pending;
    }
    void begin() { collecting=true; }
    boolean stage(ur output,Object[] recipe,boolean shaped) {
        if (!collecting) return false;
        pending.add(shaped ? new wq(output,recipe) : new wr(output,recipe));
        return true;
    }
    boolean stageSmelting(int input,ur output,float xp) {
        if (!collecting) return false;
        furnace.add(selected -> {
            if (selected.contains(output.c)) AlphaRecipes.addSmelting(input,output,xp);
        });
        return true;
    }
    int smeltingCount() { return furnace.size(); }
    void publish(int[] ids) {
        if (!collecting) throw new IllegalStateException("Recipe batch already published");
        collecting=false;
        Set<Integer> outputs=new HashSet<>();
        for (int id : ids) outputs.add(id);
        for (wp recipe : pending) {
            if (!outputs.contains(recipe.b().c)) continue;
            if (recipe instanceof wq) AlphaRecipes.addRecipe(recipe.b(),((wq)recipe).pattern);
            else AlphaRecipes.addShapelessRecipe(recipe.b(),((wr)recipe).ingredients);
        }
        furnace.forEach(action -> action.accept(outputs));
    }
}
