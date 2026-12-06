package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.obfuscator.exclude.QualifiedNameMatcher;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;
import com.zelix.klassmaster.util.ZKMStringUtils;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ASTPackageName extends ZKMScriptSimpleNode implements QualifiedNameMatcher {
    private final String subpackageWildcardSuffix = "/*";
    public String dottedName;
    public ArrayList nameComponents = new ArrayList();
    private String internalName;

    public ASTPackageName() {
        super(191);
    }

    @Override
    public void execute(Object context, Object context2) throws ZKMException, IOException {
        int count = this.jjtGetNumChildren();
        StringBuilder stringBuilder = new StringBuilder();
        StringBuilder stringBuilder1 = new StringBuilder();

        for (int i = 0; i < count; i++) {
            String value = ((ScriptValueNode) this.jjtGetChild(i)).getValue();
            this.nameComponents.add(value);
            stringBuilder.append(value);
            stringBuilder.append(".");
            stringBuilder1.append(value);
            if (i < count - 1) {
                stringBuilder1.append("/");
            }
        }

        this.dottedName = stringBuilder.toString();
        this.internalName = stringBuilder1.toString();
    }

    public boolean isLiteralName() {
        return this.dottedName.indexOf("*") == -1;
    }

    @Override
    public String getSpecText() {
        return this.dottedName;
    }

    @Override
    public boolean matchesName(String text) {
        boolean flag = ZKMStringUtils.matchesWildcard(text, this.internalName);
        if (!flag && ((ASTComplexPackageSpecifier) super.parent).hasDotSuffix()) {
            String text2 = this.internalName + "/*";
            flag = ZKMStringUtils.matchesWildcard(text, text2);
        }

        return flag;
    }

    public List getNameComponents() {
        return ZKMUtils.copyArrayList(this.nameComponents);
    }
}
