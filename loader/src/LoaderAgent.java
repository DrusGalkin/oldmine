import java.lang.instrument.*;
import java.security.ProtectionDomain;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

/** Hook the pinned Alpha game classes only. Never transform classes from mod archives. */
public final class LoaderAgent implements ClassFileTransformer, Opcodes {
    public static void premain(String args, Instrumentation inst) { inst.addTransformer(new LoaderAgent()); }

    public byte[] transform(ClassLoader loader, String name, Class<?> previous, ProtectionDomain domain, byte[] input) {
        if (!"ab".equals(name) && !"jh".equals(name) && !"ke".equals(name) && !"ey".equals(name) && !"dw".equals(name) &&
                !"nv".equals(name) && !"y".equals(name) && !"bs".equals(name) &&
                !"dm".equals(name) && !"bi".equals(name) && !"net/minecraft/client/Minecraft".equals(name)) return null;
        if (domain == null || domain.getCodeSource() == null || domain.getCodeSource().getLocation() == null) return null;
        String path = domain.getCodeSource().getLocation().getPath();
        if (!path.endsWith("/a1.1.0.jar") && !path.endsWith("/a1.1.0.jar!/" + name + ".class")) return null;
        ClassNode node = new ClassNode();
        new ClassReader(input).accept(node, 0);
        int changes = 0;
        for (Object method : node.methods) {
            MethodNode m = (MethodNode) method;
            InsnList code = m.instructions;
            if (name.equals("net/minecraft/client/Minecraft") && m.name.equals("i") && m.desc.equals("()V")) {
                InsnList tick = new InsnList();
                tick.add(new VarInsnNode(ALOAD,0));
                tick.add(new MethodInsnNode(INVOKESTATIC,"AlphaClient","tick","(Lnet/minecraft/client/Minecraft;)V"));
                tick.add(new InsnNode(ICONST_1));
                tick.add(new MethodInsnNode(INVOKESTATIC,"cpw/mods/fml/common/registry/TickRegistry","client","(Z)V"));
                for (AbstractInsnNode end : code.toArray()) if (end.getOpcode() == RETURN) {
                    code.insertBefore(end,new InsnNode(ICONST_0));
                    code.insertBefore(end,new MethodInsnNode(INVOKESTATIC,"cpw/mods/fml/common/registry/TickRegistry","client","(Z)V"));
                }
                code.insert(tick);
                changes++;
            }
            if (m.name.equals("a") && ((name.equals("y") && m.desc.equals("(Lly;)Z")) ||
                    (name.equals("bs") && m.desc.equals("(Lev;Lly;)F")))) {
                int slot = name.equals("y") ? 1 : 2;
                InsnList head = new InsnList();
                head.add(new VarInsnNode(ALOAD, slot));
                head.add(new MethodInsnNode(INVOKESTATIC, "AlphaContent", "toolTarget", "(Lly;)Lly;"));
                head.add(new VarInsnNode(ASTORE, slot));
                code.insert(head);
                changes++;
            }
            boolean armorFactor = false;
            for (AbstractInsnNode insn : code.toArray()) {
                int op = insn.getOpcode();
                if ((name.equals("ab") || name.equals("jh")) && insn instanceof LdcInsnNode &&
                        "/gui/items.png".equals(((LdcInsnNode)insn).cst)) {
                    int slot=name.equals("jh") ? 1 : m.desc.startsWith("(Ldx;") ? 10 : 3;
                    code.insertBefore(insn,new VarInsnNode(ALOAD,slot));
                    code.set(insn,new MethodInsnNode(INVOKESTATIC,"ItemPages","texture","(Lev;)Ljava/lang/String;"));
                    changes++;
                    continue;
                }
                if (name.equals("dm") && m.name.equals("a") && m.desc.equals("(Lkh;I)Z")) {
                    if (op == INVOKEVIRTUAL) {
                        MethodInsnNode call = (MethodInsnNode)insn;
                        if (!call.owner.equals("eu")) continue;
                        if (call.name.equals("f") && call.desc.equals("()I")) { armorFactor = true; continue; }
                        if (!call.name.equals("e") || !call.desc.equals("(I)V")) continue;
                        code.insertBefore(insn,new VarInsnNode(ALOAD,0));
                        code.set(insn,new MethodInsnNode(INVOKESTATIC,"AlphaCombat","wear","(Leu;ILdm;)V"));
                    } else if (armorFactor && op == IMUL) {
                        armorFactor = false;
                        code.insertBefore(insn,new VarInsnNode(ALOAD,0));
                        code.set(insn,new MethodInsnNode(INVOKESTATIC,"AlphaCombat","mitigate","(IILdm;)I"));
                    } else continue;
                } else if (name.equals("bi") && m.name.equals("a") && m.desc.equals("(Lkh;)V") && op == INVOKEVIRTUAL) {
                    MethodInsnNode call = (MethodInsnNode)insn;
                    if (!call.owner.equals("ev") || !call.name.equals("a") || !call.desc.equals("(Lge;)V")) continue;
                    code.insertBefore(insn,new VarInsnNode(ALOAD,0));
                    code.set(insn,new MethodInsnNode(INVOKESTATIC,"AlphaCombat","hit","(Lev;Lge;Ldm;)V"));
                } else if (name.equals("nv") && m.name.equals("b") && m.desc.equals("(II)Lga;") && op == ARETURN) {
                    code.insertBefore(insn, new InsnNode(DUP));
                    code.insertBefore(insn, new MethodInsnNode(INVOKESTATIC, "AlphaContent", "generate", "(Lga;)V"));
                } else if (name.equals("ke") && m.name.equals("j") && m.desc.equals("()Z") && op==INVOKESPECIAL &&
                        ((MethodInsnNode)insn).name.equals("d") && ((MethodInsnNode)insn).desc.equals("(I)I")) {
                    // Fail the normal can-smelt check before consuming fuel or input if the entire batch won't fit.
                    code.insert(insn,new MethodInsnNode(INVOKESTATIC,"AlphaContent","checkCapacity","(ILke;)I"));
                    code.insert(insn,new VarInsnNode(ALOAD,0));
                } else if (name.equals("ke") && m.name.equals("i") && m.desc.equals("()V") && op==ICONST_1 &&
                        (insn.getNext().getOpcode()==IADD || insn.getNext().getOpcode()==INVOKESPECIAL)) {
                    code.insertBefore(insn,new VarInsnNode(ALOAD,0));
                    code.set(insn,new MethodInsnNode(INVOKESTATIC,"AlphaContent","yieldCount","(Lke;)I"));
                } else if (name.equals("ke") && m.name.equals("a") && m.desc.equals("(Lev;)I") && op==ICONST_0) {
                    code.insertBefore(insn,new VarInsnNode(ALOAD,1));
                    code.set(insn,new MethodInsnNode(INVOKESTATIC,"AlphaContent","fuel","(Lev;)I"));
                } else if (name.equals("ke") && m.name.equals("d") && m.desc.equals("(I)I") && op == ICONST_M1) {
                    code.insertBefore(insn, new VarInsnNode(ILOAD, 1));
                    code.set(insn, new MethodInsnNode(INVOKESTATIC, "AlphaContent", "furnace", "(I)I"));
                } else if (name.equals("dw") && m.name.equals("a") && m.desc.equals("([I)Lev;") && op == ACONST_NULL) {
                    code.insertBefore(insn, new VarInsnNode(ALOAD, 1));
                    code.set(insn, new MethodInsnNode(INVOKESTATIC, "AlphaContent", "fallback", "([I)Lev;"));
                } else if (name.equals("ey") && op == INVOKEVIRTUAL) {
                    MethodInsnNode call = (MethodInsnNode) insn;
                    if (!call.owner.equals("java/lang/Class") || !call.name.equals("getResourceAsStream")) continue;
                    code.set(insn, new MethodInsnNode(INVOKESTATIC, "AlphaTextures", "open",
                            "(Ljava/lang/Class;Ljava/lang/String;)Ljava/io/InputStream;"));
                } else continue;
                changes++;
            }
        }
        if (changes != (name.equals("ey") || name.equals("ke") ? 6 : name.equals("dm") || name.equals("ab") ? 2 : 1)) {
            System.err.println("[OldMine] Unexpected Alpha hook count: " + name + " " + changes);
            return new byte[0];
        }
        ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS);
        node.accept(writer);
        System.out.println("[OldMine] Alpha hooks " + name + "=" + changes);
        return writer.toByteArray();
    }
}
