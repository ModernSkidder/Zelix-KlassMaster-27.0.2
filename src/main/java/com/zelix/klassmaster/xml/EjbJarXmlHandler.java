package com.zelix.klassmaster.xml;

import com.zelix.klassmaster.classfile.hierarchy.ClassMemberLookup;
import com.zelix.klassmaster.classfile.hierarchy.ClassResolver;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.log.MessageReporter;
import com.zelix.klassmaster.util.EnumerableMap;
import com.zelix.klassmaster.util.ReadOnlyMultiMap;
import com.zelix.klassmaster.util.ZKMStringUtils;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public class EjbJarXmlHandler extends XmlConfigFileHandler {
    public String currentEjbClass;

    public EjbJarXmlHandler(String text, EnumerableMap enumerableMap, ReadOnlyMultiMap readOnlyMultiMap,
            ReadOnlyMultiMap readOnlyMultiMap1, ResourcePathTranslator resourcePathTranslator1,
            ClassMemberLookup classMemberLookup1, ClassResolver classResolver1, MessageReporter messageReporter1) {
        super(text, enumerableMap, readOnlyMultiMap, readOnlyMultiMap1, resourcePathTranslator1, classMemberLookup1, classResolver1, messageReporter1);
    }

    public EjbJarXmlHandler(String text, ClassMemberLookup classMemberLookup1, ClassResolver classResolver1,
            MessageReporter messageReporter1) {
        super(text, classMemberLookup1, classResolver1, messageReporter1);
    }

    @Override
    public void onElementClosed(Object context) {
        String text = (String) context;
        if (!text.equals("entity")) {
            if (!text.equals("session")) {
                if (text.equals("message-driven")) {
                    this.currentEjbClass = null;
                }
            } else {
                this.currentEjbClass = null;
            }
        } else {
            this.currentEjbClass = null;
        }
    }

    @Override
    public void analyzeCharacterData(String text, String text2, Map map1, Object map) throws ZKMException, IOException {
        Map map2 = (Map) map;
        if (text2 == null) {
            throw new XmlContentException("Character data outside of tag : '" + ZKMStringUtils.escapeJavaString(text) + "' (4a)");
        }

        String text3 = "reference in '" + super.resourceName + "' by '" + text2 + "' tag";
        if (text2.equals("ejb-class")
                || text2.equals("home")
                || text2.equals("remote")
                || text2.equals("local")
                || text2.equals("local-home")
                || text2.equals("prim-key-class")
                || text2.equals("res-type")
                || text2.equals("dependent-class")) {
            String text4 = this.addClassReference(text, map1, text3);
            if (text2.equals("ejb-class")) {
                this.currentEjbClass = text4;
            }
        } else if (text2.equals("method-param")) {
            this.addTypeReference(text, map1, text3);
        } else if (!text2.equals("small-icon") && !text2.equals("large-icon")) {
            if (!text2.equals("field-name") && !text2.equals("primkey-field")) {
                this.addClassNameReferences(text, map1, text3, text2, true);
            } else if ((this.isWithinElement("entity") || this.isWithinElement("session") || this.isWithinElement("message-driven"))
                    && this.currentEjbClass != null) {
                this.addFieldReferenceByClassName(this.currentEjbClass, text, map2, text3);
            }
        }
    }

    @Override
    public void rewriteCharacterData(String text, String text2, List list1) throws XmlContentException, IOException {
        if (text2 == null) {
            throw new XmlContentException("Character data outside of tag : '" + ZKMStringUtils.escapeJavaString(text) + "' (4)");
        }

        if (text2.equals("ejb-class")
                || text2.equals("home")
                || text2.equals("remote")
                || text2.equals("local")
                || text2.equals("local-home")
                || text2.equals("prim-key-class")
                || text2.equals("res-type")
                || text2.equals("dependent-class")) {
            String renamedClassName = this.getRenamedClassName(text);
            if (text2.equals("ejb-class")) {
                this.currentEjbClass = renamedClassName;
            }

            list1.add(renamedClassName);
        } else if (text2.equals("method-param")) {
            list1.add(this.getRenamedTypeName(text));
        } else {
            ResourcePathTranslator resourcePathTranslator1;
            if (!text2.equals("small-icon")) {
                if (!text2.equals("large-icon")) {
                    if (!text2.equals("field-name") && !text2.equals("primkey-field")) {
                        list1.add(this.updateReferenceValue(text, text2, true));
                        return;
                    }

                    if ((this.isWithinElement("entity") || this.isWithinElement("session") || this.isWithinElement("message-driven"))
                            && this.currentEjbClass != null) {
                        list1.add(this.getRenamedFieldName(this.currentEjbClass, text));
                    } else {
                        list1.add(text);
                    }

                    return;
                }

                resourcePathTranslator1 = super.resourcePathTranslator;
            } else {
                resourcePathTranslator1 = super.resourcePathTranslator;
            }

            String text3 = resourcePathTranslator1.translateResourcePath(text);
            list1.add(text3);
        }
    }
}
