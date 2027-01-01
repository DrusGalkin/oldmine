import java.io.*;
import java.util.*;
import java.util.zip.*;
import java.security.MessageDigest;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

/** Read the supplied 1.3.0.4 mod as data only. Never load Forge classes in the Alpha JVM. */
public final class Divine implements Opcodes {
    private static final String HASH = "989c900c50f26a436c32e4886b7a4daab01c339ad6f24875bf216f899c49cc25";
    private static final String MAIN = "xolova/blued00r/divinerpg/DivineRPG";
    private static final Map<Integer,String> sheets = new HashMap<>();
    private static final Map<Integer,String> descriptions = new HashMap<>();
    private static final Map<Integer,String> labels = new HashMap<>();
    private static final Map<String,Integer> ids = new LinkedHashMap<>();
    private static final Map<String,byte[]> images = new HashMap<>();
    private static final List<String> armor = new ArrayList<>();
    private static final Map<String,String> types = new HashMap<>();

    public static String texture(ev stack) { return sheets.getOrDefault(stack.c, "/gui/items.png"); }
    static int lookup(String name) {
        if (name.equals("realmiteore")) return Realmite.ORE;
        if (name.equals("realmiteIngot")) return Realmite.INGOT;
        return ids.getOrDefault(name, DivineBlocks.lookup(name));
    }
    static String description(int id) {
        String block=DivineBlocks.name(id);
        if(block!=null) return block;
        return descriptions.get(id);
    }
    static String label(int id) { return labels.getOrDefault(id,"Блоки и руды"); }
    static List<Integer> exhibits() {
        List<Integer> list = new ArrayList<>(ids.values());
        list.sort(Comparator.comparing(Divine::label));
        list.addAll(DivineBlocks.all());
        return list;
    }
    static InputStream image(String key) {
        byte[] data = images.get(key);
        return data == null ? null : new ByteArrayInputStream(data);
    }
    static String[] armorNames(String[] base) {
        String[] result = Arrays.copyOf(base, base.length+armor.size());
        for (int i=0;i<armor.size();i++) result[base.length+i]=armor.get(i);
        return result;
    }

