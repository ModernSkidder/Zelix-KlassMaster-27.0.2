package com.zelix.klassmaster.proguard.config.parser.ast;

public class ASTOptimizationPassesOption extends UnsupportedProGuardOption {
    private static final String OPTION_NAME = "-optimizationpasses";

    public ASTOptimizationPassesOption() {
        super(28);
    }

    @Override
    public String getOptionName() {
        return OPTION_NAME;
    }
}
