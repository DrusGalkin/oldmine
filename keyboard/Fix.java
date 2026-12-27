import java.nio.file.*;
import jdk.internal.org.objectweb.asm.*;
import static jdk.internal.org.objectweb.asm.Opcodes.*;

public class Fix {
    public static void main(String[] args) throws Exception {
        String name = "org/lwjgl/opengl/LinuxKeyboard";
        ClassReader reader = new ClassReader(name);
        ClassWriter writer = new ClassWriter(reader, ClassWriter.COMPUTE_MAXS);
        reader.accept(new ClassVisitor(ASM5, writer) {
            public MethodVisitor visitMethod(int access, String method, String desc, String sig, String[] exceptions) {
                MethodVisitor original = super.visitMethod(access, method, desc, sig, exceptions);
                if (!method.equals("handleKeyEvent") || !desc.equals("(JJIII)V")) return original;
                return new MethodVisitor(ASM5, original) {
                    public void visitMethodInsn(int op, String owner, String target, String type, boolean itf) {
                        super.visitMethodInsn(op, owner, target, type, itf);
                        if (target.equals("getKeycode") && type.equals("(JI)I")) {
                            // Argument 4 holds the raw X11 keycode for both press and release.
                            mv.visitVarInsn(ILOAD, 6);
                            mv.visitMethodInsn(INVOKESTATIC, "PhysicalKeys", "map", "(II)I", false);
                        }
                    }
                };
            }
        }, 0);
        Path output = Paths.get("keyboard", name + ".class");
        Files.createDirectories(output.getParent());
        Files.write(output, writer.toByteArray());
    }
}
