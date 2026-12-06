package com.zelix.klassmaster.proguard;

public class NamePatternEntry {
    public final boolean negated;
    public final boolean inList;
    public String pattern;

    public NamePatternEntry(String text, boolean negated, boolean inList) {
        this.pattern = text;
        this.negated = negated;
        this.inList = inList;
    }

    public String getPattern() {
        return this.pattern;
    }

    public void setPattern(String text) {
        this.pattern = text;
    }

    public boolean isNegated() {
        return this.negated;
    }

    public boolean isInList() {
        return this.inList;
    }
}
