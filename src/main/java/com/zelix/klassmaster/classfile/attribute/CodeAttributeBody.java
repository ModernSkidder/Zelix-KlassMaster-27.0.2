package com.zelix.klassmaster.classfile.attribute;

import com.zelix.klassmaster.classfile.*;
import com.zelix.klassmaster.classfile.constpool.ConstantPool;
import com.zelix.klassmaster.classfile.constpool.ConstantPoolEntry;
import com.zelix.klassmaster.classfile.constpool.ConstantUtf8;
import com.zelix.klassmaster.classfile.constpool.UsedConstantsCollector;
import com.zelix.klassmaster.classfile.hierarchy.*;
import com.zelix.klassmaster.classfile.insn.*;
import com.zelix.klassmaster.config.HiddenOptionFlags;
import com.zelix.klassmaster.config.IgnoreMissingReferencesSpec;
import com.zelix.klassmaster.config.TrimOptions;
import com.zelix.klassmaster.engine.ProcessingStatistics;
import com.zelix.klassmaster.exceptions.*;
import com.zelix.klassmaster.obfuscator.constants.IntegerEncryptionExclusions;
import com.zelix.klassmaster.obfuscator.constants.LongEncryptionExclusionHandler;
import com.zelix.klassmaster.obfuscator.flow.OpaquePredicateField;
import com.zelix.klassmaster.obfuscator.flow.StaticInitCalleeAnalyzer;
import com.zelix.klassmaster.obfuscator.parameters.MethodParamChangeNode;
import com.zelix.klassmaster.obfuscator.references.ReferenceObfuscator;
import com.zelix.klassmaster.obfuscator.string.StringEncryptionExclusionSpec;
import com.zelix.klassmaster.obfuscator.trim.TrimProcessor;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.util.*;

import java.io.DataOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.*;

public class CodeAttributeBody extends Attribute {
    private int maxStack;
    private int maxLocals;
    private MethodBytecode bytecode;
    private int exceptionTableLength;
    private ExceptionTableEntry[] exceptionTable;
    private int attributeCount;
    private Attribute[] attributes;

    public CodeAttributeBody(ClassFileComponent classFileComponent, int value, String text,
            ClassFileInputStream classFileInputStream, ListMultimap listMultimap, ListMultimap listMultimap1,
            ListMultimap listMultimap2, ListMultimap listMultimap3, ListMultimap listMultimap4,
            ListMultimap listMultimap5, ListMultimap listMultimap6, ListMultimap listMultimap7, PrintWriter printWriter,
            ThreeKeyMultiMap threeKeyMultiMap, ListMultimap listMultimap8) throws ZKMProcessingException, IOException {
        super(classFileComponent, value, text, classFileInputStream, listMultimap);
        this.maxStack = classFileInputStream.readUnsignedShort();
        this.maxLocals = classFileInputStream.readUnsignedShort();
        this.bytecode = new MethodBytecode(
                this, classFileInputStream, listMultimap8, listMultimap2, listMultimap3, listMultimap4, listMultimap5, listMultimap6, listMultimap7
        );
        this.exceptionTableLength = classFileInputStream.readUnsignedShort();
        this.exceptionTable = new ExceptionTableEntry[this.exceptionTableLength];

        for (int i = 0; i < this.exceptionTableLength; i++) {
            this.exceptionTable[i] = new ExceptionTableEntry(this, classFileInputStream, listMultimap8, listMultimap5);
        }

        this.attributeCount = classFileInputStream.readUnsignedShort();
        this.attributes = new Attribute[this.attributeCount];

        for (int i = 0; i < this.attributeCount; i++) {
            this.attributes[i] = Attribute.readAttribute(
                    this,
                    classFileInputStream,
                    this.bytecode.getLocalVariableList(),
                    listMultimap,
                    listMultimap1,
                    listMultimap2,
                    listMultimap3,
                    listMultimap4,
                    listMultimap5,
                    listMultimap6,
                    listMultimap7,
                    printWriter,
                    listMultimap8,
                    threeKeyMultiMap
            );
            if (this.attributes[i] instanceof AbstractStackMapAttribute) {
                ((ProgramClass) this.getOwningClass()).setHasStackMaps(true);
            } else if (this.attributes[i] instanceof LineNumberTableAttribute) {
                ((ProgramClass) this.getOwningClass()).setHasLineNumberTables(true);
            }
        }
    }

    public CodeAttributeBody(ConstantUtf8 constantUtf8, int maxStack, int maxLocals, MethodBytecode methodBytecode1,
            ExceptionHandlerSpec[] exceptionHandlerSpecs) {
        super(null, constantUtf8, methodBytecode1.getSerializedLength() + exceptionHandlerSpecs.length * 8);
        this.maxStack = maxStack;
        this.maxLocals = maxLocals;
        this.bytecode = methodBytecode1;
        this.bytecode.setParent(this);
        this.exceptionTableLength = exceptionHandlerSpecs.length;
        this.exceptionTable = new ExceptionTableEntry[this.exceptionTableLength];

        for (int i = 0; i < this.exceptionTableLength; i++) {
            ExceptionHandlerSpec exceptionHandlerSpec = exceptionHandlerSpecs[i];
            this.exceptionTable[i] = new ExceptionTableEntry(
                    this,
                    exceptionHandlerSpec.getCatchType(),
                    exceptionHandlerSpec.getStartLabel(),
                    exceptionHandlerSpec.getEndLabel(),
                    exceptionHandlerSpec.getHandlerLabel()
            );
        }

        this.attributeCount = 0;
        this.attributes = new Attribute[this.attributeCount];
    }

    public CodeAttributeBody(RawCodeAttribute rawCodeAttribute) throws ZKMProcessingException, IOException {
        super(rawCodeAttribute.getParent(), rawCodeAttribute.getNameConstant(), rawCodeAttribute.getLength());
        this.maxStack = rawCodeAttribute.getMaxStack();
        this.maxLocals = rawCodeAttribute.getMaxLocals();
        ListMultimap listMultimap = new ListMultimap();
        ListMultimap listMultimap1 = new ListMultimap();
        ListMultimap listMultimap2 = new ListMultimap();
        ListMultimap listMultimap3 = new ListMultimap();
        ListMultimap listMultimap4 = new ListMultimap();
        ListMultimap listMultimap5 = new ListMultimap();
        ListMultimap listMultimap6 = new ListMultimap();
        ListMultimap listMultimap7 = new ListMultimap();
        ListMultimap listMultimap8 = new ListMultimap();
        ThreeKeyMultiMap threeKeyMultiMap = new ThreeKeyMultiMap();
        PrintWriter printWriter = new PrintWriter(new StringWriter());

        try {
            this.bytecode = new MethodBytecode(
                    this, rawCodeAttribute.getCode(), listMultimap, listMultimap1, listMultimap2, listMultimap3, listMultimap4, listMultimap5, listMultimap6
            );
        } catch (IOException iOException) {}

        this.exceptionTableLength = rawCodeAttribute.getExceptionTableLength();
        this.exceptionTable = new ExceptionTableEntry[this.exceptionTableLength];
        ClassFileInputStream classFileInputStream = ClassFileInputStream.fromBytes(rawCodeAttribute.getExceptionTableBytes(), false);

        for (int i = 0; i < this.exceptionTableLength; i++) {
            this.exceptionTable[i] = new ExceptionTableEntry(this, classFileInputStream, listMultimap, listMultimap4);
        }

        this.attributeCount = rawCodeAttribute.getAttributeCount();
        this.attributes = new Attribute[this.attributeCount];
        ClassFileInputStream classFileInputStream1 = ClassFileInputStream.fromBytes(rawCodeAttribute.getAttributeBytes(), false);

        for (int i = 0; i < this.attributeCount; i++) {
            this.attributes[i] = Attribute.readAttribute(
                    this,
                    classFileInputStream1,
                    this.bytecode.getLocalVariableList(),
                    listMultimap7,
                    listMultimap8,
                    listMultimap1,
                    listMultimap2,
                    listMultimap3,
                    listMultimap4,
                    listMultimap5,
                    listMultimap6,
                    printWriter,
                    listMultimap,
                    threeKeyMultiMap
            );
        }

        this.resolveOffsetLabels(listMultimap, printWriter);
        this.bytecode.recomputeOffsets();
    }

