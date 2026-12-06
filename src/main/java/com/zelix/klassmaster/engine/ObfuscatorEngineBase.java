package com.zelix.klassmaster.engine;

import com.zelix.klassmaster.changelog.ChangeLogMapping;
import com.zelix.klassmaster.changelog.parser.*;
import com.zelix.klassmaster.classfile.ClassFileBase;
import com.zelix.klassmaster.classfile.FieldInfo;
import com.zelix.klassmaster.classfile.FieldSignature;
import com.zelix.klassmaster.classfile.ProgramClass;
import com.zelix.klassmaster.classfile.hierarchy.*;
import com.zelix.klassmaster.config.ChangeLogInputFile;
import com.zelix.klassmaster.exceptions.ClassFileLoadException;
import com.zelix.klassmaster.exceptions.ZKMClassNotFoundException;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.exceptions.ZKMProcessingException;
import com.zelix.klassmaster.license.LicenseCheckBase;
import com.zelix.klassmaster.log.MessageReporter;
import com.zelix.klassmaster.obfuscator.exclude.FixedClassesExclusionSet;
import com.zelix.klassmaster.obfuscator.exclude.NameExclusionSet;
import com.zelix.klassmaster.obfuscator.rename.RootPackageNode;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.util.*;

import java.io.File;
import java.io.IOException;
import java.io.Reader;
import java.util.*;
import java.util.Map.Entry;

public abstract class ObfuscatorEngineBase extends LicenseCheckBase {
    public final ClassRepository classRepository;
    public final RootPackageNode rootPackageNode;
    public final ClassHierarchy classHierarchy;
    public final ClasspathClassLoader classpathClassLoader;
    public final ClassResolver classResolver;
    public final boolean verbose;
    public final IntegerCache integerCache;
    public ProgramClass[] programClasses;

    public ObfuscatorEngineBase(ClassRepository classRepository1, ProgramClass[] programClass1,
            RootPackageNode rootPackageNode1) {
        this.classRepository = classRepository1;
        this.programClasses = programClass1;
        this.rootPackageNode = rootPackageNode1;
        this.classHierarchy = classRepository1.getClassHierarchy();
        this.classpathClassLoader = classRepository1.getClasspathLoader();
        this.classResolver = classRepository1.getClassResolver();
        this.verbose = classRepository1.isVerbose();
        this.integerCache = IntegerCache.getInstance();
    }

    public static boolean applyChangeLogClassNames(HashMap hashMap, HashMap hashMap1, HashMap hashMap2,
            ClasspathClassLoader classpathClassLoader1,
            ChangeLogMapping changeLogMapping1) throws ZKMException, IOException {
        boolean flag = false;
        if (changeLogMapping1 != null) {
            ArrayList arrayList = changeLogMapping1.getOldClassNames();
            ArrayList arrayList1 = new ArrayList();

            for (int i = 0; i < arrayList.size(); i++) {
                String text = (String) arrayList.get(i);
                if (!hashMap.containsKey(text)) {
                    String newClassName = changeLogMapping1.getNewClassName(text);
                    if (newClassName == null) {
                        newClassName = text;
                    }

                    if (!text.equals(newClassName)) {
                        flag = true;
                    }

                    hashMap.put(text, newClassName);
                    hashMap1.put(newClassName, text);
                    String sourceName = changeLogMapping1.getSourceName(text);
                    if (sourceName != null) {
                        hashMap2.put(newClassName, sourceName);
                    }

                    ClasspathClassFile classpathClassFile = (ClasspathClassFile) ClassHierarchyNode.findNode(text).getClassFile();
                    if (!text.equals(newClassName)) {
                        classpathClassLoader1.removeCachedClass(text);
                        Triple triple = new Triple(text, newClassName, classpathClassFile);
                        arrayList1.add(triple);
                    }
                }
            }

            Iterator iterator = arrayList1.iterator();

            while (iterator.hasNext()) {
                Triple triple1 = (Triple) iterator.next();
                ((ClasspathClassFile) triple1.getThird()).renameClass((String) triple1.getSecond(), (HashMap) null);
                classpathClassLoader1.putCachedClass((String) triple1.getSecond(), (ClasspathClassFile) triple1.getThird());
            }
        }

        return flag;
    }

    public static ListMultimap invertToMultimap(HashMap hashMap) {
        ListMultimap listMultimap = new ListMultimap();
        Iterator iterator = hashMap.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry entry = (Entry) iterator.next();
            listMultimap.addValue(entry.getValue(), entry.getKey());
        }

