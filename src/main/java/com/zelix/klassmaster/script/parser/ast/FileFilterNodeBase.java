package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.archive.ArchivePathFilter;
import com.zelix.klassmaster.archive.ZKMFileUtils;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.FileFilterComponentSink;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;
import com.zelix.klassmaster.util.ZKMStringUtils;

import java.io.IOException;
import java.util.zip.ZipException;

public abstract class FileFilterNodeBase extends ZKMScriptSimpleNode implements ArchivePathFilter {
    public final boolean negated;
    public String fileNamePattern;
    public String patternText;
    public String directoryPattern;

    public FileFilterNodeBase(int value, boolean negated) {
        super(value);
        this.negated = negated;
    }

    public static int lastSeparatorIndex(String text) {
        int value = text.lastIndexOf(47);
        int value2 = text.lastIndexOf("!");
        return Math.max(value, value2);
    }

    public String normalizePath(String text) {
        String text2 = text.replace('\\', '/');
        boolean flag;
        if (ZKMFileUtils.FILE_SEPARATOR_CHAR != '\\') {
            text2 = text.replace(ZKMFileUtils.FILE_SEPARATOR_CHAR, '/');
            flag = ZKMFileUtils.caseSensitiveFileSystem;
        } else {
            flag = ZKMFileUtils.caseSensitiveFileSystem;
        }

        if (!flag) {
            text2 = text2.toUpperCase();
        }

        return text2;
    }

    @Override
    public boolean acceptsPath(Object context) {
        boolean flag;
        label21:
        {
            String text = (String) context;
            String text2 = this.normalizePath(text);
            int value = lastSeparatorIndex(text2);
            String text3 = text2.substring(value + 1);
            String text4 = text2.substring(0, value + 1);
            String text5 = this.directoryPattern;
            String text6 = text4;
            if (ZKMStringUtils.matchesWildcard(text6, text5)) {
                text5 = this.fileNamePattern;
                text6 = text3;
                if (ZKMStringUtils.matchesWildcard(text6, text5)) {
                    flag = true;
                    break label21;
                }
            }

            flag = false;
        }

        boolean flag2 = flag;
        return this.negated ? !flag2 : flag2;
    }

    @Override
    public String toFilterExpression() throws ZipException {
        return (this.negated ? "!" : "") + "\"" + this.patternText + "\"";
    }

    @Override
    public final void execute(Object fileFilterComponentSink, Object context) throws ZKMException, IOException {
        this.jjtGetNumChildren();
        ZKMScriptASTStringLiteral zkmScriptASTStringLiteral = (ZKMScriptASTStringLiteral) this.jjtGetChild(0);
        this.patternText = zkmScriptASTStringLiteral.getValue();
        String text = this.normalizePath(this.patternText);
        int value = lastSeparatorIndex(text);
        this.directoryPattern = text.substring(0, value + 1);
        this.directoryPattern = "*" + this.directoryPattern;
        this.fileNamePattern = text.substring(value + 1);
        ((FileFilterComponentSink) fileFilterComponentSink).addFileFilterComponent(this);
    }
}