    private static ClassNode read(ZipFile jar, String name) throws IOException {
        ClassNode node = new ClassNode();
        try (InputStream input=jar.getInputStream(jar.getEntry(name+".class"))) {
            new ClassReader(input).accept(node, ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
        }
        return node;
    }
    private static String atlas(ZipFile jar, String type) throws IOException {
        if (types.containsKey(type)) return types.get(type);
        String result = "/Xolovon.png";
        if (type.startsWith("xolova/")) {
            ClassNode cls = read(jar,type);
            result = atlas(jar,cls.superName);
            for (Object method : cls.methods) {
                MethodNode m = (MethodNode)method;
                if (!m.name.equals("getTextureFile") && !m.name.equals("<init>")) continue;
                for (AbstractInsnNode n : m.instructions.toArray()) {
                    if (n instanceof FieldInsnNode && ((FieldInsnNode)n).name.startsWith("textureFile"))
                        result = "/Xolovon"+((FieldInsnNode)n).name.substring(11)+".png";
                    if (n instanceof LdcInsnNode && n.getOpcode()==LDC &&
                        ((LdcInsnNode)n).cst.toString().startsWith("/Xolovon"))
                        result = ((LdcInsnNode)n).cst.toString();
                }
            }
        }
        types.put(type,result);
        return result;
    }
    static int number(AbstractInsnNode n) {
        if (n instanceof IntInsnNode) return ((IntInsnNode)n).operand;
        return n.getOpcode()>=ICONST_0 && n.getOpcode()<=ICONST_5 ? n.getOpcode()-ICONST_0 : -1;
    }
    private static void loadImage(ZipFile jar, String src, String dest) throws IOException {
        try (InputStream in=jar.getInputStream(jar.getEntry(src))) {
            ByteArrayOutputStream data=new ByteArrayOutputStream();
            byte[] buf=new byte[8192];
            int n;
            while((n=in.read(buf))!=-1) data.write(buf,0,n);
            images.put(dest,data.toByteArray());
        }
    }
    public static void register() {
        File file = new File(System.getProperty("oldmine.divine","DivineRPG.jar"));
        if (!file.isFile()) return;
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            try (InputStream in=new FileInputStream(file)) {
                byte[] buf=new byte[65536];
                int n;
                while((n=in.read(buf))!=-1) digest.update(buf,0,n);
            }
            if (!new java.math.BigInteger(1,digest.digest()).toString(16).equals(HASH))
                throw new IOException("Expected DivineRPG 1.3.0.4 for Minecraft 1.4.7");
            try (ZipFile jar=new ZipFile(file)) {
                for (int i=0;i<5;i++) {
                    String name="Xolovon"+(i==0?"":i)+".png";
                    loadImage(jar,name,"/"+name);
                }
                List<String> sets=new ArrayList<>();
                for (ZipEntry e:Collections.list(jar.entries())) {
                    String name=e.getName();
                    if(name.matches("armor/[^/]+_1.png") && jar.getEntry(name.replace("_1.png","_2.png"))!=null)
                        sets.add(name.substring(6,name.length()-6));
                }
                Collections.sort(sets);
                for(String set:sets) {
                    for(int i=1;i<=2;i++) loadImage(jar,"armor/"+set+"_"+i+".png","/armor/div_"+set+"_"+i+".png");
                    armor.add("div_"+set);
                }
                for(Object method:read(jar,MAIN).methods) {
                    String type="",tab="",sheet=null;
                    int tile=-1,slot=-1;
                    for(AbstractInsnNode n:((MethodNode)method).instructions.toArray()) {
                        if(n.getOpcode()==NEW) {
                            type=((TypeInsnNode)n).desc;
                            tab=""; sheet=null; tile=-1; slot=-1;
                        } else if(n instanceof MethodInsnNode) {
                            MethodInsnNode call=(MethodInsnNode)n;
                            if(call.name.equals("c") && call.desc.equals("(I)Lup;")) tile=number(n.getPrevious());
                            if(call.name.equals("b") && call.desc.equals("(II)Lup;"))
                                tile=number(n.getPrevious().getPrevious()) + 16*number(n.getPrevious());
                            if(call.name.equals("<init>") && call.desc.equals("(IILjava/lang/String;I)V"))
                                tile=number(n.getPrevious().getPrevious().getPrevious());
                            if(call.name.equals("<init>") && call.desc.contains("Lsv;II")) slot=number(n.getPrevious());
                        } else if(n instanceof LdcInsnNode && ((LdcInsnNode)n).cst.toString().startsWith("/Xolovon"))
                            sheet=((LdcInsnNode)n).cst.toString();
                        else if(n instanceof FieldInsnNode) {
                            FieldInsnNode f=(FieldInsnNode)n;
                            if(n.getOpcode()==GETSTATIC && f.name.startsWith("tab")) tab=f.name;
                            if(n.getOpcode()==PUTSTATIC && f.owner.equals(MAIN) && f.desc.equals("Lup;") && !ids.containsKey(f.name)) {
                                add(f.name,type,tab,slot,tile,sheet==null?atlas(jar,type):sheet);
                            }
                        }
                    }
                }
                for(int i=0;i<DivineSummon.SKINS.length;i++) {
                    String path="mob/"+DivineSummon.SKINS[i]+".png";
                    loadImage(jar,path,"/"+path);
                    new DivineSummon(i);
                }
                DivineBlocks.register();
                DivineRecipes.read(read(jar,"xolova/blued00r/divinerpg/misc/ModRecipes"));
            }
            System.out.println("[Divine] "+ids.size()+" entries "+new TreeMap<>(counts()));
        } catch(Exception e) { throw new IllegalStateException("Cannot import DivineRPG",e); }
    }
    static Map<String,Integer> counts() {
        Map<String,Integer> count=new HashMap<>();
        for(String label:labels.values()) count.merge(label,1,Integer::sum);
        return count;
    }
    private static void add(String key,String type,String tab,int slot,int tile,String sheet) {
        int id=8000+ids.size(), base=id-256;
        if(di.c[id]!=null) throw new IllegalStateException("Item conflict "+id);
        String label="Материалы", name=key.toLowerCase(Locale.ROOT);
        di item;
        if (key.contains("Helmet")) slot=0;
        else if (key.endsWith("Chest")) slot=1;
        else if (key.endsWith("Legs")) slot=2;
        else if (key.endsWith("Boots")) slot=3;
        if (slot>=0 && slot<4) {
            String set=name.replaceFirst("(head|body|legs|boots|helmet|chest).*$","");
            if(set.equals("ender") || set.equals("plasma")) {
                for(String color:new String[]{"yellow","blue","black","green","red"})
                    if(name.endsWith(color)) set+=color.equals("black")?"d":color.substring(0,1);
            }
            if(set.equals("realmite")) set="real";
            int index=armor.indexOf("div_"+set);
            item=new mq(base,3,index<0?2:6+index,slot);
            label="Броня";
        } else if (name.endsWith("pickaxe")) { item=new y(base,3); label="Кирки"; }
        else if (name.endsWith("axe")) { item=new ks(base,3); label="Топоры"; }
        else if (name.endsWith("shovel")) { item=new mr(base,3); label="Лопаты"; }
        else if (name.endsWith("hoe")) { item=new fu(base,3); label="Мотыги"; }
        else if (name.endsWith("bow") && !name.endsWith("rainbow")) { item=new jg(base); label="Луки"; }
        else if (tab.equals("tabSword") || name.endsWith("sword") || name.endsWith("blade")) {
            item=new iu(base,3); label="Оружие";
        } else if(type.contains("Food")) { item=new oi(base,6); label="Еда"; }
        else {
            item = new di(base);
            if(tab.equals("tabRanged") || tab.equals("tabSpawner")) label="Экспонаты";
        }
        if(tile<0 || tile>255 || !images.containsKey(sheet)) {
            System.out.println("[Divine] no icon "+key+" "+tile+" "+sheet);
            item.a(Realmite.BAR_TILE);
        } else {
            item.a(tile);
            sheets.put(id,sheet);
        }
        labels.put(id,label);
        String title=DivineNames.name(key);
        descriptions.put(id,label.equals("Экспонаты") ? title+" (экспонат)" : title);
        ids.put(key,id);
    }
}
