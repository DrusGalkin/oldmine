import net.minecraft.client.Minecraft;

/** Pass only the Alpha types shared with the bridge across the class-loader boundary. */
public final class AlphaClient {
    public interface View {
        void sync(cn world,dm player,boolean menu);
        int armor(int slot);
        int speedUpdates();
    }
    static View view;
    public static void bind(View client) {
        if (view!=null) throw new IllegalStateException("Duplicate legacy client");
        view=client;
    }
    public static void tick(Minecraft client) {
        AlphaDimensions.tick(client);
        if (view!=null) view.sync(client.e,client.g,client.p!=null);
    }
}
