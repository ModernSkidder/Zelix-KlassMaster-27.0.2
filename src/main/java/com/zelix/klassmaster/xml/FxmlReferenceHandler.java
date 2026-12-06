package com.zelix.klassmaster.xml;

import com.zelix.klassmaster.classfile.ClassFileBase;
import com.zelix.klassmaster.classfile.ProgramClass;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.util.ObservableHolder;
import com.zelix.klassmaster.util.TwoKeyMap;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.IOException;
import java.util.Map;

public class FxmlReferenceHandler implements XmlClassReferenceHandler {
    public final FxmlFileUpdater fxmlUpdater;
    public final String referencePrefix;
    public final Map classReferences;
    public final Map fieldReferences;
    public final Map methodReferences;
    public final TwoKeyMap methodNameReferences;

    public FxmlReferenceHandler(FxmlFileUpdater fxmlFileUpdater, Map map1, Map map2, Map map3, TwoKeyMap twoKeyMap) {
        this.fxmlUpdater = fxmlFileUpdater;
        this.referencePrefix = "reference in '" + FxmlFileUpdater.getResourceName(this.fxmlUpdater) + "' by '";
        this.classReferences = map1;
        this.fieldReferences = map2;
        this.methodReferences = map3;
        this.methodNameReferences = twoKeyMap;
    }

    @Override
    public void handleResourceLocation(Object context, Object context2) throws ZKMException, IOException {}

    @Override
    public boolean handleControllerFieldId(XmlElementNode xmlElementNode, ProgramClass programClass1,
            ClassFileBase classFileBase, Object context, String text,
            ObservableHolder observableHolder) throws ZKMException, IOException {
        String text2 = (String) context;
        String text3 = ZKMUtils.concatStrings(
                new String[]{this.referencePrefix, xmlElementNode.getTagName(), "' tag '", text2, "' attribute '", (String) observableHolder.getValue(), "' value"}
        );
        return this.fxmlUpdater.addTypedFieldReference(programClass1, classFileBase, text, this.fieldReferences, text3);
    }

    @Override
    public void handlePropertyTag(XmlElementNode xmlElementNode,
            ProgramClass programClass1) throws ZKMException, IOException {
        this.fxmlUpdater
                .addPropertyAccessorReferences(
                        programClass1,
                        xmlElementNode.getTagName(),
                        this.methodReferences,
                        this.methodNameReferences,
                        ZKMUtils.concatStrings(new String[]{this.referencePrefix, xmlElementNode.getTagName(), "' tag"})
                );
    }

    @Override
    public void handleStaticPropertyTag(XmlElementNode xmlElementNode, ProgramClass programClass1, Object context,
            String text) throws ZKMException, IOException {
        programClass1.markReferencedFromXml();
        this.fxmlUpdater
                .addPropertyAccessorReferences(
                        programClass1,
                        text,
                        this.methodReferences,
                        this.methodNameReferences,
                        ZKMUtils.concatStrings(new String[]{this.referencePrefix, xmlElementNode.getTagName(), "' tag"})
                );
    }

    @Override
    public void handleConstantAttribute(Object xmlElementNode2, ProgramClass programClass1, Object context,
            ObservableHolder observableHolder) throws ZKMException, IOException {
        String text = (String) context;
        XmlElementNode xmlElementNode = (XmlElementNode) xmlElementNode2;
        this.fxmlUpdater
                .addFieldReference(
                        programClass1,
                        (String) observableHolder.getValue(),
                        this.fieldReferences,
                        ZKMUtils.concatStrings(
                                new String[]{
                                        this.referencePrefix, xmlElementNode.getTagName(), "' tag '", text, "' attribute '", (String) observableHolder.getValue(), "' value"
                                }
                        )
                );
    }

    @Override
    public void handlePropertyAttribute(XmlElementNode xmlElementNode, ProgramClass programClass1,
            String text) throws ZKMException, IOException {
        String text2 = ZKMUtils.concatStrings(new String[]{this.referencePrefix, xmlElementNode.getTagName(), "' tag '", text, "' attribute"});
        this.fxmlUpdater.addPropertyAccessorReferences(programClass1, text, this.methodReferences, this.methodNameReferences, text2);
    }

    @Override
    public boolean handleAnnotatedEventHandler(XmlElementNode xmlElementNode, Object context, String text,
            ObservableHolder observableHolder) throws ZKMException, IOException {
        String text2 = (String) context;
        String text3 = ZKMUtils.concatStrings(
                new String[]{this.referencePrefix, xmlElementNode.getTagName(), "' tag '", text2, "' attribute '", (String) observableHolder.getValue(), "' value"}
        );
        FxmlFileUpdater fxmlFileUpdater = this.fxmlUpdater;
        JavaFxHandlerSignatureFilter javaFxHandlerSignatureFilter1 = FxmlFileUpdater.getHandlerSignatureFilter(this.fxmlUpdater);
        String text4 = text3;
        TwoKeyMap twoKeyMap = this.methodNameReferences;
        Map map2 = this.methodReferences;
        Map map1 = this.classReferences;
        Integer integer = 0;
        JavaFxHandlerSignatureFilter javaFxHandlerSignatureFilter = javaFxHandlerSignatureFilter1;
        Object context2 = null;
        return fxmlFileUpdater.addMatchingMethodReferences(
                text, (String) null, context2, javaFxHandlerSignatureFilter, "javafx/fxml/FXML", integer, map1, map2, twoKeyMap, text4
        );
    }

