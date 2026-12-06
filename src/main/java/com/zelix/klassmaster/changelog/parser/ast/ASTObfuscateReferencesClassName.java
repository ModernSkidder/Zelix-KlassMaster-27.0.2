package com.zelix.klassmaster.changelog.parser.ast;

import com.zelix.klassmaster.changelog.AbstractChangeLog;
import com.zelix.klassmaster.changelog.ClassNameNodeSetter;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.NameValueHolder;

import java.io.IOException;

public class ASTObfuscateReferencesClassName extends ChangeLogEntryNode implements ClassNameNodeSetter, NameValueHolder {
    public String moduleName;
    public String className;

    public ASTObfuscateReferencesClassName() {
        super(2);
    }

    @Override
    public void applyToChangeLog(Object abstractChangeLog2) throws ZKMException, IOException {
        AbstractChangeLog abstractChangeLog = (AbstractChangeLog) abstractChangeLog2;
        AbstractChangeLog abstractChangeLog1;
        String referenceObfuscationClass;
        if (this.moduleName != null) {
            if (this.moduleName.length() > 0) {
                abstractChangeLog.addModuleReferenceObfuscationClass(this.className, this.moduleName);
                return;
            }

            abstractChangeLog1 = abstractChangeLog;
            referenceObfuscationClass = this.className;
        } else {
            abstractChangeLog1 = abstractChangeLog;
            referenceObfuscationClass = this.className;
        }

        abstractChangeLog1.setReferenceObfuscationClass(referenceObfuscationClass);
    }

    @Override
    public void acceptClassName(Object context) {
        this.className = (String) context;
    }

    @Override
    public void setNameValue(String text) {
        this.moduleName = text;
    }

    @Override
    public void beginEntry(Object context, Object context2) {}
}
