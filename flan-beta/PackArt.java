import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import java.util.Properties;
import javax.imageio.ImageIO;

final class PackArt {
    static final String[] skins={"BF109","Camel","Fokker","Lancaster","Mustang","Spitfire",
        "Biplane","TwoSeaterBiplane","Jeep","kubelwagen","Panzer","Sherman"};

    static void copy(File pack,String source,File output,String name)throws IOException{
        Files.copy(new File(pack,source+".png").toPath(),new File(output,name+".png").toPath(),
            StandardCopyOption.REPLACE_EXISTING);
    }

    static void generate(File output)throws Exception{
        for(String row:Files.readAllLines(Paths.get("pack/catalog.tsv"))){
            Properties d=new Properties();
            d.load(new StringReader(row.replace('\t','\n')));
            int id=Integer.parseInt(d.getProperty("ItemID"));
            if("core".equals(d.getProperty("Kind")))continue;
            File pack=new File("original/"+d.getProperty("Pack")+" Pack");
            String icon=d.getProperty("Icon",d.getProperty("SideTexture"));
            File file=new File(pack,"icons/"+icon+".png");
            BufferedImage image=ImageIO.read(file);
            if(image==null||image.getWidth()!=16||image.getHeight()!=16)throw new IOException("Invalid icon "+file);
            Icons.copy(image,0,id);
            if(d.containsKey("ArmourTexture")){
                String layer="2".equals(d.getProperty("Slot"))?"_2":"_1";
                copy(pack,"armor/"+d.getProperty("ArmourTexture")+layer,output,"team"+d.getProperty("Team")+layer);
            }
            if(id>=9022&&id<=9033)copy(pack,"skins/"+skins[id-9022],output,"ride"+id);
        }
        copy(new File("original/Modern Weapons Pack"),"gui/scope",output,"modernScope");
        copy(new File("original/Modern Weapons Pack"),"gui/Binoculars",output,"modernBinoculars");
        copy(new File("original/WW2 Pack"),"gui/scope",output,"ww2Scope");
        copy(new File("original/WW2 Pack"),"gui/Binoculars",output,"ww2Binoculars");
        copy(new File("original/Nerf Pack"),"gui/LongshotScope",output,"longshotScope");
    }
}