    public static int sumFrameSizes(StackMapFrame[] stackMapFrames) {
        int value = 0;

        for (StackMapFrame stackMapFrame : stackMapFrames) {
            value += stackMapFrame.getFrameSize();
        }

        return value;
    }

    public void applyParameterObfuscation(List list1, Map map1, ConstantPool constantPool1, List list2,
            LocalVariableIndex localVariableIndex1, ClassMemberLookup classMemberLookup1, ClassResolver classResolver1,
            boolean flag) throws ZKMException, IOException {
        this.bytecode.applyParameterPacking(list1, map1, constantPool1, list2, localVariableIndex1, classMemberLookup1, classResolver1, flag);
    }

    @Override
    public void collectUsedConstants(char bc, int index, UsedConstantsCollector usedConstantsCollector, char bd) {
        usedConstantsCollector.markUsed(this.nameConstant, this, this.getParent());
        int index2 = 0;

        while (true) {
            if (index2 >= this.exceptionTable.length) {
                index2 = 0;
                break;
            }

            this.exceptionTable[index2].collectUsedConstants('\u0000', 1103830477, usedConstantsCollector, '鞍');
            if (index <= 0) {
                break;
            }

            index2++;
        }

        while (index2 < this.attributes.length) {
            this.attributes[index2].collectUsedConstants('\u0000', 1103830477, usedConstantsCollector, '鞍');
            index2++;
        }

        if (this.bytecode != null) {
            this.bytecode.collectUsedConstants('\u0000', 1103830477, usedConstantsCollector, '鞍');
        }
    }

    public int getMaxStack() {
        return this.maxStack;
    }

    public void setMaxStack(int maxStack) throws ZKMProcessingException {
        if (maxStack <= 65535) {
            this.maxStack = maxStack;
        } else {
            throw new ZKMProcessingException("Stack size greater than 65535 in " + this.getMethodDescription() + ". (" + maxStack + ")");
        }
    }

    public int indexOfStackMapTable() {
        for (int i = 0; i < this.attributes.length; i++) {
            if (this.attributes[i] instanceof StackMapTableAttribute) {
                return i;
            }
        }

        return -1;
    }

    public ListMultimap analyzeReflectionCalls(Map map1, ClasspathClassLoader classpathClassLoader1,
            NestedMultiMap nestedMultiMap, NestedMultiMap nestedMultiMap1, NestedMultiMap nestedMultiMap2,
            CommonSuperTypeResolver commonSuperTypeResolver1, Map map2, Map map3, Map map4, Map map5,
            ClassMemberLookup classMemberLookup1, Map map6, TwoKeyMap twoKeyMap, ListMultimap listMultimap,
            TwoKeyMap twoKeyMap1, TwoKeyMap twoKeyMap2, TwoKeyMap twoKeyMap3, Set set1, List list1, List list2,
            boolean flag) throws ZKMException, IOException {
        return this.bytecode
                .analyzeReflectionCalls(
                        map1,
                        classpathClassLoader1,
                        nestedMultiMap,
                        nestedMultiMap1,
                        nestedMultiMap2,
                        twoKeyMap3,
                        commonSuperTypeResolver1,
                        map2,
                        map3,
                        map4,
                        map5,
                        classMemberLookup1,
                        map6,
                        twoKeyMap,
                        listMultimap,
                        twoKeyMap1,
                        twoKeyMap2,
                        set1,
                        list1,
                        list2,
                        flag
                );
    }

    public void rebuildStackMapTable(CommonSuperTypeResolver commonSuperTypeResolver1,
            ClassHierarchyQuery classHierarchyQuery, ConstantPool constantPool1,
            List list1) throws ZKMException, IOException {
        if (this.bytecode != null) {
            MethodFlowAnalyzer methodFlowAnalyzer = this.bytecode.createFlowAnalyzer(commonSuperTypeResolver1, classHierarchyQuery, true);
            if (!methodFlowAnalyzer.hasFrameLabels()) {
                this.bytecode.setModified(false);
                return;
            }

            if (!this.bytecode.isModified() && !HiddenOptionFlags.REBUILD_ALL_STACK_MAPS) {
                return;
            }

            StackMapTableAttribute stackMapTableAttribute = this.getStackMapTableAttribute();
            ConstantUtf8 constantUtf8;
            Set set1;
            if (stackMapTableAttribute != null) {
                UsedConstantsCollector usedConstantsCollector = new UsedConstantsCollector(31);
                UsedConstantsCollector usedConstantsCollector1 = usedConstantsCollector;
                stackMapTableAttribute.collectUsedConstants('\u0000', 1103830477, usedConstantsCollector1, '鞍');
                set1 = ZKMUtils.createHashSetFrom(usedConstantsCollector.getUsedClasses());
                constantUtf8 = stackMapTableAttribute.getNameConstant();
            } else {
                constantUtf8 = constantPool1.createUtf8Constant("StackMapTable", list1);
                set1 = Collections.emptySet();
            }

            StackMapTableAttribute stackMapTableAttribute1 = new StackMapTableAttribute(this, constantUtf8);
            StackMapTableBuilder stackMapTableBuilder = new StackMapTableBuilder(this.bytecode, methodFlowAnalyzer);
            StackMapTableFrame[] stackMapTableFrames;
            if (HiddenOptionFlags.STACK_MAP_ALGORITHM.equals("1") || this.maxLocals == 0 || !methodFlowAnalyzer.isLocalLivenessConsistent()) {
                stackMapTableFrames = stackMapTableBuilder.buildFrames(stackMapTableAttribute1, constantPool1, set1, list1, false, false);
            } else if (HiddenOptionFlags.STACK_MAP_ALGORITHM.equals("2")) {
                stackMapTableFrames = stackMapTableBuilder.buildFrames(stackMapTableAttribute1, constantPool1, set1, list1, true, false);
            } else if (HiddenOptionFlags.STACK_MAP_ALGORITHM.equals("5") && this.maxLocals > 1 && this.maxLocals <= 20) {
                stackMapTableFrames = stackMapTableBuilder.buildSmallestFrames(this.maxLocals, stackMapTableAttribute1, constantPool1, set1, list1);
            } else {
                ArrayList arrayList = new ArrayList(list1);

                StackMapTableFrame[] stackMapTableFrames1;
                try {
                    stackMapTableFrames1 = stackMapTableBuilder.buildFrames(
                            stackMapTableAttribute1, constantPool1, ZKMUtils.createHashSetFrom(set1), arrayList, false, false
                    );
                } catch (AssertionFailedException assertionFailedException) {
                    throw assertionFailedException;
                }

                ArrayList arrayList1 = new ArrayList(list1);
                StackMapTableFrame[] stackMapTableFrames2 = stackMapTableBuilder.buildFrames(
                        stackMapTableAttribute1, constantPool1, ZKMUtils.createHashSetFrom(set1), arrayList1, true, false
                );
                int index = sumFrameSizes(stackMapTableFrames1);
                int count = sumFrameSizes(stackMapTableFrames2);
                StackMapTableFrame stackMapTableFrame = stackMapTableFrames1[stackMapTableFrames1.length - 1];
                StackMapFrameKind stackMapFrameKind = stackMapTableFrame.getFrameKind();
                Instruction instruction1 = methodFlowAnalyzer.getBlockContaining(stackMapTableFrame.getLabel().getInstructionIndex())
                        .findLastRealInstruction(this.bytecode.getInstructions());
                if (!HiddenOptionFlags.STACK_MAP_ALGORITHM.equals("3")
                        && stackMapFrameKind != StackMapFrameKind.SAME
                        && stackMapFrameKind != StackMapFrameKind.SAME_EXTENDED
                        && stackMapFrameKind != StackMapFrameKind.SAME_LOCALS_1_STACK_ITEM
                        && stackMapFrameKind != StackMapFrameKind.SAME_LOCALS_1_STACK_ITEM_EXTENDED
                        && stackMapFrameKind != StackMapFrameKind.CHOP
                        && instruction1.isReturn()) {
                    ArrayList arrayList2 = new ArrayList(list1);
                    StackMapTableFrame[] stackMapTableFrames3 = stackMapTableBuilder.buildFrames(
                            stackMapTableAttribute1, constantPool1, ZKMUtils.createHashSetFrom(set1), arrayList2, false, true
                    );
                    int bc = sumFrameSizes(stackMapTableFrames3);
                    if (index < count && index < bc) {
                        ZKMUtils.mergeUniqueInto(arrayList, list1);
                        stackMapTableFrames = stackMapTableFrames1;
                    } else if (count < index && count < bc) {
                        ZKMUtils.mergeUniqueInto(arrayList1, list1);
                        stackMapTableFrames = stackMapTableFrames2;
                    } else {
                        ZKMUtils.mergeUniqueInto(arrayList2, list1);
                        stackMapTableFrames = stackMapTableFrames3;
                    }
                } else if (count < index) {
                    ZKMUtils.mergeUniqueInto(arrayList1, list1);
                    stackMapTableFrames = stackMapTableFrames2;
                } else {
                    ZKMUtils.mergeUniqueInto(arrayList, list1);
                    stackMapTableFrames = stackMapTableFrames1;
                }
            }

            stackMapTableAttribute1.setFrames(stackMapTableFrames);
            if (stackMapTableAttribute != null) {
                int bd = this.indexOfStackMapTable();
                this.attributes[bd] = stackMapTableAttribute1;
            } else if (stackMapTableAttribute1.getFrameCount() > 0) {
                Attribute[] attributes1 = new Attribute[this.attributeCount + 1];
                System.arraycopy(this.attributes, 0, attributes1, 0, this.attributeCount);
                attributes1[this.attributeCount] = stackMapTableAttribute1;
                this.attributes = attributes1;
                this.attributeCount++;
            }

            this.bytecode.setModified(false);
            methodFlowAnalyzer.release();
        }
    }

