package com.zelix.klassmaster.classfile.hierarchy;

import com.zelix.klassmaster.classfile.ClassFileBase;
import com.zelix.klassmaster.classfile.NamedTypeRef;
import com.zelix.klassmaster.config.IgnoreMissingReferencesSpec;
import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.IOException;

public class ArrayTypeReference implements NamedTypeRef {
    private static final String LOOKUP_REASON = "looking for array type";
    public final String arrayDescriptor;
    public final int dimensions;
    public ClassFileBase elementClass;

    public ArrayTypeReference(String text, Integer integer, ClassResolver classResolver1,
            IgnoreMissingReferencesSpec ignoreMissingReferencesSpec1) throws ZKMException, IOException {
        this.arrayDescriptor = text;
        this.dimensions = text.lastIndexOf("[") + 1;
        String text2 = ClassFileBase.extractClassName(this.arrayDescriptor);
        if (text2 != null) {
            this.elementClass = classResolver1.getVersionedClass(text2, integer, LOOKUP_REASON, ignoreMissingReferencesSpec1);
        }
    }

    @Override
    public String getClassName() {
        return this.elementClass == null
                ? this.arrayDescriptor
                : ClassFileBase.toTypeDescriptor(this.elementClass.getClassName(), this.dimensions).replace('/', '.');
    }

    @Override
    public boolean isPrimitive() {
        return false;
    }
}
