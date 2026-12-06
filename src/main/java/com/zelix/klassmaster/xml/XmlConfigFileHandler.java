package com.zelix.klassmaster.xml;

import com.zelix.klassmaster.classfile.*;
import com.zelix.klassmaster.classfile.hierarchy.ClassHierarchyNode;
import com.zelix.klassmaster.classfile.hierarchy.ClassMemberLookup;
import com.zelix.klassmaster.classfile.hierarchy.ClassResolver;
import com.zelix.klassmaster.config.HiddenOptionFlags;
import com.zelix.klassmaster.exceptions.ClassFileLoadException;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.log.MessageReporter;
import com.zelix.klassmaster.util.*;

import java.io.IOException;
import java.util.*;
import java.util.Map.Entry;

public abstract class XmlConfigFileHandler extends XmlResourceParserBase {
    private static boolean predicateFlag;

    static {
        setPredicateFlag();
    }

    public final ClassMemberLookup classMemberLookup;
    public final ClassResolver classResolver;
    public final MessageReporter messageReporter;
    public TwoKeyMap methodsByOriginalName;
    public TwoKeyMap fieldsByOriginalSignature;
    public EnumerableMap classRenameMap;
    public ReadOnlyMultiMap fieldRenameMap;
    public ReadOnlyMultiMap methodRenameMap;
    public ResourcePathTranslator resourcePathTranslator;

    public XmlConfigFileHandler(String text, EnumerableMap enumerableMap, ReadOnlyMultiMap readOnlyMultiMap,
            ReadOnlyMultiMap readOnlyMultiMap1, ResourcePathTranslator resourcePathTranslator1,
            ClassMemberLookup classMemberLookup1, ClassResolver classResolver1, MessageReporter messageReporter1) {
        super(text);
        this.classRenameMap = enumerableMap;
        this.fieldRenameMap = readOnlyMultiMap;
        this.methodRenameMap = readOnlyMultiMap1;
        this.resourcePathTranslator = resourcePathTranslator1;
        this.classMemberLookup = classMemberLookup1;
        this.classResolver = classResolver1;
        this.messageReporter = messageReporter1;
    }

    public XmlConfigFileHandler(String text, ClassMemberLookup classMemberLookup1, ClassResolver classResolver1,
            MessageReporter messageReporter1) {
        super(text);
        this.classMemberLookup = classMemberLookup1;
        this.classResolver = classResolver1;
        this.messageReporter = messageReporter1;
    }

    public static boolean getPredicateFlag() {
        return predicateFlag;
    }

    public static void setPredicateFlag() {
        predicateFlag = false;
    }

    public static String buildAccessorName(String text, String text2) {
        StringBuilder stringBuilder = new StringBuilder(text.length() + text2.length());
        stringBuilder.append(text);
        char character = text2.charAt(0);
        if (!Character.isLowerCase(character) || text2.length() != 1 && Character.isUpperCase(text2.charAt(1))) {
            stringBuilder.append(text2);
        } else {
            stringBuilder.append(Character.toUpperCase(character));
            stringBuilder.append(text2.substring(1));
        }

        return stringBuilder.toString();
    }

    public static XmlConfigFileType detectConfigFileType(String text, String text2) {
        String text3 = text.toLowerCase();
        String text4 = XmlResourceParserBase.extractDoctype(text2);
        String text5 = XmlResourceParserBase.extractSchemaLocation(text2);
        if (text.equalsIgnoreCase("META-INF/ejb-jar.xml")) {
            return XmlConfigFileType.EJB_JAR;
        }

        if (text.equalsIgnoreCase("META-INF/application.xml")) {
            return XmlConfigFileType.APPLICATION;
        }

        if (text.equalsIgnoreCase("META-INF/application-client.xml")) {
            return XmlConfigFileType.CLIENT;
        }

        if (text.equalsIgnoreCase("WEB-INF/web.xml")) {
            return XmlConfigFileType.WEB;
        }

        XmlConfigFileType xmlConfigFileType;
        if (text4.indexOf("spring-beans") <= -1) {
            if (text5.indexOf("spring-beans") <= -1) {
                String text6;
                String text7;
                if (text3.endsWith(".hbm.xml")) {
                    if (text4.indexOf("hibernate-mapping") > -1) {
                        return XmlConfigFileType.HIBERNATE;
                    }

                    if (text5.indexOf("hibernate-mapping") > -1) {
                        return XmlConfigFileType.HIBERNATE;
                    }

                    text6 = text3;
                    text7 = "androidmanifest.xml";
                } else {
                    text6 = text3;
                    text7 = "androidmanifest.xml";
                }

                String text8;
                if (text6.endsWith(text7)) {
                    if (text2.indexOf("xmlns:android") > -1) {
                        return XmlConfigFileType.ANDROID;
                    }

                    text8 = text2;
                    text7 = "ibatis";
                } else {
                    text8 = text2;
                    text7 = "ibatis";
                }

                if (text8.indexOf(text7) > -1 && text4.indexOf("sql-map") > -1) {
                    return XmlConfigFileType.IBATIS;
                }

                if (text3.endsWith(".tld")) {
                    return XmlConfigFileType.TAGLIB;
                }

                if (text3.endsWith(".fxml")) {
                    return XmlConfigFileType.FXML;
                }

                if (text3.endsWith(".e4xmi")) {
                    return XmlConfigFileType.E4XMI;
                }

                if (text2.toLowerCase().indexOf("http://www.osgi.org/xmlns/blueprint") > -1) {
                    return XmlConfigFileType.BLUEPRINT;
                }

                return XmlConfigFileType.GENERIC;
            }

            xmlConfigFileType = XmlConfigFileType.SPRING;
        } else {
            xmlConfigFileType = XmlConfigFileType.SPRING;
        }

        return xmlConfigFileType;
    }

