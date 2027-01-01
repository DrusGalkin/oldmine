import cpw.mods.fml.common.Mod;
import java.util.*;
import java.math.BigInteger;

/** Basic FML ordering rules and single numeric ranges, not Maven qualifier semantics. */
final class Dependencies {
    private static int compare(String a,String b) {
        if (!a.matches("[0-9]+(\\.[0-9]+)*") || !b.matches("[0-9]+(\\.[0-9]+)*"))
            throw new IllegalArgumentException("Expected numeric versions: "+a+" and "+b);
        String[] x=a.split("\\."),y=b.split("\\.");
        for (int i=0;i<Math.max(x.length,y.length);i++) {
            int diff=new BigInteger(i<x.length?x[i]:"0").compareTo(new BigInteger(i<y.length?y[i]:"0"));
            if (diff!=0) return diff;
        }
        return 0;
    }
    static boolean accepts(String spec,String version) {
        spec=spec.trim();
        if (spec.isEmpty()) return true;
        if (!spec.startsWith("[") && !spec.startsWith("(")) return spec.equals(version);
        if (!spec.endsWith("]") && !spec.endsWith(")")) throw new IllegalArgumentException("Bad version "+spec);
        String[] bounds=spec.substring(1,spec.length()-1).split(",",-1);
        if (bounds.length==1 && spec.startsWith("[") && spec.endsWith("]")) return version.equals(bounds[0]);
        if (bounds.length!=2) throw new IllegalArgumentException("Unsupported range "+spec);
        String lo=bounds[0].trim(),hi=bounds[1].trim();
        if (lo.isEmpty() && hi.isEmpty()) throw new IllegalArgumentException("Empty range "+spec);
        return (lo.isEmpty() || compare(version,lo)>=(spec.startsWith("[")?0:1)) &&
                (hi.isEmpty() || compare(version,hi)<=(spec.endsWith("]")?0:-1));
    }
    static List<FmlLifecycle.Entry> order(Map<String,FmlLifecycle.Entry> entries) {
        Map<String,Set<String>> predecessors=new LinkedHashMap<>();
        for (String id:entries.keySet()) predecessors.put(id,new LinkedHashSet<>());
        for (FmlLifecycle.Entry entry:entries.values()) {
            Mod mod=entry.type.getAnnotation(Mod.class);
            if (!accepts(mod.acceptedMinecraftVersions(),"1.4.7"))
                throw new IllegalArgumentException(entry.id+" requires Minecraft "+mod.acceptedMinecraftVersions());
            for (String raw:mod.dependencies().split(";")) {
                if (raw.trim().isEmpty()) continue;
                String[] parts=raw.trim().split(":",2);
                if (parts.length!=2 || !parts[0].matches("(required-)?(after|before)"))
                    throw new IllegalArgumentException(entry.id+" unsupported dependency: "+raw);
                String[] dep=parts[1].trim().split("@",2);
                if (!dep[0].matches("[A-Za-z0-9_.-]+") || dep.length==2 && dep[1].isEmpty())
                    throw new IllegalArgumentException(entry.id+" invalid dependency: "+raw);
                FmlLifecycle.Entry target=entries.get(dep[0]);
                if (target==null) {
                    if (parts[0].startsWith("required-")) throw new IllegalArgumentException(entry.id+" needs "+parts[1]);
                    continue;
                }
                String version=target.type.getAnnotation(Mod.class).version();
                if (dep.length==2 && !accepts(dep[1],version))
                    throw new IllegalArgumentException(entry.id+" needs "+parts[1]+", found "+version);
                if (parts[0].endsWith("after")) predecessors.get(entry.id).add(target.id);
                else predecessors.get(target.id).add(entry.id);
            }
        }
        List<FmlLifecycle.Entry> result=new ArrayList<>();
        while (!predecessors.isEmpty()) {
            String next=null;
            for (String id:predecessors.keySet()) if (predecessors.get(id).isEmpty()) { next=id; break; }
            if (next==null) throw new IllegalArgumentException("Dependency cycle: "+predecessors);
            predecessors.remove(next);
            for (Set<String> deps:predecessors.values()) deps.remove(next);
            result.add(entries.get(next));
        }
        return result;
    }
}
