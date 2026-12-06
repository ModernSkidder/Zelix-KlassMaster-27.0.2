package com.zelix.klassmaster.proguard.mapping.parser.ast;

import com.zelix.klassmaster.proguard.mapping.parser.ProGuardMappingSimpleNode;

public abstract class ProGuardNameChangeNode extends ProGuardMappingSimpleNode {
    public String newName;
    public String oldName;

    public ProGuardNameChangeNode(int value) {
        super(value);
    }

    public final String getNewName() {
        return this.newName;
    }

    public final void setNewName(String text) {
        this.newName = text;
    }

    public final String getOldName() {
        return this.oldName;
    }

    public final void setOldName(String text) {
        this.oldName = text;
    }
}
