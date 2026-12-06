package com.zelix.klassmaster.proguard.config.parser.ast;

public class ASTKeepOption extends ProGuardKeepOptionBase {
    private static final String OPTION_NAME = "-keep";

    public ASTKeepOption() {
        super(14);
    }

    @Override
    public boolean appliesToClass() {
        return true;
    }

    @Override
    public boolean requiresMatchingMembers() {
        return false;
    }

    @Override
    public String getOptionName() {
        return OPTION_NAME;
    }
}
