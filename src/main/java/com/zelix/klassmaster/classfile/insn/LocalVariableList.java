package com.zelix.klassmaster.classfile.insn;

import com.zelix.klassmaster.classfile.MethodSignature;

import java.util.*;

public class LocalVariableList implements LocalVariableProvider {
    public int[] shuffledIndices;
    public MethodBytecode methodBytecode;
    private List slots;

    public LocalVariableList(MethodBytecode methodBytecode1, int value) {
        this.methodBytecode = methodBytecode1;
        this.slots = new ArrayList(value);
        String descriptor = this.methodBytecode.getMethod().getDescriptor();
        this.addParameterSlots(this.methodBytecode.isStatic(), descriptor);
    }

    public LocalVariableList(boolean flag, String text, int value) {
        this.slots = new ArrayList(value);
        this.addParameterSlots(flag, text);
    }

    public static boolean isWideType(String text) {
        return text.equals("J") || text.equals("D");
    }

    public int getLastSlotIndex() {
        return this.slots.isEmpty() ? -1 : ((LocalVariableSlot) this.slots.get(this.slots.size() - 1)).getIndex();
    }

    public void clearWideFlagsFrom(int value) {
        for (int i = value; i < this.slots.size(); i++) {
            LocalVariableSlot localVariableSlot1 = (LocalVariableSlot) this.slots.get(i);
            localVariableSlot1.clearWideFirstHalf();
            localVariableSlot1.clearWideSecondHalf();
        }
    }

    public LocalVariableSlot insertSlot(int value, boolean flag, int value2) {
        LocalVariableSlot localVariableSlot1;
        if (flag) {
            LocalVariableSlot localVariableSlot2 = new LocalVariableSlot(value + 1, false, true, value2);
            this.slots.add(value, localVariableSlot2);
            localVariableSlot1 = new LocalVariableSlot(value, true, false, value2);
            this.slots.add(value, localVariableSlot1);
        } else {
            localVariableSlot1 = new LocalVariableSlot(value, value2);
            this.slots.add(value, localVariableSlot1);
        }

        return localVariableSlot1;
    }

    public LocalVariableSlot getPenultimateSlot() {
        return this.slots.isEmpty() ? null : (LocalVariableSlot) this.slots.get(this.slots.size() - 2);
    }

    public int renumberSlots() {
        int index = 0;

        for (int i = 0; i < this.slots.size(); i++) {
            ((LocalVariableSlot) this.slots.get(i)).replaceIndex(index);
            index++;
        }

        return ((LocalVariableSlot) this.slots.get(this.slots.size() - 1)).getIndex();
    }

    public int[] getShuffledIndices() {
        return this.shuffledIndices;
    }

    public boolean shuffleSlots(int value, int count, Random random1) {
        ArrayList arrayList = new ArrayList(this.slots.size());

        for (int i = value; i < count; i++) {
            ArrayList arrayList1 = new ArrayList();
            arrayList.add(arrayList1);
            LocalVariableSlot localVariableSlot1 = (LocalVariableSlot) this.slots.get(i);
            arrayList1.add(localVariableSlot1);
            int bc = i;

            while (localVariableSlot1.isWideFirstHalf() || localVariableSlot1.isWideSecondHalf() && bc < count - 1) {
                localVariableSlot1 = (LocalVariableSlot) this.slots.get(++bc);
                if (!localVariableSlot1.isWideFirstHalf() && !localVariableSlot1.isWideSecondHalf()) {
                    break;
                }

                arrayList1.add(localVariableSlot1);
            }

            i += arrayList1.size() - 1;
        }

        boolean flag = false;
        if (arrayList.size() > 1) {
            Collections.shuffle(arrayList, random1);
            this.shuffledIndices = new int[count - value];
            int be = value;
            Iterator iterator1 = arrayList.iterator();

            while (iterator1.hasNext()) {
                List list1 = (List) iterator1.next();
                Iterator iterator = list1.iterator();

                while (iterator.hasNext()) {
                    LocalVariableSlot localVariableSlot2 = (LocalVariableSlot) iterator.next();
                    this.shuffledIndices[be - value] = localVariableSlot2.getIndex();
                    this.slots.set(be++, localVariableSlot2);
                }
            }

            this.renumberSlots();
            flag = true;
        }

        return flag;
    }

