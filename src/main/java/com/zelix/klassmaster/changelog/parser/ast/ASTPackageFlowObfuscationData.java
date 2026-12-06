package com.zelix.klassmaster.changelog.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.IOException;

public class ASTPackageFlowObfuscationData extends FlowObfuscationDataNode {
    public String packageName;

    public ASTPackageFlowObfuscationData() {
        super(42);
    }

    @Override
    public void applyToChangeLog(Object context) throws ZKMException, IOException {
        if (super.className != null) {
            if (this.packageName == null) {
                this.packageName = "";
            }

            super.changeLog.addPackageFlowObfuscationData(this.packageName, super.className, super.values);
        }
    }

    public void setPackageName(String text) {
        this.packageName = text;
    }
}
