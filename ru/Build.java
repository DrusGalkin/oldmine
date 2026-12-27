import java.io.*;
import java.util.*;
import java.nio.file.*;
import java.util.zip.*;
import jdk.internal.org.objectweb.asm.*;
public class Build implements Opcodes{
    static int guideHooks;
    static ZipFile src;
    static ZipOutputStream out;
    static void put(String path,byte[] content)throws Exception{
        out.putNextEntry(new ZipEntry(path));out.write(content);out.closeEntry();
    }
    static void patch(String name,Map<String,String> words)throws Exception{
        String path=name+".class";
        ClassReader reader=new ClassReader(src.getInputStream(src.getEntry(path)));
        ClassWriter writer=new ClassWriter(reader,ClassWriter.COMPUTE_MAXS);
        reader.accept(new ClassVisitor(ASM5,writer){
            public MethodVisitor visitMethod(int flags,String method,String desc,String sig,String[] errors){
                return new MethodVisitor(ASM5,super.visitMethod(flags,method,desc,sig,errors)){
                    public void visitCode(){
                        super.visitCode();
                        // The two inventory classes are Java 5 bytecode (no stack maps).
                        // Creative draws its scroll thumb after em, so intercept it first.
                        boolean base=name.equals("em");
                        if(base && method.equals("d") && desc.equals("()V")){
                            mv.visitVarInsn(ALOAD,0);
                            mv.visitMethodInsn(INVOKESTATIC,"RecipeGuide","close","(Lem;)V",false);
                            guideHooks++;
                        }
                        if(method.equals("a") && (base || name.equals("on"))){
                            String target=null, type=null;
                            if(desc.equals("(IIF)V")){target="draw";type="(Lem;II)Z";}
                            if(base && desc.equals("(CI)V")){target="key";type="(Lem;I)Z";}
                            if(base && desc.equals("(III)V")){target="click";type="(Lem;III)Z";}
                            if(target!=null){
                                mv.visitVarInsn(ALOAD,0);
                                if(!target.equals("key"))mv.visitVarInsn(ILOAD,1);
                                mv.visitVarInsn(ILOAD,2);
                                if(target.equals("click"))mv.visitVarInsn(ILOAD,3);
                                mv.visitMethodInsn(INVOKESTATIC,"RecipeGuide",target,type,false);
                                Label resume=new Label();
                                mv.visitJumpInsn(IFEQ,resume);
                                mv.visitInsn(RETURN);
                                mv.visitLabel(resume);
                                guideHooks++;
                            }
                        }
                    }
                    boolean tooltip;
                    public void visitVarInsn(int op,int index){
                        // Beta places the first row's tooltip underneath the creative tabs.
                        if(tooltip && op==ISTORE && index==10){
                            super.visitMethodInsn(INVOKESTATIC,"reifnsk/minimap/Russian","tooltipY","(I)I",false);
                            tooltip=false;
                        }
                        super.visitVarInsn(op,index);
                    }
                    public void visitLdcInsn(Object value){
                        if(words.containsKey(value))value=words.get(value);
                        super.visitLdcInsn(value);
                    }
                    public void visitMethodInsn(int op,String owner,String fn,String desc,boolean itf){
                        if(name.equals("em") && method.equals("a") && fn.equals("getValidItemDisplayName"))tooltip=true;
                        boolean label=name.startsWith("reifnsk/minimap/Gui")&&
                            (owner.endsWith("/EnumOptionValue")&&fn.equals("text") ||
                             owner.endsWith("/KeyInput")&&fn.equals("label"));
                        super.visitMethodInsn(op,owner,label?"name":fn,desc,itf);
                        if(label || name.endsWith("/GuiWaypointScreen")&&fn.equals("getDimensionName"))
                            super.visitMethodInsn(INVOKESTATIC,"reifnsk/minimap/Russian","label","(Ljava/lang/String;)Ljava/lang/String;",false);
                    }
                };
            }
        },0);
        put(path,writer.toByteArray());
    }
    public static void main(String[] args)throws Exception{
        src=new ZipFile("../1.8.1/data/.minecraft/bin/minecraft.jar");
        out=new ZipOutputStream(new FileOutputStream("Russian.jar"));
        Map<String,Map<String,String>> dict=new HashMap<>();
        String[] classes={};
        for(String line:Files.readAllLines(Paths.get("ui.txt"))){
            if(line.startsWith("[")){classes=line.substring(1,line.length()-1).split(" ");continue;}
            if(line.isEmpty())continue;
            String[] pair=line.split("=",2);
            for(String c:classes)dict.computeIfAbsent(c,k->new HashMap<>()).put(pair[0],pair[1]);
        }
        dict.put("em",new HashMap<>());
        for(String gui:new String[]{"GuiOptionButton","GuiKeyConfigButton"})dict.put("reifnsk/minimap/"+gui,new HashMap<>());
        for(String c:dict.keySet())patch(c,dict.get(c));
        if(guideHooks!=5)throw new IllegalStateException("Inventory hooks "+guideHooks);
        for(String file:new String[]{"RecipeGuide.class","RecipeGuide$Book.class","RecipeGuide$Page.class"})
            put(file,Files.readAllBytes(Paths.get(args[0],file)));
        String helper="reifnsk/minimap/Russian.class";
        put(helper,Files.readAllBytes(Paths.get(args[0],helper)));
        for(String lang:new String[]{"lang/en_US.lang","lang/stats_US.lang"}){
            Properties p=new Properties();
            p.load(new InputStreamReader(src.getInputStream(src.getEntry(lang)),"windows-1251"));
            try(Reader edits=Files.newBufferedReader(Paths.get("lang.properties"))){p.load(edits);}
            ByteArrayOutputStream data=new ByteArrayOutputStream();
            p.store(data,null);put(lang,data.toByteArray());
        }
        put("title/splashes.txt",Files.readAllBytes(Paths.get("splashes.txt")));
        out.close();src.close();
    }
}
