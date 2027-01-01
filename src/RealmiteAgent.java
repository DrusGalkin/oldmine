import java.lang.instrument.ClassFileTransformer;
import java.lang.instrument.Instrumentation;
import java.security.ProtectionDomain;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

/** In-memory hooks for the pinned client. The original signed JAR stays untouched. */
public final class RealmiteAgent implements ClassFileTransformer, Opcodes {
    private static final Set<String> TARGETS = new HashSet<>(Arrays.asList("ly", "dw", "ke", "nv", "bs", "y", "ey", "bu", "ab", "jh", "ge"));

    private static boolean vanilla;

    public static void premain(String args, Instrumentation inst) {
        vanilla = "vanilla".equals(args);
        // Resolve the transformer dependency before class loading starts.
        if (LanguageHooks.TARGETS.isEmpty()) throw new IllegalStateException("Missing language hooks");
        inst.addTransformer(new RealmiteAgent());
    }

    private static MethodInsnNode hook(String name, String descriptor) {
        return new MethodInsnNode(INVOKESTATIC, "Realmite", name, descriptor);
    }

    private static byte[] skinHooks(byte[] input) {
        ClassNode node = new ClassNode();
        new ClassReader(input).accept(node, 0);
        for (Object method : node.methods) {
            MethodNode m = (MethodNode)method;
            if (node.name.equals("kz") && m.name.equals("run") && m.desc.equals("()V")) {
                // Keep the original asynchronous thread and the vanilla skin processor.
                m.instructions.clear();
                m.tryCatchBlocks.clear();
                if (m.localVariables != null) m.localVariables.clear();
                m.visitVarInsn(ALOAD, 0);
                m.visitFieldInsn(GETFIELD, "kz", "c", "Lcc;");
                m.visitVarInsn(ALOAD, 0);
                m.visitFieldInsn(GETFIELD, "kz", "a", "Ljava/lang/String;");
                m.visitVarInsn(ALOAD, 0);
                m.visitFieldInsn(GETFIELD, "kz", "b", "Lhb;");
                m.visitMethodInsn(INVOKESTATIC, "OldmineSkins", "load", "(Lcc;Ljava/lang/String;Lhb;)V");
                m.visitInsn(RETURN);
            } else {
                for (AbstractInsnNode n : m.instructions.toArray())
                    if (n instanceof LdcInsnNode && "http://www.minecraft.net/skin/".equals(((LdcInsnNode)n).cst))
                        ((LdcInsnNode)n).cst = OldmineSkins.PREFIX;
            }
        }
        ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS);
        node.accept(writer);
        return writer.toByteArray();
    }

    @Override public byte[] transform(ClassLoader loader, String name, Class<?> previous,
                                     ProtectionDomain domain, byte[] input) {
        if ("bi".equals(name) || "ns".equals(name) || "kz".equals(name))
            return skinHooks(input);
        boolean translate = LanguageHooks.TARGETS.contains(name);
        if (translate) input = LanguageHooks.apply(name, input);
        if (vanilla || !TARGETS.contains(name)) return translate ? input : null;
        ClassNode node = new ClassNode();
        new ClassReader(input).accept(node, 0);
        int changes = 0;
        for (Object method : node.methods) {
            MethodNode m = (MethodNode) method;
            String key = name + "." + m.name + m.desc;
            InsnList code = m.instructions;
            if (key.equals("y.a(Lly;)Z") || key.equals("bs.a(Lev;Lly;)F")) {
                int slot = name.equals("y") ? 1 : 2;
                InsnList head = new InsnList();
                head.add(new VarInsnNode(ALOAD, slot));
                head.add(hook("toolTarget", "(Lly;)Lly;"));
                head.add(new VarInsnNode(ASTORE, slot));
                code.insert(head);
                changes++;
            }
            for (AbstractInsnNode insn : code.toArray()) {
                int op = insn.getOpcode();
                if ((key.equals("ge.a(Lhm;)V") || key.equals("ge.b(Lhm;)V")) && op==RETURN) {
                    code.insertBefore(insn, new VarInsnNode(ALOAD,0));
                    code.insertBefore(insn, new VarInsnNode(ALOAD,1));
                    code.insertBefore(insn,new MethodInsnNode(INVOKESTATIC,"DivineSummon",
                        m.name.equals("a")?"save":"load","(Lge;Lhm;)V"));
                } else if ((name.equals("ab") || name.equals("jh")) && insn instanceof LdcInsnNode &&
                        "/gui/items.png".equals(((LdcInsnNode)insn).cst)) {
                    // ItemStack in hand, on the ground, or in a GUI slot.
                    int slot = name.equals("jh") ? 1 : m.desc.startsWith("(Ldx;") ? 10 : 3;
                    code.insertBefore(insn, new VarInsnNode(ALOAD, slot));
                    code.set(insn, new MethodInsnNode(INVOKESTATIC,"Divine","texture","(Lev;)Ljava/lang/String;"));
                } else if (key.equals("ly.<clinit>()V") && op == RETURN) {
                    code.insertBefore(insn, hook("register", "()V"));
                } else if (key.equals("dw.<init>()V") && op == RETURN) {
                    code.insertBefore(insn, new VarInsnNode(ALOAD, 0));
                    code.insertBefore(insn, hook("recipes", "(Ldw;)V"));
                } else if (key.equals("dw.a([I)Lev;") && op == ACONST_NULL) {
                    code.insertBefore(insn, new VarInsnNode(ALOAD,1));
                    code.set(insn, new MethodInsnNode(INVOKESTATIC,"DivineRecipes","mix","([I)Lev;"));
                } else if (key.equals("ke.d(I)I") && op == ICONST_M1) {
                    code.insertBefore(insn, new VarInsnNode(ILOAD, 1));
                    code.set(insn, hook("smelt", "(I)I"));
                } else if (key.equals("nv.b(II)Lga;") && op == ARETURN) {
                    code.insertBefore(insn, new InsnNode(DUP));
                    code.insertBefore(insn, hook("generate", "(Lga;)V"));
                } else if (key.equals("bu.<clinit>()V") && op == PUTSTATIC &&
                        ((FieldInsnNode) insn).name.equals("i") && ((FieldInsnNode) insn).desc.equals("[Ljava/lang/String;")) {
                    // Keep the five original armor prefixes in their original order.
                    code.insertBefore(insn, new MethodInsnNode(INVOKESTATIC, "RealmiteArt", "armorNames",
                        "([Ljava/lang/String;)[Ljava/lang/String;"));
                } else if (name.equals("ey") && op == INVOKEVIRTUAL) {
                    MethodInsnNode call = (MethodInsnNode) insn;
                    if (!call.owner.equals("java/lang/Class") || !call.name.equals("getResourceAsStream")) continue;
                    code.set(insn, new MethodInsnNode(INVOKESTATIC, "RealmiteArt", "open",
                        "(Ljava/lang/Class;Ljava/lang/String;)Ljava/io/InputStream;"));
                } else continue;
                changes++;
            }
        }
        if (changes != (name.equals("ey") ? 6 : (name.equals("ab") || name.equals("dw") || name.equals("ge")) ? 2 : 1)) {
            // A thrown transformer exception would silently load the vanilla class.
            System.err.println("[Realmite] unexpected a1.1.0 hook count for " + name + ": " + changes);
            return new byte[0];
        }
        ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS);
        node.accept(writer);
        System.out.println("[Realmite] " + name + " hooks=" + changes);
        return writer.toByteArray();
    }
}
