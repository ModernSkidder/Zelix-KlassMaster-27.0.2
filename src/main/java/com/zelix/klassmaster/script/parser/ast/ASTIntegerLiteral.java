package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.IOException;

public class ASTIntegerLiteral extends ScriptValueNode {
    public ASTIntegerLiteral() {
        super(219);
    }

    @Override
    public void execute(Object context, Object context2) throws ZKMException, IOException {}
}
