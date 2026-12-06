package com.zelix.klassmaster.engine;

import java.util.Comparator;

public class StringLengthComparator implements Comparator {
    public final ObfuscationEngine engine;

    public StringLengthComparator(ObfuscationEngine obfuscationEngine) {
        this.engine = obfuscationEngine;
    }

    @Override
    public int compare(Object context, Object context2) {
        return this.compareByLength((String) context, (String) context2);
    }

    public int compareByLength(String text, String text2) {
        if (text.length() == text2.length()) {
            return 0;
        }
        return text.length() < text2.length() ? -1 : 1;
    }
}
