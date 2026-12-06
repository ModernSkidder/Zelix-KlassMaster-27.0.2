package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.obfuscator.exclude.DescribableSpec;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;

import java.io.IOException;

public abstract class ComplexSpecifierNode extends ZKMScriptSimpleNode {
    public ComplexSpecifierNode(int value) {
        super(value);
    }

    public abstract boolean isLiteralName();

    @Override
    public void execute(Object context, Object scriptEnvironment) throws ZKMException, IOException {
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        this.jjtGetChild(0).execute(this, scriptEnvironment1);
    }

    public final String getChildDescription() {
        return ((DescribableSpec) this.jjtGetChild(0)).getSpecText();
    }

    public String getSpecText() {
        return ((DescribableSpec) this.jjtGetChild(0)).getSpecText();
    }
}
