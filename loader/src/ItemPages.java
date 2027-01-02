import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.*;
import java.io.*;
import javax.imageio.ImageIO;

/** Alpha uses the low eight bits for UVs. Select a separate sheet before drawing each stack. */
public final class ItemPages {
    private static final Map<Integer,String> paths=new HashMap<>();
    private static final Map<String,BufferedImage> pages=new LinkedHashMap<>();
    public static String texture(ev stack) {
        return paths.getOrDefault(stack.c,"/gui/items.png");
    }
    static InputStream open(String path) throws IOException {
        BufferedImage page=pages.get(path);
        if (page==null) return null;
        ByteArrayOutputStream data=new ByteArrayOutputStream();
        ImageIO.write(page,"png",data);
        return new ByteArrayInputStream(data.toByteArray());
    }
    public static int allocate(int id,String name,String kind) {
        int n=paths.size(),tile=n%256;
        String path="/oldmine/items-"+(n/256)+".png";
        if (paths.putIfAbsent(id,path)!=null) throw new IllegalArgumentException("Duplicate icon "+id);
        BufferedImage atlas=pages.computeIfAbsent(path,p->new BufferedImage(256,256,BufferedImage.TYPE_INT_ARGB));
        draw(atlas.getSubimage(tile%16*16,tile/16*16,16,16),name,kind,id);
        return tile;
    }

    // Original, procedurally shaded silhouettes for class-only packs.
    private static void draw(BufferedImage icon,String name,String kind,int id) {
        String key=name.toLowerCase(Locale.ROOT);
        String material=key.replaceFirst("(helmet|head|body|chest|legs|boots|pickaxe|axe|sword|blade|shovel|hoe|bow|ingot|gem|shard).*","");
        float hue=Math.floorMod(material.hashCode(),360)/360f;
        boolean[][] mask=new boolean[16][16];
        for (int y=1;y<15;y++) for (int x=1;x<15;x++) {
            int dx=Math.abs(2*x-15),dy=Math.abs(2*y-15),d=Math.abs(x+y-15);
            boolean on;
            switch(kind) {
                case "helmet": on=y>=3 && y<=12 && dx<=11 && dx+y>=6 && (y<=7 || dx>=9); break;
                case "chest": on=y<=13 && (dx<=9 || y<7) && (dx>=5 || y>4); break;
                case "legs": on=dx<=9 && y>=2 && (y<=5 || dx>=5); break;
                case "boots": on=y>=5 && y<=13 && dx>=3 && (dx<=9 || y>=11); break;
                case "sword": on=d<=1 || (d<=2 && x>=7 && x<14) || Math.abs(y-x-4)<=1 && d<=6; break;
                case "pick": on=d<=1 && x<12 || Math.abs(y-x+5)<=1 && d<=8 || (y==2 && x>=4 && x<=8) || (x==13 && y>=7 && y<=11); break;
                case "axe": on=d<=1 || x>=7 && y<=7 && d<=4 && x-y<=9; break;
                case "shovel": on=d<=1 || x>=8 && y<=7 && d<=3 && x-y<=10; break;
                case "hoe": on=d<=1 || y<=4 && x>=5 && x<=12 && y>=2; break;
                case "bow": on=x==4 || Math.abs(2*x+dy-23)<=1 || (y==8 && x>4); break;
                case "food": on=dx*dx+dy*dy<=105 || (y<=3 && x>=8 && x<=11); break;
                default:
                    if (key.contains("staff") || key.contains("wand")) on=d<=1 || Math.abs(x-11)+Math.abs(y-4)<=3;
                    else if (key.contains("ingot") || key.contains("bar")) on=dy<=7 && dx+dy<=17;
                    else if (key.contains("arrow")) on=d==0 || x>=11 && y<=4 && x-y>=9;
                    else if (key.contains("disc") || key.contains("coin")) on=dx*dx+dy*dy<=146;
                    else if (key.contains("shard")) on=d<=2 && x>=3 && x<14 || d<=4 && x>=5 && x<=8;
                    else on=dx+dy<=14 && dx<=11 && dy<=13;
            }
            mask[x][y]=on;
        }
        for (int x=1;x<15;x++) for (int y=1;y<15;y++) if (mask[x][y]) {
            for(int i=-1;i<=1;i++) for(int j=-1;j<=1;j++)
                if (!mask[x+i][y+j]) icon.setRGB(x+i,y+j,0xff1a1526);
            float light=!mask[x][y-1] ? 1f : !mask[x][y+1] ? .44f : x+y<13 ? .91f : .69f;
            float saturation=light==1f ? .26f : .55f+(id%9)*.036f;
            icon.setRGB(x,y,Color.HSBtoRGB(hue,saturation,light));
        }
    }
}
