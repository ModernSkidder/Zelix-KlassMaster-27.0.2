package com.zelix.klassmaster.changelog;

import com.zelix.klassmaster.changelog.parser.ChangeLogSimpleNode;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.util.*;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.*;
import java.util.Map.Entry;

public class LoadedChangeLog extends AbstractChangeLog {
    public int packageCount;
    public Map sourceNameMappings;
    public Map classMappings;
    public ThreeKeyMultiMap methodMappingsByNewSignature;
    public int classCount;
    public TwoKeyMap lineNumberMappings;
    public NestedMultiMap originalMethodsByNewName;
    public boolean methodsHaveReturnTypes = true;
    public String changeLogName;

    public LoadedChangeLog(String text) {
        this.changeLogName = text;
    }

    public Integer lookupLineNumber(Object context, int value) {
        return (Integer) this.lineNumberMappings.getValue(context, this.getCachedInteger(value));
    }

    @Override
    public void addMemberFlowObfuscationData(Object context, Object context2) {}

    @Override
    public void addMethodMappings(String text, ListMultimap listMultimap) {
        ChangeLogSimpleNode.getOpaqueStrings();
        if (this.originalMethodsByNewName == null) {
            this.originalMethodsByNewName = new NestedMultiMap(this.classCount);
            this.methodMappingsByNewSignature = new ThreeKeyMultiMap(this.classCount);
        }

        Enumeration enumeration = listMultimap.keys();

        while (enumeration.hasMoreElements()) {
            ChangeLogMemberKey changeLogMemberKey = (ChangeLogMemberKey) enumeration.nextElement();
            String name = changeLogMemberKey.getName();
            String type = changeLogMemberKey.getType();
            String parameterTypes = changeLogMemberKey.getParameterTypes();
            Iterator iterator = listMultimap.getValues(changeLogMemberKey).iterator();

            while (iterator.hasNext()) {
                NewNameMapping newNameMapping = (NewNameMapping) iterator.next();
                String newName = newNameMapping.getNewName();
                NestedMultiMap nestedMultiMap;
                if (newNameMapping.hasParameterChangeData()) {
                    this.setParameterChangeDataPresent();
                    this.methodMappingsByNewSignature.addValue(text, newName, newNameMapping.getEffectiveParameterTypes(), new ObjectPair(name, type));
                    nestedMultiMap = this.originalMethodsByNewName;
                } else if (newNameMapping.isParametersObfuscated()) {
                    this.methodMappingsByNewSignature.addValue(text, newName, newNameMapping.getEffectiveParameterTypes(), new ObjectPair(name, type));
                    nestedMultiMap = this.originalMethodsByNewName;
                } else {
                    this.methodMappingsByNewSignature.addValue(text, newName, parameterTypes, new ObjectPair(name, type));
                    nestedMultiMap = this.originalMethodsByNewName;
                }

                nestedMultiMap.addValue(text, newName, new ObjectPair(name, parameterTypes));
            }

            if (changeLogMemberKey.getType() != null) {
                this.methodsHaveReturnTypes = true;
            } else {
                this.methodsHaveReturnTypes = false;
            }
        }
    }

    @Override
    public void addModuleMethodParameterChangeClasses(Object context, Object context2) {}

    public String getSourceName(Object context) {
        return this.sourceNameMappings != null ? (String) this.sourceNameMappings.get(context) : null;
    }

    @Override
    public void addFieldMappings(Object context, Object context2) {}

    @Override
    public void incrementClassCount() {
        this.classCount++;
    }

    @Override
    public boolean acceptsLineNumberChanges() {
        return true;
    }

    @Override
    public void addPackageFlowObfuscationData(Object context, Object context2,
            Object context3) throws ZKMException, IOException {}

    @Override
    public void setReferenceObfuscationClass(Object context) {}

