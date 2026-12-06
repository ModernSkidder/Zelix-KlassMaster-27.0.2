package com.zelix.klassmaster.proguard.config.parser.ast;

public class ASTAssumeNoEscapingParametersOption extends ProGuardAssumeMethodOption {
    private static final String OPTION_NAME = "-assumenoescapingparameters";

    public ASTAssumeNoEscapingParametersOption() {
        super(30);
    }

    @Override
    public String getOptionName() {
        return OPTION_NAME;
    }
}