    public final void resolveAttributeReferences(ClassResolver classResolver1,
            IgnoreMissingReferencesSpec ignoreMissingReferencesSpec1,
            ScriptEnvironment scriptEnvironment1) throws ZKMException, IOException {
        for (int i = 0; i < this.attributes.length; i++) {
            if (this.attributes[i] instanceof ReferencingAttribute) {
                ((ReferencingAttribute) this.attributes[i]).resolveReferences(classResolver1, ignoreMissingReferencesSpec1, scriptEnvironment1);
            }
        }
    }

    public int obfuscateFlow(ListMultimap listMultimap, CommonSuperTypeResolver commonSuperTypeResolver1,
            ScriptEnvironment scriptEnvironment1, ClassHierarchyQuery classHierarchyQuery, int value, boolean flag,
            boolean flag2, Map map1, Random random1) throws ZKMException, IOException {
        return this.bytecode != null
                ? this.bytecode.planFlowObfuscationJumps(listMultimap, commonSuperTypeResolver1, scriptEnvironment1, classHierarchyQuery, value, flag, flag2, map1, random1)
                : 0;
    }

    public void addOpaquePredicateInitialization(OpaquePredicateField opaquePredicateField,
            NestedMultiMap nestedMultiMap, List list1, CommonSuperTypeResolver commonSuperTypeResolver1,
            ClassMemberLookup classMemberLookup1, StaticInitCalleeAnalyzer staticInitCalleeAnalyzer1,
            Random random1) throws ZKMException, IOException {
        this.bytecode
                .insertOpaquePredicateInit(
                        opaquePredicateField, nestedMultiMap, list1, commonSuperTypeResolver1, classMemberLookup1, staticInitCalleeAnalyzer1, random1
                );
    }

    @Override
    public void write(DataOutputStream dataOutputStream) throws IOException {
        super.write(dataOutputStream);
        dataOutputStream.writeShort(this.maxStack);
        dataOutputStream.writeShort(this.maxLocals);
        this.bytecode.writeCode(dataOutputStream);
        dataOutputStream.writeShort(this.exceptionTableLength);

        for (int i = 0; i < this.exceptionTableLength; i++) {
            this.exceptionTable[i].writeTo(dataOutputStream);
        }

        dataOutputStream.writeShort(this.attributeCount);

        for (int i = 0; i < this.attributeCount; i++) {
            this.attributes[i].write(dataOutputStream);
        }
    }

    public void removeLocalVariableTables() {
        this.removeAttributesOfType(LocalVariableTableBase.class);
    }

    public boolean hasConditionalBranches() {
        return this.bytecode.hasConditionalBranches();
    }

    public void applyLongEncryption(List list1, boolean flag, Long long1, LocalVariableIndex localVariableIndex1,
            IntCounter intCounter, ConstantPool constantPool1, List list2,
            CommonSuperTypeResolver commonSuperTypeResolver1,
            ClassHierarchyQuery classHierarchyQuery) throws ZKMException, IOException {
        if (this.bytecode != null) {
            int index = 0;
            if (this.exceptionTableLength > 0) {
                for (ExceptionTableEntry exceptionTableEntry1 : this.exceptionTable) {
                    if (exceptionTableEntry1.isNewlyCreated()) {
                        index++;
                    }
                }
            }

            int[][] valuess;
            if (index > 0) {
                this.bytecode.recomputeOffsets();
                int bc = 0;
                valuess = new int[index][2];

                for (int i = 0; i < this.exceptionTableLength; i++) {
                    ExceptionTableEntry exceptionTableEntry2 = this.exceptionTable[i];
                    if (exceptionTableEntry2.isNewlyCreated()) {
                        valuess[bc][0] = exceptionTableEntry2.getStartIndex();
                        valuess[bc][1] = exceptionTableEntry2.getEndIndex();
                        bc++;
                    }
                }
            } else {
                valuess = new int[0][0];
            }

            this.bytecode
                    .applyLongEncryption(list1, flag, valuess, long1, localVariableIndex1, intCounter, constantPool1, list2, commonSuperTypeResolver1, classHierarchyQuery);
            if (!flag && this.maxLocals < intCounter.getValue()) {
                this.setMaxLocals(intCounter.getValue());
            }
        }
    }

    public void setCodeModified() {
        if (this.bytecode != null) {
            this.bytecode.setModified(true);
        }
    }

    public StackMapAttribute getStackMapAttribute() {
        for (int i = 0; i < this.attributes.length; i++) {
            if (this.attributes[i] instanceof StackMapAttribute) {
                return (StackMapAttribute) this.attributes[i];
            }
        }

        return null;
    }

    public boolean removeDeadInstructions(MethodFlowAnalyzer methodFlowAnalyzer, boolean flag,
            ScriptEnvironment scriptEnvironment1) {
        int[] values = methodFlowAnalyzer.findDeadCodeIndices();
        if (values.length <= 0) {
            return false;
        }

        SetMultiMap setMultiMap = new SetMultiMap();
        LineNumberTableAttribute lineNumberTableAttribute = null;
        LocalVariableTableAttribute localVariableTableAttribute = null;
        LocalVariableTypeTableAttribute localVariableTypeTableAttribute = null;
        StackMapAttribute stackMapAttribute = null;
        StackMapTableAttribute stackMapTableAttribute = null;
        this.bytecode.collectLabelReferences(setMultiMap);

        for (int i = 0; i < this.attributes.length; i++) {
            if (this.attributes[i] instanceof LineNumberTableAttribute) {
                lineNumberTableAttribute = (LineNumberTableAttribute) this.attributes[i];
                lineNumberTableAttribute.registerLabelTargets(setMultiMap);
            } else if (this.attributes[i] instanceof LocalVariableTableAttribute) {
                localVariableTableAttribute = (LocalVariableTableAttribute) this.attributes[i];
                localVariableTableAttribute.registerLabelTargets(setMultiMap);
            } else if (this.attributes[i] instanceof LocalVariableTypeTableAttribute) {
                localVariableTypeTableAttribute = (LocalVariableTypeTableAttribute) this.attributes[i];
                localVariableTableAttribute.registerLabelTargets(setMultiMap);
            } else if (this.attributes[i] instanceof StackMapTableAttribute) {
                stackMapTableAttribute = (StackMapTableAttribute) this.attributes[i];
                stackMapTableAttribute.collectLabelReferences(setMultiMap);
            } else if (this.attributes[i] instanceof StackMapAttribute) {
                stackMapAttribute = (StackMapAttribute) this.attributes[i];
                stackMapAttribute.collectLabelReferences(setMultiMap);
            }
        }

        for (int i = 0; i < this.exceptionTableLength; i++) {
            this.exceptionTable[i].registerLabelTargets(setMultiMap);
        }

        boolean flag2 = ((MethodInfo) this.getParent()).collectTypeAnnotationTargets(setMultiMap);
        HashSet hashSet = this.bytecode.collectLabelsAt(values);
        if (lineNumberTableAttribute != null) {
            lineNumberTableAttribute.removeEntriesAtLabels(hashSet, setMultiMap);
        }

        if (localVariableTableAttribute != null) {
            localVariableTableAttribute.removeEntriesAtLabels(hashSet, setMultiMap);
        }

        if (localVariableTypeTableAttribute != null) {
            localVariableTypeTableAttribute.removeEntriesAtLabels(hashSet, setMultiMap);
        }

        if (stackMapAttribute != null) {
            stackMapAttribute.removeFramesAtDeadLabels(hashSet, setMultiMap);
        }

        if (stackMapTableAttribute != null) {
            stackMapTableAttribute.removeFramesAtDeadLabels(hashSet, setMultiMap);
        }

        ArrayList arrayList = new ArrayList(this.exceptionTable.length);

        for (int i = 0; i < this.exceptionTableLength; i++) {
            if (!this.exceptionTable[i].unlinkIfRangeRemoved(hashSet, values, setMultiMap)) {
                arrayList.add(this.exceptionTable[i]);
            }
        }

        if (this.exceptionTableLength > arrayList.size()) {
            ExceptionTableEntry[] exceptionTableEntrys = new ExceptionTableEntry[arrayList.size()];
            this.exceptionTable = ((com.zelix.klassmaster.classfile.attribute.ExceptionTableEntry[]) (arrayList.toArray(exceptionTableEntrys)));
            this.exceptionTableLength = this.exceptionTable.length;
        }

        if (flag2) {
            ((MethodInfo) this.getParent()).pruneTypeAnnotationTargets(hashSet, setMultiMap);
        }

        this.bytecode.removeDeadInstructions(values, flag, scriptEnvironment1);
        methodFlowAnalyzer.release();
        return true;
    }

