package com.zelix.klassmaster.xml;

import com.zelix.klassmaster.classfile.ProgramClass;
import com.zelix.klassmaster.classfile.hierarchy.ClassMemberLookup;
import com.zelix.klassmaster.classfile.hierarchy.ClassResolver;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.log.MessageReporter;
import com.zelix.klassmaster.util.*;

import java.io.IOException;
import java.util.Enumeration;
import java.util.List;
import java.util.Map;

public class IbatisXmlHandler extends BeanPropertyXmlHandler {
    public Map typeAliases = ZKMUtils.createHashMap();

    public IbatisXmlHandler(String text, ClassMemberLookup classMemberLookup1, ClassResolver classResolver1,
            MessageReporter messageReporter1) {
        super(text, classMemberLookup1, classResolver1, messageReporter1);
    }

    public IbatisXmlHandler(String text, EnumerableMap enumerableMap, ReadOnlyMultiMap readOnlyMultiMap,
            ReadOnlyMultiMap readOnlyMultiMap1, ResourcePathTranslator resourcePathTranslator1,
            ClassMemberLookup classMemberLookup1, ClassResolver classResolver1, MessageReporter messageReporter1) {
        super(text, enumerableMap, readOnlyMultiMap, readOnlyMultiMap1, resourcePathTranslator1, classMemberLookup1, classResolver1, messageReporter1);
    }

    @Override
    public void analyzeElement(XmlElementNode xmlElementNode, Map map1, Object map4, Object map5,
            Object twoKeyMap2) throws ZKMException, IOException {
        Map map2 = (Map) map4;
        TwoKeyMap twoKeyMap = (TwoKeyMap) twoKeyMap2;
        Map map3 = (Map) map5;
        String tagName = xmlElementNode.getTagName();
        XmlElementNode xmlElementNode1 = this.getOpenElement(0);
        String tagName2 = null;
        if (xmlElementNode1 != null) {
            tagName2 = xmlElementNode1.getTagName();
        }

        if (tagName.equalsIgnoreCase("typeAlias")) {
            ObservableHolder observableHolder = xmlElementNode.getAttributeValue("alias");
            if (observableHolder != null) {
                String text = (String) observableHolder.getValue();
                if (text != null && text.length() > 0) {
                    ObservableHolder observableHolder1 = xmlElementNode.getAttributeValue("type");
                    if (observableHolder1 != null) {
                        String text2 = (String) observableHolder1.getValue();
                        if (text2 != null && text2.length() > 0) {
                            this.typeAliases.put(text.trim(), text2.trim());
                        }
                    }
                }
            }
        } else if (tagName.equalsIgnoreCase("property") && tagName2 != null && tagName2.equalsIgnoreCase("result-map")
                || tagName.equalsIgnoreCase("result") && tagName2 != null && tagName2.equalsIgnoreCase("resultMap")) {
            String text3 = "reference in '" + super.resourceName + "' by '" + tagName + "' tag";
            String text4 = null;
            ObservableHolder observableHolder3 = null;
            if (xmlElementNode1 != null) {
                observableHolder3 = xmlElementNode1.getAttributeValue("class");
            }

            if (observableHolder3 != null) {
                String text5 = (String) observableHolder3.getValue();
                text5 = (String) ZKMUtils.mapOrSelf(text5, this.typeAliases);
                text4 = this.addClassReference(text5, map1, text3 + " '" + "class" + "' attribute");
            }

            if (text4 != null) {
                Enumeration enumeration = xmlElementNode.getAttributeNames();

                while (enumeration.hasMoreElements()) {
                    String text6 = (String) enumeration.nextElement();
                    String text7 = (String) xmlElementNode.getAttributeValue(text6).getValue();
                    String text8 = text3 + " '" + text6 + "' attribute";
                    if (text6.equalsIgnoreCase("name") && tagName.equalsIgnoreCase("property")
                            || text6.equalsIgnoreCase("property") && tagName.equalsIgnoreCase("result")) {
                        ObservableHolder observableHolder2 = xmlElementNode.getAttributeValue(text6);
                        if (observableHolder2 != null) {
                            String text9 = (String) observableHolder2.getValue();
                            ProgramClass programClass1 = this.findProgramClass(text4);
                            if (programClass1 != null) {
                                this.addPropertyAccessorReferences(programClass1, text9, map3, twoKeyMap, text8);
                            }
                        }
                    }
                }
            }
        } else {
            super.analyzeElement(xmlElementNode, map1, map2, map3, twoKeyMap);
        }
    }

