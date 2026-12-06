package com.zelix.klassmaster.xml;

import com.zelix.klassmaster.archive.ZKMFileUtils;
import com.zelix.klassmaster.classfile.MethodSignature;
import com.zelix.klassmaster.classfile.ProgramClass;
import com.zelix.klassmaster.classfile.hierarchy.ClassHierarchyNode;
import com.zelix.klassmaster.classfile.hierarchy.ClassMemberLookup;
import com.zelix.klassmaster.classfile.hierarchy.ClassResolver;
import com.zelix.klassmaster.config.HiddenOptionFlags;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.log.MessageReporter;
import com.zelix.klassmaster.util.*;

import java.io.IOException;
import java.util.*;
import java.util.Map.Entry;

public class SpringBeansXmlHandler extends SpringXmlHandlerBase {
    public ListMultimap childBeansByParent;

    public SpringBeansXmlHandler(String text, ResourceFileIndex resourceFileIndex1,
            ClassMemberLookup classMemberLookup1, ClassResolver classResolver1, MessageReporter messageReporter1) {
        super(text, resourceFileIndex1, classMemberLookup1, classResolver1, messageReporter1);
        Map map1 = resourceFileIndex1.getBeanClasses(text);
        if (map1 != null) {
            super.beanClasses.putAll(map1);
        }

        Map map2 = resourceFileIndex1.getBeanParents(text);
        if (map2 != null) {
            super.beanParents.putAll(map2);
        }
    }

    public SpringBeansXmlHandler(String text, EnumerableMap enumerableMap, ReadOnlyMultiMap readOnlyMultiMap,
            ReadOnlyMultiMap readOnlyMultiMap1, ResourcePathTranslator resourcePathTranslator1,
            ResourceFileIndex resourceFileIndex1, ClassMemberLookup classMemberLookup1, ClassResolver classResolver1,
            MessageReporter messageReporter1) {
        super(
                text,
                enumerableMap,
                readOnlyMultiMap,
                readOnlyMultiMap1,
                resourceFileIndex1,
                resourcePathTranslator1,
                classMemberLookup1,
                classResolver1,
                messageReporter1
        );
        Map map1 = resourceFileIndex1.getBeanClasses(text);
        if (map1 != null) {
            super.beanClasses.putAll(map1);
        }

        Map map2 = resourceFileIndex1.getBeanParents(text);
        if (map2 != null) {
            super.beanParents.putAll(map2);
        }
    }

