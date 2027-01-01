public class wr implements wp {
    private final ur result;
    final Object[] ingredients;
    wr(ur result,Object[] ingredients) { this.result=result; this.ingredients=ingredients.clone(); }
    public ur b() { return result; }
}
