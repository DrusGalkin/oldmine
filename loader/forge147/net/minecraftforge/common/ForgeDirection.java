package net.minecraftforge.common;

public enum ForgeDirection {
    DOWN(0,-1,0), UP(0,1,0), NORTH(0,0,-1), SOUTH(0,0,1), WEST(-1,0,0), EAST(1,0,0), UNKNOWN(0,0,0);
    public final int offsetX, offsetY, offsetZ, flag;
    public static final ForgeDirection[] VALID_DIRECTIONS = {DOWN,UP,NORTH,SOUTH,WEST,EAST};
    public static final int[] OPPOSITES = {1,0,3,2,5,4,6};
    ForgeDirection(int x,int y,int z) { offsetX=x; offsetY=y; offsetZ=z; flag=1<<ordinal(); }
    public static ForgeDirection getOrientation(int side) {
        return side>=0 && side<6 ? VALID_DIRECTIONS[side] : UNKNOWN;
    }
    public ForgeDirection getOpposite() { return getOrientation(OPPOSITES[ordinal()]); }
}
