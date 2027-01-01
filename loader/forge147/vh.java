import net.minecraftforge.common.*;

/** Seed descriptor for mod crops. Crops are not installed as Alpha blocks yet. */
public class vh extends up implements IPlantable {
    private final int plant,soil;
    public vh(int id,int plant,int soil) {
        super(id);
        this.plant=plant;
        this.soil=soil;
        a(tj.l);
    }
    public EnumPlantType getPlantType(yc world,int x,int y,int z) {
        return plant==115 ? EnumPlantType.Nether : EnumPlantType.Crop;
    }
    public int getPlantID(yc world,int x,int y,int z) { return plant; }
    public int getPlantMetadata(yc world,int x,int y,int z) { return 0; }
    public boolean a(ur stack,qx player,yc world,int x,int y,int z,int side,float hx,float hy,float hz) {
        if (side!=1 || world.a(x,y,z)!=soil || world.a(x,y+1,z)!=0) return false;
        throw new UnsupportedOperationException("Crop placement " + plant);
    }
}
