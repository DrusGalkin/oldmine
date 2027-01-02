import java.util.*;
import cpw.mods.fml.common.IWorldGenerator;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.client.FMLClientHandler;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.common.AchievementPage;
import net.minecraftforge.liquids.LiquidContainerData;

/** Per-bridge Forge data. Retain the original registrations even when the Alpha
 * world cannot represent them. Only explicit exports may change Alpha IDs. */
public final class ForgeCatalog {
    static boolean active;
    static final List<IWorldGenerator> generators=new ArrayList<>();
    static final Map<Class<?>,bbv> renderers=new LinkedHashMap<>();
    private static final Map<Integer,IItemRenderer> items=new LinkedHashMap<>();
    private static final Map<String,Class<?>> tiles=new LinkedHashMap<>();
    private static final Map<Class<?>,bdx> special=new LinkedHashMap<>();
    private static final Map<Integer,amq> blocks=new LinkedHashMap<>();
    private static final Map<Integer,String> blockNames=new LinkedHashMap<>();
    private static final Map<Integer,Class<?>> blockItems=new LinkedHashMap<>();
    private static final List<Entity> entities=new ArrayList<>();
    private static final List<Spawn> spawns=new ArrayList<>();
    private static final List<LiquidContainerData> liquids=new ArrayList<>();
    private static final Map<String,AchievementPage> pages=new LinkedHashMap<>();
    private static final Set<String> atlases=new LinkedHashSet<>();
    private static up[] vanillaItems;
    private static final Map<Integer,String> itemNames=new LinkedHashMap<>();