    public int getSlotCount() {
        return this.slots.size();
    }

    public void setMethodBytecode(MethodBytecode methodBytecode1) {
        this.methodBytecode = methodBytecode1;
    }

    @Override
    public LocalVariableSlot lookupSlot(int count, LocalVariableAccessKind localVariableAccessKind, int value) {
        LocalVariableSlot localVariableSlot1;
        if (this.slots.size() > count) {
            localVariableSlot1 = (LocalVariableSlot) this.slots.get(count);
            if (localVariableAccessKind.isWide()) {
                localVariableSlot1.clearWideSecondHalf();
                localVariableSlot1.markWideFirstHalf();
                if (this.slots.size() > count + 1) {
                    LocalVariableSlot localVariableSlot2 = (LocalVariableSlot) this.slots.get(count + 1);
                    localVariableSlot2.clearWideFirstHalf();
                    localVariableSlot2.markWideSecondHalf();
                } else {
                    LocalVariableSlot localVariableSlot4 = new LocalVariableSlot(count + 1, false, true, value);
                    this.slots.add(localVariableSlot4);
                }
            } else {
                if (localVariableSlot1.isWideFirstHalf()) {
                    LocalVariableSlot localVariableSlot5 = (LocalVariableSlot) this.slots.get(count + 1);
                    localVariableSlot5.clearWideSecondHalf();
                    localVariableSlot5.clearWideFirstHalf();
                }

                localVariableSlot1.clearWideFirstHalf();
                localVariableSlot1.clearWideSecondHalf();
            }
        } else {
            for (int i = this.slots.size(); i < count; i++) {
                LocalVariableSlot localVariableSlot3 = new LocalVariableSlot(i, value);
                this.slots.add(localVariableSlot3);
            }

            if (localVariableAccessKind.isWide()) {
                localVariableSlot1 = new LocalVariableSlot(count, true, false, value);
                this.slots.add(localVariableSlot1);
                LocalVariableSlot localVariableSlot6 = new LocalVariableSlot(count + 1, false, true, value);
                this.slots.add(localVariableSlot6);
            } else {
                localVariableSlot1 = new LocalVariableSlot(count, value);
                this.slots.add(localVariableSlot1);
            }
        }

        return localVariableSlot1;
    }

    public LocalVariableSlot getSlotAt(int index) {
        return !this.slots.isEmpty() && index <= this.slots.size() - 1 ? (LocalVariableSlot) this.slots.get(index) : null;
    }

    public void moveTrailingSlots(int value, Integer integer) {
        int count = this.slots.size();
        int bc = count - value;
        if (bc != 0) {
            ArrayList arrayList = new ArrayList(value);

            for (int i = bc; i < count; i++) {
                LocalVariableSlot localVariableSlot1 = (LocalVariableSlot) this.slots.remove(bc);
                arrayList.add(localVariableSlot1);
            }

            this.slots.addAll(integer, arrayList);
            this.renumberSlots();
        }
    }

    public LocalVariableSlot removeSlot(int value) {
        LocalVariableSlot localVariableSlot1 = (LocalVariableSlot) this.slots.remove(value);
        if (localVariableSlot1.isWideFirstHalf()) {
            LocalVariableSlot localVariableSlot2 = (LocalVariableSlot) this.slots.remove(value);
        }

        return localVariableSlot1;
    }

    public void addParameterSlots(boolean flag, String text) {
        List list1 = MethodSignature.splitParameterDescriptors(text);
        int index = 0;
        if (!flag) {
            index++;
            this.slots.add(new LocalVariableSlot(0));
        }

        for (int i = 0; i < list1.size(); i++) {
            if (isWideType((String) list1.get(i))) {
                int bc = index++;
                this.slots.add(new LocalVariableSlot(bc, true, false));
                int bd = index++;
                this.slots.add(new LocalVariableSlot(bd, false, true));
            } else {
                int be = index++;
                this.slots.add(new LocalVariableSlot(be));
            }
        }
    }
}