    public void collectEncryptableStrings(MultiMapTable multiMapTable, MethodInfo methodInfo1, Set set1) {
        this.bytecode.collectStringEncryptionCandidates(multiMapTable, methodInfo1, set1);
    }

    public String getMethodName() {
        return ((AbstractMethodInfo) this.getParent()).getSourceName();
    }

    public String getMethodDeclaration() {
        return ((AbstractMethodInfo) this.getParent()).toOriginalDisplayString();
    }

    public int getMaxLocals() {
        return this.maxLocals;
    }

    public void setMaxLocals(int maxLocals) throws ZKMProcessingException {
        if (maxLocals <= 65535) {
            this.maxLocals = maxLocals;
        } else {
            throw new ZKMProcessingException("Local variable count greater than 65535 in " + this.getMethodDescription() + ". (" + maxLocals + ")");
        }
    }

    public int indexOfStackMap() {
        for (int i = 0; i < this.attributes.length; i++) {
            if (this.attributes[i] instanceof StackMapAttribute) {
                return i;
            }
        }

        return -1;
    }

    public void collectReachableMethods(Set set1, Set set2) throws ZKMProcessingException {
        this.bytecode.markReachableMethods(set1, set2);
    }

    public void applyIntegerEncryption(List list1, boolean flag, Long long1, LocalVariableIndex localVariableIndex1,
            IntCounter intCounter, ConstantPool constantPool1, List list2,
            CommonSuperTypeResolver commonSuperTypeResolver1,
            ClassHierarchyQuery classHierarchyQuery) throws ZKMException, IOException {
        if (this.bytecode != null) {
            int index = 0;
            if (this.exceptionTableLength > 0) {
                for (ExceptionTableEntry exceptionTableEntry1 : this.exceptionTable) {
                    if (exceptionTableEntry1.isNewlyCreated()) {
                        index++;
                    }
                }
            }

            int[][] valuess;
            if (index > 0) {
                this.bytecode.recomputeOffsets();
                int bc = 0;
                valuess = new int[index][2];

                for (int i = 0; i < this.exceptionTableLength; i++) {
                    ExceptionTableEntry exceptionTableEntry2 = this.exceptionTable[i];
                    if (exceptionTableEntry2.isNewlyCreated()) {
                        valuess[bc][0] = exceptionTableEntry2.getStartIndex();
                        valuess[bc][1] = exceptionTableEntry2.getEndIndex();
                        bc++;
                    }
                }
            } else {
                valuess = new int[0][0];
            }

            this.bytecode
                    .applyIntegerEncryption(list1, flag, valuess, long1, localVariableIndex1, intCounter, constantPool1, list2, commonSuperTypeResolver1, classHierarchyQuery);
            if (!flag && this.maxLocals < intCounter.getValue()) {
                this.setMaxLocals(intCounter.getValue());
            }
        }
    }

    public void printExceptionTable(PrintWriter printWriter) {
        printWriter.println("");
        StringBuffer stringBuffer = new StringBuffer(2);

        for (int i = 0; i < 2; i++) {
            stringBuffer.append("   ");
        }

        for (int i = 0; i < this.exceptionTable.length; i++) {
            this.exceptionTable[i].printEntry(printWriter, stringBuffer);
        }
    }

    public boolean isMethodPrivate() {
        return ((AbstractMethodInfo) this.getParent()).isStrictlyPrivate();
    }

    public boolean hasLongConstants() {
        return this.bytecode.hasLongConstants();
    }

    public void applyCodeInsertion(CodeInsertion codeInsertion, int maxStack2,
            int maxLocals2) throws ZKMProcessingException {
        if (this.bytecode != null) {
            if (this.getMaxStack() < maxStack2) {
                this.setMaxStack(maxStack2);
            }

            if (this.getMaxLocals() < maxLocals2) {
                this.setMaxLocals(maxLocals2);
            }

            this.bytecode.applyCodeInsertion(codeInsertion, "Method Parameter List Changing");
        }
    }

    public ConstantPoolEntry getFirstLoadedConstant() {
        return this.bytecode != null ? this.bytecode.getLeadingConstant() : null;
    }

    public boolean hasIntegerConstants() {
        return this.bytecode.hasIntConstants();
    }

    public void collectExcludedFieldStrings(Set set1, StringEncryptionExclusionSpec stringEncryptionExclusionSpec) {
        this.bytecode.collectExcludedStringConstants(set1, stringEncryptionExclusionSpec);
    }

    public boolean isStaticInitializer() {
        return ((AbstractMethodInfo) this.getParent()).isStaticInitializer();
    }

    public boolean hasLocalVariableTable() {
        for (int i = 0; i < this.attributeCount; i++) {
            if (this.attributes[i] instanceof LocalVariableTableBase) {
                return true;
            }
        }

        return false;
    }

    public void retainParameterLocalVariables() {
        List list1 = this.getNormalizedParameterTypes();
        if (list1 != null && list1.size() > 0) {
            int value = this.isMethodStatic() ? 0 : 1;
            HashSet hashSet = ZKMUtils.createHashSet(ZKMUtils.getPrimeCapacity(list1.size()));

            for (int i = 0; i < list1.size(); i++) {
                String text = (String) list1.get(i);
                hashSet.add(integerCache.valueOf(value));
                value++;
                if (text.equals("D") || text.equals("J")) {
                    value++;
                }
            }

            int bc = this.attributes.length;

            for (int i = 0; i < bc; i++) {
                if (this.attributes[i] instanceof LocalVariableTableBase) {
                    ((LocalVariableTableBase) this.attributes[i]).retainEntriesForLocals(hashSet);
                }
            }
        } else {
            this.removeLocalVariableTables();
        }
    }

    public void collectUsedBootstrapMethods(Set set1) {
        this.bytecode.collectBootstrapMethodEntries(set1);
    }

    public void applyOpaquePredicateFlow(Set set1, Set set2, OpaquePredicateField opaquePredicateField,
            OpaquePredicateField opaquePredicateField1, NestedMultiMap nestedMultiMap, ArrayList arrayList,
            ConstantPool constantPool1, ListMultimap listMultimap, Map map1, ClassMemberLookup classMemberLookup1,
            CommonSuperTypeResolver commonSuperTypeResolver1, ClassResolver classResolver1,
            Random random1) throws ZKMException, IOException {
        if (this.bytecode != null) {
            this.bytecode
                    .applyFlowObfuscation(
                            set1,
                            set2,
                            opaquePredicateField,
                            opaquePredicateField1,
                            nestedMultiMap,
                            arrayList,
                            constantPool1,
                            listMultimap,
                            map1,
                            classMemberLookup1,
                            commonSuperTypeResolver1,
                            classResolver1,
                            random1
                    );
        }
    }

