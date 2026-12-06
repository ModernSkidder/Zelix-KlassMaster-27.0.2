package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.TypeTextHolder;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;

import java.io.IOException;

public class ASTParameterPlaceHolder extends ZKMScriptSimpleNode {
    public ASTParameterPlaceHolder() {
        super(216);
    }

    @Override
    public void execute(Object typeTextHolder, Object context) throws ZKMException, IOException {
        ((TypeTextHolder) typeTextHolder).setTypeText("?");
    }
}
