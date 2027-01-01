import java.util.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

/** Pinned a1.1.0 GUI hooks. Never translate save paths, key binding names or NBT keys. */
final class LanguageHooks implements Opcodes {
    static final Set<String> TARGETS = new HashSet<>(Arrays.asList(
        "net/minecraft/client/Minecraft", "ee","cx","kd","de","nu","au","ay","b","cj","cn","dg","eu",
        "fe","fr","gc","gu","gy","hx","ib","id","ie","ii","iv","ja","jq","ke","lo","lu","lw","mn","nb","ob"));

    private static MethodInsnNode translate() {
        return new MethodInsnNode(INVOKESTATIC,"Russian","text","(Ljava/lang/String;)Ljava/lang/String;");
    }

    static byte[] apply(String name, byte[] input) {
        ClassNode node = new ClassNode();
        new ClassReader(input).accept(node, 0);
        int start = -1;
        boolean enabled = false;
        for (Object method : node.methods) {
            MethodNode m = (MethodNode) method;
            InsnList code = m.instructions;
            String key = name + "." + m.name + m.desc;
            for (AbstractInsnNode insn : code.toArray()) {
                int op = insn.getOpcode();
                if (insn instanceof LdcInsnNode && ((LdcInsnNode)insn).cst instanceof String) {
                    LdcInsnNode ldc = (LdcInsnNode)insn;
                    String original = (String)ldc.cst;
                    if (original.startsWith(" !\"#$%") && original.contains("ABCDEFGHIJKLMNOPQRSTUVWXYZ")) {
                        start = original.length() + 32;
                        ldc.cst = original + Russian.LETTERS;
                    } else if (!name.equals("fr") || !m.name.equals("<init>")) {
                        ldc.cst = Russian.text(original);
                    }
                }
                if (key.equals("ee.a(IIF)V") && op == RETURN) {
                    code.insertBefore(insn, new VarInsnNode(ALOAD,0));
                    code.insertBefore(insn, new VarInsnNode(ILOAD,1));
                    code.insertBefore(insn, new VarInsnNode(ILOAD,2));
                    code.insertBefore(insn, new MethodInsnNode(INVOKESTATIC,"ItemHints","draw","(Lee;II)V"));
                }
                if (key.equals("cx.a()V") && !enabled && op == PUTFIELD) {
                    FieldInsnNode field = (FieldInsnNode)insn;
                    if (field.owner.equals("fk") && field.name.equals("e") && insn.getPrevious().getOpcode() == ICONST_0) {
                        code.set(insn.getPrevious(), new InsnNode(ICONST_1));
                        enabled = true;
                    }
                }
                if (key.equals("cx.a(Lfk;)V") && op == RETURN) {
                    code.insertBefore(insn, new VarInsnNode(ALOAD, 0));
                    code.insertBefore(insn, new VarInsnNode(ALOAD, 1));
                    code.insertBefore(insn, new MethodInsnNode(INVOKESTATIC,"Tutorial","click","(Lbh;Lfk;)V"));
                }
                if (key.equals("cx.<init>()V") && op == RETURN) {
                    code.insertBefore(insn, new VarInsnNode(ALOAD, 0));
                    code.insertBefore(insn, new MethodInsnNode(INVOKESTATIC,"Russian","splash","()Ljava/lang/String;"));
                    code.insertBefore(insn, new FieldInsnNode(PUTFIELD,"cx","l","Ljava/lang/String;"));
                }
                if (key.equals("fr.a(I)Ljava/lang/String;")) {
                    if (op == GETFIELD && ((FieldInsnNode)insn).desc.equals("Ljava/lang/String;")) code.insert(insn, translate());
                    if (op == INVOKESTATIC && ((MethodInsnNode)insn).name.equals("getKeyName")) code.insert(insn, translate());
                }
            }
        }
        if (name.equals("kd")) {
            if (start < 32) throw new IllegalStateException("Missing Alpha alphabet");
            for (Object method : node.methods) {
                InsnList code = ((MethodNode)method).instructions;
                for (AbstractInsnNode insn : code.toArray()) {
                    if (insn instanceof MethodInsnNode && ((MethodInsnNode)insn).owner.equals("javax/imageio/ImageIO")) {
                        InsnList patch = new InsnList();
                        patch.add(new LdcInsnNode(start));
                        patch.add(new MethodInsnNode(INVOKESTATIC,"Russian","font",
                            "(Ljava/awt/image/BufferedImage;I)Ljava/awt/image/BufferedImage;"));
                        code.insert(insn, patch);
                    }
                }
            }
        }
        if (name.equals("cx") && !enabled) throw new IllegalStateException("Missing Alpha tutorial button");
        ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS);
        node.accept(writer);
        return writer.toByteArray();
    }
}
