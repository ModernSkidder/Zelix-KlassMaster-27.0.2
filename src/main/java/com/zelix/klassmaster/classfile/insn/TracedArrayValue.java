package com.zelix.klassmaster.classfile.insn;

import com.zelix.klassmaster.obfuscator.reflection.InstructionReasonNote;
import com.zelix.klassmaster.obfuscator.reflection.NullReflectionValue;
import com.zelix.klassmaster.obfuscator.reflection.PendingReflectionValue;
import com.zelix.klassmaster.util.IntegerCache;
import com.zelix.klassmaster.util.MutableInt;
import com.zelix.klassmaster.util.ZKMUtils;

import java.util.*;

public class TracedArrayValue implements TrackedValue {
    private static final String NULL_TEXT = "null";
    public int length;
    public HashSet[] elementValues;
    public List failureReasons;

    public TracedArrayValue(int length) {
        this.length = length;
        this.elementValues = new HashSet[length];
        this.failureReasons = new ArrayList();
    }

    public TracedArrayValue(int length, List list1) {
        this.length = length;
        this.elementValues = new HashSet[length];
        this.failureReasons = list1;
    }

    @Override
    public String getNormalizedName() {
        return this.getStringValue();
    }

    public void resolvePendingValues(HashMap hashMap, IntegerCache integerCache1, MethodBytecode methodBytecode1) {
        int index = 0;
        int index2 = 0;

        for (HashSet[] hashSets = this.elementValues; index2 < hashSets.length; hashSets = this.elementValues) {
            HashSet hashSet = this.elementValues[index];
            Iterator iterator = ZKMUtils.copyHashSet(hashSet).iterator();

            while (iterator.hasNext()) {
                TrackedValue trackedValue = (TrackedValue) iterator.next();
                if (trackedValue.isPending()
                        && trackedValue instanceof PendingReflectionValue
                        && ((PendingReflectionValue) trackedValue).getMethodBytecode() == methodBytecode1) {
                    CallArgumentValues callArgumentValues = (CallArgumentValues) hashMap.get(integerCache1.valueOf(trackedValue.getPendingInstructionIndex()));
                    if (callArgumentValues != null) {
                        Set set1 = callArgumentValues.getArgumentValues(0);
                        hashSet.remove(trackedValue);
                        hashSet.addAll(set1);
                    }
                }
            }

            index2 = ++index;
        }
    }

    @Override
    public boolean isConstant() {
        if (this.failureReasons.size() > 0) {
            return false;
        }

        int index = 0;
        int index2 = index;

        for (HashSet[] hashSets = this.elementValues; index2 < hashSets.length; hashSets = this.elementValues) {
            Iterator iterator = this.elementValues[index].iterator();

            while (iterator.hasNext()) {
                if (!((TrackedValue) iterator.next()).isConstant()) {
                    return false;
                }
            }

            index2 = ++index;
        }

        return true;
    }

    public String formatElements(boolean flag) {
        StringBuffer stringBuffer = new StringBuffer();
        int index = 0;
        int index2 = 0;

        for (HashSet[] hashSets = this.elementValues; index2 < hashSets.length; hashSets = this.elementValues) {
            HashSet hashSet = this.elementValues[index];
            stringBuffer.append("[");
            Iterator iterator = hashSet.iterator();

            while (iterator.hasNext()) {
                TrackedValue trackedValue = (TrackedValue) iterator.next();
                stringBuffer.append(flag && trackedValue.isConstant() && trackedValue.isKnown() ? trackedValue.getStringValue() : trackedValue.getDisplayText());
                if (iterator.hasNext()) {
                    stringBuffer.append(",");
                }
            }

            stringBuffer.append("]");
            index2 = ++index;
        }

        return stringBuffer.toString();
    }

    public ArrayList getAllValues() {
        ArrayList arrayList = new ArrayList();
        int index = 0;
        int index2 = 0;

        for (HashSet[] hashSets = this.elementValues; index2 < hashSets.length; hashSets = this.elementValues) {
            Iterator iterator = this.elementValues[index].iterator();

            while (iterator.hasNext()) {
                TrackedValue trackedValue = (TrackedValue) iterator.next();
                arrayList.add(trackedValue);
            }

            index2 = ++index;
        }

        return arrayList;
    }

    public ArrayList getFirstValues() {
        ArrayList arrayList = new ArrayList();
        int index = 0;
        int index2 = 0;

        for (HashSet[] hashSets = this.elementValues; index2 < hashSets.length; hashSets = this.elementValues) {
            TrackedValue trackedValue = null;
            Iterator iterator = this.elementValues[index].iterator();
            if (iterator.hasNext()) {
                trackedValue = (TrackedValue) iterator.next();
            }

            arrayList.add(trackedValue);
            index2 = ++index;
        }

        return arrayList;
    }

    public String[][] getValueCombinations() {
        if (this.elementValues.length == 0) {
            return new String[0][0];
        }

        int value = 1;
        HashSet[] hashSets = new HashSet[this.elementValues.length];
        int index = 0;
        int bc = 0;

        for (HashSet[] hashSets1 = this.elementValues; bc < hashSets1.length; hashSets1 = this.elementValues) {
            HashSet hashSet = this.elementValues[index];
            if (hashSet.size() == 0) {
                return (String[][]) null;
            }

            HashSet hashSet1 = ZKMUtils.createHashSet(ZKMUtils.getPrimeCapacity(hashSet.size()));
            Iterator iterator = hashSet.iterator();

            while (iterator.hasNext()) {
                TrackedValue trackedValue = (TrackedValue) iterator.next();
                trackedValue.getNormalizedName();
                hashSet1.add(trackedValue.getStringValue());
            }

            value *= hashSet1.size();
            hashSets[index] = hashSet1;
            bc = ++index;
        }

        String[][] strings = new String[value][hashSets.length];
        MutableInt mutableInt = new MutableInt(0);
        this.collectCombinations(strings, hashSets, mutableInt, 0, new String[hashSets.length]);
        return strings;
    }

