import java.util.*;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;

/** Interpret only constant recipe data. Ignore unknown ingredients and metadata variants. */
public final class DivineRecipes implements Opcodes {
    private static final Map<String,Integer> vanilla = new HashMap<>();
    private static final Map<String,ev> shapeless = new HashMap<>();
    private static final Map<Integer,Integer> smelting = new HashMap<>();
    private static final List<Object[]> shaped = new ArrayList<>();
    private static final List<ev> results = new ArrayList<>();
    static {
        for(String pair:("up.D:280 up.F:282 up.K:287 up.L:288 up.M:289 up.T:296 up.U:297 up.aC:331 "+
            "up.aD:332 up.aG:335 up.aL:340 up.aM:341 up.aP:344 up.ah:310 up.ai:311 up.aj:312 "+
            "up.ak:313 up.ap:318 up.aq:319 up.ax:326 up.ay:327 up.m:263 up.n:264 up.o:265 up.p:266 up.z:276 "+
            "amq.A:5 amq.C:7 amq.H:12 amq.I:13 amq.M:17 amq.P:20 amq.aQ:73 amq.aT:76 amq.aW:79 "+
            "amq.ae:35 amq.ak:41 amq.al:42 amq.ao:45 amq.as:49 amq.az:56 amq.bb:84 amq.w:1 amq.y:3 amq.z:4").split(" ")) {
            String[] entry=pair.split(":");
            vanilla.put(entry[0],Integer.valueOf(entry[1]));
        }
    }
    private static int resolve(FieldInsnNode f) {
        if(f.owner.equals("xolova/blued00r/divinerpg/DivineRPG")) return Divine.lookup(f.name);
        return vanilla.getOrDefault(f.owner+"."+f.name,-1);
    }
    private static String key(int[] grid) {
        int[] copy=grid.clone();
        Arrays.sort(copy);
        return Arrays.toString(copy);
    }
    public static ev mix(int[] grid) {
        if(shapeless.isEmpty()) return null;
        ev output=shapeless.get(key(grid));
        return output==null?null:new ev(output.c,output.a);
    }
    static void register(dw table) {
        for(int i=0;i<results.size();i++) table.a(results.get(i),shaped.get(i));
    }
    static int smelt(int id) { return smelting.getOrDefault(id,-1); }

    static void read(ClassNode node) {
        for(Object obj:node.methods) {
            MethodNode method=(MethodNode)obj;
            if(!method.name.equals("init")) continue;
            List<AbstractInsnNode> code=new ArrayList<>();
            for(AbstractInsnNode n:method.instructions.toArray()) {
                if(n.getOpcode()<0) continue;
                if(n instanceof MethodInsnNode) {
                    MethodInsnNode call=(MethodInsnNode)n;
                    if(call.owner.endsWith("/GameRegistry") || call.name.equals("RemoveRecipe")) {
                        if(call.name.startsWith("add")) parse(code,call.name);
                        code.clear();
                        continue;
                    }
                }
                code.add(n);
            }
        }
        System.out.printf("[Divine] shaped=%d shapeless=%d smelting=%d%n",results.size(),shapeless.size(),smelting.size());
    }
    private static void parse(List<AbstractInsnNode> code,String action) {
        int input=-1,output=-1,count=1;
        boolean array=false;
        List<Object> parts=new ArrayList<>();
        for(AbstractInsnNode n:code) {
            int op=n.getOpcode();
            if(op==ANEWARRAY) { array=true; continue; }
            if(op==GETSTATIC) {
                int id=resolve((FieldInsnNode)n);
                if(id<0 || di.c[id]==null) return;
                if(array) parts.add(di.c[id]);
                else { input=output; output=id; }
            } else if(op==INVOKESPECIAL) {
                MethodInsnNode init=(MethodInsnNode)n;
                if(!init.owner.equals("ur")) return;
                AbstractInsnNode last=n.getPrevious();
                if(init.desc.contains(";II")) {
                    if(Divine.number(last)!=0) return;
                    last=last.getPrevious();
                }
                if(!array && init.desc.contains(";I")) count=Divine.number(last);
            } else if(array && n instanceof LdcInsnNode && ((LdcInsnNode)n).cst instanceof String) {
                parts.add(((LdcInsnNode)n).cst);
            } else if(array && op==INVOKESTATIC && ((MethodInsnNode)n).owner.equals("java/lang/Character")) {
                parts.add((char)Divine.number(n.getPrevious()));
            }
        }
        if(output<0 || count<1 || count>64) return;
        ev result=new ev(output,count);
        if(action.equals("addSmelting")) {
            if(input>0 && count==1) smelting.put(input,output);
        } else if(action.equals("addShapelessRecipe")) {
            if(parts.isEmpty() || parts.size()>9) return;
            int[] grid=new int[9];
            Arrays.fill(grid,-1);
            for(int i=0;i<parts.size();i++) {
                if(!(parts.get(i) instanceof di)) return;
                grid[i]=((di)parts.get(i)).aR;
            }
            shapeless.putIfAbsent(key(grid),result);
        } else if(action.equals("addRecipe")) {
            int rows=0;
            while(rows<parts.size() && parts.get(rows) instanceof String) rows++;
            if(rows<1 || rows>3 || (parts.size()-rows)%2!=0) return;
            Set<Character> keys=new HashSet<>();
            for(int i=rows;i<parts.size();i+=2) {
                if(!(parts.get(i) instanceof Character) || !(parts.get(i+1) instanceof di)) return;
                keys.add((char)parts.get(i));
            }
            int width=parts.get(0).toString().length();
            if(width<1 || width>3) return;
            for(int row=0;row<rows;row++) {
                String pattern=parts.get(row).toString();
                if(pattern.length()!=width) return;
                for(char ch:pattern.toCharArray()) if(ch!=' ' && !keys.contains(ch)) return;
            }
            shaped.add(parts.toArray());
            results.add(result);
        }
    }
}
