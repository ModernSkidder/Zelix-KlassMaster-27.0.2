package com.zelix.klassmaster.proguard.config.parser.ast;

public class ASTUseUniqueClassMemberNamesOption extends UnsupportedProGuardOption {
    private static final String OPTION_NAME = "-useuniqueclassmembernames";

    public ASTUseUniqueClassMemberNamesOption() {
        super(43);
    }

    @Override
    public String getOptionName() {
        return OPTION_NAME;
    }
}
