package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.obfuscator.exclude.DescribableSpec;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;

import java.io.IOException;

public abstract class AndSpecifierNode extends ZKMScriptSimpleNode {
    private static final String AND_SEPARATOR = " && ";

    public AndSpecifierNode(int value) {
        super(value);
    }

    @Override
    public void execute(Object context, Object scriptEnvironment) throws ZKMException, IOException {
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        int count = this.jjtGetNumChildren();

        for (int i = 0; i < count; i++) {
            this.jjtGetChild(i).execute(this, scriptEnvironment1);
        }
    }

    public String getSpecText() {
        StringBuffer stringBuffer = new StringBuffer();
        int index = this.children.length;
        if (index > 1) {
            stringBuffer.append('(');
        }

        for (int i = 0; i < index; i++) {
            DescribableSpec describableSpec = (DescribableSpec) this.children[i];
            stringBuffer.append(describableSpec.getSpecText());
            if (i < index - 1) {
                stringBuffer.append(AND_SEPARATOR);
            }
        }

        if (index > 1) {
            stringBuffer.append(')');
        }

        return stringBuffer.toString();
    }
}
