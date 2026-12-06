package com.zelix.klassmaster.changelog.parser.ast;

import com.zelix.klassmaster.changelog.AbstractChangeLog;
import com.zelix.klassmaster.changelog.ChangeLogNameHolder;
import com.zelix.klassmaster.changelog.parser.ChangeLogNode;
import com.zelix.klassmaster.changelog.parser.ChangeLogSimpleNode;
import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.IOException;

public class ASTSourceName extends ChangeLogSimpleNode implements ChangeLogNameHolder {
    public String sourceName;

    public ASTSourceName() {
        super(13);
    }

    @Override
    public final void interpret(ChangeLogNode changeLogNode, int value, int value2, int bc,
            AbstractChangeLog abstractChangeLog) throws ZKMException, IOException {
        long bg = ((long) value << 32 | (long) value2 << 48 >>> 32 | (long) bc << 48 >>> 48) ^ 0L;
        int bd = (int) ((((long) value << 32 | (long) value2 << 48 >>> 32 | (long) bc << 48 >>> 48) ^ 0L) >>> 32);
        int be = (int) ((((long) value << 32 | (long) value2 << 48 >>> 32 | (long) bc << 48 >>> 48) ^ 0L) << 32 >>> 48);
        int bf = (int) (bg << 48 >>> 48);
        ChangeLogSimpleNode changeLogSimpleNode = (ChangeLogSimpleNode) this.jjtGetChild(0);
        changeLogSimpleNode.interpret(this, bd, be, bf, abstractChangeLog);
        if (bc > 0) {
            if (changeLogSimpleNode instanceof ChangeLogValueNode) {
                this.sourceName = ((ChangeLogValueNode) changeLogSimpleNode).getValue();
            }

            this.applyToClassChange((ASTClassChange) changeLogNode);
        }
    }

    @Override
    public void setParsedName(Object context) {
        this.sourceName = (String) context;
    }

    public void applyToClassChange(ASTClassChange classChange) {
        classChange.setSourceName(this.sourceName);
    }
}
