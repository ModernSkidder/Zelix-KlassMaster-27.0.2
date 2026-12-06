package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.obfuscator.exclude.DescribableSpec;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;

import java.io.IOException;

public abstract class OrSpecifierNode extends ZKMScriptSimpleNode {
    private static final String OR_SEPARATOR = " || ";
    public boolean negated = false;

    public OrSpecifierNode(int value) {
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
        StringBuilder stringBuilder;
        int index;
        label44:
        {
            stringBuilder = new StringBuilder();
            index = this.children.length;
            StringBuilder stringBuilder2;
            char bd;
            if (!this.negated) {
                if (index <= 1) {
                    break label44;
                }

                stringBuilder2 = stringBuilder;
                bd = '(';
            } else {
                stringBuilder2 = stringBuilder;
                bd = '(';
            }

            stringBuilder2.append(bd);
        }

        for (int i = 0; i < index; i++) {
            DescribableSpec describableSpec = (DescribableSpec) this.children[i];
            stringBuilder.append(describableSpec.getSpecText());
            if (i < index - 1) {
                stringBuilder.append(OR_SEPARATOR);
            }
        }

        StringBuilder stringBuilder1;
        char bc;
        if (!this.negated) {
            if (index <= 1) {
                return (this.negated ? "!" : "") + stringBuilder.toString();
            }

            stringBuilder1 = stringBuilder;
            bc = ')';
        } else {
            stringBuilder1 = stringBuilder;
            bc = ')';
        }

        stringBuilder1.append(bc);
        return (this.negated ? "!" : "") + stringBuilder.toString();
    }

    public void setNegated() {
        this.negated = true;
    }
}