    public HashSet getElementValues(int index) {
        return this.elementValues[index];
    }

    @Override
    public String getDisplayText() {
        return this.formatElements(false);
    }

    public void setElementValue(int index, TrackedValue trackedValue) {
        HashSet hashSet = ZKMUtils.createHashSet(3);
        hashSet.add(trackedValue);
        this.elementValues[index] = hashSet;
        if (trackedValue instanceof InstructionReasonNote) {
            this.failureReasons.add(((InstructionReasonNote) trackedValue).getReason());
        }
    }

    public boolean hasSingleValuePerElement() {
        int index = 0;
        int bc = 0;

        for (HashSet[] hashSets = this.elementValues; bc < hashSets.length; hashSets = this.elementValues) {
            HashSet hashSet = this.elementValues[index];
            int count = hashSet.size();
            if (count == 0) {
                return false;
            }

            if (count > 1) {
                String text = null;
                Iterator iterator = hashSet.iterator();

                while (iterator.hasNext()) {
                    TrackedValue trackedValue = (TrackedValue) iterator.next();
                    if (!trackedValue.isConstant()) {
                        return false;
                    }

                    String stringValue = trackedValue.getStringValue();
                    if (text == null) {
                        text = stringValue;
                    } else if (!text.equals(stringValue)) {
                        return false;
                    }
                }
            }

            bc = ++index;
        }

        return true;
    }

    @Override
    public boolean isKnown() {
        return this.length == 1 && this.elementValues[0].size() == 1 && this.elementValues[0].iterator().next() instanceof NullReflectionValue;
    }

    public void setElementValues(int index, HashSet hashSet) {
        this.elementValues[index] = hashSet;
    }

    public void collectCombinations(String[][] strings, HashSet[] hashSets, MutableInt mutableInt, int index,
            String[] strings1) {
        Iterator iterator = hashSets[index].iterator();

        while (iterator.hasNext()) {
            String[] strings2 = new String[strings1.length];
            System.arraycopy(strings1, 0, strings2, 0, index);
            strings2[index] = (String) iterator.next();
            if (index + 1 < strings1.length) {
                this.collectCombinations(strings, hashSets, mutableInt, index + 1, strings2);
            } else {
                strings[mutableInt.getValue()] = strings2;
                mutableInt.incrementAndGet();
            }
        }
    }

    @Override
    public int hashCode() {
        return this.elementValues.hashCode() ^ this.failureReasons.hashCode();
    }

    @Override
    public String getStringValue() {
        return this.length == 1 && this.elementValues[0].size() == 1 ? ((TrackedValue) this.elementValues[0].iterator().next()).getStringValue() : null;
    }

    @Override
    public boolean equals(Object tracedArrayValue) {
        boolean strictMergeEnabled = StackFrameState.isStrictMergeEnabled();
        boolean flag = tracedArrayValue instanceof TracedArrayValue;
        if (strictMergeEnabled) {
            if (flag) {
                TracedArrayValue tracedArrayValue1 = (TracedArrayValue) tracedArrayValue;
                TracedArrayValue tracedArrayValue2 = this;
                if (strictMergeEnabled) {
                    if (this.elementValues != tracedArrayValue1.elementValues) {
                        return false;
                    }

                    tracedArrayValue2 = this;
                }

                flag = tracedArrayValue2.failureReasons.equals(tracedArrayValue1.failureReasons);
                if (!strictMergeEnabled) {
                    return flag;
                }

                if (flag) {
                    return true;
                }

                return false;
            }

            flag = false;
        }

        return flag;
    }

    public int getLength() {
        return this.length;
    }

    @Override
    public int getPendingInstructionIndex() {
        return -1;
    }

    @Override
    public boolean isPending() {
        int index = 0;
        int index2 = 0;

        for (HashSet[] hashSets = this.elementValues; index2 < hashSets.length; hashSets = this.elementValues) {
            Iterator iterator = this.elementValues[index].iterator();

            while (iterator.hasNext()) {
                if (((TrackedValue) iterator.next()).isPending()) {
                    return true;
                }
            }

            index2 = ++index;
        }

        return false;
    }

    @Override
    public String getCombinedValueKey() {
        int index = 0;
        StringBuilder stringBuilder = new StringBuilder();

        for (HashSet hashSet : this.elementValues) {
            TreeSet treeSet = new TreeSet();
            Iterator iterator = hashSet.iterator();

            while (iterator.hasNext()) {
                TrackedValue trackedValue = (TrackedValue) iterator.next();
                String stringValue = trackedValue.getStringValue();
                treeSet.add(stringValue != null ? stringValue : NULL_TEXT);
            }

            int count = treeSet.size();
            int bc = 0;
            Iterator iterator1 = treeSet.iterator();

            while (iterator1.hasNext()) {
                String text = (String) iterator1.next();
                stringBuilder.append(text);
                if (bc++ < count) {
                    stringBuilder.append('!');
                }
            }

            if (index++ < this.length) {
                stringBuilder.append('~');
            }
        }

        return stringBuilder.toString();
    }
}
