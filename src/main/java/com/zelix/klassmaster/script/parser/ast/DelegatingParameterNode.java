package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.ScriptEnvironment;

import java.io.IOException;

public abstract class DelegatingParameterNode extends ZKMScriptParameterNode {
    public SingleValueParameterNode valueParameter;

    public DelegatingParameterNode(int value) {
        super(value);
    }

    @Override
    public int getValueCount() {
        return this.valueParameter.getValueCount();
    }

    @Override
    public void execute(Object context, Object scriptEnvironment) throws ZKMException, IOException {
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        this.valueParameter = (SingleValueParameterNode) this.jjtGetChild(0);
        this.valueParameter.execute(this, scriptEnvironment1);
    }

    @Override
    public String getParameterName() {
        return this.valueParameter.getParameterName();
    }

    @Override
    public String getValue(int value) {
        return this.valueParameter.getValue(value);
    }
}
