package com.zelix.klassmaster.proguard.config.parser.ast;

public class ASTAssumeNoExternalReturnValuesOption extends ProGuardAssumeMethodOption {
    private static final String OPTION_NAME = "-assumenoexternalreturnvalues";

    public ASTAssumeNoExternalReturnValuesOption() {
        super(31);
    }

    @Override
    public String getOptionName() {
        return OPTION_NAME;
    }
}
