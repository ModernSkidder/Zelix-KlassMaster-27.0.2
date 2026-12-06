package com.zelix.klassmaster.xml;

import com.zelix.klassmaster.classfile.ClassFileBase;
import com.zelix.klassmaster.classfile.ProgramClass;
import com.zelix.klassmaster.classfile.hierarchy.ClassMemberLookup;
import com.zelix.klassmaster.classfile.hierarchy.ClassResolver;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.log.MessageReporter;
import com.zelix.klassmaster.util.*;

import java.io.IOException;
import java.util.*;

public class FxmlFileUpdater extends BeanPropertyXmlHandler {
    public final JavaFxHandlerSignatureFilter handlerSignatureFilter;
    public XmlClassReferenceHandler referenceHandler;
    public ProgramClass controllerClass;
    public Set wildcardImportPackages = ZKMUtils.createHashSet();
    public Set importedClassNames = ZKMUtils.createHashSet();
    public Map elementClasses = ZKMUtils.createHashMap();
    public Map resolvedClassCache = ZKMUtils.createHashMap();
    public Map elementsById = ZKMUtils.createHashMap();
    public String fxNamespacePrefix = "fx:";
    public EnumerableMap originalClassNames;

    public FxmlFileUpdater(String text, EnumerableMap enumerableMap, EnumerableMap enumerableMap1,
            ReadOnlyMultiMap readOnlyMultiMap, ReadOnlyMultiMap readOnlyMultiMap1,
            ResourcePathTranslator resourcePathTranslator1, ClassMemberLookup classMemberLookup1,
            ClassResolver classResolver1, MessageReporter messageReporter1) {
        super(text, enumerableMap, readOnlyMultiMap, readOnlyMultiMap1, resourcePathTranslator1, classMemberLookup1, classResolver1, messageReporter1);
        this.originalClassNames = enumerableMap1;
        this.handlerSignatureFilter = new JavaFxHandlerSignatureFilter(classMemberLookup1, messageReporter1);
    }

    public FxmlFileUpdater(String text, ClassMemberLookup classMemberLookup1, ClassResolver classResolver1,
            MessageReporter messageReporter1) {
        super(text, classMemberLookup1, classResolver1, messageReporter1);
        this.handlerSignatureFilter = new JavaFxHandlerSignatureFilter(classMemberLookup1, messageReporter1);
    }

    public static EnumerableMap getOriginalClassNames(FxmlFileUpdater fxmlFileUpdater) {
        return fxmlFileUpdater.originalClassNames;
    }

    public static JavaFxHandlerSignatureFilter getHandlerSignatureFilter(FxmlFileUpdater fxmlFileUpdater) {
        return fxmlFileUpdater.handlerSignatureFilter;
    }

    public static String getEntryName(FxmlFileUpdater fxmlFileUpdater) {
        return fxmlFileUpdater.entryName;
    }

    public static String getOriginalEntryName(FxmlFileUpdater fxmlFileUpdater) {
        return fxmlFileUpdater.entryName;
    }

    public static String getEntryPathName(FxmlFileUpdater fxmlFileUpdater) {
        return fxmlFileUpdater.entryName;
    }

    public static String getResourceName(FxmlFileUpdater fxmlFileUpdater) {
        return fxmlFileUpdater.resourceName;
    }

    public ClassFileBase resolveImportedClass(String text) throws ZKMException, IOException {
        ClassFileBase classFileBase = (ClassFileBase) this.resolvedClassCache.get(text);
        if (classFileBase != null) {
            return classFileBase;
        }

        classFileBase = this.resolveClass(text);
        if (classFileBase != null) {
            this.resolvedClassCache.put(text, classFileBase);
            return classFileBase;
        }

        Iterator iterator = this.importedClassNames.iterator();

        while (iterator.hasNext()) {
            String text2 = (String) iterator.next();
            if (text2.endsWith(text) && text2.charAt(text2.length() - text.length() - 1) == '/') {
                classFileBase = this.resolveClass(text2);
                if (classFileBase != null) {
                    this.resolvedClassCache.put(text, classFileBase);
                    return classFileBase;
                }
            }
        }

        StringBuilder stringBuilder = new StringBuilder();
        Iterator iterator1 = this.wildcardImportPackages.iterator();

        while (iterator1.hasNext()) {
            String text3 = (String) iterator1.next();
            stringBuilder.setLength(0);
            stringBuilder.append(text3);
            stringBuilder.append(text);
            classFileBase = this.resolveClass(stringBuilder.toString());
            if (classFileBase != null) {
                this.resolvedClassCache.put(text, classFileBase);
                return classFileBase;
            }
        }

        return null;
    }

