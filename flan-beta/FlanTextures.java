import static org.lwjgl.opengl.GL11.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Stream;
import java.util.zip.*;
import javax.imageio.ImageIO;
import javax.imageio.stream.MemoryCacheImageInputStream;
import net.minecraft.client.Minecraft;

// Local pack overlays. Never unpack archives or load classes from content packs.
final class FlanTextures {
    final Map<String,List<String>> names=new HashMap<>();
    final Map<String,BufferedImage> art=new HashMap<>();
    FlanTextures(){
        for(mod_FlanBeta.Def d:mod_FlanBeta.catalog.values()){
            String icon=d.getProperty("Icon",d.getProperty("SideTexture"));
            if(icon!=null)add(icon,""+(d.number("ItemID")-8800));
            String armor=d.getProperty("ArmourTexture");
            if(armor!=null)for(int layer=1;layer<=2;layer++)
                add(armor+"_"+layer,"team"+d.number("Team")+"_"+layer);
        }
    }
    void add(String name,String dest){
        String key=name.toLowerCase(Locale.ROOT)+".png";
        List<String> list=names.computeIfAbsent(key,k->new ArrayList<>());
        if(!list.contains(dest))list.add(dest);
    }
    String key(String path){
        String name=path.replace('\\','/').toLowerCase(Locale.ROOT);
        name=name.substring(name.lastIndexOf('/')+1);
        return names.containsKey(name)?name:null;
    }
    void read(String name,InputStream input)throws IOException{
        byte[] bytes=new byte[131072];
        int used=0;
        while(used<bytes.length){
            int n=input.read(bytes,used,bytes.length-used);
            if(n<0)break;
            used+=n;
        }
        if(used<33||used==bytes.length)return;
        DataInputStream header=new DataInputStream(new ByteArrayInputStream(bytes));
        if(header.readLong()!=0x89504e470d0a1a0aL||header.readInt()!=13||header.readInt()!=0x49484452)return;
        int w=header.readInt(),h=header.readInt();
        if(!(w==16&&h==16||w==64&&h==32||w==128&&h==64))return;
        BufferedImage image=ImageIO.read(new MemoryCacheImageInputStream(new ByteArrayInputStream(bytes,0,used)));
        if(image!=null)for(String dest:names.get(name))
            if(dest.startsWith("team")==(w!=16))art.put(dest,image);
    }
    void file(Path path){
        try{
            if(path.toString().toLowerCase(Locale.ROOT).endsWith(".zip")){
                try(ZipFile zip=new ZipFile(path.toFile())){
                    Enumeration<? extends ZipEntry> entries=zip.entries();
                    while(entries.hasMoreElements()){
                        ZipEntry e=entries.nextElement();
                        String name=key(e.getName());
                        if(name==null||e.getSize()>131072)continue;
                        try(InputStream in=zip.getInputStream(e)){read(name,in);}
                        catch(IOException|RuntimeException bad){System.err.println("FlanBeta PNG: "+e.getName());}
                    }
                }
            }else{
                String name=key(path.toString());
                if(name!=null)try(InputStream in=Files.newInputStream(path)){read(name,in);}
            }
        }catch(IOException|RuntimeException bad){System.err.println("FlanBeta: "+path+" "+bad);}
    }
    void scan(Path root)throws IOException{
        if(!Files.isDirectory(root))return;
        try(Stream<Path> files=Files.walk(root,12)){
            files.filter(p->Files.isRegularFile(p,LinkOption.NOFOLLOW_LINKS)).sorted().forEach(this::file);
        }
    }
    int apply(BufferedImage sheet){
        int count=0;
        for(Map.Entry<String,BufferedImage> entry:art.entrySet()){
            if(entry.getKey().startsWith("team"))continue;
            int slot=Integer.parseInt(entry.getKey());
            sheet.setRGB(slot%16*16,slot/16*16,16,16,entry.getValue().getRGB(0,0,16,16,null,0,16),0,16);
            count++;
        }
        return count;
    }
    static void load(Minecraft mc){
        try{
            FlanTextures packs=new FlanTextures();
            packs.scan(new File(Minecraft.b(),"Flan").toPath());
            if(packs.art.isEmpty())return;
            String path=mod_FlanBeta.SHEET;
            try(InputStream in=FlanTextures.class.getResourceAsStream(path)){
                BufferedImage sheet=ImageIO.read(in);
                int count=packs.apply(sheet);
                if(count>0)mc.p.a(sheet,mc.p.b(path));
                for(Map.Entry<String,BufferedImage> e:packs.art.entrySet())
                    if(e.getKey().startsWith("team"))mc.p.a(e.getValue(),mc.p.b("/flanbeta/"+e.getKey()+".png"));
                System.out.println("FlanBeta local PNG: "+count+" icons, "+(packs.art.size()-count)+" armor layers");
            }
        }catch(IOException|RuntimeException bad){System.err.println("FlanBeta local PNG: "+bad);}
    }
    static void scope(Minecraft mc,int id){
        String name;
        switch(id){
            case 8806:case 8809:case 8818:case 8820:case 8825:name="modernScope";break;
            case 8807:name="modernBinoculars";break;
            case 8833:name="longshotScope";break;
            case 8844:name="ww2Binoculars";break;
            case 8850:case 8853:case 8859:case 8865:case 8871:name="ww2Scope";break;
            default:return;
        }
        za size=new za(mc.z,mc.d,mc.e);
        float h=size.b(),left=size.a()/2f-2*h,right=left+4*h;
        glPushAttrib(GL_ALL_ATTRIB_BITS);
        try{
            glEnable(GL_BLEND);glEnable(GL_TEXTURE_2D);
            glDisable(GL_ALPHA_TEST);glDisable(GL_LIGHTING);glDisable(GL_DEPTH_TEST);
            glDepthMask(false);glBlendFunc(GL_SRC_ALPHA,GL_ONE_MINUS_SRC_ALPHA);
            glColor4f(1,1,1,1);
            glBindTexture(GL_TEXTURE_2D,mc.p.b("/flanbeta/"+name+".png"));
            glBegin(GL_QUADS);
            glTexCoord2f(0,0);glVertex2f(left,0);
            glTexCoord2f(0,1);glVertex2f(left,h);
            glTexCoord2f(1,1);glVertex2f(right,h);
            glTexCoord2f(1,0);glVertex2f(right,0);
            glEnd();
        }finally{glPopAttrib();}
    }
}
