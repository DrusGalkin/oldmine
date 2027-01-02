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
        Set<String> used=new HashSet<>();
        Map<String,BufferedImage> cache=new HashMap<>();
        for(int id:LoaderItems.labels.keySet()) {
            ev stack=new ev(id,1);
            String path=id<256 ? "/terrain.png" : ItemPages.texture(stack);
            if(!cache.containsKey(path)) try(InputStream in=AlphaTextures.open(ey.class,path)) {
                cache.put(path,ImageIO.read(in));
            }
            BufferedImage image=cache.get(path);
            int slot=id<256 ? ly.n[id].bb : stack.b();
            int alpha=0;
            for(int i=0;i<256;i++) alpha|=image.getRGB(slot%16*16+i%16,slot/16*16+i/16)>>>24;
            check(alpha!=0,"Empty texture "+id+" slot "+slot);
            if(id>=256) check(used.add(path+":"+slot),"Duplicate item icon "+id);
        }
        check(cache.size()==5,"Expected terrain, vanilla and three extra sheets");
        Class.forName("ab");
        Class.forName("jh");
    }
    private static void registered(String key,int count) {
        check(Integer.valueOf(count).equals(FourMods.registrations.get(key)),
                "Unexpected DivineRPG "+key+": "+FourMods.registrations);
    }
    private static void tickPlayer(cn world) {
        dm player=new dm(world);
        AlphaClient.View view=AlphaClient.view;
        String[] parts={"Boots","Legs","Body","Head"};
        for (int step=0;step<6;step++) {
            if (step>=1 && step<=4)
                player.b.b[step-1]=new ev(LoaderItems.id("DivineRPG:realmite"+parts[step-1]),1);
            if (step==5) player.b.b[0]=null;
            view.sync(world,player,false);
            for (int i=0;i<4;i++) check(view.armor(i)==(player.b.b[i]==null ? 0 : player.b.b[i].c),"Armor slot "+i);
            int before=view.speedUpdates();
            cpw.mods.fml.common.registry.TickRegistry.client(true);
            cpw.mods.fml.common.registry.TickRegistry.client(false);
            check(view.speedUpdates()==before+1,"Expected original DivineRPG equipment callback");
        }
        view.sync(null,null,true);
        check(view.armor(3)==0,"Stale player after disconnect");
        System.out.println("PASS DivineRPG client ticks with empty, partial, full and removed armor");
    }
    private static void dimensionProviders(List<String> rows) throws Exception {
        ClassLoader classes=FourMods.divineClasses;
        Class<?> manager=classes.loadClass("net.minecraftforge.common.DimensionManager");
        Class<?> base=classes.loadClass("aaq");
        Set<Integer> dimensions=new HashSet<>();
        for (String line:rows) {
            if (!line.startsWith("Измерение\t")) continue;
            String[] fields=line.split("\t",-1);
            int id=Integer.parseInt(fields[1]);
            Object provider=manager.getMethod("createProviderFor",int.class).invoke(null,id);
            String name=(String)base.getMethod("l").invoke(provider);
            base.getMethod("b").invoke(provider);
            Object biome=base.getMethod("getBiomeGenForCoords",int.class,int.class).invoke(provider,-16,48);
            check(biome!=null,"Missing biome for "+name);
            check(base.getField("h").getInt(provider)==id && provider.getClass().getName().equals(fields[3]) &&
                    name!=null && !name.isEmpty(),"Invalid world provider "+id);
            dimensions.add(id);
        }
        check(dimensions.size()==8,"Dimension provider count");
        System.out.println("PASS eight DivineRPG dimension providers and biome lookups without opening worlds");
    }
    private static void furnaceContainer() throws Exception {
        ClassLoader classes=FourMods.divineClasses;
        String base="xolova.blued00r.divinerpg.";
        Class<?> furnace=classes.loadClass(base+"entities.tileentities.TileEntityCoalStoneFurnace");
        Class<?> container=classes.loadClass(base+"containers.ContainerCoalStoneFurnace");
        Class<?> inventory=classes.loadClass("qw"), actor=classes.loadClass("qx");
        Class<?> stack=classes.loadClass("ur"), tag=classes.loadClass("bq");
        Object tile=furnace.getConstructor().newInstance();
        Object player=actor.getConstructor().newInstance();
        Object bag=inventory.getConstructor(actor).newInstance(player);
        Object screen=container.getConstructor(inventory,furnace).newInstance(bag,tile);
        List<?> slots=(List<?>)container.getField("c").get(screen);
        check(slots.size()==39,"3 furnace slots plus 36 player slots");
        Object ingots=stack.getConstructor(int.class,int.class,int.class).newInstance(5425,7,0);
        Class<?> slot=classes.loadClass("sr");
        check(!(Boolean)slot.getMethod("a",stack).invoke(slots.get(2),ingots),"Writable output");
        slot.getMethod("c",stack).invoke(slots.get(0),ingots);
        Object split=furnace.getMethod("a",int.class,int.class).invoke(tile,0,2);
        check(stack.getField("a").getInt(split)==2,"Furnace inventory split");
        furnace.getField("furnaceCookTime").setInt(tile,81);
        furnace.getField("l").setInt(tile,-17);
        Object data=tag.getConstructor().newInstance();
        furnace.getMethod("b",tag).invoke(tile,data);
        Object restored=furnace.getConstructor().newInstance();
        furnace.getMethod("a",tag).invoke(restored,data);
        Object saved=furnace.getMethod("a",int.class).invoke(restored,0);
        check(stack.getField("c").getInt(saved)==5425 && stack.getField("a").getInt(saved)==5,
                "Original furnace NBT stack");
        check(furnace.getField("furnaceCookTime").getInt(restored)==81 &&
                furnace.getField("l").getInt(restored)==-17,"Furnace progress and coordinates");
        System.out.println("PASS original DivineRPG CoalStoneFurnace container, slot split and NBT round trip");
    }
    private static void fixture(Path game,String archive,String prefix,String name) throws Exception {
        Path mods=Files.createDirectories(game.resolve("mods"));
        try (java.util.jar.JarOutputStream jar=new java.util.jar.JarOutputStream(
                Files.newOutputStream(mods.resolve(archive),StandardOpenOption.CREATE_NEW))) {
            jar.putNextEntry(new java.util.jar.JarEntry(prefix+name+".class"));
            Files.copy(game.getParent().resolve("fixtures/"+name+".class"),jar);
            jar.closeEntry();
            if (!prefix.isEmpty()) {
                jar.putNextEntry(new java.util.jar.JarEntry(prefix+"sample.png"));
                BufferedImage icon=new BufferedImage(16,16,BufferedImage.TYPE_INT_ARGB);
                icon.setRGB(8,8,0xff246abc);
                ImageIO.write(icon,"png",jar);
                jar.closeEntry();
            }
        }
    }
    private static void extended(Path game) throws Exception {
        int sample=LoaderItems.id("FixtureBase:sample"), block=LoaderItems.id("FixtureAddon:sampleBlock");
        check(LoaderItems.labels.size()==667 && sample==12000 && block==115,"New mod IDs");
        craft(block,1,sample,sample);
        check(AlphaContent.furnace(block)==sample,"Cross-mod smelting");
        icons();
        int tile=new ev(sample,1).b();
        try (InputStream stream=AlphaTextures.open(ey.class,"/gui/items.png")) {
            check(ImageIO.read(stream).getRGB(tile%16*16+8,tile/16*16+8)==0xff246abc,"Nested texture");
        }
        Path saves=game.resolve("extended-saves");
        Tutorial.prepare(saves);
        cn world=new cn(saves.toFile(),"Tutorial617",11812010L);
        int n=0;
        for(List<Integer> group:LoaderItems.groups.values()) for(int i=0;i<group.size();i+=27,n++) {
            fe box=(fe)world.b(world.o-8+(n%5)*4,world.p,world.q+5+(n/5)*4);
            check(box.c(0).c==group.get(i),"Extended tutorial row");
        }
        check(n==29,"Dynamic chest layout");
        System.out.println("PASS two discovered archives, typed dependency, item, block, texture, crafting, smelting and 29 chests");
        Files.createFile(game.resolve("extend.ok"));
    }
    public static void main(String[] args) throws Exception {
        File game=VanillaTweaker.gameDir;
        LifecycleCheck.run(game);
        String phase=System.getProperty("oldmine.phase");
        if (phase.equals("extend")) {
            fixture(game.toPath(),"a-addon.jar","","FixtureAddon");
            fixture(game.toPath(),"z-provider.zip","nested/","FixtureBase");
        }
        FourMods.load(game);
        registered("classDefinitions",1389);
        registered("items",617);
        List<String> records=Files.readAllLines(game.toPath().resolve("divinerpg-registry.tsv"));
        check(records.size()==1+FourMods.registrations.get("items")+358+145+8,"Registry report size");
        Set<Integer> exported=new HashSet<>();
        for (String line:records.subList(1,records.size())) {
            String[] fields=line.split("\t",-1);
            check(fields.length==6,"Registry report row");
            if (!fields[4].isEmpty()) exported.add(Integer.valueOf(fields[4]));
        }
        check(exported.size()==619 && exported.containsAll(LoaderItems.groups.get("DivineRPG")),"Alpha exports");
        System.out.println("PASS catalog and 619 DivineRPG Alpha exports");
        registered("blocks",358); registered("tiles",58); registered("spawns",148);
        registered("entities",145); registered("globalIDs",71); registered("dimensions",8);
        registered("renderers",229); registered("animations",28); registered("itemRenderers",16);
        registered("liquids",1); registered("gui",1); registered("generators",1);
        registered("recipes",556); registered("smelting",16);
        registered("pages",1); registered("achievements",30);
        System.out.println("PASS DivineRPG client registrations through PostInit");
        dimensionProviders(records);
        furnaceContainer();
        cpw.mods.fml.common.registry.TickRegistry.client(true);
        cpw.mods.fml.common.registry.TickRegistry.client(false);
        System.out.println("PASS first client tick callbacks");
        if (phase.equals("extend")) { extended(game.toPath()); return; }
        boolean write=phase.equals("write");
        check(LoaderItems.labels.size()==665,"Unexpected content count "+LoaderItems.labels.size());
        icons();
        if (write && Boolean.getBoolean("oldmine.gl")) PackGL.run();
        System.out.println("PASS nonempty icons for all four mods");
        Path saves=game.toPath().resolve("saves");
        Tutorial.prepare(saves);
        cn world=new cn(saves.toFile(),"Tutorial617",11812010L);
        tickPlayer(world);
        int x=world.o,y=world.p,z=world.q;
        oa swordSign=(oa)world.b(x+3,y,z-4);
        check("два блока,".equals(swordSign.a[2]),"Incorrect Realmite sword hint");
        int n=0;
        for(List<Integer> group:LoaderItems.groups.values()) {
            for(int start=0;start<group.size();start+=27) {
                fe box=(fe)world.b(x-8+4*(n%5),y,z+5+4*(n/5)); n++;
                for(int i=start;i<Math.min(start+27,group.size());i++)
                    check(box.c(i-start).c==group.get(i),"Tutorial slot "+i);
            }
        }
        check(n==27,"Tutorial chests");
        System.out.println("PASS 665 entries in 27 tutorial chests");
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