    @Override
    public void analyzeElement(XmlElementNode xmlElementNode, Map map1, Object map, Object map2,
            Object twoKeyMap) throws ZKMException, IOException {
        if (this.referenceHandler == null) {
            this.referenceHandler = new FxmlReferenceHandler(this, map1, (Map) map, (Map) map2, (TwoKeyMap) twoKeyMap);
        }

        this.processElement(xmlElementNode);
    }

    public void processElement(XmlElementNode xmlElementNode) throws ZKMException, IOException {
        String tagName = xmlElementNode.getTagName();
        String openElementName = this.getOpenElementName(1);
        if (openElementName == null) {
            this.detectFxNamespacePrefix(xmlElementNode);
            ObservableHolder observableHolder = new ObservableHolder();
            String text = this.findControllerClassName(xmlElementNode, observableHolder);
            if (text != null) {
                this.controllerClass = this.findProgramClass(text);
                if (this.controllerClass != null) {
                    ObservableHolder observableHolder1 = xmlElementNode.getAttributeValue((String) observableHolder.getValue());
                    this.referenceHandler.handleControllerAttribute(xmlElementNode, this.controllerClass, (String) observableHolder.getValue(), observableHolder1);
                }
            }
        }

        ClassFileBase classFileBase = null;
        int index = tagName.indexOf(46);
        int index2 = tagName.lastIndexOf(46);
        if (tagName.startsWith(this.fxNamespacePrefix)) {
            String text2 = tagName.substring(tagName.indexOf(58) + 1);
            if (text2.equals("root")) {
                ObservableHolder observableHolder2 = xmlElementNode.getAttributeValue("type");
                if (observableHolder2 != null) {
                    String text3 = (String) observableHolder2.getValue();
                    if (text3 != null && text3.length() > 0) {
                        if (text3.indexOf(46) > 0) {
                            classFileBase = this.resolveClass(text3);
                        } else {
                            classFileBase = this.resolveImportedClass(text3);
                        }
                    }
                }
            } else {
                label127:
                {
                    XmlElementNode xmlElementNode2;
                    String text4;
                    if (!text2.equals("reference")) {
                        if (!text2.equals("copy")) {
                            if (text2.equals("script")) {
                                this.referenceHandler
                                        .reportWarning(
                                                "WARNING:", "FXML file '" + super.resourceName + "' contains the '" + tagName + "' tag. Its contents will not be changed."
                                        );
                            } else if (text2.equals("include")) {}
                            break label127;
                        }

                        xmlElementNode2 = xmlElementNode;
                        text4 = "source";
                    } else {
                        xmlElementNode2 = xmlElementNode;
                        text4 = "source";
                    }

                    String text5 = text4;
                    ObservableHolder observableHolder3 = xmlElementNode2.getAttributeValue(text5);
                    String text6 = (String) observableHolder3.getValue();
                    if (text6 != null && text6.length() > 0) {
                        XmlElementNode xmlElementNode1 = (XmlElementNode) this.elementsById.get(text6);
                        if (xmlElementNode1 != null) {
                            classFileBase = (ClassFileBase) this.elementClasses.get(xmlElementNode1);
                        }
                    }
                }
            }
        } else if (index > 0 && index2 < tagName.length() - 1) {
            if (Character.isUpperCase(tagName.charAt(0)) && index == index2 && Character.isLowerCase(tagName.charAt(index + 1))) {
                String text7 = tagName.substring(0, index);
                classFileBase = this.resolveImportedClass(text7);
                if (classFileBase != null && classFileBase.isProgramClass()) {
                    String text8 = tagName.substring(index + 1);
                    this.referenceHandler.handleStaticPropertyTag(xmlElementNode, (ProgramClass) classFileBase, text7, text8);
                }
            } else {
                classFileBase = this.resolveClass(tagName);
                if (classFileBase != null && classFileBase.isProgramClass()) {
                    this.referenceHandler.handleQualifiedClassTag(xmlElementNode, (ProgramClass) classFileBase);
                }
            }
        } else if (Character.isUpperCase(tagName.charAt(0))) {
            classFileBase = this.resolveImportedClass(tagName);
            if (classFileBase != null && classFileBase.isProgramClass()) {
                this.referenceHandler.handleSimpleClassTag(xmlElementNode, (ProgramClass) classFileBase);
            }
        } else if (openElementName != null) {
            ClassFileBase classFileBase1 = this.findEnclosingElementClass();
            if (classFileBase1 != null && classFileBase1.isProgramClass()) {
                this.referenceHandler.handlePropertyTag(xmlElementNode, (ProgramClass) classFileBase1);
            }
        }

        if (classFileBase != null) {
            this.elementClasses.put(xmlElementNode, classFileBase);
            if (classFileBase.isProgramClass()) {
                this.referenceHandler.handleResolvedClassElement(xmlElementNode, (ProgramClass) classFileBase);
            }

            Enumeration enumeration = xmlElementNode.getAttributeNames();

            while (enumeration.hasMoreElements()) {
                String text9 = (String) enumeration.nextElement();
                ObservableHolder observableHolder4 = xmlElementNode.getAttributeValue(text9);
                String text10 = (String) observableHolder4.getValue();
                if (text9.startsWith(this.fxNamespacePrefix)) {
                    String text11 = text9.substring(text9.indexOf(58) + 1);
                    if (text11.equals("id")) {
                        this.elementsById.put(text11, xmlElementNode);
                        if (classFileBase != null) {
                            this.processIdAttribute(xmlElementNode, classFileBase, text9, text10, observableHolder4);
                        }
                    } else if (text11.equals("constant")) {
                        if (classFileBase.isProgramClass()) {
                            this.referenceHandler.handleConstantAttribute(xmlElementNode, (ProgramClass) classFileBase, text9, observableHolder4);
                        }
                    } else if (text11.equals("factory") && classFileBase.isProgramClass()) {
                        this.referenceHandler.handleFactoryAttribute(xmlElementNode, (ProgramClass) classFileBase, text9, observableHolder4);
                    }
                } else if (text9.indexOf(46) > -1) {
                    this.processStaticPropertyAttribute(xmlElementNode, text9);
                } else {
                    if (classFileBase.isProgramClass()) {
                        this.referenceHandler.handlePropertyAttribute(xmlElementNode, (ProgramClass) classFileBase, text9);
                    }

                    if (text10.length() > 1) {
                        if (text10.charAt(0) == '#') {
                            this.processEventHandlerAttribute(xmlElementNode, text9, text10, observableHolder4);
                        } else if (text10.charAt(0) == '@') {
                            this.referenceHandler.handleResourceLocation(text10, observableHolder4);
                        } else if (text10.charAt(0) == '$') {}
                    }
                }
            }
        }
    }