    public void mapMethodParameterTypes() {
        if (this.hasParameterChangeData()) {
            ThreeKeyMultiMap threeKeyMultiMap = new ThreeKeyMultiMap(this.methodMappingsByNewSignature.getKeyCount());
            Iterator iterator = this.methodMappingsByNewSignature.getEntrySnapshot().iterator();

            while (iterator.hasNext()) {
                Entry entry = (Entry) iterator.next();
                String text = (String) entry.getKey();
                Iterator iterator1 = ((NestedMultiMap) entry.getValue()).entrySet().iterator();

                while (iterator1.hasNext()) {
                    Entry entry1 = (Entry) iterator1.next();
                    String text2 = (String) entry1.getKey();
                    Iterator iterator2 = ((ListMultimap) entry1.getValue()).entrySet().iterator();

                    while (iterator2.hasNext()) {
                        Entry entry2 = (Entry) iterator2.next();
                        String text3 = (String) entry2.getKey();
                        String text4 = this.mapTypeList(text3, this.classMappings);
                        Iterator iterator3 = ((List) entry2.getValue()).iterator();

                        while (iterator3.hasNext()) {
                            ObjectPair objectPair = (ObjectPair) iterator3.next();
                            threeKeyMultiMap.addValue(text, text2, text4, objectPair);
                        }
                    }
                }
            }

            this.methodMappingsByNewSignature = threeKeyMultiMap;
        }
    }

    public boolean hasClassMapping(Object context) {
        return this.classMappings.containsKey(context);
    }

    public String getNewClassName(Object context) {
        return (String) this.classMappings.get(context);
    }

    @Override
    public void addMainFlowObfuscationData(Object context, Object context2) throws ZKMException, IOException {}

    @Override
    public void addClassMapping(Object context, Object context2) {
        if (this.classMappings == null) {
            this.classMappings = ZKMUtils.createHashMap(ZKMUtils.getPrimeCapacity(this.classCount));
        }

        this.classMappings.put(context, context2);
    }

    public boolean hasLineNumberMappings(Object context) {
        return this.lineNumberMappings != null && this.lineNumberMappings.containsKey(context);
    }

    @Override
    public boolean acceptsFieldChanges() {
        return false;
    }

    @Override
    public void addPackageMapping(Object context, Object context2) {}

    public List findOriginalMethods(Object context, Object context2) {
        return this.originalMethodsByNewName.getValues(context, context2);
    }

    public String toNewTypeName(String text) {
        return AbstractChangeLog.mapTypeName(text, this.classMappings);
    }

    public String getOriginalMethodName(String text, String text2, String[] strings, String text3) {
        if (text == null) {
            throw new IllegalArgumentException("New class name cannot be null");
        }

        if (text2 == null) {
            throw new IllegalArgumentException("New method name cannot be null");
        }

        if (strings == null) {
            throw new IllegalArgumentException("New argument types array cannot be null");
        }

        if (text3 == null) {
            throw new IllegalArgumentException("New return type cannot be null");
        }

        String text4 = (String) ZKMUtils.mapOrSelf(text, this.classMappings);
        String text5 = this.joinTypeNames(strings);
        String text6 = this.mapTypeList(text5, this.classMappings);
        String text7 = AbstractChangeLog.mapTypeName(text3, this.classMappings);
        List list1 = this.methodMappingsByNewSignature.getValues(text4, text2, text6);
        if (list1.size() == 1) {
            ObjectPair objectPair = (ObjectPair) list1.get(0);
            if (objectPair.getSecond() == null || text7.equals(objectPair.getSecond())) {
                return (String) objectPair.getFirst();
            }
        } else {
            Iterator iterator = list1.iterator();

            while (iterator.hasNext()) {
                ObjectPair objectPair1 = (ObjectPair) iterator.next();
                if (text7.equals(objectPair1.getSecond())) {
                    return (String) objectPair1.getFirst();
                }
            }
        }

        return text2;
    }

    @Override
    public void incrementPackageCount() {
        this.packageCount++;
    }

    public boolean isNewClassName(Object context) {
        return this.classMappings.containsValue(context);
    }

    @Override
    public void addModuleReferenceObfuscationClass(Object context, Object context2) {}

