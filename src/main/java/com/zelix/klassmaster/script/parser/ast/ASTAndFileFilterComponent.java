package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.FileFilterComponentSink;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;

import java.io.IOException;

public class ASTAndFileFilterComponent extends ZKMScriptSimpleNode implements FileFilterComponentSink {
    public ASTAndFileFilterComponent() {
        super(10);
    }

    @Override
    public void addFileFilterComponent(Object fileFilterNodeBase2) {
        FileFilterNodeBase fileFilterNodeBase = (FileFilterNodeBase) fileFilterNodeBase2;
        ((ASTFileFilter) this.jjtGetParent()).addAndTerm(fileFilterNodeBase);
    }

    @Override
    public void execute(Object context, Object scriptEnvironment) throws ZKMException, IOException {
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        this.jjtGetNumChildren();
        ((FileFilterNodeBase) this.jjtGetChild(0)).execute(this, scriptEnvironment1);
    }
}