    public void processIdAttribute(XmlElementNode xmlElementNode, ClassFileBase classFileBase, String text,
            String text2, ObservableHolder observableHolder) throws ZKMException, IOException {
        boolean flag = false;
        if (this.controllerClass != null) {
            flag = this.referenceHandler.handleControllerFieldId(xmlElementNode, this.controllerClass, classFileBase, text, text2, observableHolder);
        }

        if (!flag) {
            this.referenceHandler.handleAnnotatedFieldId(xmlElementNode, classFileBase, text, text2, observableHolder);
        }
    }

    @Override
    public final void analyzeProcessingInstruction(Object context) {
        String text = (String) context;
        if (text.startsWith("import")) {
            this.processImport(text, false);
        }
    }

    public void processStaticPropertyAttribute(XmlElementNode xmlElementNode,
            String text) throws ZKMException, IOException {
        int index = text.indexOf(46);
        int index2 = text.lastIndexOf(46);
        if (index > 0 && index2 < text.length() - 1) {
            String text2 = text.substring(0, index2);
            ClassFileBase classFileBase;
            if (text2.indexOf(46) == -1) {
                classFileBase = this.resolveImportedClass(text2);
            } else {
                classFileBase = this.resolveClass(text2);
            }

            if (classFileBase != null && classFileBase.isProgramClass()) {
                String text3 = text.substring(index2 + 1);
                this.referenceHandler.handleStaticPropertyAttribute(xmlElementNode, (ProgramClass) classFileBase, text, text2, text3);
            }
        }
    }

