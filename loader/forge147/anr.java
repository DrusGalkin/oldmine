import net.minecraftforge.common.ForgeDirection;
import net.minecraftforge.common.ISidedInventory;

/** Three-slot furnace inventory. World ticking and tile persistence are not bridged. */
public class anr extends ForgeSlots implements ISidedInventory {
    public int a,b,c;
    public anr() { super(3); }
    public String b() { return "container.furnace"; }
    public int c(int pixels) { return c*pixels/200; }
    public int d(int pixels) { return a*pixels/(b==0 ? 200 : b); }
    public boolean i() { return a>0; }
    public int getStartInventorySide(ForgeDirection side) {
        return side==ForgeDirection.UP ? 0 : side==ForgeDirection.DOWN ? 1 : 2;
    }
    public int getSizeInventorySide(ForgeDirection side) { return 1; }
}
