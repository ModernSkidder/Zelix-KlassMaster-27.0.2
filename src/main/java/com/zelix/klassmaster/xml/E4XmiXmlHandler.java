package com.zelix.klassmaster.xml;

import com.zelix.klassmaster.classfile.ProgramClass;
import com.zelix.klassmaster.classfile.hierarchy.ClassMemberLookup;
import com.zelix.klassmaster.classfile.hierarchy.ClassResolver;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.log.MessageReporter;
import com.zelix.klassmaster.util.EnumerableMap;
import com.zelix.klassmaster.util.ObservableHolder;
import com.zelix.klassmaster.util.ReadOnlyMultiMap;

import java.io.IOException;
import java.util.Enumeration;
import java.util.List;
import java.util.Map;

public class E4XmiXmlHandler extends GenericXmlFileHandler {
    public E4XmiXmlHandler(String text, EnumerableMap enumerableMap, ReadOnlyMultiMap readOnlyMultiMap,
            ReadOnlyMultiMap readOnlyMultiMap1, ResourcePathTranslator resourcePathTranslator1,
            ClassMemberLookup classMemberLookup1, ClassResolver classResolver1, MessageReporter messageReporter1) {
        super(text, enumerableMap, readOnlyMultiMap, readOnlyMultiMap1, resourcePathTranslator1, classMemberLookup1, classResolver1, messageReporter1);
    }

    public E4XmiXmlHandler(String text, ClassMemberLookup classMemberLookup1, ClassResolver classResolver1,
            MessageReporter messageReporter1) {
        super(text, classMemberLookup1, classResolver1, messageReporter1);
    }

    @Override
    public void rewriteElement(Object xmlElementNode2, Object list) throws ZKMException, IOException {
        XmlElementNode xmlElementNode = (XmlElementNode) xmlElementNode2;
        boolean predicateFlag = XmlConfigFileHandler.getPredicateFlag();
        xmlElementNode.getTagName();
        boolean flag = predicateFlag;
        XmlElementNode xmlElementNode1 = this.getOpenElement(0);
        if (xmlElementNode1 != null) {
            xmlElementNode1.getTagName();
        }

        Enumeration enumeration = xmlElementNode.getAttributeNames();

        while (enumeration.hasMoreElements()) {
            String text = (String) enumeration.nextElement();
            ObservableHolder observableHolder = xmlElementNode.getAttributeValue(text);
            label47:
            if (observableHolder != null) {
                String text2 = (String) observableHolder.getValue();
                String text3;
                String text4;
                if (text2.startsWith("bundleclass://")) {
                    int index = text2.lastIndexOf("/");
                    if (index > -1 && index < text2.length() - 1) {
                        String text5 = text2.substring(index + 1);
                        ProgramClass programClass1 = this.findProgramClass(text5);
                        if (programClass1 != null && programClass1.isRenamed()) {
                            String text6 = text2.substring(0, index + 1);
                            String value = text6 + programClass1.getDottedClassName();
                            observableHolder.setValue(value);
                        }
                    }

                    if (!flag) {
                        break label47;
                    }

                    text3 = text2;
                    text4 = "platform:/plugin/";
                } else {
                    text3 = text2;
                    text4 = "platform:/plugin/";
                }

                if (text3.startsWith(text4)) {
                    int index2 = text2.indexOf("/", "platform:/plugin/".length());
                    if (index2 > -1 && index2 < text2.length() - 1) {
                        text2.substring(0, index2 + 1);
                        String text7 = text2.substring(index2 + 1);
                        int bc = text7.lastIndexOf("/");
                        if (bc > -1) {
                            String text8 = text7.substring(0, bc);
                            String text9 = text7.substring(bc);
                            String text10 = this.renamePackagePath(text8);
                            if (!text8.equals(text10)) {
                                String value2 = text2.substring(0, index2 + 1) + text10 + text9;
                                observableHolder.setValue(value2);
                            }
                        }
                    }
                }
            }

            if (flag) {
                break;
            }
        }

        ((List) list).add(xmlElementNode);
    }

    @Override
    public void analyzeElement(XmlElementNode xmlElementNode, Map map1, Object context, Object context2,
            Object context3) throws ZKMException, IOException {
        String tagName = xmlElementNode.getTagName();
        XmlElementNode xmlElementNode1 = this.getOpenElement(0);
        if (xmlElementNode1 != null) {
            xmlElementNode1.getTagName();
        }

        Enumeration enumeration = xmlElementNode.getAttributeNames();

        while (enumeration.hasMoreElements()) {
            String text = (String) enumeration.nextElement();
            ObservableHolder observableHolder = xmlElementNode.getAttributeValue(text);
            if (observableHolder != null) {
                String text2 = (String) observableHolder.getValue();
                if (text2.startsWith("bundleclass://")) {
                    int index = text2.lastIndexOf("/");
                    if (index > -1 && index < text2.length()) {
                        String text3 = text2.substring(index + 1);
                        ProgramClass programClass1 = this.findProgramClass(text3);
                        if (programClass1 != null) {
                            String text4 = "reference in '"
                                    + super.resourceName
                                    + "' by '"
                                    + tagName
                                    + "' tag '"
                                    + text
                                    + "' attribute with value '"
                                    + text2
                                    + "'";
                            map1.put(programClass1, text4);
                        }
                    }
                }
            }
        }
    }
}
