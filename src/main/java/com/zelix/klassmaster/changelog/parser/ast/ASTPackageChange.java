package com.zelix.klassmaster.changelog.parser.ast;

import com.zelix.klassmaster.changelog.AbstractChangeLog;
import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.IOException;

public class ASTPackageChange extends ChangeLogEntryNode {
    public String oldPackageName;
    public String newPackageName;
    public boolean packageNameNotChanged;

    public ASTPackageChange() {
        super(5);
    }

    public void setPackageNameNotChanged() {
        this.packageNameNotChanged = true;
    }

    @Override
    public void beginEntry(Object abstractChangeLog, Object context) {
        ((AbstractChangeLog) abstractChangeLog).incrementPackageCount();
    }

    public void setOldPackageName(String text) {
        this.oldPackageName = text;
    }

    @Override
    public void applyToChangeLog(Object context) throws ZKMException, IOException {
        if (this.newPackageName == null) {
            if (this.packageNameNotChanged) {
                this.newPackageName = this.oldPackageName;
            } else {
                this.newPackageName = "";
            }
        }

        super.changeLog.addPackageMapping(this.newPackageName, this.oldPackageName);
    }

    public void setNewPackageName(String text) {
        this.newPackageName = text;
    }
}
