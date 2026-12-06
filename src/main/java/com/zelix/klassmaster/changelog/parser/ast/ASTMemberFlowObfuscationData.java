package com.zelix.klassmaster.changelog.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.IOException;
import java.util.List;

public class ASTMemberFlowObfuscationData extends FlowObfuscationDataNode {
    public ASTMemberFlowObfuscationData() {
        super(43);
    }

    @Override
    public void applyToChangeLog(Object context) throws ZKMException, IOException {
        if (super.className != null) {
            List list1 = super.values;
            String text = super.className;
            super.changeLog.addMemberFlowObfuscationData(text, list1);
        }
    }
}
