import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.nio.ByteBuffer;
import javax.imageio.ImageIO;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.*;

final class PackGL {
    private static void compare(ey engine,String path) throws Exception {
        boolean terrain=path.equals("/terrain.png");
        ByteBuffer pixels=BufferUtils.createByteBuffer(256*256*4);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D,engine.a(path));
        GL11.glGetTexImage(GL11.GL_TEXTURE_2D,0,GL11.GL_RGBA,GL11.GL_UNSIGNED_BYTE,pixels);
        if(GL11.glGetError()!=0) throw new AssertionError("OpenGL read failed");
        try(InputStream source=AlphaTextures.open(ey.class,path)) {
            BufferedImage image=ImageIO.read(source);
            for (int id:LoaderItems.labels.keySet()) if (id<256 ? terrain : path.equals(ItemPages.texture(new ev(id,1)))) {
                int slot=terrain ? ly.n[id].bb : new ev(id,1).b();
                for(int p=0;p<256;p++) {
                    int x=slot%16*16+p%16, y=slot/16*16+p/16;
                    int rgba=Integer.rotateLeft(image.getRGB(x,y),8);
                    for(int i=0;i<4;i++) if(pixels.get((y*256+x)*4+i)!=(byte)(rgba>>>(24-i*8)))
                        throw new AssertionError("Atlas mismatch "+id+" slot="+slot);
                }
            }
        }
    }
    static void run() throws Exception {
        Pbuffer surface=new Pbuffer(64,64,new PixelFormat(),null);
        try {
            surface.makeCurrent();
            ey engine=new ey(new fr());
            engine.a("/terrain.png");
            engine.a("/gui/items.png");
            for(z animation:new z[]{new at(),new ml(),new ht(),new eg(),new jz(0),new jz(1)})
                engine.a(animation);
            for(int i=0;i<60;i++) engine.a();
            compare(engine,"/terrain.png");
            compare(engine,"/gui/items.png");
            for(int p=0;p<3;p++) compare(engine,"/oldmine/items-"+p+".png");
            System.out.println("PASS OpenGL texture pixels after 60 ticks");
        } finally { surface.destroy(); }
    }
}
