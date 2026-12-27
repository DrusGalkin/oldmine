import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;
public class Atlas {
    static BufferedImage img=new BufferedImage(256,256,2);
    static Graphics g=img.getGraphics();
    static int dark=0x18202a,mid=0x687987,light=0xd6e0df,amber=0xfeb442;
    static int[] colors={0xffdb53,0xff882f,0xee4342,0x469cff};
    static void rect(int x,int y,int w,int h,int c){g.setColor(new Color(c));g.fillRect(x,y,w,h);}
    public static void main(String[] args)throws Exception{
        for(int i=0;i<25;i++){
            g=img.getGraphics().create(i%16*16,i/16*16,16,16);
            if(i>=16&&i<20){
                rect(0,3,16,11,dark);rect(1,4,14,9,light);rect(1,5,14,3,colors[i-16]);
                rect(2,9,3,3,mid);for(int x=7;x<15;x+=2)rect(x,10,1,2,dark);
                continue;
            }
            rect(0,0,16,16,dark);rect(1,1,14,14,light);rect(2,2,13,13,mid);
            rect(2,2,12,12,0xa0afb5);
            for(int x:new int[]{2,13})for(int y:new int[]{2,13})rect(x,y,1,1,dark);
            if(i==0){rect(4,4,8,8,mid);rect(5,5,6,6,light);continue;}
            rect(3,3,10,10,dark);
            if(i==5){for(int x=2;x<15;x+=3)rect(x,1,1,14,light);continue;}
            if(i==4||i==6){rect(4,4,8,7,i==4?0x942432:0xff3120);rect(5,5,2,4,i==4?0xcf5454:0xffdc57);continue;}
            if(i==2){rect(4,4,6,5,0x53c6c7);rect(11,4,1,2,amber);rect(5,10,6,1,mid);continue;}
            if(i>=8&&i<16){
                rect(3,3,10,3,colors[i%4]);rect(4,8,8,1,mid);
                for(int n=0;n<=i%4;n++)rect(4+n*2,10,1,2,i<12?0xf54031:0x5df779);
                continue;
            }
            if(i==3){for(int n=4;n<=11;n+=2)rect(4,n,8,1,mid);continue;}
            rect(5,4,6,8,amber);rect(4,5,8,6,amber);rect(5,5,6,6,dark);
            rect(7,6,1,3,light);rect(7,8,3,1,light);
            if(i>=20)for(int n=0;n<=i-20;n++)rect(3+n*2,13,1,1,dark);
        }
        // Standard terrain rendering samples the central 6 by 8 texels.
        for(int i=32;i<=40;i++){
            g=img.getGraphics().create(i%16*16,i/16*16,16,16);
            rect(0,0,16,16,0x394550);
            if(i==40)continue;
            rect(5,4,6,8,mid);rect(5,4,6,1,light);rect(5,5,1,6,0xa0afb5);
            rect(6,5,4,6,dark);rect(6,5,4,2,colors[i%4]);
            rect(6,8,4,1,0x96a6b0);rect(6,9,4,1,0x080c10);
            rect(6,10,1+i%4,1,i<36?0xff4034:0x5df779);
        }
        g=img.getGraphics().create(9*16,2*16,16,16);
        rect(5,1,6,3,dark);rect(6,1,4,2,amber);rect(5,4,6,3,light);
        rect(3,6,10,9,dark);rect(4,6,8,8,light);rect(5,7,6,6,0x138999);
        rect(7,8,2,4,0xffffff);rect(6,9,4,2,0xffffff);rect(4,6,1,5,0xffffff);
        int[] drinks={0x764127,0xe84438,0xf6c02f,0xa0c7fb,0x8996a5,0x1de2cc,0xa10517,0x897489,0xa22d24,0x171719,0x479633,0xffcf21,0xffeb75,0x301550,0x755544,0xffcb71,0xabfeff,0xef7917,0xb52135,0xc3bffc,0xa39081,0x68731b,0xff1822,0xeeeeee,0xffefd7,0x77dd44};
        for(int i=0;i<drinks.length;i++){
            g=img.getGraphics().create(i%16*16,48+i/16*16,16,16);
            rect(2,3,12,4,dark);rect(3,6,10,6,dark);rect(4,12,8,3,dark);
            rect(4,6,8,6,0xc0c6cf);rect(5,12,6,2,0xdce1df);
            rect(4,6,6,5,0xfff8ea);rect(3,4,10,2,0xf8f4e3);
            rect(4,4,8,1,drinks[i]);rect(4,8,8,3,drinks[i]);rect(5,8,1,3,0xf9ead9);
            rect(6,1,1,2,0xc6d4da);rect(9,0,1,2,0xc6d4da);
        }
        g=img.getGraphics();rect(240,240,16,16,0xffffff); // solid texel for SCP-310
        ImageIO.write(img,"png",new File("out/scp_beta.png"));
    }
}
