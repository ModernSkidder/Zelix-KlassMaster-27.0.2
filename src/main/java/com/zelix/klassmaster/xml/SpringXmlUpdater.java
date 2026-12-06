package com.zelix.klassmaster.xml;

import com.zelix.klassmaster.classfile.MethodSignature;
import com.zelix.klassmaster.classfile.ProgramClass;
import com.zelix.klassmaster.classfile.hierarchy.ClassHierarchyNode;
import com.zelix.klassmaster.classfile.hierarchy.ClassMemberLookup;
import com.zelix.klassmaster.classfile.hierarchy.ClassResolver;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.log.MessageReporter;
import com.zelix.klassmaster.util.*;

import java.io.IOException;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public class SpringXmlUpdater extends BeanPropertyXmlHandler {
    public final Map beanClasses = ZKMUtils.createHashMap();
    public final Map factoryMethodReferences = ZKMUtils.createHashMap();

    public SpringXmlUpdater(String text, EnumerableMap enumerableMap, ReadOnlyMultiMap readOnlyMultiMap,
            ReadOnlyMultiMap readOnlyMultiMap1, ResourcePathTranslator resourcePathTranslator1,
            ClassMemberLookup classMemberLookup1, ClassResolver classResolver1, MessageReporter messageReporter1) {
        super(text, enumerableMap, readOnlyMultiMap, readOnlyMultiMap1, resourcePathTranslator1, classMemberLookup1, classResolver1, messageReporter1);
    }

    public SpringXmlUpdater(String text, ClassMemberLookup classMemberLookup1, ClassResolver classResolver1,
            MessageReporter messageReporter1) {
        super(text, classMemberLookup1, classResolver1, messageReporter1);
    }

    @Override
    public void beforeFlushOutput() throws ZKMException, IOException {
        boolean flag = XmlConfigFileHandler.alwaysTrue();
        Iterator iterator = this.factoryMethodReferences.entrySet().iterator();
        boolean flag2 = flag;

        while (iterator.hasNext()) {
            Entry entry = (Entry) iterator.next();
            String text = (String) entry.getKey();
            XmlMethodReference xmlMethodReference = (XmlMethodReference) entry.getValue();
            String beanNameOf = XmlMethodReference.getBeanNameOf(xmlMethodReference);
            ObservableHolder observableHolder = XmlMethodReference.getMethodNameHolderOf(xmlMethodReference);
            String referenceDescriptionOf = XmlMethodReference.getReferenceDescriptionOf(xmlMethodReference);
            ProgramClass programClass1 = (ProgramClass) this.beanClasses.get(beanNameOf);
            if (programClass1 != null) {
                ObservableHolder observableHolder1 = new ObservableHolder();
                BooleanFlag booleanFlag = new BooleanFlag();
                String value = this.resolveRenamedMethodName(programClass1.getDottedClassName(), text, 0, observableHolder1, booleanFlag);
                if (value != null) {
                    if (!text.equals(value)) {
                        observableHolder.setValue(value);
                    }
                } else if (booleanFlag.getValue()) {
                    super.messageReporter
                            .reportError(
                                    "ERROR:",
                                    "Could not update method name \""
                                            + text
                                            + "\" in  XML file \""
                                            + super.resourceName
                                            + "\" : \""
                                            + referenceDescriptionOf
                                            + "\" : \""
                                            + (String) observableHolder1.getValue()
                                            + "\""
                            );
                }
            }

            if (!flag2) {
                break;
            }
        }
    }

    @Override
    public void finishAnalysis(Object map, Object twoKeyMap2) throws ZKMException, IOException {
        Map map1 = (Map) map;
        TwoKeyMap twoKeyMap = (TwoKeyMap) twoKeyMap2;
        Iterator iterator = this.factoryMethodReferences.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry entry = (Entry) iterator.next();
            String text = (String) entry.getKey();
            XmlMethodReference xmlMethodReference = (XmlMethodReference) entry.getValue();
            String beanNameOf = XmlMethodReference.getBeanNameOf(xmlMethodReference);
            String referenceDescriptionOf = XmlMethodReference.getReferenceDescriptionOf(xmlMethodReference);
            ProgramClass programClass1 = (ProgramClass) this.beanClasses.get(beanNameOf);
            if (programClass1 != null) {
                this.addHierarchyMethodReferences(
                        programClass1, text, (String) null, null, BeanPropertyXmlHandler.ANY_METHOD_DESCRIPTOR, 0, map1, twoKeyMap, referenceDescriptionOf
                );
            }
        }
    }

    @Override
    public void rewriteElement(Object xmlElementNode3, Object list) throws ZKMException, IOException {
        com.zelix.klassmaster.xml.XmlElementNode xmlElementNode2 = null;
        com.zelix.klassmaster.xml.XmlElementNode xmlElementNode1 = null;
        XmlElementNode xmlElementNode = (XmlElementNode) xmlElementNode3;
        boolean flag = XmlConfigFileHandler.alwaysTrue();
        String tagName = xmlElementNode.getTagName();
        String openElementName = this.getOpenElementName(1);
        boolean flag2 = flag;
        ProgramClass programClass1 = null;
        String renamedClassName = null;
        if (tagName.equalsIgnoreCase("bean")) {
            ObservableHolder observableHolder = xmlElementNode.getAttributeValue("class");
            if (observableHolder != null) {
                String text = (String) observableHolder.getValue();
                renamedClassName = this.getRenamedClassName(text);
                if (!text.equals(renamedClassName)) {
                    observableHolder.setValue(renamedClassName);
                }

                if (renamedClassName != null) {
                    programClass1 = ClassHierarchyNode.findProgramClass(ZKMUtils.dotsToSlashes(renamedClassName));
                }
            }

            ObservableHolder observableHolder1 = xmlElementNode.getAttributeValue("id");
            if (observableHolder1 != null) {
                String text2 = (String) observableHolder1.getValue();
                if (programClass1 != null) {
                    this.beanClasses.put(text2, programClass1);
                    renamedClassName = programClass1.getDottedClassName();
                }
            }

            String text3 = null;
            ObservableHolder observableHolder2 = xmlElementNode.getAttributeValue("factory-ref");
            if (observableHolder2 != null) {
                text3 = (String) observableHolder2.getValue();
                if (programClass1 == null) {
                    programClass1 = (ProgramClass) this.beanClasses.get(text3);

                }
            }

            Enumeration enumeration = xmlElementNode.getAttributeNames();

            while (enumeration.hasMoreElements()) {
                String text4 = (String) enumeration.nextElement();
                ObservableHolder observableHolder3 = xmlElementNode.getAttributeValue(text4);
                String text5 = (String) observableHolder3.getValue();
                if (!text4.equalsIgnoreCase("class") && !text4.equalsIgnoreCase("id") && !text4.equalsIgnoreCase("factory-ref")) {
                    if (text4.equalsIgnoreCase("init-method")) {
                        MethodSignature methodSignature1 = new MethodSignature(text5, "()V");
                        String renamedMethodName = this.getRenamedMethodName(renamedClassName, methodSignature1, new BooleanFlag());
                        if (!text5.equals(renamedMethodName)) {
                            observableHolder3.setValue(renamedMethodName);
                        }
                    } else if (text4.equalsIgnoreCase("destroy-method")) {
                        MethodSignature methodSignature2 = new MethodSignature(text5, "()V");
                        String renamedMethodName2 = this.getRenamedMethodName(renamedClassName, methodSignature2, new BooleanFlag());
                        if (!text5.equals(renamedMethodName2)) {
                            observableHolder3.setValue(renamedMethodName2);
                        }
                    } else {
                        label213:
                        if (text4.equalsIgnoreCase("factory-method")) {
                            if (renamedClassName != null) {
                                ObservableHolder observableHolder16 = new ObservableHolder();
                                BooleanFlag booleanFlag4 = new BooleanFlag();
                                String value2 = this.resolveRenamedMethodName(renamedClassName, text5, 0, observableHolder16, booleanFlag4);
                                if (value2 != null) {
                                    if (!text5.equals(value2)) {
                                        observableHolder3.setValue(value2);
                                    }
                                } else if (booleanFlag4.getValue()) {
                                    super.messageReporter
                                            .reportError(
                                                    "ERROR:",
                                                    "Could not update '"
                                                            + text4
                                                            + "' attribute of tag '"
                                                            + tagName
                                                            + "' in  XML file '"
                                                            + super.resourceName
                                                            + "' : existing value is '"
                                                            + text5
                                                            + "' : \""
                                                            + (String) observableHolder16.getValue()
                                                            + "\""
                                            );
                                }

                                if (flag2) {
                                    break label213;
                                }
                            }

                            if (text3 != null) {
                                String text6 = "reference in '" + super.resourceName + "' by '" + "factory-method" + "' attribute in '" + tagName + "' tag";
                                this.factoryMethodReferences.put(text5, new XmlMethodReference(45314913602850L, text3, observableHolder3, text6, null));
                            }
                        }
                    }
                }

                if (!flag2) {
                    break;
                }
            }
        } else if (tagName.equalsIgnoreCase("property") && openElementName != null && openElementName.equalsIgnoreCase("bean")) {
            ObservableHolder observableHolder6 = xmlElementNode.getAttributeValue("name");
            if (observableHolder6 != null) {
                String text7 = (String) observableHolder6.getValue();
                String text8 = this.findEnclosingBeanClassName();
                if (text8 != null) {
                    renamedClassName = this.getRenamedClassName(text8);
                    this.resolveRenamedPropertyName(renamedClassName, text8, text7, observableHolder6);
                }
            }
        } else {
            label240:
            {
                if (tagName.equalsIgnoreCase("registration-listener")) {
                    ObservableHolder observableHolder4 = xmlElementNode.getAttributeValue("ref");
                    if (observableHolder4 != null) {
                        ProgramClass programClass2;
                        String text9;
                        String text10;
                        String text11;
                        text9 = (String) observableHolder4.getValue();
                        programClass2 = (ProgramClass) this.beanClasses.get(text9);
                        text10 = "reference in '" + super.resourceName + "' by '" + "registration-listener" + "' tag";
                        ObservableHolder observableHolder8 = xmlElementNode.getAttributeValue("registration-method");
                        label193:
                        if (observableHolder8 != null) {
                            String text12 = (String) observableHolder8.getValue();
                            Map map1;
                            if (programClass2 != null) {
                                ObservableHolder observableHolder12 = new ObservableHolder();
                                BooleanFlag booleanFlag = new BooleanFlag();
                                String value3 = this.resolveRenamedMethodName(programClass2.getDottedClassName(), text12, 0, observableHolder12, booleanFlag);
                                if (value3 != null) {
                                    if (!text12.equals(value3)) {
                                        observableHolder8.setValue(value3);
                                    }
                                } else if (booleanFlag.getValue()) {
                                    super.messageReporter
                                            .reportError(
                                                    "ERROR:",
                                                    "Could not update 'registration-method' attribute of tag '"
                                                            + tagName
                                                            + "' in  XML file '"
                                                            + super.resourceName
                                                            + "' : existing value is '"
                                                            + text12
                                                            + "' : \""
                                                            + (String) observableHolder12.getValue()
                                                            + "\""
                                            );
                                }

                                if (flag2) {
                                    xmlElementNode1 = xmlElementNode;
                                    text11 = "unregistration-method";
                                    break label193;
                                }

                                map1 = this.factoryMethodReferences;
                            } else {
                                map1 = this.factoryMethodReferences;
                            }

                            map1.put(text12, new XmlMethodReference(45314913602850L, text9, observableHolder8, text10, null));
                            xmlElementNode1 = xmlElementNode;
                            text11 = "unregistration-method";
                        } else {
                            xmlElementNode1 = xmlElementNode;
                            text11 = "unregistration-method";
                        }

                        String text13 = text11;
                        ObservableHolder observableHolder10 = xmlElementNode1.getAttributeValue(text13);
                        label184:
                        if (observableHolder10 != null) {
                            String text14 = (String) observableHolder10.getValue();
                            Map map2;
                            if (programClass2 != null) {
                                ObservableHolder observableHolder14 = new ObservableHolder();
                                BooleanFlag booleanFlag2 = new BooleanFlag();
                                String value6 = this.resolveRenamedMethodName(programClass2.getDottedClassName(), text14, 0, observableHolder14, booleanFlag2);
                                if (value6 != null) {
                                    if (!text14.equals(value6)) {
                                        observableHolder10.setValue(value6);
                                    }
                                } else if (booleanFlag2.getValue()) {
                                    super.messageReporter
                                            .reportError(
                                                    "ERROR:",
                                                    "Could not update 'unregistration-method' attribute of tag '"
                                                            + tagName
                                                            + "' in  XML file '"
                                                            + super.resourceName
                                                            + "' : existing value is '"
                                                            + text14
                                                            + "' : \""
                                                            + (String) observableHolder14.getValue()
                                                            + "\""
                                            );
                                }

                                if (flag2) {
                                    break label184;
                                }

                                map2 = this.factoryMethodReferences;
                            } else {
                                map2 = this.factoryMethodReferences;
                            }

                            map2.put(text14, new XmlMethodReference(45314913602850L, text9, observableHolder10, text10, null));
                        }
                    }

                    if (flag2) {
                        break label240;
                    }
                }

                if (tagName.equalsIgnoreCase("reference-listener")) {
                    ObservableHolder observableHolder5 = xmlElementNode.getAttributeValue("ref");
                    if (observableHolder5 != null) {
                        ProgramClass programClass3;
                        String text15;
                        String text16;
                        String text17;
                        text15 = (String) observableHolder5.getValue();
                        programClass3 = (ProgramClass) this.beanClasses.get(text15);
                        text16 = "reference in '" + super.resourceName + "' by '" + "reference-listener" + "' tag";
                        ObservableHolder observableHolder9 = xmlElementNode.getAttributeValue("bind-method");
                        label170:
                        if (observableHolder9 != null) {
                            String text18 = (String) observableHolder9.getValue();
                            Map map3;
                            if (programClass3 != null) {
                                ObservableHolder observableHolder13 = new ObservableHolder();
                                BooleanFlag booleanFlag1 = new BooleanFlag();
                                String value7 = this.resolveRenamedMethodName(programClass3.getDottedClassName(), text18, 0, observableHolder13, booleanFlag1);
                                if (value7 != null) {
                                    if (!text18.equals(value7)) {
                                        observableHolder9.setValue(value7);
                                    }
                                } else if (booleanFlag1.getValue()) {
                                    super.messageReporter
                                            .reportError(
                                                    "ERROR:",
                                                    "Could not update 'bind-method' attribute of tag '"
                                                            + tagName
                                                            + "' in  XML file '"
                                                            + super.resourceName
                                                            + "' : existing value is '"
                                                            + text18
                                                            + "' : \""
                                                            + (String) observableHolder13.getValue()
                                                            + "\""
                                            );
                                }

                                if (flag2) {
                                    xmlElementNode2 = xmlElementNode;
                                    text17 = "unbind-method";
                                    break label170;
                                }

                                map3 = this.factoryMethodReferences;
                            } else {
                                map3 = this.factoryMethodReferences;
                            }

                            map3.put(text18, new XmlMethodReference(45314913602850L, text15, observableHolder9, text16, null));
                            xmlElementNode2 = xmlElementNode;
                            text17 = "unbind-method";
                        } else {
                            xmlElementNode2 = xmlElementNode;
                            text17 = "unbind-method";
                        }

                        String text19 = text17;
                        ObservableHolder observableHolder11 = xmlElementNode2.getAttributeValue(text19);
                        label161:
                        if (observableHolder11 != null) {
                            String text20 = (String) observableHolder11.getValue();
                            Map map4;
                            if (programClass3 != null) {
                                ObservableHolder observableHolder15 = new ObservableHolder();
                                BooleanFlag booleanFlag3 = new BooleanFlag();
                                String value8 = this.resolveRenamedMethodName(programClass3.getDottedClassName(), text20, 0, observableHolder15, booleanFlag3);
                                if (value8 != null) {
                                    if (!text20.equals(value8)) {
                                        observableHolder11.setValue(value8);
                                    }
                                } else if (booleanFlag3.getValue()) {
                                    super.messageReporter
                                            .reportError(
                                                    "ERROR:",
                                                    "Could not update 'unbind-method' attribute of tag '"
                                                            + tagName
                                                            + "' in  XML file '"
                                                            + super.resourceName
                                                            + "' : existing value is '"
                                                            + text20
                                                            + "' : \""
                                                            + (String) observableHolder15.getValue()
                                                            + "\""
                                            );
                                }

                                if (flag2) {
                                    break label161;
                                }

                                map4 = this.factoryMethodReferences;
                            } else {
                                map4 = this.factoryMethodReferences;
                            }

                            map4.put(text20, new XmlMethodReference(45314913602850L, text15, observableHolder11, text16, null));
                        }
                    }

                    if (flag2) {
                        break label240;
                    }
                }

                Enumeration enumeration1 = xmlElementNode.getAttributeNames();

                while (enumeration1.hasMoreElements()) {
                    String text21 = (String) enumeration1.nextElement();
                    ObservableHolder observableHolder7 = xmlElementNode.getAttributeValue(text21);
                    observableHolder7.setValue(this.updateReferenceValue((String) observableHolder7.getValue(), text21, false));
                }
            }
        }

        ((List) list).add(xmlElementNode);
    }

    @Override
    public void analyzeElement(XmlElementNode xmlElementNode, Map map1, Object map, Object map4,
            Object twoKeyMap2) throws ZKMException, IOException {
        Map map3 = (Map) map;
        Map map2 = (Map) map4;
        TwoKeyMap twoKeyMap = (TwoKeyMap) twoKeyMap2;
        String tagName = xmlElementNode.getTagName();
        String openElementName = this.getOpenElementName(1);
        if (tagName.equalsIgnoreCase("bean")) {
            String text = "reference in '" + super.resourceName + "' by '" + tagName + "' tag";
            String dottedClassName = null;
            ProgramClass programClass1 = null;
            ObservableHolder observableHolder = xmlElementNode.getAttributeValue("class");
            if (observableHolder != null) {
                String text2 = (String) observableHolder.getValue();
                dottedClassName = this.addClassReference(text2, map1, text + " '" + "class" + "' attribute");
                if (dottedClassName != null) {
                    programClass1 = ClassHierarchyNode.findProgramClass(ZKMUtils.dotsToSlashes(dottedClassName));
                }
            }

            ObservableHolder observableHolder1 = xmlElementNode.getAttributeValue("id");
            if (observableHolder1 != null) {
                String text3 = (String) observableHolder1.getValue();
                if (programClass1 != null) {
                    this.beanClasses.put(text3, programClass1);
                }
            }

            String text4 = null;
            ObservableHolder observableHolder2 = xmlElementNode.getAttributeValue("factory-ref");
            if (observableHolder2 != null) {
                text4 = (String) observableHolder2.getValue();
                if (programClass1 == null) {
                    programClass1 = (ProgramClass) this.beanClasses.get(text4);

                }
            }

            Enumeration enumeration = xmlElementNode.getAttributeNames();

            while (enumeration.hasMoreElements()) {
                String text5 = (String) enumeration.nextElement();
                String text6 = (String) xmlElementNode.getAttributeValue(text5).getValue();
                String text7 = text + " '" + text5 + "' attribute";
                if (!text5.equalsIgnoreCase("class") && !text5.equalsIgnoreCase("id") && !text5.equalsIgnoreCase("factory-ref")) {
                    if (text5.equalsIgnoreCase("init-method")) {
                        MethodSignature methodSignature1 = new MethodSignature(text6, "()V");
                        this.addMethodReference(dottedClassName, methodSignature1, map2, text7);
                    } else if (text5.equalsIgnoreCase("destroy-method")) {
                        MethodSignature methodSignature2 = new MethodSignature(text6, "()V");
                        this.addMethodReference(dottedClassName, methodSignature2, map2, text7);
                    } else if (text5.equalsIgnoreCase("factory-method")) {
                        if (programClass1 != null) {
                            this.addHierarchyMethodReferences(
                                    programClass1, text6, (String) null, null, BeanPropertyXmlHandler.ANY_METHOD_DESCRIPTOR, 0, map2, twoKeyMap, text
                            );
                        } else if (text4 != null) {
                            this.factoryMethodReferences.put(text6, new XmlMethodReference(text4, text));
                        }
                    }
                }
            }
        } else if (tagName.equalsIgnoreCase("service")) {
            ObservableHolder observableHolder3 = xmlElementNode.getAttributeValue("interface");
            if (observableHolder3 != null) {
                String text8 = (String) observableHolder3.getValue();
                String text9 = "reference in '" + super.resourceName + "' by '" + tagName + "' tag";
                this.addClassReference(text8, map1, text9 + " '" + "class" + "' attribute");
            }
        } else if (tagName.equalsIgnoreCase("registration-listener")) {
            ObservableHolder observableHolder4 = xmlElementNode.getAttributeValue("ref");
            if (observableHolder4 != null) {
                String text10 = (String) observableHolder4.getValue();
                ProgramClass programClass2 = (ProgramClass) this.beanClasses.get(text10);
                String text11 = "reference in '" + super.resourceName + "' by '" + "registration-listener" + "' tag";
                ObservableHolder observableHolder8 = xmlElementNode.getAttributeValue("registration-method");
                XmlElementNode xmlElementNode2;
                String text12;
                if (observableHolder8 != null) {
                    String text13 = (String) observableHolder8.getValue();
                    if (programClass2 != null) {
                        this.addHierarchyMethodReferences(
                                programClass2, text13, (String) null, null, BeanPropertyXmlHandler.ANY_METHOD_DESCRIPTOR, 0, map2, twoKeyMap, text11
                        );
                        xmlElementNode2 = xmlElementNode;
                        text12 = "unregistration-method";
                    } else {
                        this.factoryMethodReferences.put(text13, new XmlMethodReference(text10, text11));
                        xmlElementNode2 = xmlElementNode;
                        text12 = "unregistration-method";
                    }
                } else {
                    xmlElementNode2 = xmlElementNode;
                    text12 = "unregistration-method";
                }

                String text14 = text12;
                ObservableHolder observableHolder10 = xmlElementNode2.getAttributeValue(text14);
                if (observableHolder10 != null) {
                    String text15 = (String) observableHolder10.getValue();
                    if (programClass2 != null) {
                        this.addHierarchyMethodReferences(
                                programClass2, text15, (String) null, null, BeanPropertyXmlHandler.ANY_METHOD_DESCRIPTOR, 0, map2, twoKeyMap, text11
                        );
                    } else {
                        this.factoryMethodReferences.put(text15, new XmlMethodReference(text10, text11));
                    }
                }
            }
        } else if (tagName.equalsIgnoreCase("reference-listener")) {
            ObservableHolder observableHolder5 = xmlElementNode.getAttributeValue("ref");
            if (observableHolder5 != null) {
                String text16 = (String) observableHolder5.getValue();
                ProgramClass programClass3 = (ProgramClass) this.beanClasses.get(text16);
                String text17 = "reference in '" + super.resourceName + "' by '" + "reference-listener" + "' tag";
                ObservableHolder observableHolder9 = xmlElementNode.getAttributeValue("bind-method");
                XmlElementNode xmlElementNode1;
                String text18;
                if (observableHolder9 != null) {
                    String text19 = (String) observableHolder9.getValue();
                    if (programClass3 != null) {
                        this.addHierarchyMethodReferences(
                                programClass3, text19, (String) null, null, BeanPropertyXmlHandler.ANY_METHOD_DESCRIPTOR, 0, map2, twoKeyMap, text17
                        );
                        xmlElementNode1 = xmlElementNode;
                        text18 = "unbind-method";
                    } else {
                        this.factoryMethodReferences.put(text19, new XmlMethodReference(text16, text17));
                        xmlElementNode1 = xmlElementNode;
                        text18 = "unbind-method";
                    }
                } else {
                    xmlElementNode1 = xmlElementNode;
                    text18 = "unbind-method";
                }

                String text20 = text18;
                ObservableHolder observableHolder11 = xmlElementNode1.getAttributeValue(text20);
                if (observableHolder11 != null) {
                    String text21 = (String) observableHolder11.getValue();
                    if (programClass3 != null) {
                        this.addHierarchyMethodReferences(
                                programClass3, text21, (String) null, null, BeanPropertyXmlHandler.ANY_METHOD_DESCRIPTOR, 0, map2, twoKeyMap, text17
                        );
                    } else {
                        this.factoryMethodReferences.put(text21, new XmlMethodReference(text16, text17));
                    }
                }
            }
        } else if (tagName.equalsIgnoreCase("reference")) {
            ObservableHolder observableHolder6 = xmlElementNode.getAttributeValue("interface");
            if (observableHolder6 != null) {
                String text22 = (String) observableHolder6.getValue();
                String text23 = "reference in '" + super.resourceName + "' by '" + tagName + "' tag";
                this.addClassReference(text22, map1, text23 + " '" + "class" + "' attribute");
            }
        } else if (tagName.equalsIgnoreCase("property") && openElementName != null && openElementName.equalsIgnoreCase("bean")) {
            ObservableHolder observableHolder7 = xmlElementNode.getAttributeValue("name");
            if (observableHolder7 != null) {
                String text24 = (String) observableHolder7.getValue();
                String text25 = "reference in '" + super.resourceName + "' by '" + tagName + "' tag '" + "name" + "' attribute";
                String text26 = this.findEnclosingBeanClassName();
                if (text26 != null) {
                    ProgramClass programClass5 = this.findProgramClass(text26);
                    if (programClass5 != null) {
                        this.addPropertyAccessorReferences(programClass5, text24, map2, twoKeyMap, text25);
                    }
                }
            }
        } else if (tagName.equalsIgnoreCase("argument")) {
            String text27 = "reference in '" + super.resourceName + "' by '" + tagName + "' tag '" + "argument" + "' attribute";
            String text28 = this.findEnclosingBeanClassName();
            if (text28 != null) {
                ProgramClass programClass4 = this.findProgramClass(text28);
                if (programClass4 != null) {
                    this.addHierarchyMethodReferences(
                            programClass4, "<init>", (String) null, null, BeanPropertyXmlHandler.ANY_METHOD_DESCRIPTOR, 0, map2, twoKeyMap, text27
                    );
                }
            }
        } else {
            super.analyzeElement(xmlElementNode, map1, map3, map2, twoKeyMap);
        }
    }

    @Override
    public boolean shouldFlushOutput() {
        return false;
    }

    public String findEnclosingBeanClassName() {
        int index = 0;
        int index2 = 0;

        for (ObjectStack objectStack = super.elementStack; index2 < objectStack.size(); objectStack = super.elementStack) {
            XmlElementNode xmlElementNode = (XmlElementNode) super.elementStack.peekAt(index);
            ObservableHolder observableHolder;
            if (xmlElementNode.getTagName().equals("bean") && (observableHolder = xmlElementNode.getAttributeValue("class")) != null) {
                return (String) observableHolder.getValue();
            }

            index2 = ++index;
        }

        return null;
    }
}
