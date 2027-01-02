import java.util.IdentityHashMap;
import java.util.Map;

public final class ForgeRegistry {
    private static final Map<Object,String> registered = new IdentityHashMap<>();
    private static final Map<Object,String> labels = new IdentityHashMap<>();
    private static final Map<Class<?>,Class<?>> entities = new IdentityHashMap<>();
    private static final java.util.List<String> armorPrefixes = new java.util.ArrayList<>();

    public static int addNewArmourRendererPrefix(String prefix) {
        armorPrefixes.add(java.util.Objects.requireNonNull(prefix));
        return 4+armorPrefixes.size();
    }

    private static final java.util.List<cpw.mods.fml.common.ICraftingHandler> handlers=new java.util.ArrayList<>();
    public static void registerCraftingHandler(cpw.mods.fml.common.ICraftingHandler handler) {
        handlers.add(handler);
    }
    public static void registerWorldGenerator(cpw.mods.fml.common.IWorldGenerator gen) {
        if (ForgeCatalog.active) { ForgeCatalog.generators.add(gen); return; }
        AlphaContent.generator((rng, chunk) ->
            gen.generate(rng, chunk.j, chunk.k, new yc(chunk), null, null));
    }

    public static void registerModEntity(Class<?> type, String name, int id, Object mod,
                                         int range, int frequency, boolean velocity) throws Exception {
        if (ForgeCatalog.active) {
            ForgeCatalog.registerEntity(type,name,id,mod,range,frequency,velocity);
            return;
        }
        boolean hostile = qj.class.isAssignableFrom(type);
        if (!hostile && !pe.class.isAssignableFrom(type)) throw new UnsupportedOperationException(type.getName());
        java.lang.reflect.Constructor<? extends md> ctor = type.asSubclass(md.class).getConstructor(yc.class);
        Class<?> nativeClass = AlphaMobs.register(name, id, hostile, (world,entity) -> {
            md actor = ctor.newInstance(new yc(world));
            actor.entity = entity;
            return new AlphaMobs.Actor(actor, actor.aT(), hostile ? ((qj)actor).c((lq)null) : 0,
                    AlphaTextures.skin(type,actor.O()));
        });
        entities.put(type,nativeClass);
    }

    public static void registerEntityRenderingHandler(Class<?> type, bbv renderer) throws Exception {
        if (ForgeCatalog.active) { ForgeCatalog.renderers.put(type,renderer); return; }
        if (!entities.containsKey(type) || !(renderer instanceof bcj))
            throw new UnsupportedOperationException("Expected a registered living entity " + type);
        bcj living = (bcj)renderer;
        AlphaMobs.render(entities.get(type),living.d,(actor,phase,stride,time,yaw,pitch,scale) ->
            living.draw((md)actor,phase,stride,time,yaw,pitch,scale));
    }

    public static void registerItem(up item, String name) {
        if (ForgeCatalog.active) { ForgeCatalog.registerItem(item,name); return; }
        if (!AlphaContent.supportedItem(item.cj,name)) return;
        registerItemAtTile(item, name, AlphaTextures.tile(false, item.getTextureFile(), item.cl));
    }