    public static boolean alwaysTrue() {
        return true;
    }

    public static XmlContentHandler createAnalysisHandler(String text, String text2,
            ResourceFileIndex resourceFileIndex1, ClassMemberLookup classMemberLookup1, ClassResolver classResolver1,
            MessageReporter messageReporter1) {
        XmlConfigFileType xmlConfigFileType = detectConfigFileType(text, text2);
        switch (XmlDescriptorTypeSwitchMap.CONFIG_FILE_TYPE_SWITCH[xmlConfigFileType.ordinal()]) {
            case 1:
                return new EjbJarXmlHandler(text, classMemberLookup1, classResolver1, messageReporter1);
            case 2:
                return new ApplicationXmlHandler(text, classMemberLookup1, classResolver1, messageReporter1);
            case 3:
                return new AppClientXmlHandler(text, classMemberLookup1, classResolver1, messageReporter1);
            case 4:
                return new WebXmlReferenceHandler(text, classMemberLookup1, classResolver1, messageReporter1);
            case 5:
                return new SpringBeansXmlHandler(text, resourceFileIndex1, classMemberLookup1, classResolver1, messageReporter1);
            case 6:
                return new HibernateMappingHandler(text, classMemberLookup1, classResolver1, messageReporter1);
            case 7:
                return new AndroidManifestXmlHandler(text, classMemberLookup1, classResolver1, messageReporter1);
            case 8:
                return new IbatisXmlHandler(text, classMemberLookup1, classResolver1, messageReporter1);
            case 9:
                return new TaglibXmlUpdater(text, classMemberLookup1, classResolver1, messageReporter1);
            case 10:
                return new FxmlFileUpdater(text, classMemberLookup1, classResolver1, messageReporter1);
            case 11:
                return new E4XmiXmlHandler(text, classMemberLookup1, classResolver1, messageReporter1);
            case 12:
                return new SpringXmlUpdater(text, classMemberLookup1, classResolver1, messageReporter1);
            case 13:
                return new GenericXmlFileHandler(text, classMemberLookup1, classResolver1, messageReporter1);
            default:
                return new GenericXmlFileHandler(text, classMemberLookup1, classResolver1, messageReporter1);
        }
    }

    public static XmlContentHandler createUpdateHandler(String text, String text2, EnumerableMap enumerableMap,
            EnumerableMap enumerableMap1, ReadOnlyMultiMap readOnlyMultiMap, ReadOnlyMultiMap readOnlyMultiMap1,
            ResourcePathTranslator resourcePathTranslator1, ResourceFileIndex resourceFileIndex1,
            ClassMemberLookup classMemberLookup1, ClassResolver classResolver1, MessageReporter messageReporter1) {
        XmlConfigFileType xmlConfigFileType = detectConfigFileType(text, text2);
        switch (XmlDescriptorTypeSwitchMap.CONFIG_FILE_TYPE_SWITCH[xmlConfigFileType.ordinal()]) {
            case 1:
                return new EjbJarXmlHandler(
                        text, enumerableMap, readOnlyMultiMap, readOnlyMultiMap1, resourcePathTranslator1, classMemberLookup1, classResolver1, messageReporter1
                );
            case 2:
                return new ApplicationXmlHandler(
                        text, enumerableMap, readOnlyMultiMap, readOnlyMultiMap1, resourcePathTranslator1, classMemberLookup1, classResolver1, messageReporter1
                );
            case 3:
                return new AppClientXmlHandler(
                        text, enumerableMap, readOnlyMultiMap, readOnlyMultiMap1, resourcePathTranslator1, classMemberLookup1, classResolver1, messageReporter1
                );
            case 4:
                return new WebXmlReferenceHandler(
                        text, enumerableMap, readOnlyMultiMap, readOnlyMultiMap1, resourcePathTranslator1, classMemberLookup1, classResolver1, messageReporter1
                );
            case 5:
                return new SpringBeansXmlHandler(
                        text,
                        enumerableMap,
                        readOnlyMultiMap,
                        readOnlyMultiMap1,
                        resourcePathTranslator1,
                        resourceFileIndex1,
                        classMemberLookup1,
                        classResolver1,
                        messageReporter1
                );
            case 6:
                return new HibernateMappingHandler(
                        text, enumerableMap, readOnlyMultiMap, readOnlyMultiMap1, resourcePathTranslator1, classMemberLookup1, classResolver1, messageReporter1
                );
            case 7:
                return new AndroidManifestXmlHandler(
                        text, enumerableMap, readOnlyMultiMap, readOnlyMultiMap1, resourcePathTranslator1, classMemberLookup1, classResolver1, messageReporter1
                );
            case 8:
                return new IbatisXmlHandler(
                        text, enumerableMap, readOnlyMultiMap, readOnlyMultiMap1, resourcePathTranslator1, classMemberLookup1, classResolver1, messageReporter1
                );
            case 9:
                return new TaglibXmlUpdater(
                        text, enumerableMap, readOnlyMultiMap, readOnlyMultiMap1, resourcePathTranslator1, classMemberLookup1, classResolver1, messageReporter1
                );
            case 10:
                return new FxmlFileUpdater(
                        text,
                        enumerableMap,
                        enumerableMap1,
                        readOnlyMultiMap,
                        readOnlyMultiMap1,
                        resourcePathTranslator1,
                        classMemberLookup1,
                        classResolver1,
                        messageReporter1
                );
            case 11:
                return new E4XmiXmlHandler(
                        text, enumerableMap, readOnlyMultiMap, readOnlyMultiMap1, resourcePathTranslator1, classMemberLookup1, classResolver1, messageReporter1
                );
            case 12:
                return new SpringXmlUpdater(
                        text, enumerableMap, readOnlyMultiMap, readOnlyMultiMap1, resourcePathTranslator1, classMemberLookup1, classResolver1, messageReporter1
                );
            case 13:
                return new GenericXmlFileHandler(
                        text, enumerableMap, readOnlyMultiMap, readOnlyMultiMap1, resourcePathTranslator1, classMemberLookup1, classResolver1, messageReporter1
                );
            default:
                return new GenericXmlFileHandler(
                        text, enumerableMap, readOnlyMultiMap, readOnlyMultiMap1, resourcePathTranslator1, classMemberLookup1, classResolver1, messageReporter1
                );
        }
    }