    public void collectObfuscatableReferences(TwoKeySetMultiMap twoKeySetMultiMap,
            ReferenceObfuscator referenceObfuscator, CommonSuperTypeResolver commonSuperTypeResolver1,
            ClassHierarchyQuery classHierarchyQuery) throws ZKMException, IOException {
        this.bytecode.collectReferenceObfuscationSites(twoKeySetMultiMap, referenceObfuscator, commonSuperTypeResolver1, classHierarchyQuery);
    }

    public int[] insertInstructions(List list1, int value, int maxStack2, int bc, String text,
            List list2) throws ZKMProcessingException {
        if (this.bytecode != null) {
            if (this.getMaxStack() < maxStack2) {
                this.setMaxStack(maxStack2);
            }

            int maxLocals = this.getMaxLocals();
            this.setMaxLocals(maxLocals + value);
            return this.bytecode.insertAtMethodStart(list1, bc, text, list2);
        }
        return null;
    }

    public void recordStatistics(ProcessingStatistics processingStatistics1) {
        this.bytecode.recordOpcodeStatistics(processingStatistics1);
    }

    public boolean hasStringConstants() {
        return this.bytecode.hasStringConstants();
    }

    public void collectCallGraph(SetMultiMap setMultiMap, Set set1) {
        this.bytecode.recordCallGraphEdges(setMultiMap, set1);
    }

    public List getNormalizedParameterTypes() {
        return ((AbstractMethodInfo) this.getParent()).getWidenedParameterTypes();
    }

    public final void collectAttributeReferences(Set set1) {
        for (int i = 0; i < this.attributeCount; i++) {
            if (this.attributes[i] instanceof ReferencingAttribute) {
                ((ReferencingAttribute) this.attributes[i]).collectReferencedClasses(set1);
            }
        }
    }

    public void collectExcludedFieldIntegers(Set set1, IntegerEncryptionExclusions integerEncryptionExclusions) {
        this.bytecode.collectExcludedIntConstants(set1, integerEncryptionExclusions);
    }

    public boolean hasLineNumber(int value) {
        for (int i = 0; i < this.attributes.length; i++) {
            if (this.attributes[i] instanceof LineNumberTableAttribute) {
                return ((LineNumberTableAttribute) this.attributes[i]).hasLineNumber(value);
            }
        }

        return false;
    }

    public void collectSerialPersistentFields(List list1,
            ClassMemberLookup classMemberLookup1) throws ZKMProcessingException {
        if (this.bytecode != null) {
            this.bytecode.collectSerialPersistentFields(list1, classMemberLookup1);
        }
    }

    public int getCodeSize() {
        return this.bytecode.getSerializedLength();
    }

    public void removeAttributesOfType(Class class1) {
        int count = this.attributes.length;
        ArrayList arrayList = new ArrayList();

        for (int i = 0; i < count; i++) {
            if (!class1.isInstance(this.attributes[i])) {
                arrayList.add(this.attributes[i]);
            }
        }

        int bc = arrayList.size();
        if (bc < count) {
            this.attributes = new Attribute[bc];
            this.attributes = ((com.zelix.klassmaster.classfile.attribute.Attribute[]) (arrayList.toArray(this.attributes)));
        }

        this.attributeCount = this.attributes.length;
        this.length = this.getLength();
    }

    public void setExceptionHandlers(ExceptionHandlerSpec[] exceptionHandlerSpecs) {
        this.exceptionTableLength = exceptionHandlerSpecs.length;
        this.exceptionTable = new ExceptionTableEntry[this.exceptionTableLength];

        for (int i = 0; i < this.exceptionTableLength; i++) {
            ExceptionHandlerSpec exceptionHandlerSpec = exceptionHandlerSpecs[i];
            this.exceptionTable[i] = new ExceptionTableEntry(
                    this,
                    exceptionHandlerSpec.getCatchType(),
                    exceptionHandlerSpec.getStartLabel(),
                    exceptionHandlerSpec.getEndLabel(),
                    exceptionHandlerSpec.getHandlerLabel()
            );
        }
    }

    public final void updateAttributesAfterMethodRename() {
        for (int i = 0; i < this.attributes.length; i++) {
            if (this.attributes[i] instanceof ReferencingAttribute) {
                ((ReferencingAttribute) this.attributes[i]).applyMethodRenames();
            }
        }
    }

    public void obfuscateLocalVariableNames() {
        int count = this.attributes.length;

        for (int i = 0; i < count; i++) {
            if (this.attributes[i] instanceof LocalVariableTableBase) {
                ((LocalVariableTableBase) this.attributes[i]).obfuscateNames();
            }
        }
    }

    public boolean regenerateStackMapIfNeeded(CommonSuperTypeResolver commonSuperTypeResolver1,
            ClassHierarchyQuery classHierarchyQuery, ConstantPool constantPool1, List list1, Map map1, boolean flag,
            boolean flag2) throws ZKMException, IOException {
        if (this.bytecode != null) {
            if (!this.bytecode.adjustLdcWidths(map1) && !this.bytecode.isModified()) {
                return false;
            }

            this.bytecode.recomputeOffsets();
            if (flag) {
                if (flag2) {
                    this.rebuildStackMap(commonSuperTypeResolver1, classHierarchyQuery, constantPool1, list1);
                } else {
                    this.rebuildStackMapTable(commonSuperTypeResolver1, classHierarchyQuery, constantPool1, list1);
                }

                return true;
            }
            return false;
        }
        return false;
    }

    public boolean analyzeExceptionObfuscation(CommonSuperTypeResolver commonSuperTypeResolver1,
            ClassHierarchyQuery classHierarchyQuery, List list1, List list2, List list3, List list4,
            PairValueMap pairValueMap, boolean flag, boolean flag2,
            IgnoreMissingReferencesSpec ignoreMissingReferencesSpec1) throws ZKMException, IOException {
        boolean flag3 = false;
        if (this.bytecode != null) {
            ArrayList arrayList = new ArrayList();
            ArrayList arrayList1 = new ArrayList();
            this.bytecode
                    .addFakeExceptionHandlers(
                            commonSuperTypeResolver1,
                            classHierarchyQuery,
                            list1,
                            list2,
                            list3,
                            new ArrayList(new ArrayCollection(this.exceptionTable)),
                            list4,
                            arrayList,
                            arrayList1,
                            flag,
                            flag2,
                            ignoreMissingReferencesSpec1
                    );
            if (arrayList1.size() > 0 || arrayList.size() > 0) {
                pairValueMap.putPair(this.bytecode, arrayList1, arrayList);
                flag3 = true;
            }
        }

        return flag3;
    }

    public final void updateAttributesAfterFieldRename() {
        for (int i = 0; i < this.attributes.length; i++) {
            if (this.attributes[i] instanceof ReferencingAttribute) {
                ((ReferencingAttribute) this.attributes[i]).applyFieldRenames();
            }
        }
    }

    public void removeLocalVariableTypeTable() {
        int count = this.attributes.length;
        Vector vector = new Vector();

        for (int i = 0; i < count; i++) {
            if (!(this.attributes[i] instanceof LocalVariableTypeTableAttribute)) {
                if (this.attributes[i] instanceof TypeAnnotationsAttribute) {
                    TypeAnnotationsAttribute typeAnnotationsAttribute = (TypeAnnotationsAttribute) this.attributes[i];
                    typeAnnotationsAttribute.removeSignatureDependentAnnotations();
                    if (!typeAnnotationsAttribute.isEmpty()) {
                        vector.add(this.attributes[i]);
                    }
                } else {
                    vector.add(this.attributes[i]);
                }
            }
        }

        int bc = vector.size();
        if (bc < count) {
            this.attributes = new Attribute[bc];
            this.attributes = ((com.zelix.klassmaster.classfile.attribute.Attribute[]) (vector.toArray(this.attributes)));
        }

        this.attributeCount = this.attributes.length;
        this.length = this.getLength();
    }

    public AbstractMethodInfo getOwnerMethod() {
        return (AbstractMethodInfo) this.getParent();
    }

