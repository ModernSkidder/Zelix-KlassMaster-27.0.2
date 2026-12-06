package com.zelix.klassmaster.proguard.mapping.parser;

import com.zelix.klassmaster.proguard.ProGuardMappingTranslator;

public interface ProGuardMappingNode {
    void translate(Object context, ProGuardMappingTranslator proGuardMappingTranslator);

    void jjtClose();

    int jjtGetNumChildren();

    void jjtAddChild(ProGuardMappingNode proGuardMappingNode, int value);

    ProGuardMappingNode jjtGetChild(int value);

    void jjtOpen();

    void jjtSetParent(ProGuardMappingNode proGuardMappingNode);
}