    public static void begin() {
        if (active) throw new IllegalStateException("Duplicate registry session");
        vanillaItems=up.e.clone();
        active=true;
        AlphaClient.bind(FMLClientHandler.instance().getClient());
        wn.a().begin();
    }
    public static void preloadTexture(String path) {
        if (!active) { AlphaTextures.preloadTexture(path); return; }
        FMLClientHandler.instance().getClient().o.image(path);
        atlases.add(path);
    }
    public static void registerItemRenderer(int id,IItemRenderer renderer) {
        items.put(id,Objects.requireNonNull(renderer));
    }
    static void registerItem(up item,String name) {
        if (up.e[item.cj]!=item) throw new IllegalArgumentException("Item ID collision "+item.cj);
        itemNames.put(item.cj,name);
    }
    public static void registerTileEntity(Class<?> type,String name) {
        Class<?> old=tiles.putIfAbsent(name,type);
        if (old!=null && type!=old) throw new IllegalArgumentException("Tile ID "+name);
    }
    public static void registerTileEntity(Class<?> type,String name,bdx renderer) {
        registerTileEntity(type,name);
        special.put(type,Objects.requireNonNull(renderer));
    }
    public static void registerBlock(amq block,Class<?> item,String name) {
        if (!active) throw new UnsupportedOperationException("Custom ItemBlock outside registry mode: "+name);
        amq old=blocks.putIfAbsent(block.cm,block);
        if (old!=null && old!=block) throw new IllegalArgumentException("Block ID "+block.cm);
        blockNames.put(block.cm,name);
        if (item!=null) blockItems.put(block.cm,item);
    }
    private static final class Entity {
        final Class<?> type;
        final String name;
        final int id,range,frequency;
        final Object owner;
        final boolean velocity;
        Entity(Class<?> type,String name,int id,Object owner,int range,int frequency,boolean velocity) {
            this.type=type; this.name=name; this.id=id; this.owner=owner;
            this.range=range; this.frequency=frequency; this.velocity=velocity;
        }
    }
    static void registerEntity(Class<?> type,String name,int id,Object owner,int range,int frequency,boolean velocity) {
        entities.add(new Entity(type,name,id,Objects.requireNonNull(owner),range,frequency,velocity));
    }
    private static final class GlobalEntity {
        final Class<?> type;
        final String name;
        final int primary,secondary;
        GlobalEntity(Class<?> type,String name,int primary,int secondary) {
            this.type=type; this.name=name; this.primary=primary; this.secondary=secondary;
        }
    }
    private static final Map<Integer,GlobalEntity> globals=new LinkedHashMap<>();
    public static void registerGlobalEntityID(Class<?> type,String name,int id,int primary,int secondary) {
        if (globals.putIfAbsent(id,new GlobalEntity(type,name,primary,secondary))!=null)
            throw new IllegalArgumentException("Duplicate global entity "+id);
    }
    private static final class Spawn {
        final Class<?> type;
        final int weight,min,max;
        final me group;
        final yy[] biomes;
        Spawn(Class<?> type,int weight,int min,int max,me group,yy[] biomes) {
            this.type=type; this.weight=weight; this.min=min; this.max=max;
            this.group=group; this.biomes=biomes.clone();
        }
    }
    public static void addSpawn(Class<?> type,int weight,int min,int max,me group,yy... biomes) {
        spawns.add(new Spawn(type,weight,min,max,group,biomes));
    }
    public static void registerLiquid(LiquidContainerData data) { liquids.add(data); }
    public static void registerAchievementPage(AchievementPage page) {
        if (pages.putIfAbsent(page.name,page)!=null) throw new IllegalArgumentException(page.name);
    }
    static Map<Integer,up> modItems() {
        Map<Integer,up> found=new LinkedHashMap<>();
        for (int id=0;id<up.e.length;id++)
            if (up.e[id]!=null && up.e[id]!=vanillaItems[id]) found.put(id,up.e[id]);
        return found;
    }
    private static String row(String kind,int id,String name,Class<?> type,Object object,String owner) {
        String key=ForgeRegistry.exported(object);
        String alpha=key==null ? "" : Integer.toString(AlphaContent.registeredId(owner,key));
        String label=Objects.toString(name,"").replaceAll("[\\r\\n\\t]"," ");
        return String.join("\t",kind,Integer.toString(id),label,type.getName(),alpha,
                object instanceof up ? CatalogItems.action(id) : "");
    }
    /** A local diagnostic for identifying content still missing from the Alpha registry. */
    public static List<String> report(String owner) {
        List<String> rows=new ArrayList<>();
        rows.add("Тип\tID Forge\tИмя\tКласс\tID Alpha\tПоведение Alpha");
        modItems().forEach((id,item)->rows.add(row("Предмет",id,itemNames.getOrDefault(id,item.name),
                item.getClass(),item,owner)));
        blocks.forEach((id,block)->rows.add(row("Блок",id,blockNames.get(id),block.getClass(),block,owner)));
        for (Entity entity:entities)
            rows.add(row("Сущность",entity.id,entity.name,entity.type,null,owner));
        ForgeDimensions.dimensionTypes().forEach((id,type)->rows.add(row("Измерение",id,
                type.getSimpleName(),type,null,owner)));
        return rows;
    }
    public static Map<String,Integer> counts() {
        Map<String,Integer> result=new LinkedHashMap<>();
        result.put("textures",atlases.size());
        result.put("fallbacks",FMLClientHandler.instance().getClient().o.size());
        result.put("animations",TextureService.animations.size());
        result.put("renderers",renderers.size());
        result.put("itemRenderers",items.size());
        result.put("tileRenderers",special.size());
        result.put("tiles",tiles.size());
        result.put("blocks",blocks.size());
        result.put("items",modItems().size());
        result.put("blockItems",blockItems.size());
        result.put("names",ForgeRegistry.names());
        result.put("dimensions",ForgeDimensions.size());
        result.put("generators",generators.size());
        result.put("liquids",liquids.size());
        result.put("gui",NetworkRegistry.instance().size());
        result.put("crafting",ForgeRegistry.craftingHandlers());
        result.put("entities",entities.size());
        result.put("globalIDs",globals.size());
        result.put("spawns",spawns.size());
        result.put("recipes",wn.a().b().size());
        result.put("smelting",wn.a().smeltingCount());
        result.put("pages",pages.size());
        result.put("achievements",pages.values().stream().mapToInt(p->p.achievements.length).sum());
        return result;
    }
}
