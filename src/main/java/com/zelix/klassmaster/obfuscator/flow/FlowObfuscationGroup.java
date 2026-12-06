package com.zelix.klassmaster.obfuscator.flow;

import com.zelix.klassmaster.classfile.ClassFileBase;
import com.zelix.klassmaster.util.NamedSet;
import com.zelix.klassmaster.util.ZKMUtils;

import java.util.*;
import java.util.Map.Entry;

public class FlowObfuscationGroup {
    public OpaquePredicateField groupField;
    public NamedSet memberClasses = ZKMUtils.createNamedSet();
    public Set packageNames = ZKMUtils.createHashSet();
    public Map packageFields = ZKMUtils.createHashMap();
    public ClassGroupingSet classGrouping;

    public FlowObfuscationGroup(ClassGroupingSet classGroupingSet) {
        this.classGrouping = classGroupingSet;
        Iterator iterator = classGroupingSet.getSets().iterator();

        while (iterator.hasNext()) {
            this.memberClasses.addAll((Collection) iterator.next());
        }
    }

    public Set getCommonClasses() {
        return this.classGrouping.getIntersection();
    }

    public OpaquePredicateField getPackageField(Object context) {
        return (OpaquePredicateField) this.packageFields.get(context);
    }

    public boolean containsClass(ClassFileBase classFileBase) {
        return this.classGrouping.unionContains(classFileBase);
    }

    public List getGroupingSetNames() {
        return this.classGrouping.getSetNames();
    }

    public Set getMemberClasses() {
        return Collections.unmodifiableSet(this.memberClasses);
    }

    public OpaquePredicateField getGroupField() {
        return this.groupField;
    }

    public void setGroupField(OpaquePredicateField opaquePredicateField) {
        this.groupField = opaquePredicateField;
    }

    public void putPackageField(Object context, Object context2) {
        this.packageFields.put(context, context2);
    }

    public void collectPackageNames() {
        Iterator iterator = this.memberClasses.iterator();

        while (iterator.hasNext()) {
            String packagePath = ((ClassFileBase) iterator.next()).getPackagePath();
            this.packageNames.add(packagePath);
        }
    }

    public boolean hasAllFields() {
        return this.groupField != null && this.packageFields.size() == this.packageNames.size();
    }

    public boolean isCommonClass(ClassFileBase classFileBase) {
        return this.classGrouping.intersectionContains(classFileBase);
    }

    public List getSortedPackageNames() {
        ArrayList arrayList = new ArrayList(this.packageNames);
        Collections.sort(arrayList);
        return arrayList;
    }

    public void removeMemberClass(Object context) {
        this.memberClasses.remove(context);
    }

    public Set getPackageNames() {
        return Collections.unmodifiableSet(this.packageNames);
    }

    public List getPackageFields() {
        ArrayList arrayList = new ArrayList(this.packageFields.size());
        Iterator iterator = this.packageFields.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry entry = (Entry) iterator.next();
            arrayList.add(entry.getValue());
        }

        return arrayList;
    }
}
