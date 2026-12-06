package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;

public class ASTGroupingsStatement extends ParameterListStatement {
    public ASTGroupingsStatement() {
        super(41);
    }

    @Override
    public void executeStatement(Object scriptEnvironment, Object integer, Object integer2,
            Object integer3) throws ZKMException, IOException {
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        int value = (Integer) integer;
        int bc = (Integer) integer3;
        int value2 = (Integer) integer2;
        scriptEnvironment1.addGroupingsStatement(this);
        this.printMessageSummary(scriptEnvironment1, value, value2, bc, "while executing");
    }

    @Override
    public void printStartMessage(Object scriptEnvironment) {
        PrintWriter printWriter = ((ScriptEnvironment) scriptEnvironment).getLogWriter();
        String message = ZKMScriptSimpleNode.getTimestampPrefix() + " Setting groupings...";
        printWriter.println(message);
        System.out.println(message);
    }

    public ArrayList getGroupings() {
        ArrayList arrayList = new ArrayList();
        if (super.parameters != null) {
            int index = 0;
            int index2 = 0;

            for (List list1 = super.parameters; index2 < list1.size(); list1 = super.parameters) {
                ASTGrouping grouping = (ASTGrouping) super.parameters.get(index);
                ArrayList arrayList1 = new ArrayList();
                Enumeration enumeration = grouping.getFilterParameters();

                while (enumeration.hasMoreElements()) {
                    ASTRenameFilterParameter renameFilterParameter = (ASTRenameFilterParameter) enumeration.nextElement();
                    arrayList1.add(renameFilterParameter);
                }

                arrayList.add(arrayList1);
                index2 = ++index;
            }
        }

        return arrayList;
    }

    @Override
    public String getStatementName() {
        return "groupings";
    }
}