    public List findMethodsByOriginalName(Object context) {
        if (this.methodRenameMap == null) {
            return null;
        }

        if (this.methodsByOriginalName == null) {
            this.methodsByOriginalName = new TwoKeyMap();
            Enumeration enumeration = this.methodRenameMap.keys();

            while (enumeration.hasMoreElements()) {
                ClassFileBase classFileBase = (ClassFileBase) enumeration.nextElement();
                EnumerableMap enumerableMap = this.methodRenameMap.getInnerMap(classFileBase);
                Iterator iterator = enumerableMap.entrySet().iterator();

                while (iterator.hasNext()) {
                    Entry entry = (Entry) iterator.next();
                    MethodSignature methodSignature1 = (MethodSignature) entry.getKey();
                    this.methodsByOriginalName.putValue(methodSignature1.getName(), classFileBase, methodSignature1);
                }
            }
        }

        ArrayList arrayList = new ArrayList();
        Map map1 = this.methodsByOriginalName.getInnerMap(context);
        if (map1 != null) {
            Iterator iterator1 = map1.entrySet().iterator();

            while (iterator1.hasNext()) {
                Entry entry1 = (Entry) iterator1.next();
                ClassFileBase classFileBase1 = (ClassFileBase) entry1.getKey();
                MethodSignature methodSignature2 = (MethodSignature) ZKMUtils.multiMapOrSelf(classFileBase1, entry1.getValue(), this.methodRenameMap);
                AbstractMethodInfo abstractMethodInfo = classFileBase1.findMethod(methodSignature2);
                arrayList.add(abstractMethodInfo);
            }
        }

        return arrayList;
    }

    public final void addFieldReferenceByClassName(String text, String text2, Map map1, Object context) {
        for (ClassHierarchyNode classHierarchyNode = ClassHierarchyNode.findNode(ZKMUtils.dotsToSlashes(text));
             classHierarchyNode != null;
             classHierarchyNode = classHierarchyNode.getSuperclassNode()
        ) {
            FieldInfo[] fieldInfos;
            if ((fieldInfos = this.classMemberLookup.findFieldsByName(classHierarchyNode.getClassName(), text2)) != null) {
                for (int i = 0; i < fieldInfos.length; i++) {
                    map1.put(fieldInfos[i], context);
                }
                break;
            }
        }
    }

    public final String resolveRenamedMethodName(String text, String text2, int value,
            ObservableHolder observableHolder, BooleanFlag booleanFlag) throws ZKMException, IOException {
        booleanFlag.setValue(false);
        if (this.methodRenameMap != null) {
            ProgramClass programClass1 = ClassHierarchyNode.findProgramClass(ZKMUtils.dotsToSlashes(text));
            HashMap hashMap = null;

            ArrayList arrayList;
            for (arrayList = new ArrayList();
                 programClass1 != null && arrayList.size() == 0;
                 programClass1 = ClassHierarchyNode.findProgramClass(programClass1.getSuperclassName())
            ) {
                programClass1.getClassName();
                EnumerableMap enumerableMap = this.methodRenameMap.getInnerMap(programClass1);
                if (enumerableMap != null) {
                    hashMap = ZKMUtils.createHashMap(ZKMUtils.getPrimeCapacity(enumerableMap.size()));
                    Enumeration enumeration = enumerableMap.keys();

                    while (enumeration.hasMoreElements()) {
                        MethodSignature methodSignature1 = (MethodSignature) enumeration.nextElement();
                        MethodSignature methodSignature2 = (MethodSignature) enumerableMap.get(methodSignature1);
                        hashMap.put(methodSignature2, methodSignature1);
                        if (methodSignature1.getName().equals(text2) && programClass1.findMethod(methodSignature2).hasAccessFlags(value)) {
                            arrayList.add(methodSignature2);
                        }
                    }
                }
            }

            if (arrayList.size() == 1) {
                return ((MethodSignature) arrayList.get(0)).getName();
            }

            if (arrayList.size() >= 1) {
                HashSet hashSet = ZKMUtils.createHashSet(ZKMUtils.getPrimeCapacity(arrayList.size()));
                ArrayList arrayList1 = new ArrayList(arrayList.size());
                Iterator iterator = arrayList.iterator();

                while (iterator.hasNext()) {
                    MethodSignature methodSignature3 = (MethodSignature) iterator.next();
                    hashSet.add(methodSignature3.getName());
                    arrayList1.add(((MethodSignature) ZKMUtils.mapOrSelf(methodSignature3, hashMap)).formatSignature());
                }

                if (hashSet.size() == 1) {
                    return (String) hashSet.iterator().next();
                }

                booleanFlag.setValue(true);
                observableHolder.setValue(
                        "More than one method in class '"
                                + text
                                + "' or its hierarchy matches method name '"
                                + text2
                                + "' : "
                                + ZKMUtils.toQuotedListString(arrayList1)
                );
                return null;
            }
        }

        return null;
    }