        return listMultimap;
    }

    public void removeGenericSignatures(int value) {
        for (ProgramClass programClass1 : this.programClasses) {
            programClass1.removeGenericSignatures(value);
            if (programClass1.hasVersionedVariants()) {
                Iterator iterator = programClass1.getVersionedVariants().iterator();

                while (iterator.hasNext()) {
                    ((ProgramClass) ((ClassFileBase) iterator.next())).removeGenericSignatures(value);
                }
            }
        }
    }

    public void removeInnerClassInfo(int value, HashMap hashMap, FixedClassesExclusionSet fixedClassesExclusionSet1,
            ScriptEnvironment scriptEnvironment1) throws IOException {
        if (value != 0) {
            if (fixedClassesExclusionSet1 == null && value == 1) {
                for (ProgramClass programClass3 : this.programClasses) {
                    programClass3.removeInnerClassAttributes();
                    if (programClass3.hasVersionedVariants()) {
                        Iterator iterator2 = programClass3.getVersionedVariants().iterator();

                        while (iterator2.hasNext()) {
                            ClassFileBase classFileBase1 = (ClassFileBase) iterator2.next();
                            ((ProgramClass) classFileBase1).removeInnerClassAttributes();
                        }
                    }
                }

                ClassHierarchyNode.clearAllEnclosingLinks();
                this.classHierarchy.clearInnerClassesHolders();
            } else {
                HashSet hashSet = ZKMUtils.createHashSet();
                Enumeration enumeration = this.classHierarchy.enumerateInnerClassesHolders();

                while (enumeration.hasMoreElements()) {
                    ClassHierarchyNode classHierarchyNode = (ClassHierarchyNode) enumeration.nextElement();
                    ProgramClass programClass1 = classHierarchyNode.getProgramClass();
                    String className = classHierarchyNode.getClassName();
                    if (programClass1 != null && classHierarchyNode.hasEnclosingNode()) {
                        if (value == 1) {
                            hashSet.add(programClass1);
                        } else if (value == 2
                                && hashMap.containsKey(className)
                                && !ClassFileBase.stripPackage((String) hashMap.get(className)).equals(ClassFileBase.stripPackage(className))) {
                            hashSet.add(programClass1);
                        }

                        if (fixedClassesExclusionSet1 != null && fixedClassesExclusionSet1.isMatchedClass(programClass1) && hashSet.contains(programClass1)) {
                            hashSet.remove(programClass1);
                            String text = ZKMUtils.slashesToDots((String) ZKMUtils.mapOrSelf(className, hashMap));
                            scriptEnvironment1.logWarning("Inner class information will not be removed from class '" + text + "' because it is a fixed class.");
                        }
                    }
                }

                Iterator iterator = new ArrayList(hashSet).iterator();

                while (iterator.hasNext()) {
                    ProgramClass programClass2 = (ProgramClass) iterator.next();
                    if (programClass2.hasVersionedVariants()) {
                        Iterator iterator1 = programClass2.getVersionedVariants().iterator();

                        while (iterator1.hasNext()) {
                            ClassFileBase classFileBase = (ClassFileBase) iterator1.next();
                            hashSet.add((ProgramClass) classFileBase);
                        }
                    }
                }

                for (ProgramClass programClass4 : this.programClasses) {
                    programClass4.removeInnerClassEntries(hashSet);
                    if (programClass4.hasVersionedVariants()) {
                        Iterator iterator3 = programClass4.getVersionedVariants().iterator();

                        while (iterator3.hasNext()) {
                            ((ProgramClass) ((ClassFileBase) iterator3.next())).removeInnerClassEntries(hashSet);
                        }
                    }
                }

                ClassHierarchyNode.unlinkRemovedClasses(hashSet);
                this.classHierarchy.removeHoldersWithoutInnerClasses();
            }
        }
    }

    public ChangeLogMapping parseChangeLog(String text, Reader reader1, MessageReporter messageReporter1,
            ScriptEnvironment scriptEnvironment1, Boolean boolean1) throws ZKMException, IOException {
        ChangeLogSimpleNode changeLogSimpleNode = null;

        ChangeLogMapping changeLogMapping1;
        try {
            changeLogMapping1 = new ChangeLogMapping(text, scriptEnvironment1, boolean1);
            ChangeLogParser changeLogParser = ChangeLogParser.instance;
            if (changeLogParser == null) {
                new ChangeLogParser(reader1);
            } else {
                ChangeLogParser.ReInit(reader1);
            }

            changeLogSimpleNode = ChangeLogParser.Input();
            ChangeLogMapping changeLogMapping2 = changeLogMapping1;
            changeLogSimpleNode.interpret((ChangeLogNode) null, 30872, 34067, 41973, changeLogMapping2);
            if (changeLogSimpleNode.jjtGetNumChildren() == 0) {
                messageReporter1.reportError("INPUT CHANGE LOG ERROR:", "\"" + text + "\" appears to contain no change data");
                changeLogMapping1 = null;
            } else {
                changeLogMapping1.checkClassPackageNameClashes();
                changeLogMapping1.derivePackageMappingsFromClasses();
                changeLogMapping1.checkMemberTypeConsistency();
                changeLogMapping1.markParsingComplete();
            }
        } catch (ChangeLogTokenMgrError changeLogTokenMgrError) {
            String text2 = ChangeLogMapping.describeSourceFile(text, scriptEnvironment1);
            messageReporter1.reportErrorWithDetail(
                    "INPUT CHANGE LOG ERROR:", "Lexical error while reading \"" + text + "\"" + text2, changeLogTokenMgrError.getMessage()
            );
            changeLogMapping1 = null;
        } catch (ChangeLogParseException changeLogParseException) {
            String text3 = ChangeLogMapping.describeSourceFile(text, scriptEnvironment1);
            messageReporter1.reportErrorWithDetail(
                    "INPUT CHANGE LOG ERROR:", "Parse error while reading \"" + text + "\"" + text3, changeLogParseException.getMessage()
            );
            changeLogMapping1 = null;
        } finally {
            if (changeLogSimpleNode != null) {
                changeLogSimpleNode.dump();
            }

            if (reader1 != null) {
                try {
                    reader1.close();
                } catch (IOException iOException) {}
            }
        }

        return changeLogMapping1;
    }

    public boolean initClassNameMaps(HashMap hashMap, HashMap hashMap1, HashMap hashMap2,
            ChangeLogMapping changeLogMapping1) throws ZKMException, IOException {
        int index = 0;
        int index2 = 0;

        for (ProgramClass[] programClass1 = this.programClasses; index2 < programClass1.length; programClass1 = this.programClasses) {
            String className = this.programClasses[index].getClassName();
            hashMap.put(className, className);
            hashMap1.put(className, className);
            index2 = ++index;
        }

        return applyChangeLogClassNames(hashMap, hashMap1, hashMap2, this.classpathClassLoader, changeLogMapping1);
    }

    public void excludeOuterClassesOfInners(int value, NameExclusionSet nameExclusionSet,
            ChangeLogMapping changeLogMapping1) throws ZKMException, IOException {
        Enumeration enumeration = this.classHierarchy.enumerateInnerClassesHolders();
        UniqueWorkQueue uniqueWorkQueue = new UniqueWorkQueue();
        uniqueWorkQueue.enqueueAllElements(enumeration);

        while (!uniqueWorkQueue.isEmpty()) {
            ClassHierarchyNode classHierarchyNode = (ClassHierarchyNode) uniqueWorkQueue.dequeue();
            if (classHierarchyNode.hasEnclosingNode()
                    && !this.isClassNameExcluded(classHierarchyNode.getClassFile(), nameExclusionSet, changeLogMapping1)
                    && value != 1) {
                ClassHierarchyNode classHierarchyNode1 = classHierarchyNode.getEnclosingNode();
                if (classHierarchyNode1 != null
                        && classHierarchyNode1.isProgramClass()
                        && !nameExclusionSet.isClassExcluded(classHierarchyNode1.getProgramClass())
                        && (changeLogMapping1 == null || !changeLogMapping1.hasClassMapping(classHierarchyNode1.getClassName()))) {
                    String text = "Inner class format retained and inner class '"
                            + ZKMUtils.slashesToDots(classHierarchyNode.getClassName())
                            + "' is excluded. (1)";
                    nameExclusionSet.excludeClassInternal(classHierarchyNode1.getProgramClass(), text, true);
                    uniqueWorkQueue.enqueue(classHierarchyNode1);
                }

                ClassHierarchyNode classHierarchyNode2 = classHierarchyNode.getOuterClassNode();
                if (classHierarchyNode2 != null
                        && classHierarchyNode2.isProgramClass()
                        && classHierarchyNode2 != classHierarchyNode1
                        && !nameExclusionSet.isClassExcluded(classHierarchyNode2.getProgramClass())
                        && (changeLogMapping1 == null || !changeLogMapping1.hasClassMapping(classHierarchyNode2.getClassName()))) {
                    String text2 = "Inner class format retained and inner class '"
                            + ZKMUtils.slashesToDots(classHierarchyNode.getClassName())
                            + "' is excluded. (2)";
                    nameExclusionSet.excludeClassInternal(classHierarchyNode2.getProgramClass(), text2, true);
                    uniqueWorkQueue.enqueue(classHierarchyNode2);
                }
            }
        }
    }

    public final ChangeLogMapping loadChangeLogs(ChangeLogInputFile[] changeLogInputFiles,
            MessageReporter messageReporter1, ScriptEnvironment scriptEnvironment1, boolean flag,
            boolean flag2) throws ZKMException, IOException {
        ChangeLogMapping changeLogMapping1 = null;
        int seriousErrorCount = scriptEnvironment1.getSeriousErrorCount();
        boolean flag3 = false;

        for (int i = 0; i < changeLogInputFiles.length && seriousErrorCount == scriptEnvironment1.getSeriousErrorCount(); i++) {
            ChangeLogInputFile changeLogInputFile = changeLogInputFiles[i];
            String fileName = changeLogInputFile.getFileName();
            File file1 = new File(fileName);
            boolean aggressiveMethodOverloading = ChangeLogMapping.isAggressiveMethodOverloading(file1);
            ObfuscatorEngineBase obfuscatorEngineBase1;
            String text;
            Reader reader1;
            if (aggressiveMethodOverloading != flag2) {
                String text2 = "Aggressive method overloading "
                        + (flag2 ? "is" : "is not")
                        + " set but change log '"
                        + file1.getAbsolutePath()
                        + "' was created "
                        + (aggressiveMethodOverloading ? "with" : "without")
                        + " aggressive method overloading. This can result in name clashes.";
                scriptEnvironment1.logWarning(text2);
                obfuscatorEngineBase1 = this;
                text = fileName;
                reader1 = changeLogInputFile.getReader();
            } else {
                obfuscatorEngineBase1 = this;
                text = fileName;
                reader1 = changeLogInputFile.getReader();
            }

            ChangeLogMapping changeLogMapping2 = obfuscatorEngineBase1.parseChangeLog(text, reader1, messageReporter1, scriptEnvironment1, flag);
            if (changeLogMapping1 == null) {
                changeLogMapping1 = changeLogMapping2;
            } else {
                changeLogMapping1.mergeWith(changeLogMapping2);
                flag3 = true;
            }
        }

        if (flag3) {
            changeLogMapping1.checkClassPackageNameClashes();
        }

        return changeLogMapping1;
    }

    public void registerChangeLogPackages(ChangeLogMapping changeLogMapping1,
            boolean flag) throws ZKMException, IOException {
        if (changeLogMapping1 != null) {
            HashSet hashSet = ZKMUtils.createHashSet();
            ArrayList arrayList = changeLogMapping1.getOldClassNames();

            for (int i = 0; i < arrayList.size(); i++) {
                String text = (String) arrayList.get(i);
                if (!ClassHierarchyNode.isProgramClassName(text)) {
                    try {
                        if (!flag && this.classpathClassLoader.findClassFile(text) != null) {
                            String packagePath = ClassFileBase.getPackagePath(text);
                            if (packagePath.length() > 0) {
                                hashSet.add(packagePath);
                            }
                        } else {
                            changeLogMapping1.removeClassMapping(text);
                        }
                    } catch (ClassFileLoadException classFileLoadException) {
                        throw new ZKMProcessingException(classFileLoadException.getMessage());
                    }
                } else {
                    String packagePath2 = ClassFileBase.getPackagePath(text);
                    if (packagePath2.length() > 0) {
                        hashSet.add(packagePath2);
                    }
                }
            }

            this.rootPackageNode.reportUnknownChangeLogPackages(changeLogMapping1, hashSet);
        }
    }

    public boolean initFieldNameMaps(TwoKeyMap twoKeyMap, TwoKeyMap twoKeyMap1,
            ChangeLogMapping changeLogMapping1) throws ZKMException, IOException {
        int index = 0;
        int bc = 0;

        for (ProgramClass[] programClass1 = this.programClasses; bc < programClass1.length; programClass1 = this.programClasses) {
            String className = this.programClasses[index].getClassName();
            ArrayEnumeration arrayEnumeration = this.programClasses[index].enumerateFields();

            while (arrayEnumeration.hasMoreElements()) {
                FieldInfo fieldInfo = (FieldInfo) arrayEnumeration.nextElement();
                FieldSignature fieldSignature = fieldInfo.getSignature();
                twoKeyMap.putValue(className, fieldSignature, fieldSignature);
                twoKeyMap1.putValue(className, fieldSignature, fieldSignature);
            }

            bc = ++index;
        }

        boolean flag = false;
        if (changeLogMapping1 != null) {
            Enumeration enumeration = changeLogMapping1.getFieldMappedClassNames();

            while (enumeration.hasMoreElements()) {
                String text = (String) enumeration.nextElement();
                if (!twoKeyMap.containsKey(text)) {
                    ArrayList arrayList = changeLogMapping1.getFieldMappingPairs(text);

                    for (int i = 0; i < arrayList.size(); i++) {
                        ObjectPair objectPair = (ObjectPair) arrayList.get(i);
                        FieldSignature fieldSignature1 = (FieldSignature) objectPair.getFirst();
                        FieldSignature fieldSignature2 = (FieldSignature) objectPair.getSecond();
                        twoKeyMap.putValue(text, fieldSignature1, fieldSignature2);
                        twoKeyMap1.putValue(text, fieldSignature2, fieldSignature1);
                        if (!flag && !fieldSignature1.getName().equals(fieldSignature2.getName())) {
                            flag = true;
                        }
                    }

                    ClasspathClassFile classpathClassFile = (ClasspathClassFile) ClassHierarchyNode.findClassFile(text);
                    classpathClassFile.applyFieldNameMapping(twoKeyMap);
                }
            }
        }

        return flag;
    }

    public boolean isClassNameExcluded(ClassFileBase classFileBase, NameExclusionSet nameExclusionSet,
            ChangeLogMapping changeLogMapping1) throws IOException {
        String className = classFileBase.getClassName();
        if (changeLogMapping1 != null && changeLogMapping1.hasClassMapping(className)) {
            return changeLogMapping1.isSimpleNameChanged(className);
        }
        return classFileBase.isProgramClass() ? nameExclusionSet.isClassIncluded((ProgramClass) classFileBase) : false;
    }

    public ClassFileBase[] addChangeLogClasspathClasses(ChangeLogMapping changeLogMapping1) throws ZKMException, IOException {
        ArrayList arrayList = changeLogMapping1.getOldClassNames();
        ArrayList arrayList1 = new ArrayList();

        for (int i = 0; i < arrayList.size(); i++) {
            String text = (String) arrayList.get(i);
            ClassFileBase classFileBase = this.classResolver.getClassFile(text, "looking for input change log classes");
            if (!classFileBase.isProgramClass()) {
                if (this.verbose) {
                    changeLogMapping1.logMessage(
                            "Class '"
                                    + classFileBase.getDottedClassName()
                                    + "' no longer appears in the opened classes but its name mappings will be honored since the class was found in the classpath at '"
                                    + classFileBase.getLocationName()
                                    + "'."
                    );
                }

                arrayList1.add((ClasspathClassFile) classFileBase);
            }
        }

        ClassFileBase[] classFileBases = new ClassFileBase[this.programClasses.length + arrayList1.size()];
        arrayList1.toArray(classFileBases);
        System.arraycopy(this.programClasses, 0, classFileBases, arrayList1.size(), this.programClasses.length);
        this.classHierarchy.build(classFileBases);
        return classFileBases;
    }

    public void validateClassHierarchy(MessageReporter messageReporter1) throws ZKMException, IOException {
        try {
            ObservableHolder observableHolder = new ObservableHolder();
            if (!this.classHierarchy.validateLoadedHierarchies(observableHolder, this.classResolver)) {
                messageReporter1.reportErrorWithDetail("SERIOUS ERROR:", "Gap in inheritance or implementation hierarchy.", (String) observableHolder.getValue());
            }
        } catch (ZKMClassNotFoundException zkmClassNotFoundException) {
            messageReporter1.reportProblem(
                    "WARNING:",
                    "'"
                            + zkmClassNotFoundException.getClassName()
                            + "' not found. Class validation incomplete because classpath is incomplete or it has not been set BEFORE opening classes. You should correct the classpath and reopen classes."
            );
        } catch (ClassFileLoadException classFileLoadException) {
            messageReporter1.reportFatalError("FATAL ERROR:", classFileLoadException.getMessage());
        }
    }
}
