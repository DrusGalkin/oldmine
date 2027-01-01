import java.awt.image.BufferedImage;

public class ModTextureAnimation extends bdg {
    private final BufferedImage sheet;
    private final int delay;
    private int tick;
    public String texture;
    public ModTextureAnimation(int slot,int atlas,String path,BufferedImage image,int delay) {
        this(slot,atlas,image,delay);
        texture=path;
    }
    public ModTextureAnimation(int slot, int atlas, BufferedImage image, int delay) {
        this(slot,atlas,1,image,delay);
    }
    public ModTextureAnimation(int slot, int atlas, int span, BufferedImage image, int delay) {
        super(slot);
        if (span != 1 || image.getWidth()!=16 || image.getHeight()%16!=0)
            throw new IllegalArgumentException("Expected 16px animation strip");
        i=atlas;
        sheet=image;
        this.delay=Math.max(1,delay);
    }
    @Override public void a() {
        int frame = (tick++ / delay) % (sheet.getHeight()/16);
        for (int pixel=0;pixel<256;pixel++) {
            int color = sheet.getRGB(pixel%16,frame*16+pixel/16);
            for (int channel=0;channel<4;channel++) d[pixel*4+channel]=(byte)(color >>> ((16-channel*8)&31));
        }
    }
}
