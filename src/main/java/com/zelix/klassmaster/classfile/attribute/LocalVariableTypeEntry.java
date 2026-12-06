package com.zelix.klassmaster.classfile.attribute;

import com.zelix.klassmaster.classfile.ClassFileComponent;
import com.zelix.klassmaster.classfile.ClassFileInputStream;
import com.zelix.klassmaster.classfile.insn.LocalVariableList;
import com.zelix.klassmaster.exceptions.ZKMProcessingException;
import com.zelix.klassmaster.util.ListMultimap;

import java.io.IOException;
import java.util.HashMap;

public class LocalVariableTypeEntry extends LocalVariableEntry {
    private static final String ATTRIBUTE_NAME = "LocalVariableTypeTable";

    public LocalVariableTypeEntry(ClassFileComponent classFileComponent, ClassFileInputStream classFileInputStream,
            LocalVariableList localVariableList1, ListMultimap listMultimap,
            ListMultimap listMultimap1) throws IOException {
        super(classFileComponent, classFileInputStream, localVariableList1, listMultimap, listMultimap1);
    }

    @Override
    public void remapDescriptorClassNames(Object integer, Object integer2,
            HashMap hashMap) throws ZKMProcessingException {
        int value = (Integer) integer2;
        int value2 = (Integer) integer;
        String value3 = this.getDescriptorConstant().getValue();
        String value4 = SignatureAttribute.remapSignature(value3, value2, value, hashMap, this);
        if (!value3.equals(value4)) {
            this.getDescriptorConstant().setValue(value4);
        }
    }

    @Override
    public String getHolderTypeName(Object context, Object context2, Object context3) {
        return ATTRIBUTE_NAME;
    }
}
