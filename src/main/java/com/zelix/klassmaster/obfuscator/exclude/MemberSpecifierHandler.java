package com.zelix.klassmaster.obfuscator.exclude;

import com.zelix.klassmaster.script.parser.ast.ASTComplexFieldSpecifier;

public interface MemberSpecifierHandler {
    void setFieldSpecifier(ASTComplexFieldSpecifier complexFieldSpecifier);

    void setFieldType(String text);
}
