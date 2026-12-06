package com.zelix.klassmaster.script;

import com.zelix.klassmaster.script.parser.ZKMScriptNode;

import java.util.ArrayList;
import java.util.List;

public class ZKMScriptTreeState {
    public boolean nodeCreated;
    public List nodes = new ArrayList();
    public List marks = new ArrayList();
    public int stackSize = 0;
    public int currentMark = 0;

    public void closeNodeScope(ZKMScriptNode zkmScriptNode) {
        int value = this.nodeArity();
        this.currentMark = (Integer) this.marks.remove(this.marks.size() - 1);

        while (true) {
            int index = value;
            value += -1;
            if (index <= 0) {
                zkmScriptNode.jjtOpen();
                this.pushNode(zkmScriptNode);
                this.nodeCreated = true;
                return;
            }

            ZKMScriptNode zkmScriptNode1 = this.popNode();
            zkmScriptNode1.jjtSetParent(zkmScriptNode);
            zkmScriptNode.jjtAddChild(zkmScriptNode1, value);
        }
    }

    public int nodeArity() {
        return this.stackSize - this.currentMark;
    }

    public void pushNode(Object context) {
        this.nodes.add(context);
        this.stackSize++;
    }

    public ZKMScriptNode popNode() {
        List list1;
        if (--this.stackSize < this.currentMark) {
            this.currentMark = (Integer) this.marks.remove(this.marks.size() - 1);
            list1 = this.nodes;
        } else {
            list1 = this.nodes;
        }

        return (ZKMScriptNode) list1.remove(this.nodes.size() - 1);
    }

    public void clearNodeScope() {
        for (int i = this.stackSize; i > this.currentMark; i = this.stackSize) {
            this.popNode();
        }

        this.currentMark = (Integer) this.marks.remove(this.marks.size() - 1);
    }

    public void openNodeScope(ZKMScriptNode zkmScriptNode) {
        this.marks.add(this.currentMark);
        this.currentMark = this.stackSize;
        zkmScriptNode.jjtClose();
    }
}
