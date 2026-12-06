package com.zelix.klassmaster.util;

import java.util.Collection;
import java.util.HashSet;
import java.util.Map;

public class NamedHashSet extends HashSet implements NamedSet {
    public String name;

    public NamedHashSet(String text, Collection collection1) {
        super(collection1);
        this.name = text;
    }

    public NamedHashSet(String text, Map map1) {
        this(text, map1.keySet());
    }

    public NamedHashSet() {}

    public NamedHashSet(Collection collection1) {
        super(collection1);
    }

    @Override
    public String getSetName() {
        return this.name;
    }

    @Override
    public Object clone() {
        return super.clone();
    }
}
