package com.zelix.klassmaster.changelog.parser.ast;

import com.zelix.klassmaster.changelog.*;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.util.ListMultimap;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.IOException;
import java.util.Map;

public class ASTClassChange extends ChangeLogEntryNode implements ClassNameNodeSetter {
    static {
        try {
            staticInit();
        } catch (Exception exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    public ListMultimap methodChanges;
    public int childCount;
    public String oldClassName;
    public String newClassName;
    public String sourceName;
    public ListMultimap fieldChanges;
    private Map lineNumberChanges;

    public ASTClassChange() {
        super(7);
    }

    private static void staticInit() {}

    public void setSourceName(String text) {
        this.sourceName = text;
    }

    public void addFieldChange(Object context, String text, String text2, Integer integer) {
        if (this.fieldChanges == null) {
            int primeCapacity = ZKMUtils.getPrimeCapacity(this.childCount);
            this.fieldChanges = new ListMultimap(primeCapacity);
        }

        this.fieldChanges.addValue(new ChangeLogClassKey(text, text2, integer), context);
    }

    @Override
    public void beginEntry(Object abstractChangeLog2, Object integer) {
        AbstractChangeLog abstractChangeLog = (AbstractChangeLog) abstractChangeLog2;
        this.childCount = (Integer) integer;
        abstractChangeLog.incrementClassCount();
    }

    @Override
    public void acceptClassName(Object context) {
        this.oldClassName = (String) context;
    }

    public void addLineNumberChange(Integer integer, Integer integer1) {
        if (this.lineNumberChanges == null) {
            this.lineNumberChanges = ZKMUtils.createHashMap(ZKMUtils.getPrimeCapacity(this.childCount));
        }

        this.lineNumberChanges.put(integer, integer1);
    }

    @Override
    public void applyToChangeLog(Object abstractChangeLog2) throws ZKMException, IOException {
        AbstractChangeLog abstractChangeLog = (AbstractChangeLog) abstractChangeLog2;
        AbstractChangeLog abstractChangeLog1;
        String text;
        if (this.newClassName == null) {
            this.newClassName = this.oldClassName;
            abstractChangeLog1 = abstractChangeLog;
            text = this.newClassName;
        } else {
            abstractChangeLog1 = abstractChangeLog;
            text = this.newClassName;
        }

        abstractChangeLog1.addClassMapping(text, this.oldClassName);
        if (this.sourceName != null) {
            abstractChangeLog.addSourceNameMapping(this.oldClassName, this.sourceName);
        }

        if (this.fieldChanges != null) {
            abstractChangeLog.addFieldMappings(this.oldClassName, this.fieldChanges);
        }

        if (this.methodChanges != null) {
            ListMultimap listMultimap = this.methodChanges;
            String text2 = this.oldClassName;
            abstractChangeLog.addMethodMappings(text2, listMultimap);
        }

        if (this.lineNumberChanges != null) {
            abstractChangeLog.addLineNumberMappings(this.oldClassName, this.lineNumberChanges);
        }
    }

    public void addMethodChange(String text, String text2, String text3, Integer integer, String text4, String text5,
            boolean flag, String text6, String text7, Boolean boolean1) {
        String text8 = text2;
        String text9 = text5;
        if (this.methodChanges == null) {
            this.methodChanges = new ListMultimap(Math.min(40, this.childCount));
        }

        if (text8 == null) {
            text8 = "";
        }

        if (text9 == null) {
            text9 = "";
        }

        boolean flag2 = text6 != null && text6.length() > 0 || flag;
        this.methodChanges
                .addValue(new ChangeLogMemberKey(text, text8, text3, integer), new NewNameMapping(text4, text9, flag, text6, text7, flag2, boolean1));
    }

    public void setNewClassName(String text) {
        this.newClassName = text;
    }
}
