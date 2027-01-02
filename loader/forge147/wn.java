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
            if (selected.contains(output.c) && selected.contains(input) && output.damage==0)
                AlphaRecipes.addSmelting(input,output,xp);
        });
        return true;
    }
    int smeltingCount() { return furnace.size(); }
    private boolean supported(Object[] args,Set<Integer> exported) {
        for (Object arg:args) {
            if (arg instanceof String || arg instanceof Character) continue;
            ur stack=arg instanceof ur ? (ur)arg : arg instanceof amq ? new ur((amq)arg) :
                    arg instanceof up ? new ur((up)arg) : null;
            if (stack==null || stack.a!=1 || stack.damage!=0 || stack.d!=null) return false;
            if (exported.contains(stack.c)) continue;
            // Never interpret another mod's remapped block as an ingredient.
            if (stack.c>145 && stack.c<256 || stack.c>341) return false;
            try { if (AlphaContent.resolve(stack.c)<0) return false; }
            catch (IllegalArgumentException unknown) { return false; }
        }
        return true;
    }
    void publish(Set<Integer> outputs) {
        if (!collecting) throw new IllegalStateException("Recipe batch already published");
        collecting=false;
        int published=0;
        for (wp recipe : pending) {
            if (!outputs.contains(recipe.b().c) || recipe.b().damage!=0 || recipe.b().d!=null) continue;
            Object[] args=recipe instanceof wq ? ((wq)recipe).pattern : ((wr)recipe).ingredients;
            if (!supported(args,outputs)) continue;
            try {
                if (recipe instanceof wq) AlphaRecipes.addRecipe(recipe.b(),args);
                else AlphaRecipes.addShapelessRecipe(recipe.b(),args);
                published++;
            } catch (IllegalArgumentException unsupported) {
                System.out.println("[Loader] Skipped recipe "+recipe.b().c+" "+unsupported.getMessage());
            }
        }
        System.out.println("[Loader] Published crafting recipes "+published+"/"+pending.size());
        furnace.forEach(action -> action.accept(outputs));
    }
}
