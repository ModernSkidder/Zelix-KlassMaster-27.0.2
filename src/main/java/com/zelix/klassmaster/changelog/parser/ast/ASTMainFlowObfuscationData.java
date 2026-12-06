package com.zelix.klassmaster.changelog.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.IOException;

public class ASTMainFlowObfuscationData extends FlowObfuscationDataNode {
    public ASTMainFlowObfuscationData() {
        super(41);
    }

    @Override
    public void applyToChangeLog(Object context) throws ZKMException, IOException {
        if (super.className != null) {
            super.changeLog.addMainFlowObfuscationData(super.className, super.values);
        }
    }
}