    public String processImport(String text, boolean flag) {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("import");
        stringBuilder.append(' ');
        String renamedClassName = text.substring("import".length()).trim();
        if (renamedClassName.indexOf(42) > -1) {
            int value = renamedClassName.lastIndexOf(46);
            this.wildcardImportPackages.add(renamedClassName.substring(0, value + 1).replace('.', '/'));
            if (flag) {
                String text2 = this.renameDirectoryPath(renamedClassName.substring(0, value));
                renamedClassName = text2 + ".*";
            }
        } else {
            this.importedClassNames.add(renamedClassName.replace('.', '/'));
            if (flag) {
                renamedClassName = this.getRenamedClassName(renamedClassName);
            }
        }

        stringBuilder.append(renamedClassName);
        return stringBuilder.toString();
    }

    public String findControllerClassName(XmlElementNode xmlElementNode,
            ObservableHolder observableHolder) throws ZKMException, IOException {
        String value = this.fxNamespacePrefix + "controller";
        observableHolder.setValue(value);
        Enumeration enumeration = xmlElementNode.getAttributeNames();

        while (enumeration.hasMoreElements()) {
            String text = (String) enumeration.nextElement();
            if (text.equals(value)) {
                return (String) xmlElementNode.getAttributeValue(text).getValue();
            }
        }

        return null;
    }

    public void processEventHandlerAttribute(XmlElementNode xmlElementNode, String text, String text2,
            ObservableHolder observableHolder) throws ZKMException, IOException {
        String text3 = text2.substring(1);
        boolean flag = false;
        if (this.controllerClass != null) {
            flag = this.referenceHandler.handleControllerEventHandler(xmlElementNode, this.controllerClass, text, text3, observableHolder);
        }

        if (!flag) {
            this.referenceHandler.handleAnnotatedEventHandler(xmlElementNode, text, text3, observableHolder);
        }
    }

    @Override
    public void rewriteElement(Object xmlElementNode2, Object list) throws ZKMException, IOException {
        XmlElementNode xmlElementNode = (XmlElementNode) xmlElementNode2;
        if (this.referenceHandler == null) {
            this.referenceHandler = new FxmlNameResolver(this);
        }

        this.processElement(xmlElementNode);
        ((List) list).add(xmlElementNode);
    }

    public ClassFileBase findEnclosingElementClass() {
        int index = 1;

        XmlElementNode xmlElementNode;
        do {
            xmlElementNode = this.getOpenElement(index);
            if (xmlElementNode != null) {
                ClassFileBase classFileBase = (ClassFileBase) this.elementClasses.get(xmlElementNode);
                if (classFileBase != null) {
                    return classFileBase;
                }
            }

            index++;
        } while (xmlElementNode != null);

        return null;
    }

    public boolean detectFxNamespacePrefix(XmlElementNode xmlElementNode) {
        boolean flag = false;
        Enumeration enumeration = xmlElementNode.getAttributeNames();

        while (enumeration.hasMoreElements()) {
            String text = (String) enumeration.nextElement();
            if (text.startsWith("xmlns")) {
                int index = text.indexOf(58);
                if (index > 0 && index < text.length() - 1 && ((String) xmlElementNode.getAttributeValue(text).getValue()).equalsIgnoreCase("http://javafx.com/fxml")) {
                    this.fxNamespacePrefix = text.substring(index + 1) + ':';
                    flag = true;
                }
            }
        }

        return flag;
    }

    @Override
    public void rewriteProcessingInstruction(Object context, List list1) {
        String text = (String) context;
        if (text.startsWith("import")) {
            text = this.processImport(text, true);
        }

        list1.add(text);
    }
}
