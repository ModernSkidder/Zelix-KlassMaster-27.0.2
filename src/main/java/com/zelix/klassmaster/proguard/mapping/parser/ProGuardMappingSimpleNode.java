package com.zelix.klassmaster.proguard.mapping.parser;

import com.zelix.klassmaster.proguard.ProGuardMappingTranslator;

public abstract class ProGuardMappingSimpleNode implements ProGuardMappingNode {
    private static int[] flowState;

    static {
        if (getFlowState() != null) {
            setFlowState(new int[3]);
        }
    }

    public ProGuardMappingNode parent;
    public ProGuardMappingNode[] children;
    public int id;

    public ProGuardMappingSimpleNode(int id) {
        this.id = id;
    }

    public static int[] getFlowState() {
        return flowState;
    }

    public static void setFlowState(int[] values) {
        flowState = values;
    }

    @Override
    public void translate(Object context, ProGuardMappingTranslator proGuardMappingTranslator) {
        int count = this.jjtGetNumChildren();

        for (int i = 0; i < count; i++) {
            this.jjtGetChild(i).translate(this, proGuardMappingTranslator);
        }
    }

    @Override
    public ProGuardMappingNode jjtGetChild(int index) {
        return this.children[index];
    }

    @Override
    public void jjtOpen() {}

    @Override
    public void jjtSetParent(ProGuardMappingNode proGuardMappingNode) {
        this.parent = proGuardMappingNode;
    }

    @Override
    public void jjtAddChild(ProGuardMappingNode proGuardMappingNode, int index) {
        ProGuardMappingNode[] proGuardMappingNodes1;
        if (this.children == null) {
            this.children = new ProGuardMappingNode[index + 1];
            proGuardMappingNodes1 = this.children;
        } else if (index >= this.children.length) {
            ProGuardMappingNode[] proGuardMappingNodes = new ProGuardMappingNode[index + 1];
            System.arraycopy(this.children, 0, proGuardMappingNodes, 0, this.children.length);
            this.children = proGuardMappingNodes;
            proGuardMappingNodes1 = this.children;
        } else {
            proGuardMappingNodes1 = this.children;
        }

        proGuardMappingNodes1[index] = proGuardMappingNode;
    }

    @Override
    public String toString() {
        return ProGuardMappingTreeConstants.jjtNodeName[this.id];
    }

    @Override
    public void jjtClose() {}

    @Override
    public int jjtGetNumChildren() {
        return this.children == null ? 0 : this.children.length;
    }
}
