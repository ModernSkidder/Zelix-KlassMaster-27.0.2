package com.zelix.klassmaster.changelog.parser.ast;

import com.zelix.klassmaster.changelog.AbstractChangeLog;
import com.zelix.klassmaster.changelog.ChangeLogNameHolder;
import com.zelix.klassmaster.changelog.parser.ChangeLogNode;
import com.zelix.klassmaster.changelog.parser.ChangeLogSimpleNode;
import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.IOException;

public class ChangeLogASTNewMethodName extends ChangeLogSimpleNode implements ChangeLogNameHolder {
    public String newMethodName;

    public ChangeLogASTNewMethodName() {
        super(18);
    }

    @Override
    public void setParsedName(Object context) {
        this.newMethodName = (String) context;
    }

    @Override
    public void interpret(ChangeLogNode changeLogNode, int value, int value2, int bc,
            AbstractChangeLog abstractChangeLog) throws ZKMException, IOException {
        long bh = (long) value << 32 | (long) value2 << 48 >>> 32 | (long) bc << 48 >>> 48;
        long bi = ((long) value << 32 | (long) value2 << 48 >>> 32 | (long) bc << 48 >>> 48) ^ 0L;
        int be = (int) ((bh ^ 0L) >>> 32);
        int bf = (int) (bi << 32 >>> 48);
        int bg = (int) (bi << 48 >>> 48);
        this.jjtGetChild(0).interpret(this, be, bf, bg, abstractChangeLog);
        ChangeLogASTMethodNameChange changeLogASTMethodNameChange = (ChangeLogASTMethodNameChange) changeLogNode;
        String newMethodName2 = this.newMethodName;
        changeLogASTMethodNameChange.setNewMethodName(newMethodName2);
    }
}