    @Override
    public final void rewriteEmptyElementTag(Object xmlElementNode2, List list1) throws ZKMException, IOException {
        XmlElementNode xmlElementNode = (XmlElementNode) xmlElementNode2;
        super.elementStack.push(xmlElementNode);
        List list2 = list1;
        XmlElementNode xmlElementNode1 = xmlElementNode;
        this.rewriteElement(xmlElementNode1, list2);
        super.elementStack.pop();
    }

    public final boolean addTypedFieldReference(ProgramClass programClass1, ClassFileBase classFileBase, String text,
            Map map1, Object context) {
        FieldSignature fieldSignature = new FieldSignature(text, ZKMUtils.concatStrings(new String[]{"L", classFileBase.getClassName(), ";"}));

        for (ProgramClass programClass2 = programClass1;
             programClass2 != null;
             programClass2 = ClassHierarchyNode.findProgramClass(programClass2.getSuperclassName())
        ) {
            FieldInfo fieldInfo = programClass2.findFieldBySignature(fieldSignature);
            if (fieldInfo != null) {
                map1.put(fieldInfo, context);
                return true;
            }
        }

        return false;
    }

    public final List findMatchingMethods(String text, DescriptorMatcher descriptorMatcher, String text2,
            int value) throws ZKMException, IOException {
        ArrayList arrayList = new ArrayList();
        Enumeration enumeration = this.classMemberLookup.enumerateMethodSignaturesNamed(text);
        if (enumeration != null) {
            while (enumeration.hasMoreElements()) {
                Iterator iterator = ((ProgramClass) enumeration.nextElement()).findMethodsByName(text).iterator();

                while (iterator.hasNext()) {
                    AbstractMethodInfo abstractMethodInfo = (AbstractMethodInfo) iterator.next();
                    if (abstractMethodInfo.hasAccessFlags(value)
                            && descriptorMatcher.matchesDescriptor(abstractMethodInfo.getDescriptor())
                            && (text2 == null || abstractMethodInfo.getAnnotationTypes().contains(text2))) {
                        arrayList.add((MethodInfo) abstractMethodInfo);
                    }
                }
            }
        }

        return arrayList;
    }

    public final String addClassReference(String text, Map map1, ObservableHolder observableHolder,
            Object context) throws ZKMException, IOException {
        String text2 = (String) ZKMUtils.mapOrSelf(ZKMUtils.dotsToSlashes(text), this.classRenameMap);
        ProgramClass programClass1 = ClassHierarchyNode.findProgramClass(text2);
        if (programClass1 != null) {
            map1.put(programClass1, context);
            if (observableHolder != null) {
                observableHolder.setValue(programClass1);
            }
        }

        return ZKMUtils.slashesToDots(text2);
    }

    public final void addClassNameReferences(String text, Map map1, String text2, String text3,
            boolean flag) throws ZKMException, IOException {
        if (text.length() > 3
                && text.indexOf(47) == -1
                && text.indexOf(91) == -1
                && text.indexOf(59) == -1
                && text.indexOf(60) == -1
                && text.indexOf(62) == -1
                && text.indexOf(47) == -1
                && text.lastIndexOf("*") == -1
                && text.indexOf(".") > 0
                && text.lastIndexOf(".") < text.length() - 1) {
            if (!HiddenOptionFlags.NO_COLON_SPLIT_XML_NAMES && text.indexOf(58) > 0) {
                for (String text4 : text.split(":")) {
                    int index = text4.indexOf(46);
                    if (index > 0 && index < text4.length() - 1 && text4.length() > 3) {
                        this.addClassReference(text4, map1, text2);
                    }
                }
            } else if (this.isReferenceAttribute(text3, flag, "class")) {
                this.addClassReference(text, map1, text2);
            }
        }
    }

    public final String lookupRenamedMethodName(String text, Object context, DescriptorMatcher descriptorMatcher,
            int value) throws ZKMException, IOException {
        if (this.methodRenameMap != null) {
            for (ProgramClass programClass1 = ClassHierarchyNode.findProgramClass(ZKMUtils.dotsToSlashes(text));
                 programClass1 != null;
                 programClass1 = ClassHierarchyNode.findProgramClass(programClass1.getSuperclassName())
            ) {
                programClass1.getClassName();
                EnumerableMap enumerableMap = this.methodRenameMap.getInnerMap(programClass1);
                if (enumerableMap != null) {
                    Enumeration enumeration = enumerableMap.keys();

                    while (enumeration.hasMoreElements()) {
                        MethodSignature methodSignature1 = (MethodSignature) enumeration.nextElement();
                        MethodSignature methodSignature2 = (MethodSignature) enumerableMap.get(methodSignature1);
                        if (methodSignature1.getName().equals(context)
                                && descriptorMatcher.matchesDescriptor(methodSignature1.getDescriptor())
                                && programClass1.findMethod(methodSignature2).hasAccessFlags(value)) {
                            return methodSignature2.getName();
                        }
                    }
                }
            }
        }

        return null;
    }

    public final String translateRelativePath(String text, String text2, boolean flag) {
        return this.resourcePathTranslator.translateRelativePath(text, text2, flag);
    }

