package com.zelix.klassmaster.util;

import java.util.Comparator;

public class CaseInsensitiveComparator implements Comparator {
    public static final CaseInsensitiveComparator INSTANCE = new CaseInsensitiveComparator();

    private CaseInsensitiveComparator() {}

    public static CaseInsensitiveComparator getInstance() {
        return INSTANCE;
    }

    public int compareStrings(String text, String text2) {
        return text.compareToIgnoreCase(text2);
    }

    @Override
    public int compare(Object context, Object context2) {
        return this.compareStrings((String) context, (String) context2);
    }
}
