package com.zelix.klassmaster.obfuscator.references;

import com.zelix.klassmaster.archive.InputFileLocation;
import com.zelix.klassmaster.archive.SourceArchive;
import com.zelix.klassmaster.changelog.ChangeLogMapping;
import com.zelix.klassmaster.classfile.ClassFileBase;
import com.zelix.klassmaster.classfile.ProgramClass;
import com.zelix.klassmaster.classfile.hierarchy.ClassHierarchyNode;
import com.zelix.klassmaster.classfile.hierarchy.ClassRepository;
import com.zelix.klassmaster.classfile.hierarchy.ClasspathClassLoader;
import com.zelix.klassmaster.exceptions.ZKMClassNotFoundException;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.exceptions.ZKMProcessingException;
import com.zelix.klassmaster.obfuscator.parameters.LookupClassOption;
import com.zelix.klassmaster.obfuscator.rename.SequentialNameGenerator;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.util.*;

import java.io.IOException;
import java.util.*;
import java.util.Map.Entry;

public class LookupClassFactory {
    private LookupClassFactory() {}

    public static String describeLookupClasses(String text, Set set1, ListMultimap listMultimap) {
        String text2 = "\t" + text + " : Created special lookup class" + (set1.size() == 1 ? "" : "es") + " as ";
        String text3 = ZKMStringUtils.pad("\t", 76, text2.length(), 32);
        StringBuilder stringBuilder = new StringBuilder();
        Iterator iterator = set1.iterator();

        while (iterator.hasNext()) {
            ProgramClass programClass1 = (ProgramClass) iterator.next();
            StringBuilder stringBuilder1;
            char text4;
            if (stringBuilder.length() == 0) {
                stringBuilder.append(text2);
                stringBuilder1 = stringBuilder;
                text4 = '\'';
            } else {
                stringBuilder.append(text3);
                stringBuilder1 = stringBuilder;
                text4 = '\'';
            }

            stringBuilder1.append(text4);
            stringBuilder.append(programClass1.getDottedClassName());
            stringBuilder.append('\'');
            List list1 = listMultimap.getValues(programClass1);
            if (list1 != null) {
                for (int i = 0; i < list1.size(); i++) {
                    SourceArchive sourceArchive1 = (SourceArchive) list1.get(i);
                    if (i == 0) {
                        stringBuilder.append(" in module" + (list1.size() > 1 ? "s '" : " '"));
                    }

                    stringBuilder.append(sourceArchive1.getModuleName());
                    if (i < list1.size() - 1) {
                        stringBuilder.append("', ");
                    } else {
                        stringBuilder.append('\'');
                    }
                }

                stringBuilder.append(ZKMUtils.LINE_SEPARATOR);
            } else {
                stringBuilder.append(ZKMUtils.LINE_SEPARATOR);
            }
        }

        return stringBuilder.toString();
    }

    public static String describeLookupClassesByArchive(String text, Set set1, Map map1) {
        ListMultimap listMultimap = new ListMultimap();
        Iterator iterator = map1.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry entry = (Entry) iterator.next();
            listMultimap.addValue(entry.getValue(), entry.getKey());
        }

