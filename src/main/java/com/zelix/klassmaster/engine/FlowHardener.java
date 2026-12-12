package com.zelix.klassmaster.engine;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.tree.analysis.Analyzer;
import org.objectweb.asm.tree.analysis.BasicInterpreter;
import org.objectweb.asm.tree.analysis.BasicValue;
import org.objectweb.asm.tree.analysis.Frame;

import java.io.*;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

public class FlowHardener {
    private static final int MIN_INSN_COUNT = 6;
    private static final int MAX_CODE_SIZE = 60000;

    public static void harden(File jarFile) {
        if (jarFile == null || !jarFile.isFile()) {
            return;
        }
        if ("false".equalsIgnoreCase(System.getProperty("zkm.flow.harden", "true"))) {
            return;
        }
        File tmp = new File(jarFile.getAbsolutePath() + ".hardening");
        try {
            String[] args = new String[]{jarFile.getAbsolutePath(), tmp.getAbsolutePath()};
            run(args, false);
            if (tmp.isFile() && tmp.length() > 0) {
                java.nio.file.Files.move(tmp.toPath(), jarFile.toPath(),
                        java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (Throwable t) {
            try {
                tmp.delete();
            } catch (Throwable ignored) {
            }
        }
    }

    public static void main(String[] args) throws Exception {
        run(args, true);
    }

    private static void run(String[] args, boolean verboseOut) throws Exception {
        if (args.length < 2) {
            System.out.println("用法: FlowHardener <in.jar> <out.jar> [-v]");
            return;
        }
        boolean verbose = verboseOut && args.length > 2 && "-v".equals(args[2]);

        Map<String, byte[]> entries = readJar(args[0]);
        Map<String, byte[]> out = new LinkedHashMap<>();
        int clsTotal = 0, clsChanged = 0, mTotal = 0, mFlat = 0, mSkip = 0;

        for (Map.Entry<String, byte[]> e : entries.entrySet()) {
            String name = e.getKey();
            byte[] data = e.getValue();
            if (!name.endsWith(".class")) {
                out.put(name, data);
                continue;
            }
            clsTotal++;
            try {
                Result r = processClass(data, verbose);
                out.put(name, r.data);
                mTotal += r.total;
                mFlat += r.flat;
                mSkip += r.skipped;
                if (r.flat > 0) {
                    clsChanged++;
                }
            } catch (Throwable t) {
                out.put(name, data);
                if (verbose) {
                    System.out.println("  ! 跳过类 " + name + " : " + t);
                }
            }
        }

        writeJar(args[1], out);
        if (verboseOut) System.out.println("类 " + clsTotal + " 个，其中 " + clsChanged + " 个被改写");
        if (verboseOut) System.out.println("方法 " + mTotal + " 个，平坦化 " + mFlat + " 个，跳过 " + mSkip + " 个");
    }

    private static final class Result {
        byte[] data;
        int total;
        int flat;
        int skipped;
    }

    private static Result processClass(byte[] data, boolean verbose) {
        ClassReader cr = new ClassReader(data);
        ClassNode cn = new ClassNode();
        cr.accept(cn, ClassReader.SKIP_FRAMES);

        Result res = new Result();
        boolean any = false;

        for (MethodNode mn : cn.methods) {
            if ((mn.access & (Opcodes.ACC_ABSTRACT | Opcodes.ACC_NATIVE)) != 0) {
                continue;
            }
            res.total++;
            if (flatten(mn, verbose, cn.name)) {
                res.flat++;
                any = true;
            } else {
                res.skipped++;
            }
        }

        if (!any) {
            res.data = data;
            return res;
        }

        try {
            ClassWriter cw = new ClassWriter(ClassWriter.COMPUTE_FRAMES | ClassWriter.COMPUTE_MAXS) {
                @Override
                protected String getCommonSuperClass(String type1, String type2) {
                    return "java/lang/Object";
                }
            };
            cn.accept(cw);
            res.data = cw.toByteArray();
        } catch (Throwable t) {
            res.data = data;
            res.flat = 0;
        }
        return res;
    }

    private static boolean flatten(MethodNode mn, boolean verbose, String owner) {
        if ("<init>".equals(mn.name)) {
            return false;
        }
        if (mn.tryCatchBlocks != null && !mn.tryCatchBlocks.isEmpty()) {
            return false;
        }
        if (mn.instructions.size() < MIN_INSN_COUNT) {
            return false;
        }

        InsnList insns = mn.instructions;

        for (AbstractInsnNode n = insns.getFirst(); n != null; ) {
            AbstractInsnNode next = n.getNext();
            if (n instanceof FrameNode) {
                insns.remove(n);
            }
            n = next;
        }

        for (AbstractInsnNode n = insns.getFirst(); n != null; n = n.getNext()) {
            int op = n.getOpcode();
            if (op == Opcodes.MONITORENTER || op == Opcodes.MONITOREXIT
                    || op == Opcodes.TABLESWITCH || op == Opcodes.LOOKUPSWITCH
                    || op == Opcodes.JSR || op == Opcodes.RET) {
                return false;
            }
        }

        Frame<BasicValue>[] frames;
        try {
            Analyzer<BasicValue> analyzer = new Analyzer<>(new BasicInterpreter());
            frames = analyzer.analyze(owner, mn);
        } catch (Throwable t) {
            return false;
        }

        Set<LabelNode> targets = new HashSet<>();
        for (AbstractInsnNode n = insns.getFirst(); n != null; n = n.getNext()) {
            if (n instanceof JumpInsnNode) {
                targets.add(((JumpInsnNode) n).label);
            }
        }

        for (LabelNode l : targets) {
            int idx = insns.indexOf(l);
            if (idx < 0 || idx >= frames.length || frames[idx] == null || frames[idx].getStackSize() != 0) {
                return false;
            }
        }

        int argsEnd = ((mn.access & Opcodes.ACC_STATIC) != 0) ? 0 : 1;
        for (org.objectweb.asm.Type t : org.objectweb.asm.Type.getArgumentTypes(mn.desc)) {
            argsEnd += t.getSize();
        }
        int maxLocals = mn.maxLocals;

        int[] slotType = new int[maxLocals];
        for (Frame<BasicValue> f : frames) {
            if (f == null) {
                continue;
            }
            for (int i = argsEnd; i < maxLocals; i++) {
                int t = classify(f.getLocal(i));
                if (t == 0) {
                    continue;
                }
                if (slotType[i] != 0 && slotType[i] != t) {
                    return false;
                }
                slotType[i] = t;
            }
        }

        InsnList init = new InsnList();
        for (int i = argsEnd; i < maxLocals; i++) {
            switch (slotType[i]) {
                case TYPE_INT:
                    init.add(new InsnNode(Opcodes.ICONST_0));
                    init.add(new VarInsnNode(Opcodes.ISTORE, i));
                    break;
                case TYPE_LONG:
                    init.add(new InsnNode(Opcodes.LCONST_0));
                    init.add(new VarInsnNode(Opcodes.LSTORE, i));
                    i++;
                    break;
                case TYPE_FLOAT:
                    init.add(new InsnNode(Opcodes.FCONST_0));
                    init.add(new VarInsnNode(Opcodes.FSTORE, i));
                    break;
                case TYPE_DOUBLE:
                    init.add(new InsnNode(Opcodes.DCONST_0));
                    init.add(new VarInsnNode(Opcodes.DSTORE, i));
                    i++;
                    break;
                case TYPE_REF:
                    init.add(new InsnNode(Opcodes.ACONST_NULL));
                    init.add(new VarInsnNode(Opcodes.ASTORE, i));
                    break;
                default:
                    break;
            }
        }

        List<Block> blocks = new ArrayList<>();
        Block cur = new Block();
        for (AbstractInsnNode n = insns.getFirst(); n != null; n = n.getNext()) {
            boolean isTargetLabel = n instanceof LabelNode && targets.contains(n);
            if (isTargetLabel && !cur.insns.isEmpty()) {
                blocks.add(cur);
                cur = new Block();
            }
            cur.insns.add(n);
            if (isTerminator(n)) {
                blocks.add(cur);
                cur = new Block();
            }
        }
        if (!cur.insns.isEmpty()) {
            blocks.add(cur);
        }

        if (blocks.size() < 2) {
            blocks.clear();
            Block b = new Block();
            int pos = 0;
            for (AbstractInsnNode n = insns.getFirst(); n != null; n = n.getNext(), pos++) {
                boolean atEmptyStack = !(n instanceof LabelNode)
                        && pos < frames.length
                        && frames[pos] != null
                        && frames[pos].getStackSize() == 0;
                if (atEmptyStack && b.insns.size() >= 3) {
                    blocks.add(b);
                    b = new Block();
                }
                b.insns.add(n);
                if (isTerminator(n)) {
                    blocks.add(b);
                    b = new Block();
                }
            }
            if (!b.insns.isEmpty()) {
                blocks.add(b);
            }
        }

        if (blocks.size() < 2) {
            return false;
        }

        Map<LabelNode, Integer> labelToBlock = new HashMap<>();
        for (int i = 0; i < blocks.size(); i++) {
            for (AbstractInsnNode n : blocks.get(i).insns) {
                if (n instanceof LabelNode) {
                    labelToBlock.put((LabelNode) n, i);
                }
            }
        }

        for (int i = 0; i < blocks.size(); i++) {
            Block b = blocks.get(i);
            AbstractInsnNode last = b.insns.get(b.insns.size() - 1);
            if (last instanceof JumpInsnNode) {
                Integer t = labelToBlock.get(((JumpInsnNode) last).label);
                if (t == null) {
                    return false;
                }
            }
        }

        int stateSlot = mn.maxLocals;
        int guardSlot = stateSlot + 1;
        mn.maxLocals += 2;

        int nBlocks = blocks.size();
        int[] states = new int[nBlocks];
        Random rnd = new Random(0x5DEECE66DL ^ owner.hashCode() ^ mn.name.hashCode());
        Set<Integer> used = new HashSet<>();
        for (int i = 0; i < nBlocks; i++) {
            int v;
            do {
                v = rnd.nextInt();
            } while (v == 0 || !used.add(v));
            states[i] = v;
        }

        int[] guards = new int[nBlocks];
        for (int i = 0; i < nBlocks; i++) {
            int v;
            do {
                v = rnd.nextInt();
            } while (v == 0 || !used.add(v));
            guards[i] = v;
        }

        int[] encoded = new int[nBlocks];
        for (int i = 0; i < nBlocks; i++) {
            int v;
            boolean dup;
            do {
                v = states[i] ^ guards[i];
                dup = false;
                for (int k = 0; k < i; k++) {
                    if (encoded[k] == v) {
                        dup = true;
                        break;
                    }
                }
                if (dup) {
                    guards[i] = rnd.nextInt();
                }
            } while (dup || v == 0);
            encoded[i] = v;
        }

        LabelNode loopStart = new LabelNode();
        LabelNode[] caseLabels = new LabelNode[nBlocks];
        for (int i = 0; i < nBlocks; i++) {
            caseLabels[i] = new LabelNode();
        }
        LabelNode defaultLabel = new LabelNode();

        Integer[] order = new Integer[nBlocks];
        for (int i = 0; i < nBlocks; i++) {
            order[i] = i;
        }
        Arrays.sort(order, new Comparator<Integer>() {
            @Override
            public int compare(Integer a, Integer b) {
                return Integer.compare(encoded[a], encoded[b]);
            }
        });
        int[] keys = new int[nBlocks];
        LabelNode[] sortedLabels = new LabelNode[nBlocks];
        for (int k = 0; k < nBlocks; k++) {
            keys[k] = encoded[order[k]];
            sortedLabels[k] = caseLabels[order[k]];
        }

        InsnList out = new InsnList();
        out.add(init);
        out.add(pushInt(guards[0]));
        out.add(new VarInsnNode(Opcodes.ISTORE, guardSlot));
        out.add(pushInt(encoded[0]));
        out.add(new VarInsnNode(Opcodes.ISTORE, stateSlot));
        out.add(loopStart);
        out.add(new VarInsnNode(Opcodes.ILOAD, stateSlot));
        out.add(new LookupSwitchInsnNode(defaultLabel, keys, sortedLabels));

        for (int i = 0; i < blocks.size(); i++) {
            Block b = blocks.get(i);
            out.add(caseLabels[i]);

            out.add(new VarInsnNode(Opcodes.ILOAD, stateSlot));
            out.add(new VarInsnNode(Opcodes.ILOAD, guardSlot));
            out.add(new InsnNode(Opcodes.IXOR));
            out.add(pushInt(states[i]));
            LabelNode okLabel = new LabelNode();
            out.add(new JumpInsnNode(Opcodes.IF_ICMPEQ, okLabel));
            out.add(new JumpInsnNode(Opcodes.GOTO, defaultLabel));
            out.add(okLabel);

            List<LabelNode> tramps = new ArrayList<>();
            List<Integer> trampTargets = new ArrayList<>();
            boolean terminated = false;

            for (int j = 0; j < b.insns.size(); j++) {
                AbstractInsnNode n = b.insns.get(j);
                int op = n.getOpcode();

                if (n instanceof JumpInsnNode) {
                    JumpInsnNode jn = (JumpInsnNode) n;
                    Integer tgt = labelToBlock.get(jn.label);
                    if (tgt == null) {
                        return false;
                    }
                    if (op == Opcodes.GOTO) {
                        emitTransition(out, encoded, guards, tgt, guardSlot, stateSlot, loopStart);
                        terminated = true;
                        break;
                    } else {
                        LabelNode tramp = new LabelNode();
                        tramps.add(tramp);
                        trampTargets.add(tgt);
                        out.add(new JumpInsnNode(op, tramp));
                    }
                } else if (op == Opcodes.RETURN || op == Opcodes.IRETURN || op == Opcodes.LRETURN
                        || op == Opcodes.FRETURN || op == Opcodes.DRETURN || op == Opcodes.ARETURN
                        || op == Opcodes.ATHROW) {
                    out.add(n);
                    terminated = true;
                    break;
                } else {
                    out.add(n);
                }
            }

            for (int t = 0; t < tramps.size(); t++) {
                out.add(tramps.get(t));
                emitTransition(out, encoded, guards, trampTargets.get(t), guardSlot, stateSlot, loopStart);
            }

            if (!terminated) {
                int next = (i + 1 < blocks.size()) ? i + 1 : 0;
                emitTransition(out, encoded, guards, next, guardSlot, stateSlot, loopStart);
            }
        }

        out.add(defaultLabel);
        out.add(new TypeInsnNode(Opcodes.NEW, "java/lang/IllegalStateException"));
        out.add(new InsnNode(Opcodes.DUP));
        out.add(new MethodInsnNode(Opcodes.INVOKESPECIAL, "java/lang/IllegalStateException", "<init>", "()V", false));
        out.add(new InsnNode(Opcodes.ATHROW));

        int est = out.size() * 3 + 64;
        if (est > MAX_CODE_SIZE) {
            return false;
        }

        mn.instructions = out;
        if (verbose) {
            System.out.println("    平坦化 " + owner + "." + mn.name + mn.desc + " (" + blocks.size() + " 块)");
        }
        return true;
    }

    private static final int GUARD_SEED = 0x2F1B9C7D;

    private static void emitTransition(InsnList out, int[] encoded, int[] guards, int target,
            int guardSlot, int stateSlot, LabelNode loopStart) {
        out.add(pushInt(guards[target]));
        out.add(new VarInsnNode(Opcodes.ISTORE, guardSlot));

        out.add(pushInt(encoded[target]));
        out.add(new VarInsnNode(Opcodes.ISTORE, stateSlot));
        out.add(new JumpInsnNode(Opcodes.GOTO, loopStart));
    }

    private static final int TYPE_UNUSED = 0;
    private static final int TYPE_INT = 1;
    private static final int TYPE_LONG = 2;
    private static final int TYPE_FLOAT = 3;
    private static final int TYPE_DOUBLE = 4;
    private static final int TYPE_REF = 5;

    private static int classify(BasicValue v) {
        if (v == null || v == BasicValue.UNINITIALIZED_VALUE) {
            return TYPE_UNUSED;
        }
        if (v == BasicValue.INT_VALUE) {
            return TYPE_INT;
        }
        if (v == BasicValue.LONG_VALUE) {
            return TYPE_LONG;
        }
        if (v == BasicValue.FLOAT_VALUE) {
            return TYPE_FLOAT;
        }
        if (v == BasicValue.DOUBLE_VALUE) {
            return TYPE_DOUBLE;
        }
        return TYPE_REF;
    }

    private static AbstractInsnNode pushInt(int v) {
        if (v >= -1 && v <= 5) {
            return new InsnNode(Opcodes.ICONST_0 + v);
        }
        if (v >= Byte.MIN_VALUE && v <= Byte.MAX_VALUE) {
            return new IntInsnNode(Opcodes.BIPUSH, v);
        }
        if (v >= Short.MIN_VALUE && v <= Short.MAX_VALUE) {
            return new IntInsnNode(Opcodes.SIPUSH, v);
        }
        return new LdcInsnNode(v);
    }

    private static boolean isTerminator(AbstractInsnNode n) {
        int op = n.getOpcode();
        return op == Opcodes.GOTO || op == Opcodes.RETURN || op == Opcodes.IRETURN
                || op == Opcodes.LRETURN || op == Opcodes.FRETURN || op == Opcodes.DRETURN
                || op == Opcodes.ARETURN || op == Opcodes.ATHROW || op == Opcodes.TABLESWITCH
                || op == Opcodes.LOOKUPSWITCH;
    }

    private static final class Block {
        final List<AbstractInsnNode> insns = new ArrayList<>();
    }

    private static Map<String, byte[]> readJar(String path) throws IOException {
        Map<String, byte[]> map = new LinkedHashMap<>();
        try (ZipFile zf = new ZipFile(path)) {
            Enumeration<? extends ZipEntry> en = zf.entries();
            while (en.hasMoreElements()) {
                ZipEntry e = en.nextElement();
                if (e.isDirectory()) {
                    continue;
                }
                try (InputStream in = zf.getInputStream(e)) {
                    map.put(e.getName(), readAll(in));
                }
            }
        }
        return map;
    }

    private static byte[] readAll(InputStream in) throws IOException {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int n;
        while ((n = in.read(buf)) > 0) {
            bos.write(buf, 0, n);
        }
        return bos.toByteArray();
    }

    private static void writeJar(String path, Map<String, byte[]> entries) throws IOException {
        try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(path))) {
            for (Map.Entry<String, byte[]> e : entries.entrySet()) {
                ZipEntry ze = new ZipEntry(e.getKey());
                zos.putNextEntry(ze);
                zos.write(e.getValue());
                zos.closeEntry();
            }
        }
    }
}