    public void analyzeElement(XmlElementNode xmlElementNode, Map map1, Object context, Object context2,
            Object context3) throws ZKMException, IOException {
        String text = "'" + super.resourceName + "' '" + xmlElementNode.getTagName() + "' tag '";
        Enumeration enumeration = xmlElementNode.getAttributeNames();

        while (enumeration.hasMoreElements()) {
            String text2 = (String) enumeration.nextElement();
            String text3 = (String) xmlElementNode.getAttributeValue(text2).getValue();
            String text4 = text + text2 + "' attribute";
            this.addClassNameReferences(text3, map1, text4, text2, false);
        }
    }

    public final String getRenamedMethodName(String text, MethodSignature methodSignature1, BooleanFlag booleanFlag) {
        if (this.methodRenameMap != null) {
            for (ProgramClass programClass1 = ClassHierarchyNode.findProgramClass(ZKMUtils.dotsToSlashes(text));
                 programClass1 != null;
                 programClass1 = ClassHierarchyNode.findProgramClass(programClass1.getSuperclassName())
            ) {
                programClass1.getClassName();
                MethodSignature methodSignature2 = (MethodSignature) this.methodRenameMap.getValue(programClass1, methodSignature1);
                if (methodSignature2 != null) {
                    booleanFlag.setValue(true);
                    return methodSignature2.getName();
                }
            }
        }

        booleanFlag.setValue(false);
        return methodSignature1.getName();
    }

    public final ClassFileBase resolveClass(String text) throws ZKMException, IOException {
        String text2 = (String) ZKMUtils.mapOrSelf(ZKMUtils.dotsToSlashes(text), this.classRenameMap);
        ClassFileBase classFileBase = null;

        try {
            classFileBase = this.classResolver.findClassFile(text2);
        } catch (ClassFileLoadException classFileLoadException) {}

        return classFileBase;
    }

    @Override
    public final void analyzeStartTag(XmlElementNode xmlElementNode, Map map1, Map map2, Map map3,
            TwoKeyMap twoKeyMap) throws ZKMException, IOException {
        super.elementStack.push(xmlElementNode);
        this.analyzeElement(xmlElementNode, map1, map2, map3, twoKeyMap);
    }

    public final String getRenamedTypeName(String text) {
        int value = text.indexOf("[]");
        String text2;
        String text3;
        if (value == -1) {
            text2 = "";
            text3 = text;
        } else {
            text2 = text.substring(value);
            text3 = text.substring(0, value);
        }

        return !text3.equals("byte")
                && !text3.equals("short")
                && !text3.equals("char")
                && !text3.equals("int")
                && !text3.equals("long")
                && !text3.equals("float")
                && !text3.equals("double")
                && !text3.equals("boolean")
                ? this.getRenamedClassName(text3) + text2
                : text;
    }

    public final void addMethodReference(String text, MethodSignature methodSignature1, Map map1, Object context) {
        if (text != null) {
            ClassHierarchyNode classHierarchyNode = ClassHierarchyNode.findNode(ZKMUtils.dotsToSlashes(text));

            while (classHierarchyNode != null) {
                ProgramClass programClass1 = classHierarchyNode.getProgramClass();
                ClassHierarchyNode classHierarchyNode1;
                if (programClass1 != null) {
                    MethodInfo methodInfo1 = this.classMemberLookup.findDeclaredMethod(programClass1, methodSignature1);
                    if (methodInfo1 != null) {
                        map1.put(methodInfo1, context);
                        break;
                    }

                    classHierarchyNode1 = classHierarchyNode.getSuperclassNode();
                } else {
                    classHierarchyNode1 = classHierarchyNode.getSuperclassNode();
                }

                classHierarchyNode = classHierarchyNode1;
            }
        }
    }

    public void addTypeReference(String text, Map map1, String text2) throws ZKMException, IOException {
        int value = text.indexOf("[]");
        String text3;
        if (value == -1) {
            text3 = text;
        } else {
            text3 = text.substring(0, value);
        }

        if (!text3.equals("byte")
                && !text3.equals("short")
                && !text3.equals("char")
                && !text3.equals("int")
                && !text3.equals("long")
                && !text3.equals("float")
                && !text3.equals("double")
                && !text3.equals("boolean")) {
            this.addClassReference(text3, map1, text2);
        }
    }

    public final String addClassReference(String text, Map map1, String text2) throws ZKMException, IOException {
        String text3 = text2;
        return this.addClassReference(text, map1, (ObservableHolder) null, text3);
    }

    public final List findFieldsOfType(String text, ClassFileBase classFileBase) {
        ArrayList arrayList = new ArrayList();
        FieldInfo[] fieldInfos = this.classMemberLookup
                .findFieldsBySignature(new FieldSignature(text, ZKMUtils.concatStrings(new String[]{"L", classFileBase.getClassName(), ";"})));
        if (fieldInfos != null) {
            for (FieldInfo fieldInfo : fieldInfos) {
                if (fieldInfo.hasAccessFlags(0) && ("javafx/fxml/FXML" == null || fieldInfo.getAnnotationTypes().contains("javafx/fxml/FXML"))) {
                    arrayList.add(fieldInfo);
                }
            }
        }

        return arrayList;
    }

    public final boolean addMatchingMethodReferences(String text, String text2, Object context,
            DescriptorMatcher descriptorMatcher, String text3, int value, Map map1, Map map2, TwoKeyMap twoKeyMap,
            String text4) throws ZKMException, IOException {
        List list1 = this.findMatchingMethods(text, descriptorMatcher, text3, value);
        Iterator iterator = list1.iterator();

        while (iterator.hasNext()) {
            MethodInfo methodInfo1 = (MethodInfo) iterator.next();
            map2.put(methodInfo1, text4);
            map1.put(methodInfo1.getOwnerProgramClass(), text4);
            if (text2 != null) {
                twoKeyMap.putValue(methodInfo1, text2, context);
            }
        }

        return list1.size() > 0;
    }

