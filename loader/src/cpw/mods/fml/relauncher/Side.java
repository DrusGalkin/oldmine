package cpw.mods.fml.relauncher;
public enum Side {
    CLIENT, SERVER;
    public boolean isClient() { return this == CLIENT; }
    public boolean isServer() { return this == SERVER; }
}