    @Override
    public void analyzeElement(XmlElementNode xmlElementNode, Map map1, Object map, Object map7,
            Object twoKeyMap2) throws ZKMException, IOException {
        TwoKeyMap twoKeyMap = (TwoKeyMap) twoKeyMap2;
        Map map3 = (Map) map7;
        Map map2 = (Map) map;
        String tagName = xmlElementNode.getTagName();
        String openElementName = this.getOpenElementName(1);
        if (tagName.equalsIgnoreCase("bean") && openElementName != null && openElementName.equalsIgnoreCase("beans")) {
            boolean flag = false;
            boolean flag2 = false;
            String text = "reference in '" + super.resourceName + "' by '" + tagName + "' tag";
            String dottedClassName = null;
            ObservableHolder observableHolder6 = xmlElementNode.getAttributeValue("class");
            List list1 = null;
            ObservableHolder observableHolder7 = xmlElementNode.getAttributeValue("id");
            if (observableHolder7 != null) {
                list1 = new ArrayList(1);
                list1.add(observableHolder7.getValue());
            } else {
                ObservableHolder observableHolder8 = xmlElementNode.getAttributeValue("name");
                if (observableHolder8 != null) {
                    list1 = this.splitBeanNames((String) observableHolder8.getValue());
                }
            }

            if (observableHolder6 != null) {
                String text2 = (String) observableHolder6.getValue();
                ObservableHolder observableHolder3 = new ObservableHolder();
                dottedClassName = this.addClassReference(text2, map1, observableHolder3, text + " '" + "class" + "' attribute");
                if (!observableHolder3.isValueNull() && list1 != null) {
                    Iterator iterator = list1.iterator();

                    while (iterator.hasNext()) {
                        String text3 = (String) iterator.next();
                        ProgramClass programClass7 = (ProgramClass) super.beanClasses.put(text3, observableHolder3.getValue());
                    }
                }
            }

            if (dottedClassName == null) {
                ObservableHolder observableHolder9 = xmlElementNode.getAttributeValue("factory-bean");
                if (observableHolder9 != null) {
                    String text4 = (String) observableHolder9.getValue();
                    ProgramClass programClass4 = (ProgramClass) super.beanClasses.get(text4);
                    if (programClass4 != null && list1 != null) {
                        dottedClassName = programClass4.getDottedClassName();
                        Iterator iterator4 = list1.iterator();

                        while (iterator4.hasNext()) {
                            String text5 = (String) iterator4.next();
                            super.beanClasses.put(text5, programClass4);
                        }
                    }
                }
            }

            if (dottedClassName == null) {
                ObservableHolder observableHolder10 = xmlElementNode.getAttributeValue("parent");
                if (observableHolder10 != null && list1 != null) {
                    flag2 = true;
                    String text6 = (String) observableHolder10.getValue();
                    Iterator iterator2 = list1.iterator();

                    while (iterator2.hasNext()) {
                        String text7 = (String) iterator2.next();
                        super.beanParents.put(text7, text6);
                        String text8 = text6;
                        ProgramClass programClass2 = null;

                        while (text8 != null && programClass2 == null) {
                            programClass2 = (ProgramClass) super.beanClasses.get(text8);
                            if (programClass2 != null) {
                                dottedClassName = programClass2.getDottedClassName();
                                super.beanClasses.put(text7, programClass2);
                            } else {
                                text8 = (String) super.beanParents.get(text8);
                            }
                        }
                    }
                }
            }

            if (dottedClassName == null) {
                ObservableHolder observableHolder11 = xmlElementNode.getAttributeValue("abstract");
                if (observableHolder11 != null && ((String) observableHolder11.getValue()).equalsIgnoreCase("true")) {
                    flag = true;
                    XmlElementNode xmlElementNode2 = this.getOpenElement(1);
                    if (list1 != null) {
                        Iterator iterator3 = list1.iterator();

                        while (iterator3.hasNext()) {
                            String text9 = (String) iterator3.next();
                            AbstractXmlBeanRef abstractXmlBeanRef1 = new AbstractXmlBeanRef(xmlElementNode, xmlElementNode2);
                            super.abstractBeans.put(text9, abstractXmlBeanRef1);
                        }
                    }
                }
            }

            if (dottedClassName == null) {
                if (!flag) {
                    if (HiddenOptionFlags.ASSERT_SPRING_BEAN_CLASS) {
                        Object[] objects2 = new Object[]{super.resourceName, xmlElementNode, 0};
                        ZKMAssert.assertNotNullArgs(dottedClassName, objects2);
                    } else {
                        super.messageReporter.reportError("ERROR:", "Could not identify bean class in : '" + super.resourceName + "' : '" + xmlElementNode + "' (A)");
                    }
                }

                return;
            }

            ProgramClass programClass3 = ClassHierarchyNode.findProgramClass(ZKMUtils.dotsToSlashes(dottedClassName));
            if (programClass3 != null) {
                DescriptorMatcher descriptorMatcher1 = WildcardStringMatcher.MATCH_ALL;
                String text10 = text;
                TwoKeyMap twoKeyMap1 = twoKeyMap;
                Map map5 = map3;
                Map map4 = map1;
                Integer integer = 0;
                Object context = null;
                DescriptorMatcher descriptorMatcher = descriptorMatcher1;
                Object context2 = null;
                this.addMatchingMethodReferences("<init>", (String) null, context2, descriptorMatcher, (String) context, integer, map4, map5, twoKeyMap1, text10);
            }

            boolean flag3 = false;
            boolean flag4 = false;
            Enumeration enumeration1 = xmlElementNode.getAttributeNames();

            while (enumeration1.hasMoreElements()) {
                String text11 = (String) enumeration1.nextElement();
                ObservableHolder observableHolder12 = xmlElementNode.getAttributeValue(text11);
                String text12 = (String) observableHolder12.getValue();
                String text13 = text + " '" + text11 + "' attribute";
                if (!text11.equalsIgnoreCase("class")) {
                    if (text11.equalsIgnoreCase("init-method")) {
                        MethodSignature methodSignature4 = new MethodSignature(text12, "()V");
                        Object[] objects1 = new Object[]{methodSignature4, super.resourceName, xmlElementNode, 1};
                        ZKMAssert.assertNotNullArgs(dottedClassName, objects1);
                        this.addMethodReference(dottedClassName, methodSignature4, map3, text13);
                        flag3 = true;
                    } else if (text11.equalsIgnoreCase("destroy-method")) {
                        MethodSignature methodSignature3 = new MethodSignature(text12, "()V");
                        Object[] objects = new Object[]{methodSignature3, super.resourceName, xmlElementNode, 2};
                        ZKMAssert.assertNotNullArgs(dottedClassName, objects);
                        this.addMethodReference(dottedClassName, methodSignature3, map3, text13);
                        flag4 = true;
                    } else if (text11.equalsIgnoreCase("factory-method")) {
                        if (programClass3 != null) {
                            this.addHierarchyMethodReferences(
                                    programClass3, text12, (String) null, null, BeanPropertyXmlHandler.ANY_METHOD_DESCRIPTOR, 8, map3, twoKeyMap, text
                            );
                        }
                    } else if (text11.equalsIgnoreCase("parent")) {
                        flag2 = true;
                        if (list1 != null) {
                            Iterator iterator1 = list1.iterator();

                            while (iterator1.hasNext()) {
                                String text14 = (String) iterator1.next();
                                super.beanParents.put(text14, text12);
                            }
                        }
                    }
                }
            }

            if (flag2) {
                String text15 = null;
                Map map6;
                if (list1 != null) {
                    Iterator iterator5 = list1.iterator();

                    while (true) {
                        if (!iterator5.hasNext()) {
                            map6 = super.abstractBeans;
                            break;
                        }

                        String text16 = (String) iterator5.next();
                        text15 = (String) super.beanParents.get(text16);
                        if (text15 != null) {
                            map6 = super.abstractBeans;
                            break;
                        }
                    }
                } else {
                    map6 = super.abstractBeans;
                }

                AbstractXmlBeanRef abstractXmlBeanRef2 = (AbstractXmlBeanRef) map6.get(text15);

                while (text15 != null && abstractXmlBeanRef2 != null) {
                    XmlElementNode xmlElementNode4 = abstractXmlBeanRef2.getBeanElement();
                    if (!flag3
                            && xmlElementNode4.getAttributeValue("default-init-method") != null
                            && xmlElementNode4.getAttributeValue("default-init-method").getValue() != null) {
                        String text17 = (String) xmlElementNode4.getAttributeValue("default-init-method").getValue();
                        MethodSignature methodSignature5 = new MethodSignature(text17, "()V");
                        this.addMethodReference(
                                dottedClassName,
                                methodSignature5,
                                map3,
                                "reference in '" + super.resourceName + "' by '" + "bean" + "' tag " + "default-init-method" + "='" + text17 + "'"
                        );
                        flag3 = true;
                    }

                    if (!flag4
                            && xmlElementNode4.getAttributeValue("default-destroy-method") != null
                            && xmlElementNode4.getAttributeValue("default-destroy-method").getValue() != null) {
                        String text18 = (String) xmlElementNode4.getAttributeValue("default-destroy-method").getValue();
                        MethodSignature methodSignature6 = new MethodSignature(text18, "()V");
                        this.addMethodReference(
                                dottedClassName,
                                methodSignature6,
                                map3,
                                "reference in '" + super.resourceName + "' by '" + "bean" + "' tag " + "default-destroy-method" + "='" + text18 + "'"
                        );
                        flag4 = true;
                    }

                    XmlElementNode xmlElementNode5 = abstractXmlBeanRef2.getParentElement();
                    if (!flag3
                            && xmlElementNode5.getAttributeValue("default-init-method") != null
                            && xmlElementNode5.getAttributeValue("default-init-method").getValue() != null) {
                        String text19 = (String) xmlElementNode5.getAttributeValue("default-init-method").getValue();
                        MethodSignature methodSignature7 = new MethodSignature(text19, "()V");
                        this.addMethodReference(
                                dottedClassName,
                                methodSignature7,
                                map3,
                                "reference in '" + super.resourceName + "' by '" + "beans" + "' tag " + "default-init-method" + "='" + text19 + "'"
                        );
                        if (programClass3 != null) {
                            super.resourceFileIndex.addDefaultMethodClass(super.resourceName, "default-init-method", programClass3);
                        }

                        flag3 = true;
                    }

                    if (!flag4
                            && xmlElementNode5.getAttributeValue("default-destroy-method") != null
                            && xmlElementNode5.getAttributeValue("default-destroy-method").getValue() != null) {
                        String text20 = (String) xmlElementNode5.getAttributeValue("default-destroy-method").getValue();
                        MethodSignature methodSignature8 = new MethodSignature(text20, "()V");
                        this.addMethodReference(
                                dottedClassName,
                                methodSignature8,
                                map3,
                                "reference in '" + super.resourceName + "' by '" + "beans" + "' tag " + "default-destroy-method" + "='" + text20 + "'"
                        );
                        if (programClass3 != null) {
                            super.resourceFileIndex.addDefaultMethodClass(super.resourceName, "default-destroy-method", programClass3);
                        }

                        flag4 = true;
                    }

                    List list2 = abstractXmlBeanRef2.getPropertyElements();
                    Iterator iterator6 = list2.iterator();

                    while (iterator6.hasNext()) {
                        ObservableHolder observableHolder4 = ((XmlElementNode) iterator6.next()).getAttributeValue("name");
                        if (observableHolder4 != null) {
                            String text21 = (String) observableHolder4.getValue();
                            String text22 = "reference in '" + super.resourceName + "' by '" + tagName + "' tag '" + "name" + "' attribute (B)";
                            if (programClass3 != null) {
                                this.addPropertyAccessorReferences(programClass3, text21, map3, twoKeyMap, text22);
                            }
                        }
                    }

                    text15 = (String) super.beanParents.get(text15);
                    if (text15 != null) {
                        abstractXmlBeanRef2 = (AbstractXmlBeanRef) super.abstractBeans.get(text15);
                    }
                }
            }

            XmlElementNode xmlElementNode3 = this.getOpenElement(1);
            if (!flag3
                    && xmlElementNode3.getAttributeValue("default-init-method") != null
                    && xmlElementNode3.getAttributeValue("default-init-method").getValue() != null) {
                String text23 = (String) xmlElementNode3.getAttributeValue("default-init-method").getValue();
                MethodSignature methodSignature1 = new MethodSignature(text23, "()V");
                this.addMethodReference(
                        dottedClassName,
                        methodSignature1,
                        map3,
                        "reference in '" + super.resourceName + "' by '" + "beans" + "' tag " + "default-init-method" + "='" + text23 + "'"
                );
                if (programClass3 != null) {
                    super.resourceFileIndex.addDefaultMethodClass(super.resourceName, "default-init-method", programClass3);
                }
            }

            if (!flag4
                    && xmlElementNode3.getAttributeValue("default-destroy-method") != null
                    && xmlElementNode3.getAttributeValue("default-destroy-method").getValue() != null) {
                String text24 = (String) xmlElementNode3.getAttributeValue("default-destroy-method").getValue();
                MethodSignature methodSignature2 = new MethodSignature(text24, "()V");
                this.addMethodReference(
                        dottedClassName,
                        methodSignature2,
                        map3,
                        "reference in '" + super.resourceName + "' by '" + "beans" + "' tag " + "default-destroy-method" + "='" + text24 + "'"
                );
                if (programClass3 != null) {
                    super.resourceFileIndex.addDefaultMethodClass(super.resourceName, "default-destroy-method", programClass3);
                }
            }
        } else if (tagName.equalsIgnoreCase("import") && openElementName != null && openElementName.equalsIgnoreCase("beans")) {
            Enumeration enumeration = xmlElementNode.getAttributeNames();

            while (enumeration.hasMoreElements()) {
                String text25 = (String) enumeration.nextElement();
                if (text25.equalsIgnoreCase("resource")) {
                    ObservableHolder observableHolder5 = xmlElementNode.getAttributeValue(text25);
                    String text26 = (String) observableHolder5.getValue();
                    this.processImportResource(text26);
                }
            }
        } else if (tagName.equalsIgnoreCase("property") && openElementName != null && openElementName.equalsIgnoreCase("bean")) {
            ObservableHolder observableHolder = xmlElementNode.getAttributeValue("name");
            if (observableHolder != null) {
                String text27 = (String) observableHolder.getValue();
                String text28 = "reference in '" + super.resourceName + "' by '" + tagName + "' tag '" + "name" + "' attribute (A)";
                String text29 = this.findEnclosingBeanClassName();
                if (text29 != null) {
                    ProgramClass programClass1 = this.findProgramClass(text29);
                    if (programClass1 != null) {
                        this.addPropertyAccessorReferences(programClass1, text27, map3, twoKeyMap, text28);
                    }
                } else {
                    XmlElementNode xmlElementNode1 = this.getOpenElement(1);
                    ObservableHolder observableHolder1 = xmlElementNode1.getAttributeValue("abstract");
                    if (observableHolder1 != null && ((String) observableHolder1.getValue()).equalsIgnoreCase("true")) {
                        ObservableHolder observableHolder2 = xmlElementNode1.getAttributeValue("id");
                        if (observableHolder2 != null) {
                            AbstractXmlBeanRef abstractXmlBeanRef = (AbstractXmlBeanRef) super.abstractBeans.get(observableHolder2.getValue());
                            if (abstractXmlBeanRef != null) {
                                abstractXmlBeanRef.addPropertyElement(xmlElementNode);
                            }
                        }
                    }
                }
            }
        } else {
            super.analyzeElement(xmlElementNode, map1, map2, map3, twoKeyMap);
        }
    }

