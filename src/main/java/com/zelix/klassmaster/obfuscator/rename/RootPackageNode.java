package com.zelix.klassmaster.obfuscator.rename;

import com.zelix.klassmaster.changelog.ChangeLogMapping;
import com.zelix.klassmaster.classfile.ClassFileBase;
import com.zelix.klassmaster.classfile.ProgramClass;
import com.zelix.klassmaster.classfile.hierarchy.ClassPathResolver;
import com.zelix.klassmaster.config.HiddenOptionFlags;
import com.zelix.klassmaster.config.MixedCaseNamesMode;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.obfuscator.exclude.NameExclusionSet;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.util.*;

import java.io.IOException;
import java.util.*;
import java.util.Map.Entry;

public class RootPackageNode extends PackageTreeNodeBase {
    public static String[] getParentPackagePaths(String text) {
        String[] strings = splitPackagePath(text);
        int count = Math.max(0, strings.length - 1);
        String[] strings1 = new String[count];
        StringBuffer stringBuffer = new StringBuffer();

        for (int i = 0; i < count; i++) {
            if (i > 0) {
                stringBuffer.append('/');
            }

            stringBuffer.append(strings[i]);
            strings1[i] = stringBuffer.toString();
        }

        return strings1;
    }

    public static String normalizePackageName(String text,
            ObservableHolder observableHolder) throws ZKMException, IOException {
        String text2 = text.trim();
        String value = null;
        if (text2.length() > 0) {
            text2 = text2.replace('.', '/');
            if (text2.startsWith("/")) {
                value = "Leading package separator character";
            } else if (text2.indexOf("//") > -1) {
                value = "Duplicate package separator character";
            } else {
                if (text2.endsWith("/")) {
                    text2 = text2.substring(0, text2.length() - 1);
                }

                StringTokenizer stringTokenizer = new StringTokenizer(text2, "/");

                while (stringTokenizer.hasMoreTokens() && value == null) {
                    String text3 = stringTokenizer.nextToken();

                    for (int i = 0; i < text3.length(); i++) {
                        if (!Character.isJavaIdentifierPart(text3.charAt(i))) {
                            value = "Invalid character '" + text3.charAt(i) + "'";
                            break;
                        }
                    }
                }
            }
        }

        observableHolder.setValue(value);
        return text2;
    }

    public static String[] splitPackagePath(String text) {
        StringTokenizer stringTokenizer = new StringTokenizer(text, "/");
        int count = stringTokenizer.countTokens();
        String[] strings = new String[count];

        for (int i = 0; i < count; i++) {
            strings[i] = stringTokenizer.nextToken();
        }

        return strings;
    }

    public void buildFromClasses(ClassFileBase[] classFileBases) {
        super.children.clear();

        for (int i = 0; i < classFileBases.length; i++) {
            this.addClassPackage(classFileBases[i].getClassName());
        }

        this.markArchiveOnlyPackages(classFileBases);
    }

    public void addClassPackageWithFlags(String text, Map map1) {
        int value = text.lastIndexOf(47);
        if (value != -1) {
            String[] strings = splitPackagePath(text.substring(0, value));
            if (strings.length > 0) {
                this.addPackagePath(0, strings, map1);
            }
        }
    }

