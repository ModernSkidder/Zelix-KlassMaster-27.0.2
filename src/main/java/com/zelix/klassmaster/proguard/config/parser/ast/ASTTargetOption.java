package com.zelix.klassmaster.proguard.config.parser.ast;

public class ASTTargetOption extends UnsupportedProGuardOption {
    private static final String OPTION_NAME = "-target";

    public ASTTargetOption() {
        super(11);
    }

    @Override
    public String getOptionName() {
        return OPTION_NAME;
    }
}
