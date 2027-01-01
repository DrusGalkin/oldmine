/** Transparent cube, with optional interior faces. */
public class akm extends amq {
    final boolean internalFaces;
    protected akm(int id, int tile, agi material, boolean renderInside) {
        super(id, tile, material);
        internalFaces = renderInside;
    }
    public boolean c() { return false; }
}
