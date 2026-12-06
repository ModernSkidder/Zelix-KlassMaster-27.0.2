package com.zelix.klassmaster.obfuscator.flow;

import com.zelix.klassmaster.util.NamedSet;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.Serializable;
import java.util.*;

public class ClassGroupingSet implements Serializable, Comparable {
    public NamedSet y = ZKMUtils.createNamedSet();
    public NamedSet J;
    public NamedSet o;

    public ClassGroupingSet(NamedSet namedSet) {
        this.y.add(namedSet);
        this.J = ZKMUtils.createNamedSet(namedSet);
        this.o = ZKMUtils.createNamedSet(namedSet);
    }

    public ClassGroupingSet(NamedSet namedSet, NamedSet namedSet1) {
        this.y.addAll(namedSet);
        this.J = namedSet1;
        this.o = ZKMUtils.createNamedSet();
        Iterator iterator = this.y.iterator();

        while (iterator.hasNext()) {
            NamedSet namedSet2 = (NamedSet) iterator.next();
            this.o.addAll(namedSet2);
        }
    }

    @Override
    public boolean equals(Object classGroupingSet) {
        if (classGroupingSet instanceof ClassGroupingSet) {
            ClassGroupingSet classGroupingSet1 = (ClassGroupingSet) classGroupingSet;
            return this.y.equals(classGroupingSet1.y);
        }
        return false;
    }

    public ClassGroupingSet mergeIfOverlapping(ClassGroupingSet classGroupingSet1) {
        NamedSet namedSet = ZKMUtils.copyNamedSet(this.J);
        namedSet.retainAll(classGroupingSet1.J);
        if (namedSet.size() > 0) {
            NamedSet namedSet1 = ZKMUtils.createNamedSet(this.y);
            namedSet1.addAll(classGroupingSet1.y);
            return new ClassGroupingSet(namedSet1, namedSet);
        }
        return null;
    }

    public boolean intersectionContains(Object context) {
        return this.J.contains(context);
    }

    public List getSetNames() {
        ArrayList arrayList = new ArrayList(this.y.size());
        Iterator iterator = this.y.iterator();

        while (iterator.hasNext()) {
            NamedSet namedSet = (NamedSet) iterator.next();
            arrayList.add(namedSet.getSetName());
        }

        return arrayList;
    }

    public int getIntersectionSize() {
        return this.J.size();
    }

    public NamedSet getSharedSets(ClassGroupingSet classGroupingSet1) {
        NamedSet namedSet = ZKMUtils.createNamedSet();
        NamedSet namedSet1;
        NamedSet namedSet2;
        if (this.y.size() > classGroupingSet1.y.size()) {
            namedSet1 = classGroupingSet1.y;
            namedSet2 = this.y;
        } else {
            namedSet1 = this.y;
            namedSet2 = classGroupingSet1.y;
        }

        Iterator iterator = namedSet1.iterator();

        while (iterator.hasNext()) {
            NamedSet namedSet3 = (NamedSet) iterator.next();
            if (namedSet2.contains(namedSet3)) {
                namedSet.add(namedSet3);
            }
        }

        return namedSet;
    }

    public boolean unionContains(Object context) {
        return this.o.contains(context);
    }

    public int compareGrouping(ClassGroupingSet classGroupingSet1) {
        if (this.getSetCount() < classGroupingSet1.getSetCount()) {
            return -1;
        }

        if (this.getSetCount() == classGroupingSet1.getSetCount()) {
            if (this.getIntersectionSize() < classGroupingSet1.getIntersectionSize()) {
                return -1;
            }
            return this.getIntersectionSize() == classGroupingSet1.getIntersectionSize() ? 0 : 1;
        }
        return 1;
    }

    @Override
    public int compareTo(Object classGroupingSet) {
        return this.compareGrouping((ClassGroupingSet) classGroupingSet);
    }

    public Set getSets() {
        return Collections.unmodifiableSet(this.y);
    }

    public NamedSet getSetsNotIn(ClassGroupingSet classGroupingSet1) {
        NamedSet namedSet = ZKMUtils.createNamedSet();
        NamedSet namedSet1 = classGroupingSet1.y;
        Iterator iterator = this.y.iterator();

        while (iterator.hasNext()) {
            NamedSet namedSet2 = (NamedSet) iterator.next();
            if (!namedSet1.contains(namedSet2)) {
                namedSet.add(namedSet2);
            }
        }

        return namedSet;
    }

    public int getSetCount() {
        return this.y.size();
    }

    public Set getIntersection() {
        return Collections.unmodifiableSet(this.J);
    }

    @Override
    public int hashCode() {
        return this.y.hashCode();
    }
}
