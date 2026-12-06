package com.zelix.klassmaster.obfuscator.parameters;

import com.zelix.klassmaster.classfile.MethodSignature;
import com.zelix.klassmaster.classfile.constpool.ConstantPoolEntry;
import com.zelix.klassmaster.classfile.insn.LocalVariableSlot;
import com.zelix.klassmaster.classfile.insn.MethodBytecode;
import com.zelix.klassmaster.config.HiddenOptionFlags;
import com.zelix.klassmaster.util.ZKMUtils;

import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ChangedMethodDescriptor {
    private final String newDescriptor;
    private final AddedParameter[] addedParameters;
    public Map localSlotsByMethod;

    public ChangedMethodDescriptor(String text, AddedParameter[] addedParameters1) {
        String returnPart = MethodSignature.getReturnPart(text);
        List list1 = MethodSignature.splitParameterDescriptors(text);
        int count = list1.size() + addedParameters1.length;
        int count2 = addedParameters1.length;
        int bc = 0;
        Iterator iterator = list1.iterator();
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append('(');

        for (int i = 0; i < count; i++) {
            while (bc < count2 && addedParameters1[bc].getIndex() == i) {
                stringBuilder.append(addedParameters1[bc].getTypeChar());
                bc++;
                i++;
            }

            if (iterator.hasNext()) {
                String text2 = (String) iterator.next();
                stringBuilder.append(text2);
            }
        }

        stringBuilder.append(')');
        stringBuilder.append(returnPart);
        this.newDescriptor = stringBuilder.toString();
        this.addedParameters = addedParameters1;
    }

    public ChangedMethodDescriptor(List list1, String text, char[] chars, int[] values) {
        this.addedParameters = new AddedParameter[chars.length];

        for (int i = 0; i < chars.length; i++) {
            this.addedParameters[i] = new AddedParameter(values[i], chars[i]);
        }

        int bg = chars.length;
        int bd = list1.size() + chars.length;
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append('(');
        int be = 0;
        Iterator iterator = list1.iterator();

        for (int i = 0; i < bd; i++) {
            while (be < bg && values[be] == i) {
                stringBuilder.append(chars[be]);
                be++;
                i++;
            }

            if (iterator.hasNext()) {
                String text2 = (String) iterator.next();
                stringBuilder.append(text2);
            }
        }

        stringBuilder.append(')');
        stringBuilder.append(text);
        this.newDescriptor = stringBuilder.toString();
    }

    public static int[] computeLocalIndices(ChangedMethodDescriptor changedMethodDescriptor, boolean flag) {
        List list1 = ConstantPoolEntry.getParameterTypes(changedMethodDescriptor.newDescriptor);
        int count = list1.size();
        int count2 = changedMethodDescriptor.addedParameters.length;
        int[] bc = new int[count2];
        int bd = flag ? 0 : 1;
        int be = 0;
        int index = changedMethodDescriptor.addedParameters[0].getIndex();

        for (int i = 0; i < count; i++) {
            if (i == index) {
                bc[be] = bd;
                if (++be < count2) {
                    index = changedMethodDescriptor.addedParameters[be].getIndex();
                } else {
                    index = -1;
                }
            }

            String text = (String) list1.get(i);
            bd++;
            if (text.equals("J") || text.equals("D")) {
                bd++;
            }
        }

        return bc;
    }

    public static String buildParameterDescriptor(List list1, AddedParameter[] addedParameters1) {
        int count = list1.size() + addedParameters1.length;
        int count2 = addedParameters1.length;
        StringBuilder stringBuilder = new StringBuilder();
        int bc = 0;
        int bd = 0;
        AddedParameter addedParameter;
        StringBuilder stringBuilder1;
        char bf;
        if (addedParameters1.length == 0) {
            addedParameter = null;
            stringBuilder1 = stringBuilder;
            bf = '(';
        } else {
            addedParameter = addedParameters1[0];
            stringBuilder1 = stringBuilder;
            bf = '(';
        }

        stringBuilder1.append(bf);

        for (int i = 0; i < count; i++) {
            if (addedParameter != null && i == addedParameter.getIndex()) {
                stringBuilder.append(addedParameter.getTypeChar());
                if (++bd < count2) {
                    addedParameter = addedParameters1[bd];
                } else {
                    addedParameter = null;
                }
            } else {
                String text = (String) list1.get(bc);
                stringBuilder.append(text);
                bc++;
            }
        }

        stringBuilder.append(')');
        return stringBuilder.toString();
    }

    public int countByteParams() {
        int index = 0;
        AddedParameter[] addedParameters1 = this.addedParameters;
        int count = addedParameters1.length;

        for (int i = 0; i < count; i++) {
            if (addedParameters1[i].getTypeChar() == 'B') {
                index++;
            }
        }

        return index;
    }

    public AddedParameter[] getAddedParameters() {
        return this.addedParameters.clone();
    }

    public int getKeyBitCount(int index) {
        char typeChar = this.addedParameters[index].getTypeChar();
        byte value;
        if (typeChar == 'B') {
            value = 8;
        } else {
            byte bg;
            if (typeChar != 'S') {
                if (typeChar != 'C') {
                    if (typeChar == 'J') {
                        return 64 - (index == 0 ? this.addedParameters[1].getBitWidth() : this.addedParameters[0].getBitWidth());
                    }

                    if (this.addedParameters.length == 2) {
                        return 32;
                    }

                    if (index == 0) {
                        return 32;
                    }

                    int bd = this.countByteParams();
                    int be = this.countIntParams();
                    int bf = this.indexOfIntParam();
                    if (index == bf) {
                        return 32;
                    }

                    if (be == 3) {
                        return 16;
                    }

                    if (bd == 1) {
                        value = 24;
                    } else {
                        value = 16;
                    }

                    return value;
                }

                bg = 16;
            } else {
                bg = 16;
            }

            value = bg;
        }

        return value;
    }

    public void registerLocalSlot(MethodBytecode methodBytecode1, int index, LocalVariableSlot localVariableSlot1) {
        if (this.localSlotsByMethod == null) {
            if (HiddenOptionFlags.USE_PARALLEL) {
                this.localSlotsByMethod = new ConcurrentHashMap(13);
            } else {
                this.localSlotsByMethod = ZKMUtils.createHashMap(13);
            }
        }

        IndexedLocalSlot[] indexedLocalSlots = (IndexedLocalSlot[]) this.localSlotsByMethod.get(methodBytecode1);
        if (indexedLocalSlots == null) {
            indexedLocalSlots = new IndexedLocalSlot[this.addedParameters.length];
            this.localSlotsByMethod.put(methodBytecode1, indexedLocalSlots);
        }

        indexedLocalSlots[index] = new IndexedLocalSlot(localVariableSlot1, index);
    }

    public int getBitOffset(int value) {
        int value2 = 0;
        int bc = this.getKeyBitCount(0);
        if (value == 1) {
            value2 = bc;
        } else if (value == 2) {
            int bd = this.getKeyBitCount(1);
            value2 = bc + bd;
        }

        return value2;
    }

    public char getTypeCharAt(int index) {
        return this.addedParameters[index].getTypeChar();
    }

    public boolean hasMultipleParams() {
        return this.addedParameters.length > 1;
    }

    public String getDescriptor() {
        return this.newDescriptor;
    }

    public int indexOfIntParam() {
        int index = 0;
        AddedParameter[] addedParameters1 = this.addedParameters;
        int count = addedParameters1.length;

        for (int i = 0; i < count; i++) {
            if (addedParameters1[i].getTypeChar() == 'I') {
                return index;
            }

            index++;
        }

        return -1;
    }

    public IndexedLocalSlot[] getLocalSlots(Object context) {
        return (IndexedLocalSlot[]) this.localSlotsByMethod.get(context);
    }

    public int getUnusedBitCount(int value) {
        return 64 - this.getKeyBitCount(value);
    }

    public AddedParameter getLastParam() {
        return this.addedParameters[this.addedParameters.length - 1];
    }

    public int getParamIndex(int index) {
        return this.addedParameters[index].getIndex();
    }

    public int getParamCount() {
        return ConstantPoolEntry.getParameterTypes(this.newDescriptor).size();
    }

    public boolean hasNoAddedParams() {
        return this.addedParameters.length == 0;
    }

    public boolean isLongParam(int index) {
        return this.addedParameters[index].getTypeChar() == 'J';
    }

    public int[] getParamIndices() {
        int count = this.addedParameters.length;
        int[] array = new int[count];

        for (int i = 0; i < count; i++) {
            array[i] = this.addedParameters[i].getIndex();
        }

        return array;
    }

    public int getShiftCount(int value) {
        return 64 - this.getKeyBitCount(value);
    }

    public AddedParameter getFirstParam() {
        return this.addedParameters[0];
    }

    public int getAddedParamCount() {
        return this.addedParameters.length;
    }

    public int getKeyBitOffset(int value) {
        int value2;
        if (value == 0) {
            value2 = 0;
        } else {
            int bc = this.getKeyBitCount(0);
            if (value == 1) {
                value2 = bc;
            } else {
                int bd = this.getKeyBitCount(1);
                value2 = bc + bd;
            }
        }

        return value2;
    }

    public int countIntParams() {
        int index = 0;
        AddedParameter[] addedParameters1 = this.addedParameters;
        int count = addedParameters1.length;

        for (int i = 0; i < count; i++) {
            if (addedParameters1[i].getTypeChar() == 'I') {
                index++;
            }
        }

        return index;
    }
}
