import java.util.Random;

/** Low, broad oak using Alpha wood and leaves. Generation is confined to one chunk. */
public class acg extends abm {
    public boolean a(yc world,Random rng,int x,int y,int z) {
        int height=4+rng.nextInt(3);
        if (y<1 || y+height>=128 || !world.insideChunk(x-3,z-3) || !world.insideChunk(x+3,z+3))
            return false;
        int soil=world.a(x,y-1,z);
        if (soil!=2 && soil!=3) return false;
        for (int level=0;level<=height;level++) {
            int radius=level<height-2 ? 0 : 3;
            for (int i=-radius;i<=radius;i++) for (int j=-radius;j<=radius;j++)
                if (world.a(x+i,y+level,z+j)!=0) return false;
        }
        world.treeBlock(x,y-1,z,3);
        for (int level=height-2;level<=height;level++) {
            int radius=level==height ? 2 : 3;
            for (int i=-radius;i<=radius;i++) for (int j=-radius;j<=radius;j++)
                if (i*i+j*j<=radius*radius+1 && (i!=0 || j!=0 || level==height))
                    world.treeBlock(x+i,y+level,z+j,18);
        }
        for (int i=0;i<height;i++) world.treeBlock(x,y+i,z,17);
        return true;
    }
}