        return describeLookupClasses(text, set1, listMultimap);
    }

    public static ProgramClass[] createLookupClasses(Set set1, Map map1, ObservableHolder observableHolder,
            ObservableHolder observableHolder1, Map map2, Map map3, Set set2, Map map4, int value, int value2,
            SyntheticClassFactory syntheticClassFactory, ClassRepository classRepository1,
            LookupClassOption lookupClassOption) throws ZKMException, IOException {
        ProgramClass[] programClass1 = null;
        HashMap hashMap = ZKMUtils.createHashMap();
        Iterator iterator = set1.iterator();

        while (iterator.hasNext()) {
            String text = (String) iterator.next();
            LookupClassOption lookupClassOption1 = lookupClassOption;
            Integer integer1 = value2;
            Integer integer = 30276;
            ProgramClass programClass2 = syntheticClassFactory.createSyntheticClass(text, value, integer, integer1, lookupClassOption1);
            programClass1 = classRepository1.addClass(programClass2);
            hashMap.put(text, programClass2);
            set2.add(programClass2);
            if (programClass2.supportsJava6()) {
                programClass2.markAllMethodsModified();
            }
        }

        if (lookupClassOption == null || lookupClassOption.shouldMapClassesToLookupClass()) {
            iterator = map1.entrySet().iterator();

            while (iterator.hasNext()) {
                Entry entry = (Entry) iterator.next();
                ProgramClass programClass5 = (ProgramClass) entry.getKey();
                String text2 = (String) entry.getValue();
                ProgramClass programClass3 = (ProgramClass) hashMap.get(text2);
                map3.put(programClass5, programClass3);
            }

            iterator = map4.entrySet().iterator();

            while (iterator.hasNext()) {
                Entry entry1 = (Entry) iterator.next();
                SourceArchive sourceArchive1 = (SourceArchive) entry1.getKey();
                String text3 = (String) entry1.getValue();
                ProgramClass programClass6 = (ProgramClass) hashMap.get(text3);
                map2.put(sourceArchive1, programClass6);
            }

            if (!observableHolder.isValueNull()) {
                ProgramClass programClass4 = (ProgramClass) hashMap.get(observableHolder.getValue());
                observableHolder1.setValue(programClass4);
            }
        }

        return programClass1;
    }

    public static void assignClassesToLookupNames(ObservableHolder observableHolder, Map map1, Set set1, Map map2,
            ReadOnlyMultiMapView readOnlyMultiMapView) {
        Iterator iterator = readOnlyMultiMapView.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry entry = (Entry) iterator.next();
            SourceArchive sourceArchive1 = (SourceArchive) entry.getKey();
            String text = (String) map1.get(sourceArchive1);
            Iterator iterator1 = ((List) entry.getValue()).iterator();

            while (iterator1.hasNext()) {
                ProgramClass programClass1 = (ProgramClass) iterator1.next();
                map2.put(programClass1, text);
            }
        }

        if (!set1.isEmpty()) {
            String text2 = (String) observableHolder.getValue();
            Iterator iterator2 = set1.iterator();

            while (iterator2.hasNext()) {
                ProgramClass programClass2 = (ProgramClass) iterator2.next();
                map2.put(programClass2, text2);
            }
        }
    }

    public static void checkCommonPackage(SourceArchive sourceArchive1, SetMultiMap setMultiMap,
            SetMultiMap setMultiMap1) throws ZKMProcessingException {
        if (setMultiMap1.getValues(sourceArchive1).isEmpty()) {
            StringBuilder stringBuilder = new StringBuilder();
            stringBuilder.append("There are modules that have packages in common but there is no one package that is common to them all : '");
            Iterator iterator = setMultiMap.getValues(sourceArchive1).iterator();

            while (iterator.hasNext()) {
                SourceArchive sourceArchive2 = (SourceArchive) iterator.next();
                stringBuilder.append(sourceArchive2.getModuleName());
                stringBuilder.append(", ");
            }

            stringBuilder.append(sourceArchive1.getModuleName());
            stringBuilder.append('\'');
            throw new ZKMProcessingException(stringBuilder.toString());
        }
    }

    public static ReadOnlyMultiMapView filterModuleArchives(ReadOnlyMultiMapView readOnlyMultiMapView,
            SetMultiMap setMultiMap, SetMultiMap setMultiMap1) {
        ListMultimap listMultimap = new ListMultimap(readOnlyMultiMapView.getKeyCount());
        SetMultiMap setMultiMap2 = new SetMultiMap(readOnlyMultiMapView.getKeyCount());
        Iterator iterator = readOnlyMultiMapView.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry entry = (Entry) iterator.next();
            SourceArchive sourceArchive1 = (SourceArchive) entry.getKey();
            if (sourceArchive1.hasModuleName()) {
                List list1 = (List) entry.getValue();
                listMultimap.appendValues(sourceArchive1, list1);
                Iterator iterator1 = list1.iterator();

                while (iterator1.hasNext()) {
                    ProgramClass programClass1 = (ProgramClass) iterator1.next();
                    setMultiMap2.addValue(sourceArchive1, programClass1.getPackagePath());
                }
            }
        }

        computeCommonPackages(setMultiMap1, setMultiMap, setMultiMap2);
        return new ReadOnlyMultiMapView(listMultimap);
    }

    public static Set assignLookupClassNames(Set set1, String text, ObservableHolder observableHolder, Map map1,
            Map map2, String text2, String text3, Set set2, Set set3, ReadOnlyMultiMapView readOnlyMultiMapView,
            SetMultiMap setMultiMap, SetMultiMap setMultiMap1, EnumerableMap enumerableMap,
            EnumerableMap enumerableMap1, EnumerableMap enumerableMap2, Set set4, String text4, boolean flag,
            boolean flag2, List list1, ClasspathClassLoader classpathClassLoader1,
            ScriptEnvironment scriptEnvironment1) throws ZKMException, IOException {
        String text5 = null;
        if (text3 != null && text3.length() > 0) {
            String text6 = ZKMUtils.dotsToSlashes(text3);
            String text7 = (String) enumerableMap.get(text6);
            if (text7 != null) {
                text5 = text7;
            } else {
                scriptEnvironment1.logWarning(
                        "Package '" + text3 + "' specified in '" + text2 + "' parameter but the package does not exist.  Another package will be used."
                );
            }
        }

        boolean flag3 = set2.size() > 0;
        HashSet hashSet = ZKMUtils.createHashSet((flag3 ? 1 : 0) + ZKMUtils.getPrimeCapacity(readOnlyMultiMapView.getKeyCount()));
        if (readOnlyMultiMapView.getKeyCount() == 0) {
            Boolean boolean2 = flag2;
            List list2 = list1;
            ClasspathClassLoader classpathClassLoader2 = classpathClassLoader1;
            Boolean boolean1 = flag;
            String text8 = text4;
            Set set7 = set4;
            EnumerableMap enumerableMap5 = enumerableMap2;
            EnumerableMap enumerableMap4 = enumerableMap1;
            EnumerableMap enumerableMap3 = enumerableMap;
            Set set6 = set1;
            String value = generateLookupClassName(
                    text,
                    text5,
                    (Collection) null,
                    set6,
                    enumerableMap3,
                    enumerableMap4,
                    enumerableMap5,
                    set7,
                    text8,
                    boolean1,
                    classpathClassLoader2,
                    list2,
                    boolean2
            );
            hashSet.add(value);
            observableHolder.setValue(value);
            Iterator iterator2 = set1.iterator();

            while (iterator2.hasNext()) {
                ProgramClass programClass1 = (ProgramClass) iterator2.next();
                if (!programClass1.isGenerated()) {
                    map2.put(programClass1, value);
                }
            }

            return hashSet;
        }
        Iterator iterator = readOnlyMultiMapView.entrySet().iterator();
        while (iterator.hasNext()) {
            Entry entry = (Entry) iterator.next();
            SourceArchive sourceArchive1 = (SourceArchive) entry.getKey();
            if (!map1.containsKey(sourceArchive1)) {
                checkCommonPackage(sourceArchive1, setMultiMap, setMultiMap1);
                if (!map1.containsKey(sourceArchive1)) {
                    String text9 = null;
                    if (setMultiMap.containsKey(sourceArchive1)) {
                        Set set5 = setMultiMap.getValues(sourceArchive1);
                        Iterator iterator1 = set5.iterator();

                        while (iterator1.hasNext()) {
                            SourceArchive sourceArchive2 = (SourceArchive) iterator1.next();
                            if (map1.containsKey(sourceArchive2)) {
                                text9 = (String) map1.get(sourceArchive2);
                                ZKMAssert.assertTrue(
                                        setMultiMap1.getValues(sourceArchive1).contains(ClassFileBase.getPackagePath(text9)),
                                        new String[]{"No common package names : '" + sourceArchive1.getModuleName() + "' and '" + sourceArchive2.getModuleName() + "'"}
                                );
                                break;
                            }
                        }
                    }

                    if (text9 == null) {
                        Set set10 = setMultiMap1.getValues(sourceArchive1);
                        Collection collection1 = (Collection) entry.getValue();
                        Boolean boolean3 = flag2;
                        text9 = generateLookupClassName(
                                text,
                                text5,
                                set10,
                                collection1,
                                enumerableMap,
                                enumerableMap1,
                                enumerableMap2,
                                set4,
                                text4,
                                flag,
                                classpathClassLoader1,
                                list1,
                                boolean3
                        );
                    }

                    map1.put(sourceArchive1, text9);
                }
            }
        }
        if (!set3.isEmpty() && observableHolder.isValueNull()) {
            HashSet hashSet1 = ZKMUtils.createHashSetFrom(set2);
            hashSet1.removeAll(set3);
            String text10 = null;
            Iterator iterator3 = hashSet1.iterator();

            while (iterator3.hasNext()) {
                ProgramClass programClass2 = (ProgramClass) iterator3.next();
                Enumeration enumeration = programClass2.enumerateInputLocations();

                while (enumeration.hasMoreElements()) {
                    InputFileLocation inputFileLocation = (InputFileLocation) enumeration.nextElement();
                    if (inputFileLocation.isArchiveEntry()) {
                        SourceArchive sourceArchive3 = inputFileLocation.getSourceArchive();
                        if (sourceArchive3.hasModuleName()) {
                            SourceArchive sourceArchive5 = sourceArchive3;
                            text10 = (String) map1.get(sourceArchive5);
                        }
                    }
                }
            }

            String value2 = text10;
            if (value2 == null) {
                Boolean boolean5 = flag2;
                List list3 = list1;
                ClasspathClassLoader classpathClassLoader3 = classpathClassLoader1;
                Boolean boolean4 = flag;
                String text11 = text4;
                Set set9 = set4;
                EnumerableMap enumerableMap8 = enumerableMap2;
                EnumerableMap enumerableMap7 = enumerableMap1;
                EnumerableMap enumerableMap6 = enumerableMap;
                Set set8 = set3;
                value2 = generateLookupClassName(
                        text,
                        text5,
                        (Collection) null,
                        set8,
                        enumerableMap6,
                        enumerableMap7,
                        enumerableMap8,
                        set9,
                        text11,
                        boolean4,
                        classpathClassLoader3,
                        list3,
                        boolean5
                );
                hashSet.add(value2);
            }

            observableHolder.setValue(value2);
            Iterator iterator4 = set3.iterator();

            while (iterator4.hasNext()) {
                ProgramClass programClass3 = (ProgramClass) iterator4.next();
                map2.put(programClass3, value2);
            }
        }
        iterator = readOnlyMultiMapView.entrySet().iterator();
        while (iterator.hasNext()) {
            Entry entry1 = (Entry) iterator.next();
            SourceArchive sourceArchive4 = (SourceArchive) entry1.getKey();
            String text12 = (String) map1.get(sourceArchive4);
            hashSet.add(text12);
            Iterator iterator5 = ((List) entry1.getValue()).iterator();

            while (iterator5.hasNext()) {
                ProgramClass programClass4 = (ProgramClass) iterator5.next();
                if (!programClass4.isGenerated()) {
                    map2.put(programClass4, text12);
                }
            }
        }
        return hashSet;
    }

    public static String validateChangeLogLookupName(String text, String text2, String text3, String text4,
            String text5, Set set1, ChangeLogMapping changeLogMapping1, EnumerableMap enumerableMap) throws IOException {
        String text6 = ZKMUtils.dotsToSlashes(text2);
        if (enumerableMap.containsKey(text6)) {
            changeLogMapping1.logError(
                    "The class '"
                            + text2
                            + "' appears in the change log as a "
                            + text5
                            + " lookup class but that name is already used. Another name will be used. You must distribute this application as a whole. (1)"
            );
            return null;
        }

        if (ClassHierarchyNode.findNode(text6) != null) {
            ProgramClass programClass1 = ClassHierarchyNode.findProgramClass(text6);
            changeLogMapping1.logError(
                    "The class '"
                            + text2
                            + "' appears in the change log as a "
                            + text5
                            + " lookup class but that name is already used. Another name will be used. You must distribute this application as a whole."
                            + (programClass1 == null ? "" : " : " + programClass1.getCreationKind())
                            + " (2)"
                            + ""
            );
            return null;
        }

        String packagePath = ClassFileBase.getPackagePath(text6);
        if (text4 != null) {
            String text7 = ZKMUtils.dotsToSlashes(text4);
            String newPackageName = changeLogMapping1.getNewPackageName(text7);
            if (newPackageName == null && changeLogMapping1.hasPackageMapping(text7)) {
                newPackageName = text7;
            }

            if (newPackageName == null || !newPackageName.equals(packagePath)) {
                String text8 = "'"
                        + text3
                        + "' parameter in 'obfuscate' statement specifies package name '"
                        + text4
                        + "' but input change log '"
                        + changeLogMapping1.getChangeLogName()
                        + "' contains a '"
                        + text
                        + "' clause specifying package name '"
                        + ZKMUtils.slashesToDots(packagePath)
                        + "' which will be used.";
                changeLogMapping1.logWarning(text8);
            }
        }

        if (!set1.contains(packagePath)) {
            String text9 = ZKMUtils.toQuotedListString(set1);
            changeLogMapping1.logError(
                    "The class '"
                            + text2
                            + "' appears in the change log '"
                            + text
                            + "' clause as a "
                            + text5
                            + " lookup class but it is not in a suitable package. Another name will be used. You must distribute this application as a whole. : {"
                            + text9
                            + "}"
            );
            return null;
        }
        return text6;
    }

    public static void findMinClassVersion(MutableInt mutableInt, MutableInt mutableInt1,
            ClassFileBase[] classFileBases, Integer integer) {
        int value = Integer.MAX_VALUE;
        int minorVersion = Integer.MAX_VALUE;

        for (ClassFileBase classFileBase : classFileBases) {
            int majorVersion = classFileBase.getMajorVersion();
            if (majorVersion < value) {
                value = majorVersion;
                minorVersion = classFileBase.getMinorVersion();
            } else if (majorVersion == value && classFileBase.getMinorVersion() < minorVersion) {
                minorVersion = classFileBase.getMinorVersion();
            }
        }

        if (integer != null) {
            int bd = JavaRuntimeVersion.toClassMajorVersion(integer);
            if (bd > value) {
                value = bd;
                minorVersion = 0;
            }
        }

        mutableInt.setValue(value);
        mutableInt1.setValue(minorVersion);
    }

    public static Set partitionClassesByModule(Set set1, Set set2, Set set3, Set set4) throws ZKMClassNotFoundException {
        HashSet hashSet = ZKMUtils.createHashSet(ZKMUtils.getPrimeCapacity(set1.size()));
        Iterator iterator = set1.iterator();

        while (iterator.hasNext()) {
            ProgramClass programClass1 = (ProgramClass) iterator.next();
            if (!programClass1.isGenerated()) {
                ArrayList arrayList = new ArrayList();
                if (!programClass1.isMultiRelease()) {
                    hashSet.add(programClass1);
                } else {
                    Iterator iterator1 = programClass1.getAllVersions().iterator();

                    while (iterator1.hasNext()) {
                        ClassFileBase classFileBase = (ClassFileBase) iterator1.next();
                        arrayList.add((ProgramClass) classFileBase);
                    }

                    hashSet.addAll(arrayList);
                }

                boolean flag = false;
                boolean flag2 = false;
                Enumeration enumeration = programClass1.enumerateInputLocations();

                while (enumeration.hasMoreElements()) {
                    InputFileLocation inputFileLocation = (InputFileLocation) enumeration.nextElement();
                    if (inputFileLocation.isArchiveEntry()) {
                        if (inputFileLocation.getSourceArchive().hasModuleName()) {
                            flag = true;
                        } else {
                            flag2 = true;
                        }
                    } else {
                        flag2 = true;
                    }
                }

                if (flag2) {
                    if (programClass1.isMultiRelease()) {
                        set2.addAll(arrayList);
                        if (!flag) {
                            set3.addAll(arrayList);
                        }
                    } else {
                        set2.add(programClass1);
                        if (!flag) {
                            set3.add(programClass1);
                        }
                    }
                }
            }
        }

        iterator = set2.iterator();

        while (iterator.hasNext()) {
            ProgramClass programClass2 = (ProgramClass) iterator.next();
            set4.add(programClass2.getPackagePath());
        }

        return hashSet;
    }

    public static String describeLookupClassTriples(String text, ListMultimap listMultimap, Set set1) {
        String text2 = "\t" + text + " : Created special lookup classes as ";
        String text3 = ZKMStringUtils.pad("\t", 76, text2.length(), 32);
        StringBuilder stringBuilder = new StringBuilder();
        Iterator iterator = set1.iterator();

        while (iterator.hasNext()) {
            ObjectTriple objectTriple = (ObjectTriple) iterator.next();
            StringBuilder stringBuilder1;
            char text4;
            if (stringBuilder.length() == 0) {
                stringBuilder.append(text2);
                stringBuilder1 = stringBuilder;
                text4 = '\'';
            } else {
                stringBuilder.append(text3);
                stringBuilder1 = stringBuilder;
                text4 = '\'';
            }

            stringBuilder1.append(text4);
            stringBuilder.append(((ProgramClass) objectTriple.getFirst()).getDottedClassName());
            stringBuilder.append("', '");
            stringBuilder.append(((ProgramClass) objectTriple.getSecond()).getDottedClassName());
            stringBuilder.append("' and '");
            stringBuilder.append(((ProgramClass) objectTriple.getThird()).getDottedClassName());
            stringBuilder.append('\'');
            List list1 = listMultimap.getValues(objectTriple);
            if (list1 != null) {
                for (int i = 0; i < list1.size(); i++) {
                    SourceArchive sourceArchive1 = (SourceArchive) list1.get(i);
                    if (i == 0) {
                        stringBuilder.append(" in module" + (list1.size() > 1 ? "s '" : " '"));
                    }

                    stringBuilder.append(sourceArchive1.getModuleName());
                    if (i < list1.size() - 1) {
                        stringBuilder.append("', ");
                    } else {
                        stringBuilder.append('\'');
                    }
                }

                stringBuilder.append(ZKMUtils.LINE_SEPARATOR);
            } else {
                stringBuilder.append(ZKMUtils.LINE_SEPARATOR);
            }
        }

        return stringBuilder.toString();
    }

    public static String generateLookupClassName(String text, String text2, Collection collection1,
            Collection collection2, EnumerableMap enumerableMap, EnumerableMap enumerableMap1,
            EnumerableMap enumerableMap2, Set set1, String text3, boolean flag,
            ClasspathClassLoader classpathClassLoader1, List list1, Boolean boolean1) throws ZKMException, IOException {
        HashSet hashSet = ZKMUtils.createHashSet();
        Iterator iterator = collection2.iterator();

        while (iterator.hasNext()) {
            ProgramClass programClass1 = (ProgramClass) iterator.next();
            hashSet.add(programClass1.getPackagePath());
        }

        if (text != null && hashSet.contains(ClassFileBase.getPackagePath(text))) {
            return text;
        }

        String text4 = null;
        if (text2 != null && hashSet.contains(text2)) {
            text4 = text2;
        }

        int count = collection2.size();
        if (text4 == null) {
            HashSet hashSet1 = null;
            if (collection1 != null) {
                hashSet1 = ZKMUtils.createHashSet(ZKMUtils.getPrimeCapacity(collection1.size()));
                Iterator iterator1 = collection1.iterator();

                while (iterator1.hasNext()) {
                    String text5 = (String) iterator1.next();
                    String text6 = (String) ZKMUtils.mapOrSelf(text5, enumerableMap);
                    hashSet1.add(text6);
                }
            }

            CountingBag countingBag = new CountingBag(count);
            Iterator iterator3 = collection2.iterator();

            while (iterator3.hasNext()) {
                ProgramClass programClass3 = (ProgramClass) iterator3.next();
                if (hashSet1 == null || hashSet1.contains(programClass3.getPackagePath())) {
                    programClass3.countReferencedProgramClasses(countingBag);
                    countingBag.add(programClass3);
                }
            }

            iterator3 = countingBag.iterator();

            while (iterator3.hasNext()) {
                ProgramClass programClass4 = (ProgramClass) iterator3.next();
                if (!collection2.contains(programClass4)) {
                    iterator3.remove();
                }
            }

            CountingBag countingBag1 = new CountingBag();
            CountingBag countingBag2 = new CountingBag();
            Iterator iterator2 = countingBag.iterator();

            while (iterator2.hasNext()) {
                ProgramClass programClass2 = (ProgramClass) iterator2.next();
                String packagePath = programClass2.getPackagePath();
                countingBag1.add(packagePath);
                int value = countingBag1.getCount(packagePath) + countingBag.getCount(programClass2) - 1;
                String text7 = packagePath;
                countingBag1.addCount(text7, value);
                if (programClass2.isPublic()) {
                    countingBag2.add(packagePath);
                    value = countingBag2.getCount(packagePath) + countingBag.getCount(programClass2) - 1;
                    text7 = packagePath;
                    countingBag2.addCount(text7, value);
                }
            }

            List list2 = countingBag2.getSortedByCount();
            if (list2.size() > 0) {
                text4 = (String) list2.get(0);
            } else {
                List list3 = countingBag1.getSortedByCount();
                if (list3.size() > 0) {
                    text4 = (String) list3.get(0);
                }
            }

            if (text4 == null) {
                text4 = "";
            }
        }

        TwoKeyMap twoKeyMap = new TwoKeyMap();
        HashSet hashSet2 = ZKMUtils.createHashSet();
        HashSet hashSet3 = ZKMUtils.createHashSet();
        Iterator iterator4 = collection2.iterator();

        while (iterator4.hasNext()) {
            ProgramClass programClass5 = (ProgramClass) iterator4.next();
            twoKeyMap.putValue(programClass5.getPackagePath(), programClass5.getSimpleName(), programClass5);
            String lowerCaseName = programClass5.getLowerCaseName();
            hashSet2.add(lowerCaseName);
            hashSet3.add(ClassFileBase.stripPackage(lowerCaseName));
        }

        Map map1 = twoKeyMap.getInnerMap(text4);
        SequentialNameGenerator sequentialNameGenerator = new SequentialNameGenerator(
                SequentialNameGenerator.LOWER_UNDERSCORE_CHARS, SequentialNameGenerator.LOWER_DIGIT_UNDERSCORE_CHARS, list1, boolean1
        );
        String text8 = null;

        do {
            String text9 = sequentialNameGenerator.nextPrefixedName(text3);
            String text10 = (text4.length() > 0 ? text4 + '/' : "") + text9;
            if ((!flag || !hashSet3.contains(text9))
                    && !set1.contains(text10)
                    && (enumerableMap1 == null || !enumerableMap1.containsKey(text10))
                    && (enumerableMap2 == null || !enumerableMap2.containsKey(text10))
                    && (map1 == null || !map1.containsKey(text9))
                    && !hashSet2.contains(text10.toLowerCase())
                    && ClassHierarchyNode.findClassFile(text10) == null
                    && classpathClassLoader1.findClassFileQuietly(text10) == null) {
                text8 = text10;
            }
        } while (text8 == null);

        set1.add(text8);
        return text8;
    }

    public static void computeCommonPackages(SetMultiMap setMultiMap, SetMultiMap setMultiMap1,
            SetMultiMap setMultiMap2) {
        SetMultiMap setMultiMap3 = new SetMultiMap();
        Iterator iterator = setMultiMap2.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry entry = (Entry) iterator.next();
            SourceArchive sourceArchive1 = (SourceArchive) entry.getKey();
            Set set1 = (Set) entry.getValue();
            setMultiMap.addValues(sourceArchive1, set1);
            Iterator iterator1 = set1.iterator();

            while (iterator1.hasNext()) {
                String text = (String) iterator1.next();
                setMultiMap3.addValue(text, sourceArchive1);
            }
        }

        iterator = setMultiMap3.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry entry1 = (Entry) iterator.next();
            Set set3 = (Set) entry1.getValue();
            if (set3.size() > 1) {
                Iterator iterator3 = set3.iterator();
                HashSet hashSet = ZKMUtils.createHashSetFrom(setMultiMap.getValues(iterator3.next()));

                while (iterator3.hasNext()) {
                    SourceArchive sourceArchive3 = (SourceArchive) iterator3.next();
                    Set set2 = setMultiMap.getValues(sourceArchive3);
                    hashSet.retainAll(set2);
                }

                Iterator iterator4 = set3.iterator();

                while (iterator4.hasNext()) {
                    SourceArchive sourceArchive4 = (SourceArchive) iterator4.next();
                    setMultiMap.putValueSet(sourceArchive4, ZKMUtils.createHashSetFrom(hashSet));
                }

                iterator4 = set3.iterator();

                while (iterator4.hasNext()) {
                    SourceArchive sourceArchive5 = (SourceArchive) iterator4.next();
                    Iterator iterator2 = set3.iterator();

                    while (iterator2.hasNext()) {
                        SourceArchive sourceArchive2 = (SourceArchive) iterator2.next();
                        if (sourceArchive5 != sourceArchive2) {
                            setMultiMap1.addValue(sourceArchive5, sourceArchive2);
                        }
                    }
                }
            }
        }
    }
}
