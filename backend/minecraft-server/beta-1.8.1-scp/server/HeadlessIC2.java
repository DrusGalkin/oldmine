import java.nio.file.*;
import jdk.internal.org.objectweb.asm.*;
import jdk.internal.org.objectweb.asm.tree.*;

// Adapt only the platform layer of the supplied 1.23 client for SCPNet's JVM.
// Output precedes the original jar on the server class path. Never rewrite the client.
public class HeadlessIC2 implements Opcodes {
    public static void main(String[] args)throws Exception{
        for(String name:new String[]{"Ic2","Platform","NetworkManager","AudioManager"}){
            String path="ic2/platform/"+name+".class";
            ClassNode type=new ClassNode();
            new ClassReader(HeadlessIC2.class.getResourceAsStream("/"+path)).accept(type,0);
            for(MethodNode m:type.methods){
                String n=m.name;
                if(name.equals("Ic2")&&n.equals("<init>")){
                    reset(m);m.visitVarInsn(ALOAD,0);
                    m.visitMethodInsn(INVOKESPECIAL,"BaseModMp","<init>","()V",false);
                    m.visitMethodInsn(INVOKESTATIC,"mod_IC2","initialize","()V",false);
                    m.visitInsn(RETURN);
                }else if(name.equals("Ic2")&&n.equals("<clinit>")||
                        name.equals("NetworkManager")&&(m.access&ACC_STATIC)!=0||
                        name.equals("AudioManager")&&n.equals("initialize")||
                        n.equals("playSoundSp")){
                    reset(m);m.visitInsn(RETURN);
                }else if(n.equals("isSimulating")||n.equals("isRendering")||n.equals("isPlayerOp")||n.startsWith("isKeyDown")){
                    reset(m);m.visitInsn(n.equals("isSimulating")?ICONST_1:ICONST_0);m.visitInsn(IRETURN);
                }else if(n.equals("getPlayerInstance")){
                    reset(m);m.visitInsn(ACONST_NULL);m.visitInsn(ARETURN);
                }else if(n.equals("getMinecraftDir")||n.equals("messagePlayer")||n.equals("launchGUI")){
                    reset(m);
                    for(int i=0;i<Type.getArgumentTypes(m.desc).length;i++)m.visitVarInsn(ALOAD,i);
                    m.visitMethodInsn(INVOKESTATIC,"Industrial",n,m.desc,false);
                    m.visitInsn(Type.getReturnType(m.desc).getOpcode(IRETURN));
                }
            }
            ClassWriter out=new ClassWriter(ClassWriter.COMPUTE_MAXS);
            type.accept(out);
            Path file=Paths.get(args[0],path);
            Files.createDirectories(file.getParent());Files.write(file,out.toByteArray());
        }
    }
    static void reset(MethodNode m){
        m.instructions.clear();m.tryCatchBlocks.clear();m.localVariables=null;
    }
}
