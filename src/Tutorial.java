import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import net.minecraft.client.Minecraft;

/** A dedicated save outside the five numbered slots. Build once, then use normal Alpha saves. */
public final class Tutorial {
    static String saveName() {
        return LoaderItems.groups.containsKey("DivineRPG") && LoaderItems.groups.get("DivineRPG").size()>=619
                ? "Tutorial617" : "Tutorial";
    }
    public static void click(bh menu, fk button) {
        if (button.d != 3) return;
        Minecraft game = menu.b;
        try {
            prepare(new File(Minecraft.b(), "saves").toPath());
        } catch (Exception ex) {
            ex.printStackTrace();
            button.c = "Ошибка мира. См. stderr.log";
            return;
        }
        game.a((bh)null);
        game.b = new ia(game);
        game.b(saveName());
        game.a((bh)null);
    }

    static void prepare(Path saves) throws IOException {
        Files.createDirectories(saves);
        Path level = saves.resolve(saveName());
        if (Files.isRegularFile(level.resolve("level.dat"))) return;
        if (Files.exists(level)) throw new IOException("Incomplete tutorial save: " + level);
        Path staging = Files.createTempDirectory(saves, ".tutorial-");
        cn world = new cn(saves.toFile(), staging.getFileName().toString(), 11812010L);
        world.d = false; // Keep the workshop and arena clear of snow.
        new Tutorial(world).build();
        world.a(true, null);
        if (!Files.isRegularFile(staging.resolve("level.dat"))) throw new IOException("Save failed");
        Files.move(staging, level);
    }

    private final cn world;
    private final int x, y, z;
    private Tutorial(cn world) {
        this.world = world;
        x = world.o;
        z = world.q;
        y = Math.max(66, world.e(x,z) + 1);
        world.p = y;
    }
    private void block(int dx, int dy, int dz, int id) { world.a(x+dx, y+dy, z+dz, id); }
    private void sign(int dx, int dz, int rotation, String... text) {
        world.a(x+dx, y, z+dz, 63, rotation);
        oa sign = (oa) world.b(x+dx, y, z+dz);
        for (int i=0; i<text.length; i++) {
            if (text[i].length() > 15) throw new IllegalArgumentException(text[i]);
            sign.a[i] = text[i];
        }
    }
    private fe chest(int dx, int dz) {
        block(dx,0,dz,54);
        return (fe)world.b(x+dx, y, z+dz);
    }
    private void loaderWorkshop(fe kit) {
        int column=0;
        for(java.util.Map.Entry<String,List<Integer>> group:LoaderItems.groups.entrySet()) {
            String title=group.getKey();
            if(title.equals("CompactedBlocks")) title="Сжатые блоки";
            if(title.equals("CraftableSpawners")) title="Спавнеры";
            if(title.equals("Saphir09_Chocolate")) title="Chocolate Mod";
            if(title.length()>15) title=title.substring(0,15);
            List<Integer> ids=group.getValue();
            for(int start=0; start<ids.size(); start+=27) {
                int dx=-8+(column%5)*4, dz=5+(column/5)*4;
                column++;
                fe box=chest(dx,dz);
                for(int n=0;n<27 && start+n<ids.size();n++)
                    box.a(n,new ev(ids.get(start+n),1));
                sign(dx,dz-1,8,title,"Сундук "+(start/27+1),"ПКМ - открыть");
            }
        }
        kit.a(5,new ev(LoaderItems.id("DivineRPG:realmiteIngot"),36));
        kit.a(6,new ev(LoaderItems.id("DivineRPG:realmiteore"),8));
        kit.a(7,new ev(LoaderItems.id("Saphir09_Chocolate:liquidChocolate"),2));
        kit.a(8,new ev(3,18));
        kit.a(9,new ev(48,32));
        kit.a(10,new ev(35,4));
        kit.a(11,new ev(262,32));
        sign(-5,1,8,"OldMine Loader","Групп "+LoaderItems.groups.size(),"За спиной","Сундуков "+column);
        sign(3,-4,0,"Меч реалмита","В центре сверху","два блока,","снизу палка");
        for(int i=-3;i<=3;i+=2) block(i,1,-6,LoaderItems.id("DivineRPG:realmiteore"));
    }

