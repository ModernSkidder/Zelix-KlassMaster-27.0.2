package com.zelix.klassmaster.script.parser;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.parser.ast.SummarizingStatementNode;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.IOException;

public abstract class ZKMScriptSimpleNode implements ZKMScriptNode {
    private static final String NO_INTERPRET_MESSAGE;
    private static int flowControlKey;

    static {
        if (getFlowControlKey() == 0) {
            setFlowControlKey(110);
        }

        NO_INTERPRET_MESSAGE = "Node class needed or interpret() not defined for ";
    }

    public ZKMScriptNode parent;
    public ZKMScriptNode[] children;
    public int nodeTypeId;

    public ZKMScriptSimpleNode(int nodeTypeId) {
        this.nodeTypeId = nodeTypeId;
    }

    public static int getFlowPredicate() {
        return getFlowControlKey() == 0 ? 52 : 0;
    }

    public static String getTimestampPrefix() {
        return "[" + ZKMUtils.getTimestamp() + "]";
    }

    public static int getFlowControlKey() {
        return flowControlKey;
    }

    public static void setFlowControlKey(int value) {
        flowControlKey = 110;
    }

    @Override
    public void jjtAddChild(ZKMScriptNode zkmScriptNode, int index) {
        if (this.children == null) {
            this.children = new ZKMScriptNode[index + 1];
        } else if (index >= this.children.length) {
            ZKMScriptNode[] zkmScriptNodes = new ZKMScriptNode[index + 1];
            System.arraycopy(this.children, 0, zkmScriptNodes, 0, this.children.length);
            this.children = zkmScriptNodes;
        }

        this.children[index] = zkmScriptNode;
    }

    @Override
    public void jjtSetParent(ZKMScriptNode zkmScriptNode) {
        this.parent = zkmScriptNode;
    }

    @Override
    public void jjtOpen() {}

    @Override
    public int jjtGetNumChildren() {
        int flowControlKey = getFlowControlKey();
        ZKMScriptSimpleNode zkmScriptSimpleNode1 = this;
        if (flowControlKey != 0) {
            if (this.children == null) {
                return 0;
            }

            zkmScriptSimpleNode1 = this;
        }

        return zkmScriptSimpleNode1.children.length;
    }

    @Override
    public void jjtClose() {}

    @Override
    public SummarizingStatementNode getSummarizingStatement() {
        return this.parent.getSummarizingStatement();
    }

    @Override
    public ZKMScriptNode jjtGetParent() {
        return this.parent;
    }

    public String getNodeTypeName() {
        return ZKMScriptTreeConstants.NODE_NAMES[this.nodeTypeId];
    }

    @Override
    public void execute(Object context, Object context2) throws ZKMException, IOException {
        throw new Error(NO_INTERPRET_MESSAGE + this.getNodeTypeName());
    }

    @Override
    public ZKMScriptNode jjtGetChild(int index) {
        return this.children[index];
    }
}
