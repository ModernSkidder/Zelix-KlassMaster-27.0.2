package com.zelix.klassmaster.classfile.attribute;

import com.zelix.klassmaster.classfile.ClassFileComponent;
import com.zelix.klassmaster.classfile.ClassFileInputStream;
import com.zelix.klassmaster.classfile.constpool.UsedConstantsCollector;
import com.zelix.klassmaster.classfile.insn.*;
import com.zelix.klassmaster.exceptions.ZKMProcessingException;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.util.ListMultimap;
import com.zelix.klassmaster.util.RankedValue;
import com.zelix.klassmaster.util.SetMultiMap;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.DataOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.*;

public abstract class LocalVariableTableBase extends Attribute {
    public final LocalVariableList localVariableList;
    public boolean valid = true;
    public int entryCount;
    public LocalVariableEntry[] entries;
    public byte[] rawBytes;

    public LocalVariableTableBase(ClassFileComponent classFileComponent, int value, String text,
            ClassFileInputStream classFileInputStream, LocalVariableList localVariableList1, ListMultimap listMultimap,
            PrintWriter printWriter, ListMultimap listMultimap1, String text2) throws IOException {
        super(classFileComponent, value, text, classFileInputStream, listMultimap);
        this.localVariableList = localVariableList1;
        byte[] array = new byte[this.length];
        classFileInputStream.read(array);
        ClassFileInputStream classFileInputStream1 = ClassFileInputStream.fromBytes(array, false);

        try {
            if (this.length >= 2) {
                this.entryCount = classFileInputStream1.readUnsignedShort();
                if (this.entryCount * 10 + 2 == this.length) {
                    this.entries = new LocalVariableEntry[this.entryCount];

                    for (int i = 0; i < this.entryCount; i++) {
                        this.entries[i] = this.readEntry(classFileInputStream1, this.localVariableList, listMultimap, listMultimap1);
                        if (this.valid && !this.entries[i].isValid()) {
                            this.valid = false;
                            printWriter.println("ERROR: " + this.getLocationName() + " : " + text2 + " (C)");
                            this.rawBytes = array;
                            break;
                        }
                    }
                } else {
                    this.valid = false;
                    printWriter.println("ERROR: " + this.getLocationName() + " : " + text2 + " (A) : count=" + this.entryCount + " length=" + this.length);
                    this.rawBytes = array;
                }
            } else {
                this.valid = false;
                printWriter.println("ERROR: " + this.getLocationName() + " : " + text2 + " (B) : length=" + this.length);
                this.rawBytes = array;
            }
        } finally {
            classFileInputStream1.close();
        }
    }

    @Override
    public final void write(DataOutputStream dataOutputStream) throws IOException {
        super.write(dataOutputStream);
        if (this.valid) {
            this.writeEntries(dataOutputStream);
        } else {
            dataOutputStream.write(this.rawBytes);
        }
    }

    public void registerLabelTargets(SetMultiMap setMultiMap) {
        if (this.valid) {
            for (int i = 0; i < this.entries.length; i++) {
                this.entries[i].registerLabelTargets(setMultiMap);
            }
        }
    }

    public void removeEntriesAtLabels(HashSet hashSet, SetMultiMap setMultiMap) {
        if (this.valid && hashSet.size() > 0) {
            ArrayList arrayList = new ArrayList(this.entries.length);

            for (int i = 0; i < this.entries.length; i++) {
                if (hashSet.contains(this.entries[i].getStartLabel()) && hashSet.contains(this.entries[i].getEndLabel())) {
                    setMultiMap.removeValue(this.entries[i].getStartLabel(), this.entries[i]);
                    setMultiMap.removeValue(this.entries[i].getEndLabel(), this.entries[i]);
                    this.clearUnsharedLabelUsage(this.entries[i].getStartLabel(), setMultiMap);
                    this.clearUnsharedLabelUsage(this.entries[i].getEndLabel(), setMultiMap);
                } else {
                    arrayList.add(this.entries[i]);
                }
            }

            if (arrayList.size() < this.entries.length) {
                LocalVariableEntry[] localVariableEntrys = new LocalVariableEntry[arrayList.size()];
                this.entries = ((com.zelix.klassmaster.classfile.attribute.LocalVariableEntry[]) (arrayList.toArray(localVariableEntrys)));
                this.entryCount = this.entries.length;
                this.length = this.entryCount * 10 + 2;
            }

            for (LocalVariableEntry localVariableEntry : this.entries) {
                if (!localVariableEntry.getStartLabel().hasUsageBits(2)) {
                    localVariableEntry.getStartLabel().addUsageFlag(InstructionUsageFlag.SET_USAGE_LOCAL_VARIABLE);
                }

                if (!localVariableEntry.getEndLabel().hasUsageBits(2)) {
                    localVariableEntry.getEndLabel().addUsageFlag(InstructionUsageFlag.SET_USAGE_LOCAL_VARIABLE);
                }
            }
        }
    }

