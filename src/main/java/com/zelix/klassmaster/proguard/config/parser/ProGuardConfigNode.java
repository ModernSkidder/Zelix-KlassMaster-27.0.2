package com.zelix.klassmaster.proguard.config.parser;

import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.IOException;

public interface ProGuardConfigNode {
    void jjtSetParent(ProGuardConfigNode proGuardConfigNode);

    void jjtClose();

    void jjtOpen();

    void translate(Object context, Object context2) throws ZKMException, IOException;

    ProGuardConfigNode jjtGetChild(int value);

    ProGuardConfigNode jjtGetParent();

    void jjtAddChild(ProGuardConfigNode proGuardConfigNode, int value);

    int jjtGetNumChildren();
}
