package com.zelix.klassmaster.xml;

import com.zelix.klassmaster.archive.ZKMFileUtils;
import com.zelix.klassmaster.classfile.hierarchy.ClassMemberLookup;
import com.zelix.klassmaster.classfile.hierarchy.ClassResolver;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.log.MessageReporter;
import com.zelix.klassmaster.util.EnumerableMap;
import com.zelix.klassmaster.util.ObservableHolder;
import com.zelix.klassmaster.util.ReadOnlyMultiMap;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.IOException;
import java.util.*;

public abstract class SpringXmlHandlerBase extends BeanPropertyXmlHandler {
    public final Map beanClasses = ZKMUtils.createHashMap();
    public final Map abstractBeans = ZKMUtils.createHashMap();
    public final Map beanParents = ZKMUtils.createHashMap();
    public final ResourceFileIndex resourceFileIndex;

    public SpringXmlHandlerBase(String text, ResourceFileIndex resourceFileIndex1, ClassMemberLookup classMemberLookup1,
            ClassResolver classResolver1, MessageReporter messageReporter1) {
        super(text, classMemberLookup1, classResolver1, messageReporter1);
        this.resourceFileIndex = resourceFileIndex1;
    }

    public SpringXmlHandlerBase(String text, EnumerableMap enumerableMap, ReadOnlyMultiMap readOnlyMultiMap,
            ReadOnlyMultiMap readOnlyMultiMap1, ResourceFileIndex resourceFileIndex1,
            ResourcePathTranslator resourcePathTranslator1, ClassMemberLookup classMemberLookup1,
            ClassResolver classResolver1, MessageReporter messageReporter1) {
        super(text, enumerableMap, readOnlyMultiMap, readOnlyMultiMap1, resourcePathTranslator1, classMemberLookup1, classResolver1, messageReporter1);
        this.resourceFileIndex = resourceFileIndex1;
    }

    public void processImportResource(String text) throws ZKMException, IOException {
        List list1;
        if (!text.startsWith("classpath:") && !text.startsWith("classpath*:") && !text.startsWith("file:")) {
            ObservableHolder observableHolder = new ObservableHolder();
            ObservableHolder observableHolder1 = new ObservableHolder();
            ZKMFileUtils.splitPath(super.entryName, observableHolder, observableHolder1);
            String text2 = (String) observableHolder.getValue();
            String text3 = text;
            if (text3.startsWith("/")) {
                text3 = text3.substring(1);
            }

            ZKMFileUtils.splitPath(text3, observableHolder, observableHolder1);
            String text4 = (String) observableHolder.getValue();
            text4 = (String) observableHolder1.getValue();
            list1 = this.resolveImportedResources(text3, text2);
        } else {
            int value = text.indexOf(":");
            String text5 = text.substring(value + 1);
            if (text5.startsWith("/")) {
                text5 = text5.substring(1);
            }

            list1 = this.resolveImportedResources(text5, (String) null);
        }

        if (list1 != null) {
            Iterator iterator = list1.iterator();

            while (iterator.hasNext()) {
                String text6 = (String) iterator.next();
                this.resourceFileIndex.addImport(text6, super.resourceName);
            }
        }
    }

    public abstract List resolveImportedResources(String text, String text2) throws ZKMException, IOException;

    public List splitBeanNames(String text) {
        StringTokenizer stringTokenizer = new StringTokenizer(text, " ,;");
        ArrayList arrayList = new ArrayList(stringTokenizer.countTokens());

        while (stringTokenizer.hasMoreTokens()) {
            arrayList.add(stringTokenizer.nextToken());
        }

        return arrayList;
    }
}
