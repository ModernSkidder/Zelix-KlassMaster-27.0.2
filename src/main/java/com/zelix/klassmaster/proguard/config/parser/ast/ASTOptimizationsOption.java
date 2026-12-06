package com.zelix.klassmaster.proguard.config.parser.ast;

public class ASTOptimizationsOption extends UnsupportedProGuardOption {
    private static final String OPTION_NAME = "-optimizations";

    public ASTOptimizationsOption() {
        super(27);
    }

    @Override
    public String getOptionName() {
        return OPTION_NAME;
    }
}
