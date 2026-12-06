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

public class ASTObfuscateReferencesIncludeStatement extends ContainedInStatementBase {
    public ASTObfuscateReferencesIncludeStatement() {
        super(31);
    }

    public static int getKeywordLength() {
        return "obfuscateReferencesInclude".length();
    }

    public static ParameterListStatement parseSingleInclude(String text,
            ScriptEnvironment scriptEnvironment1) throws ZKMException, IOException {
        BufferedReader bufferedReader = new BufferedReader(new StringReader(text));

        try {
            ZKMScriptParser zkmScriptParser = new ZKMScriptParser(bufferedReader);
            ZKMScriptSimpleNode zkmScriptSimpleNode = zkmScriptParser.SingleObfuscateReferencesIncludeInput();
            zkmScriptSimpleNode.execute(null, scriptEnvironment1);
            return ((ASTSingleObfuscateReferencesIncludeInput) zkmScriptSimpleNode).getParameterList();
        } catch (ZKMScriptParseException zkmScriptParseException) {
            throw new ZKMProcessingException(zkmScriptParseException.toString());
        } catch (ZKMScriptTokenMgrError zkmScriptTokenMgrError) {
            throw new ZKMProcessingException(zkmScriptTokenMgrError.toString());
        }
    }

    public static String formatIncludeStatement(List list1, int value) {
        int count = list1.size();
        if (count > 0) {
            String text = ZKMStringUtils.pad("", 76, value, 32);
            StringBuffer stringBuffer = new StringBuffer(100);
            stringBuffer.append(HiddenOptionFlags.LINE_SEPARATOR + ZKMStringUtils.pad("obfuscateReferencesInclude", 76, value, 32));

            for (int i = 0; i < count; i++) {
                Object context = list1.get(i);
                if (i > 0) {
                    stringBuffer.append(text);
                }

                stringBuffer.append(context.toString());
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
    public String getStatementName() {
        return "obfuscateReferencesInclude";
    }

    @Override
    public void executeStatement(Object scriptEnvironment, Object integer, Object integer2,
            Object integer3) throws ZKMException, IOException {
        int bc = (Integer) integer;
        int value = (Integer) integer2;
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        int value2 = (Integer) integer3;
        scriptEnvironment1.addObfuscateReferencesIncludeStatement(this);
        this.printMessageSummary(scriptEnvironment1, bc, value, value2, "while executing");
    }

    @Override
    public void printStartMessage(Object scriptEnvironment) {
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        String message = ZKMScriptSimpleNode.getTimestampPrefix() + " Setting obfuscate reference inclusions...";
        scriptEnvironment1.getLogWriter().println(message);
        System.out.println(message);
    }
}