    @Override
    public void rewriteElement(Object xmlElementNode2, Object list) throws ZKMException, IOException {
        XmlElementNode xmlElementNode = (XmlElementNode) xmlElementNode2;
        boolean predicateFlag = XmlConfigFileHandler.getPredicateFlag();
        String tagName = xmlElementNode.getTagName();
        boolean flag = predicateFlag;
        String tagName2 = null;
        XmlElementNode xmlElementNode1 = this.getOpenElement(0);
        if (xmlElementNode1 != null) {
            tagName2 = xmlElementNode1.getTagName();
        }

        label107:
        {
            if (tagName.equalsIgnoreCase("typeAlias")) {
                ObservableHolder observableHolder = xmlElementNode.getAttributeValue("alias");
                if (observableHolder != null) {
                    String text = (String) observableHolder.getValue();
                    if (text != null && text.length() > 0) {
                        ObservableHolder observableHolder1 = xmlElementNode.getAttributeValue("type");
                        if (observableHolder1 != null) {
                            String text2 = (String) observableHolder1.getValue();
                            if (text2 != null && text2.length() > 0) {
                                this.typeAliases.put(text.trim(), text2.trim());
                                observableHolder1.setValue(this.getRenamedClassName(text2));
                            }
                        }
                    }
                }

                if (!flag) {
                    break label107;
                }
            }

            if (tagName.equalsIgnoreCase("property") && tagName2 != null && tagName2.equalsIgnoreCase("result-map")
                    || tagName.equalsIgnoreCase("result") && tagName2 != null && tagName2.equalsIgnoreCase("resultMap")) {
                ObservableHolder observableHolder3 = null;
                String text3 = null;
                String renamedClassName = null;
                if (xmlElementNode1 != null) {
                    observableHolder3 = xmlElementNode1.getAttributeValue("class");
                }

                if (observableHolder3 != null) {
                    String text4 = (String) observableHolder3.getValue();
                    text3 = (String) ZKMUtils.mapOrSelf(text4, this.typeAliases);
                    renamedClassName = this.getRenamedClassName(text3);
                }

                if (renamedClassName != null) {
                    Enumeration enumeration1 = xmlElementNode.getAttributeNames();

                    while (enumeration1.hasMoreElements()) {
                        String text5 = (String) enumeration1.nextElement();
                        String text6 = (String) xmlElementNode.getAttributeValue(text5).getValue();
                        if (text5.equalsIgnoreCase("name") && tagName.equalsIgnoreCase("property")
                                || text5.equalsIgnoreCase("property") && tagName.equalsIgnoreCase("result")) {
                            ObservableHolder observableHolder2 = xmlElementNode.getAttributeValue(text5);
                            if (observableHolder2 != null) {
                                String text7 = (String) observableHolder2.getValue();
                                this.resolveRenamedPropertyName(renamedClassName, text3, text7, observableHolder2);
                            }
                        }

                        if (flag) {
                            break;
                        }
                    }
                }
            } else {
                Enumeration enumeration = xmlElementNode.getAttributeNames();

                while (enumeration.hasMoreElements()) {
                    String text8 = (String) enumeration.nextElement();
                    ObservableHolder observableHolder4 = xmlElementNode.getAttributeValue(text8);
                    observableHolder4.setValue(this.updateReferenceValue((String) observableHolder4.getValue(), text8, false));
                }
            }
        }

        ((List) list).add(xmlElementNode);
    }
}
