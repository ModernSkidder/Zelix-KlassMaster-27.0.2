package com.zelix.klassmaster.classfile.insn;

import com.zelix.klassmaster.util.SetMultiMap;

public interface LabelTargetHolder {
    InstructionUsageFlag getUsageFlag();

    void bindLabel(Integer integer, LabelInstruction labelInstruction);

    void registerLabelTargets(SetMultiMap setMultiMap);

    String getHolderTypeName(Object context, Object context2, Object context3);
}
