package com.zelix.klassmaster.obfuscator.references;

import com.zelix.klassmaster.classfile.ProgramClass;
import com.zelix.klassmaster.exceptions.ZKMException;

public interface SyntheticClassFactory {
    ProgramClass createSyntheticClass(String text, int value, int value2, int bc, Object context) throws ZKMException;
}
