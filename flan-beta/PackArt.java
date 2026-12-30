import java.io.*;
import java.util.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

// Original 16px silhouettes. Each graphic is drawn inside its own atlas cell.
class PackArt {
    static final int[] teams={0x667454,0x45675d,0x447dda,0xd64443,0x807747,0x80715b,0xd6ac6c,0x647177,0xab9356,0xb7af76,0x67573d};
    static final int ink=0x171b23,steel=0x5d6b79,brass=0xd6943b,wood=0x955637,glass=0x61c3d6;
    static Graphics2D g;
    static void rect(int x,int y,int w,int h,int c){g.setColor(new Color(c));g.fillRect(x,y,w,h);}
    static void bar(int x,int y,int w,int h,int c){
        rect(x,y,w,h,ink);rect(x+1,y+1,w-2,h-2,c);
        rect(x+1,y+1,w-2,1,new Color(c).brighter().getRGB());
    }
    static void gear(int c,int slot){
        switch(slot){
        case 0:bar(2,4,12,8,c);bar(4,2,8,6,c);rect(3,5,10,3,c);rect(1,8,14,2,ink);rect(2,8,12,1,c);break;
        case 1:bar(1,2,14,6,c);bar(3,4,10,10,c);rect(5,2,6,3,ink);rect(5,6,6,2,0x433d37);bar(4,9,4,4,c);bar(8,9,4,4,c);break;
        case 2:bar(3,2,5,12,c);bar(8,2,5,12,c);bar(3,2,10,5,c);rect(6,3,3,2,brass);break;
        default:bar(3,4,4,9,c);bar(9,4,4,9,c);bar(1,10,6,4,c);bar(9,10,6,4,c);
        }
    }
    static void gun(String key,int id,int c,Properties d){
        if(key.contains("binocular")){
            for(int x:new int[]{1,9}){bar(x+1,2,4,10,steel);bar(x,7,6,6,c);rect(x+1,10,4,2,glass);}rect(6,6,4,3,ink);return;
        }
        if(key.contains("knife")||key.contains("axe")||key.equals("crossbow")){
            g.rotate(.72,8,8);bar(6,2,4,14,wood);
            if(key.contains("axe"))bar(3,2,10,6,steel);
            else if(key.contains("knife")){bar(6,0,4,10,0xa9bbc8);bar(4,9,8,3,brass);}
            else{bar(1,4,14,3,wood);rect(7,0,1,11,0xdfd7b4);g.drawLine(1,6,7,10);g.drawLine(14,6,8,10);}
            return;
        }
        boolean pistol=key.matches(".*(desert|m1911|colt|m9$|luger|usp|tt33|webley|jolt|maverick).*");
        boolean launcher=key.matches(".*(bazooka|rpg|piat|panzerschreck).*");
        boolean scoped=key.matches(".*(sniper|barrett|r700|m40|m21|dragunov|longshot).*");
        int stock=d.getProperty("Pack").equals("WW2")||key.startsWith("ak")?wood:c;
        g.rotate(-.43,8,8);
        if(launcher){bar(0,5,16,5,0x627449);bar(0,4,4,7,steel);bar(6,9,3,4,steel);return;}
        if(!pistol){bar(0,6,6,5,stock);bar(10,5,6,3,steel);rect(14,4,1,2,ink);}
        bar(pistol?3:5,8,4,6,stock);
        bar(3,5,pistol?10:9,4,key.contains("gold")?brass:c);
        rect(6,6,2,1,0xc0c8ce);rect(10,4,1,2,ink);
        if(scoped){bar(4,2,7,3,steel);rect(10,3,1,1,glass);}
        if(!pistol&&!scoped){
            if(key.matches(".*(ppsh|dp28|m249|mg42|m60|bren).*"))bar(8,8,5,5,steel);
            else if(id%3!=0)bar(9,8,3,4+id%2,steel);
            else rect(8,9,4,1,ink);
        }
        rect(4+id%6,7,2,1,stock);
    }
    static void draw(Properties d,int id){
        String key=d.getProperty("ShortName").toLowerCase(Locale.ROOT);
        int c=teams[id%teams.length],stripe=Color.HSBtoRGB((id*.618f)%1,.5f,.88f);
        switch(d.getProperty("Kind")){
        case "guns":gun(key,id,d.getProperty("Pack").equals("Nerf")?0xf78a24:0x394550+0x090909*(id%5),d);break;
        case "bullets":
            if(id==8941){g.rotate(.75,8,8);bar(7,1,3,14,wood);bar(6,1,5,4,steel);break;}
            if(!d.getProperty("Explosion","0").equals("0")){
                g.rotate(.5,8,8);bar(6,1,4,14,steel);bar(5,3,6,8,0x63764d);rect(6,4,4,2,0xe57940);break;
            }
            int size=Integer.parseInt(d.getProperty("RoundsPerItem","1"));
            if(size>=35){bar(4,1,8,6,steel);bar(2,5,12,9,0x373f4c);bar(5,7,6,5,stripe);}
            else{
                int h=size>10?11:8;
                for(int i=4;i<12;i+=3)bar(i,14-h,3,6,brass);
                bar(4,17-h,9,h-2,steel);rect(5,18-h,7,2,stripe);rect(6,21-h,1,2,ink);
            }break;
        case "armorFiles":gear(teams[Integer.parseInt(d.getProperty("Team"))],Integer.parseInt(d.getProperty("Slot")));break;
        case "parts":
            if(key.contains("engine")||key.contains("piston")){
                bar(2,5,12,8,steel);for(int x=3;x<14;x+=4)bar(x,2,3,8,c);rect(3,11,10,1,brass);
            }else if(key.contains("propeller")||key.equals("spring")){
                g.rotate(.6,8,8);bar(6,0,4,16,key.contains("wood")?wood:steel);bar(0,6,16,4,steel);bar(6,6,4,4,brass);
            }else if(key.contains("wing")||key.contains("barrel")||key.contains("tail")){
                g.rotate(-.5,8,8);bar(0,5,16,key.contains("barrel")?4:6,key.contains("wood")?wood:steel);
                rect(4,6,2,3,stripe);rect(11,6,1,3,ink);
            }else if(key.contains("wheel")||key.contains("track")){
                bar(2,3,12,10,0x272d38);bar(5,5,6,6,steel);rect(7,7,2,2,ink);
            }else{
                bar(5,2,6,6,steel);bar(2,5,12,9,c);bar(4,7,8,5,0x374151);rect(5,8,6,2,key.contains("cockpit")?glass:stripe);
            }break;
        case "boxes":bar(1,4,14,10,c);bar(1,3,14,5,c);bar(6,6,4,5,brass);rect(3,11,10,1,ink);break;
        case "planes":g.rotate(.56,8,8);bar(6,0,5,16,c);bar(0,5,16,4,c);bar(4,12,9,3,c);rect(7,3,3,3,glass);break;
        case "vehicles":case "aaguns":
            bar(1,8,14,5,c);bar(4,4,8,6,c);bar(2,11,4,4,steel);bar(10,11,4,4,steel);
            if(id==9030||id==9031)rect(7,5,4,3,glass);else bar(8,4,8,3,steel);break;
        default:
            if(id<9037){bar(2,6,4,9,wood);bar(10,6,4,9,wood);bar(0,3,16,5,c);}
            else if(id<=9040){g.rotate(.7,8,8);bar(7,0,3,16,wood);bar(6,1,5,5,stripe);}
            else if(id==9041){bar(3,1,3,14,wood);bar(5,2,10,7,0xd4503c);}
            else{bar(1,2,14,12,steel);bar(3,4,10,8,ink);bar(6,5,4,6,stripe);}
        }
    }
    static void generate(File output)throws Exception{
        for(String row:java.nio.file.Files.readAllLines(new File("pack/catalog.tsv").toPath())){
            Properties d=new Properties();d.load(new StringReader(row.replace('\t','\n')));
            int id=Integer.parseInt(d.getProperty("ItemID")),slot=id-8800;
            String kind=d.getProperty("Kind");
            if(kind.equals("guns")||kind.equals("aaguns")){
                File file=new File("original/"+d.getProperty("Pack")+" Pack/icons",d.getProperty("Icon")+".png");
                BufferedImage icon=ImageIO.read(file);
                if(icon==null||icon.getWidth()!=16||icon.getHeight()!=16)throw new IOException("Invalid icon: "+file);
                Icons.copy(icon,0,id);
                continue;
            }
            g=Icons.img.getSubimage(slot%16*16,slot/16*16,16,16).createGraphics();draw(d,id);g.dispose();
        }
        for(int team=0;team<teams.length;team++)for(int layer=1;layer<=2;layer++){
            BufferedImage skin=new BufferedImage(64,32,2);g=skin.createGraphics();int c=teams[team];
            rect(0,0,64,32,c);
            Random rng=new Random(team);
            for(int i=0;i<96;i++)rect(rng.nextInt(64),rng.nextInt(32),3,2,new Color(c).darker().getRGB());
            rect(0,12,32,4,ink);rect(8,11,8,5,0x000000);rect(16,28,24,2,ink);
            rect(23,28,3,2,brass);bar(20,22,4,5,c);bar(25,22,4,5,c);rect(40,23,16,2,0xd0b577);
            if(layer==1)rect(0,29,16,3,ink);
            g.dispose();
            for(int x=8;x<16;x++)for(int y=11;y<16;y++)skin.setRGB(x,y,0);
            ImageIO.write(skin,"png",new File(output,"team"+team+"_"+layer+".png"));
        }
    }
}