    public ProgramClass findChildBeanClass(Object context, ListMultimap listMultimap) {
        List list1 = listMultimap.getValues(context);
        ProgramClass programClass1 = null;
        if (list1 != null) {
            Iterator iterator = list1.iterator();

            while (iterator.hasNext()) {
                String text = (String) iterator.next();
                programClass1 = (ProgramClass) super.beanClasses.get(text);
                if (programClass1 != null) {
                    break;
                }

                programClass1 = this.findChildBeanClass(text, listMultimap);
                if (programClass1 != null) {
                    break;
                }
            }
        }

        return programClass1;
    }

    public String findEnclosingBeanClassName() {
        for (int i = 0; i < super.elementStack.size(); i++) {
            XmlElementNode xmlElementNode = (XmlElementNode) super.elementStack.peekAt(i);
            String tagName = xmlElementNode.getTagName();
            XmlElementNode xmlElementNode1;
            String text;
            if (!tagName.equals("beans")) {
                if (!tagName.equals("bean")) {
                    continue;
                }

                xmlElementNode1 = xmlElementNode;
                text = "id";
            } else {
                xmlElementNode1 = xmlElementNode;
                text = "id";
            }

            String text2 = text;
            ObservableHolder observableHolder = xmlElementNode1.getAttributeValue(text2);
            List list1 = null;
            if (observableHolder != null) {
                ProgramClass programClass1 = (ProgramClass) super.beanClasses.get(observableHolder.getValue());
                if (programClass1 != null) {
                    return programClass1.getDottedClassName();
                }
            } else {
                ObservableHolder observableHolder1 = xmlElementNode.getAttributeValue("name");
                if (observableHolder1 != null) {
                    list1 = this.splitBeanNames((String) observableHolder1.getValue());
                    Iterator iterator = list1.iterator();

                    while (iterator.hasNext()) {
                        String text3 = (String) iterator.next();
                        ProgramClass programClass2 = (ProgramClass) super.beanClasses.get(text3);
                        if (programClass2 != null) {
                            return programClass2.getDottedClassName();
                        }
                    }
                }
            }

            ObservableHolder observableHolder2 = xmlElementNode.getAttributeValue("class");
            if (observableHolder2 != null) {
                return (String) observableHolder2.getValue();
            }

            ObservableHolder observableHolder3 = xmlElementNode.getAttributeValue("factory-bean");
            if (observableHolder3 != null) {
                String text4 = (String) observableHolder3.getValue();
                ProgramClass programClass4 = (ProgramClass) super.beanClasses.get(text4);
                if (programClass4 != null) {
                    return programClass4.getDottedClassName();
                }

                xmlElementNode1 = xmlElementNode;
                text = "abstract";
            } else {
                xmlElementNode1 = xmlElementNode;
                text = "abstract";
            }

            label106:
            {
                String text5 = text;
                ObservableHolder observableHolder4 = xmlElementNode1.getAttributeValue(text5);
                if (observableHolder == null) {
                    if (list1 == null) {
                        xmlElementNode1 = xmlElementNode;
                        text = "parent";
                        break label106;
                    }

                    if (list1.size() <= 0) {
                        xmlElementNode1 = xmlElementNode;
                        text = "parent";
                        break label106;
                    }
                }

                if (observableHolder4 != null) {
                    if (((String) observableHolder4.getValue()).equalsIgnoreCase("true")) {
                        if (this.childBeansByParent == null) {
                            this.childBeansByParent = new ListMultimap();
                            Iterator iterator1 = super.beanParents.entrySet().iterator();

                            while (iterator1.hasNext()) {
                                Entry entry = (Entry) iterator1.next();
                                this.childBeansByParent.addValue(entry.getValue(), entry.getKey());
                            }
                        }

                        ArrayList arrayList = new ArrayList();
                        if (observableHolder != null) {
                            String text6 = (String) observableHolder.getValue();
                            arrayList.add(text6);
                        } else {
                            arrayList.addAll(list1);
                        }

                        Iterator iterator2 = arrayList.iterator();

                        while (iterator2.hasNext()) {
                            String text7 = (String) iterator2.next();
                            ProgramClass programClass3 = this.findChildBeanClass(text7, this.childBeansByParent);
                            if (programClass3 != null) {
                                return programClass3.getDottedClassName();
                            }
                        }

                        xmlElementNode1 = xmlElementNode;
                        text = "parent";
                    } else {
                        xmlElementNode1 = xmlElementNode;
                        text = "parent";
                    }
                } else {
                    xmlElementNode1 = xmlElementNode;
                    text = "parent";
                }
            }

            String text8 = text;
            ObservableHolder observableHolder5 = xmlElementNode1.getAttributeValue(text8);
            if (observableHolder5 != null) {
                String text9 = (String) observableHolder5.getValue();

                for (ProgramClass programClass5 = null; text9 != null && programClass5 == null; text9 = (String) super.beanParents.get(text9)) {
                    programClass5 = (ProgramClass) super.beanClasses.get(text9);
                    if (programClass5 != null) {
                        return programClass5.getDottedClassName();
                    }
                }
            }
        }

        return null;
    }

