package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.config.HiddenOptionFlags;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.exceptions.ZKMProcessingException;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.ZKMScriptTokenMgrError;
import com.zelix.klassmaster.script.parser.ZKMScriptParseException;
import com.zelix.klassmaster.script.parser.ZKMScriptParser;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;
import com.zelix.klassmaster.util.ZKMStringUtils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.util.List;

public class ASTTrimExcludeStatement extends ParameterListStatement {
    public ASTTrimExcludeStatement() {
        super(29);
    }

    public static ParameterListStatement parseDefaultTrimExclude(String text,
            ScriptEnvironment scriptEnvironment1) throws ZKMException, IOException {
        BufferedReader bufferedReader = new BufferedReader(new StringReader(text));

        try {
            ZKMScriptParser zkmScriptParser = new ZKMScriptParser(bufferedReader);
            ZKMScriptSimpleNode zkmScriptSimpleNode = zkmScriptParser.DefaultTrimExcludeInput();
            zkmScriptSimpleNode.execute(null, scriptEnvironment1);
            return ((ASTDefaultTrimExcludeInput) zkmScriptSimpleNode).getParameterListStatement();
        } catch (ZKMScriptParseException zkmScriptParseException) {
            throw new ZKMProcessingException(zkmScriptParseException.toString());
        } catch (ZKMScriptTokenMgrError zkmScriptTokenMgrError) {
            throw new ZKMProcessingException(zkmScriptTokenMgrError.toString());
        }
    }

    public static String formatTrimExcludeStatement(List list1, int value) {
        int count = list1.size();
        if (count > 0) {
            String text = ZKMStringUtils.pad("", 76, value, 32);
            StringBuffer stringBuffer = new StringBuffer(100);
            stringBuffer.append(HiddenOptionFlags.LINE_SEPARATOR + ZKMStringUtils.pad("trimExclude", 76, value, 32));

            for (int i = 0; i < count; i++) {
                String text2 = (String) list1.get(i);
                if (i > 0) {
                    stringBuffer.append(text);
                }

                stringBuffer.append(text2);
                if (i < count - 1) {
                    stringBuffer.append(" and" + HiddenOptionFlags.LINE_SEPARATOR);
                } else {
                    stringBuffer.append(";" + HiddenOptionFlags.LINE_SEPARATOR);
                }
            }

            return stringBuffer.toString();
        }
        return null;
    }

    @Override
    public void executeStatement(Object scriptEnvironment, Object integer, Object integer2,
            Object integer3) throws ZKMException, IOException {
        int value = (Integer) integer;
        int value2 = (Integer) integer3;
        int bc = (Integer) integer2;
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        scriptEnvironment1.addTrimExcludeStatement(this);
        this.printMessageSummary(scriptEnvironment1, value, bc, value2, "while executing");
    }

    @Override
    public String getStatementName() {
        return "trimExclude";
    }

    @Override
    public void printStartMessage(Object scriptEnvironment) {
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        String message = ZKMScriptSimpleNode.getTimestampPrefix() + " Setting trim exclusions...";
        scriptEnvironment1.getLogWriter().println(message);
        System.out.println(message);
    }
}
