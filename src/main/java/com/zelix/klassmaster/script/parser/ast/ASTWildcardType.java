package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.TypeTextHolder;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;

import java.io.IOException;

public class ASTWildcardType extends ZKMScriptSimpleNode {
    public ASTWildcardType() {
        super(221);
    }

    @Override
    public void execute(Object typeTextHolder, Object context) throws ZKMException, IOException {
        ((TypeTextHolder) typeTextHolder).setTypeText("*");
    }
}
