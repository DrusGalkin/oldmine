import java.nio.file.*;
import jdk.internal.org.objectweb.asm.*;
import static jdk.internal.org.objectweb.asm.Opcodes.*;

// Rebuild from the installed client. No edits to minecraft.jar.
public class BuildEffects {
    static int hooks;
    public static void main(String[] args)throws Exception{
        for(String name:new String[]{"wd","sz","aam","iw"}){
            ClassReader reader=new ClassReader(name);
            ClassWriter writer=new ClassWriter(reader,ClassWriter.COMPUTE_MAXS);
            reader.accept(new ClassVisitor(ASM5,writer){
                public MethodVisitor visitMethod(int flags,String fn,String desc,String sig,String[] exceptions){
                    return new MethodVisitor(ASM5,super.visitMethod(flags,fn,desc,sig,exceptions)){
                        void call(String method,String type){hooks++;mv.visitMethodInsn(INVOKESTATIC,"EffectRules",method,type,false);}
                        public void visitCode(){
                            super.visitCode();
                            if(name.equals("wd")&&fn.equals("a")&&desc.equals("(Lje;I)Z")){
                                mv.visitVarInsn(ALOAD,0);mv.visitVarInsn(ALOAD,1);mv.visitVarInsn(ILOAD,2);
                                call("damage","(Lwd;Lje;I)I");mv.visitVarInsn(ISTORE,2);
                                Label pass=new Label();mv.visitVarInsn(ILOAD,2);mv.visitJumpInsn(IFGT,pass);
                                mv.visitInsn(ICONST_0);mv.visitInsn(IRETURN);mv.visitLabel(pass);
                                mv.visitFrame(F_NEW,3,new Object[]{"wd","je",INTEGER},0,null);
                            }
                            if(name.equals("wd")&&fn.equals("c")&&desc.equals("(F)V")){
                                mv.visitVarInsn(FLOAD,1);mv.visitVarInsn(ALOAD,0);call("fall","(FLwd;)F");mv.visitVarInsn(FSTORE,1);
                            }
                        }
                        public void visitLdcInsn(Object value){
                            super.visitLdcInsn(value);
                            if(name.equals("wd")&&fn.equals("ar")&&value instanceof Double){
                                mv.visitVarInsn(ALOAD,0);call("jump","(DLwd;)D");
                            }
                        }
                        public void visitMethodInsn(int op,String owner,String method,String type,boolean itf){
                            super.visitMethodInsn(op,owner,method,type,itf);
                            if(name.equals("sz")&&fn.equals("h")&&owner.equals("ui")&&type.equals("(Lkj;)I")){
                                mv.visitVarInsn(ALOAD,0);call("attack","(ILsz;)I");
                            }
                            if(name.equals("aam")&&desc.equals("(Lkj;DDDFF)V")&&type.equals("(Lkj;)Lpx;")){
                                mv.visitVarInsn(ALOAD,1);call("visible","(Lpx;Lkj;)Lpx;");
                            }
                        }
                        public void visitFieldInsn(int op,String owner,String field,String type){
                            super.visitFieldInsn(op,owner,field,type);
                            if(name.equals("iw")&&op==GETFIELD&&owner.equals("fv")&&field.equals("M")){
                                mv.visitVarInsn(ALOAD,0);mv.visitFieldInsn(GETFIELD,"iw","r","Lnet/minecraft/client/Minecraft;");
                                call("light","(FLnet/minecraft/client/Minecraft;)F");
                            }
                        }
                    };
                }
            },ClassReader.EXPAND_FRAMES);
            Files.write(Paths.get(args[0],name+".class"),writer.toByteArray());
        }
        if(hooks!=6)throw new IllegalStateException("Effect hooks "+hooks);
    }
}