    public HashMap assignPackageNames(NameExclusionSet nameExclusionSet, ChangeLogMapping changeLogMapping1,
            PackageNameGeneratorBase packageNameGeneratorBase, ListMultimap listMultimap, boolean flag, Map map1,
            boolean flag2) throws IOException {
        java.lang.Object[] packageTreeNodes = null;
        List list1 = this.getAllPackagePaths();
        HashMap hashMap = ZKMUtils.createHashMap(ZKMUtils.getPrimeCapacity(list1.size()));
        ListMultimap listMultimap1 = new ListMultimap(list1.size());

        for (int i = 0; i < list1.size(); i++) {
            String text = (String) list1.get(i);
            if (nameExclusionSet.isPackageExcluded(text)) {
                hashMap.put(text, text);
                listMultimap1.addValue(text, text);
            } else if (changeLogMapping1 != null && changeLogMapping1.hasPackageMapping(text)) {
                String newPackageName = changeLogMapping1.getNewPackageName(text);
                if (newPackageName != null) {
                    hashMap.put(text, newPackageName);
                    listMultimap1.addValue(newPackageName, text);
                } else {
                    hashMap.put(text, text);
                    listMultimap1.addValue(text, text);
                }
            } else if (map1 != null && map1.containsKey(text)) {
                NamedFlag namedFlag = (NamedFlag) map1.get(text);
                if (!namedFlag.isBlocked()) {
                    String name = namedFlag.getName();
                    hashMap.put(text, name);
                    listMultimap1.addValue(name, text);
                }
            }
        }

        TwoKeyMap twoKeyMap = new TwoKeyMap();
        Enumeration enumeration = listMultimap1.keys();

        while (enumeration.hasMoreElements()) {
            String text2 = (String) enumeration.nextElement();
            List list3 = listMultimap1.getValues(text2);

            for (int i = 0; i < list3.size(); i++) {
                String text3 = (String) list3.get(i);
                List list2 = listMultimap.getValues(text3);
                if (list2 != null) {
                    for (int j = 0; j < list2.size(); j++) {
                        ProgramClass programClass1 = (ProgramClass) list2.get(j);
                        if (nameExclusionSet.isClassExcluded(programClass1)) {
                            twoKeyMap.putValue(text2, programClass1.getSimpleName(), programClass1);
                        }
                    }
                }
            }
        }

        if (!flag) {
            label76:
            {
                packageTreeNodes = super.children.toArray(new PackageTreeNode[super.children.size()]);
                List list4;
                if (!flag2) {
                    if (!HiddenOptionFlags.RANDOMIZE_OBFUSCATION) {
                        Arrays.sort(packageTreeNodes);
                        break label76;
                    }

                    list4 = Arrays.asList(packageTreeNodes);
                } else {
                    list4 = Arrays.asList(packageTreeNodes);
                }

                ZKMUtils.shuffleList(list4, ZKMUtils.createRandom(8));
            }

            for (int i = 0; i < packageTreeNodes.length; i++) {
                PackageTreeNode packageTreeNode = ((com.zelix.klassmaster.obfuscator.rename.PackageTreeNode) (packageTreeNodes[i]));
                packageTreeNode.assignNewNamesRecursively(
                        nameExclusionSet, changeLogMapping1, packageNameGeneratorBase, hashMap, listMultimap1, twoKeyMap, listMultimap, flag2
                );
            }
        } else {
            Map map2 = this.getNodesByPath();
            Iterator iterator = map2.entrySet().iterator();

            while (iterator.hasNext()) {
                Entry entry = (Entry) iterator.next();
                String text4 = (String) entry.getKey();
                String text5 = (String) hashMap.get(text4);
                if (text5 == null) {
                    NamedFlag namedFlag1 = (NamedFlag) map1.get(text4);
                    String name2 = namedFlag1.getName();
                    PackageTreeNodeBase packageTreeNodeBase = (PackageTreeNodeBase) map2.get(name2);
                    if (packageTreeNodeBase == null) {}

                    boolean archiveOnly = ((PackageTreeNode) entry.getValue()).isArchiveOnly();
                    ChangeLogMapping changeLogMapping2 = changeLogMapping1;
                    text5 = packageNameGeneratorBase.generatePackageName(
                            name2, archiveOnly, false, listMultimap1, twoKeyMap, (Set) null, changeLogMapping2, nameExclusionSet
                    );
                    if (name2.length() > 0) {
                        text5 = name2 + "/" + text5;
                    }

                    hashMap.put(text4, text5);
                    listMultimap1.addValue(text5, text4);
                }
            }
        }

        this.rebuildFromRenamedPackages(listMultimap1);
        return hashMap;
    }

