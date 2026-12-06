package com.zelix.klassmaster.proguard;

public class ProGuardClassNameEntry {
    public final String className;
    public final boolean negated;
    private final boolean inList;

    public ProGuardClassNameEntry(String text, boolean negated, boolean inList) {
        this.className = text;
        this.negated = negated;
        this.inList = inList;
    }

    public String getClassName() {
        return this.className;
    }

    public boolean isNegated() {
        return this.negated;
    }
}
