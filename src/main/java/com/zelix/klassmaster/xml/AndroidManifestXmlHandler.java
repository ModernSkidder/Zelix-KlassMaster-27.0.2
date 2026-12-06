package com.zelix.klassmaster.xml;

import com.zelix.klassmaster.classfile.ProgramClass;
import com.zelix.klassmaster.classfile.hierarchy.ClassMemberLookup;
import com.zelix.klassmaster.classfile.hierarchy.ClassResolver;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.log.MessageReporter;
import com.zelix.klassmaster.util.EnumerableMap;
import com.zelix.klassmaster.util.ObservableHolder;
import com.zelix.klassmaster.util.ReadOnlyMultiMap;
import com.zelix.klassmaster.util.TwoKeyMap;

import java.io.IOException;
import java.util.Enumeration;
import java.util.List;
import java.util.Map;

public class AndroidManifestXmlHandler extends GenericXmlFileHandler {
    public String manifestPackage;

    public AndroidManifestXmlHandler(String text, EnumerableMap enumerableMap, ReadOnlyMultiMap readOnlyMultiMap,
            ReadOnlyMultiMap readOnlyMultiMap1, ResourcePathTranslator resourcePathTranslator1,
            ClassMemberLookup classMemberLookup1, ClassResolver classResolver1, MessageReporter messageReporter1) {
        super(text, enumerableMap, readOnlyMultiMap, readOnlyMultiMap1, resourcePathTranslator1, classMemberLookup1, classResolver1, messageReporter1);
    }

    public AndroidManifestXmlHandler(String text, ClassMemberLookup classMemberLookup1, ClassResolver classResolver1,
            MessageReporter messageReporter1) {
        super(text, classMemberLookup1, classResolver1, messageReporter1);
    }

    @Override
    public void analyzeElement(XmlElementNode xmlElementNode, Map map1, Object map, Object map4,
            Object twoKeyMap2) throws ZKMException, IOException {
        Map map3 = (Map) map;
        TwoKeyMap twoKeyMap = (TwoKeyMap) twoKeyMap2;
        Map map2 = (Map) map4;
        String tagName = xmlElementNode.getTagName();
        if (tagName.equalsIgnoreCase("manifest")) {
            ObservableHolder observableHolder = xmlElementNode.getAttributeValue("package");
            if (observableHolder != null) {
                String text = (String) observableHolder.getValue();
                if (text != null && text.length() > 0) {
                    this.manifestPackage = text;
                }
            }
        } else if (!tagName.equalsIgnoreCase("activity")
                && !tagName.equalsIgnoreCase("provider")
                && !tagName.equalsIgnoreCase("service")
                && !tagName.equalsIgnoreCase("receiver")) {
            super.analyzeElement(xmlElementNode, map1, map3, map2, twoKeyMap);
        } else {
            String text2 = "reference in '" + super.resourceName + "' by '" + tagName + "' tag";
            ObservableHolder observableHolder1 = xmlElementNode.getAttributeValue("android:name");
            if (observableHolder1 != null) {
                String text3 = (String) observableHolder1.getValue();
                ProgramClass programClass1 = this.findProgramClass(text3);
                if (programClass1 == null && this.manifestPackage != null) {
                    programClass1 = this.findProgramClass(this.qualifyClassName(text3));
                }

                if (programClass1 != null) {
                    map1.put(programClass1, text2);
                }
            }
        }
    }

    @Override
    public void rewriteElement(Object xmlElementNode2, Object list) throws ZKMException, IOException {
        XmlElementNode xmlElementNode;
        label56:
        {
            xmlElementNode = (XmlElementNode) xmlElementNode2;
            boolean predicateFlag = XmlConfigFileHandler.getPredicateFlag();
            String tagName = xmlElementNode.getTagName();
            boolean flag = predicateFlag;
            if (tagName.equalsIgnoreCase("manifest")) {
                ObservableHolder observableHolder = xmlElementNode.getAttributeValue("package");
                if (observableHolder != null) {
                    String text = (String) observableHolder.getValue();
                    if (text != null && text.length() > 0) {
                        this.manifestPackage = text;
                        observableHolder.setValue(this.renameDirectoryPath(text));
                    }
                }

                if (!flag) {
                    break label56;
                }
            }

            XmlElementNode xmlElementNode1;
            String text2;
            if (!tagName.equalsIgnoreCase("activity")) {
                if (!tagName.equalsIgnoreCase("provider")) {
                    if (!tagName.equalsIgnoreCase("service")) {
                        if (!tagName.equalsIgnoreCase("receiver")) {
                            Enumeration enumeration = xmlElementNode.getAttributeNames();

                            while (true) {
                                if (!enumeration.hasMoreElements()) {
                                    break label56;
                                }

                                String text3 = (String) enumeration.nextElement();
                                ObservableHolder observableHolder1 = xmlElementNode.getAttributeValue(text3);
                                observableHolder1.setValue(this.updateReferenceValue((String) observableHolder1.getValue(), text3, false));
                            }
                        }

                        xmlElementNode1 = xmlElementNode;
                        text2 = "android:name";
                    } else {
                        xmlElementNode1 = xmlElementNode;
                        text2 = "android:name";
                    }
                } else {
                    xmlElementNode1 = xmlElementNode;
                    text2 = "android:name";
                }
            } else {
                xmlElementNode1 = xmlElementNode;
                text2 = "android:name";
            }

            String text4 = text2;
            ObservableHolder observableHolder2 = xmlElementNode1.getAttributeValue(text4);
            if (observableHolder2 != null) {
                String text5 = (String) observableHolder2.getValue();
                ProgramClass programClass1 = this.findProgramClass(text5);
                if (programClass1 == null && this.manifestPackage != null) {
                    programClass1 = this.findProgramClass(this.qualifyClassName(text5));
                }

                if (programClass1 != null) {
                    observableHolder2.setValue(programClass1.getDottedClassName());
                }
            }
        }

        ((List) list).add(xmlElementNode);
    }

    public String qualifyClassName(String text) {
        return text.startsWith(".") ? this.manifestPackage + text : this.manifestPackage + "." + text;
    }
}
