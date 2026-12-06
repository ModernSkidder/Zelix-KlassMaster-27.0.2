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

public class TaglibXmlUpdater extends XmlConfigFileHandler {
    public TaglibXmlUpdater(String text, ClassMemberLookup classMemberLookup1, ClassResolver classResolver1,
            MessageReporter messageReporter1) {
        super(text, classMemberLookup1, classResolver1, messageReporter1);
    }

    public TaglibXmlUpdater(String text, EnumerableMap enumerableMap, ReadOnlyMultiMap readOnlyMultiMap,
            ReadOnlyMultiMap readOnlyMultiMap1, ResourcePathTranslator resourcePathTranslator1,
            ClassMemberLookup classMemberLookup1, ClassResolver classResolver1, MessageReporter messageReporter1) {
        super(text, enumerableMap, readOnlyMultiMap, readOnlyMultiMap1, resourcePathTranslator1, classMemberLookup1, classResolver1, messageReporter1);
    }

    @Override
    public void rewriteCharacterData(String text, String text2, List list1) throws XmlContentException, IOException {
        if (text2 == null) {
            throw new XmlContentException("Character data outside of tag : '" + ZKMStringUtils.escapeJavaString(text) + "' (7)");
        }

        if (!text2.equals("tagclass")
                && !text2.equals("teiclass")
                && !text2.equals("validator-class")
                && !text2.equals("listener-class")
                && !text2.equals("variable-class")) {
            list1.add(this.updateReferenceValue(text, text2, true));
        } else {
            String renamedClassName = this.getRenamedClassName(text);
            list1.add(renamedClassName);
        }
    }

    @Override
    public void analyzeCharacterData(String text, String text2, Map map1,
            Object context) throws ZKMException, IOException {
        if (text2 == null) {
            throw new XmlContentException("Character data outside of tag : '" + ZKMStringUtils.escapeJavaString(text) + "' (7a)");
        }

        String text3 = "reference in '" + super.resourceName + "' by '" + text2 + "' tag";
        if (!text2.equals("tagclass")
                && !text2.equals("teiclass")
                && !text2.equals("validator-class")
                && !text2.equals("listener-class")
                && !text2.equals("variable-class")) {
            this.addClassNameReferences(text, map1, text3, text2, true);
        } else {
            this.addClassReference(text, map1, text3);
        }
    }
}