    @Override
    public void addSourceNameMapping(Object context, Object context2) {
        if (this.sourceNameMappings == null) {
            this.sourceNameMappings = ZKMUtils.createHashMap(ZKMUtils.getPrimeCapacity(this.classCount));
        }

        this.sourceNameMappings.put(context, context2);
    }

    public LoadedChangeLog mergeWith(LoadedChangeLog loadedChangeLog1,
            PrintWriter printWriter) throws ChangeLogMergeException {
        if (loadedChangeLog1.classMappings != null) {
            ArrayList arrayList = new ArrayList(loadedChangeLog1.classMappings.keySet());
            Collections.sort(arrayList);
            Iterator iterator = arrayList.iterator();

            while (iterator.hasNext()) {
                String text = (String) iterator.next();
                String text2 = (String) loadedChangeLog1.classMappings.get(text);
                if (this.classMappings != null && this.classMappings.containsKey(text)) {
                    String text3 = (String) this.classMappings.get(text);
                    if (!text3.equals(text2)) {
                        printWriter.println(
                                "ERROR: Class name '"
                                        + text
                                        + "' mapping clash while merging with '"
                                        + loadedChangeLog1.changeLogName
                                        + "'. '"
                                        + text3
                                        + "' and '"
                                        + text2
                                        + "' both map to '"
                                        + text
                                        + "'."
                        );
                    }
                } else {
                    this.addClassMapping(text, text2);
                }
            }
        }

        if (loadedChangeLog1.sourceNameMappings != null) {
            Iterator iterator4 = loadedChangeLog1.sourceNameMappings.entrySet().iterator();

            while (iterator4.hasNext()) {
                Entry entry = (Entry) iterator4.next();
                String text4 = (String) entry.getKey();
                String text5 = (String) entry.getValue();
                if (this.sourceNameMappings != null && this.sourceNameMappings.containsKey(text4)) {
                    String text6 = (String) this.sourceNameMappings.get(text4);
                    if (!text6.equals(text5)) {
                        printWriter.println(
                                "ERROR: Class name '"
                                        + text4
                                        + "' source name mapping clash while merging with '"
                                        + loadedChangeLog1.changeLogName
                                        + "'. '"
                                        + text4
                                        + "' maps to '"
                                        + text5
                                        + "' and '"
                                        + text5
                                        + "'."
                        );
                    }
                } else {
                    this.addSourceNameMapping(text4, text5);
                }
            }
        }

        if (loadedChangeLog1.methodMappingsByNewSignature != null) {
            if (this.methodMappingsByNewSignature != null && this.methodsHaveReturnTypes != loadedChangeLog1.methodsHaveReturnTypes) {
                String text7 = "Change log methods "
                        + (this.methodsHaveReturnTypes ? "have return types" : "have no return types")
                        + " which is inconsistent with change log \""
                        + loadedChangeLog1.changeLogName
                        + "\" whose methods "
                        + (loadedChangeLog1.methodsHaveReturnTypes ? "have return types" : "have no return types")
                        + ". All method entries in change logs being merged must have return types or no method entries can have return types.";
                throw new ChangeLogMergeException(text7);
            }

            if (this.methodMappingsByNewSignature != null && this.hasParameterChangeData() != loadedChangeLog1.hasParameterChangeData()) {
                String text8 = "Change log methods "
                        + (this.hasParameterChangeData() ? "have new method parameter data" : "have no new method parameter data")
                        + " which is inconsistent with change log \""
                        + loadedChangeLog1.changeLogName
                        + "\" whose methods "
                        + (loadedChangeLog1.hasParameterChangeData() ? "have new method parameter data" : "have no new method parameter data")
                        + ". All method entries in change logs being merged must have new method parameter data or no method entries can have new method parameter data.";
                throw new ChangeLogMergeException(text8);
            }

            Enumeration enumeration1 = loadedChangeLog1.methodMappingsByNewSignature.keys();

            while (enumeration1.hasMoreElements()) {
                String text9 = (String) enumeration1.nextElement();
                NestedMultiMap nestedMultiMap = loadedChangeLog1.methodMappingsByNewSignature.getNestedMultiMap(text9);
                if (this.methodMappingsByNewSignature != null && this.methodMappingsByNewSignature.containsKey(text9)) {
                    NestedMultiMap nestedMultiMap1 = this.methodMappingsByNewSignature.getNestedMultiMap(text9);
                    Enumeration enumeration4 = nestedMultiMap.keys();

                    while (enumeration4.hasMoreElements()) {
                        String text10 = (String) enumeration4.nextElement();
                        ListMultimap listMultimap2 = nestedMultiMap.getMultimap(text10);
                        if (nestedMultiMap1.containsKey(text10)) {
                            ListMultimap listMultimap3 = nestedMultiMap1.getMultimap(text10);
                            Enumeration enumeration5 = listMultimap2.keys();

                            while (enumeration5.hasMoreElements()) {
                                String text11 = (String) enumeration5.nextElement();
                                List list2 = listMultimap2.getValues(text11);
                                if (listMultimap3.containsKey(text11)) {
                                    List list3 = listMultimap3.getValues(text11);
                                    Iterator iterator2 = list2.iterator();

                                    while (iterator2.hasNext()) {
                                        ObjectPair objectPair1 = (ObjectPair) iterator2.next();
                                        String text12 = (String) objectPair1.getFirst();
                                        String text13 = (String) objectPair1.getSecond();
                                        Iterator iterator3 = list3.iterator();

                                        while (iterator3.hasNext()) {
                                            ObjectPair objectPair2 = (ObjectPair) iterator3.next();
                                            String text14 = (String) objectPair2.getFirst();
                                            String text15 = (String) objectPair2.getSecond();
                                            if (text13 != null) {
                                                if (text13.equals(text15) && !text12.equals(text14)) {
                                                    printWriter.println(
                                                            "ERROR: Method name clash name while merging with '"
                                                                    + loadedChangeLog1.changeLogName
                                                                    + "'. Both '"
                                                                    + text14
                                                                    + "' and '"
                                                                    + text12
                                                                    + "' map to new method name '"
                                                                    + text13
                                                                    + " "
                                                                    + text10
                                                                    + "("
                                                                    + text11
                                                                    + ")' in class '"
                                                                    + text9
                                                                    + "'."
                                                    );
                                                }
                                            } else if (!text12.equals(text14)) {
                                                printWriter.println(
                                                        "ERROR: Method name clash name while merging with '"
                                                                + loadedChangeLog1.changeLogName
                                                                + "'. Both '"
                                                                + text14
                                                                + "' and '"
                                                                + text12
                                                                + "' map to new method name '"
                                                                + text10
                                                                + "("
                                                                + text11
                                                                + ")' in class '"
                                                                + text9
                                                                + "'."
                                                );
                                            }
                                        }
                                    }
                                } else {
                                    printWriter.println(
                                            "WARNING: Different versions of class '"
                                                    + text9
                                                    + "' while merging with '"
                                                    + loadedChangeLog1.changeLogName
                                                    + "'.  Class '"
                                                    + text9
                                                    + "' in '"
                                                    + this.changeLogName
                                                    + "' does not have a new method name '"
                                                    + text10
                                                    + "("
                                                    + text11
                                                    + ")'."
                                    );
                                }
                            }
                        } else {
                            printWriter.println(
                                    "WARNING: Different versions of class '"
                                            + text9
                                            + "' while merging with '"
                                            + loadedChangeLog1.changeLogName
                                            + "'.  Class '"
                                            + text9
                                            + "' in '"
                                            + this.changeLogName
                                            + "' does not have a new method name '"
                                            + text10
                                            + "'."
                            );
                        }
                    }
                } else {
                    ListMultimap listMultimap1 = new ListMultimap();
                    Enumeration enumeration3 = nestedMultiMap.keys();

                    while (enumeration3.hasMoreElements()) {
                        String text16 = (String) enumeration3.nextElement();
                        ListMultimap listMultimap = nestedMultiMap.getMultimap(text16);
                        Enumeration enumeration = listMultimap.keys();

                        while (enumeration.hasMoreElements()) {
                            String text17 = (String) enumeration.nextElement();
                            List list1 = listMultimap.getValues(text17);
                            Iterator iterator1 = list1.iterator();

                            while (iterator1.hasNext()) {
                                ObjectPair objectPair = (ObjectPair) iterator1.next();
                                listMultimap1.addValue(
                                        new ChangeLogMemberKey((String) objectPair.getFirst(), text17, (String) objectPair.getSecond(), 0), new NewNameMapping(text16)
                                );
                            }
                        }
                    }

                    this.addMethodMappings(text9, listMultimap1);
                }
            }
        }

        if (loadedChangeLog1.lineNumberMappings != null) {
            Enumeration enumeration2 = loadedChangeLog1.lineNumberMappings.keys();

            while (enumeration2.hasMoreElements()) {
                String text18 = (String) enumeration2.nextElement();
                Map map1 = loadedChangeLog1.lineNumberMappings.getInnerMap(text18);
                if (this.lineNumberMappings != null && this.lineNumberMappings.containsKey(text18)) {
                    Map map2 = this.lineNumberMappings.getInnerMap(text18);
                    Iterator iterator5 = map1.entrySet().iterator();

                    while (iterator5.hasNext()) {
                        Entry entry1 = (Entry) iterator5.next();
                        Integer integer = (Integer) entry1.getKey();
                        Integer integer1 = (Integer) entry1.getValue();
                        if (map2.containsKey(integer)) {
                            if (!((Integer) map2.get(integer)).equals(integer1)) {
                                printWriter.println(
                                        "WARNING: Different line number mapping in class '"
                                                + text18
                                                + "' while merging with '"
                                                + loadedChangeLog1.changeLogName
                                                + "'. Line number "
                                                + integer
                                                + " is mapped to by "
                                                + integer1
                                                + " and "
                                                + map2.get(integer)
                                );
                            }
                        } else {
                            printWriter.println(
                                    "WARNING: Different line number mapping in class '"
                                            + text18
                                            + "' while merging with '"
                                            + loadedChangeLog1.changeLogName
                                            + "'. Line number "
                                            + integer
                                            + " does not appear in '"
                                            + this.changeLogName
                                            + "'."
                            );
                        }
                    }
                } else {
                    this.addLineNumberMappings(text18, this.lineNumberMappings.copyOf(map1));
                }
            }
        }

        return this;
    }

