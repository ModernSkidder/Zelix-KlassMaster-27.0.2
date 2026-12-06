package com.zelix.klassmaster.ui.component;

import com.zelix.klassmaster.classfile.ClassFileComponent;
import com.zelix.klassmaster.util.IntegerCache;

import java.util.Map;

public class ListClassProperty extends ClassPropertyNode {
    public int cursor;
    public Map indexMap;
    public IntegerCache integerCache;

    public ListClassProperty(String text, ClassFileComponent classFileComponent, IntegerCache integerCache1) {
        super(text, classFileComponent);
        this.integerCache = integerCache1;
    }

    public final void resetCursor() {
        this.cursor = 0;
    }
}
