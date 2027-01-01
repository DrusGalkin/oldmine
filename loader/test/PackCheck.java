import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import net.minecraft.launchwrapper.VanillaTweaker;

public final class PackCheck {
    private static void check(boolean ok,String message) {
        if(!ok) throw new AssertionError(message);
    }
    private static ev craft(int id,int count,int... grid) {
        int[] slots=new int[9];
        Arrays.fill(slots,-1);
        System.arraycopy(grid,0,slots,0,grid.length);
        ev result=dw.a().a(slots);
        check(result!=null && result.c==id && result.a==count,"Recipe "+id+" got "+(result==null?"null":result.c+" x"+result.a));
        return result;
    }
    private static void icons() throws Exception {
        Set<Integer> used=new HashSet<>();
        for(boolean terrain:new boolean[]{true,false}) {
            try(InputStream in=AlphaTextures.open(ey.class,terrain?"/terrain.png":"/gui/items.png")) {
                BufferedImage image=ImageIO.read(in);
                for(int id:LoaderItems.labels.keySet()) if ((id<256)==terrain) {
                    int slot=terrain ? ly.n[id].bb : new ev(id,1).b();
                    int alpha=0;
                    for(int i=0;i<256;i++) alpha|=image.getRGB(slot%16*16+i%16,slot/16*16+i/16)>>>24;
                    check(alpha!=0,"Empty texture "+id+" slot "+slot);
                    if(!terrain && id<5000) check(used.add(slot),"Duplicate item icon "+id);
                }
            }
        }
    }
    public static void main(String[] args) throws Exception {
        File game=VanillaTweaker.gameDir;
        FourMods.load(game);
        cpw.mods.fml.common.registry.TickRegistry.client(true);
        cpw.mods.fml.common.registry.TickRegistry.client(false);
        System.out.println("PASS first client tick callbacks");
        String phase=System.getProperty("oldmine.phase");
        boolean write=phase.equals("write");
        check(LoaderItems.labels.size()==59,"Unexpected content count "+LoaderItems.labels.size());
        icons();
        if (write && Boolean.getBoolean("oldmine.gl")) PackGL.run();
        System.out.println("PASS nonempty icons for all four mods");
        Path saves=game.toPath().resolve("saves");
        Tutorial.prepare(saves);
        cn world=new cn(saves.toFile(),"Tutorial",11812010L);
        int x=world.o,y=world.p,z=world.q;
        oa swordSign=(oa)world.b(x+3,y,z-4);
        check("два блока,".equals(swordSign.a[2]),"Incorrect Realmite sword hint");
        int n=0;
        for(List<Integer> group:LoaderItems.groups.values()) {
            for(int start=0;start<group.size();start+=27) {
                fe box=(fe)world.b(x-8+4*n++,y,z+5);
                for(int i=start;i<Math.min(start+27,group.size());i++)
                    check(box.c(i-start).c==group.get(i),"Tutorial slot "+i);
            }
        }
        check(n==5,"Tutorial chests");
        System.out.println("PASS 59 entries in five tutorial chests");
        ev dirt=craft(103,1,3,3,3,3,3,3,3,3,3);
        craft(3,9,103);
        ev chocolate=craft(3267,2,3268,3268);
        ev sheep=craft(17866,1,48,265,48,265,35,265,48,265,48);
        ev metal=craft(114,1,5425,5425,5425,5425,5425,5425,5425,5425,5425);
        ev sword=craft(5333,1,-1,114,-1,-1,114,-1,-1,280,-1);
        check(sword.a().a((kh)null)==6,"Realmite sword");
        System.out.println("PASS four-mod crafting and Realmite sword damage");
        fe kit=(fe)world.b(x-1,y,z-3);
        if(write) {
            dm player=new dm(world);
            player.E=5;
            chocolate.a(world,player);
            check(player.E==9 && chocolate.a==1,"Chocolate healing");
            check(craft(17866,1,52,35).a(player,world,x+6,y-1,z,1),"Place sheep spawner");
            check(new ev(103,1).a(player,world,x+8,y-1,z,1),"Place compacted dirt");
            ke furnace=(ke)world.b(x+2,y,z-3);
            furnace.a(0,new ev(113,1));
            furnace.a(1,new ev(263,1));
            for(int i=0;i<200;i++) furnace.b();
            check(furnace.c(2)!=null && furnace.c(2).c==5425,"Realmite smelting");
            world.d(x+4,y,z-3,61);
            ke batch=(ke)world.b(x+4,y,z-3);
            batch.a(0,new ev(106,2));
            batch.a(1,new ev(102,1));
            for(int i=0;i<200;i++) batch.b();
            check(batch.c(2)!=null && batch.c(2).c==20 && batch.c(2).a==9,"Nine glass per compacted sand");
            batch.a(2,new ev(20,56));
            for(int i=0;i<200;i++) batch.b();
            check(batch.c(0).a==1 && batch.c(2).a==56,"Overfilled furnace");
            batch.a(2,new ev(20,55));
            for(int i=0;i<200;i++) batch.b();
            check(batch.c(0)==null && batch.c(2).a==64,"Exact furnace limit");
            batch.a(0,new ev(104,1));
            batch.a(2,null);
            for(int i=0;i<200;i++) batch.b();
            check(batch.c(2).c==1 && batch.c(2).a==4,"Four stone per compressed cobble");
            System.out.println("PASS compressed coal, multi-output smelting, overflow guard and exact stack limit");
            ev[] results={dirt,chocolate,sheep,metal,sword};
            for(int i=0;i<results.length;i++) kit.a(15+i,results[i]);
            world.a(true,null);
        } else {
            int[] ids={103,3267,17866,114,5333};
            for(int i=0;i<ids.length;i++) check(kit.c(15+i).c==ids[i] && kit.c(15+i).a==1,"Saved craft "+i);
            check(world.a(x+8,y,z)==103,"Saved compacted dirt");
            check("Sheep".equals(((bd)world.b(x+6,y,z)).b),"Saved sheep spawner");
            check(((ke)world.b(x+2,y,z-3)).c(2).c==5425,"Saved furnace");
        }
        System.out.println("PASS four mods "+phase+" using LaunchWrapper");
        Files.createFile(game.toPath().resolve(phase+".ok"));
    }
}
