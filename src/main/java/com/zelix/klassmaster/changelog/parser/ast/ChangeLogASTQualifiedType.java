package com.zelix.klassmaster.changelog.parser.ast;

import com.zelix.klassmaster.changelog.AbstractChangeLog;
import com.zelix.klassmaster.changelog.TypeNameSetter;
import com.zelix.klassmaster.changelog.parser.ChangeLogNode;
import com.zelix.klassmaster.changelog.parser.ChangeLogSimpleNode;
import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.IOException;
import java.util.Vector;

public class ChangeLogASTQualifiedType extends ChangeLogSimpleNode {
    private static final String ARRAY_SUFFIX = "[]";
    public int arrayDimensions;
    public Vector nameParts = new Vector();

    public ChangeLogASTQualifiedType() {
        super(31);
    }

    @Override
    public void interpret(ChangeLogNode changeLogNode, int bd, int index, int be,
            AbstractChangeLog abstractChangeLog) throws ZKMException, IOException {
        int count = this.jjtGetNumChildren();

        for (int i = 0; i < count; i++) {
            ChangeLogNode changeLogNode1 = this;
            if (index >= 0) {
                changeLogNode1 = this.jjtGetChild(i);
            }

            changeLogNode1.interpret(this, 30872, 34067, 41973, abstractChangeLog);
        }

        TypeNameSetter typeNameSetter = (TypeNameSetter) changeLogNode;
        typeNameSetter.setTypeName(this.buildTypeName());
    }

    public String buildTypeName() {
        StringBuilder stringBuilder = new StringBuilder();
        int count = this.nameParts.size();
        if (count != 0) {
            for (int i = 0; i < count; i++) {
                String text = (String) this.nameParts.elementAt(i);
                stringBuilder.append(text);
                if (i < this.nameParts.size() - 1) {
                    stringBuilder.append(".");
                }
            }
        }

        for (int i = 0; i < this.arrayDimensions; i++) {
            stringBuilder.append(ARRAY_SUFFIX);
        }

        return stringBuilder.toString();
    }

    public void addNamePart(String text) {
        this.nameParts.addElement(text);
    }

    public void incrementArrayDimensions() {
        this.arrayDimensions++;
    }
}
