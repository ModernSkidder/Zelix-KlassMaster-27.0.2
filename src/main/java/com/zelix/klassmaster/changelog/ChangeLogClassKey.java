package com.zelix.klassmaster.changelog;

public class ChangeLogClassKey extends ChangeLogMemberRecord implements Comparable {
    public ChangeLogClassKey(String text, String text2, int value) {
        super(text, text2, value);
    }

    @Override
    public int hashCode() {
        return this.v == null ? this.H.hashCode() : this.H.hashCode() ^ this.v.hashCode();
    }

    public final int compareToKey(ChangeLogClassKey changeLogClassKey1) {
        return this.H.compareTo(changeLogClassKey1.H);
    }

    @Override
    public int compareTo(Object changeLogClassKey) {
        return this.compareToKey((ChangeLogClassKey) changeLogClassKey);
    }

    @Override
    public boolean equals(Object changeLogClassKey) {
        if (!(changeLogClassKey instanceof ChangeLogClassKey)) {
            return false;
        }

        ChangeLogClassKey changeLogClassKey1 = (ChangeLogClassKey) changeLogClassKey;
        return this.H.equals(changeLogClassKey1.H)
                && (this.v == null && changeLogClassKey1.v == null || this.v != null && changeLogClassKey1.v != null && this.v.equals(changeLogClassKey1.v));
    }
}
