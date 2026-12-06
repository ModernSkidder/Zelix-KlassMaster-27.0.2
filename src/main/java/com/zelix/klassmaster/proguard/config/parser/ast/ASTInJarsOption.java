package com.zelix.klassmaster.proguard.config.parser.ast;

import com.zelix.klassmaster.archive.ZKMFileUtils;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.proguard.ProGuardConfigTranslator;
import com.zelix.klassmaster.util.ObservableHolder;

import java.io.IOException;
import java.util.Set;

public class ASTInJarsOption extends ProGuardOptionNode {
    public ASTInJarsOption() {
        super(3);
    }

    public static String getFileExtension(String text) {
        int n = text.lastIndexOf(".");
        if (n > -1 && n < text.length() - 1) {
            return text.substring(n + 1);
        }
        return "";
    }

    public static String buildFileFilterExpression(Set set,
            ObservableHolder observableHolder) throws ZKMException, IOException {
        StringBuilder stringBuilder = new StringBuilder();
        int n = set.size();
        int index = 0;
        boolean flag = false;
        String fileExtension = null;
        stringBuilder.append('{');
        for (String text : (java.lang.Iterable<String>) (Object) (set)) {
            int value;
            StringBuilder stringBuilder2;
            boolean flag2;
            String text2;
            block6:
            {
                String text3;
                StringBuilder stringBuilder3;
                block12:
                {
                    block9:
                    {
                        block7:
                        {
                            String text4;
                            StringBuilder stringBuilder4;
                            block11:
                            {
                                block10:
                                {
                                    block8:
                                    {
                                        text2 = text.trim();
                                        flag2 = false;
                                        if (text2.startsWith("!")) {
                                            flag2 = true;
                                            text2 = text2.substring(1);
                                        }
                                        if (text2.startsWith("**")) {
                                            text2 = text2.substring(1);
                                        }
                                        if (index <= 0) break block6;
                                        if (!flag) break block7;
                                        if (!flag2) break block8;
                                        if (index == n - 1) break block9;
                                        break block10;
                                    }
                                    stringBuilder4 = stringBuilder;
                                    text4 = " && ";
                                    break block11;
                                }
                                stringBuilder4 = stringBuilder;
                                text4 = " && ";
                            }
                            stringBuilder4.append(text4);
                            if (!ASTInJarsOption.getFileExtension(text2).equals(fileExtension)) {
                                observableHolder.setValue("File filters in ProGuard '-injars' command may be too complicated for translation : '" + text + "' preceded by negated filter with '" + fileExtension + "' suffix.");
                            }
                            break block6;
                        }
                        stringBuilder3 = stringBuilder;
                        text3 = " || ";
                        break block12;
                    }
                    stringBuilder3 = stringBuilder;
                    text3 = " || ";
                }
                stringBuilder3.append(text3);
            }
            if (flag2) {
                stringBuilder.append("!");
                flag = true;
                fileExtension = ASTInJarsOption.getFileExtension(text2);
                stringBuilder2 = stringBuilder;
                value = 34;
            } else {
                flag = false;
                fileExtension = null;
                stringBuilder2 = stringBuilder;
                value = 34;
            }
            stringBuilder2.append((char) value);
            stringBuilder.append(text2);
            stringBuilder.append('\"');
            ++index;
        }
        stringBuilder.append('}');
        return stringBuilder.toString();
    }

    @Override
    public String getOptionName() {
        return "-injars";
    }

    @Override
    public void translateOption(Object proGuardConfigTranslator2) throws ZKMException, IOException {
        ProGuardConfigTranslator proGuardConfigTranslator = (ProGuardConfigTranslator) proGuardConfigTranslator2;
        this.jjtGetNumChildren();
        ASTTildeClause tildeClause = (ASTTildeClause) this.jjtGetChild(0);
        Set set = tildeClause.getPaths();
        int n = set.size();
        int index = 0;
        for (String text : (java.lang.Iterable<String>) (Object) (set)) {
            char c;
            if (!ZKMFileUtils.looksLikeArchiveName(text) && (c = text.charAt(text.length() - 1)) != '*') {
                text = text + (c == ZKMFileUtils.FILE_SEPARATOR_CHAR || c == '/' || c == '\\' ? "" : Character.valueOf(ZKMFileUtils.FILE_SEPARATOR_CHAR)) + "*";
            }
            if (index == n - 1 && tildeClause.hasFileFilters()) {
                ObservableHolder observableHolder = new ObservableHolder();
                String text2 = ASTInJarsOption.buildFileFilterExpression(tildeClause.getFileFilters(), observableHolder);
                proGuardConfigTranslator.addOpenArchive(text, text2);
                if (!observableHolder.isValueNull()) {
                    proGuardConfigTranslator.logWarning((String) observableHolder.getValue());
                }
            } else {
                proGuardConfigTranslator.addOpenArchive(text, "");
            }
            ++index;
        }
        if (tildeClause.hasArchiveFilters()) {
            proGuardConfigTranslator.logWarning("Archive level filters not supported in ProGuard '" + this.getOptionName() + "' command : '" + tildeClause.buildArchiveFilterText() + "' ignored in '" + tildeClause.buildClassPathText() + "'");
        }
    }
}
