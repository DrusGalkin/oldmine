import java.awt.image.BufferedImage;
import java.io.*;
import java.util.*;
import javax.imageio.ImageIO;

/** Free positive block IDs in Alpha. Keep this table append-only for saved worlds. */
final class DivineBlocks {
    private static final String[] KEYS = {
        "bloodGemOre","arlemiteore","rupeeore","netheriteore","serenityOre","azuriteOre",
        "energyOre","mythilOre","denseOre","arcanaOre","realmite","rupeeBlock","arlemiteBlock",
        "netheriteBlock","serenityBlock","azuriteBlock","energyBlock","mythilBlock","denseBlock",
        "arlemitebricks","obsidianblock","realmitebricks","ancientbricks","netheritebricks",
        "milkstone","aquatonicbricks","lavabricks","goldbricks","lapisbricks","redstonebricks",
        "ironbricks","darkbricks","milkstonebricks","redsandstone","purplebricks","pinkbricks",
        "enderBricks","diamondBricks","twilightStone","dungeonBricks","purplestone"
    };
    private static final int[] TILES = {60,35,34,77,133,129,130,131,132,91,72,57,95,158,
        113,114,115,116,117,53,55,56,58,81,112,109,107,137,138,139,136,135,169,174,206,207,
        116,188,128,93,202};
    private static final Map<String,Integer> ids=new LinkedHashMap<>();
    private static final String[] NAMES = {
        "Руда кровавого камня","Арлемитовая руда","Рупиевая руда","Незеритовая руда",
        "Дравитовая руда","Азуритовая руда","Увитовая руда","Мифриловая руда","Авгитовая руда","Руда Арканы",
        "Блок реалмита","Блок рупии","Блок арлемита","Блок незерита","Блок дравита","Блок азурита",
        "Блок увита","Блок мифрила","Блок авгита","Арлемитовые кирпичи","Обсидиановый блок",
        "Реалмитовые кирпичи","Древние кирпичи","Незеритовые кирпичи","Молочный камень",
        "Водные кирпичи","Лавовые кирпичи","Золотые кирпичи","Лазуритовые кирпичи","Кирпичи из красной пыли",
        "Железные кирпичи","Тёмные кирпичи","Молочные кирпичи","Красный песчаник","Фиолетовые кирпичи",
        "Розовые кирпичи","Кирпичи Края","Алмазные кирпичи","Сумеречный камень","Кирпичи подземелья","Пурпурный камень"
    };
    static String name(int id) {
        if(!ids.containsValue(id)) return null;
        return NAMES[id<100?id-86:id-87];
    }
    static void register() {
        for(int i=0;i<KEYS.length;i++) {
            int id=i<14 ? 86+i : 87+i;
            if(ly.n[id]!=null || di.c[id]!=null) throw new IllegalStateException("Block conflict "+id);
            new gw(id,tile(i)).c(i<10?4F:2F).b(5F).a(ly.i);
            new av(id-256);
            ids.put(KEYS[i],id);
        }
    }
    static boolean ore(int id) { return !ids.isEmpty() && id>=86 && id<=95; }
    static int lookup(String key) { return ids.getOrDefault(key,-1); }
    static Collection<Integer> all() { return ids.values(); }
    private static int tile(int i) { return i<32 ? 132+i : 133+i; }
    static void paint(BufferedImage target) throws IOException {
        if(ids.isEmpty()) return;
        Map<Integer,BufferedImage> atlases=new HashMap<>();
        for(int i=0;i<KEYS.length;i++) {
            int sheet=i==9 || i==39 ? 3 : (i>=4 && i<=8 || i>=14 && i<=18 || i==38) ? 2 : i==40 ? 1 : 0;
            if(!atlases.containsKey(sheet)) {
                String path="/Xolovon"+(sheet==0?"":sheet)+".png";
                try(InputStream in=Divine.image(path)) { atlases.put(sheet,ImageIO.read(in)); }
            }
            BufferedImage src=atlases.get(sheet);
            int raw=TILES[i], dest=tile(i);
            for(int y=0;y<16;y++) for(int x=0;x<16;x++)
                target.setRGB(dest%16*16+x,dest/16*16+y,src.getRGB(raw%16*32+2*x,raw/16*32+2*y));
        }
    }
    static void generate(ga chunk) {
        if(ids.isEmpty()) return;
        Random r=new Random(chunk.d.u+chunk.j*341873128712L+chunk.k*132897987541L);
        for(int ore=86;ore<=95;ore++) {
            int x=1+r.nextInt(13),z=1+r.nextInt(13),y=5+r.nextInt(24);
            for(int n=0;n<3;n++) {
                int index=((x+n%2)<<11)|((z+n/2)<<7)|y;
                if(chunk.b[index]==1) chunk.b[index]=(byte)ore;
            }
        }
    }
}
