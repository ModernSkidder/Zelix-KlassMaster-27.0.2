package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.parser.ZKMScriptNode;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public abstract class LiteralParamStatementNode extends SummarizingStatementNode {
    public Map namedValues = ZKMUtils.createHashMap();
    public List literalValues = new ArrayList();

    public LiteralParamStatementNode() {
        super(57);
    }

    @Override
    public final void execute(Object context, Object scriptEnvironment) throws ZKMException, IOException {
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        int count = this.jjtGetNumChildren();
        int messageCount = scriptEnvironment1.getMessageCount();
        int warningCount = scriptEnvironment1.getWarningCount();
        int errorCount = scriptEnvironment1.getErrorCount();

        for (int i = 0; i < count; i++) {
            ZKMScriptNode zkmScriptNode = this.jjtGetChild(i);
            if (zkmScriptNode instanceof ZKMScriptASTStringLiteral) {
                ZKMScriptASTStringLiteral zkmScriptASTStringLiteral = (ZKMScriptASTStringLiteral) zkmScriptNode;
                String value = zkmScriptASTStringLiteral.getValue();
                if (this.literalValues.contains(value)) {
                    scriptEnvironment1.logWarning(
                            "\""
                                    + value
                                    + "\" appears more than once in \""
                                    + this.getStatementName()
                                    + "\" statement at line "
                                    + this.getStatementLine()
                                    + ". First occurrence will be used."
                    );
                } else {
                    this.literalValues.add(value);
                }
            } else if (zkmScriptNode instanceof SingleValueParameterNode) {
                SingleValueParameterNode singleValueParameterNode1 = (SingleValueParameterNode) zkmScriptNode;
                ZKMScriptNode zkmScriptNode1 = singleValueParameterNode1.jjtGetChild(0);
                zkmScriptNode1.execute(this, scriptEnvironment1);
                SingleValueParameterNode singleValueParameterNode = (SingleValueParameterNode) zkmScriptNode1;
                String text = ((java.lang.String) (this.namedValues.put(singleValueParameterNode.getParameterName(), singleValueParameterNode.getValue(0))));
                if (text != null) {
                    scriptEnvironment1.logWarning(
                            "\""
                                    + singleValueParameterNode.getParameterName()
                                    + "\" appears more than once in \""
                                    + this.getStatementName()
                                    + "\" statement at line "
                                    + this.getStatementLine()
                                    + ".  First occurrence will be used."
                    );
                    this.namedValues.put(singleValueParameterNode.getParameterName(), text);
                }
            } else {
                scriptEnvironment1.logFatalError(
                        this.getClass().getName() + " had " + zkmScriptNode.getClass().getName() + " as child " + i + " at line " + this.getStatementLine() + "."
                );
            }
        }

        Integer integer1 = errorCount;
        Integer integer = warningCount;
        this.executeStatement(scriptEnvironment1, messageCount, integer, integer1);
    }
}
