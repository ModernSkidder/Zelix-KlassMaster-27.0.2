package com.zelix.klassmaster.classfile.attribute;

import com.zelix.klassmaster.classfile.*;
import com.zelix.klassmaster.util.ListMultimap;

import java.io.IOException;

public abstract class AnnotationAttributeBase extends ParsedAttributeBase implements ReferencingAttribute {
    public AnnotationAttributeBase(ClassFileComponent classFileComponent, int value, String text,
            ClassFileInputStream classFileInputStream, ListMultimap listMultimap) throws IOException {
        super(classFileComponent, value, text, classFileInputStream, listMultimap);
    }

    @Override
    public String getOwnerName() {
        ClassFileComponent classFileComponent = this.getParent();
        if (classFileComponent instanceof ClassFileBase) {
            return ((ClassFileBase) classFileComponent).getLocationName();
        } else if (classFileComponent instanceof MemberInfo) {
            return ((MemberInfo) classFileComponent).toDisplayString();
        } else if (classFileComponent instanceof CodeAttributeBody) {
            return ((MethodInfo) ((CodeAttributeBody) classFileComponent).getParent()).toDisplayString();
        } else {
            return classFileComponent instanceof RecordComponent ? ((RecordAttribute) ((RecordComponent) classFileComponent).getParent()).getLocationName() : "";
        }
    }

    public boolean isClassLevel() {
        return this.getParent() instanceof ClassFileBase;
    }
}
