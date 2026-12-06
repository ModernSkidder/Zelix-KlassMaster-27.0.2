package com.zelix.klassmaster.xml;

import com.zelix.klassmaster.classfile.ProgramClass;
import com.zelix.klassmaster.classfile.hierarchy.ClassMemberLookup;
import com.zelix.klassmaster.classfile.hierarchy.ClassResolver;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.log.MessageReporter;
import com.zelix.klassmaster.util.ObservableHolder;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.IOException;
import java.util.*;

public class SpringImportedBeansXmlHandler extends SpringXmlHandlerBase {
    public final Set visitedFiles;

    public SpringImportedBeansXmlHandler(String text, ResourceFileIndex resourceFileIndex1, Set set1, Map map1,
            Map map2, Map map3, ClassMemberLookup classMemberLookup1, ClassResolver classResolver1,
            MessageReporter messageReporter1) {
        super(text, resourceFileIndex1, classMemberLookup1, classResolver1, messageReporter1);
        this.visitedFiles = set1;
        set1.add(text);
        super.beanClasses.putAll(map1);
        super.abstractBeans.putAll(map2);
        super.beanParents.putAll(map3);
    }

    @Override
    public void analyzeElement(XmlElementNode xmlElementNode, Map map1, Object context, Object context2,
            Object context3) throws ZKMException, IOException {
        String tagName = xmlElementNode.getTagName();
        String openElementName = this.getOpenElementName(1);
        if (tagName.equalsIgnoreCase("bean") && openElementName != null && openElementName.equalsIgnoreCase("beans")) {
            String text = "reference in '" + super.resourceName + "' by '" + tagName + "' tag";
            String dottedClassName = null;
            ObservableHolder observableHolder6 = xmlElementNode.getAttributeValue("class");
            List list1 = null;
            ObservableHolder observableHolder1 = xmlElementNode.getAttributeValue("id");
            XmlElementNode xmlElementNode3;
            String text2;
            if (observableHolder1 != null) {
                list1 = new ArrayList(1);
                list1.add(observableHolder1.getValue());
                xmlElementNode3 = xmlElementNode;
                text2 = "parent";
            } else {
                ObservableHolder observableHolder2 = xmlElementNode.getAttributeValue("name");
                if (observableHolder2 != null) {
                    list1 = this.splitBeanNames((String) observableHolder2.getValue());
                    xmlElementNode3 = xmlElementNode;
                    text2 = "parent";
                } else {
                    xmlElementNode3 = xmlElementNode;
                    text2 = "parent";
                }
            }

            String text3 = text2;
            ObservableHolder observableHolder7 = xmlElementNode3.getAttributeValue(text3);
            if (observableHolder6 != null) {
                String text4 = (String) observableHolder6.getValue();
                ObservableHolder observableHolder3 = new ObservableHolder();
                dottedClassName = this.addClassReference(text4, map1, observableHolder3, text + " '" + "class" + "' attribute");
                if (!observableHolder3.isValueNull() && list1 != null) {
                    Iterator iterator = list1.iterator();

                    while (iterator.hasNext()) {
                        String text5 = (String) iterator.next();
                        ProgramClass programClass3 = (ProgramClass) super.beanClasses.put(text5, observableHolder3.getValue());
                    }
                }
            }

            if (dottedClassName == null) {
                ObservableHolder observableHolder8 = xmlElementNode.getAttributeValue("factory-bean");
                if (observableHolder8 != null) {
                    String text6 = (String) observableHolder8.getValue();
                    ProgramClass programClass2 = (ProgramClass) super.beanClasses.get(text6);
                    if (programClass2 != null) {
                        dottedClassName = programClass2.getDottedClassName();
                        if (list1 != null) {
                            Iterator iterator3 = list1.iterator();

                            while (iterator3.hasNext()) {
                                String text7 = (String) iterator3.next();
                                super.beanClasses.put(text7, programClass2);
                            }
                        }
                    }
                }
            }

            if (dottedClassName == null && observableHolder7 != null && list1 != null) {
                String text8 = (String) observableHolder7.getValue();
                Iterator iterator2 = list1.iterator();

                while (iterator2.hasNext()) {
                    String text9 = (String) iterator2.next();
                    super.beanParents.put(text9, text8);
                    String text10 = text8;
                    ProgramClass programClass1 = null;

                    while (text10 != null && programClass1 == null) {
                        programClass1 = (ProgramClass) super.beanClasses.get(text8);
                        if (programClass1 != null) {
                            dottedClassName = programClass1.getDottedClassName();
                        } else {
                            text10 = (String) super.beanParents.get(text10);
                        }
                    }

                    if (programClass1 != null) {
                        super.beanClasses.put(text9, programClass1);
                    }
                }
            }

            if (dottedClassName == null) {
                ObservableHolder observableHolder9 = xmlElementNode.getAttributeValue("abstract");
                if (observableHolder9 != null && ((String) observableHolder9.getValue()).equalsIgnoreCase("true")) {
                    XmlElementNode xmlElementNode2 = this.getOpenElement(1);
                    AbstractXmlBeanRef abstractXmlBeanRef1 = new AbstractXmlBeanRef(xmlElementNode, xmlElementNode2);
                    if (list1 != null) {
                        Iterator iterator4 = list1.iterator();

                        while (iterator4.hasNext()) {
                            String text11 = (String) iterator4.next();
                            super.abstractBeans.put(text11, abstractXmlBeanRef1);
                        }
                    }
                }
            }

            if (observableHolder7 != null && list1 != null) {
                Iterator iterator1 = list1.iterator();

                while (iterator1.hasNext()) {
                    String text12 = (String) iterator1.next();
                    if (!super.beanParents.containsKey(text12)) {
                        super.beanParents.put(text12, observableHolder7.getValue());
                    }
                }
            }
        } else if (tagName.equalsIgnoreCase("property") && openElementName != null && openElementName.equalsIgnoreCase("bean")) {
            XmlElementNode xmlElementNode1 = this.getOpenElement(1);
            ObservableHolder observableHolder4 = xmlElementNode1.getAttributeValue("abstract");
            if (observableHolder4 != null && ((String) observableHolder4.getValue()).equalsIgnoreCase("true")) {
                ObservableHolder observableHolder5 = xmlElementNode1.getAttributeValue("id");
                if (observableHolder5 != null) {
                    AbstractXmlBeanRef abstractXmlBeanRef = (AbstractXmlBeanRef) super.abstractBeans.get(observableHolder5.getValue());
                    if (abstractXmlBeanRef != null) {
                        abstractXmlBeanRef.addPropertyElement(xmlElementNode);
                    }
                }
            }
        } else if (tagName.equalsIgnoreCase("import") && openElementName != null && openElementName.equalsIgnoreCase("beans")) {
            Enumeration enumeration = xmlElementNode.getAttributeNames();

            while (enumeration.hasMoreElements()) {
                String text13 = (String) enumeration.nextElement();
                if (text13.equalsIgnoreCase("resource")) {
                    ObservableHolder observableHolder = xmlElementNode.getAttributeValue(text13);
                    String text14 = (String) observableHolder.getValue();
                    this.processImportResource(text14);
                }
            }
        }
    }

