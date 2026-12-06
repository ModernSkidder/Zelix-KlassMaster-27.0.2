package com.zelix.klassmaster.xml;

import com.zelix.klassmaster.archive.ZKMFileUtils;
import com.zelix.klassmaster.classfile.ClassFileBase;
import com.zelix.klassmaster.classfile.ProgramClass;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.util.ObservableHolder;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.IOException;

public class FxmlNameResolver implements XmlClassReferenceHandler {
    public final FxmlFileUpdater fxmlUpdater;

    public FxmlNameResolver(FxmlFileUpdater fxmlFileUpdater) {
        this.fxmlUpdater = fxmlFileUpdater;
    }

    @Override
    public void handleFactoryAttribute(Object context, ProgramClass programClass1, Object context2,
            ObservableHolder observableHolder) throws ZKMException, IOException {
        String text = (String) observableHolder.getValue();
        String value = this.fxmlUpdater.lookupRenamedMethodName(programClass1.getDottedClassName(), text, BeanPropertyXmlHandler.GETTER_DESCRIPTOR, 8);
        if (value != null && !value.equals(text)) {
            observableHolder.setValue(value);
        }
    }

    @Override
    public void handleQualifiedClassTag(Object xmlElementNode2,
            ProgramClass programClass1) throws ZKMException, IOException {
        XmlElementNode xmlElementNode = (XmlElementNode) xmlElementNode2;
        xmlElementNode.getTagName();
        xmlElementNode.setTagName(programClass1.getDottedClassName());
    }

    @Override
    public boolean handleControllerFieldId(XmlElementNode xmlElementNode, ProgramClass programClass1,
            ClassFileBase classFileBase, Object context, String text,
            ObservableHolder observableHolder) throws ZKMException, IOException {
        xmlElementNode.getTagName();
        String renamedTypedFieldName = this.fxmlUpdater.getRenamedTypedFieldName(programClass1, classFileBase, text);
        if (renamedTypedFieldName != null && !renamedTypedFieldName.equals(text)) {
            observableHolder.setValue(renamedTypedFieldName);
        }

        return renamedTypedFieldName != null;
    }

    @Override
    public void handleResolvedClassElement(Object context, Object context2) {}

    @Override
    public void handleStaticPropertyAttribute(XmlElementNode xmlElementNode, ProgramClass programClass1, String text,
            Object context, String text2) throws ZKMException, IOException {
        String text3 = (String) context;
        xmlElementNode.getTagName();
        ObservableHolder observableHolder = new ObservableHolder(text2);
        String text4 = (String) ZKMUtils.mapOrSelf(programClass1.getClassName(), FxmlFileUpdater.getOriginalClassNames(this.fxmlUpdater));
        this.fxmlUpdater.resolveRenamedPropertyName(programClass1.getDottedClassName(), text4, text2, observableHolder);
        if (!((String) observableHolder.getValue()).equals(text2) || !programClass1.getClassName().equals(text4)) {
            String text5 = ZKMUtils.concatStrings(
                    new String[]{
                            text3.indexOf(46) == -1 ? programClass1.getSimpleName() : programClass1.getDottedClassName(), ".", (String) observableHolder.getValue()
                    }
            );
            xmlElementNode.renameAttribute(text, text5);
        }
    }

    @Override
    public void handleSimpleClassTag(Object xmlElementNode2,
            ProgramClass programClass1) throws ZKMException, IOException {
        XmlElementNode xmlElementNode = (XmlElementNode) xmlElementNode2;
        xmlElementNode.getTagName();
        xmlElementNode.setTagName(programClass1.getSimpleName());
    }

    @Override
    public boolean handleControllerEventHandler(XmlElementNode xmlElementNode, ProgramClass programClass1,
            Object context, String text, ObservableHolder observableHolder) throws ZKMException, IOException {
        xmlElementNode.getTagName();
        String text2 = this.fxmlUpdater
                .lookupRenamedMethodName(programClass1.getDottedClassName(), text, FxmlFileUpdater.getHandlerSignatureFilter(this.fxmlUpdater), 0);
        if (text2 != null && !text2.equals(text)) {
            String value = ZKMUtils.concatStrings(new String[]{String.valueOf('#'), text2});
            observableHolder.setValue(value);
        }

        return text2 != null;
    }

