package com.zelix.klassmaster.util;

public class RankedValue implements Comparable {
    private int rank;
    private Object value;

    public RankedValue(int rank, Object context) {
        this.rank = rank;
        this.value = context;
    }

    public int compareByRank(RankedValue rankedValue1) {
        if (this.rank < rankedValue1.rank) {
            return -1;
        } else if (this.rank == rankedValue1.rank) {
            return this.value instanceof Comparable && rankedValue1.value instanceof Comparable
                    ? ((Comparable) this.value).compareTo((Comparable) rankedValue1.value)
                    : 0;
        } else {
            return 1;
        }
    }

    public final Object getValue() {
        return this.value;
    }

    public final int getRank() {
        return this.rank;
    }

    @Override
    public int compareTo(Object rankedValue) {
        return this.compareByRank((RankedValue) rankedValue);
    }
}
