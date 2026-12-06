package com.zelix.klassmaster.obfuscator.exclude;

public interface ClassNamePattern {
    boolean isLiteralName();

    boolean hasPlusTag();

    boolean hasCaretTag();

    double computeSpecificity(Object context, Object context2);

    String getSpecText();

    boolean matchesName(String text);

    String getNamePattern();
}
