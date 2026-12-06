package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.obfuscator.exclude.MemberSpecifierHandler;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.TypeTextHolder;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;

import java.io.IOException;

public class ASTFieldSignature extends ZKMScriptSimpleNode implements TypeTextHolder {
    public String fieldType;
    public ASTComplexFieldSpecifier fieldSpecifier;

    public ASTFieldSignature() {
        super(200);
    }

    @Override
    public void execute(Object memberSpecifierHandler2, Object scriptEnvironment) throws ZKMException, IOException {
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        MemberSpecifierHandler memberSpecifierHandler = (MemberSpecifierHandler) memberSpecifierHandler2;
        int count = this.jjtGetNumChildren();

        for (int i = 0; i < count; i++) {
            this.jjtGetChild(i).execute(this, scriptEnvironment1);
        }

        if (this.fieldSpecifier != null) {
            memberSpecifierHandler.setFieldSpecifier(this.fieldSpecifier);
        }

        if (this.fieldType != null) {
            memberSpecifierHandler.setFieldType(this.fieldType);
        }
    }

    public void setFieldSpecifier(ASTComplexFieldSpecifier complexFieldSpecifier) {
        this.fieldSpecifier = complexFieldSpecifier;
    }

    @Override
    public void setTypeText(Object context) {
        this.fieldType = (String) context;
    }
}
