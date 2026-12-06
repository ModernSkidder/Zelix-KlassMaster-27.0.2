package com.zelix.klassmaster.xml;

import com.zelix.klassmaster.classfile.ProgramClass;
import com.zelix.klassmaster.classfile.hierarchy.ClassMemberLookup;
import com.zelix.klassmaster.classfile.hierarchy.ClassResolver;
import com.zelix.klassmaster.config.HiddenOptionFlags;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.log.MessageReporter;
import com.zelix.klassmaster.util.*;

import java.io.IOException;
import java.util.Map;

public class BeanPropertyXmlHandler extends GenericXmlFileHandler {
    public static final DescriptorMatcher ANY_METHOD_DESCRIPTOR = new WildcardStringMatcher("(*)*");
    public static final DescriptorMatcher SETTER_DESCRIPTOR = new WildcardStringMatcher("(*)V");
    public static final DescriptorMatcher GETTER_DESCRIPTOR = new WildcardStringMatcher("()*");
    public static final DescriptorMatcher BOOLEAN_GETTER_DESCRIPTOR = new WildcardStringMatcher("()Z");

    public BeanPropertyXmlHandler(String text, EnumerableMap enumerableMap, ReadOnlyMultiMap readOnlyMultiMap,
            ReadOnlyMultiMap readOnlyMultiMap1, ResourcePathTranslator resourcePathTranslator1,
            ClassMemberLookup classMemberLookup1, ClassResolver classResolver1, MessageReporter messageReporter1) {
        super(text, enumerableMap, readOnlyMultiMap, readOnlyMultiMap1, resourcePathTranslator1, classMemberLookup1, classResolver1, messageReporter1);
    }

    public BeanPropertyXmlHandler(String text, ClassMemberLookup classMemberLookup1, ClassResolver classResolver1,
            MessageReporter messageReporter1) {
        super(text, classMemberLookup1, classResolver1, messageReporter1);
    }

    public void addPropertyAccessorReferences(ProgramClass programClass1, String text, Map map1, TwoKeyMap twoKeyMap,
            String text2) throws ZKMException, IOException {
        Object context = new Object();
        String text3 = "set";
        String text4 = XmlConfigFileHandler.buildAccessorName(text3, text);
        this.addHierarchyMethodReferences(programClass1, text4, text3, context, SETTER_DESCRIPTOR, map1, twoKeyMap, text2);
        text3 = "get";
        String text5 = XmlConfigFileHandler.buildAccessorName(text3, text);
        this.addHierarchyMethodReferences(programClass1, text5, text3, context, GETTER_DESCRIPTOR, map1, twoKeyMap, text2);
        text3 = "is";
        String text6 = XmlConfigFileHandler.buildAccessorName(text3, text);
        this.addHierarchyMethodReferences(
                programClass1,
                text6,
                text3,
                context,
                HiddenOptionFlags.USE_BOOLEAN_IS_GETTER_TYPE ? BOOLEAN_GETTER_DESCRIPTOR : GETTER_DESCRIPTOR,
                map1,
                twoKeyMap,
                text2
        );
    }

    public void resolveRenamedPropertyName(String text, String text2, String text3,
            ObservableHolder observableHolder) throws ZKMException, IOException {
        String text4 = null;
        String text5 = XmlConfigFileHandler.buildAccessorName("set", text3);
        String text6 = this.lookupRenamedMethodName(text, text5, SETTER_DESCRIPTOR, 1);
        String text7;
        if (text6 != null) {
            String propertyNameFromAccessor = this.getPropertyNameFromAccessor("set", text6, text3);
            if (propertyNameFromAccessor == null) {
                super.messageReporter
                        .reportError(
                                "ERROR:",
                                "Could not retain bean format for property '"
                                        + text3
                                        + "' in  XML file '"
                                        + super.resourceName
                                        + "' : '"
                                        + text5
                                        + "' '"
                                        + text6
                                        + "' : '"
                                        + text2
                                        + "' (1)"
                        );
                text7 = "get";
            } else {
                text4 = propertyNameFromAccessor;
                observableHolder.setValue(propertyNameFromAccessor);
                text7 = "get";
            }
        } else {
            text7 = "get";
        }

        String text8 = XmlConfigFileHandler.buildAccessorName(text7, text3);
        String text9 = this.lookupRenamedMethodName(text, text8, GETTER_DESCRIPTOR, 1);
        if (text9 != null) {
            String propertyNameFromAccessor2 = this.getPropertyNameFromAccessor("get", text9, text3);
            if (propertyNameFromAccessor2 == null) {
                super.messageReporter
                        .reportError(
                                "ERROR:",
                                "Could not retain bean format for property '"
                                        + text3
                                        + "' in  XML file '"
                                        + super.resourceName
                                        + "' : '"
                                        + text8
                                        + "' '"
                                        + text9
                                        + "' : '"
                                        + text2
                                        + "' (2)"
                        );
            } else {
                if (text4 == null) {
                    text4 = propertyNameFromAccessor2;
                } else {
                    boolean flag = text4.equals(propertyNameFromAccessor2);
                    String[] strings = new String[]{
                            "Could not retain bean format for property '"
                                    + text3
                                    + "' in  XML file '"
                                    + super.resourceName
                                    + "' : Clashing new values '"
                                    + text4
                                    + "' '"
                                    + propertyNameFromAccessor2
                                    + "' : '"
                                    + text2
                                    + "' (C)"
                    };
                    ZKMAssert.assertTrue(flag, strings);
                }

                observableHolder.setValue(propertyNameFromAccessor2);
            }
        }

        String text10 = XmlConfigFileHandler.buildAccessorName("is", text3);
        String text11 = this.lookupRenamedMethodName(
                text, text10, HiddenOptionFlags.USE_BOOLEAN_IS_GETTER_TYPE ? BOOLEAN_GETTER_DESCRIPTOR : GETTER_DESCRIPTOR, 1
        );
        if (text11 != null) {
            String propertyNameFromAccessor3 = this.getPropertyNameFromAccessor("is", text11, text3);
            if (propertyNameFromAccessor3 == null) {
                super.messageReporter
                        .reportError(
                                "ERROR:",
                                "Could not retain bean format for property '"
                                        + text3
                                        + "' in  XML file '"
                                        + super.resourceName
                                        + "' : '"
                                        + text10
                                        + "' '"
                                        + text11
                                        + "' : '"
                                        + text2
                                        + "' (3)"
                        );
            } else {
                if (text4 != null) {
                    boolean flag2 = text4.equals(propertyNameFromAccessor3);
                    String[] strings1 = new String[]{
                            "Could not retain bean format for property '"
                                    + text3
                                    + "' in  XML file '"
                                    + super.resourceName
                                    + "' : Clashing new values '"
                                    + text4
                                    + "' '"
                                    + propertyNameFromAccessor3
                                    + "' : '"
                                    + text2
                                    + "' (D)"
                    };
                    ZKMAssert.assertTrue(flag2, strings1);
                }

                observableHolder.setValue(propertyNameFromAccessor3);
            }
        }
    }
}
