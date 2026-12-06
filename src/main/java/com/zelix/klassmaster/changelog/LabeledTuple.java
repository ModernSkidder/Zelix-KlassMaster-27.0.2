package com.zelix.klassmaster.changelog;

public class LabeledTuple implements Comparable {
    public Object first;
    public Object second;
    public Object third;
    private String label;

    public LabeledTuple(String text, Object context, Object context2, Object context3) {
        this.label = text;
        this.first = context;
        this.second = context2;
        this.third = context3;
    }

    public LabeledTuple(String text, Object context) {
        this(text, context, null, null);
    }

    public LabeledTuple(String text, Object context, Object context2) {
        this(text, context, context2, null);
    }

    public Object getFirst() {
        return this.first;
    }

    public int compareLabels(LabeledTuple labeledTuple1) {
        return this.label.compareTo(labeledTuple1.label);
    }

    public String getLabel() {
        return this.label;
    }

    @Override
    public int compareTo(Object labeledTuple) {
        return this.compareLabels((LabeledTuple) labeledTuple);
    }

    public Object getSecond() {
        return this.second;
    }

    public Object getThird() {
        return this.third;
    }
}
