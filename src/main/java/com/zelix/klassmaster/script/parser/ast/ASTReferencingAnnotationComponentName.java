package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.IOException;

public class ASTReferencingAnnotationComponentName extends ScriptValueNode {
    public ASTReferencingAnnotationComponentName() {
        super(180);
    }

    @Override
    public void execute(Object astRenameFilterParameter, Object context) throws ZKMException, IOException {
        ((ASTRenameFilterParameter) astRenameFilterParameter).setReferencingAnnotationComponent(this.value);
    }
}
