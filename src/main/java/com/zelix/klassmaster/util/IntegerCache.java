package com.zelix.klassmaster.util;

public class IntegerCache {
    public static final Integer MINUS_ONE = -1;
    private static volatile IntegerCache instance;
    private Integer[] cache = new Integer[1000];
    private int capacity = 1000;

    private IntegerCache() {}

    public static IntegerCache getInstance() {
        if (instance == null) {
            instance = new IntegerCache();
        }

        return instance;
    }

    public Integer valueOf(int index) {
        if (index == -1) {
            return MINUS_ONE;
        }

        if (index > 32767) {
            return index;
        }

        synchronized (this) {
            if (index >= this.capacity) {
                int value = index * 2;
                Integer[] integers = new Integer[value];
                System.arraycopy(this.cache, 0, integers, 0, this.capacity);
                this.cache = integers;
                this.capacity = value;
            }

            Integer integer = this.cache[index];
            if (integer == null) {
                integer = index;
                this.cache[index] = integer;
            }

            return integer;
        }
    }
}
