package com.zelix.klassmaster.classfile.attribute;

import com.zelix.klassmaster.util.ZKMUtils;

import java.util.Collections;
import java.util.Enumeration;
import java.util.HashSet;

public class SignatureTypeReferences {
    public final HashSet annotationClasses = ZKMUtils.createHashSet(13);
    public final HashSet referencedClasses = ZKMUtils.createHashSet(13);
    public final HashSet referencedFields = ZKMUtils.createHashSet(13);
    public final HashSet referencedMethods = ZKMUtils.createHashSet(13);

    public HashSet getAnnotationClasses() {
        return this.annotationClasses;
    }

    public HashSet getReferencedMethods() {
        return this.referencedMethods;
    }

    public HashSet getReferencedClasses() {
        return this.referencedClasses;
    }

    public HashSet getReferencedFields() {
        return this.referencedFields;
    }

    public Enumeration enumerateReferencedFields() {
        return Collections.enumeration(this.referencedFields);
    }

    public Enumeration enumerateAnnotationClasses() {
        return Collections.enumeration(this.annotationClasses);
    }

    public Enumeration enumerateReferencedMethods() {
        return Collections.enumeration(this.referencedMethods);
    }

    public Enumeration enumerateReferencedClasses() {
        return Collections.enumeration(this.referencedClasses);
    }
}
