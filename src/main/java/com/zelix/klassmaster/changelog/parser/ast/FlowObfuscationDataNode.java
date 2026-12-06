package com.zelix.klassmaster.changelog.parser.ast;

import java.util.ArrayList;
import java.util.List;

public abstract class FlowObfuscationDataNode extends ChangeLogEntryNode {
    public String className;
    public List values = new ArrayList();

    public FlowObfuscationDataNode(int value) {
        super(value);
    }

    public final void setClassName(String text) {
        this.className = text;
    }

    @Override
    public final void beginEntry(Object context, Object context2) {}

    public final void addValue(Object context) {
        this.values.add(context);
    }
}
