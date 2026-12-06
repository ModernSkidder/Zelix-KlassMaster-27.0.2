package com.zelix.klassmaster.obfuscator.exclude;

import com.zelix.klassmaster.classfile.ModuleInfoClass;
import com.zelix.klassmaster.classfile.hierarchy.ClassRepository;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.util.CollectionSnapshotEnumeration;
import com.zelix.klassmaster.util.ZKMUtils;

import java.util.Enumeration;
import java.util.List;
import java.util.Map;
import java.util.Set;

public abstract class ModuleExclusionTracker extends ExclusionHandlerBase {
    public Set includedModules = ZKMUtils.createHashSet();
    public Set excludedModules = ZKMUtils.createHashSet();
    public Map modulesByName = ZKMUtils.createHashMap();

    public ModuleExclusionTracker(ClassRepository classRepository1, List list1, List list2,
            ScriptEnvironment scriptEnvironment1) {
        super(classRepository1, list1, list2, scriptEnvironment1);
    }

    public Enumeration getIncludedModules() {
        return new CollectionSnapshotEnumeration(this.includedModules);
    }

    public void collectModules() {
        Enumeration enumeration = this.classRepository.enumerateModuleInfoClasses();

        while (enumeration.hasMoreElements()) {
            ModuleInfoClass moduleInfoClass = (ModuleInfoClass) enumeration.nextElement();
            this.includedModules.add(moduleInfoClass);
            this.modulesByName.put(moduleInfoClass.getModuleName(), moduleInfoClass);
        }
    }

    public final void excludeModule(ModuleInfoClass moduleInfoClass, String text) {
        if (this.includedModules.contains(moduleInfoClass)) {
            this.includedModules.remove(moduleInfoClass);
            this.excludedModules.add(moduleInfoClass);
            String text2 = "Excluding module \"" + moduleInfoClass.getModuleName() + "\" from name obfuscation because of \"" + text + "\"";
            if (super.scriptEnvironment.isVerbose() && super.logWriter != null) {
                super.logWriter.println("\t" + text2);
            }
        }
    }
}
