package com.zelix.klassmaster.xml;

import com.zelix.klassmaster.classfile.AbstractFieldInfo;
import com.zelix.klassmaster.classfile.ProgramClass;
import com.zelix.klassmaster.classfile.hierarchy.ClassMemberLookup;
import com.zelix.klassmaster.classfile.hierarchy.ClassResolver;
import com.zelix.klassmaster.config.HiddenOptionFlags;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.log.MessageReporter;
import com.zelix.klassmaster.util.*;

import java.io.IOException;
import java.util.*;

public class HibernateMappingHandler extends BeanPropertyXmlHandler {
    public static Set builtInGeneratorNames;

    static {
        try {
            staticInit();
        } catch (Exception exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    public String defaultPackage;
    public String currentClassName;
    public ProgramClass currentClass;
    public boolean useFieldAccess;

    public HibernateMappingHandler(String text, ClassMemberLookup classMemberLookup1, ClassResolver classResolver1,
            MessageReporter messageReporter1) {
        super(text, classMemberLookup1, classResolver1, messageReporter1);
    }

    public HibernateMappingHandler(String text, EnumerableMap enumerableMap, ReadOnlyMultiMap readOnlyMultiMap,
            ReadOnlyMultiMap readOnlyMultiMap1, ResourcePathTranslator resourcePathTranslator1,
            ClassMemberLookup classMemberLookup1, ClassResolver classResolver1, MessageReporter messageReporter1) {
        super(text, enumerableMap, readOnlyMultiMap, readOnlyMultiMap1, resourcePathTranslator1, classMemberLookup1, classResolver1, messageReporter1);
    }

    private static void staticInit() {
        builtInGeneratorNames = ZKMUtils.createHashSet();
        builtInGeneratorNames.add("increment");
        builtInGeneratorNames.add("identity");
        builtInGeneratorNames.add("sequence");
        builtInGeneratorNames.add("hilo");
        builtInGeneratorNames.add("seqhilo");
        builtInGeneratorNames.add("uuid");
        builtInGeneratorNames.add("guid");
        builtInGeneratorNames.add("native");
        builtInGeneratorNames.add("assigned");
        builtInGeneratorNames.add("select");
        builtInGeneratorNames.add("foreign");
        builtInGeneratorNames.add("sequence-identity");
    }

    public ProgramClass updateClassAttribute(XmlElementNode xmlElementNode,
            String text) throws ZKMException, IOException {
        ProgramClass programClass1 = null;
        ObservableHolder observableHolder = xmlElementNode.getAttributeValue(text);
        if (observableHolder != null) {
            String text2 = (String) observableHolder.getValue();
            programClass1 = this.findProgramClass(text2);
            boolean flag = false;
            if (programClass1 == null && this.defaultPackage != null) {
                programClass1 = this.findClassInPackage(text2, this.defaultPackage);
                flag = programClass1 != null;
            }

            if (programClass1 != null) {
                String simpleName;
                if (flag) {
                    simpleName = programClass1.getSimpleName();
                } else {
                    simpleName = programClass1.getDottedClassName();
                }

                observableHolder.setValue(simpleName);
            }
        }

        return programClass1;
    }

    public ProgramClass addClassAttributeReference(XmlElementNode xmlElementNode, String text, String text2,
            String text3, Map map1) throws ZKMException, IOException {
        Map map2 = map1;
        String text4 = text3;
        return this.resolveClassAttribute(xmlElementNode, text, text2, (ObservableHolder) null, text4, map2);
    }

    public ProgramClass findClassInPackage(String text, String text2) {
        ProgramClass programClass1 = this.findProgramClass(text);
        if (programClass1 == null && text2 != null) {
            programClass1 = this.findProgramClass(text2 + "." + text);
        }

        return programClass1;
    }

    public ProgramClass addClassAttributeReference(XmlElementNode xmlElementNode, String text, String text2,
            Map map1) throws ZKMException, IOException {
        if (xmlElementNode.getAttributeValue(text2) != null) {
            String tagName = xmlElementNode.getTagName();
            String text3 = "reference in '" + super.resourceName + "' by '" + tagName + "' tag '" + text2 + "' attribute";
            return this.addClassAttributeReference(xmlElementNode, text, text2, text3, map1);
        }
        return null;
    }

    public ProgramClass resolveClassAttribute(XmlElementNode xmlElementNode, String text, String text2,
            ObservableHolder observableHolder, Object context, Map map1) throws ZKMException, IOException {
        ObservableHolder observableHolder1 = xmlElementNode.getAttributeValue(text2);
        ProgramClass programClass1 = null;
        if (observableHolder1 != null) {
            String value = (String) observableHolder1.getValue();
            if (observableHolder != null) {
                observableHolder.setValue(value);
            }

            programClass1 = this.findProgramClass(value);
            if (programClass1 == null && text != null) {
                programClass1 = this.findClassInPackage(value, text);
            }

            if (programClass1 != null) {
                map1.put(programClass1, context);
            }
        }

        return programClass1;
    }

    @Override
    public void analyzeElement(XmlElementNode xmlElementNode, Map map1, Object map4, Object map5,
            Object twoKeyMap2) throws ZKMException, IOException {
        Map map2 = (Map) map5;
        TwoKeyMap twoKeyMap = (TwoKeyMap) twoKeyMap2;
        Map map3 = (Map) map4;
        String tagName = xmlElementNode.getTagName();
        if (tagName.equalsIgnoreCase("hibernate-mapping")) {
            ObservableHolder observableHolder = xmlElementNode.getAttributeValue("package");
            XmlElementNode xmlElementNode3;
            String text;
            if (observableHolder != null) {
                String text2 = (String) observableHolder.getValue();
                if (text2 != null) {
                    if (text2.length() > 0) {
                        this.defaultPackage = text2;
                        xmlElementNode3 = xmlElementNode;
                        text = "default-access";
                    } else {
                        xmlElementNode3 = xmlElementNode;
                        text = "default-access";
                    }
                } else {
                    xmlElementNode3 = xmlElementNode;
                    text = "default-access";
                }
            } else {
                xmlElementNode3 = xmlElementNode;
                text = "default-access";
            }

            String text3 = text;
            ObservableHolder observableHolder3 = xmlElementNode3.getAttributeValue(text3);
            if (observableHolder3 != null) {
                String text4 = (String) observableHolder3.getValue();
                if (text4 != null) {
                    this.useFieldAccess = text4.equals("field");
                }
            }
        } else if (tagName.equalsIgnoreCase("class")) {
            String text5 = "reference in '" + super.resourceName + "' by '" + tagName + "' tag '" + "name" + "' attribute";
            ObservableHolder observableHolder4 = new ObservableHolder();
            ProgramClass programClass3 = this.resolveClassAttribute(xmlElementNode, this.defaultPackage, "name", observableHolder4, text5, map1);
            if (!observableHolder4.isValueNull()) {
                this.currentClassName = (String) observableHolder4.getValue();
            }

            if (programClass3 != null) {
                this.currentClass = programClass3;
            }

            observableHolder4.setValue(null);
            String text6 = "reference in '" + super.resourceName + "' by '" + tagName + "' tag '" + "persister" + "' attribute";
            this.resolveClassAttribute(xmlElementNode, this.defaultPackage, "persister", observableHolder4, text6, map1);
            String text7 = "reference in '" + super.resourceName + "' by '" + tagName + "' tag '" + "entity-name" + "' attribute";
            this.resolveClassAttribute(xmlElementNode, this.defaultPackage, "entity-name", observableHolder4, text7, map1);
        } else {
            HibernateMappingHandler hibernateMappingHandler1;
            XmlElementNode xmlElementNode2;
            String text8;
            if (!tagName.equalsIgnoreCase("id")) {
                if (!tagName.equalsIgnoreCase("property")) {
                    if (!tagName.equalsIgnoreCase("many-to-one")) {
                        if (!tagName.equalsIgnoreCase("one-to-one")) {
                            if (!tagName.equalsIgnoreCase("composite-id")) {
                                if (tagName.equalsIgnoreCase("one-to-many") || tagName.equalsIgnoreCase("map-key-many-to-many")) {
                                    String text9 = "reference in '" + super.resourceName + "' by '" + tagName + "' tag '" + "class" + "' attribute";
                                    this.addClassAttributeReference(xmlElementNode, this.defaultPackage, "class", text9, map1);
                                    String text10 = "reference in '" + super.resourceName + "' by '" + tagName + "' tag '" + "entity-name" + "' attribute";
                                    this.addClassAttributeReference(xmlElementNode, this.defaultPackage, "entity-name", text10, map1);
                                    return;
                                }

                                if (tagName.equalsIgnoreCase("many-to-many")) {
                                    ObservableHolder observableHolder1 = xmlElementNode.getAttributeValue("entity-name");
                                    if (observableHolder1 != null && !observableHolder1.isValueNull()) {
                                        String text11 = "reference in '" + super.resourceName + "' by '" + tagName + "' tag '" + "entity-name" + "' attribute";
                                        this.addClassAttributeReference(xmlElementNode, this.defaultPackage, "entity-name", text11, map1);
                                        return;
                                    }

                                    return;
                                }
                                if (tagName.equalsIgnoreCase("generator")) {
                                    String text12 = "reference in '" + super.resourceName + "' by '" + tagName + "' tag '" + "class" + "' attribute";
                                    ObservableHolder observableHolder5 = xmlElementNode.getAttributeValue("class");
                                    if (observableHolder5 != null) {
                                        String text13 = (String) observableHolder5.getValue();
                                        if (!builtInGeneratorNames.contains(text13)) {
                                            this.addClassAttributeReference(xmlElementNode, this.defaultPackage, "class", text12, map1);
                                        }

                                        return;
                                    }
                                } else {
                                    if (!tagName.equalsIgnoreCase("set")) {
                                        if (!tagName.equalsIgnoreCase("list")) {
                                            if (!tagName.equalsIgnoreCase("map")) {
                                                if (!tagName.equalsIgnoreCase("bag")) {
                                                    if (!tagName.equalsIgnoreCase("array")) {
                                                        if (!tagName.equalsIgnoreCase("primitive-array")) {
                                                            if (!tagName.equalsIgnoreCase("subclass")
                                                                    && !tagName.equalsIgnoreCase("joined-subclass")
                                                                    && !tagName.equalsIgnoreCase("union-subclass")) {
                                                                super.analyzeElement(xmlElementNode, map1, map3, map2, twoKeyMap);
                                                            } else {
                                                                this.addClassAttributeReference(xmlElementNode, this.defaultPackage, "name", map1);
                                                                this.addClassAttributeReference(xmlElementNode, this.defaultPackage, "extends", map1);
                                                                this.addClassAttributeReference(xmlElementNode, this.defaultPackage, "entity-name", map1);
                                                                this.addClassAttributeReference(xmlElementNode, this.defaultPackage, "persister", map1);
                                                            }

                                                            return;
                                                        }

                                                        hibernateMappingHandler1 = this;
                                                        xmlElementNode2 = xmlElementNode;
                                                        text8 = "name";
                                                    } else {
                                                        hibernateMappingHandler1 = this;
                                                        xmlElementNode2 = xmlElementNode;
                                                        text8 = "name";
                                                    }
                                                } else {
                                                    hibernateMappingHandler1 = this;
                                                    xmlElementNode2 = xmlElementNode;
                                                    text8 = "name";
                                                }
                                            } else {
                                                hibernateMappingHandler1 = this;
                                                xmlElementNode2 = xmlElementNode;
                                                text8 = "name";
                                            }
                                        } else {
                                            hibernateMappingHandler1 = this;
                                            xmlElementNode2 = xmlElementNode;
                                            text8 = "name";
                                        }
                                    } else {
                                        hibernateMappingHandler1 = this;
                                        xmlElementNode2 = xmlElementNode;
                                        text8 = "name";
                                    }

                                    hibernateMappingHandler1.addPropertyReference(xmlElementNode2, text8, map3, map2, twoKeyMap);
                                    ObservableHolder observableHolder2 = xmlElementNode.getAttributeValue("sort");
                                    if (observableHolder2 != null
                                            && !observableHolder2.isValueNull()
                                            && !((String) observableHolder2.getValue()).equals("unsorted")
                                            && !((String) observableHolder2.getValue()).equals("natural")) {
                                        String text14 = "reference in '" + super.resourceName + "' by '" + tagName + "' tag '" + "sort" + "' attribute";
                                        this.addClassAttributeReference(xmlElementNode, this.defaultPackage, "sort", text14, map1);
                                        return;
                                    }
                                }
                                return;
                            }

                            hibernateMappingHandler1 = this;
                            xmlElementNode2 = xmlElementNode;
                            text8 = "name";
                        } else {
                            hibernateMappingHandler1 = this;
                            xmlElementNode2 = xmlElementNode;
                            text8 = "name";
                        }
                    } else {
                        hibernateMappingHandler1 = this;
                        xmlElementNode2 = xmlElementNode;
                        text8 = "name";
                    }
                } else {
                    hibernateMappingHandler1 = this;
                    xmlElementNode2 = xmlElementNode;
                    text8 = "name";
                }
            } else {
                hibernateMappingHandler1 = this;
                xmlElementNode2 = xmlElementNode;
                text8 = "name";
            }

            hibernateMappingHandler1.addPropertyReference(xmlElementNode2, text8, map3, map2, twoKeyMap);
            ArrayList arrayList = new ArrayList();
            if (xmlElementNode.getAttributeValue("class") != null) {
                String text15 = "reference in '" + super.resourceName + "' by '" + tagName + "' tag '" + "class" + "' attribute";
                ProgramClass programClass4 = this.addClassAttributeReference(xmlElementNode, this.defaultPackage, "class", text15, map1);
                if (programClass4 != null) {
                    arrayList.add(programClass4);
                }
            }

            if ((tagName.equalsIgnoreCase("many-to-one") || tagName.equalsIgnoreCase("one-to-one")) && xmlElementNode.getAttributeValue("entity-name") != null) {
                String text16 = "reference in '" + super.resourceName + "' by '" + tagName + "' tag '" + "entity-name" + "' attribute";
                ProgramClass programClass5 = this.addClassAttributeReference(xmlElementNode, this.defaultPackage, "entity-name", text16, map1);
                if (programClass5 != null) {
                    arrayList.add(programClass5);
                }
            }

            XmlElementNode xmlElementNode1;
            String text17;
            if (!tagName.equalsIgnoreCase("property")) {
                if (xmlElementNode.getAttributeValue("access") != null) {
                    String text18 = "reference in '" + super.resourceName + "' by '" + tagName + "' tag '" + "access" + "' attribute";
                    this.addClassAttributeReference(xmlElementNode, this.defaultPackage, "access", text18, map1);
                    xmlElementNode1 = xmlElementNode;
                    text17 = "type";
                } else {
                    xmlElementNode1 = xmlElementNode;
                    text17 = "type";
                }
            } else {
                xmlElementNode1 = xmlElementNode;
                text17 = "type";
            }

            if (xmlElementNode1.getAttributeValue(text17) != null) {
                String text19 = "reference in '" + super.resourceName + "' by '" + tagName + "' tag '" + "type" + "' attribute";
                this.addClassAttributeReference(xmlElementNode, this.defaultPackage, "type", text19, map1);
            }

            if ((tagName.equalsIgnoreCase("one-to-one") || tagName.equalsIgnoreCase("many-to-one")) && xmlElementNode.getAttributeValue("property-ref") != null) {
                ObservableHolder observableHolder6 = xmlElementNode.getAttributeValue("property-ref");
                if (observableHolder6 != null && !observableHolder6.isValueNull()) {
                    String text20 = (String) observableHolder6.getValue();
                    String text21 = "reference in '" + super.resourceName + "' by '" + tagName + "' tag '" + "property-ref" + "' attribute";
                    if (arrayList.size() > 0) {
                        if (!this.useFieldAccess) {
                            Iterator iterator = arrayList.iterator();

                            while (iterator.hasNext()) {
                                ProgramClass programClass1 = (ProgramClass) iterator.next();
                                this.addPropertyAccessorReferences(programClass1, text20, map2, twoKeyMap, text21);
                            }
                        } else {
                            Iterator iterator1 = arrayList.iterator();

                            while (iterator1.hasNext()) {
                                ProgramClass programClass6 = (ProgramClass) iterator1.next();
                                this.addFieldReference(programClass6, text20, map3, text21);
                            }
                        }
                    } else if (xmlElementNode.getAttributeValue("name") != null && this.currentClass != null) {
                        String text22 = (String) xmlElementNode.getAttributeValue("name").getValue();
                        AbstractFieldInfo[] abstractFieldInfos = this.currentClass.findFieldsByName(text22);
                        if (abstractFieldInfos.length == 1) {
                            ProgramClass programClass2 = this.findProgramClass(abstractFieldInfos[0].getTypeName());
                            if (programClass2 != null) {
                                if (!this.useFieldAccess) {
                                    this.addPropertyAccessorReferences(programClass2, text20, map2, twoKeyMap, text21);
                                } else {
                                    this.addFieldReference(programClass2, text20, map3, text21);
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    public void addPropertyReference(XmlElementNode xmlElementNode, String text, Map map1, Map map2,
            TwoKeyMap twoKeyMap) throws ZKMException, IOException {
        ObservableHolder observableHolder = xmlElementNode.getAttributeValue(text);
        if (observableHolder != null) {
            String text2 = (String) observableHolder.getValue();
            String tagName = xmlElementNode.getTagName();
            if (this.currentClass != null) {
                String text3 = "reference in '" + super.resourceName + "' by '" + tagName + "' tag '" + text + "' attribute";
                if (!this.useFieldAccess) {
                    this.addPropertyAccessorReferences(this.currentClass, text2, map2, twoKeyMap, text3);
                } else {
                    this.addFieldReference(this.currentClass, text2, map1, text3);
                }
            }
        }
    }

    public void updatePropertyName(String text, String text2, ObservableHolder observableHolder,
            ProgramClass programClass1) throws ZKMException, IOException {
        String dottedClassName = programClass1.getDottedClassName();
        if (!this.useFieldAccess) {
            String text3 = null;
            String text4 = XmlConfigFileHandler.buildAccessorName("set", text2);
            String text5 = this.lookupRenamedMethodName(dottedClassName, text4, BeanPropertyXmlHandler.SETTER_DESCRIPTOR, 1);
            if (text5 == null && text.equalsIgnoreCase("id")) {
                text5 = this.lookupRenamedMethodName(dottedClassName, text4, BeanPropertyXmlHandler.SETTER_DESCRIPTOR, 2);
            }

            String text6;
            if (text5 != null) {
                String propertyNameFromAccessor = this.getPropertyNameFromAccessor("set", text5, text2);
                if (propertyNameFromAccessor == null) {
                    super.messageReporter
                            .reportError(
                                    "ERROR:",
                                    "Could not retain bean format for property '"
                                            + text2
                                            + "' in  XML file '"
                                            + super.resourceName
                                            + "' : '"
                                            + text4
                                            + "' '"
                                            + text5
                                            + "' : '"
                                            + programClass1.getDisplayLocationName()
                                            + "' (4)"
                            );
                    text6 = "get";
                } else {
                    text3 = propertyNameFromAccessor;
                    observableHolder.setValue(propertyNameFromAccessor);
                    text6 = "get";
                }
            } else {
                text6 = "get";
            }

            String text7 = XmlConfigFileHandler.buildAccessorName(text6, text2);
            String text8 = this.lookupRenamedMethodName(dottedClassName, text7, BeanPropertyXmlHandler.GETTER_DESCRIPTOR, 1);
            if (text8 != null) {
                String propertyNameFromAccessor2 = this.getPropertyNameFromAccessor("get", text8, text2);
                if (propertyNameFromAccessor2 == null) {
                    super.messageReporter
                            .reportError(
                                    "ERROR:",
                                    "Could not retain bean format for property '"
                                            + text2
                                            + "' in  XML file '"
                                            + super.resourceName
                                            + "' : '"
                                            + text7
                                            + "' '"
                                            + text8
                                            + "' : '"
                                            + programClass1.getDisplayLocationName()
                                            + "' (5)"
                            );
                } else {
                    if (text3 == null) {
                        text3 = propertyNameFromAccessor2;
                    } else {
                        boolean flag = text3.equals(propertyNameFromAccessor2);
                        String[] strings = new String[]{
                                "Could not retain bean format for property '"
                                        + text2
                                        + "' in  XML file '"
                                        + super.resourceName
                                        + "' : Clashing new values '"
                                        + text3
                                        + "' '"
                                        + propertyNameFromAccessor2
                                        + "' : '"
                                        + programClass1.getDisplayLocationName()
                                        + "' (A)"
                        };
                        ZKMAssert.assertTrue(flag, strings);
                    }

                    observableHolder.setValue(propertyNameFromAccessor2);
                }
            }

            String text9 = XmlConfigFileHandler.buildAccessorName("is", text2);
            String text10 = this.lookupRenamedMethodName(
                    dottedClassName,
                    text9,
                    HiddenOptionFlags.USE_BOOLEAN_IS_GETTER_TYPE ? BeanPropertyXmlHandler.BOOLEAN_GETTER_DESCRIPTOR : BeanPropertyXmlHandler.GETTER_DESCRIPTOR,
                    1
            );
            if (text10 != null) {
                String propertyNameFromAccessor3 = this.getPropertyNameFromAccessor("is", text10, text2);
                if (propertyNameFromAccessor3 == null) {
                    super.messageReporter
                            .reportError(
                                    "ERROR:",
                                    "Could not retain bean format for property '"
                                            + text2
                                            + "' in  XML file '"
                                            + super.resourceName
                                            + "' : '"
                                            + text9
                                            + "' '"
                                            + text10
                                            + "' : '"
                                            + programClass1.getDisplayLocationName()
                                            + "' (6)"
                            );
                } else {
                    if (text3 != null) {
                        boolean flag2 = text3.equals(propertyNameFromAccessor3);
                        String[] strings1 = new String[]{
                                "Could not retain bean format for property '"
                                        + text2
                                        + "' in  XML file '"
                                        + super.resourceName
                                        + "' : Clashing new values '"
                                        + text3
                                        + "' '"
                                        + propertyNameFromAccessor3
                                        + "' : '"
                                        + programClass1.getDisplayLocationName()
                                        + "' (B)"
                        };
                        ZKMAssert.assertTrue(flag2, strings1);
                    }

                    observableHolder.setValue(propertyNameFromAccessor3);
                }
            }
        } else {
            String renamedFieldName = this.getRenamedFieldName(dottedClassName, text2);
            observableHolder.setValue(renamedFieldName);
        }
    }

    @Override
    public void rewriteElement(Object xmlElementNode6, Object list2) throws ZKMException, IOException {
        XmlElementNode xmlElementNode = (XmlElementNode) xmlElementNode6;
        boolean predicateFlag = XmlConfigFileHandler.getPredicateFlag();
        String tagName = xmlElementNode.getTagName();
        boolean flag = predicateFlag;
        if (tagName.equalsIgnoreCase("hibernate-mapping")) {
            ObservableHolder observableHolder = xmlElementNode.getAttributeValue("package");
            XmlElementNode xmlElementNode1;
            String text;
            if (observableHolder != null) {
                String text2 = (String) observableHolder.getValue();
                if (text2 != null) {
                    if (text2.length() > 0) {
                        this.defaultPackage = text2;
                        observableHolder.setValue(this.renameDirectoryPath(text2));
                        xmlElementNode1 = xmlElementNode;
                        text = "default-access";
                    } else {
                        xmlElementNode1 = xmlElementNode;
                        text = "default-access";
                    }
                } else {
                    xmlElementNode1 = xmlElementNode;
                    text = "default-access";
                }
            } else {
                xmlElementNode1 = xmlElementNode;
                text = "default-access";
            }

            String text3 = text;
            ObservableHolder observableHolder3 = xmlElementNode1.getAttributeValue(text3);
            if (observableHolder3 != null) {
                String text4 = (String) observableHolder3.getValue();
                if (text4 != null) {
                    this.useFieldAccess = text4.equals("field");
                }
            }
        } else if (tagName.equalsIgnoreCase("class")) {
            ProgramClass programClass2 = this.updateClassAttribute(xmlElementNode, "name");
            HibernateMappingHandler hibernateMappingHandler1;
            XmlElementNode xmlElementNode3;
            String text5;
            if (programClass2 != null) {
                this.currentClass = programClass2;
                hibernateMappingHandler1 = this;
                xmlElementNode3 = xmlElementNode;
                text5 = "persister";
            } else {
                hibernateMappingHandler1 = this;
                xmlElementNode3 = xmlElementNode;
                text5 = "persister";
            }

            hibernateMappingHandler1.updateClassAttribute(xmlElementNode3, text5);
            this.updateClassAttribute(xmlElementNode, "entity-name");
        } else {
            label162:
            {
                label170:
                {
                    HibernateMappingHandler hibernateMappingHandler2;
                    XmlElementNode xmlElementNode4;
                    String text6;
                    if (!tagName.equalsIgnoreCase("id")) {
                        if (!tagName.equalsIgnoreCase("property")) {
                            if (!tagName.equalsIgnoreCase("many-to-one")) {
                                if (!tagName.equalsIgnoreCase("one-to-one")) {
                                    if (!tagName.equalsIgnoreCase("composite-id")) {
                                        break label170;
                                    }

                                    hibernateMappingHandler2 = this;
                                    xmlElementNode4 = xmlElementNode;
                                    text6 = "entity-name";
                                } else {
                                    hibernateMappingHandler2 = this;
                                    xmlElementNode4 = xmlElementNode;
                                    text6 = "entity-name";
                                }
                            } else {
                                hibernateMappingHandler2 = this;
                                xmlElementNode4 = xmlElementNode;
                                text6 = "entity-name";
                            }
                        } else {
                            hibernateMappingHandler2 = this;
                            xmlElementNode4 = xmlElementNode;
                            text6 = "entity-name";
                        }
                    } else {
                        hibernateMappingHandler2 = this;
                        xmlElementNode4 = xmlElementNode;
                        text6 = "entity-name";
                    }

                    hibernateMappingHandler2.updateClassAttribute(xmlElementNode4, text6);
                    ObservableHolder observableHolder1 = xmlElementNode.getAttributeValue("name");
                    if (observableHolder1 != null) {
                        String text7 = (String) observableHolder1.getValue();
                        if (this.currentClass != null) {
                            this.updatePropertyName(tagName, text7, observableHolder1, this.currentClass);
                        }
                    }

                    ProgramClass programClass3 = this.updateClassAttribute(xmlElementNode, "class");
                    this.updateClassAttribute(xmlElementNode, "type");
                    this.updateClassAttribute(xmlElementNode, "access");
                    if ((tagName.equalsIgnoreCase("one-to-one") || tagName.equalsIgnoreCase("many-to-one"))
                            && xmlElementNode.getAttributeValue("property-ref") != null) {
                        ObservableHolder observableHolder4 = xmlElementNode.getAttributeValue("property-ref");
                        if (observableHolder4 != null && !observableHolder4.isValueNull()) {
                            String text8 = (String) observableHolder4.getValue();
                            if (programClass3 != null) {
                                this.updatePropertyName(tagName, text8, observableHolder4, programClass3);
                            } else if (xmlElementNode.getAttributeValue("name") != null && this.currentClass != null) {
                                String renamedFieldName = this.getRenamedFieldName(this.currentClass.getClassName(), (String) xmlElementNode.getAttributeValue("name").getValue());
                                AbstractFieldInfo[] abstractFieldInfos = this.currentClass.findFieldsByName(renamedFieldName);
                                if (abstractFieldInfos.length == 1) {
                                    ProgramClass programClass1 = this.findProgramClass(abstractFieldInfos[0].getTypeName());
                                    if (programClass1 != null) {
                                        this.updatePropertyName(tagName, text8, observableHolder4, programClass1);
                                    }
                                }
                            }
                        }
                    }

                    if (!flag) {
                        break label162;
                    }
                }

                if (tagName.equalsIgnoreCase("generator")) {
                    this.updateClassAttribute(xmlElementNode, "class");
                    this.updateClassAttribute(xmlElementNode, "entity-name");
                } else {
                    label171:
                    {
                        if (tagName.equalsIgnoreCase("one-to-many") || tagName.equalsIgnoreCase("map-key-many-to-many")) {
                            this.updateClassAttribute(xmlElementNode, "class");
                            this.updateClassAttribute(xmlElementNode, "entity-name");
                            if (!flag) {
                                break label171;
                            }
                        }

                        if (tagName.equalsIgnoreCase("many-to-many")) {
                            this.updateClassAttribute(xmlElementNode, "entity-name");
                            if (!flag) {
                                break label171;
                            }
                        }

                        if (tagName.equalsIgnoreCase("set")
                                || tagName.equalsIgnoreCase("list")
                                || tagName.equalsIgnoreCase("map")
                                || tagName.equalsIgnoreCase("bag")
                                || tagName.equalsIgnoreCase("array")
                                || tagName.equalsIgnoreCase("primitive-array")) {
                            XmlElementNode xmlElementNode2;
                            String text9;
                            if (this.currentClass != null) {
                                this.updatePropertyAttribute(xmlElementNode, this.currentClass);
                                xmlElementNode2 = xmlElementNode;
                                text9 = "sort";
                            } else {
                                xmlElementNode2 = xmlElementNode;
                                text9 = "sort";
                            }

                            String text10 = text9;
                            ObservableHolder observableHolder2 = xmlElementNode2.getAttributeValue(text10);
                            if (observableHolder2 != null
                                    && !observableHolder2.isValueNull()
                                    && !((String) observableHolder2.getValue()).equals("unsorted")
                                    && !((String) observableHolder2.getValue()).equals("natural")) {
                                this.updateClassAttribute(xmlElementNode, "sort");
                            }

                            if (!flag) {
                                break label171;
                            }
                        }

                        label120:
                        {
                            HibernateMappingHandler hibernateMappingHandler3;
                            XmlElementNode xmlElementNode5;
                            String text11;
                            if (!tagName.equalsIgnoreCase("subclass")) {
                                if (!tagName.equalsIgnoreCase("joined-subclass")) {
                                    if (!tagName.equalsIgnoreCase("union-subclass")) {
                                        break label120;
                                    }

                                    hibernateMappingHandler3 = this;
                                    xmlElementNode5 = xmlElementNode;
                                    text11 = "name";
                                } else {
                                    hibernateMappingHandler3 = this;
                                    xmlElementNode5 = xmlElementNode;
                                    text11 = "name";
                                }
                            } else {
                                hibernateMappingHandler3 = this;
                                xmlElementNode5 = xmlElementNode;
                                text11 = "name";
                            }

                            hibernateMappingHandler3.updateClassAttribute(xmlElementNode5, text11);
                            this.updateClassAttribute(xmlElementNode, "extends");
                            this.updateClassAttribute(xmlElementNode, "entity-name");
                            this.updateClassAttribute(xmlElementNode, "persister");
                            if (!flag) {
                                break label171;
                            }
                        }

                        Enumeration enumeration = xmlElementNode.getAttributeNames();

                        while (enumeration.hasMoreElements()) {
                            String text12 = (String) enumeration.nextElement();
                            ObservableHolder observableHolder5 = xmlElementNode.getAttributeValue(text12);
                            observableHolder5.setValue(this.updateReferenceValue((String) observableHolder5.getValue(), text12, false));
                        }
                    }
                }
            }
        }

        ((List) list2).add(xmlElementNode);
    }

    public void updatePropertyAttribute(XmlElementNode xmlElementNode,
            ProgramClass programClass1) throws ZKMException, IOException {
        ObservableHolder observableHolder = xmlElementNode.getAttributeValue("name");
        if (observableHolder != null) {
            String tagName = xmlElementNode.getTagName();
            String text = (String) observableHolder.getValue();
            if (programClass1 != null) {
                this.updatePropertyName(tagName, text, observableHolder, programClass1);
            }
        }
    }
}
