package com.zelix.klassmaster.engine;

import com.zelix.klassmaster.classfile.ProgramClass;

import java.util.Comparator;

public class ProgramClassNameComparator implements Comparator {
    public final ObfuscationEngine engine;

    public ProgramClassNameComparator(ObfuscationEngine obfuscationEngine) {
        this.engine = obfuscationEngine;
    }

    @Override
    public int compare(Object programClass, Object programClass2) {
        return this.compareByName((ProgramClass) programClass, (ProgramClass) programClass2);
    }

    public int compareByName(ProgramClass programClass1, ProgramClass programClass2) {
        return programClass1.getDisplayLocationName().compareTo(programClass2.getDisplayLocationName());
    }
}
