package com.zelix.klassmaster.proguard.mapping.parser.ast;

import com.zelix.klassmaster.proguard.mapping.parser.ProGuardMappingSimpleNode;

public abstract class ProGuardMappingNameNode extends ProGuardMappingSimpleNode {
    public String name;

    public ProGuardMappingNameNode(int value) {
        super(value);
    }

    public final void setName(String text) {
        this.name = text.trim();
    }
}
