package com.zelix.klassmaster.proguard.config.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.proguard.config.parser.ProGuardConfigSimpleNode;

import java.io.IOException;

public abstract class ProGuardConfigOptionBase extends ProGuardConfigSimpleNode {
    public int lineNumber;

    public ProGuardConfigOptionBase(int value) {
        super(value);
    }

    public int getLineNumber() {
        return this.lineNumber;
    }

    public void setLineNumber(int lineNumber) {
        this.lineNumber = lineNumber;
    }

    public ProGuardConfigOptionBase getPreviousOption() {
        return ((ASTProGuardConfigRoot) this.jjtGetParent()).getPreviousOption();
    }

    public abstract String getOptionName();

    @Override
    public abstract void translate(Object context, Object context2) throws ZKMException, IOException;

    public abstract void translateOption(Object context) throws ZKMException, IOException;
}
