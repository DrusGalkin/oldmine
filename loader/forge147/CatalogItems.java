import java.lang.reflect.*;
import java.util.*;

/** Export the populated Forge item array without invoking unported world callbacks. */
final class CatalogItems {
    private static final Map<Integer,String> actions=new TreeMap<>();
    static String action(int id) { return actions.getOrDefault(id,""); }
    static Set<Integer> publish(Class<?> entry) throws Exception {
        Map<up,String> fields=new IdentityHashMap<>();
        Field[] declared=entry.getFields();
        Arrays.sort(declared,Comparator.comparing(Field::getName));
        for (Field field:declared) if (Modifier.isStatic(field.getModifiers()) && up.class.isAssignableFrom(field.getType()))
            fields.putIfAbsent((up)field.get(null),field.getName());
        Map<Integer,up> items=ForgeCatalog.modItems();
        Set<String> names=new HashSet<>();
        for(up item:items.values()) if (ForgeRegistry.exported(item)!=null) names.add(ForgeRegistry.exported(item));
        for (up item:items.values()) {
            int id=item.cj;
            String key=ForgeRegistry.exported(item);
            if (key==null) {
                key=fields.getOrDefault(item,item.name);
                if (key==null || key.isEmpty()) key="item"+id;
                if (!names.add(key)) { key=key+"_"+id; names.add(key); }
                String kind=kind(item);
                int tile=ItemPages.allocate(id,key,kind);
                int wear=item.wear<=0 ? Short.MAX_VALUE : Math.min(Short.MAX_VALUE,item.wear);
                int limit=Math.max(1,Math.min(64,item.ck));
                if (item instanceof su) {
                    AlphaContent.armor(id,key,tile,wear,2,((su)item).slot);
                } else if (item instanceof uk) {
                    uk food=(uk)item;
                    AlphaContent.food(id,key,tile,Math.max(0,food.g()),food.always,limit);
                } else if (item instanceof tb) {
                    AlphaContent.nativeBow(id,key,tile,wear);
                } else if (item instanceof vu) {
                    int damage=4+item.tool.c();
                    AlphaContent.sword(id,key,tile,item.wear<=0 ? -1 : wear,item.tool.d(),()->damage);
                } else if (item.gear!=null && item.tool!=null) {
                    AlphaContent.tool(id,key,tile,item.gear,wear,item.tool.d(),item.tool.b());
                } else {
                    AlphaContent.material(id,key,tile,limit);
                }
                ForgeRegistry.record(item,key);
            }
            actions.put(id,kind(item));
        }
        Map<String,Integer> totals=new TreeMap<>();
        actions.values().forEach(k->totals.merge(k,1,Integer::sum));
        System.out.println("[Loader] Item adapters "+totals);
        return new HashSet<>(items.keySet());
    }
    private static String kind(up item) {
        if(item instanceof su) return new String[]{"helmet","chest","legs","boots"}[((su)item).slot];
        if(item instanceof uk) return "food";
        if(item instanceof tb) return "bow";
        if(item instanceof vu) return "sword";
        if(item.gear!=null && item.tool!=null) return item.gear.name().toLowerCase(Locale.ROOT);
        return "material";
    }
}