    private void build() {
        boolean mod = ly.n[Realmite.ORE] != null;
        List<Integer> ids = mod ? Divine.exhibits() : java.util.Collections.emptyList();
        int rows = (ids.size()+269)/270;
        int end = 7+rows*4+(ids.isEmpty()?0:15);
        int boxes=0;
        for(List<Integer> group:LoaderItems.groups.values()) boxes+=(group.size()+26)/27;
        if(boxes>0) end=Math.max(end,7+4*((boxes-1)/5));
        // Finish terrain decoration before placing the workshop and arena.
        for (int i=-32; i<=32; i+=16) for (int k=-32; k<=end+32; k+=16)
            world.a(x+i,y,z+k);
        for (int i=-11; i<=11; i++) for (int k=-8; k<=end; k++) {
            for (int j=0; j<7; j++) block(i,j,k,0);
            block(i,-1,k,Math.abs(i)==11 || k==-8 || k==end ? 17 : (Math.abs(i)<=1 ? 4 : 5));
            for (int j=2; j<=6 && world.a(x+i,y-j,z+k)==0; j++) block(i,-j,k,4);
        }
        for (int i : new int[]{-10,10}) for (int k=-7; k<=end; k+=5) {
            block(i,0,k,17); block(i,1,k,17); block(i,2,k,50);
        }
        sign(0,3,8,"Мир обучения","WASD - ходьба","Пробел - прыжок","ПКМ - открыть");
        sign(0,-3,0,"Урок 1","Возьми кирку","из сундука.","ЛКМ - добыча");
        fe kit = chest(-1,-3);
        kit.a(0,new ev(257,1)); kit.a(1,new ev(263,16)); kit.a(2,new ev(280,16));
        kit.a(3,new ev(50,32)); kit.a(4,new ev(5,32));
        block(1,0,-3,58);
        block(2,0,-3,61);
        for (int i=-4; i<=4; i++) {
            block(i,0,-6,1);
            block(i,1,-6,i%2==0 && mod ? Realmite.ORE : 15);
            block(i,2,-6,1);
        }
        sign(-3,-4,0,"Урок 2","Руду в печь,","уголь вниз.","Жди слиток.");
        if (!LoaderItems.groups.isEmpty()) { loaderWorkshop(kit); return; }
        sign(3,-4,0,"Урок 3","Меч на верстаке","2 слитка сверху","палочка снизу");
        if (!mod) return;
        fe tools = chest(-6,-2);
        int[] gear = {Realmite.SWORD,Realmite.AXE,Realmite.PICKAXE,Realmite.SHOVEL,Realmite.HOE,
                Realmite.HELMET,Realmite.CHESTPLATE,Realmite.LEGGINGS,Realmite.BOOTS};
        for (int i=0; i<gear.length; i++) tools.a(i,new ev(gear[i],1));
        tools.a(9,new ev(Realmite.INGOT,35));
        tools.a(10,new ev(Realmite.ORE,8));
        sign(-6,-1,0,"Реалмит","Оружие, броня","и инструменты","в сундуке");
        fe food = chest(6,-2);
        for(int i=0;i<8;i++) food.a(i,new ev(319,1));
        food.a(9,new ev(280,8)); food.a(10,new ev(263,8));
        food.a(11,new ev(Realmite.RAW_SKEWER,1)); food.a(12,new ev(Realmite.SHASHLIK,1));
        block(5,0,-2,58); block(7,0,-2,61);
        sign(5,-1,0,"Шашлык","В столбик:","2 свинины","палочка снизу");
        sign(7,-1,0,"Положи шампур","в печь с углём.","Возьми шашлык.","ПКМ - съесть");
        if (!ids.isEmpty()) {
            sign(2,3,8,"DivineRPG","Иди по дороге","к коллекции","и на арену");
            for(int i=0;i<10;i++) block(i-5,3,-6,86+i);
            int gate=end-13;
            for(int i=-8;i<=8;i++) for(int k=gate;k<=end;k++) {
                if(Math.abs(i)==8 || k==gate || k==end) {
                    if(k==gate && i==0) continue;
                    for(int h=0;h<4;h++) block(i,h,k, h==1 || h==2 ? 20 : 4);
                }
                block(i,4,k,4);
                if(i%4==0 && (k-gate)%4==2) block(i,0,k,50);
            }
            block(0,0,gate,4); block(0,1,gate,4);
            sign(0,gate-1,8,"Арена","Сломай 2 блока","для входа.","Враги сильны!");
            fe summon=chest(-2,gate-1);
            for (int i=0;i<DivineSummon.SKINS.length;i++) summon.a(i,new ev(DivineSummon.FIRST+i,4));
            summon.a(9,new ev(262,64)); summon.a(10,new ev(261,1));
            sign(-2,gate-2,8,"Призыв","Возьми ромб.","ПКМ по полу","внутри арены.");
            sign(2,gate-1,8,"Для боя","выбери режим","сложнее","мирного.");
        }
        for (int n=0; n<ids.size(); n+=27) {
            int index=n/27, column=index%10;
            int dx=(column<5 ? -10 : -8)+column*2;
            int dz=6+index/10*4;
            fe box=chest(dx,dz);
            for (int j=0; j<27 && n+j<ids.size(); j++) box.a(j,new ev(ids.get(n+j),1));
            sign(dx,dz-1,8,"DivineRPG", "Сундук "+(index+1), Divine.label(ids.get(n)));
        }
    }
}
