package com.zelix.klassmaster.changelog.parser.ast;

import com.zelix.klassmaster.changelog.AbstractChangeLog;
import com.zelix.klassmaster.changelog.ChangeLogNameHolder;
import com.zelix.klassmaster.changelog.parser.ChangeLogNode;
import com.zelix.klassmaster.changelog.parser.ChangeLogSimpleNode;
import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.IOException;

public class ChangeLogASTOldFieldName extends ChangeLogSimpleNode implements ChangeLogNameHolder {
    public String oldFieldName;

    public ChangeLogASTOldFieldName() {
        super(15);
    }

    @Override
    public void setParsedName(Object context) {
        this.oldFieldName = (String) context;
    }

    @Override
    public void interpret(ChangeLogNode changeLogNode, int value, int value2, int bc,
            AbstractChangeLog abstractChangeLog) throws ZKMException, IOException {
        long bg = ((long) value << 32 | (long) value2 << 48 >>> 32 | (long) bc << 48 >>> 48) ^ 0L;
        int bd = (int) ((((long) value << 32 | (long) value2 << 48 >>> 32 | (long) bc << 48 >>> 48) ^ 0L) >>> 32);
        int be = (int) ((((long) value << 32 | (long) value2 << 48 >>> 32 | (long) bc << 48 >>> 48) ^ 0L) << 32 >>> 48);
        int bf = (int) (bg << 48 >>> 48);
        this.jjtGetChild(0).interpret(this, bd, be, bf, abstractChangeLog);
        ((ChangeLogASTFieldNameChange) changeLogNode).setOldFieldName(this.oldFieldName);
    }
}