    @Override
    public void rewriteElement(Object xmlElementNode2, Object list) throws ZKMException, IOException {
        List list1 = (List) list;
        XmlElementNode xmlElementNode = (XmlElementNode) xmlElementNode2;
        String tagName = xmlElementNode.getTagName();
        String openElementName = this.getOpenElementName(1);
        String text = this.findEnclosingBeanClassName();
        boolean predicateFlag = XmlConfigFileHandler.getPredicateFlag();
        String renamedClassName = null;
        boolean flag = predicateFlag;
        if (text != null) {
            renamedClassName = this.getRenamedClassName(text);
        }

        if (tagName.equalsIgnoreCase("bean") && openElementName != null && openElementName.equalsIgnoreCase("beans")) {
            ObservableHolder observableHolder = xmlElementNode.getAttributeValue("class");
            if (observableHolder != null) {
                String text2 = (String) observableHolder.getValue();
                if (!text2.equals(renamedClassName)) {
                    observableHolder.setValue(renamedClassName);
                }
            }
        }

        if (tagName.equalsIgnoreCase("beans") && openElementName == null) {
            SetMultiMap setMultiMap = super.resourceFileIndex.getDefaultMethodClasses(super.resourceName);
            if (setMultiMap != null) {
                Object[] objects = new Object[0];
                Iterator iterator = setMultiMap.entrySet().iterator();

                while (iterator.hasNext()) {
                    Entry entry = (Entry) iterator.next();
                    String text3 = (String) entry.getKey();
                    ObservableHolder observableHolder9 = xmlElementNode.getAttributeValue(text3);
                    if (observableHolder9 != null) {
                        String text4 = (String) observableHolder9.getValue();
                        MethodSignature methodSignature3 = new MethodSignature(text4, "()V");
                        Set set1 = (Set) entry.getValue();
                        StringBuilder stringBuilder = new StringBuilder();
                        String value2 = null;
                        BooleanFlag booleanFlag1 = new BooleanFlag();
                        Iterator iterator1 = set1.iterator();

                        while (iterator1.hasNext()) {
                            ProgramClass programClass1 = (ProgramClass) iterator1.next();
                            String renamedMethodName = this.getRenamedMethodName(programClass1.getDottedClassName(), methodSignature3, booleanFlag1);
                            if (stringBuilder.length() > 0) {
                                stringBuilder.append(",");
                            }

                            stringBuilder.append(programClass1.getDottedClassName());
                            if (value2 == null) {
                                if (booleanFlag1.getValue()) {
                                    value2 = renamedMethodName;
                                }
                            } else if (booleanFlag1.getValue() && !renamedMethodName.equals(value2)) {
                                super.messageReporter
                                        .reportError(
                                                "ERROR:",
                                                "Clashing new method names for attribute '"
                                                        + text3
                                                        + "' of tag '"
                                                        + "beans"
                                                        + "' in  XML file '"
                                                        + super.resourceName
                                                        + "' : '"
                                                        + value2
                                                        + "' '"
                                                        + renamedMethodName
                                                        + "' : '"
                                                        + stringBuilder
                                                        + "'"
                                        );
                            }

                            if (flag) {
                                break;
                            }
                        }

                        if (!text4.equals(value2)) {
                            observableHolder9.setValue(value2);
                        }
                    }

                    if (flag) {
                        break;
                    }
                }
            }
        } else if (tagName.equalsIgnoreCase("bean") && openElementName != null && openElementName.equalsIgnoreCase("beans")) {
            if (renamedClassName == null) {
                list1.add(xmlElementNode);
                return;
            }

            Enumeration enumeration2 = xmlElementNode.getAttributeNames();

            while (enumeration2.hasMoreElements()) {
                String text5 = (String) enumeration2.nextElement();
                ObservableHolder observableHolder6 = xmlElementNode.getAttributeValue(text5);
                String text6 = (String) observableHolder6.getValue();
                if (!text5.equalsIgnoreCase("class")) {
                    if (text5.equalsIgnoreCase("init-method")) {
                        MethodSignature methodSignature1 = new MethodSignature(text6, "()V");
                        String renamedMethodName2 = this.getRenamedMethodName(renamedClassName, methodSignature1, new BooleanFlag());
                        if (!text6.equals(renamedMethodName2)) {
                            observableHolder6.setValue(renamedMethodName2);
                        }
                    } else if (text5.equalsIgnoreCase("destroy-method")) {
                        MethodSignature methodSignature2 = new MethodSignature(text6, "()V");
                        String renamedMethodName3 = this.getRenamedMethodName(renamedClassName, methodSignature2, new BooleanFlag());
                        if (!text6.equals(renamedMethodName3)) {
                            observableHolder6.setValue(renamedMethodName3);
                        }
                    } else if (text5.equalsIgnoreCase("factory-method")) {
                        ObservableHolder observableHolder8 = new ObservableHolder();
                        BooleanFlag booleanFlag = new BooleanFlag();
                        String value3 = this.resolveRenamedMethodName(renamedClassName, text6, 8, observableHolder8, booleanFlag);
                        if (value3 != null) {
                            if (!text6.equals(value3)) {
                                observableHolder6.setValue(value3);
                            }
                        } else if (booleanFlag.getValue()) {
                            super.messageReporter
                                    .reportError(
                                            "ERROR:",
                                            "Could not update '"
                                                    + text5
                                                    + "' attribute of tag '"
                                                    + tagName
                                                    + "' in  XML file '"
                                                    + super.resourceName
                                                    + "' : existing value is '"
                                                    + text6
                                                    + "' : \""
                                                    + (String) observableHolder8.getValue()
                                                    + "\""
                                    );
                        }
                    }
                }

                if (flag) {
                    break;
                }
            }
        } else if (tagName.equalsIgnoreCase("import") && openElementName != null && openElementName.equalsIgnoreCase("beans")) {
            Enumeration enumeration1 = xmlElementNode.getAttributeNames();

            while (enumeration1.hasMoreElements()) {
                String text7 = (String) enumeration1.nextElement();
                ObservableHolder observableHolder5 = xmlElementNode.getAttributeValue(text7);
                String text8 = (String) observableHolder5.getValue();
                label145:
                if (text7.equalsIgnoreCase("resource")) {
                    if (text8.startsWith("classpath:") || text8.startsWith("classpath*:") || text8.startsWith("file:")) {
                        int value4 = text8.indexOf(":");
                        String text9 = text8.substring(0, value4 + 1);
                        String text10 = text8.substring(value4 + 1);
                        if (text10.startsWith("/")) {
                            text9 = text9 + "/";
                            text10 = text10.substring(1);
                        }

                        ObservableHolder observableHolder2 = new ObservableHolder();
                        ObservableHolder observableHolder3 = new ObservableHolder();
                        String text11 = ZKMFileUtils.splitPath(text10, observableHolder2, observableHolder3);
                        String text12 = (String) observableHolder2.getValue();
                        if (text12.length() > 0) {
                            String text13 = (String) observableHolder3.getValue();
                            String text14 = this.renamePackagePath(text12);
                            if (!text14.equals(text12)) {
                                String value5 = text9 + text14 + text11 + text13;
                                observableHolder5.setValue(value5);
                            }
                        }

                        if (!flag) {
                            break label145;
                        }
                    }

                    ObservableHolder observableHolder7 = new ObservableHolder();
                    ObservableHolder observableHolder10 = new ObservableHolder();
                    ZKMFileUtils.splitPath(super.entryName, observableHolder7, observableHolder10);
                    String text15 = (String) observableHolder7.getValue();
                    String text16 = "";
                    String text17 = text8;
                    if (text17.startsWith("/")) {
                        new StringBuilder().append(text16).append("/").toString();
                        text17.substring(1);
                    }

                    String text18 = (String) observableHolder7.getValue();
                    if (text18.length() > 0) {
                        String value6 = this.translateRelativePath(text15, text8, true);
                        if (!value6.equals(text8)) {
                            observableHolder5.setValue(value6);
                        }
                    }
                }

                if (flag) {
                    break;
                }
            }
        } else if (tagName.equalsIgnoreCase("property") && openElementName != null && openElementName.equalsIgnoreCase("bean")) {
            ObservableHolder observableHolder4 = xmlElementNode.getAttributeValue("name");
            if (observableHolder4 != null) {
                String text19 = (String) observableHolder4.getValue();
                if (renamedClassName != null) {
                    this.resolveRenamedPropertyName(renamedClassName, text, text19, observableHolder4);
                }
            }
        } else {
            Enumeration enumeration = xmlElementNode.getAttributeNames();

            while (enumeration.hasMoreElements()) {
                String text20 = (String) enumeration.nextElement();
                ObservableHolder observableHolder1 = xmlElementNode.getAttributeValue(text20);
                observableHolder1.setValue(this.updateReferenceValue((String) observableHolder1.getValue(), text20, false));
            }
        }

        list1.add(xmlElementNode);
    }

