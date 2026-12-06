package com.zelix.klassmaster.classfile.attribute;

import com.zelix.klassmaster.classfile.constpool.UsedConstantsCollector;

import java.io.DataOutputStream;
import java.io.IOException;

public interface AnnotationElementValueType {
    void updateAfterFieldRename();

    boolean isValid();

    void writeRemapped(DataOutputStream dataOutputStream, Object context, Object context2) throws IOException;

    void write(int value, DataOutputStream dataOutputStream, int value2, int bc) throws IOException;

    void updateAfterClassRename(Object context, Object context2);

    int getByteLength();

    void collectReferencedClasses(Object context);

    void collectUsedConstants(char character, int value, UsedConstantsCollector usedConstantsCollector, char bc);

    void updateAfterMethodRename();
}
