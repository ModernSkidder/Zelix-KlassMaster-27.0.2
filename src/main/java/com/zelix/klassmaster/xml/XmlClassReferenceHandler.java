package com.zelix.klassmaster.xml;

import com.zelix.klassmaster.classfile.ClassFileBase;
import com.zelix.klassmaster.classfile.ProgramClass;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.util.ObservableHolder;

import java.io.IOException;

public interface XmlClassReferenceHandler {
    void handleQualifiedClassTag(Object context, ProgramClass programClass1) throws ZKMException, IOException;

    void handlePropertyAttribute(XmlElementNode xmlElementNode, ProgramClass programClass1,
            String text) throws ZKMException, IOException;

    void handleConstantAttribute(Object context, ProgramClass programClass1, Object context2,
            ObservableHolder observableHolder) throws ZKMException, IOException;

    void handleResourceLocation(Object context, Object context2) throws ZKMException, IOException;

    void reportWarning(Object context, Object context2);

    void handleFactoryAttribute(Object context, ProgramClass programClass1, Object context2,
            ObservableHolder observableHolder) throws ZKMException, IOException;

    boolean handleAnnotatedEventHandler(XmlElementNode xmlElementNode, Object context, String text,
            ObservableHolder observableHolder) throws ZKMException, IOException;

    void handleSimpleClassTag(Object context, ProgramClass programClass1) throws ZKMException, IOException;

    void handleStaticPropertyAttribute(XmlElementNode xmlElementNode, ProgramClass programClass1, String text,
            Object context, String text2) throws ZKMException, IOException;

    boolean handleControllerFieldId(XmlElementNode xmlElementNode, ProgramClass programClass1,
            ClassFileBase classFileBase, Object context, String text,
            ObservableHolder observableHolder) throws ZKMException, IOException;

    void handleControllerAttribute(Object context, Object context2, Object context3,
            Object context4) throws ZKMException, IOException;

    boolean handleAnnotatedFieldId(XmlElementNode xmlElementNode, ClassFileBase classFileBase, Object context,
            String text, ObservableHolder observableHolder) throws ZKMException, IOException;

    void handlePropertyTag(XmlElementNode xmlElementNode, ProgramClass programClass1) throws ZKMException, IOException;

    void handleStaticPropertyTag(XmlElementNode xmlElementNode, ProgramClass programClass1, Object context,
            String text) throws ZKMException, IOException;

    void handleResolvedClassElement(Object context, Object context2);

    boolean handleControllerEventHandler(XmlElementNode xmlElementNode, ProgramClass programClass1, Object context,
            String text, ObservableHolder observableHolder) throws ZKMException, IOException;
}
