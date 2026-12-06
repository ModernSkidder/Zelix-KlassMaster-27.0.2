package com.zelix.klassmaster.changelog.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.NameValueHolder;

import java.io.IOException;

public class ASTModuleChange extends ChangeLogEntryNode implements NameValueHolder {
    public String moduleName;

    public ASTModuleChange() {
        super(4);
    }

    @Override
    public void applyToChangeLog(Object context) throws ZKMException, IOException {}

    @Override
    public void setNameValue(String text) {
        this.moduleName = text;
    }

    @Override
    public void beginEntry(Object context, Object context2) {}
}
