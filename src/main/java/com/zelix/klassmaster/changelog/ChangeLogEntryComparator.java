package com.zelix.klassmaster.changelog;

import java.util.Comparator;

public class ChangeLogEntryComparator implements Comparator {
    public final ChangeLogWriter writer;

    public ChangeLogEntryComparator(ChangeLogWriter changeLogWriter1) {
        this.writer = changeLogWriter1;
    }

    @Override
    public int compare(Object labeledTuple, Object labeledTuple2) {
        return this.compareEntries((LabeledTuple) labeledTuple, (LabeledTuple) labeledTuple2);
    }

    public int compareEntries(LabeledTuple labeledTuple, LabeledTuple labeledTuple1) {
        String label = labeledTuple.getLabel();
        String label2 = labeledTuple1.getLabel();
        String text = label.substring(label.indexOf(" ") + 1);
        String text2 = label2.substring(label2.indexOf(" ") + 1);
        int value = text.compareTo(text2);
        return value == 0 ? label.compareTo(label2) : value;
    }
}
