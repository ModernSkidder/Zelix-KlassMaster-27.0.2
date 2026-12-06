package com.zelix.klassmaster.obfuscator.exclude;

import com.zelix.klassmaster.classfile.ProgramClass;
import com.zelix.klassmaster.classfile.hierarchy.ClassRepository;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.IOException;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import java.util.Set;

public abstract class FixedClassMatchHandler extends ExclusionSetBase {
    public final Set matchedClasses = ZKMUtils.createHashSet();

    public FixedClassMatchHandler(ClassRepository classRepository1, List list1, ScriptEnvironment scriptEnvironment1) {
        super(classRepository1, list1, scriptEnvironment1);
    }

    public boolean isMatchedClass(Object context) {
        return this.matchedClasses.contains(context);
    }

    @Override
    public final boolean excludeClass(ProgramClass programClass1, String text) throws ZKMException, IOException {
        this.matchedClasses.add(programClass1);
        boolean flag = this.markClassExcluded(programClass1, programClass1);
        if (super.scriptEnvironment.isVerbose()) {
            super.logWriter.println("\tMatching class \"" + this.describeClass(programClass1) + "\" as fixed because of \"" + text + "\"");
        }

        return flag;
    }

    public boolean markClassExcluded(ProgramClass programClass1, Object context) {
        Object context2 = super.includedClasses.remove(programClass1);
        if (context2 != null) {
            super.excludedClasses.put(programClass1, context);
        }

        return context2 != null;
    }

    public Enumeration getMatchedClasses() {
        return Collections.enumeration(this.matchedClasses);
    }
}
