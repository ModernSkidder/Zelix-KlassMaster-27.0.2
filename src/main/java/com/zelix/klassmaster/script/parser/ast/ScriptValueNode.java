package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;

import java.io.IOException;

public abstract class ScriptValueNode extends ZKMScriptSimpleNode {
    public String value;

    public ScriptValueNode(int value2) {
        super(value2);
    }

    @Override
    public void execute(Object context, Object context2) throws ZKMException, IOException {}

    public final String getValue() {
        return this.value;
    }

    public final void setValue(String text) {
        this.value = text;
    }
}
