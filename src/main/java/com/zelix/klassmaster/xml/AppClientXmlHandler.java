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

public class AppClientXmlHandler extends XmlConfigFileHandler {
    public AppClientXmlHandler(String text, EnumerableMap enumerableMap, ReadOnlyMultiMap readOnlyMultiMap,
            ReadOnlyMultiMap readOnlyMultiMap1, ResourcePathTranslator resourcePathTranslator1,
            ClassMemberLookup classMemberLookup1, ClassResolver classResolver1, MessageReporter messageReporter1) {
        super(text, enumerableMap, readOnlyMultiMap, readOnlyMultiMap1, resourcePathTranslator1, classMemberLookup1, classResolver1, messageReporter1);
    }

    public AppClientXmlHandler(String text, ClassMemberLookup classMemberLookup1, ClassResolver classResolver1,
            MessageReporter messageReporter1) {
        super(text, classMemberLookup1, classResolver1, messageReporter1);
    }

    @Override
    public void rewriteCharacterData(String text, String text2, List list1) throws XmlContentException, IOException {
        if (text2 == null) {
            throw new XmlContentException("Character data outside of tag : '" + ZKMStringUtils.escapeJavaString(text) + "' (3)");
        }

        if (!text2.equals("res-type")
                && !text2.equals("resource-env-ref-type")
                && !text2.equals("home")
                && !text2.equals("remote")
                && !text2.equals("callback-handler")) {
            ResourcePathTranslator resourcePathTranslator1;
            if (!text2.equals("small-icon")) {
                if (!text2.equals("large-icon")) {
                    list1.add(this.updateReferenceValue(text, text2, true));
                    return;
                }

                resourcePathTranslator1 = super.resourcePathTranslator;
            } else {
                resourcePathTranslator1 = super.resourcePathTranslator;
            }

            String text3 = resourcePathTranslator1.translateResourcePath(text);
            list1.add(text3);
        } else {
            String renamedClassName = this.getRenamedClassName(text);
            list1.add(renamedClassName);
        }
    }

    @Override
    public void analyzeCharacterData(String text, String text2, Map map1,
            Object context) throws ZKMException, IOException {
        if (text2 == null) {
            throw new XmlContentException("Character data outside of tag : '" + ZKMStringUtils.escapeJavaString(text) + "' (3a)");
        }

        String text3 = "reference in '" + super.resourceName + "' by '" + text2 + "' tag";
        if (text2.equals("res-type")
                || text2.equals("resource-env-ref-type")
                || text2.equals("home")
                || text2.equals("remote")
                || text2.equals("callback-handler")) {
            this.addClassReference(text, map1, text3);
        } else if (!text2.equals("small-icon") && !text2.equals("large-icon")) {
            this.addClassNameReferences(text, map1, text3, text2, true);
        }
    }
}
