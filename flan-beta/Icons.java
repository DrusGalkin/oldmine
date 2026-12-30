import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;
class Icons {
    static final BufferedImage img=new BufferedImage(256,256,2);
    static void tile(int slot,int x,int y,String... rows){
        int[] colors={0,0xff141923,0xff363e4e,0xff646f7b,0xffacb9bf,0xff9d5634,0xffdf9850,0xffffd783,0xff60d2c2};
        for(String row:rows){
            for(int i=0;i<row.length();i++)img.setRGB(slot*16+x+i,y,colors[row.charAt(i)-48]);
            y++;
        }
    }
    public static void main(String[] args)throws Exception{
        tile(0,1,3,"0010000000100","1144444444311","1233333333321","1122222222211","0012211188210","0015210122100","0015211111000","0155210000000","0155210000000","0122210000000","0111110000000");
        tile(2,0,3,"0000011110000100","0000018810000100","0001144433333111","1113222223332221","1321332211111111","1221111111210000","1110121012310000","0000121001210000","0000111000111000");
        for(int i:new int[]{1,3}){
            tile(i,5,2,"0177760","0166560","1144431","1322221","1388221","1322221","1388221","1322221","1322221","1122221","0111111");
            if(i==3)tile(i,5,11,"1322221","1388221","1322221","1122221","0111111");
        }
        PackArt.generate(new File(args[0]).getParentFile());
        ImageIO.write(img,"png",new File(args[0]));
    }
}