    public void checkChangeLogPackageClashes(TwoKeyMap twoKeyMap, NameExclusionSet nameExclusionSet,
            ChangeLogMapping changeLogMapping1) throws IOException {
        if (changeLogMapping1 != null) {
            ArrayList arrayList = changeLogMapping1.getSortedPackageNames();
            int count = arrayList.size();

            for (int i = 0; i < count; i++) {
                String text = (String) arrayList.get(i);
                String newPackageName = changeLogMapping1.getNewPackageName(text);
                if (newPackageName == null) {
                    newPackageName = text;
                }

                if (!nameExclusionSet.isPackageExcluded(text) && nameExclusionSet.isClassNameExcluded(newPackageName)) {
                    changeLogMapping1.reportFatalError(
                            "Package \""
                                    + ZKMUtils.slashesToDots(text)
                                    + "\" is mapped to \""
                                    + ZKMUtils.slashesToDots(newPackageName)
                                    + "\" but this would result in a clash with class \""
                                    + ZKMUtils.slashesToDots(newPackageName)
                                    + "\" that will not be renamed."
                    );
                }
            }

            HashMap hashMap = ZKMUtils.createHashMap();
            Enumeration enumeration = twoKeyMap.keys();

            while (enumeration.hasMoreElements()) {
                String text2 = (String) enumeration.nextElement();
                if (nameExclusionSet.isPackageExcluded(text2) || changeLogMapping1.hasPackageMapping(text2) && !changeLogMapping1.hasNewPackageName(text2)) {
                    Map map1 = twoKeyMap.getInnerMap(text2);
                    if (map1 != null) {
                        Iterator iterator = map1.entrySet().iterator();

                        while (iterator.hasNext()) {
                            Entry entry = (Entry) iterator.next();
                            String text3 = (String) entry.getValue();
                            hashMap.put(text3, text3);
                        }
                    }
                }
            }

            enumeration = twoKeyMap.keys();

            while (enumeration.hasMoreElements()) {
                String text4 = (String) enumeration.nextElement();
                if (!nameExclusionSet.isPackageExcluded(text4) && changeLogMapping1.hasPackageMapping(text4) && changeLogMapping1.hasNewPackageName(text4)) {
                    String newPackageName2 = changeLogMapping1.getNewPackageName(text4);
                    Map map2 = twoKeyMap.getInnerMap(text4);
                    if (map2 != null) {
                        Iterator iterator1 = map2.entrySet().iterator();

                        while (iterator1.hasNext()) {
                            Entry entry1 = (Entry) iterator1.next();
                            String text5 = (String) entry1.getKey();
                            String text6 = (String) entry1.getValue();
                            String text7 = newPackageName2 + text5;
                            String text8 = ((java.lang.String) (hashMap.put(text7, text6)));
                            if (text8 != null) {
                                hashMap.put(text7, text8);
                                changeLogMapping1.reportFatalError(
                                        "Package \""
                                                + ZKMUtils.slashesToDots(text4)
                                                + "\" is mapped to \""
                                                + ZKMUtils.slashesToDots(newPackageName2)
                                                + "\" but this would result in \""
                                                + text8
                                                + "\" clashing with \""
                                                + text6
                                                + "\""
                                );
                            }
                        }
                    }
                }
            }
        }
    }

    public Map buildCollapseMappings(ListMultimap listMultimap, NameExclusionSet nameExclusionSet,
            ChangeLogMapping changeLogMapping1, String text, TwoKeyMap twoKeyMap,
            ScriptEnvironment scriptEnvironment1) throws ZKMException, IOException {
        HashMap hashMap = this.buildCollapseTargetMap(nameExclusionSet, changeLogMapping1, text);
        HashMap hashMap1 = ZKMUtils.createHashMap(ZKMUtils.getPrimeCapacity(hashMap.size()));
        ListMultimap listMultimap1 = new ListMultimap();
        Iterator iterator = hashMap.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry entry = (Entry) iterator.next();
            listMultimap1.addValue(entry.getValue(), entry.getKey());
        }