    @Override
    public void setMethodParameterChangeClasses(Object context) {}

    @Override
    public void addModuleAutoReflectionClass(Object context, Object context2) {}

    public String[] findOriginalMethodNames(String text, String text2, String text3, String text4) {
        String[] strings = null;
        if (this.methodMappingsByNewSignature != null) {
            List list1 = this.methodMappingsByNewSignature.getValues(text, text2, text4);
            if (list1 != null) {
                if (text3 == null) {
                    strings = new String[list1.size()];

                    for (int i = 0; i < strings.length; i++) {
                        strings[i] = (String) ((ObjectPair) list1.get(i)).getFirst();
                    }
                } else {
                    ArrayList arrayList = new ArrayList();

                    for (int i = 0; i < list1.size(); i++) {
                        ObjectPair objectPair = (ObjectPair) list1.get(i);
                        String text5 = (String) objectPair.getSecond();
                        if (text5 == null || text5.equals(text3)) {
                            arrayList.add(objectPair.getFirst());
                        }
                    }

                    if (arrayList.size() > 0) {
                        strings = new String[arrayList.size()];
                        strings = ((java.lang.String[]) (arrayList.toArray(strings)));
                    }
                }
            }
        }

        return strings;
    }

    @Override
    public void addLineNumberMappings(String text, Map map1) {
        if (this.lineNumberMappings == null) {
            this.lineNumberMappings = new TwoKeyMap(this.classCount);
        }

        this.lineNumberMappings.putInnerMap(text, map1);
    }

    @Override
    public void setAutoReflectionClass(Object context) {}
}
