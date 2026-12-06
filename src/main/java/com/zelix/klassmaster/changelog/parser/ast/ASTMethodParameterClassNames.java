package com.zelix.klassmaster.changelog.parser.ast;

import com.zelix.klassmaster.changelog.AbstractChangeLog;
import com.zelix.klassmaster.changelog.ClassNameNodeSetter;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.NameValueHolder;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ASTMethodParameterClassNames extends ChangeLogEntryNode implements ClassNameNodeSetter, NameValueHolder {
    public String moduleName;
    public List classNames = new ArrayList();

    public ASTMethodParameterClassNames() {
        super(3);
    }

    @Override
    public void beginEntry(Object context, Object context2) {}

    @Override
    public void acceptClassName(Object context) {
        this.classNames.add(context);
    }

    @Override
    public void applyToChangeLog(Object abstractChangeLog2) throws ZKMException, IOException {
        AbstractChangeLog abstractChangeLog = (AbstractChangeLog) abstractChangeLog2;
        AbstractChangeLog abstractChangeLog1;
        List list1;
        if (this.moduleName != null) {
            if (this.moduleName.length() > 0) {
                abstractChangeLog.addModuleMethodParameterChangeClasses(this.classNames, this.moduleName);
                return;
            }

            abstractChangeLog1 = abstractChangeLog;
            list1 = this.classNames;
        } else {
            abstractChangeLog1 = abstractChangeLog;
            list1 = this.classNames;
        }

        abstractChangeLog1.setMethodParameterChangeClasses(list1);
    }

    @Override
    public void setNameValue(String text) {
        this.moduleName = text;
    }
}
