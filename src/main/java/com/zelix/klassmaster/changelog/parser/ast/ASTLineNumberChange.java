package com.zelix.klassmaster.changelog.parser.ast;

import com.zelix.klassmaster.changelog.AbstractChangeLog;
import com.zelix.klassmaster.changelog.parser.ChangeLogNode;
import com.zelix.klassmaster.changelog.parser.ChangeLogSimpleNode;
import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.IOException;
import java.util.ArrayList;

public class ASTLineNumberChange extends ChangeLogSimpleNode {
    public ArrayList oldLineNumbers;
    public Integer newLineNumber;
    public AbstractChangeLog changeLog;

    public ASTLineNumberChange() {
        super(35);
    }

    @Override
    public void interpret(ChangeLogNode changeLogNode, int index, int be, int bf,
            AbstractChangeLog abstractChangeLog) throws ZKMException, IOException {
        this.changeLog = abstractChangeLog;
        int count = this.jjtGetNumChildren();
        this.oldLineNumbers = new ArrayList(count - 1);
        int bc = 0;

        while (bc < count) {
            this.jjtGetChild(bc).interpret(this, 30872, 34067, 41973, abstractChangeLog);
            if (index >= 0) {
                bc++;
            }
        }

        if (abstractChangeLog.acceptsLineNumberChanges()) {
            ASTClassChange classChange = (ASTClassChange) changeLogNode;

            for (int i = 0; i < this.oldLineNumbers.size(); i++) {
                classChange.addLineNumberChange((Integer) this.oldLineNumbers.get(i), this.newLineNumber);
            }
        }
    }

    public void addOldLineNumber(String number) {
        this.oldLineNumbers.add(this.changeLog.getCachedInteger(Integer.parseInt(number)));
    }

    public void setNewLineNumber(String number) {
        this.newLineNumber = this.changeLog.getCachedInteger(Integer.parseInt(number));
    }
}
