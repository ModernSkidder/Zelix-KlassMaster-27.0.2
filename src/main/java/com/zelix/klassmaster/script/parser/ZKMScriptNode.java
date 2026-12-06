package com.zelix.klassmaster.script.parser;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.parser.ast.SummarizingStatementNode;

import java.io.IOException;

public interface ZKMScriptNode {
    int jjtGetNumChildren();

    void jjtOpen();

    void jjtClose();

    ZKMScriptNode jjtGetChild(int value);

    void jjtAddChild(ZKMScriptNode zkmScriptNode, int value);

    ZKMScriptNode jjtGetParent();

    SummarizingStatementNode getSummarizingStatement();

    void jjtSetParent(ZKMScriptNode zkmScriptNode);

    void execute(Object context, Object context2) throws ZKMException, IOException;
}