    @Override
    public boolean handleControllerEventHandler(XmlElementNode xmlElementNode, ProgramClass programClass1,
            Object context, String text, ObservableHolder observableHolder) throws ZKMException, IOException {
        String text2 = (String) context;
        String text3 = ZKMUtils.concatStrings(
                new String[]{this.referencePrefix, xmlElementNode.getTagName(), "' tag '", text2, "' attribute '", (String) observableHolder.getValue(), "' value"}
        );
        FxmlFileUpdater fxmlFileUpdater = this.fxmlUpdater;
        JavaFxHandlerSignatureFilter javaFxHandlerSignatureFilter1 = FxmlFileUpdater.getHandlerSignatureFilter(this.fxmlUpdater);
        String text4 = text3;
        TwoKeyMap twoKeyMap = this.methodNameReferences;
        Map map1 = this.methodReferences;
        JavaFxHandlerSignatureFilter javaFxHandlerSignatureFilter = javaFxHandlerSignatureFilter1;
        Object context2 = null;
        return fxmlFileUpdater.addHierarchyMethodReferences(programClass1, text, (String) null, context2, javaFxHandlerSignatureFilter, map1, twoKeyMap, text4);
    }

    @Override
    public boolean handleAnnotatedFieldId(XmlElementNode xmlElementNode, ClassFileBase classFileBase, Object context,
            String text, ObservableHolder observableHolder) throws ZKMException, IOException {
        String text2 = (String) context;
        String text3 = ZKMUtils.concatStrings(
                new String[]{this.referencePrefix, xmlElementNode.getTagName(), "' tag '", text2, "' attribute '", (String) observableHolder.getValue(), "' value"}
        );
        return this.fxmlUpdater.addMatchingFieldReferences(classFileBase, text, this.fieldReferences, text3);
    }

    @Override
    public void handleFactoryAttribute(Object xmlElementNode2, ProgramClass programClass1, Object context,
            ObservableHolder observableHolder) throws ZKMException, IOException {
        XmlElementNode xmlElementNode = (XmlElementNode) xmlElementNode2;
        String text = (String) context;
        String text2 = (String) observableHolder.getValue();
        String text3 = ZKMUtils.concatStrings(
                new String[]{this.referencePrefix, xmlElementNode.getTagName(), "' tag '", text, "' attribute '", text2, "' value"}
        );
        FxmlFileUpdater fxmlFileUpdater = this.fxmlUpdater;
        JavaFxHandlerSignatureFilter javaFxHandlerSignatureFilter1 = FxmlFileUpdater.getHandlerSignatureFilter(this.fxmlUpdater);
        String text4 = text3;
        TwoKeyMap twoKeyMap = this.methodNameReferences;
        Map map1 = this.methodReferences;
        JavaFxHandlerSignatureFilter javaFxHandlerSignatureFilter = javaFxHandlerSignatureFilter1;
        Object context2 = null;
        fxmlFileUpdater.addHierarchyMethodReferences(programClass1, text2, (String) null, context2, javaFxHandlerSignatureFilter, map1, twoKeyMap, text4);
    }

    @Override
    public void handleControllerAttribute(Object xmlElementNode2, Object context, Object context2,
            Object context3) throws ZKMException, IOException {
        String text = (String) context2;
        XmlElementNode xmlElementNode = (XmlElementNode) xmlElementNode2;
        String text2 = ZKMUtils.concatStrings(new String[]{this.referencePrefix, xmlElementNode.getTagName(), "' tag '", text, "' attribute"});
        this.classReferences.put(context, text2);
    }

    @Override
    public void handleQualifiedClassTag(Object context, ProgramClass programClass1) throws ZKMException, IOException {
        programClass1.markPackageReferencedFromXml();
        programClass1.markReferencedFromXml();
    }

    @Override
    public void handleResolvedClassElement(Object xmlElementNode2, Object programClass) {
        XmlElementNode xmlElementNode = (XmlElementNode) xmlElementNode2;
        ProgramClass programClass1 = (ProgramClass) programClass;
        this.classReferences.put(programClass1, ZKMUtils.concatStrings(new String[]{this.referencePrefix, xmlElementNode.getTagName(), "' tag"}));
    }

    @Override
    public void handleSimpleClassTag(Object context, ProgramClass programClass1) throws ZKMException, IOException {
        programClass1.markReferencedFromXml();
    }

    @Override
    public void handleStaticPropertyAttribute(XmlElementNode xmlElementNode, ProgramClass programClass1, String text,
            Object context, String text2) throws ZKMException, IOException {
        programClass1.markReferencedFromXml();
        String text3 = ZKMUtils.concatStrings(new String[]{this.referencePrefix, xmlElementNode.getTagName(), "' tag '", text, "' attribute"});
        this.classReferences.put(programClass1, text3);
        this.fxmlUpdater.addPropertyAccessorReferences(programClass1, text2, this.methodReferences, this.methodNameReferences, text3);
    }

    @Override
    public void reportWarning(Object context, Object context2) {}
}
