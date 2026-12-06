package com.zelix.klassmaster.changelog;

import java.util.Comparator;
import java.util.Map.Entry;

public class StringKeyEntryComparator implements Comparator {
    public final ChangeLogMapping changeLogMapping;

    public StringKeyEntryComparator(ChangeLogMapping changeLogMapping1) {
        this.changeLogMapping = changeLogMapping1;
    }

    @Override
    public int compare(Object entry, Object entry2) {
        return this.compareEntries((Entry) entry, (Entry) entry2);
    }

    public int compareEntries(Entry entry, Entry entry1) {
        String text = (String) entry.getKey();
        String text2 = (String) entry1.getKey();
        return text.compareTo(text2);
    }
}
