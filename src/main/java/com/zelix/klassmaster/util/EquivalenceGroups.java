package com.zelix.klassmaster.util;

import java.util.*;
import java.util.Map.Entry;

public class EquivalenceGroups {
    public final Map groupByElement = ZKMUtils.createHashMap();

    public Set getGroups() {
        HashSet hashSet = ZKMUtils.createHashSet();
        Iterator iterator = this.groupByElement.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry entry = (Entry) iterator.next();
            hashSet.add(entry.getValue());
        }

        return hashSet;
    }

    public Set getElements() {
        return Collections.unmodifiableSet(this.groupByElement.keySet());
    }

    public void makeEquivalent(Object context, Object context2) {
        EquivalenceGroup equivalenceGroup = (EquivalenceGroup) this.groupByElement.get(context);
        EquivalenceGroup equivalenceGroup1 = (EquivalenceGroup) this.groupByElement.get(context2);
        if (equivalenceGroup == null && equivalenceGroup1 == null) {
            EquivalenceGroup equivalenceGroup2 = new EquivalenceGroup();
            equivalenceGroup2.add(context);
            equivalenceGroup2.add(context2);
            this.groupByElement.put(context, equivalenceGroup2);
            this.groupByElement.put(context2, equivalenceGroup2);
        } else if (equivalenceGroup != null && equivalenceGroup1 != null) {
            for (Object context3 : equivalenceGroup1) {
                this.groupByElement.remove(context3);
                this.groupByElement.put(context3, equivalenceGroup);
            }

            equivalenceGroup.addAll(equivalenceGroup1);
        } else if (equivalenceGroup != null) {
            equivalenceGroup.add(context2);
            this.groupByElement.put(context2, equivalenceGroup);
        } else {
            equivalenceGroup1.add(context);
            this.groupByElement.put(context, equivalenceGroup1);
        }
    }

    public boolean containsElement(Object context) {
        return this.groupByElement.containsKey(context);
    }

    public Set getEntries() {
        return Collections.unmodifiableSet(this.groupByElement.entrySet());
    }

    public EquivalenceGroup getGroup(Object context) {
        return (EquivalenceGroup) this.groupByElement.get(context);
    }
}
