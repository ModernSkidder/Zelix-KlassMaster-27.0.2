package com.zelix.klassmaster.changelog.parser;

import com.zelix.klassmaster.changelog.AbstractChangeLog;
import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.IOException;

public abstract class ChangeLogSimpleNode implements ChangeLogNode {
    private static String interpretErrorPrefix = "Node class needed for or interpret() not defined for ";
    private static String[] opaqueStrings = null;
    public ChangeLogNode[] children;
    public ChangeLogNode parent;
    public int id;

    public ChangeLogSimpleNode(int id) {
        this.id = id;
    }

    public static String[] getOpaqueStrings() {
        return opaqueStrings;
    }

    @Override
    public void jjtOpen() {}

    @Override
    public void dump() {
        if (this.children != null) {
            for (int i = 0; i < this.children.length; i++) {
                this.children[i].dump();
                this.children[i] = null;
            }

            this.children = null;
        }
    }

    @Override
    public void jjtAddChild(ChangeLogNode changeLogNode, int index) {
        if (this.children == null) {
            this.children = new ChangeLogNode[index + 1];
        } else if (index >= this.children.length) {
            ChangeLogNode[] changeLogNodes = new ChangeLogNode[index + 1];
            System.arraycopy(this.children, 0, changeLogNodes, 0, this.children.length);
            this.children = changeLogNodes;
        }

        this.children[index] = changeLogNode;
    }

    @Override
    public void jjtClose() {}

    @Override
    public int jjtGetNumChildren() {
        return this.children == null ? 0 : this.children.length;
    }

    @Override
    public void interpret(ChangeLogNode changeLogNode, int value, int value2, int bc,
            AbstractChangeLog abstractChangeLog) throws ZKMException, IOException {
        throw new Error(interpretErrorPrefix + this.getNodeName());
    }

    public String getNodeName() {
        return ChangeLogTreeConstants.NODE_NAMES[this.id];
    }

    @Override
    public ChangeLogNode jjtGetChild(int index) {
        return this.children[index];
    }

    @Override
    public void jjtSetParent(ChangeLogNode changeLogNode) {
        this.parent = changeLogNode;
    }
}