    @Override
    public void remapClassNames(Object integer2, Object integer3, Object context,
            Object hashMap2) throws ZKMProcessingException {
        int value = (Integer) integer2;
        int value2 = (Integer) integer3;
        HashMap hashMap = (HashMap) hashMap2;
        if (this.valid) {
            for (int i = 0; i < this.entries.length; i++) {
                LocalVariableEntry localVariableEntry = this.entries[i];
                HashMap hashMap1 = hashMap;
                Integer integer = value2;
                localVariableEntry.remapDescriptorClassNames(value, integer, hashMap1);
            }
        }
    }

    public final void writeEntries(DataOutputStream dataOutputStream) throws IOException {
        dataOutputStream.writeShort(this.entries.length);

        for (int i = 0; i < this.entries.length; i++) {
            this.entries[i].writeTo(dataOutputStream);
        }
    }

    @Override
    public final void writeRemapped(DataOutputStream dataOutputStream, Object map,
            Object scriptEnvironment) throws IOException {
        Map map1 = (Map) map;
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        ScriptEnvironment scriptEnvironment2 = scriptEnvironment1;
        Map map2 = map1;
        ScriptEnvironment scriptEnvironment3 = scriptEnvironment2;
        Map map3 = map2;
        DataOutputStream dataOutputStream1 = dataOutputStream;
        super.writeRemapped(dataOutputStream1, map3, scriptEnvironment3);
        if (this.valid) {
            dataOutputStream.writeShort(this.entries.length);

            for (int i = 0; i < this.entries.length; i++) {
                this.entries[i].writeRemapped(dataOutputStream, map1);
            }
        } else {
            dataOutputStream.write(this.rawBytes);
        }
    }

    public boolean clearUnsharedLabelUsage(LabelInstruction labelInstruction, SetMultiMap setMultiMap) {
        if (!this.valid) {
            return false;
        }

        Set set1 = setMultiMap.getValues(labelInstruction);
        if (set1 != null) {
            Iterator iterator = set1.iterator();

            while (iterator.hasNext()) {
                if ((LabelTargetHolder) iterator.next() instanceof LocalVariableEntry) {
                    return false;
                }
            }
        }

        labelInstruction.clearUsageFlag(InstructionUsageClearFlag.CLEAR_USAGE_LOCAL_VARIABLE);
        return true;
    }

    public abstract LocalVariableEntry readEntry(ClassFileInputStream classFileInputStream,
            LocalVariableList localVariableList1, ListMultimap listMultimap,
            ListMultimap listMultimap1) throws IOException;

    @Override
    public final int getLength() {
        return this.valid ? 2 + this.entries.length * 10 : this.rawBytes.length;
    }

    public final void obfuscateNames() {
        if (this.valid) {
            for (int i = 0; i < this.entries.length; i++) {
                this.entries[i].obfuscateName();
            }
        }
    }

    public void retainEntriesForLocals(Set set1) {
        if (this.valid) {
            ArrayList arrayList = new ArrayList(this.entries.length);

            for (int i = 0; i < this.entries.length; i++) {
                LocalVariableEntry localVariableEntry = this.entries[i];
                if (set1.contains(integerCache.valueOf(localVariableEntry.getLocalIndex()))) {
                    arrayList.add(localVariableEntry);
                }
            }

            if (arrayList.size() < this.entries.length) {
                LocalVariableEntry[] localVariableEntrys = new LocalVariableEntry[arrayList.size()];
                this.entries = ((com.zelix.klassmaster.classfile.attribute.LocalVariableEntry[]) (arrayList.toArray(localVariableEntrys)));
                this.entryCount = this.entries.length;
                this.length = this.entryCount * 10 + 2;
            }
        }
    }

    public Map getLocalNamesByIndex() {
        if (!this.valid) {
            return null;
        }

        ArrayList arrayList = new ArrayList(this.entries.length);
        HashMap hashMap = ZKMUtils.createHashMap(ZKMUtils.getPrimeCapacity(this.entries.length));

        for (LocalVariableEntry localVariableEntry : this.entries) {
            if (localVariableEntry.isValid()) {
                arrayList.add(new RankedValue(localVariableEntry.getLocalIndex(), localVariableEntry.getVariableName()));
            }
        }

        Collections.sort(arrayList);
        int rank = -1;
        Iterator iterator = arrayList.iterator();

        while (iterator.hasNext()) {
            RankedValue rankedValue = (RankedValue) iterator.next();
            if (rankedValue.getRank() > rank) {
                rank = rankedValue.getRank();
                hashMap.put(integerCache.valueOf(rank), rankedValue.getValue());
            }
        }

        return hashMap;
    }

    @Override
    public void collectUsedConstants(char character, int bc, UsedConstantsCollector usedConstantsCollector, char bd) {
        if (this.valid) {
            usedConstantsCollector.markUsed(this.nameConstant, this, this.getParent());

            for (int i = 0; i < this.entries.length; i++) {
                this.entries[i].collectUsedConstants('\u0000', 1103830477, usedConstantsCollector, '鞍');
            }
        }
    }
}
