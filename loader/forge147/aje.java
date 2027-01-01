import net.minecraftforge.common.*;

public class aje extends amq implements IPlantable {
    public EnumPlantType getPlantType(yc world,int x,int y,int z) {
        return cm==39 || cm==40 ? EnumPlantType.Cave : EnumPlantType.Plains;
    }
    public int getPlantID(yc world,int x,int y,int z) { return cm; }
    public int getPlantMetadata(yc world,int x,int y,int z) { return 0; }
    aje() { super(40, agi.e); }
    protected aje(int id,int texture,agi material) { super(id,texture,material); b(true); }
    protected aje(int id,int texture) { this(id,texture,agi.j); }
    public boolean c() { return false; }
    public boolean b() { return false; }
    public int d() { return 1; }
    protected boolean d_(int id) { return id==2 || id==3 || id==60; }
    @Override public boolean b(yc world,int x,int y,int z) { return d_(world.a(x,y-1,z)); }
}