    public List findFieldsByOriginalSignature(String text, ClassFileBase classFileBase) {
        if (this.fieldRenameMap == null) {
            return null;
        }

        if (this.fieldsByOriginalSignature == null) {
            this.fieldsByOriginalSignature = new TwoKeyMap();
            Enumeration enumeration = this.fieldRenameMap.keys();

            while (enumeration.hasMoreElements()) {
                ClassFileBase classFileBase1 = (ClassFileBase) enumeration.nextElement();
                EnumerableMap enumerableMap = this.fieldRenameMap.getInnerMap(classFileBase1);
                Iterator iterator = enumerableMap.entrySet().iterator();

                while (iterator.hasNext()) {
                    Entry entry = (Entry) iterator.next();
                    this.fieldsByOriginalSignature.putValue(entry.getKey(), classFileBase1, entry.getValue());
                }
            }
        }

        FieldSignature fieldSignature1 = new FieldSignature(text, ZKMUtils.concatStrings(new String[]{"L", classFileBase.getOriginalClassName(), ";"}));
        ArrayList arrayList = new ArrayList();
        Map map1 = this.fieldsByOriginalSignature.getInnerMap(fieldSignature1);
        if (map1 != null) {
            Iterator iterator1 = map1.entrySet().iterator();

            while (iterator1.hasNext()) {
                Entry entry1 = (Entry) iterator1.next();
                ClassFileBase classFileBase2 = (ClassFileBase) entry1.getKey();
                FieldSignature fieldSignature = (FieldSignature) ZKMUtils.multiMapOrSelf(classFileBase2, entry1.getValue(), this.fieldRenameMap);
                AbstractFieldInfo abstractFieldInfo = classFileBase2.findField(fieldSignature);
                arrayList.add(abstractFieldInfo);
            }
        }

        return arrayList;
    }

    public final String renameDirectoryPath(String text) {
        String text2 = text.replace('.', '/');
        String text3 = this.resourcePathTranslator.renameDirectory(text2);
        return text.indexOf(46) > -1 ? text3.replace('/', '.') : text3;
    }

    @Override
    public void analyzeProcessingInstruction(Object context) {}

    public final boolean addHierarchyMethodReferences(ProgramClass programClass1, String text, String text2,
            Object context, DescriptorMatcher descriptorMatcher, int value, Map map1, TwoKeyMap twoKeyMap,
            Object context2) throws ZKMException, IOException {
        ProgramClass programClass2 = programClass1;
        boolean flag = false;

        while (programClass2 != null) {
            List list1 = programClass2.findMethodsByName(text);
            Iterator iterator = list1.iterator();

            while (iterator.hasNext()) {
                AbstractMethodInfo abstractMethodInfo = (AbstractMethodInfo) iterator.next();
                if (abstractMethodInfo.hasAccessFlags(value) && descriptorMatcher.matchesDescriptor(abstractMethodInfo.getDescriptor())) {
                    flag = true;
                    map1.put((MethodInfo) abstractMethodInfo, context2);
                    if (text2 != null) {
                        twoKeyMap.putValue((MethodInfo) abstractMethodInfo, text2, context);
                    }
                }
            }

            if (list1.size() > 0) {
                break;
            }

            String superclassName = programClass2.getSuperclassName();
            programClass2 = ClassHierarchyNode.findProgramClass(superclassName);
        }

        return flag;
    }

    public final ProgramClass findProgramClass(String text) {
        return ClassHierarchyNode.findProgramClass((String) ZKMUtils.mapOrSelf(ZKMUtils.dotsToSlashes(text), this.classRenameMap));
    }

    @Override
    public final void rewriteStartTag(XmlElementNode xmlElementNode, List list1) throws ZKMException, IOException {
        super.elementStack.push(xmlElementNode);
        List list2 = list1;
        XmlElementNode xmlElementNode1 = xmlElementNode;
        this.rewriteElement(xmlElementNode1, list2);
    }

    public final String getRenamedTypedFieldName(ClassFileBase classFileBase, ClassFileBase classFileBase1, String text) {
        if (this.fieldRenameMap != null) {
            FieldSignature fieldSignature = new FieldSignature(text, ZKMUtils.concatStrings(new String[]{"L", classFileBase1.getOriginalClassName(), ";"}));

            for (ClassFileBase classFileBase2 = classFileBase;
                 classFileBase2 != null;
                 classFileBase2 = ClassHierarchyNode.findProgramClass(classFileBase2.getSuperclassName())
            ) {
                FieldSignature fieldSignature1 = (FieldSignature) this.fieldRenameMap.getValue(classFileBase, fieldSignature);
                if (fieldSignature1 != null) {
                    return fieldSignature1.getName();
                }
            }

            return null;
        }
        return text;
    }

    public final boolean addMatchingFieldReferences(ClassFileBase classFileBase, String text, Map map1, Object context) {
        List list1 = this.findFieldsOfType(text, classFileBase);
        Iterator iterator = list1.iterator();

        while (iterator.hasNext()) {
            FieldInfo fieldInfo = (FieldInfo) iterator.next();
            map1.put(fieldInfo, context);
        }

        return list1.size() > 0;
    }

