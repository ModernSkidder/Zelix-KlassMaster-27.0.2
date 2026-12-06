package com.zelix.klassmaster.changelog.parser.ast;

import com.zelix.klassmaster.changelog.ChangeLogNameHolder;
import com.zelix.klassmaster.changelog.TypeNameSetter;
import com.zelix.klassmaster.changelog.parser.ChangeLogSimpleNode;

public abstract class ChangeLogMethodSignatureNode extends ChangeLogSimpleNode
        implements TypeNameSetter, ChangeLogNameHolder {
    public String methodName;
    public String argumentTypes;

    public ChangeLogMethodSignatureNode(int value) {
        super(value);
    }

    @Override
    public final void setParsedName(Object context) {
        this.methodName = (String) context;
    }

    @Override
    public final void setTypeName(Object context) {
        this.argumentTypes = (String) context;
    }
}