    public boolean isMethodStatic() {
        return ((AbstractMethodInfo) this.getParent()).isStatic();
    }

    public boolean removeDeadCode(CommonSuperTypeResolver commonSuperTypeResolver1,
            ClassHierarchyQuery classHierarchyQuery, boolean flag,
            ScriptEnvironment scriptEnvironment1) throws ZKMException, IOException {
        boolean flag2 = false;
        if (this.bytecode != null) {
            MethodFlowAnalyzer methodFlowAnalyzer = this.bytecode.createFlowAnalyzer(commonSuperTypeResolver1, classHierarchyQuery);
            flag2 = this.removeDeadInstructions(methodFlowAnalyzer, flag, scriptEnvironment1);
            if (!methodFlowAnalyzer.isClosed()) {
                methodFlowAnalyzer.release();
            }
        }

        return flag2;
    }

    public void updateLocalVariableTypes(ConstantPool constantPool1, ArrayList arrayList,
            CommonSuperTypeResolver commonSuperTypeResolver1,
            ClassHierarchyQuery classHierarchyQuery) throws ZKMException, IOException {
        if (this.bytecode != null) {
            ListMultimap listMultimap = new ListMultimap();
            MethodFlowAnalyzer methodFlowAnalyzer = null;
            int count = this.attributes.length;

            for (int i = 0; i < count; i++) {
                if (this.attributes[i] instanceof LocalVariableTableAttribute) {
                    LocalVariableTableAttribute localVariableTableAttribute = (LocalVariableTableAttribute) this.attributes[i];
                    if (methodFlowAnalyzer == null) {
                        methodFlowAnalyzer = this.bytecode.createFlowAnalyzer(commonSuperTypeResolver1, classHierarchyQuery);
                    }

                    localVariableTableAttribute.addMissingEntries(
                            this.maxLocals, methodFlowAnalyzer, constantPool1, arrayList, this.bytecode.getLocalVariableList(), listMultimap
                    );
                }
            }

            if (methodFlowAnalyzer != null) {
                methodFlowAnalyzer.release();
            }

            if (listMultimap.getKeyCount() > 0) {
                this.bytecode.insertBranchTargetLabels(listMultimap);
            }
        }
    }

    public void collectLongConstants(Set set1) {
        this.bytecode.collectLongConstants(set1);
    }

    public boolean applyAutoReflectionHandling(List list1, String text, List list2, boolean flag, boolean flag2,
            boolean flag3, CommonSuperTypeResolver commonSuperTypeResolver1, ClassMemberLookup classMemberLookup1,
            boolean flag4, ScriptEnvironment scriptEnvironment1) throws ZKMException, IOException {
        return this.bytecode != null
                ? this.bytecode.applyAutoReflection(list1, text, list2, flag, flag2, flag3, commonSuperTypeResolver1, classMemberLookup1, flag4, scriptEnvironment1)
                : false;
    }

    public void applyParameterChanges(MethodParamChangeNode methodParamChangeNode, Map map1, Map map2, Map map3,
            boolean flag, Map map4, CommonSuperTypeResolver commonSuperTypeResolver1,
            ClassHierarchyQuery classHierarchyQuery, List list1, ConstantPool constantPool1,
            MethodOverrideAnalyzer methodOverrideAnalyzer, Set set1) throws ZKMException, IOException {
        if (this.bytecode != null) {
            this.bytecode
                    .applyParameterChanges(
                            methodParamChangeNode,
                            map1,
                            map2,
                            map3,
                            flag,
                            map4,
                            commonSuperTypeResolver1,
                            classHierarchyQuery,
                            list1,
                            constantPool1,
                            methodOverrideAnalyzer,
                            set1
                    );
        }
    }

    public void printInstructions(PrintWriter printWriter) throws ZKMProcessingException {
        if (this.bytecode != null) {
            this.bytecode.printDisassembly(printWriter);
        }
    }

    public String getMethodDescription() {
        return this.getDisplayLocationName() + " " + ((AbstractMethodInfo) this.getParent()).getOriginalNameWithParameters();
    }

    public void trimAttributes(TrimProcessor trimProcessor1, TrimOptions trimOptions1,
            ScriptEnvironment scriptEnvironment1, PrintWriter printWriter) throws IOException {
        PrintWriter printWriter1 = scriptEnvironment1.getLogWriter();
        int count = this.attributes.length;
        ArrayList arrayList = new ArrayList();

        for (int i = 0; i < count; i++) {
            if (this.attributes[i] instanceof UnknownAttribute && trimOptions1.c) {
                UnknownAttribute unknownAttribute = (UnknownAttribute) this.attributes[i];
                if (scriptEnvironment1.isVerbose()) {
                    printWriter1.println(
                            "\tDeleting unknown attribute '"
                                    + unknownAttribute.getAttributeName()
                                    + "' in method '"
                                    + this.getMethodName()
                                    + "' in class "
                                    + ZKMUtils.slashesToDots(this.getClassName())
                    );
                }

                printWriter.println(
                        "Deleting unknown attribute '"
                                + unknownAttribute.getAttributeName()
                                + "' in method '"
                                + this.getMethodName()
                                + "' in class "
                                + ZKMUtils.slashesToDots(this.getClassName())
                );
            } else if (this.attributes[i] instanceof ReferencingAttribute && trimOptions1.d) {
                ReferencingAttribute referencingAttribute = (ReferencingAttribute) this.attributes[i];
                if (trimProcessor1.hasAnnotationRetainedClasses() && !referencingAttribute.trimAnnotations(trimProcessor1, scriptEnvironment1, printWriter)) {
                    arrayList.add(this.attributes[i]);
                }
            } else {
                arrayList.add(this.attributes[i]);
            }
        }

        int bc = arrayList.size();
        if (bc < count) {
            this.attributes = ((com.zelix.klassmaster.classfile.attribute.Attribute[]) (arrayList.toArray(new Attribute[bc])));
        }

        this.attributeCount = this.attributes.length;
        this.length = this.getLength();
    }

    public boolean isConstructor() {
        return ((AbstractMethodInfo) this.getParent()).isConstructor();
    }

    public void analyzeFlow(CommonSuperTypeResolver commonSuperTypeResolver1, ClassHierarchyQuery classHierarchyQuery,
            ScriptEnvironment scriptEnvironment1) throws ZKMException, IOException {
        if (this.bytecode != null && this.bytecode.isModified()) {
            try {
                this.bytecode.createFlowAnalyzer(commonSuperTypeResolver1, classHierarchyQuery);
            } catch (MethodAnalysisException methodAnalysisException) {
                scriptEnvironment1.logMessage(methodAnalysisException.toString() + " (A)");
            } catch (StackAnalysisException stackAnalysisException) {
                stackAnalysisException.printStackTrace();
                throw new ZKMProcessingException(stackAnalysisException.getMessage(), stackAnalysisException);
            }
        }
    }

    @Override
    public int getLength() {
        int value = 4 + this.bytecode.getSerializedLength() + 2 + this.exceptionTableLength * 8 + 2;

        for (int i = 0; i < this.attributeCount; i++) {
            value += this.attributes[i].getTotalSize();
        }

        this.length = value;
        return value;
    }

    public StackMapTableAttribute getStackMapTableAttribute() {
        for (int i = 0; i < this.attributes.length; i++) {
            if (this.attributes[i] instanceof StackMapTableAttribute) {
                return (StackMapTableAttribute) this.attributes[i];
            }
        }

        return null;
    }

    public ExceptionTableEntry[] getExceptionTable() {
        return this.exceptionTable;
    }

    public int getShortestPathLength() {
        return this.bytecode.getMinReturnDistance();
    }

    public void resolveOffsetLabels(ListMultimap listMultimap, PrintWriter printWriter) throws ZKMProcessingException {
        this.bytecode.insertAttributeLabels(listMultimap, printWriter);
    }

