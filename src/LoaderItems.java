import java.util.*;

/** The normal client has no dependency on the optional Forge bridge. */
final class LoaderItems {
    static final Map<Integer,String> labels=new LinkedHashMap<>();
    static final Map<String,List<Integer>> groups=new LinkedHashMap<>();
    static int id(String key) {
        Integer value=keys.get(key);
        if(value==null) throw new IllegalStateException("Unregistered item: "+key);
        return value;
    }
    private static final Map<String,Integer> keys=new HashMap<>();
    static void install(Map<String,Integer> ids) {
        keys.putAll(ids);
        for(Map.Entry<String,Integer> entry:ids.entrySet()) {
            String[] parts=entry.getKey().split(":",2);
            if (parts[1].startsWith("entity/") || parts[1].startsWith("dimension/") ||
                    parts[1].startsWith("biome/")) continue;
            String label=parts[1].replace("Saphir09_","").replaceAll("([a-z])([A-Z])","$1 $2");
            if (parts[0].equals("DivineRPG")) {
                if(parts[1].equals("realmite")) label="Блок реалмита";
                else if(parts[1].equals("realmiteore")) label="Реалмитовая руда";
                else label=DivineNames.name(parts[1],label);
            }
            labels.put(entry.getValue(),Character.toUpperCase(label.charAt(0))+label.substring(1));
            groups.computeIfAbsent(parts[0],k->new ArrayList<>()).add(entry.getValue());
        }
    }
}
