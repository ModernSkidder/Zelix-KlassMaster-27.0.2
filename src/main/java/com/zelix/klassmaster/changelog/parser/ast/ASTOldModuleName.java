package com.zelix.klassmaster.changelog.parser.ast;

import com.zelix.klassmaster.script.NameValueHolder;

public class ASTOldModuleName extends ChangeLogNameNode {
    public ASTOldModuleName() {
        super(8);
    }

    @Override
    public void passNameToParent(Object nameValueHolder) {
        ((NameValueHolder) nameValueHolder).setNameValue(super.name);
    }
}
