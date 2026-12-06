package com.zelix.klassmaster.classfile.insn;

import com.zelix.klassmaster.util.NonNullList;
import com.zelix.klassmaster.util.TwoKeyMap;
import com.zelix.klassmaster.util.ZKMUtils;

import java.util.*;

public class NaturalLoop implements Comparable {
    public BasicBlock followBlock;
    private List latchBlocks = new ArrayList();
    private Set loopBlocks = ZKMUtils.createHashSet();
    private BasicBlock header;
    private BasicBlock exitBranchTarget;

    public NaturalLoop(BasicBlock basicBlock, BasicBlock basicBlock1) {
        this.header = basicBlock;
        this.latchBlocks.add(basicBlock1);
        if (basicBlock1.isFirstOfTwoSuccessors(basicBlock)) {
            this.exitBranchTarget = basicBlock1.getSecondSuccessor();
            if (basicBlock.getLastSuccessor() != this.exitBranchTarget) {
                this.followBlock = basicBlock.getLastSuccessor();
            } else {
                this.followBlock = basicBlock;
            }
        } else {
            this.exitBranchTarget = basicBlock.getSecondSuccessor();
            this.followBlock = basicBlock.getFirstSuccessor();
        }
    }

    public int compareHeaderPosition(NaturalLoop naturalLoop1) {
        return this.header.getStartIndex() - naturalLoop1.header.getStartIndex();
    }

    private void addMarkedBlocks(BitSet bitSet, List list1) {
        int count = list1.size();

        for (int i = 0; i < count; i++) {
            if (bitSet.get(i)) {
                this.loopBlocks.add(list1.get(i));
            }
        }
    }

    public List getLatchBlocks() {
        return new NonNullList(this.latchBlocks);
    }

    public BasicBlock getExitBranchTarget() {
        return this.exitBranchTarget;
    }

    public boolean containsBlock(Object context) {
        return this.loopBlocks.contains(context);
    }

    public boolean containsInstruction(Integer integer) {
        Iterator iterator = this.loopBlocks.iterator();

        while (iterator.hasNext()) {
            if (((BasicBlock) iterator.next()).containsIndex(integer)) {
                return true;
            }
        }

        return false;
    }

    public BasicBlock getFirstLatchBlock() {
        return (BasicBlock) this.latchBlocks.get(0);
    }

    public void computeLoopBlocks(List list1, TwoKeyMap twoKeyMap) {
        HashSet hashSet = ZKMUtils.createHashSet();
        BitSet bitSet = new BitSet(list1.size());
        Iterator iterator = this.latchBlocks.iterator();

        while (iterator.hasNext()) {
            BasicBlock basicBlock = (BasicBlock) iterator.next();
            bitSet.clear();
            this.collectBlocksToHeader(basicBlock, bitSet, hashSet, list1);
        }

        if (twoKeyMap != null) {
            iterator = twoKeyMap.keySet().iterator();

            while (iterator.hasNext()) {
                BasicBlock basicBlock3 = (BasicBlock) iterator.next();
                if (this.loopBlocks.contains(basicBlock3)) {
                    Iterator iterator1 = twoKeyMap.getInnerMap(basicBlock3).keySet().iterator();

                    while (iterator1.hasNext()) {
                        BasicBlock basicBlock1 = (BasicBlock) iterator1.next();
                        Iterator iterator2 = this.latchBlocks.iterator();

                        while (iterator2.hasNext()) {
                            BasicBlock basicBlock2 = (BasicBlock) iterator2.next();
                            bitSet.clear();
                            if (basicBlock1.canReach(basicBlock2, bitSet)) {
                                this.loopBlocks.add(basicBlock1);
                            }
                        }
                    }
                }
            }
        }
    }

    public void addLatchBlock(Object context) {
        this.latchBlocks.add(context);
    }

    public BasicBlock getFollowBlock() {
        return this.followBlock;
    }

    private void collectBlocksToHeader(BasicBlock basicBlock, BitSet bitSet, Set set1, List list1) {
        if (set1.add(basicBlock)) {
            bitSet.set(basicBlock.getIndex());
            if (basicBlock == this.header) {
                this.addMarkedBlocks(bitSet, list1);
            } else {
                List list2 = basicBlock.getPredecessors();
                if (list2 != null) {
                    int count = list2.size();
                    Iterator iterator = list2.iterator();

                    while (iterator.hasNext()) {
                        BasicBlock basicBlock1 = (BasicBlock) iterator.next();
                        this.collectBlocksToHeader(basicBlock1, count > 0 ? (BitSet) bitSet.clone() : bitSet, set1, list1);
                    }
                }
            }
        } else {
            this.addMarkedBlocks(bitSet, list1);
        }
    }

    public BasicBlock getHeader() {
        return this.header;
    }

    @Override
    public int compareTo(Object naturalLoop) {
        return this.compareHeaderPosition((NaturalLoop) naturalLoop);
    }
}
