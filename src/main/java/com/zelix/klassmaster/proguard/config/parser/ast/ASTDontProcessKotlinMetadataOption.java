package com.zelix.klassmaster.proguard.config.parser.ast;

public class ASTDontProcessKotlinMetadataOption extends UnsupportedProGuardOption {
    private static final String OPTION_NAME = "-dontprocesskotlinmetadata";

    public ASTDontProcessKotlinMetadataOption() {
        super(68);
    }

    @Override
    public String getOptionName() {
        return OPTION_NAME;
    }
}
