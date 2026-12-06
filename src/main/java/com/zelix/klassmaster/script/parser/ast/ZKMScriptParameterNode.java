package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;

public abstract class ZKMScriptParameterNode extends ZKMScriptSimpleNode {
    public ZKMScriptParameterNode(int value) {
        super(value);
    }

    public abstract String getParameterName();

    public abstract int getValueCount();

    public abstract String getValue(int value);
}