    public void rebuildStackMap(CommonSuperTypeResolver commonSuperTypeResolver1,
            ClassHierarchyQuery classHierarchyQuery, ConstantPool constantPool1,
            List list1) throws ZKMException, IOException {
        if (this.bytecode != null) {
            MethodFlowAnalyzer methodFlowAnalyzer = this.bytecode.createFlowAnalyzer(commonSuperTypeResolver1, classHierarchyQuery, true);
            if (!methodFlowAnalyzer.hasFrameLabels()) {
                this.bytecode.setModified(false);
                return;
            }

            if (!this.bytecode.isModified() && !HiddenOptionFlags.REBUILD_ALL_STACK_MAPS) {
                return;
            }

            StackMapAttribute stackMapAttribute = this.getStackMapAttribute();
            Set set1;
            ConstantUtf8 constantUtf8;
            if (stackMapAttribute != null) {
                constantUtf8 = stackMapAttribute.getNameConstant();
                UsedConstantsCollector usedConstantsCollector = new UsedConstantsCollector(31);
                UsedConstantsCollector usedConstantsCollector1 = usedConstantsCollector;
                stackMapAttribute.collectUsedConstants('\u0000', 1103830477, usedConstantsCollector1, '鞍');
                set1 = ZKMUtils.createHashSetFrom(usedConstantsCollector.getUsedClasses());
            } else {
                constantUtf8 = constantPool1.createUtf8Constant("StackMap", list1);
                set1 = Collections.EMPTY_SET;
            }

            StackMapAttribute stackMapAttribute1 = new StackMapAttribute(this, constantUtf8);
            StackMapEntry[] stackMapEntrys;
            if (HiddenOptionFlags.STACK_MAP_ALGORITHM.equals("1")) {
                stackMapEntrys = methodFlowAnalyzer.buildStackMapEntries(stackMapAttribute1, constantPool1, set1, list1, false);
            } else if (HiddenOptionFlags.STACK_MAP_ALGORITHM.equals("2")) {
                stackMapEntrys = methodFlowAnalyzer.buildStackMapEntries(stackMapAttribute1, constantPool1, set1, list1, true);
            } else {
                StackMapEntry[] stackMapEntrys1 = methodFlowAnalyzer.buildStackMapEntries(stackMapAttribute1, constantPool1, set1, list1, false);
                StackMapEntry[] stackMapEntrys2 = methodFlowAnalyzer.buildStackMapEntries(stackMapAttribute1, constantPool1, set1, list1, true);
                if (sumFrameSizes(stackMapEntrys2) < sumFrameSizes(stackMapEntrys1)) {
                    stackMapEntrys = stackMapEntrys2;
                } else {
                    stackMapEntrys = stackMapEntrys1;
                }
            }

            stackMapAttribute1.setFrames(stackMapEntrys);
            if (stackMapAttribute != null) {
                int index = this.indexOfStackMap();
                this.attributes[index] = stackMapAttribute1;
            } else if (stackMapAttribute1.getFrameCount() > 0) {
                Attribute[] attributes1 = new Attribute[this.attributeCount + 1];
                System.arraycopy(this.attributes, 0, attributes1, 0, this.attributeCount);
                attributes1[this.attributeCount] = stackMapAttribute1;
                this.attributes = attributes1;
                this.attributeCount++;
            }

            this.bytecode.setModified(false);
            methodFlowAnalyzer.release();
        }
    }

    public Map getLocalVariableNameMap() {
        for (int i = 0; i < this.attributes.length; i++) {
            if (this.attributes[i] instanceof LocalVariableTableAttribute) {
                return ((LocalVariableTableAttribute) this.attributes[i]).getLocalNamesByIndex();
            }
        }

        return null;
    }

    @Override
    public void writeRemapped(DataOutputStream dataOutputStream, Object map,
            Object scriptEnvironment) throws IOException {
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        Map map1 = (Map) map;
        ScriptEnvironment scriptEnvironment2 = scriptEnvironment1;
        Map map2 = map1;
        ScriptEnvironment scriptEnvironment4 = scriptEnvironment2;
        Map map4 = map2;
        DataOutputStream dataOutputStream1 = dataOutputStream;
        super.writeRemapped(dataOutputStream1, map4, scriptEnvironment4);
        dataOutputStream.writeShort(this.maxStack);
        dataOutputStream.writeShort(this.maxLocals);
        this.bytecode.writeCodeRemapped(dataOutputStream, map1);
        dataOutputStream.writeShort(this.exceptionTableLength);

        for (int i = 0; i < this.exceptionTableLength; i++) {
            this.exceptionTable[i].writeRemapped(dataOutputStream, map1);
        }

        dataOutputStream.writeShort(this.attributeCount);

        for (int i = 0; i < this.attributeCount; i++) {
            if (this.attributes[i] instanceof UnknownAttribute && this.attributes[i].getLength() > 0) {
                UnknownAttribute unknownAttribute = (UnknownAttribute) this.attributes[i];
                if (unknownAttribute.isCommonAcrossClasses()) {
                    scriptEnvironment1.logWarning(
                            "Method contain unknown attribute '"
                                    + unknownAttribute.getAttributeName()
                                    + "'. The integrity of this attribute may be affected by obfuscation."
                    );
                } else {
                    scriptEnvironment1.logWarning(
                            "Method '"
                                    + this.getMethodName()
                                    + "' in class '"
                                    + this.getDottedClassName()
                                    + "' contains unknown attribute '"
                                    + unknownAttribute.getAttributeName()
                                    + "'. The integrity of this attribute may be affected by obfuscation. Consider using the Trim function to delete it."
                    );
                }
            }

            Attribute attribute = this.attributes[i];
            ScriptEnvironment scriptEnvironment3 = scriptEnvironment1;
            Map map3 = map1;
            attribute.writeRemapped(dataOutputStream, map3, scriptEnvironment3);
        }
    }

    public void collectEncryptableIntegers(MultiMapTable multiMapTable, MethodInfo methodInfo1, Set set1,
            IntegerEncryptionExclusions integerEncryptionExclusions, boolean flag, List list1,
            ConstantPool constantPool1) {
        this.bytecode.collectIntEncryptionCandidates(multiMapTable, methodInfo1, set1, integerEncryptionExclusions, flag, list1, constantPool1);
    }

    public void expandStringConcatInvokes(BootstrapMethodIndex bootstrapMethodIndex1, ConstantPool constantPool1,
            Map map1, ListMultimap listMultimap, List list1, CommonSuperTypeResolver commonSuperTypeResolver1,
            ClassHierarchyQuery classHierarchyQuery) throws ZKMException, IOException {
        this.bytecode
                .planStringConcatReplacements(bootstrapMethodIndex1, constantPool1, map1, listMultimap, list1, commonSuperTypeResolver1, classHierarchyQuery);
    }

    public int indexOfInstruction(Instruction instruction1) {
        return this.bytecode != null ? this.bytecode.indexOfInstruction(instruction1) : -1;
    }

    public void collectReferencedClasses(Set set1, Set set2, Set set3, Set set4) {
        this.bytecode.collectReferencedMembers(set1, set2, set3, set4);

        for (int i = 0; i < this.exceptionTable.length; i++) {
            ClassFileBase classFileBase = ClassHierarchyNode.findClassFile(this.exceptionTable[i].getCatchTypeName());
            if (classFileBase != null) {
                if (classFileBase.isMultiRelease()) {
                    set1.addAll(classFileBase.getAllVersions());
                } else {
                    set1.add(classFileBase);
                }
            }
        }
    }

    public void collectEncryptableLongs(MultiMapTable multiMapTable, MethodInfo methodInfo1, Set set1,
            LongEncryptionExclusionHandler longEncryptionExclusionHandler, List list1, ConstantPool constantPool1) {
        this.bytecode.collectLongEncryptionCandidates(multiMapTable, methodInfo1, set1, longEncryptionExclusionHandler, list1, constantPool1);
    }

    public void collectExcludedFieldLongs(Set set1, LongEncryptionExclusionHandler longEncryptionExclusionHandler) {
        this.bytecode.collectExcludedLongConstants(set1, longEncryptionExclusionHandler);
    }

    public void removeStackMapAttributes() {
        this.removeAttributesOfType(AbstractStackMapAttribute.class);
    }

    public void collectMethodInvokeOpcodes(HashMap hashMap) {
        if (this.bytecode != null) {
            this.bytecode.collectInvokeOpcodes(hashMap);
        }
    }

    public void removeLineNumberTable() {
        this.removeAttributesOfType(LineNumberTableAttribute.class);
    }

    public void collectIntegerConstants(Set set1) {
        this.bytecode.collectIntConstants(set1);
    }

