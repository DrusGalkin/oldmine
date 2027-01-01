public class tj {
    public static final tj b = new tj("buildingBlocks"), c = new tj("decorations"), d = new tj("redstone"),
            e = new tj("transportation"), g = new tj("search"), k = new tj("brewing"), l = new tj("materials");
    public static final tj f = new tj("misc"), h = new tj("food"), i = new tj("tools"), j = new tj("combat");
    private final String label;
    public tj(String label) { this.label = label; }
    public String toString() { return label; }
}