    public Map copyAbstractBeans() {
        return ZKMUtils.copyToHashMap(super.abstractBeans);
    }

    @Override
    public List resolveImportedResources(String text, String text2) throws ZKMException, IOException {
        ArrayList arrayList = new ArrayList();
        Iterator iterator = super.resourceFileIndex.loadMatchingConfigFiles(text, text2, XmlConfigFileType.SPRING, super.messageReporter).iterator();

        while (iterator.hasNext()) {
            TextResourceContent textResourceContent = (TextResourceContent) iterator.next();
            if (!this.visitedFiles.contains(textResourceContent.resourceName)) {
                try {
                    SpringImportedBeansXmlHandler springImportedBeansXmlHandler1 = new SpringImportedBeansXmlHandler(
                            textResourceContent.resourceName,
                            super.resourceFileIndex,
                            this.visitedFiles,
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
                            springImportedBeansXmlHandler1
                    );
                    arrayList.add(textResourceContent.resourceName);
                    Map map1 = springImportedBeansXmlHandler1.copyBeanClasses();
                    super.beanClasses.putAll(map1);
                    Map map2 = springImportedBeansXmlHandler1.copyAbstractBeans();
                    super.abstractBeans.putAll(map2);
                    Map map3 = springImportedBeansXmlHandler1.copyBeanParents();
                    super.beanParents.putAll(map3);
                } catch (ZKMException zkmException) {
                    super.messageReporter
                            .reportError("FILE ERROR:", "Invalid XML file '" + textResourceContent.resourceName + "' (B) : " + zkmException.getMessage());
                } catch (IOException iOException) {
                    super.messageReporter
                            .reportError("FILE ERROR:", "Error reading XML file '" + textResourceContent.resourceName + "' (B) : " + iOException.getMessage());
                } catch (Exception exception) {
                    super.messageReporter
                            .reportError("FILE ERROR:", "Unexpected error analyzing XML file '" + super.resourceName + "' (B) : " + exception.getMessage());
                }
            }
        }

        return arrayList;
    }

    @Override
    public void rewriteElement(Object context, Object context2) throws ZKMException, IOException {}

    public Map copyBeanClasses() {
        return ZKMUtils.copyToHashMap(super.beanClasses);
    }

    public Map copyBeanParents() {
        return ZKMUtils.copyToHashMap(super.beanParents);
    }
}