    public void indexMemberReferences(NestedMultiMap nestedMultiMap, NestedMultiMap nestedMultiMap1,
            NestedMultiMap nestedMultiMap2, IntegerCache integerCache1) {
        this.bytecode.indexFieldAndMethodUsages(nestedMultiMap, nestedMultiMap1, nestedMultiMap2, integerCache1);
    }

    public MethodBytecode getBytecode() {
        return this.bytecode;
    }

    public void collectStringConstants(Set set1) {
        this.bytecode.collectStringConstants(set1);
    }

    @Override
    public final void remapClassNames(Object integer2, Object integer3, Object hashMap4,
            Object hashMap5) throws ZKMProcessingException {
        int value = (Integer) integer3;
        HashMap hashMap = (HashMap) hashMap4;
        HashMap hashMap1 = (HashMap) hashMap5;
        int value2 = (Integer) integer2;

        for (int i = 0; i < this.attributeCount; i++) {
            Attribute attribute = this.attributes[i];
            HashMap hashMap3 = hashMap1;
            HashMap hashMap2 = hashMap;
            Integer integer = value;
            attribute.remapClassNames(value2, integer, hashMap2, hashMap3);
        }
    }

    public void collectLineNumberEntries(ArrayList arrayList) {
        LineNumberTableAttribute lineNumberTableAttribute = this.getLineNumberTableAttribute();
        if (lineNumberTableAttribute != null) {
            lineNumberTableAttribute.addEntriesTo(arrayList);
        }
    }

    public void insertMethodKeyInitialization(MethodParamChangeNode methodParamChangeNode, Long long1,
            ObservableHolder observableHolder, List list1, ConstantPool constantPool1, String text,
            int value) throws ZKMException, IOException {
        MethodBytecode methodBytecode1 = this.bytecode;
        MethodInfo methodInfo1 = (MethodInfo) this.getOwnerMethod();
        Integer integer = value;
        String text2 = text;
        ConstantPool constantPool2 = constantPool1;
        List list2 = list1;
        ObservableHolder observableHolder1 = observableHolder;
        methodBytecode1.insertMethodKeyLocal(methodParamChangeNode, long1, observableHolder1, list2, constantPool2, text2, integer);
    }

    public void collectReferencedProgramClasses(Set set1, Set set2, Set set3, Set set4) {
        this.bytecode.collectReferencedProgramMembers(set1, set2, set3, set4);
        ClassFileBase classFileBase = this.getOwningClass();

        for (int i = 0; i < this.exceptionTable.length; i++) {
            ProgramClass programClass1 = ClassHierarchyNode.findProgramClass(this.exceptionTable[i].getCatchTypeName());
            if (programClass1 != null) {
                if (classFileBase.isVersionedVariant() && programClass1.hasVersionedVariants()) {
                    programClass1 = (ProgramClass) programClass1.selectVersionForRelease(classFileBase.getReleaseVersion());
                }

                set1.add(programClass1);
            }
        }
    }

    public boolean storesToField(FieldInfo fieldInfo) {
        return this.bytecode != null ? this.bytecode.storesToField(fieldInfo) : false;
    }

    public int[] getLineNumbers() {
        LineNumberTableAttribute lineNumberTableAttribute = this.getLineNumberTableAttribute();
        return lineNumberTableAttribute != null ? lineNumberTableAttribute.getSortedLineNumbers() : new int[0];
    }

    public void applyStringEncryption(List list1, boolean flag, Map map1, ListMultimap listMultimap, Long long1,
            LocalVariableIndex localVariableIndex1, IntCounter intCounter, ConstantPool constantPool1, List list2,
            CommonSuperTypeResolver commonSuperTypeResolver1,
            ClassHierarchyQuery classHierarchyQuery) throws ZKMException, IOException {
        if (this.bytecode != null) {
            int index = 0;
            if (this.exceptionTableLength > 0) {
                for (ExceptionTableEntry exceptionTableEntry1 : this.exceptionTable) {
                    if (exceptionTableEntry1.isNewlyCreated()) {
                        index++;
                    }
                }
            }

            int[][] valuess;
            if (index > 0) {
                this.bytecode.recomputeOffsets();
                int bc = 0;
                valuess = new int[index][2];

                for (int i = 0; i < this.exceptionTableLength; i++) {
                    ExceptionTableEntry exceptionTableEntry2 = this.exceptionTable[i];
                    if (exceptionTableEntry2.isNewlyCreated()) {
                        valuess[bc][0] = exceptionTableEntry2.getStartIndex();
                        valuess[bc][1] = exceptionTableEntry2.getEndIndex();
                        bc++;
                    }
                }
            } else {
                valuess = new int[0][0];
            }

            this.bytecode
                    .applyStringEncryption(
                            list1, flag, map1, valuess, listMultimap, long1, localVariableIndex1, intCounter, constantPool1, list2, commonSuperTypeResolver1, classHierarchyQuery
                    );
            if (!flag && this.maxLocals < intCounter.getValue()) {
                this.setMaxLocals(intCounter.getValue());
            }
        }
    }

    public void collectMethodCallSites(ListMultimap listMultimap) {
        this.bytecode.indexCalledMethods(listMultimap);
    }

    public LineNumberTableAttribute getLineNumberTableAttribute() {
        for (int i = 0; i < this.attributes.length; i++) {
            if (this.attributes[i] instanceof LineNumberTableAttribute) {
                return (LineNumberTableAttribute) this.attributes[i];
            }
        }

        return null;
    }

    public void insertExceptionTableEntries(boolean flag, List list1, ScriptEnvironment scriptEnvironment1) {
        if (list1.size() > 0) {
            List[] lists = new List[this.exceptionTable.length + 1];
            Iterator iterator = list1.iterator();

            while (iterator.hasNext()) {
                ExceptionTableEntry exceptionTableEntry1 = (ExceptionTableEntry) iterator.next();
                int index = this.exceptionTable.length;
                boolean flag2 = false;

                for (int i = this.exceptionTable.length - 1; i >= 0; i += -1) {
                    ExceptionTableEntry exceptionTableEntry2 = this.exceptionTable[i];
                    if (exceptionTableEntry1.isOutsideRange(exceptionTableEntry2.getOffset(0), exceptionTableEntry2.getOffset(1))) {
                        if (!flag2 && exceptionTableEntry1.getOffset(0) < exceptionTableEntry2.getOffset(0)) {
                            index = i;
                        } else {
                            flag2 = true;
                        }
                    } else {
                        if (!exceptionTableEntry1.isWithinRange(exceptionTableEntry2.getOffset(0), exceptionTableEntry2.getOffset(1))
                                || exceptionTableEntry1.getOffset(0) == exceptionTableEntry2.getOffset(0)
                                && exceptionTableEntry1.getOffset(1) == exceptionTableEntry2.getOffset(1)) {
                            break;
                        }

                        index = i;
                    }
                }

                if (lists[index] == null) {
                    lists[index] = new ArrayList();
                }

                lists[index].add(exceptionTableEntry1);
            }

            LinkedList linkedList = new LinkedList();

            for (ExceptionTableEntry exceptionTableEntry3 : this.exceptionTable) {
                linkedList.add(exceptionTableEntry3);
            }

            for (int i = lists.length - 1; i >= 0; i += -1) {
                List list2 = lists[i];
                if (list2 != null) {
                    Collections.sort(list2, ExceptionTableEntry.getComparator());
                    Iterator iterator1 = list2.iterator();

                    while (iterator1.hasNext()) {
                        ExceptionTableEntry exceptionTableEntry4 = (ExceptionTableEntry) iterator1.next();
                        if (i == lists.length - 1) {
                            linkedList.add(exceptionTableEntry4);
                        } else {
                            linkedList.add(i, exceptionTableEntry4);
                        }
                    }
                }
            }

            this.exceptionTable = ((com.zelix.klassmaster.classfile.attribute.ExceptionTableEntry[]) (linkedList.toArray(new ExceptionTableEntry[linkedList.size()])));
            this.exceptionTableLength = this.exceptionTable.length;
            new StringBuilder();
            if (flag && scriptEnvironment1.isVerbose()) {
                PrintWriter printWriter = scriptEnvironment1.getLogWriter();
                printWriter.println(
                        "\tException obfuscated method '"
                                + ((MethodInfo) this.getParent()).toOriginalDisplayString()
                                + "' in class '"
                                + this.getOriginalDottedName()
                                + "'"
                                + ""
                );
            }
        }
    }
}
