package com.zelix.klassmaster.changelog.parser.ast;

import com.zelix.klassmaster.changelog.AbstractChangeLog;
import com.zelix.klassmaster.changelog.parser.ChangeLogNode;
import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.IOException;

public class ChangeLogASTMemberModifier extends ChangeLogValueNode {
    public ChangeLogASTMemberModifier() {
        super(25);
    }

    @Override
    public void interpret(ChangeLogNode changeLogNode, int index, int bc, int index2,
            AbstractChangeLog abstractChangeLog) throws ZKMException, IOException {
        ChangeLogModifierNode changeLogModifierNode = (ChangeLogModifierNode) this.parent;
        if (this.value.equals("public")) {
            changeLogModifierNode.addPublicModifier();
        } else {
            ChangeLogASTMemberModifier changeLogASTMemberModifier1 = this;
            if (index2 >= 0) {
                if (this.value.equals("protected")) {
                    changeLogModifierNode.addProtectedModifier();
                    return;
                }

                changeLogASTMemberModifier1 = this;
            }

            String text = changeLogASTMemberModifier1.value;
            String text2 = "private";
            if (index >= 0) {
                if (changeLogASTMemberModifier1.value.equals("private")) {
                    changeLogModifierNode.addPrivateModifier();
                    return;
                }

                text = this.value;
                text2 = "static";
            }

            if (text.equals(text2)) {
                changeLogModifierNode.addStaticModifier();
            }
        }
    }
}
