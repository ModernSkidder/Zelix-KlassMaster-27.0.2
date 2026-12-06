package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.IOException;

public abstract class SingleValueParameterNode extends ZKMScriptParameterNode {
    public ScriptValueNode valueNode;
    public String parameterName;

    public SingleValueParameterNode(int value) {
        super(value);
    }

    @Override
    public int getValueCount() {
        return this.valueNode != null ? 1 : 0;
    }

    @Override
    public void execute(Object context, Object context2) throws ZKMException, IOException {
        this.valueNode = (ScriptValueNode) this.jjtGetChild(0);
    }

    @Override
    public String getValue(int value) {
        if (value == 0) {
            return this.valueNode.getValue();
        }
        throw new IllegalArgumentException(String.valueOf(value));
    }

    @Override
    public String getParameterName() {
        return this.parameterName;
    }

    public void setParameterName(String text) {
        this.parameterName = text;
    }
}
