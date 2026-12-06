package com.zelix.klassmaster.changelog;

public class ChangeLogMemberKey extends ChangeLogMemberRecord implements Comparable {
    public final String n;

    public ChangeLogMemberKey(String text, String text2, String text3, int value) {
        super(text, text3, value);
        this.n = text2;
    }

    @Override
    public boolean equals(Object changeLogMemberKey) {
        if (!(changeLogMemberKey instanceof ChangeLogMemberKey)) {
            return false;
        }

        ChangeLogMemberKey changeLogMemberKey1 = (ChangeLogMemberKey) changeLogMemberKey;
        return this.H.equals(changeLogMemberKey1.H)
                && this.n.equals(changeLogMemberKey1.n)
                && (this.v == null && changeLogMemberKey1.v == null || this.v != null && changeLogMemberKey1.v != null && this.v.equals(changeLogMemberKey1.v));
    }

    public final int compareToKey(ChangeLogMemberKey changeLogMemberKey1) {
        int value = this.H.compareTo(changeLogMemberKey1.H);
        if (value != 0) {
            return value;
        }

        value = this.n.compareTo(changeLogMemberKey1.n);
        return value == 0 && this.v != null && changeLogMemberKey1.v != null ? this.v.compareTo(changeLogMemberKey1.v) : value;
    }

    @Override
    public int hashCode() {
        return this.v == null ? this.H.hashCode() ^ this.n.hashCode() : this.H.hashCode() ^ this.n.hashCode() ^ this.v.hashCode();
    }

    public String getParameterTypes() {
        return this.n;
    }

    @Override
    public int compareTo(Object changeLogMemberKey) {
        return this.compareToKey((ChangeLogMemberKey) changeLogMemberKey);
    }
}