    @Override
    public List resolveImportedResources(String text, String text2) throws ZKMException, IOException {
        ArrayList arrayList = new ArrayList();
        Iterator iterator = super.resourceFileIndex.loadMatchingConfigFiles(text, text2, XmlConfigFileType.SPRING, super.messageReporter).iterator();

        while (iterator.hasNext()) {
            TextResourceContent textResourceContent = (TextResourceContent) iterator.next();

            try {
                HashSet hashSet = ZKMUtils.createHashSet();
                SpringImportedBeansXmlHandler springImportedBeansXmlHandler = new SpringImportedBeansXmlHandler(
                        textResourceContent.resourceName,
                        super.resourceFileIndex,
                        hashSet,
                        super.beanClasses,
                        super.abstractBeans,
                        super.beanParents,
                        super.classMemberLookup,
                        super.classResolver,
                        super.messageReporter
                );
                new XmlResourceReader(
                        textResourceContent.resourceName,
                        textResourceContent.content,
                        textResourceContent.skipByteCount,
                        textResourceContent.bomLength,
                        textResourceContent.byteOrder,
                        (String) textResourceContent.encoding.getValue(),
                        springImportedBeansXmlHandler
                );
                arrayList.add(textResourceContent.resourceName);
                Map map1 = springImportedBeansXmlHandler.copyBeanClasses();
                Iterator iterator1 = map1.entrySet().iterator();

                while (iterator1.hasNext()) {
                    Entry entry = (Entry) iterator1.next();
                    ProgramClass programClass1 = (ProgramClass) super.beanClasses.put(entry.getKey(), entry.getValue());
                }

                Map map2 = springImportedBeansXmlHandler.copyAbstractBeans();
                Iterator iterator2 = map2.entrySet().iterator();

                while (iterator2.hasNext()) {
                    Entry entry1 = (Entry) iterator2.next();
                    AbstractXmlBeanRef abstractXmlBeanRef = (AbstractXmlBeanRef) super.abstractBeans.put(entry1.getKey(), entry1.getValue());
                }

                Map map3 = springImportedBeansXmlHandler.copyBeanParents();
                Iterator iterator3 = map3.entrySet().iterator();

                while (iterator3.hasNext()) {
                    Entry entry2 = (Entry) iterator3.next();
                    String text3 = (String) super.beanParents.put(entry2.getKey(), entry2.getValue());
                }

                super.resourceFileIndex.addBeanClasses(super.resourceName, map1);
                super.resourceFileIndex.addBeanParents(super.resourceName, map3);
            } catch (ZKMException zkmException) {
                super.messageReporter.reportError("FILE ERROR:", "Invalid XML file '" + textResourceContent.resourceName + "' (C) : " + zkmException.getMessage());
            } catch (IOException iOException) {
                super.messageReporter
                        .reportError("FILE ERROR:", "Error reading XML file '" + textResourceContent.resourceName + "' (C) : " + iOException.getMessage());
            } catch (Exception exception) {
                super.messageReporter
                        .reportError("FILE ERROR:", "Unexpected error analyzing XML file '" + super.resourceName + "' (C) : " + exception.getMessage());
            }
        }

        return arrayList;
    }

