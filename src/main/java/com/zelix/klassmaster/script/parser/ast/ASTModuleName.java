package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.obfuscator.exclude.QualifiedNameMatcher;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;
import com.zelix.klassmaster.util.ZKMStringUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ASTModuleName extends ZKMScriptSimpleNode implements QualifiedNameMatcher {
    public String moduleName;
    public List nameComponents = new ArrayList();

    public ASTModuleName() {
        super(189);
    }

    @Override
    public boolean matchesName(String text) {
        return ZKMStringUtils.matchesWildcard(text, this.moduleName);
    }

    @Override
    public void execute(Object context, Object context2) throws ZKMException, IOException {
        int count = this.jjtGetNumChildren();
        StringBuilder stringBuilder = new StringBuilder();

        for (int i = 0; i < count; i++) {
            String value = ((ScriptValueNode) this.jjtGetChild(i)).getValue();
            this.nameComponents.add(value);
            stringBuilder.append(value);
            if (i < count - 1) {
                stringBuilder.append(".");
            }
        }

        this.moduleName = stringBuilder.toString();
    }

    public List getNameComponents() {
        int count = this.jjtGetNumChildren();
        ArrayList arrayList = new ArrayList(count);

        for (int i = 0; i < count; i++) {
            ASTModuleNameComponent moduleNameComponent = (ASTModuleNameComponent) this.jjtGetChild(i);
            arrayList.add(moduleNameComponent.getValue());
        }

        return arrayList;
    }

    @Override
    public String getSpecText() {
        return this.moduleName + "/";
    }
}
