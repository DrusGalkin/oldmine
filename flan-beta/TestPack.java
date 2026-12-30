import java.awt.image.BufferedImage;
import java.io.*;
import java.util.zip.*;
import javax.imageio.ImageIO;

// Temporary assets for the isolated integration client only.
class TestPack {
    public static void main(String[] args)throws Exception{
        File dir=new File(args[0],"Flan");
        dir.mkdirs();
        BufferedImage icon=new BufferedImage(16,16,2);
        icon.setRGB(1,2,0xff882277);
        ImageIO.write(icon,"png",new File(dir,"AK74.png"));
        try(ZipOutputStream zip=new ZipOutputStream(new FileOutputStream(new File(dir,"test.zip")))){
            zip.putNextEntry(new ZipEntry("icons/AK47.png"));
            ImageIO.write(icon,"png",zip);
            zip.putNextEntry(new ZipEntry("icons/Barrett.png"));zip.write(42);
            zip.putNextEntry(new ZipEntry("armor/Marine_1.png"));
            ImageIO.write(new BufferedImage(64,32,2),"png",zip);
        }
    }
}
