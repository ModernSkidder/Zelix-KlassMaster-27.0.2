package com.zelix.klassmaster.proguard.config.parser.ast;

public class ASTKeepKotlinMetadataOption extends UnsupportedProGuardOption {
    private static final String OPTION_NAME = "-keepkotlinmetadata";

    public ASTKeepKotlinMetadataOption() {
        super(67);
    }

    @Override
    public String getOptionName() {
        return OPTION_NAME;
    }
}