        Enumeration enumeration = listMultimap1.keys();

        while (enumeration.hasMoreElements()) {
            String text2 = (String) enumeration.nextElement();
            Set set1 = null;
            if (changeLogMapping1 != null) {
                set1 = changeLogMapping1.getPackagesMappedTo(text2);
            }

            if (set1 == null) {
                set1 = ZKMUtils.createHashSet();
            }

            set1.add(text2);
            ObservableHolder observableHolder = new ObservableHolder();
            HashMap hashMap2 = ZKMUtils.createHashMap();
            HashMap hashMap3 = ZKMUtils.createHashMap();
            Iterator iterator1 = set1.iterator();

            while (iterator1.hasNext()) {
                String text3 = (String) iterator1.next();
                List list1 = listMultimap.getValues(text3);
                if (list1 != null && list1.size() > 0) {
                    boolean flag = this.checkSimpleNameClashes(hashMap2, list1, nameExclusionSet, changeLogMapping1, observableHolder);
                    if (flag) {
                        changeLogMapping1.reportFatalError("Package mapping conflicts with class name exclusions : " + (String) observableHolder.getValue());
                    }
                }

                Map map1 = twoKeyMap.getInnerMap(text3);
                if (map1 != null && map1.size() > 0) {
                    boolean flag2 = this.checkNonClassFileClashes(hashMap3, map1, observableHolder);
                    if (flag2) {
                        changeLogMapping1.reportFatalError("Package mapping conflict : " + (String) observableHolder.getValue());
                    }
                }
            }

            List list2 = listMultimap1.getValues(text2);
            Collections.sort(list2);
            if (list2.size() > 0) {
                for (int i = 0; i < list2.size(); i++) {
                    String text4 = (String) list2.get(i);
                    List list3 = listMultimap.getValues(text4);
                    NamedFlag namedFlag;
                    if (list3 != null) {
                        boolean flag3 = this.checkSimpleNameClashes(hashMap2, list3, nameExclusionSet, changeLogMapping1, observableHolder);
                        if (flag3) {
                            namedFlag = new NamedFlag(text2, true);
                            hashMap1.put(text4, namedFlag);
                            scriptEnvironment1.logWarning(
                                    "Cannot collapse package '"
                                            + ZKMUtils.slashesToDots(text4)
                                            + "' into '"
                                            + ZKMUtils.slashesToDots(text2)
                                            + "' because : \""
                                            + (String) observableHolder.getValue()
                                            + "\""
                            );
                        } else {
                            namedFlag = new NamedFlag(text2);
                            hashMap1.put(text4, namedFlag);
                        }
                    } else {
                        namedFlag = new NamedFlag(text2);
                        hashMap1.put(text4, namedFlag);
                    }

                    Map map2 = twoKeyMap.getInnerMap(text4);
                    if (map2 != null && map2.size() > 0) {
                        boolean flag4 = this.checkNonClassFileClashes(hashMap3, map2, observableHolder);
                        if (flag4) {
                            if (!namedFlag.isBlocked()) {
                                namedFlag.setBlocked();
                            }

                            scriptEnvironment1.logWarning(
                                    "Cannot collapse package '"
                                            + ZKMUtils.slashesToDots(text4)
                                            + "' into '"
                                            + ZKMUtils.slashesToDots(text2)
                                            + "' because : \""
                                            + (String) observableHolder.getValue()
                                            + "\""
                            );
                        }
                    }
                }
            } else {
                hashMap1.put(list2.get(0), new NamedFlag(text2));
            }
        }