    public final String getRenamedFieldName(String text, String text2) {
        if (this.fieldRenameMap != null) {
            for (ProgramClass programClass1 = ClassHierarchyNode.findProgramClass(ZKMUtils.dotsToSlashes(text));
                 programClass1 != null;
                 programClass1 = ClassHierarchyNode.findProgramClass(programClass1.getSuperclassName())
            ) {
                programClass1.getClassName();
                EnumerableMap enumerableMap = this.fieldRenameMap.getInnerMap(programClass1);
                if (enumerableMap != null) {
                    HashMap hashMap = ZKMUtils.createHashMap();
                    Enumeration enumeration = enumerableMap.keys();

                    while (enumeration.hasMoreElements()) {
                        FieldSignature fieldSignature = (FieldSignature) enumeration.nextElement();
                        FieldSignature fieldSignature1 = (FieldSignature) enumerableMap.get(fieldSignature);
                        hashMap.put(fieldSignature1, fieldSignature);
                        if (fieldSignature.getName().equals(text2)) {
                            return fieldSignature1.getName();
                        }
                    }
                }
            }
        }

        return text2;
    }

    public final String resolveRenamedMethodByName(String text, DescriptorMatcher descriptorMatcher,
            ObservableHolder observableHolder) throws ZKMException, IOException {
        if (this.methodRenameMap == null) {
            return text;
        }

        ArrayList arrayList = new ArrayList();
        Iterator iterator = this.findMethodsByOriginalName(text).iterator();

        while (iterator.hasNext()) {
            AbstractMethodInfo abstractMethodInfo = (AbstractMethodInfo) iterator.next();
            if (abstractMethodInfo.hasAccessFlags(0)
                    && descriptorMatcher.matchesDescriptor(abstractMethodInfo.getDescriptor())
                    && ("javafx/fxml/FXML" == null || abstractMethodInfo.getAnnotationTypes().contains("javafx/fxml/FXML"))) {
                arrayList.add(abstractMethodInfo);
            }
        }

        int count = arrayList.size();
        if (count == 0) {
            observableHolder.setValue("No method found matching '" + text + "'");
            return null;
        }

        if (count == 1) {
            return ((AbstractMethodInfo) arrayList.get(0)).getSourceName();
        }

        HashSet hashSet = ZKMUtils.createHashSet();
        Iterator iterator1 = arrayList.iterator();

        while (iterator1.hasNext()) {
            AbstractMethodInfo abstractMethodInfo1 = (AbstractMethodInfo) iterator1.next();
            hashSet.add(abstractMethodInfo1.getSourceName());
        }

        if (hashSet.size() == 1) {
            return (String) hashSet.iterator().next();
        }

        observableHolder.setValue("More than one candidate method found matching '" + text + "' : " + ZKMUtils.toQuotedListString(hashSet));
        return null;
    }

    public final String getPropertyNameFromAccessor(String text, String text2, String text3) {
        if (text2.startsWith(text) && text2.length() > text.length()) {
            String text4 = MethodSignature.toPropertyName(text2, text);
            return text3 != null && text4.toUpperCase().equals(text3.toUpperCase()) ? text3 : text4;
        }
        return null;
    }

    public final boolean addHierarchyMethodReferences(ProgramClass programClass1, String text, String text2,
            Object context, DescriptorMatcher descriptorMatcher, Map map1, TwoKeyMap twoKeyMap,
            String text3) throws ZKMException, IOException {
        return this.addHierarchyMethodReferences(programClass1, text, text2, context, descriptorMatcher, 0, map1, twoKeyMap, text3);
    }

    public final String resolveRenamedFieldName(ClassFileBase classFileBase, String text,
            ObservableHolder observableHolder) throws ZKMException, IOException {
        List list1 = this.findFieldsByOriginalSignature(text, classFileBase);
        if (list1 == null) {
            observableHolder.setValue("No field method found matching '" + text + "' (2)");
            return null;
        }

        ArrayList arrayList = new ArrayList();
        Iterator iterator = list1.iterator();

        while (iterator.hasNext()) {
            AbstractFieldInfo abstractFieldInfo = (AbstractFieldInfo) iterator.next();
            if (abstractFieldInfo.hasAccessFlags(0) && ("javafx/fxml/FXML" == null || abstractFieldInfo.getAnnotationTypes().contains("javafx/fxml/FXML"))) {
                arrayList.add(abstractFieldInfo);
            }
        }

        int count = arrayList.size();
        if (count == 0) {
            observableHolder.setValue("No field method found matching '" + text + "' (1)");
            return null;
        }

        if (count == 1) {
            return ((AbstractFieldInfo) arrayList.get(0)).getSourceName();
        }

        HashSet hashSet = ZKMUtils.createHashSet();
        Iterator iterator1 = arrayList.iterator();

        while (iterator1.hasNext()) {
            AbstractFieldInfo abstractFieldInfo1 = (AbstractFieldInfo) iterator1.next();
            hashSet.add(abstractFieldInfo1.getSourceName());
        }

        if (hashSet.size() == 1) {
            return (String) hashSet.iterator().next();
        }

        observableHolder.setValue("More than one candidate method found matching '" + text + "' : " + ZKMUtils.toQuotedListString(hashSet));
        return null;
    }

    public boolean isReferenceAttribute(String text, boolean flag, String text2) {
        if (text == null || text.length() == 0) {
            return false;
        }

        if (text.endsWith("name")) {
            if (text.toLowerCase().indexOf(text2) > -1) {
                return true;
            }

            String openElementName;
            if (flag) {
                openElementName = this.getOpenElementName(1);
            } else {
                openElementName = this.getCurrentElementName();
            }

            return openElementName != null && openElementName.toLowerCase().indexOf(text2) > -1;
        }
        return text.equals("ejb-link") ? false : text.indexOf("jndi") == -1;
    }

