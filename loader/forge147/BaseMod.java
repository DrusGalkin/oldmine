/** First ModLoader lifecycle subset. */
public abstract class BaseMod {
    public abstract void load();
    public abstract String getVersion();
    public int addFuel(int id,int damage) { return 0; }
}
