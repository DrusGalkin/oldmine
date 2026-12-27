public class PhysicalKeys {
    public static int map(int original, int xcode) {
        // Xwayland evdev letter rows use the same codes as LWJGL 2 plus eight.
        int key = xcode - 8;
        if ((key >= 16 && key <= 25) || (key >= 30 && key <= 38)
                || (key >= 44 && key <= 50)) return key;
        return original;
    }
}