        return hashMap1;
    }

    @Override
    public void indexInto(Object context) {}

    public Map getNodesByPath() {
        HashMap hashMap = ZKMUtils.createHashMap();
        this.indexAllNodes(hashMap);
        return hashMap;
    }

    @Override
    public String getPackagePath() {
        return "";
    }

    public void reportUnknownChangeLogPackages(ChangeLogMapping changeLogMapping1, Set set1) throws IOException {
        if (changeLogMapping1 != null) {
            ListIterator listIterator = new ArrayList(set1).listIterator();

            while (listIterator.hasNext()) {
                String text = (String) listIterator.next();
                String[] strings = getParentPackagePaths(text);

                for (int i = 0; i < strings.length; i++) {
                    set1.add(strings[i]);
                }
            }

            Map map1 = this.getNodesByPath();
            ArrayList arrayList = changeLogMapping1.getSortedPackageNames();

            for (int i = 0; i < arrayList.size(); i++) {
                String text2 = (String) arrayList.get(i);
                if (!map1.containsKey(text2) && !set1.contains(text2)) {
                    changeLogMapping1.removePackageMapping(text2);
                }
            }
        }
    }

    public void markArchiveOnlyPackages(ClassFileBase[] classFileBases) {
        Map map1 = this.getNodesByPath();
        ListMultimap listMultimap = new ListMultimap(map1.size());

        for (ClassFileBase classFileBase : classFileBases) {
            PackageTreeNode packageTreeNode = (PackageTreeNode) map1.get(classFileBase.getPackagePath());
            if (packageTreeNode != null) {
                listMultimap.addValue(packageTreeNode, classFileBase);

                for (PackageTreeNodeBase packageTreeNodeBase = packageTreeNode.parent;
                     !packageTreeNodeBase.isRoot();
                     packageTreeNodeBase = ((PackageTreeNode) packageTreeNodeBase).parent
                ) {
                    listMultimap.addValue((PackageTreeNode) packageTreeNodeBase, classFileBase);
                }
            }
        }

        Iterator iterator = listMultimap.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry entry = (Entry) iterator.next();
            PackageTreeNode packageTreeNode1 = (PackageTreeNode) entry.getKey();
            boolean archiveOnly = true;
            Iterator iterator1 = ((List) entry.getValue()).iterator();

            while (iterator1.hasNext()) {
                ClassFileBase classFileBase1 = (ClassFileBase) iterator1.next();
                if (!classFileBase1.isFromArchive()) {
                    archiveOnly = false;
                    break;
                }
            }

            packageTreeNode1.setArchiveOnly(archiveOnly);
        }
    }

    public HashMap renamePackages(Enumeration enumeration, NameExclusionSet nameExclusionSet,
            ChangeLogMapping changeLogMapping1, boolean flag, Boolean boolean1, Boolean boolean2, String text,
            MixedCaseNamesMode mixedCaseNamesMode1, ClassPathResolver classPathResolver1, boolean flag2, String text2,
            Iterator iterator, List list1, ScriptEnvironment scriptEnvironment1) throws ZKMException, IOException {
        TwoKeyMap twoKeyMap = this.groupNonClassFilesByPackage(iterator);
        this.checkChangeLogPackageClashes(twoKeyMap, nameExclusionSet, changeLogMapping1);
        Map map1 = null;
        Map map2 = this.getNodesByPath();
        ListMultimap listMultimap = new ListMultimap();

        while (enumeration.hasMoreElements()) {
            ProgramClass programClass1 = (ProgramClass) enumeration.nextElement();
            String packagePath = programClass1.getPackagePath();
            listMultimap.addValue(packagePath, programClass1);
            if (programClass1.isPackageReferencedFromXml()) {
                PackageTreeNode packageTreeNode = (PackageTreeNode) map2.get(packagePath);
                if (packageTreeNode != null) {
                    packageTreeNode.getTopLevelAncestor().setRequireLowerCaseStart();
                }
            }
        }

        if (flag2) {
            map1 = this.buildCollapseMappings(listMultimap, nameExclusionSet, changeLogMapping1, text2, twoKeyMap, scriptEnvironment1);
        }

        PackageNameGenerator packageNameGenerator = new PackageNameGenerator(classPathResolver1, boolean1, boolean2, flag, text, mixedCaseNamesMode1, list1);
        HashMap hashMap = this.assignPackageNames(nameExclusionSet, changeLogMapping1, packageNameGenerator, listMultimap, flag2, map1, flag);
        if (changeLogMapping1 != null) {
            ArrayList arrayList = changeLogMapping1.getSortedPackageNames();

            for (int i = 0; i < arrayList.size(); i++) {
                String text3 = (String) arrayList.get(i);
                if (!hashMap.containsKey(text3)) {
                    String newPackageName = changeLogMapping1.getNewPackageName(text3);
                    if (newPackageName == null) {
                        newPackageName = text3;
                    }

                    hashMap.put(text3, newPackageName);
                }
            }
        }

        return hashMap;
    }

    public void addClassPackage(String text) {
        this.addClassPackageWithFlags(text, (Map) null);
    }

    public boolean checkSimpleNameClashes(Map map1, List list1, NameExclusionSet nameExclusionSet,
            ChangeLogMapping changeLogMapping1, ObservableHolder observableHolder) throws ZKMException, IOException {
        boolean flag = false;
        ArrayList arrayList = new ArrayList();

        for (int i = 0; i < list1.size(); i++) {
            ProgramClass programClass1 = (ProgramClass) list1.get(i);
            String className = programClass1.getClassName();
            if (changeLogMapping1 != null && changeLogMapping1.hasClassMapping(className)) {
                String newClassName = changeLogMapping1.getNewClassName(className);
                if (newClassName == null) {
                    newClassName = className;
                }

                String text = ClassFileBase.stripPackage(newClassName);
                ProgramClass programClass3 = ((com.zelix.klassmaster.classfile.ProgramClass) (map1.put(text, programClass1)));
                if (programClass3 != null && programClass3 != programClass1) {
                    map1.put(text, programClass3);
                    observableHolder.setValue(
                            "Unqualified class names for classes '"
                                    + programClass3.getDottedClassName()
                                    + "' and '"
                                    + programClass1.getDottedClassName()
                                    + "' would clash (A)"
                    );
                    flag = true;
                    break;
                }

                arrayList.add(text);
            } else if (nameExclusionSet.isClassExcluded(programClass1) || programClass1.getSimpleName().equals("package-info")) {
                String simpleName = programClass1.getSimpleName();
                ProgramClass programClass2 = ((com.zelix.klassmaster.classfile.ProgramClass) (map1.put(programClass1.getSimpleName(), programClass1)));
                if (programClass2 != null && programClass2 != programClass1) {
                    map1.put(simpleName, programClass2);
                    observableHolder.setValue(
                            "Unqualified class names for classes '"
                                    + programClass2.getDottedClassName()
                                    + "' and '"
                                    + programClass1.getDottedClassName()
                                    + "' would clash (B)"
                    );
                    flag = true;
                    break;
                }

                arrayList.add(simpleName);
            }
        }

        if (flag) {
            for (int i = 0; i < arrayList.size(); i++) {
                map1.remove(arrayList.get(i));
            }
        }

        return flag;
    }

    public boolean hasNoChildren() {
        return super.children == null || super.children.size() == 0;
    }

    public void rebuildFromRenamedPackages(ListMultimap listMultimap) {
        Map map1 = this.getNodesByPath();
        super.children.clear();
        TreeMap treeMap = new TreeMap();
        Iterator iterator = listMultimap.keySet().iterator();

        while (iterator.hasNext()) {
            String text = (String) iterator.next();
            boolean flag = true;
            Iterator iterator1 = listMultimap.getValues(text).iterator();

            while (iterator1.hasNext()) {
                String text2 = (String) iterator1.next();
                if (!((PackageTreeNode) map1.get(text2)).isArchiveOnly()) {
                    flag = false;
                }
            }

            treeMap.put(text, flag);
        }

        iterator = treeMap.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry entry = (Entry) iterator.next();
            this.addClassPackageWithFlags((String) entry.getKey() + '/', treeMap);
        }
    }

    public HashMap buildRetainedPackageMap(ChangeLogMapping changeLogMapping1) throws IOException {
        HashMap hashMap = ZKMUtils.createHashMap();
        if (changeLogMapping1 != null) {
            ArrayList arrayList = changeLogMapping1.getSortedPackageNames();
            Iterator iterator = arrayList.iterator();

            while (iterator.hasNext()) {
                String text = (String) iterator.next();
                String newPackageName = changeLogMapping1.getNewPackageName(text);
                if (newPackageName == null) {
                    newPackageName = text;
                }

                hashMap.put(text, newPackageName);
            }
        }

        List list1 = this.getAllPackagePaths();
        Iterator iterator1 = list1.iterator();

        while (iterator1.hasNext()) {
            String text2 = (String) iterator1.next();
            if (!hashMap.containsKey(text2)) {
                hashMap.put(text2, text2);
            }
        }

        return hashMap;
    }

    @Override
    public boolean isRoot() {
        return true;
    }

    public List getAllPackagePaths() {
        ArrayList arrayList = new ArrayList();
        this.collectAllPaths(arrayList);
        return arrayList;
    }

    public TwoKeyMap groupNonClassFilesByPackage(Iterator iterator) {
        TwoKeyMap twoKeyMap = new TwoKeyMap();
        List list1 = this.getAllPackagePaths();
        Collections.sort(list1, Collections.reverseOrder());

        while (iterator.hasNext()) {
            String text = (String) iterator.next();
            text = text.replace(SystemEnvironmentConstants.PATH_SEPARATOR_CHAR, '/');
            boolean flag = false;

            for (int i = 0; i < list1.size(); i++) {
                String text2 = (String) list1.get(i);
                if (text.startsWith(text2) && text.length() > text2.length() && text.charAt(text2.length()) == '/') {
                    twoKeyMap.putValue(text2, text.substring(text2.length()), text);
                    flag = true;
                    break;
                }
            }

            if (!flag) {
                String text3;
                if (text.charAt(0) == '/') {
                    text3 = text;
                } else {
                    text3 = '/' + text;
                }

                twoKeyMap.putValue("", text3, text);
            }
        }

        return twoKeyMap;
    }

    public HashMap buildCollapseTargetMap(NameExclusionSet nameExclusionSet, ChangeLogMapping changeLogMapping1,
            String text) throws IOException {
        HashMap hashMap = ZKMUtils.createHashMap();
        Iterator iterator = super.children.iterator();

        while (iterator.hasNext()) {
            PackageTreeNode packageTreeNode = (PackageTreeNode) iterator.next();
            String packagePath = packageTreeNode.getPackagePath();
            String text2;
            if (changeLogMapping1 != null && changeLogMapping1.hasPackageMapping(packagePath)) {
                String newPackageName = changeLogMapping1.getNewPackageName(packagePath);
                if (newPackageName != null) {
                    text2 = newPackageName;
                } else {
                    text2 = packagePath;
                }
            } else if (nameExclusionSet.isPackageExcluded(packagePath)) {
                text2 = packagePath;
            } else {
                text2 = text;
            }

            hashMap.put(packagePath, text2);
            packageTreeNode.collectRetainedPackageNames(hashMap, nameExclusionSet, changeLogMapping1, text2);
        }

        return hashMap;
    }

    public boolean checkNonClassFileClashes(Map map1, Map map2,
            ObservableHolder observableHolder) throws ZKMException, IOException {
        boolean flag = false;
        ArrayList arrayList = new ArrayList();
        Iterator iterator = map2.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry entry = (Entry) iterator.next();
            String text = (String) entry.getKey();
            String text2 = (String) entry.getValue();
            String text3 = ((java.lang.String) (map1.put(text, text2)));
            if (text3 != null && !text3.equals(text2)) {
                flag = true;
                observableHolder.setValue("Non-class files '" + text3 + "' and '" + text2 + "' would clash");
                map1.put(text, text3);

                for (int i = 0; i < arrayList.size(); i++) {
                    map1.remove(arrayList.get(i));
                }
            } else {
                arrayList.add(text);
            }
        }

        return flag;
    }
}
