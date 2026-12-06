package com.zelix.klassmaster.classfile.attribute;

import java.util.HashMap;

public class AnnotationValueMap {
    static {
        try {
            staticInit();
        } catch (Exception exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    public HashMap valuesByName = new HashMap(13);
    public RuntimeInvisibleAnnotationsAttribute sourceAttribute;

    public AnnotationValueMap(RuntimeInvisibleAnnotationsAttribute runtimeInvisibleAnnotationsAttribute) {
        this.sourceAttribute = runtimeInvisibleAnnotationsAttribute;
    }

    private static void staticInit() {}

    public RuntimeInvisibleAnnotationsAttribute getSourceAttribute() {
        return this.sourceAttribute;
    }

    public String getValue(Object context) {
        return (String) this.valuesByName.get(context);
    }

    public void putValue(Object context, Object context2) {
        this.valuesByName.put(context, context2);
    }

    public boolean hasValue(Object context) {
        return this.valuesByName.containsKey(context);
    }
}
