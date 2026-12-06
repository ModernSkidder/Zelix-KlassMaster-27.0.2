package com.zelix.klassmaster.changelog.parser.ast;

import com.zelix.klassmaster.changelog.AbstractChangeLog;
import com.zelix.klassmaster.changelog.parser.ChangeLogNode;
import com.zelix.klassmaster.changelog.parser.ChangeLogSimpleNode;
import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.IOException;

public abstract class ChangeLogValueListNode extends ChangeLogSimpleNode {
    public ChangeLogValueListNode(int value) {
        super(value);
    }

    @Override
    public final void interpret(ChangeLogNode changeLogNode, int bc, int bd, int be,
            AbstractChangeLog abstractChangeLog) throws ZKMException, IOException {
        FlowObfuscationDataNode flowObfuscationDataNode = (FlowObfuscationDataNode) changeLogNode;
        int count = this.jjtGetNumChildren();

        for (int i = 0; i < count; i++) {
            String value = ((ChangeLogValueNode) this.jjtGetChild(i)).getValue();
            flowObfuscationDataNode.addValue(value);
        }
    }
}
