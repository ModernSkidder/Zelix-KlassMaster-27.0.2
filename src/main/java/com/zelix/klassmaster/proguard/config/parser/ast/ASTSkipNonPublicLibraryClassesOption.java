package com.zelix.klassmaster.proguard.config.parser.ast;

public class ASTSkipNonPublicLibraryClassesOption extends UnsupportedProGuardOption {
    private static final String OPTION_NAME = "-skipnonpubliclibraryclasses";

    public ASTSkipNonPublicLibraryClassesOption() {
        super(7);
    }

    @Override
    public String getOptionName() {
        return OPTION_NAME;
    }
}