    @Override
    public void finishAnalysis(Object context, Object context2) throws ZKMException, IOException {
        super.resourceFileIndex.addBeanParents(super.resourceName, super.beanParents);
        super.resourceFileIndex.addBeanClasses(super.resourceName, super.beanClasses);
        List list1 = super.resourceFileIndex.getImportedFiles(super.resourceName);
        if (list1 != null) {
            HashSet hashSet = ZKMUtils.createHashSet();
            UniqueWorkQueue uniqueWorkQueue = new UniqueWorkQueue();
            Iterator iterator = list1.iterator();

            while (iterator.hasNext()) {
                String text = (String) iterator.next();
                uniqueWorkQueue.enqueue(text);
                hashSet.add(text);
            }

            while (!uniqueWorkQueue.isEmpty()) {
                String text2 = (String) uniqueWorkQueue.dequeue();
                List list3 = super.resourceFileIndex.getImportingFiles(text2);
                if (list3 != null) {
                    Iterator iterator1 = list3.iterator();

                    while (iterator1.hasNext()) {
                        String text3 = (String) iterator1.next();
                        Map map1 = super.resourceFileIndex.getBeanParents(text3);
                        ResourceFileIndex resourceFileIndex1;
                        if (map1 != null) {
                            super.resourceFileIndex.addBeanParents(text2, map1);
                            resourceFileIndex1 = super.resourceFileIndex;
                        } else {
                            resourceFileIndex1 = super.resourceFileIndex;
                        }

                        Map map2 = resourceFileIndex1.getBeanClasses(text3);
                        if (map2 != null) {
                            super.resourceFileIndex.addBeanClasses(text2, map2);
                            resourceFileIndex1 = super.resourceFileIndex;
                        } else {
                            resourceFileIndex1 = super.resourceFileIndex;
                        }

                        List list2 = resourceFileIndex1.getImportedFiles(text2);
                        if (list2 != null) {
                            Iterator iterator2 = list2.iterator();

                            while (iterator2.hasNext()) {
                                String text4 = (String) iterator2.next();
                                if (hashSet.add(text4)) {
                                    uniqueWorkQueue.enqueue(text4);
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
