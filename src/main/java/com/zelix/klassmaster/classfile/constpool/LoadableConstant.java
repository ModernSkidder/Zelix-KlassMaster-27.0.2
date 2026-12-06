package com.zelix.klassmaster.classfile.constpool;

import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.IOException;

public interface LoadableConstant extends ConstantReferenceVisitable {
    void setValueFromString(String text) throws ZKMException, IOException;

    @Override
    boolean registerUsage(UsedConstantsCollector usedConstantsCollector, Object context, Object context2);

    String getEditableValue();

    String getTypeName();
}