    public final String getRenamedClassName(String text) {
        return ((String) ZKMUtils.mapOrSelf(text.replace('.', '/'), this.classRenameMap)).replace('/', '.');
    }

    public final void addFieldReference(ProgramClass programClass1, String text, Map map1, Object context) {
        for (ClassHierarchyNode classHierarchyNode = ClassHierarchyNode.findNode(programClass1.getClassName());
             classHierarchyNode != null;
             classHierarchyNode = classHierarchyNode.getSuperclassNode()
        ) {
            FieldInfo[] fieldInfos;
            if ((fieldInfos = this.classMemberLookup.findFieldsByName(classHierarchyNode.getClassName(), text)) != null) {
                for (int i = 0; i < fieldInfos.length; i++) {
                    map1.put(fieldInfos[i], context);
                }
                break;
            }
        }
    }

    public final String updateReferenceValue(String text, String text2, boolean flag) throws IOException {
        String renamedClassName = text;
        if (text.length() >= 3 && text2 != null && text2.length() > 0) {
            boolean flag2;
            if (text.indexOf(58) == -1) {
                if (text.indexOf(33) == -1) {
                    if (text.indexOf(60) == -1) {
                        if (text.indexOf(62) == -1) {
                            if (text.indexOf(38) == -1) {
                                if (text.indexOf(35) == -1) {
                                    if (text.indexOf(91) == -1) {
                                        if (text.indexOf(61) == -1) {
                                            int index = text.indexOf(47, 1);
                                            if (index > -1) {
                                                if (index < text.length() - 1 && this.isReferenceAttribute(text2, flag, "file")) {
                                                    renamedClassName = this.resourcePathTranslator.translateResourcePath(text);
                                                    return renamedClassName;
                                                }
                                            } else if (text.indexOf(47) == -1) {
                                                int index2 = text.indexOf(46);
                                                if (index2 > 0 && index2 < text.length() - 1 && this.isReferenceAttribute(text2, flag, "class")) {
                                                    renamedClassName = this.getRenamedClassName(text);
                                                }

                                                return renamedClassName;
                                            }

                                            return renamedClassName;
                                        }

                                        flag2 = HiddenOptionFlags.NO_COLON_SPLIT_XML_NAMES;
                                    } else {
                                        flag2 = HiddenOptionFlags.NO_COLON_SPLIT_XML_NAMES;
                                    }
                                } else {
                                    flag2 = HiddenOptionFlags.NO_COLON_SPLIT_XML_NAMES;
                                }
                            } else {
                                flag2 = HiddenOptionFlags.NO_COLON_SPLIT_XML_NAMES;
                            }
                        } else {
                            flag2 = HiddenOptionFlags.NO_COLON_SPLIT_XML_NAMES;
                        }
                    } else {
                        flag2 = HiddenOptionFlags.NO_COLON_SPLIT_XML_NAMES;
                    }
                } else {
                    flag2 = HiddenOptionFlags.NO_COLON_SPLIT_XML_NAMES;
                }
            } else {
                flag2 = HiddenOptionFlags.NO_COLON_SPLIT_XML_NAMES;
            }

            if (!flag2
                    && text2.equals("class")
                    && text.indexOf(58) > 3
                    && text.indexOf(33) == -1
                    && text.indexOf(60) == -1
                    && text.indexOf(62) == -1
                    && text.indexOf(38) == -1
                    && text.indexOf(35) == -1
                    && text.indexOf(91) == -1
                    && text.indexOf(61) == -1) {
                boolean flag3 = true;
                StringBuilder stringBuilder = new StringBuilder();
                String[] strings = text.split(":");

                for (int i = 0; i < strings.length && flag3; i++) {
                    String text3 = strings[i];
                    int bd = text3.indexOf(46);
                    if (bd > 0 && bd < text3.length() - 1 && text3.length() > 3) {
                        String renamedClassName2 = this.getRenamedClassName(text3);
                        stringBuilder.append(renamedClassName2);
                        if (i < strings.length - 1) {
                            stringBuilder.append(":");
                        }
                    } else {
                        flag3 = false;
                    }
                }

                if (flag3) {
                    renamedClassName = stringBuilder.toString();
                }
            }
        }

        return renamedClassName;
    }

    public final String renamePackagePath(String text) {
        return this.resourcePathTranslator.renamePackagePath(text);
    }

    public void rewriteElement(Object xmlElementNode2, Object list) throws ZKMException, IOException {
        XmlElementNode xmlElementNode = (XmlElementNode) xmlElementNode2;
        alwaysTrue();
        Enumeration enumeration = xmlElementNode.getAttributeNames();

        while (enumeration.hasMoreElements()) {
            String text = (String) enumeration.nextElement();
            ObservableHolder observableHolder = xmlElementNode.getAttributeValue(text);
            observableHolder.setValue(this.updateReferenceValue((String) observableHolder.getValue(), text, false));
        }

        ((List) list).add(xmlElementNode);
    }

    @Override
    public final void analyzeEmptyElementTag(XmlElementNode xmlElementNode, Map map1, Map map2, Map map3,
            TwoKeyMap twoKeyMap) throws ZKMException, IOException {
        super.elementStack.push(xmlElementNode);
        this.analyzeElement(xmlElementNode, map1, map2, map3, twoKeyMap);
        super.elementStack.pop();
    }
}
