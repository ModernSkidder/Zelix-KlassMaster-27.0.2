package com.zelix.klassmaster.util;

import java.util.Map.Entry;

public class SimpleMapEntry implements Entry {
    public Object key;
    public Object value;

    public SimpleMapEntry(ObjectPair objectPair) {
        this.key = objectPair.getFirst();
        this.value = objectPair.getSecond();
    }

    public SimpleMapEntry(Object context, Object context2) {
        this.key = context;
        this.value = context2;
    }

    @Override
    public Object getValue() {
        return this.value;
    }

    @Override
    public int hashCode() {
        return (this.key == null ? 0 : this.key.hashCode()) ^ (this.value == null ? 0 : this.value.hashCode());
    }

    @Override
    public Object getKey() {
        return this.key;
    }

    @Override
    public boolean equals(Object simpleMapEntry) {
        if (simpleMapEntry instanceof SimpleMapEntry) {
            SimpleMapEntry simpleMapEntry1 = (SimpleMapEntry) simpleMapEntry;
            return this.key == null
                    ? simpleMapEntry1.key == null
                    : this.key.equals(simpleMapEntry1.key) && (this.value == null ? simpleMapEntry1.value == null : this.value.equals(simpleMapEntry1.value));
        }
        return false;
    }

    @Override
    public Object setValue(Object context) {
        throw new UnsupportedOperationException();
    }
}
