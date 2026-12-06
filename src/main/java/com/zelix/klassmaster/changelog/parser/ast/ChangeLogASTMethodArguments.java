package com.zelix.klassmaster.changelog.parser.ast;

import com.zelix.klassmaster.changelog.AbstractChangeLog;
import com.zelix.klassmaster.changelog.TypeNameSetter;
import com.zelix.klassmaster.changelog.parser.ChangeLogNode;
import com.zelix.klassmaster.changelog.parser.ChangeLogSimpleNode;
import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ChangeLogASTMethodArguments extends ChangeLogSimpleNode implements TypeNameSetter {
    private static final String ARGUMENT_SEPARATOR = ", ";
    public List argumentTypes = new ArrayList();

    public ChangeLogASTMethodArguments() {
        super(30);
    }

    public String buildArgumentList() {
        StringBuilder stringBuilder = new StringBuilder();
        if (this.argumentTypes != null) {
            int count = this.argumentTypes.size();

            for (int i = 0; i < count; i++) {
                String text = (String) this.argumentTypes.get(i);
                stringBuilder.append(text);
                if (i < this.argumentTypes.size() - 1) {
                    stringBuilder.append(ARGUMENT_SEPARATOR);
                }
            }
        }

        return stringBuilder.toString();
    }

    @Override
    public void interpret(ChangeLogNode changeLogNode, int bd, int be, int index,
            AbstractChangeLog abstractChangeLog) throws ZKMException, IOException {
        int count = this.jjtGetNumChildren();

        for (int i = 0; i < count; i++) {
            ChangeLogNode changeLogNode1 = this;
            if (index > 0) {
                changeLogNode1 = this.jjtGetChild(i);
            }

            changeLogNode1.interpret(this, 30872, 34067, 41973, abstractChangeLog);
        }

        ChangeLogMethodSignatureNode changeLogMethodSignatureNode = (ChangeLogMethodSignatureNode) changeLogNode;
        changeLogMethodSignatureNode.setTypeName(this.buildArgumentList());
    }

    @Override
    public void setTypeName(Object context) {
        this.argumentTypes.add(context);
    }
}
