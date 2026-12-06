package com.zelix.klassmaster.obfuscator.flow;

public class FlowFieldPair {
    public final OpaquePredicateField groupField;
    public final OpaquePredicateField packageField;
    public final String packageName;

    public FlowFieldPair(OpaquePredicateField opaquePredicateField, OpaquePredicateField opaquePredicateField1,
            String text) {
        this.groupField = opaquePredicateField;
        this.packageField = opaquePredicateField1;
        this.packageName = text;
    }

    public String getPackageName() {
        return this.packageName;
    }

    public OpaquePredicateField getPackageField() {
        return this.packageField;
    }

    public OpaquePredicateField getGroupField() {
        return this.groupField;
    }
}