    @Override
    public void handleResourceLocation(Object context, Object observableHolder2) throws ZKMException, IOException {
        ObservableHolder observableHolder = (ObservableHolder) observableHolder2;
        FxmlFileUpdater.getEntryName(this.fxmlUpdater);
        String parentPath = ZKMFileUtils.getParentPath(
                this.fxmlUpdater.resourcePathTranslator.translateResourcePath(FxmlFileUpdater.getEntryPathName(this.fxmlUpdater))
        );
        FxmlFileUpdater fxmlFileUpdater;
        if (parentPath == null) {
            parentPath = "";
            fxmlFileUpdater = this.fxmlUpdater;
        } else {
            fxmlFileUpdater = this.fxmlUpdater;
        }

        String parentPath2 = ZKMFileUtils.getParentPath(FxmlFileUpdater.getOriginalEntryName(fxmlFileUpdater));
        if (parentPath2 == null) {
            parentPath2 = "";
        }

        String text = ((String) context).substring(1);
        String text2 = ZKMFileUtils.resolveAgainstBase(text, parentPath2);
        int index = text2.indexOf(58);
        if (index > -1) {
            if (index < text2.length() - 1) {
                text2 = text2.substring(index + 1);
                fxmlFileUpdater = this.fxmlUpdater;
            } else {
                fxmlFileUpdater = this.fxmlUpdater;
            }
        } else {
            fxmlFileUpdater = this.fxmlUpdater;
        }

        String text3 = fxmlFileUpdater.resourcePathTranslator.translateResourcePath(text2);
        String text4 = text3;
        if (text.charAt(0) != '/') {
            text4 = ZKMFileUtils.computeRelativePath(parentPath, text3);
        }

        if (!text4.equals(text)) {
            observableHolder.setValue('@' + text4);
        }
    }

    @Override
    public void handlePropertyTag(XmlElementNode xmlElementNode,
            ProgramClass programClass1) throws ZKMException, IOException {
        String tagName = xmlElementNode.getTagName();
        ObservableHolder observableHolder = new ObservableHolder(tagName);
        this.fxmlUpdater
                .resolveRenamedPropertyName(
                        programClass1.getDottedClassName(),
                        (String) ZKMUtils.mapOrSelf(programClass1.getClassName(), FxmlFileUpdater.getOriginalClassNames(this.fxmlUpdater)),
                        tagName,
                        observableHolder
                );
        if (!((String) observableHolder.getValue()).equals(tagName)) {
            xmlElementNode.setTagName((String) observableHolder.getValue());
        }
    }

    @Override
    public void handleControllerAttribute(Object context, Object programClass, Object context2,
            Object observableHolder) throws ZKMException, IOException {
        ProgramClass programClass1 = (ProgramClass) programClass;
        ((ObservableHolder) observableHolder).setValue(programClass1.getDottedClassName());
    }

    @Override
    public void reportWarning(Object context, Object context2) {
        String text = (String) context2;
        String text2 = (String) context;
        this.fxmlUpdater.messageReporter.reportWarning(text2, text);
    }

    @Override
    public void handleStaticPropertyTag(XmlElementNode xmlElementNode, ProgramClass programClass1, Object context,
            String text) throws ZKMException, IOException {
        String renamedFieldName = this.fxmlUpdater.getRenamedFieldName(programClass1.getClassName(), text);
        if (!programClass1.getSimpleName().equals(context) || !text.equals(renamedFieldName)) {
            String tagName = ZKMUtils.concatStrings(new String[]{programClass1.getSimpleName(), ".", renamedFieldName});
            xmlElementNode.setTagName(tagName);
        }
    }

    @Override
    public boolean handleAnnotatedEventHandler(XmlElementNode xmlElementNode, Object context, String text,
            ObservableHolder observableHolder) throws ZKMException, IOException {
        xmlElementNode.getTagName();
        ObservableHolder observableHolder1 = new ObservableHolder();
        String text2 = this.fxmlUpdater.resolveRenamedMethodByName(text, FxmlFileUpdater.getHandlerSignatureFilter(this.fxmlUpdater), observableHolder1);
        if (text2 != null && !text2.equals(text)) {
            String value = ZKMUtils.concatStrings(new String[]{String.valueOf('#'), text2});
            observableHolder.setValue(value);
        }

        return text2 != null;
    }

    @Override
    public boolean handleAnnotatedFieldId(XmlElementNode xmlElementNode, ClassFileBase classFileBase, Object context,
            String text, ObservableHolder observableHolder) throws ZKMException, IOException {
        xmlElementNode.getTagName();
        ObservableHolder observableHolder1 = new ObservableHolder();
        String value = this.fxmlUpdater.resolveRenamedFieldName(classFileBase, text, observableHolder1);
        if (value != null && !value.equals(text)) {
            observableHolder.setValue(value);
        }

        return value != null;
    }

    @Override
    public void handlePropertyAttribute(XmlElementNode xmlElementNode, ProgramClass programClass1,
            String text) throws ZKMException, IOException {
        xmlElementNode.getTagName();
        ObservableHolder observableHolder = new ObservableHolder(text);
        this.fxmlUpdater
                .resolveRenamedPropertyName(
                        programClass1.getDottedClassName(),
                        (String) ZKMUtils.mapOrSelf(programClass1.getClassName(), FxmlFileUpdater.getOriginalClassNames(this.fxmlUpdater)),
                        text,
                        observableHolder
                );
        if (!((String) observableHolder.getValue()).equals(text)) {
            xmlElementNode.renameAttribute(text, (String) observableHolder.getValue());
        }
    }

    @Override
    public void handleConstantAttribute(Object context, ProgramClass programClass1, Object context2,
            ObservableHolder observableHolder) throws ZKMException, IOException {
        String text = (String) observableHolder.getValue();
        String renamedFieldName = this.fxmlUpdater.getRenamedFieldName(programClass1.getDottedClassName(), text);
        if (!renamedFieldName.equals(text)) {
            observableHolder.setValue(renamedFieldName);
        }
    }
}
