package com.zelix.klassmaster.xml;

import com.zelix.klassmaster.util.ObservableHolder;
import com.zelix.klassmaster.util.ZKMAssert;

public class XmlMethodReference {
    public ObservableHolder methodNameHolder;
    public String beanName;
    public String referenceDescription;

    public XmlMethodReference(long value, String text, ObservableHolder observableHolder, String text2,
            SyntheticAccessMarker syntheticAccessMarker) {
        this(text, observableHolder, text2);
    }

    public XmlMethodReference(String text, String text2) {
        this.beanName = text;
        this.referenceDescription = text2;
    }

    private XmlMethodReference(String text, ObservableHolder observableHolder, String text2) {
        this.beanName = text;
        this.referenceDescription = text2;
        this.methodNameHolder = observableHolder;
    }

    public static ObservableHolder getMethodNameHolderOf(XmlMethodReference xmlMethodReference) {
        return xmlMethodReference.getMethodNameHolder();
    }

    public static String getReferenceDescriptionOf(XmlMethodReference xmlMethodReference) {
        return xmlMethodReference.getReferenceDescription();
    }

    public static String getBeanNameOf(XmlMethodReference xmlMethodReference) {
        return xmlMethodReference.getBeanName();
    }

    @Override
    public String toString() {
        return "<" + ZKMAssert.getSimpleClassName(this) + " " + this.beanName + ", " + this.methodNameHolder + ", " + this.referenceDescription + ", >";
    }

    public String getReferenceDescription() {
        return this.referenceDescription;
    }

    public ObservableHolder getMethodNameHolder() {
        return this.methodNameHolder;
    }

    public String getBeanName() {
        return this.beanName;
    }
}
