package com.zelix.klassmaster.obfuscator.parameters;

import com.zelix.klassmaster.util.ListMultimap;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class LongKeyNode implements EncryptionKeyChain {
    public static int nextId = 0;
    private final List keyHistory = new ArrayList();
    private final int[] bitLayout;
    private final int id;
    public LongKeyNode previous;
    public long xorMask;
    public int index;
    public LongKeyNode next;

    public LongKeyNode(long value, int[] bitLayout, ListMultimap listMultimap, Set set1) {
        this.bitLayout = bitLayout;
        this.keyHistory.add(value);
        this.id = nextId++;
        listMultimap.addValue(bitLayout, this);
        set1.add(bitLayout);
    }

    public LongKeyNode(LongKeyNode longKeyNode1, int[] bitLayout) {
        this.bitLayout = bitLayout;
        int highByte = longKeyNode1.getHighByte();
        long mixedKey = longKeyNode1.getMixedKey();
        int bd = longKeyNode1.hashCode();
        long be = MethodParameterChanger.composeKey(highByte, mixedKey, bd, bitLayout);
        this.keyHistory.add(be);
        this.id = nextId++;
    }

    public LongKeyNode(int value, long value2, int bc, int[] bitLayout, ListMultimap listMultimap, Set set1) {
        long be = MethodParameterChanger.composeKey(value, value2, bc, bitLayout);
        this.bitLayout = bitLayout;
        this.keyHistory.add(be);
        this.id = nextId++;
        listMultimap.addValue(bitLayout, this);
        set1.add(bitLayout);
    }

    @Override
    public int hashCode() {
        return (int) MethodParameterChanger.extractLowPermutedBits(this.getCurrentKey(), 8, this.bitLayout);
    }

    public long getMiddleBitsAt(int value) {
        return MethodParameterChanger.extractPermutedBits(this.getKeyAt(value), 8, 55, this.bitLayout);
    }

    public long getLow56Bits() {
        return MethodParameterChanger.extractLowPermutedBits(this.getCurrentKey(), 56, this.bitLayout);
    }

    @Override
    public long pushKey(long value) {
        long currentKey = this.getCurrentKey();
        int[] bitLayout = this.bitLayout;
        long bd = MethodParameterChanger.extractPermutedBits(currentKey, 8, 55, bitLayout);
        long be = currentKey ^ this.xorMask ^ value;
        this.keyHistory.add(be);
        if (this.next != null) {
            this.next.pushKey(value);
        }

        return bd;
    }

    public boolean equals(Object longKeyNode) {
        if (this == longKeyNode) {
            return true;
        }
        if (!(longKeyNode instanceof LongKeyNode)) {
            return false;
        }
        LongKeyNode other = (LongKeyNode) longKeyNode;
        return MethodParameterChanger.extractLowPermutedBits(this.getCurrentKey(), 56, this.bitLayout)
                == MethodParameterChanger.extractLowPermutedBits(other.getCurrentKey(), 56, other.bitLayout);
    }

    public int getHighByte() {
        return (int) MethodParameterChanger.extractPermutedBits(this.getCurrentKey(), 56, 63, this.bitLayout);
    }

    public boolean hasPrevious() {
        return this.previous != null;
    }

    public Long getKeyAt(int value) {
        return (Long) this.keyHistory.get(value);
    }

    @Override
    public void appendToChain(Object longKeyNode) {
        LongKeyNode longKeyNode1 = (LongKeyNode) longKeyNode;
        if (this != longKeyNode1) {
            if (this.next == null) {
                this.next = longKeyNode1;
                longKeyNode1.previous = this;
            } else {
                this.next.appendToChain(longKeyNode1);
            }
        }
    }

    public boolean hasSuccessorIn(Set set1) {
        for (LongKeyNode longKeyNode1 = (LongKeyNode) this.getNext(); longKeyNode1 != null; longKeyNode1 = (LongKeyNode) longKeyNode1.getNext()) {
            if (set1.contains(longKeyNode1)) {
                return true;
            }
        }

        return false;
    }

    public void addKey(long value) {
        this.keyHistory.add(value);
    }

    public String toKeyString() {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(this.getMixedKey());
        stringBuilder.append(',');
        stringBuilder.append(this.hashCode());
        return stringBuilder.toString();
    }

    public void copyBitLayout(Object context) {
        System.arraycopy(context, 0, this.bitLayout, 0, this.bitLayout.length);
    }

    @Override
    public long getMixedKey() {
        return MethodParameterChanger.extractPermutedBits(this.getCurrentKey(), 8, 55, this.bitLayout);
    }

    public int getIndex() {
        return this.index;
    }

    public void setIndex(int index) {
        this.index = index;
    }

    public long getXorMask() {
        return this.xorMask;
    }

    public void setXorMask(long xorMask) {
        this.xorMask = xorMask;
    }

    @Override
    public long getCurrentKey() {
        return (Long) this.keyHistory.get(this.keyHistory.size() - 1);
    }

    public boolean hasSuccessor(LongKeyNode longKeyNode1) {
        for (LongKeyNode longKeyNode2 = (LongKeyNode) this.getNext(); longKeyNode2 != null; longKeyNode2 = (LongKeyNode) longKeyNode2.getNext()) {
            if (longKeyNode2 == longKeyNode1) {
                return true;
            }
        }

        return false;
    }

    public long extractBits() {
        long value = 75742086517046L;
        value = 105801543202538L ^ value;
        int[] bitLayout = this.bitLayout;
        return MethodParameterChanger.extractPermutedBits(this.getCurrentKey(), 0, 6, bitLayout);
    }

    public EncryptionKeyChain getNext() {
        return this.next;
    }

    @Override
    public boolean isKeyed() {
        return true;
    }

    public int[] getBitLayout() {
        return this.bitLayout;
    }

    @Override
    public boolean isOrderedBefore(EncryptionKeyChain encryptionKeyChain) {
        if (this == encryptionKeyChain) {
            return true;
        } else if (encryptionKeyChain instanceof LongKeyNode) {
            LongKeyNode longKeyNode1 = (LongKeyNode) encryptionKeyChain;
            return this.getHighByte() - longKeyNode1.getHighByte() <= 0;
        } else {
            return true;
        }
    }
}