    static void registerItemAtTile(up item, String name, int tile) {
        if (AlphaContent.chocolate()) {
            switch(item.getClass().getSimpleName()) {
                case "chocolateSpade": item.gear=AlphaContent.Gear.SHOVEL; break;
                case "chocolatePickaxe": item.gear=AlphaContent.Gear.PICK; break;
                case "chocolateAxe": item.gear=AlphaContent.Gear.AXE; break;
                case "chocolateHoe": item.gear=AlphaContent.Gear.HOE; item.tool=uq.c; break;
                case "chocolateSword":
                    AlphaContent.sword(item.cj,name,tile,item.wear,2,()->item.a((lq)null));
                    registered.put(item,name);
                    return;
                case "chocolateBow": case "chocolateBowWhite":
                    AlphaContent.bow(item.cj,name,tile,item.wear,new tb(item.cj-256)::shoot);
                    registered.put(item,name);
                    return;
            }
        }
        if (item instanceof vh || item instanceof vq || item instanceof td || (item instanceof tw && item.gear==null))
            throw new UnsupportedOperationException("Custom planting or placement: " + name);
        if (item instanceof su) {
            su armor = (su) item;
            int renderer=armor.renderer;
            if (renderer>=5 && renderer-5<armorPrefixes.size()) {
                System.out.println("[OldMine] Alpha iron armor fallback for " + armorPrefixes.get(renderer-5));
                renderer=2;
            }
            AlphaContent.armor(item.cj, name, tile, item.wear, renderer, armor.slot);
            if (armor instanceof net.minecraftforge.common.ISpecialArmor)
                AlphaCombat.armor(item.cj,new ForgeCombat(armor));
        } else if (item instanceof uk) {
            if (((uk)item).potion!=0 && !AlphaContent.chocolate())
                throw new UnsupportedOperationException("Food with potion effect: " + name);
            AlphaContent.food(item.cj,name,tile,((uk)item).g(),((uk)item).always,item.ck);
        } else if (item instanceof tb) {
            AlphaContent.bow(item.cj,name,tile,item.wear,((tb)item)::shoot);
        } else if (item instanceof vu) {
            AlphaContent.sword(item.cj, name, tile, item.wear, item.tool.d(), () -> ((vu)item).a((lq)null));
            AlphaCombat.weapon(item.cj,(stack,target,player) -> ForgeCombat.hit((vu)item,stack,target,player));
        } else if (item.gear != null) {
            AlphaContent.tool(item.cj, name, tile, item.gear, item.wear,
                    item.tool.d(), item.tool.b());
        } else {
            AlphaContent.registerItem(item.cj, name, tile, item.ck, item);
        }
        registered.put(item, name);
    }
    public static uq addToolMaterial(String name, int tier, int uses, float speed, int damage, int enchant) {
        return new uq(name, tier, uses, speed, damage, enchant);
    }
    public static sv addArmorMaterial(String name, int multiplier, int[] defense, int enchant) {
        return new sv(name, multiplier, defense, enchant);
    }
    public static void registerBlock(amq block) { registerBlock(block, block.name); }
    public static void registerBlock(amq block, String name) {
        if (ForgeCatalog.active) { ForgeCatalog.registerBlock(block,null,name); return; }
        if(AlphaContent.chocolate() && (block instanceof akl || block.getClass().getName().endsWith("Cake"))) {
            AlphaContent.unsupported(block.cm);
            return;
        }
        registerBlockAtTile(block,name,AlphaTextures.tile(true, block.getTextureFile(), block.cl));
    }
    static void registerBlockAtTile(amq block,String name,int tile) {
        if (block instanceof akb) throw new UnsupportedOperationException("Tile entity persistence: " + name);
        if (block instanceof ajx) throw new UnsupportedOperationException("Double-height door: " + name);
        if (block instanceof ake || block instanceof amh || block instanceof aks || block instanceof amx ||
                block instanceof akx || block instanceof alo || block instanceof aje ||
                block instanceof amp || block instanceof amy || block instanceof alr || block instanceof akf ||
                block instanceof akl)
            throw new UnsupportedOperationException("Non-cube block: " + name);
        if (block.cB != agi.e && !AlphaContent.packCube(block.cm) && !(block instanceof akm && block.cB == agi.r))
            throw new UnsupportedOperationException("Unsupported block material for " + name);
        AlphaContent.registerBlock(block.cm, name, tile,
                block.hardness, block.resistance, block instanceof akm, block instanceof akm && ((akm)block).internalFaces,
                (world,x,y,z,player) -> {
                    yc context = new ayp(world);
                    qx actor = new qx(context, player);
                    boolean used = block.a(context,x,y,z,actor,1,.5f,.5f,.5f);
                    if (used && actor.destination != null)
                        AlphaDimensions.request(world,actor.destination,AlphaContent.resolve(block.cm));
                    return used;
                });
        AlphaContent.lighting(block.cm, amq.r[block.cm],amq.t[block.cm]);
        float[] bounds=block.bounds;
        ly nativeBlock=ly.n[AlphaContent.resolve(block.cm)];
        nativeBlock.a(bounds[0],bounds[1],bounds[2],bounds[3],bounds[4],bounds[5]);
        nativeBlock.bm=block.cA;
        nativeBlock.bo=block.cC;
        registered.put(block, name);
    }
    public static void addName(Object object, String label) {
        labels.put(object, label);
        if (ForgeCatalog.active) return;
        // Older FML mods create items in static initializers and supply only a display name.
        if (object instanceof up && !registered.containsKey(object)) {
            up item = (up) object;
            registerItem(item, item.name == null ? label : item.name);
        }
    }
    static int names() { return labels.size(); }
    static String exported(Object object) { return registered.get(object); }
    static void record(up item,String key) { registered.put(item,key); }
    static int craftingHandlers() { return handlers.size(); }
}
