package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.archive.ArchivePathFilter;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.FileFilterComponentSink;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;

import java.io.IOException;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.zip.ZipException;

public class ASTFileFilter extends ZKMScriptSimpleNode implements ArchivePathFilter, FileFilterComponentSink {
    public LinkedList orClauses = new LinkedList();

    public ASTFileFilter() {
        super(7);
    }

    @Override
    public boolean acceptsPath(Object context) {
        String text = (String) context;
        boolean flag = false;
        Iterator iterator = this.orClauses.iterator();

        label21:
        while (iterator.hasNext()) {
            Iterator iterator1 = ((List) iterator.next()).iterator();

            while (iterator1.hasNext()) {
                if (!((FileFilterNodeBase) iterator1.next()).acceptsPath(text)) {
                    continue label21;
                }
            }

            flag = true;
            break;
        }

        return flag;
    }

    @Override
    public void execute(Object context, Object scriptEnvironment) throws ZKMException, IOException {
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        int count = this.jjtGetNumChildren();

        for (int i = 0; i < count; i++) {
            this.jjtGetChild(i).execute(this, scriptEnvironment1);
        }
    }

    @Override
    public void addFileFilterComponent(Object context) {
        LinkedList linkedList = new LinkedList();
        linkedList.add(context);
        this.orClauses.add(linkedList);
    }

    public void addAndTerm(Object context) {
        ((List) this.orClauses.getLast()).add(context);
    }

    @Override
    public String toFilterExpression() throws ZipException {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("{");
        boolean flag = true;
        Iterator iterator = this.orClauses.iterator();

        while (iterator.hasNext()) {
            List list1 = (List) iterator.next();
            if (!flag) {
                stringBuilder.append(" || ");
            } else {
                flag = false;
            }

            boolean flag2 = true;
            Iterator iterator1 = list1.iterator();

            while (iterator1.hasNext()) {
                FileFilterNodeBase fileFilterNodeBase = (FileFilterNodeBase) iterator1.next();
                if (!flag2) {
                    stringBuilder.append(" && ");
                } else {
                    flag2 = false;
                }

                stringBuilder.append(fileFilterNodeBase.toFilterExpression());
            }
        }

        stringBuilder.append("}");
        return stringBuilder.toString();
    }

    public void addOrTerm(FileFilterNodeBase fileFilterNodeBase) {
        this.addFileFilterComponent(fileFilterNodeBase);
    }
}
