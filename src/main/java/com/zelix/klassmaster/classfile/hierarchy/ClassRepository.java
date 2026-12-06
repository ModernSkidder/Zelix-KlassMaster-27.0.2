package com.zelix.klassmaster.classfile.hierarchy;

import com.zelix.klassmaster.KlassMaster;
import com.zelix.klassmaster.archive.*;
import com.zelix.klassmaster.classfile.*;
import com.zelix.klassmaster.classfile.attribute.UnknownAttribute;
import com.zelix.klassmaster.classfile.constpool.ConstantPoolEntry;
import com.zelix.klassmaster.classfile.constpool.ResolvedClassConstant;
import com.zelix.klassmaster.classfile.constpool.ResolvedStringConstant;
import com.zelix.klassmaster.classfile.insn.MethodBytecode;
import com.zelix.klassmaster.classfile.insn.StringConstantNameRef;
import com.zelix.klassmaster.classfile.insn.TrackedValue;
import com.zelix.klassmaster.config.*;
import com.zelix.klassmaster.engine.ObfuscationEngine;
import com.zelix.klassmaster.exceptions.*;
import com.zelix.klassmaster.log.MessageReporter;
import com.zelix.klassmaster.obfuscator.exclude.ExistingSerializedClassesHandler;
import com.zelix.klassmaster.obfuscator.exclude.FixedClassesExclusionSet;
import com.zelix.klassmaster.obfuscator.reflection.ReflectionCallSite;
import com.zelix.klassmaster.obfuscator.rename.CumulativeNameMapping;
import com.zelix.klassmaster.obfuscator.rename.RenamedClassLookup;
import com.zelix.klassmaster.obfuscator.rename.RootPackageNode;
import com.zelix.klassmaster.obfuscator.trim.ClassMemberSets;
import com.zelix.klassmaster.obfuscator.trim.RemoveMethodCallsHandler;
import com.zelix.klassmaster.obfuscator.trim.TrimProcessor;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.parser.ast.ASTComplexAnnotationSpecifier;
import com.zelix.klassmaster.ui.OperationStatusCallback;
import com.zelix.klassmaster.util.*;
import com.zelix.klassmaster.xml.ResourceFileAnalyzer;
import com.zelix.klassmaster.xml.ResourceFileIndex;
import com.zelix.klassmaster.xml.ResourcePathTranslator;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.*;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.zip.ZipEntry;

public class ClassRepository extends ChangeObservable implements NodeVisitor, ClassMemberLookup, RenamedClassLookup {
    public static final Boolean CACHED_TRUE = Boolean.TRUE;
    public static final Boolean CACHED_FALSE = Boolean.FALSE;
    public static Integer cldc10ArchiveMarker = 1;
    public static Integer cldcArchiveMarker = 2;
    public static IntegerCache integerCache = IntegerCache.getInstance();
    public final CumulativeNameMapping cumulativeNameMapping = new CumulativeNameMapping();
    public final Set methodHandleTargets = HiddenOptionFlags.USE_PARALLEL ? Collections.newSetFromMap(new ConcurrentHashMap()) : ZKMUtils.createHashSet();
    public final Set bootstrapMethodHandleTargets = HiddenOptionFlags.USE_PARALLEL
            ? Collections.newSetFromMap(new ConcurrentHashMap())
            : ZKMUtils.createHashSet();
    public final Set classDigests = new LinkedHashSet();
    public final ClasspathClassLoader classpathLoader;
    public final ClassResolver classResolver;
    public final KlassMaster application;
    public final ClasspathClassLoader selfClassLoader;
    private final TwoKeyMap superclassCache = HiddenOptionFlags.USE_PARALLEL ? new TwoKeyMap(true) : new TwoKeyMap();
    private final TwoKeyMap interfaceCache = HiddenOptionFlags.USE_PARALLEL ? new TwoKeyMap(true) : new TwoKeyMap();
    private final SetMultiMap annotationCache = new SetMultiMap(HiddenOptionFlags.USE_PARALLEL);
    public boolean fieldNamesObfuscated;
    public boolean methodNamesObfuscated;
    public List newMethodNames;
    public ThreeKeyConcurrentMap fieldsByName;
    public RootPackageNode rootPackageNode;
    public TwoKeyMap filteredOutFiles;
    public boolean hasClassesOutsideArchives;
    public TwoKeyMap skippedPropertiesFiles;
    public SetValuedMap autoReflectionHandledClasses;
    public Map manifestEntryMethods;
    public boolean classpathChanged;
    public ProgramClass[] programClasses;
    public InputFileLocation[] propertiesFileLocations;
    public Map resourceReferencedClasses;
    public Map moduleNameByArchive;
    public TwoKeyMap skippedXmlFiles;
    public List newFieldNames;
    public HashMap xmlSaveFiles;
    public boolean integerConstantsEncrypted;
    public TwoKeyMap xmlReferencedMethods;
    public InputFileLocation[] yamlFileLocations;
    public ThreeKeyConcurrentMap fieldsByClassNameDesc;
    public boolean classNamesChanged;
    public String openErrorMessage;
    public Set skippedArchives;
    public ListMultimap classesByArchive;
    public ClassHierarchy classHierarchy;
    public boolean parametersObfuscated;
    public InputFileLocation[] xmlFileLocations;
    public HashMap propertiesSaveFiles;
    public Map resourceReferencedMethods;
    public ModuleInfoClass[] moduleInfoClasses;
    public SetValuedMap parameterChangedClasses;
    public boolean longConstantsEncrypted;
    public HashMap archiveSaveFiles;
    public SetMultiMap preRenameAnnotationCache;
    public TwoKeyMap skippedYamlFiles;
    public SetValuedMap referenceObfuscatedClasses;
    public HashMap jadSaveFiles;
    public TwoKeyMap preRenameInterfaceCache;
    public SourceArchive[] sourceArchives;
    public HashMap yamlSaveFiles;
    public TwoKeyMap skippedClassFiles;
    public ListMultimap archivesByModuleName;
    public TwoKeyMap fieldsBySignature;
    public TwoKeyMap preRenameSuperclassCache;
    public Map resourceReferencedFields;
    public Map originalToCurrentName = ZKMUtils.createHashMap();
    public Map currentToOriginalName = ZKMUtils.createHashMap();
    public TwoKeyMap fieldSignatureChanges = new TwoKeyMap();
    public TwoKeyMap methodSignatureChanges = new TwoKeyMap();
    public TwoKeyMap classNameStringRefs = new TwoKeyMap(101, 7);
    public ListMultimap resourceNameStringRefs = new ListMultimap();
    public TwoKeyMap packageNameStringRefs = new TwoKeyMap();
    public TwoKeyMap fieldNameStringRefs = new TwoKeyMap();
    public TwoKeyMap methodNameStringRefs = new TwoKeyMap();
    public HashSet classNameStringConstants = ZKMUtils.createHashSet();
    public ListMultimap reflectionTargetsByCaller = new ListMultimap();
    public ListMultimap reflectionCallSites = new ListMultimap();
    public ObservableHolder autoReflectionLookupClass = new ObservableHolder();
    public Map autoReflectionMap = ZKMUtils.createHashMap();
    public Map referenceObfuscationMap = ZKMUtils.createHashMap();
    public ObservableHolder referenceLookupClass = new ObservableHolder();
    public ObservableHolder methodKeyTriple = new ObservableHolder();
    public Map methodKeyMap = ZKMUtils.createHashMap();
    public HashSet resourceFileNames = ZKMUtils.createHashSet();
    public HashMap jadFileArchives = ZKMUtils.createHashMap(13);
    public ResourceFileIndex resourceFileIndex = new ResourceFileIndex();
    public Map objectMethods = ZKMUtils.createHashMap();
    public ObservableHolder statusHolder;
    public ZKMClasspath classpath;
    public boolean verbose;
    public boolean editionFlag;
    public boolean scriptModeFlag;
    private TwoKeyMap methodsByClass;
    private NestedMultiMap methodsByClassAndNameType;
    private NestedMultiMap methodDeclaringClasses;

    public ClassRepository(ObservableHolder observableHolder, ZKMClasspath zkmClasspath, boolean verbose,
            boolean editionFlag, boolean flag, boolean scriptModeFlag,
            KlassMaster klassMaster) throws ZKMException, IOException {
        this.statusHolder = observableHolder;
        this.classpath = zkmClasspath;
        this.classpathLoader = new ClasspathClassLoader(this.classpath, flag);
        this.classResolver = new ClassResolver(this.classpathLoader);
        this.classpath.addObserver(this);
        this.verbose = verbose;
        this.editionFlag = editionFlag;
        this.scriptModeFlag = scriptModeFlag;
        this.application = klassMaster;
        ZKMClasspath zkmClasspath1 = new ZKMClasspath(ChangeObservable.JAVA_CLASS_PATH);
        this.selfClassLoader = new ClasspathClassLoader(zkmClasspath1, flag);
        zkmClasspath1.locateRuntimeClasses(new ObservableHolder(), new ObservableHolder());
        TempFileManager.deleteStaleTempFiles();
    }

    public static ClassFileBase loadClassFile(ClasspathClassLoader classpathClassLoader1, String text,
            boolean flag) throws ZKMException, IOException {
        ClasspathClassFile classpathClassFile = null;
        if (!flag) {
            classpathClassFile = classpathClassLoader1.readUncachedClassFile(text);
        }

        if (classpathClassFile == null) {
            classpathClassFile = classpathClassLoader1.tryLoadClassFile(text, !flag);
        }

        return classpathClassFile;
    }

    public static void collectClassDigests(String text, int count, int value, Set set1,
            ClasspathClassLoader classpathClassLoader1, List list1, boolean flag) throws ZKMException, IOException {
        if (set1.size() == value || text == null) {
            int bc = 0;

            for (ClassFileBase classFileBase = loadClassFile(classpathClassLoader1, text.replace('.', '/'), flag); classFileBase != null && bc < count; bc++) {
                if (list1 != null) {
                    list1.add(classFileBase.getLocationName());
                }

                byte[] classDigest = classFileBase.getClassDigest();
                set1.add(ZKMUtils.toHexString(classDigest));
                String superclassName = classFileBase.getSuperclassName();
                classFileBase = loadClassFile(classpathClassLoader1, superclassName, flag);
            }
        }
    }

    public static boolean hasCompatibleSignature(AbstractMethodInfo abstractMethodInfo,
            AbstractMethodInfo abstractMethodInfo1,
            CommonSuperTypeResolver commonSuperTypeResolver1) throws ZKMException, IOException {
        List list1 = ConstantPoolEntry.getParameterTypes(abstractMethodInfo.getDescriptor());
        List list2 = ConstantPoolEntry.getParameterTypes(abstractMethodInfo1.getDescriptor());
        if (!abstractMethodInfo.getJvmName().equals(abstractMethodInfo1.getJvmName())) {
            return false;
        }

        if (list1.size() != list2.size()) {
            return false;
        }

        try {
            for (int i = 0; i < list1.size(); i++) {
                String text = (String) list1.get(i);
                String text2 = (String) list2.get(i);
                if (!commonSuperTypeResolver1.isDescriptorAssignable(text, text2)) {
                    return false;
                }
            }

            return commonSuperTypeResolver1.isDescriptorAssignable(abstractMethodInfo.getReturnDescriptor(), abstractMethodInfo1.getReturnDescriptor());
        } catch (ClassFileLoadException classFileLoadException) {
            return false;
        }
    }

    @Override
    public final boolean implementsInterface(String text, String text2) throws ZKMException, IOException {
        try {
            boolean flag = text2.indexOf(42) != -1;
            return this.implementsInterface(text, text2, flag);
        } catch (StackOverflowError stackOverflowError) {
            ClassFileBase classFileBase = this.classResolver.getClassFile(text, "reporting corrupt inheritance heirarchy");
            throw new CorruptHierarchyException(
                    stackOverflowError.getMessage() + " : Class " + classFileBase.getDisplayLocationName() + " has corrupt hierarchy (B)", stackOverflowError
            );
        }
    }

    @Override
    public final boolean implementsInterfaceByOriginalName(String text, String text2) throws ZKMException, IOException {
        try {
            boolean flag = text2.indexOf(42) != -1;
            return this.implementsInterfaceOriginal(text, text2, flag);
        } catch (StackOverflowError stackOverflowError) {
            ClassFileBase classFileBase = this.classResolver
                    .getClassFile((String) ZKMUtils.mapOrSelf(text2, this.originalToCurrentName), "reporting corrupt inheritance heirarchy");
            throw new CorruptHierarchyException(
                    stackOverflowError.getMessage() + " : Class " + classFileBase.getDisplayLocationName() + " has corrupt hierarchy (D)", stackOverflowError
            );
        }
    }

    public List getReflectedMethods(Object context) {
        ArrayList arrayList = new ArrayList();
        List list1 = this.reflectionTargetsByCaller.getValues(context);
        if (list1 != null) {
            Iterator iterator = list1.iterator();

            while (iterator.hasNext()) {
                ClassFileComponent classFileComponent = (ClassFileComponent) iterator.next();
                if (classFileComponent instanceof MethodInfo && ((MethodInfo) classFileComponent).isProgramMember()) {
                    arrayList.add((MethodInfo) classFileComponent);
                }
            }
        }

        return arrayList;
    }

    public SourceArchive[] getSourceArchives() {
        SourceArchive[] sourceArchives1 = new SourceArchive[this.sourceArchives.length];
        System.arraycopy(this.sourceArchives, 0, sourceArchives1, 0, this.sourceArchives.length);
        return sourceArchives1;
    }

    public final void indexMethods() {
        this.methodDeclaringClasses = new NestedMultiMap(Math.max(15, this.programClasses.length * 5), HiddenOptionFlags.USE_PARALLEL);
        this.methodsByClass = new TwoKeyMap(Math.max(15, this.programClasses.length), 5, HiddenOptionFlags.USE_PARALLEL);
        this.methodsByClassAndNameType = new NestedMultiMap(Math.max(15, this.programClasses.length), 5, 2, HiddenOptionFlags.USE_PARALLEL);
        int index = 0;
        int index2 = 0;

        for (ProgramClass[] programClass1 = this.programClasses; index2 < programClass1.length; programClass1 = this.programClasses) {
            this.programClasses[index].registerMethods(this);
            index2 = ++index;
        }
    }

    public Enumeration getOriginalInterfaceNames(String text,
            ObservableHolder observableHolder) throws ZKMException, IOException {
        ClassFileBase classFileBase;
        String[] strings;
        label27:
        {
            ClassHierarchyNode classHierarchyNode = ClassHierarchyNode.findNode((String) ZKMUtils.mapOrSelf(text, this.originalToCurrentName));
            ClasspathClassLoader classpathClassLoader1;
            if (classHierarchyNode != null) {
                if (!classHierarchyNode.hasNoClassFile()) {
                    classFileBase = classHierarchyNode.getClassFile();
                    strings = classHierarchyNode.getInterfaceNames();
                    break label27;
                }

                classpathClassLoader1 = this.classpathLoader;
            } else {
                classpathClassLoader1 = this.classpathLoader;
            }

            classFileBase = classpathClassLoader1.getClassFile(text);
            strings = classFileBase.getInterfaceNames();
        }

        int count = strings.length;

        for (int i = 0; i < count; i++) {
            String text2 = strings[i];
            String text3 = (String) ZKMUtils.mapOrSelf(text2, this.currentToOriginalName);
            TwoKeyMap twoKeyMap;
            if (!text2.equals(text3)) {
                strings[i] = text3;
                twoKeyMap = this.preRenameInterfaceCache;
            } else {
                twoKeyMap = this.preRenameInterfaceCache;
            }

            twoKeyMap.putValue(text3, text, CACHED_TRUE);
        }

        observableHolder.setValue(classFileBase);
        return new ArrayEnumeration(strings);
    }

    public Set getOriginalAnnotations(boolean flag, String text, String text2,
            Integer integer) throws ZKMException, IOException {
        try {
            if (this.preRenameAnnotationCache.containsKey(text2)) {
                return new LinkedHashSet(this.preRenameAnnotationCache.getValues(text2));
            }

            LinkedHashSet linkedHashSet = new LinkedHashSet(13);
            String text3 = "analyzing the annotations of class '" + ZKMUtils.slashesToDots(text2) + "'";
            this.collectOriginalAnnotations(flag, text, integer, linkedHashSet, false, text3);
            this.preRenameAnnotationCache.putValueSet(text2, linkedHashSet);
            return linkedHashSet;
        } catch (StackOverflowError stackOverflowError) {
            String text4 = "reporting corrupt inheritance hierarchy";
            ClassFileBase classFileBase = this.classResolver.getClassFile(text, text4);
            throw new CorruptHierarchyException(
                    stackOverflowError.getMessage() + " : Class " + classFileBase.getDisplayLocationName() + " has corrupt hierarchy (C)", stackOverflowError
            );
        }
    }

    public final ClassHierarchyNode getHierarchyNode(int value) {
        return this.classHierarchy.getNodeAt(value);
    }

    public Iterator iterateResourceFileNames() {
        return Collections.unmodifiableSet(this.resourceFileNames).iterator();
    }

    public Set collectAnnotations(boolean flag, String text, Integer integer, Set set1, boolean flag2,
            String text2) throws ZKMException, IOException {
        ClassFileBase classFileBase = this.classResolver.getVersionedClass(text, integer, text2);
        Enumeration enumeration = classFileBase.enumerateAnnotationTypes();

        while (enumeration.hasMoreElements()) {
            String text3 = (String) enumeration.nextElement();
            if (flag2) {
                if (this.classResolver.getClassFile(text3, text2).hasAnnotation("java/lang/annotation/Inherited")) {
                    set1.add(text3);
                }
            } else {
                set1.add(text3);
            }
        }

        if (flag) {
            String superclassName = classFileBase.getSuperclassName();
            if (superclassName != null) {
                this.collectAnnotations(flag, superclassName, integer, set1, true, text2);
            }
        }

        return set1;
    }

    @Override
    public final ClassResolver getClassResolver() {
        return this.classResolver;
    }

    public ProgramClass[] removeClass(Object context) throws ZKMException, IOException {
        int index = Arrays.binarySearch(this.programClasses, context);
        ProgramClass[] programClass2;
        if (index >= 0) {
            ProgramClass[] programClass1 = new ProgramClass[this.programClasses.length - 1];
            if (index > 0) {
                System.arraycopy(this.programClasses, 0, programClass1, 0, index);
            }

            if (index < this.programClasses.length - 1) {
                System.arraycopy(this.programClasses, index + 1, programClass1, index, programClass1.length - index);
                this.programClasses = programClass1;
            } else {
                this.programClasses = programClass1;
            }

            Arrays.sort(this.programClasses);
            ClassHierarchyNode.disposeAllNodes();
            this.classHierarchy.build(this.programClasses);
            this.rootPackageNode.buildFromClasses(this.programClasses);
            this.indexMethods();
            this.indexFields();
            programClass2 = this.programClasses;
        } else {
            programClass2 = this.programClasses;
        }

        return programClass2;
    }

    public void resolveMultiReleaseModules(List list1, Map map1, PairMultiMap pairMultiMap, PrintWriter printWriter,
            PrintWriter printWriter1) {
        PairMultiMap pairMultiMap1 = null;
        TwoKeyMap twoKeyMap = null;
        Iterator iterator = pairMultiMap.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry entry = (Entry) iterator.next();
            String text = (String) entry.getKey();
            List list2 = (List) entry.getValue();
            ModuleInfoClass moduleInfoClass = (ModuleInfoClass) map1.get(text);
            ProgramClass programClass1 = (ProgramClass) ((ObjectPair) list2.get(0)).getFirst();
            if (moduleInfoClass == null) {
                if (twoKeyMap == null) {
                    twoKeyMap = new TwoKeyMap();
                }

                Iterator iterator4 = list2.iterator();

                while (iterator4.hasNext()) {
                    ObjectPair objectPair2 = (ObjectPair) iterator4.next();
                    ModuleInfoClass moduleInfoClass4 = (ModuleInfoClass) objectPair2.getFirst();
                    ModuleInfoClass moduleInfoClass5 = (ModuleInfoClass) twoKeyMap.putValue(
                            moduleInfoClass4.getModuleName(), objectPair2.getSecond(), moduleInfoClass4
                    );
                    if (moduleInfoClass5 != null) {
                        printWriter.println(
                                "ERROR: Modules '"
                                        + moduleInfoClass5.getDisplayLocationName()
                                        + "' and '"
                                        + moduleInfoClass4.getDisplayLocationName()
                                        + "' both have the same multi-release version '"
                                        + objectPair2.getSecond()
                                        + "'. Class '"
                                        + moduleInfoClass5.getDisplayLocationName()
                                        + "'. The muti-release version will be ignored. (D)"
                        );
                    }
                }
            } else {
                int inputLocationCount = moduleInfoClass.getInputLocationCount();
                if (inputLocationCount <= 1) {
                    InputFileLocation inputFileLocation = moduleInfoClass.getInputLocation();
                    if (!inputFileLocation.isArchiveEntry()) {
                        printWriter.println(
                                "ERROR: Module '"
                                        + moduleInfoClass.getDottedClassName()
                                        + "' has a multi-release version '"
                                        + programClass1.getDisplayLocationName()
                                        + "' but the base class is not in an archive : '"
                                        + moduleInfoClass.getDisplayLocationName()
                                        + "'. The muti-release version will be ignored. (F)"
                        );
                    } else {
                        SourceArchive sourceArchive2 = inputFileLocation.getSourceArchive();
                        Iterator iterator1 = list2.iterator();

                        while (iterator1.hasNext()) {
                            ObjectPair objectPair = (ObjectPair) iterator1.next();
                            ModuleInfoClass moduleInfoClass1 = (ModuleInfoClass) objectPair.getFirst();
                            if (moduleInfoClass1.getInputLocation().getSourceArchive().equals(sourceArchive2)) {
                                int value = (Integer) objectPair.getSecond();
                                moduleInfoClass.addVersionedVariant(moduleInfoClass1, value);
                                if (this.verbose) {
                                    if (pairMultiMap1 == null) {
                                        pairMultiMap1 = new PairMultiMap();
                                    }

                                    pairMultiMap1.addPair(moduleInfoClass, moduleInfoClass1, value);
                                }
                            } else {
                                printWriter.println(
                                        "ERROR: Module '"
                                                + moduleInfoClass.getDisplayLocationName()
                                                + "' has a multi-release version '"
                                                + moduleInfoClass1.getDisplayLocationName()
                                                + "' but they are not inside the same JAR file. The multi-release version will be ignored. (A)"
                                );
                            }
                        }
                    }
                } else {
                    ArrayList arrayList = new ArrayList(inputLocationCount);
                    Enumeration enumeration = moduleInfoClass.enumerateInputLocations();

                    while (enumeration.hasMoreElements()) {
                        arrayList.add(((InputFileLocation) enumeration.nextElement()).getQualifiedName());
                    }

                    printWriter.println(
                            "ERROR: Module '"
                                    + moduleInfoClass.getDottedClassName()
                                    + "' has a multi-release version '"
                                    + programClass1.getDisplayLocationName()
                                    + "' but it has been opened from more than one place : "
                                    + ZKMUtils.toQuotedListString(arrayList)
                                    + ". The muti-release version will be ignored. (E)"
                    );
                }
            }
        }

        if (twoKeyMap != null) {
            iterator = twoKeyMap.entrySet().iterator();

            while (iterator.hasNext()) {
                Entry entry1 = (Entry) iterator.next();
                String text2 = (String) entry1.getKey();
                java.util.Map treeMap = (Map) entry1.getValue();
                treeMap = new TreeMap(treeMap);
                ModuleInfoClass moduleInfoClass3 = null;
                SourceArchive sourceArchive1 = null;
                Iterator iterator5 = treeMap.entrySet().iterator();

                while (iterator5.hasNext()) {
                    Entry entry2 = (Entry) iterator5.next();
                    int bc = (Integer) entry2.getKey();
                    ModuleInfoClass moduleInfoClass6 = (ModuleInfoClass) entry2.getValue();
                    if (moduleInfoClass3 == null) {
                        moduleInfoClass3 = moduleInfoClass6;
                        sourceArchive1 = moduleInfoClass3.getInputLocation().getSourceArchive();
                        moduleInfoClass6.setReleaseVersion((Integer) entry2.getKey());
                        list1.add(moduleInfoClass3);
                    } else {
                        SourceArchive sourceArchive3 = moduleInfoClass6.getInputLocation().getSourceArchive();
                        if (sourceArchive3 == sourceArchive1) {
                            moduleInfoClass3.addVersionedVariant(moduleInfoClass6, bc);
                            if (this.verbose) {
                                if (pairMultiMap1 == null) {
                                    pairMultiMap1 = new PairMultiMap();
                                }

                                pairMultiMap1.addPair(moduleInfoClass3, moduleInfoClass6, bc);
                            }
                        } else {
                            printWriter.println(
                                    "ERROR: Class '"
                                            + moduleInfoClass3.getDisplayLocationName()
                                            + "' has a multi-release version '"
                                            + moduleInfoClass6.getDisplayLocationName()
                                            + "' but they are not inside the same JAR file. The multi-release version will be ignored. (B)"
                            );
                        }
                    }
                }
            }
        }

        if (this.verbose && pairMultiMap1 != null) {
            printWriter1.println("Multi-release modules found...");
            TreeSet treeSet = new TreeSet(pairMultiMap1.keySet());
            Iterator iterator2 = treeSet.iterator();

            while (iterator2.hasNext()) {
                ModuleInfoClass moduleInfoClass2 = (ModuleInfoClass) iterator2.next();
                List list3 = pairMultiMap1.getPairs(moduleInfoClass2);
                printWriter1.println(
                        "\tModule '"
                                + moduleInfoClass2.getModuleName()
                                + "' ("
                                + moduleInfoClass2.getDisplayLocationName()
                                + ") has version"
                                + (list3.size() > 0 ? "s" : "")
                );
                EntryIntegerValueComparator entryIntegerValueComparator = new EntryIntegerValueComparator(this);
                Collections.sort(list3, entryIntegerValueComparator);
                Iterator iterator3 = list3.iterator();

                while (iterator3.hasNext()) {
                    ObjectPair objectPair1 = (ObjectPair) iterator3.next();
                    printWriter1.println(
                            "\t\tVersion " + objectPair1.getSecond() + " '" + ((ModuleInfoClass) objectPair1.getFirst()).getInputLocation().getName() + "'"
                    );
                }
            }
        }
    }

    public final int getClassCount() {
        return this.programClasses != null ? this.programClasses.length : 0;
    }

    public final synchronized void applyFieldPrefixRenames(HashMap hashMap) throws ZKMException, IOException {
        Iterator iterator = hashMap.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry entry = (Entry) iterator.next();
            String text = (String) entry.getKey();
            String text2 = (String) entry.getValue();
            this.renameFieldPrefix(text, text2);
        }
    }

    public HashMap getJadFileArchives() {
        return ZKMUtils.copyToHashMap(this.jadFileArchives);
    }

    public void registerKotlinCallableReference(ProgramClass programClass1) {
        MethodSignature methodSignature1 = new MethodSignature("getOwner", "()Lkotlin/reflect/KDeclarationContainer;");
        MethodInfo methodInfo1 = programClass1.findMethodBySignature(methodSignature1);
        if (methodInfo1 != null) {
            ConstantPoolEntry constantPoolEntry = methodInfo1.getFirstLoadedConstant();
            if (constantPoolEntry instanceof ResolvedClassConstant) {
                String className = ((ResolvedClassConstant) constantPoolEntry).getClassName();
                MethodSignature methodSignature2 = new MethodSignature("getName", "()Ljava/lang/String;");
                MethodInfo methodInfo2 = programClass1.findMethodBySignature(methodSignature2);
                if (methodInfo2 != null) {
                    constantPoolEntry = methodInfo2.getFirstLoadedConstant();
                    if (constantPoolEntry instanceof ResolvedStringConstant) {
                        ResolvedStringConstant resolvedStringConstant = (ResolvedStringConstant) constantPoolEntry;
                        MethodSignature methodSignature3 = new MethodSignature("getSignature", "()Ljava/lang/String;");
                        MethodInfo methodInfo3 = programClass1.findMethodBySignature(methodSignature3);
                        if (methodInfo3 != null) {
                            constantPoolEntry = methodInfo3.getFirstLoadedConstant();
                            if (constantPoolEntry instanceof ResolvedStringConstant) {
                                ResolvedStringConstant resolvedStringConstant1 = (ResolvedStringConstant) constantPoolEntry;
                                ProgramClass programClass2 = ClassHierarchyNode.findProgramClass(className);
                                if (programClass2 != null) {
                                    String valueString = resolvedStringConstant1.getValueString();
                                    if (valueString.indexOf(40) > 0) {
                                        MethodSignature methodSignature4 = new MethodSignature(valueString);
                                        MethodInfo methodInfo4 = programClass2.findMethodBySignature(methodSignature4);
                                        if (methodInfo4 != null) {
                                            if (valueString.startsWith(resolvedStringConstant.getValueString())) {
                                                StringConstantNameRef stringConstantNameRef = new StringConstantNameRef(resolvedStringConstant);
                                                this.methodNameStringRefs.putValue(methodInfo4, stringConstantNameRef, stringConstantNameRef);
                                            } else {
                                                String name = methodSignature4.getName();
                                                String text = null;
                                                if (name.startsWith("get")) {
                                                    text = "get";
                                                } else if (name.startsWith("set")) {
                                                    text = "set";
                                                } else if (name.startsWith("is")) {
                                                    text = "is";
                                                }

                                                if (text != null && MethodSignature.toPropertyName(name, text).equals(resolvedStringConstant.getValueString())) {
                                                    StringConstantNameRef stringConstantNameRef1 = new StringConstantNameRef(resolvedStringConstant, text);
                                                    this.methodNameStringRefs.putValue(methodInfo4, stringConstantNameRef1, stringConstantNameRef1);
                                                }
                                            }

                                            StringConstantNameRef stringConstantNameRef2 = new StringConstantNameRef(resolvedStringConstant1, true);
                                            this.methodNameStringRefs.putValue(methodInfo4, stringConstantNameRef2, stringConstantNameRef2);
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    public void resolveMultiReleaseClasses(List list1, Map map1, PairMultiMap pairMultiMap, PrintWriter printWriter,
            PrintWriter printWriter1) {
        PairMultiMap pairMultiMap1 = null;
        TwoKeyMap twoKeyMap = null;
        Iterator iterator = pairMultiMap.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry entry = (Entry) iterator.next();
            String text = (String) entry.getKey();
            List list2 = (List) entry.getValue();
            ProgramClass programClass1 = (ProgramClass) map1.get(text);
            ProgramClass programClass2 = (ProgramClass) ((ObjectPair) list2.get(0)).getFirst();
            if (programClass1 == null) {
                if (twoKeyMap == null) {
                    twoKeyMap = new TwoKeyMap();
                }

                Iterator iterator4 = list2.iterator();

                while (iterator4.hasNext()) {
                    ObjectPair objectPair2 = (ObjectPair) iterator4.next();
                    ProgramClass programClass6 = (ProgramClass) objectPair2.getFirst();
                    ProgramClass programClass7 = (ProgramClass) twoKeyMap.putValue(programClass6.getClassName(), objectPair2.getSecond(), programClass6);
                    if (programClass7 != null) {
                        printWriter.println(
                                "ERROR: Classes '"
                                        + programClass7.getDisplayLocationName()
                                        + "' and '"
                                        + programClass6.getDisplayLocationName()
                                        + "' both have the same multi-release version '"
                                        + objectPair2.getSecond()
                                        + "'. Class '"
                                        + programClass7.getDisplayLocationName()
                                        + "'. The muti-release version will be ignored. (A)"
                        );
                    }
                }
            } else {
                int inputLocationCount = programClass1.getInputLocationCount();
                if (inputLocationCount <= 1) {
                    InputFileLocation inputFileLocation = programClass1.getInputLocation();
                    if (!inputFileLocation.isArchiveEntry()) {
                        printWriter.println(
                                "ERROR: Class '"
                                        + programClass1.getDottedClassName()
                                        + "' has a multi-release version '"
                                        + programClass2.getDisplayLocationName()
                                        + "' but the base class is not in an archive : '"
                                        + programClass1.getDisplayLocationName()
                                        + "'. The muti-release version will be ignored. (C)"
                        );
                    } else {
                        SourceArchive sourceArchive2 = inputFileLocation.getSourceArchive();
                        Iterator iterator1 = list2.iterator();

                        while (iterator1.hasNext()) {
                            ObjectPair objectPair = (ObjectPair) iterator1.next();
                            ProgramClass programClass3 = (ProgramClass) objectPair.getFirst();
                            if (programClass3.getInputLocation().getSourceArchive().equals(sourceArchive2)) {
                                int value = (Integer) objectPair.getSecond();
                                programClass1.addVersionedVariant(programClass3, value);
                                if (this.verbose) {
                                    if (pairMultiMap1 == null) {
                                        pairMultiMap1 = new PairMultiMap();
                                    }

                                    pairMultiMap1.addPair(programClass1, programClass3, value);
                                }
                            } else {
                                printWriter.println(
                                        "ERROR: Class '"
                                                + programClass1.getDisplayLocationName()
                                                + "' has a multi-release version '"
                                                + programClass3.getDisplayLocationName()
                                                + "' but they are not inside the same JAR file. The multi-release version will be ignored. (A)"
                                );
                            }
                        }
                    }
                } else {
                    ArrayList arrayList = new ArrayList(inputLocationCount);
                    Enumeration enumeration = programClass1.enumerateInputLocations();

                    while (enumeration.hasMoreElements()) {
                        arrayList.add(((InputFileLocation) enumeration.nextElement()).getQualifiedName());
                    }

                    printWriter.println(
                            "ERROR: Class '"
                                    + programClass1.getDottedClassName()
                                    + "' has a multi-release version '"
                                    + programClass2.getDisplayLocationName()
                                    + "' but it has been opened from more than one place : "
                                    + ZKMUtils.toQuotedListString(arrayList)
                                    + ". The muti-release version will be ignored. (B)"
                    );
                }
            }
        }

        if (twoKeyMap != null) {
            iterator = twoKeyMap.entrySet().iterator();

            while (iterator.hasNext()) {
                Entry entry1 = (Entry) iterator.next();
                String text2 = (String) entry1.getKey();
                java.util.Map treeMap = (Map) entry1.getValue();
                treeMap = new TreeMap(treeMap);
                ProgramClass programClass5 = null;
                SourceArchive sourceArchive1 = null;
                Iterator iterator5 = treeMap.entrySet().iterator();

                while (iterator5.hasNext()) {
                    Entry entry2 = (Entry) iterator5.next();
                    int bc = (Integer) entry2.getKey();
                    ProgramClass programClass8 = (ProgramClass) entry2.getValue();
                    if (programClass5 == null) {
                        programClass5 = programClass8;
                        sourceArchive1 = programClass5.getInputLocation().getSourceArchive();
                        programClass8.setReleaseVersion((Integer) entry2.getKey());
                        list1.add(programClass5);
                    } else {
                        SourceArchive sourceArchive3 = programClass8.getInputLocation().getSourceArchive();
                        if (sourceArchive3 == sourceArchive1) {
                            programClass5.addVersionedVariant(programClass8, bc);
                            if (this.verbose) {
                                if (pairMultiMap1 == null) {
                                    pairMultiMap1 = new PairMultiMap();
                                }

                                pairMultiMap1.addPair(programClass5, programClass8, bc);
                            }
                        } else {
                            printWriter.println(
                                    "ERROR: Class '"
                                            + programClass5.getDisplayLocationName()
                                            + "' has a multi-release version '"
                                            + programClass8.getDisplayLocationName()
                                            + "' but they are not inside the same JAR file. The multi-release version will be ignored. (B)"
                            );
                        }
                    }
                }
            }
        }

        if (this.verbose && pairMultiMap1 != null) {
            printWriter1.println("Multi-release classes found...");
            TreeSet treeSet = new TreeSet(pairMultiMap1.keySet());
            Iterator iterator2 = treeSet.iterator();

            while (iterator2.hasNext()) {
                ProgramClass programClass4 = (ProgramClass) iterator2.next();
                List list3 = pairMultiMap1.getPairs(programClass4);
                printWriter1.println("\tClass '" + programClass4.getDisplayLocationName() + "' has version" + (list3.size() > 0 ? "s" : ""));
                EntryIntValueComparator entryIntValueComparator = new EntryIntValueComparator(this);
                Collections.sort(list3, entryIntValueComparator);
                Iterator iterator3 = list3.iterator();

                while (iterator3.hasNext()) {
                    ObjectPair objectPair1 = (ObjectPair) iterator3.next();
                    printWriter1.println("\t\tVersion " + objectPair1.getSecond() + " '" + ((ProgramClass) objectPair1.getFirst()).getInputLocation().getName() + "'");
                }
            }
        }
    }

    public void applyFieldRenamesToVersions(ClassFileBase[] classFileBases,
            TwoKeyMap twoKeyMap) throws ZKMException, IOException {
        for (int i = 0; i < classFileBases.length; i++) {
            ClassFileBase classFileBase = classFileBases[i];
            if (classFileBase.hasVersionedVariants()) {
                classFileBase.applyFieldRenames(twoKeyMap);
            }
        }
    }

    public ProgramClass[] addClass(ProgramClass programClass1) throws ZKMException, IOException {
        ClassHierarchyNode classHierarchyNode = ClassHierarchyNode.findNode(programClass1.getClassName());
        ProgramClass[] programClass3;
        if (classHierarchyNode != null) {
            ClassFileBase classFileBase = classHierarchyNode.getClassFile();
            ZKMAssert.assertTrue(
                    false,
                    new String[]{
                            "Class '"
                                    + programClass1.getClassName()
                                    + "' already exists. : "
                                    + programClass1.getCreationKind()
                                    + " : "
                                    + (classFileBase == null ? "null" : classFileBase.getCreationKind() + " : " + classFileBase.getInputPath())
                    }
            );
            programClass3 = this.programClasses;
        } else {
            programClass3 = this.programClasses;
        }

        ProgramClass[] programClass2 = new ProgramClass[programClass3.length + 1];
        System.arraycopy(this.programClasses, 0, programClass2, 0, this.programClasses.length);
        programClass2[this.programClasses.length] = programClass1;
        this.programClasses = programClass2;
        Arrays.sort(this.programClasses);
        ClassHierarchyNode.disposeAllNodes();
        this.classHierarchy.build(this.programClasses);
        this.rootPackageNode.buildFromClasses(this.programClasses);
        this.indexMethods();
        this.indexFields();
        Object scriptEnvironment = null;
        Object ignoreMissingReferencesSpec = null;
        ClassResolver classResolver1 = this.classResolver;
        ClassRepository classRepository2 = this;
        programClass1.resolveReferences((Set) null, classRepository2, classResolver1, (IgnoreMissingReferencesSpec) ignoreMissingReferencesSpec, (ScriptEnvironment) scriptEnvironment);
        return this.programClasses;
    }

    @Override
    public final boolean extendsAnnotatedClass(String text, String text2,
            ASTComplexAnnotationSpecifier complexAnnotationSpecifier) throws ZKMException, IOException {
        try {
            boolean flag = text2.indexOf(42) != -1;
            return this.extendsAnnotatedClass(text, text2, flag, complexAnnotationSpecifier);
        } catch (StackOverflowError stackOverflowError) {
            ClassFileBase classFileBase = this.classResolver.getClassFile(text, "reporting corrupt inheritance hierarchy");
            throw new CorruptHierarchyException(
                    stackOverflowError.getMessage() + " : Class " + classFileBase.getDisplayLocationName() + " has corrupt inheritance hierarchy (B)",
                    stackOverflowError
            );
        }
    }

    @Override
    public final boolean extendsAnnotatedClassByOriginalName(String text, String text2,
            ASTComplexAnnotationSpecifier complexAnnotationSpecifier) throws ZKMException, IOException {
        try {
            boolean flag = text2.indexOf(42) != -1;
            return this.extendsAnnotatedClassOriginal(text, text2, flag, complexAnnotationSpecifier);
        } catch (StackOverflowError stackOverflowError) {
            ClassFileBase classFileBase = this.classResolver.getClassFile(text, "reporting corrupt inheritance hierarchy");
            throw new CorruptHierarchyException(
                    stackOverflowError.getMessage() + " : Class " + classFileBase.getDisplayLocationName() + " has corrupt inheritance hierarchy (E)",
                    stackOverflowError
            );
        }
    }

    public EnumerableMap getCurrentToOriginalNameMap() {
        return new EnumerableMap(this.currentToOriginalName);
    }

    @Override
    public void handleObservedChange(ObservableModel observableModel1, Object context, Object context2,
            Object context3) throws ZKMException, IOException {
        this.clearHierarchyCaches();
        this.classpathChanged = true;
    }

    public boolean isIntegerConstantsEncrypted() {
        return this.integerConstantsEncrypted;
    }

    public Set collectOriginalAnnotations(boolean flag, String text, Integer integer, Set set1, boolean flag2,
            String text2) throws ZKMException, IOException {
        ClassFileBase classFileBase = this.classResolver.getVersionedClass(text, integer, text2);
        Enumeration enumeration = classFileBase.enumerateAnnotationTypes();

        while (enumeration.hasMoreElements()) {
            String text3 = (String) enumeration.nextElement();
            if (flag2) {
                ClassFileBase classFileBase1 = this.classResolver.getClassFile(text3, text2);
                if (classFileBase1.hasAnnotation("java/lang/annotation/Inherited")) {
                    set1.add(classFileBase1.getOriginalClassName());
                }
            } else {
                set1.add(ZKMUtils.mapOrSelf(text3, this.currentToOriginalName));
            }
        }

        if (flag) {
            String superclassName = classFileBase.getSuperclassName();
            String text4 = (String) ZKMUtils.mapOrSelf(superclassName, this.currentToOriginalName);
            if (superclassName != null) {
                this.collectOriginalAnnotations(flag, superclassName, integer, set1, true, text2);
            }
        }

        return set1;
    }

    @Override
    public final FieldInfo findDeclaredField(Object context, Object context2) {
        return (FieldInfo) this.fieldsBySignature.getValue(context2, context);
    }

    @Override
    public String getOriginalClassName(Object context) {
        return (String) ZKMUtils.mapOrSelf(context, this.currentToOriginalName);
    }

    public Map getResourceReferencedClasses() {
        return this.resourceReferencedClasses;
    }

    public String getSuperclassName(String text) throws ZKMException, IOException {
        String className;
        ClassFileBase classFileBase;
        label23:
        {
            ClassHierarchyNode classHierarchyNode = ClassHierarchyNode.findNode(text);
            ClasspathClassLoader classpathClassLoader1;
            if (classHierarchyNode != null) {
                if (!classHierarchyNode.hasNoClassFile()) {
                    classFileBase = classHierarchyNode.getClassFile();
                    ClassHierarchyNode classHierarchyNode1 = classHierarchyNode.getSuperclassNode();
                    className = classHierarchyNode1.getClassName();
                    break label23;
                }

                classpathClassLoader1 = this.classpathLoader;
            } else {
                classpathClassLoader1 = this.classpathLoader;
            }

            classFileBase = classpathClassLoader1.getClassFile(text);
            className = classFileBase.getSuperclassName();
        }

        String hierarchyGapMessage;
        if (HiddenOptionFlags.TEST_HIERARCHY
                && !classFileBase.isGenerated()
                && (hierarchyGapMessage = ClassHierarchyNode.getHierarchyGapMessage(classFileBase, this.classResolver.getClassFile(className), 1)) != null) {
            throw new ZKMRuntimeException(hierarchyGapMessage);
        }

        this.superclassCache.putValue(className, text, CACHED_TRUE);
        return className;
    }

    public final Enumeration enumerateModuleInfoClasses() {
        return new ArrayEnumeration(this.moduleInfoClasses);
    }

    public Set getAllReflectedMethods() {
        HashSet hashSet = ZKMUtils.createHashSet();
        Enumeration enumeration = this.reflectionTargetsByCaller.allValues();

        while (enumeration.hasMoreElements()) {
            ClassFileComponent classFileComponent = (ClassFileComponent) enumeration.nextElement();
            if (classFileComponent instanceof MethodInfo && ((MethodInfo) classFileComponent).isProgramMember()) {
                hashSet.add((MethodInfo) classFileComponent);
            }
        }

        return hashSet;
    }

    public void reportTrimPreview(Vector vector, Vector vector1, PrintWriter printWriter,
            DialogCallback dialogCallback1, TrimOptions trimOptions1,
            ScriptEnvironment scriptEnvironment1) throws ZKMException, IOException {
        try {
            TrimProcessor trimProcessor1 = new TrimProcessor(
                    this,
                    this.classHierarchy,
                    vector,
                    vector1,
                    trimOptions1,
                    scriptEnvironment1,
                    this.reflectionTargetsByCaller,
                    (ExistingSerializedClassesHandler) null,
                    (FixedClassesExclusionSet) null
            );
            trimProcessor1.performTrim();
            if (trimProcessor1.hasNoExcludedClasses()) {
                printWriter.println("All classes would be trimmed. You must change the trim exclusions to specify all application entry points.");
            } else if (trimProcessor1.hasNoIncludedClasses() && trimProcessor1.hasNoIncludedFields() && trimProcessor1.hasNoIncludedMethods()) {
                printWriter.println("No classes, fields or methods would be trimmed.");
            } else {
                trimProcessor1.reportTrimmedMembers(printWriter, this, true);
            }
        } finally {
            dialogCallback1.onDialogCancelled();
        }
    }

    @Override
    public List getNewFieldNames() {
        return this.newFieldNames;
    }

    @Override
    public boolean isObjectMethodSignature(Object context) {
        return this.objectMethods.containsKey(context);
    }

    public synchronized int openClasses(InputFileLocation[] inputFileLocations, SourceArchive[] sourceArchives1,
            Set set1, Set set2, Set set3, Set set4, Set set5, Set set6, String text,
            InputFileLocation[] inputFileLocations1, InputFileLocation[] inputFileLocations2,
            InputFileLocation[] inputFileLocations3, InputFileLocation[] inputFileLocations4, boolean flag,
            MessageReporter messageReporter1, DialogCallback dialogCallback1,
            OperationStatusCallback operationStatusCallback, ScriptEnvironment scriptEnvironment1,
            PrintWriter printWriter, PrintWriter printWriter1, MutableInt mutableInt,
            PrintWriter printWriter2) throws ZKMException, IOException {
        Runtime runtime2;
        if (!HiddenOptionFlags.TEST_HIERARCHY) {
            messageReporter1.reportWarning(
                    "WARNING:",
                    "'ZKM_TEST_HIERARCHY' command line option set to 'false'. The inheritance hierarchy will not be tested for gaps. Gaps in the inheritance hierarchy can cause problems in the Trim and Name Obfuscation functions."
            );
            runtime2 = Runtime.getRuntime();
        } else {
            runtime2 = Runtime.getRuntime();
        }

        Runtime runtime1 = runtime2;
        long value = System.currentTimeMillis();
        this.sourceArchives = sourceArchives1;
        this.skippedArchives = set1;
        if (set2 != null && set2.size() > 0) {
            this.skippedClassFiles = new TwoKeyMap();
            Iterator iterator = set2.iterator();

            while (iterator.hasNext()) {
                InputFileLocation inputFileLocation = (InputFileLocation) iterator.next();
                this.skippedClassFiles.putValue(inputFileLocation.getSourceArchive(), inputFileLocation.getName(), inputFileLocation);
            }
        }

        if (set3 != null && set3.size() > 0) {
            this.skippedXmlFiles = new TwoKeyMap();
            Iterator iterator2 = set3.iterator();

            while (iterator2.hasNext()) {
                InputFileLocation inputFileLocation4 = (InputFileLocation) iterator2.next();
                this.skippedXmlFiles.putValue(inputFileLocation4.getSourceArchive(), inputFileLocation4.getName(), inputFileLocation4);
            }
        }

        if (set4 != null && set4.size() > 0) {
            this.skippedYamlFiles = new TwoKeyMap();
            Iterator iterator3 = set4.iterator();

            while (iterator3.hasNext()) {
                InputFileLocation inputFileLocation5 = (InputFileLocation) iterator3.next();
                this.skippedYamlFiles.putValue(inputFileLocation5.getSourceArchive(), inputFileLocation5.getName(), inputFileLocation5);
            }
        }

        if (set5 != null && set5.size() > 0) {
            this.skippedPropertiesFiles = new TwoKeyMap();
            Iterator iterator4 = set5.iterator();

            while (iterator4.hasNext()) {
                InputFileLocation inputFileLocation6 = (InputFileLocation) iterator4.next();
                this.skippedPropertiesFiles.putValue(inputFileLocation6.getSourceArchive(), inputFileLocation6.getName(), inputFileLocation6);
            }
        }

        if (set6 != null && set6.size() > 0) {
            this.filteredOutFiles = new TwoKeyMap();
            Iterator iterator5 = set6.iterator();

            while (iterator5.hasNext()) {
                InputFileLocation inputFileLocation7 = (InputFileLocation) iterator5.next();
                this.filteredOutFiles.putValue(inputFileLocation7.getSourceArchive(), inputFileLocation7.getName(), inputFileLocation7);
            }
        }

        this.clearHierarchyCaches();
        this.programClasses = null;
        this.moduleInfoClasses = null;
        this.archivesByModuleName = null;
        this.moduleNameByArchive = null;
        this.classesByArchive = null;
        this.hasClassesOutsideArchives = false;
        this.classHierarchy = null;
        this.methodDeclaringClasses = null;
        this.methodsByClass = null;
        this.methodsByClassAndNameType = null;
        this.fieldsByName = null;
        this.fieldsBySignature = null;
        this.fieldsByClassNameDesc = null;
        this.rootPackageNode = new RootPackageNode();
        this.cumulativeNameMapping.clearMapping();
        this.originalToCurrentName.clear();
        this.currentToOriginalName.clear();
        this.fieldSignatureChanges.clear();
        this.methodSignatureChanges.clear();
        this.classNameStringRefs.clear();
        this.resourceNameStringRefs.clear();
        this.packageNameStringRefs.clear();
        this.fieldNameStringRefs.clear();
        this.methodNameStringRefs.clear();
        this.classNameStringConstants.clear();
        this.reflectionTargetsByCaller.clear();
        this.reflectionCallSites.clear();
        this.referenceLookupClass.clearValue();
        this.referenceObfuscationMap.clear();
        this.autoReflectionLookupClass.clearValue();
        this.autoReflectionMap.clear();
        this.methodKeyTriple.clearValue();
        this.methodKeyMap.clear();
        this.resourceFileIndex.clear();
        this.resourceFileNames.clear();
        this.jadFileArchives.clear();
        this.xmlFileLocations = null;
        this.resourceReferencedClasses = null;
        this.resourceReferencedFields = null;
        this.resourceReferencedMethods = null;
        this.xmlReferencedMethods = null;
        this.manifestEntryMethods = null;
        this.classpathLoader.resetReaderCaches();
        this.methodHandleTargets.clear();
        this.bootstrapMethodHandleTargets.clear();
        ClassHierarchyNode.disposeAllNodes();
        Thread.currentThread();
        if (this.skippedArchives != null && this.skippedArchives.size() > 0) {
            StringBuilder stringBuilder1 = new StringBuilder();
            StringBuilder stringBuilder = new StringBuilder();
            Iterator iterator1 = this.skippedArchives.iterator();

            while (iterator1.hasNext()) {
                SourceArchive sourceArchive1 = (SourceArchive) iterator1.next();
                String filePath = sourceArchive1.getFilePath();
                stringBuilder1.append(filePath);
                stringBuilder.append(sourceArchive1.getQualifiedPath());
                if (iterator1.hasNext()) {
                    stringBuilder1.append(SystemEnvironmentConstants.PATH_SEPARATOR_CHAR);
                    stringBuilder.append(", ");
                }
            }

            if (this.verbose && stringBuilder.length() > 0) {
                String text2;
                if (flag) {
                    text2 = "Prepending unopened nested archive";
                } else {
                    text2 = "Prepending skipped archive";
                }

                String text3 = stringBuilder.indexOf(", ") == -1 ? "" : "s";
                printWriter2.println(text2 + text3 + " '" + stringBuilder + "' to classpath as temporary file" + text3 + " : '" + stringBuilder1 + "'");
            }

            this.classpath.prependClasspath(stringBuilder1.toString());
        }

        if (text != null) {
            if (text.length() > 0) {
                this.classpath.prependClasspath(text);
                if (this.verbose) {
                    StringBuilder stringBuilder2 = new StringBuilder();
                    HashSet hashSet = ZKMUtils.createHashSet(ZKMUtils.getPrimeCapacity(set2.size()));
                    Iterator iterator6 = set2.iterator();

                    while (iterator6.hasNext()) {
                        InputFileLocation inputFileLocation8 = (InputFileLocation) iterator6.next();
                        if (hashSet.add(inputFileLocation8.getName())) {
                            if (stringBuilder2.length() > 0) {
                                stringBuilder2.append(", ");
                            }

                            stringBuilder2.append(inputFileLocation8.getQualifiedName());
                        }
                    }

                    String text4 = stringBuilder2.indexOf(", ") == -1 ? "" : "es";
                    printWriter2.println("Prepending skipped class" + text4 + " '" + stringBuilder2 + "' to classpath within temporary file '" + text + "'");
                    this.classpathChanged = false;
                } else {
                    this.classpathChanged = false;
                }
            } else {
                this.classpathChanged = false;
            }
        } else {
            this.classpathChanged = false;
        }

        this.fieldNamesObfuscated = false;
        this.methodNamesObfuscated = false;
        this.classNamesChanged = false;
        this.parametersObfuscated = false;
        this.integerConstantsEncrypted = false;
        this.longConstantsEncrypted = false;
        this.openErrorMessage = null;
        List list2 = new Vector();
        Vector vector = new Vector();

        try {
            list2 = this.readInputClasses(inputFileLocations, vector, runtime1, printWriter, printWriter1, printWriter2);
        } catch (ZKMProcessingException zkmProcessingException1) {
            messageReporter1.reportFatalError("FATAL ERROR:", zkmProcessingException1.getMessage());
        }

        ClassRepository classRepository2;
        KlassMaster klassMaster;
        if (set2 != null) {
            if (set2.size() > 0) {
                Iterator iterator7 = set2.iterator();

                while (iterator7.hasNext()) {
                    InputFileLocation inputFileLocation9 = (InputFileLocation) iterator7.next();
                    inputFileLocation9.releaseResources();
                }

                classRepository2 = this;
                klassMaster = this.application;
            } else {
                classRepository2 = this;
                klassMaster = this.application;
            }
        } else {
            classRepository2 = this;
            klassMaster = this.application;
        }

        classRepository2.recordClassDigests(klassMaster, 2, 0);
        this.statusHolder.setValue("Analyzing classes");
        int be = list2.size();
        Collections.sort(list2);
        this.programClasses = new ProgramClass[be];

        for (int i = 0; i < be; i += 1) {
            this.programClasses[i] = (ProgramClass) list2.get(i);
            String className = this.programClasses[i].getClassName();
            ZKMAssert.assertTrue(
                    className.equals("java/lang/Object") || this.programClasses[i].getSuperclassName() != null,
                    new String[]{"Class '" + className + "' appears to be corrupt (C) : '" + this.programClasses[i].getDisplayLocationName() + "'"}
            );
            if (className.equals("java/lang/Object")
                    || className.equals("java/lang/invoke/MethodHandle")
                    || this.programClasses[i].getSuperclassName().equals("java/lang/invoke/MethodHandle")) {
                if (operationStatusCallback != null) {
                    operationStatusCallback.setStatus((String) null);
                }

                messageReporter1.reportFatalError(
                        "FATAL ERROR:",
                        "Cannot open "
                                + (className.equals("java/lang/Object") ? "java/lang/Object" : "java/lang/invoke/MethodHandle or its subclasses")
                                + " in this version : '"
                                + this.programClasses[i].getLocationName()
                                + "'"
                );
            }
        }

        ProgramClass[] programClass2 = this.programClasses;
        int bh = programClass2.length;

        for (int i = 0; i < bh; i += 1) {
            ProgramClass programClass1 = programClass2[i];
            if (programClass1.hasZkmAnnotationValues() || programClass1.hasZkmMethodAnnotations()) {
                programClass1.removeZkmAnnotations(scriptEnvironment1);
            }
        }

        this.moduleInfoClasses = new ModuleInfoClass[vector.size()];
        if (this.moduleInfoClasses.length > 0) {
            this.archivesByModuleName = new ListMultimap(this.moduleInfoClasses.length, HiddenOptionFlags.DETERMINISTIC_OUTPUT);
            this.moduleNameByArchive = ZKMUtils.createHashMap(ZKMUtils.getPrimeCapacity(this.sourceArchives.length));
            int bg = 0;
            int bt = 0;

            for (ModuleInfoClass[] moduleInfoClass1 = this.moduleInfoClasses; bt < moduleInfoClass1.length; moduleInfoClass1 = this.moduleInfoClasses) {
                ModuleInfoClass moduleInfoClass = (ModuleInfoClass) vector.get(bg);
                this.moduleInfoClasses[bg] = moduleInfoClass;
                String moduleName = moduleInfoClass.getModuleName();
                Enumeration enumeration = moduleInfoClass.enumerateInputLocations();

                while (enumeration.hasMoreElements()) {
                    InputFileLocation inputFileLocation1 = (InputFileLocation) enumeration.nextElement();
                    if (inputFileLocation1.isArchiveEntry()) {
                        SourceArchive sourceArchive2 = inputFileLocation1.getSourceArchive();
                        this.archivesByModuleName.addValue(moduleName, sourceArchive2);
                        this.moduleNameByArchive.put(sourceArchive2, moduleName);
                    }
                }

                bg += 1;
                bt = bg;
            }

            SourceArchive[] sourceArchives2 = this.sourceArchives;
            bh = sourceArchives2.length;

            for (int i = 0; i < bh; i += 1) {
                SourceArchive sourceArchive6 = sourceArchives2[i];
                if (this.moduleNameByArchive.containsKey(sourceArchive6)) {
                    sourceArchive6.setModuleName((String) this.moduleNameByArchive.get(sourceArchive6));
                }
            }
        }

        ArrayList arrayList = new ArrayList(this.programClasses.length + 10);
        ProgramClass[] programClass3 = this.programClasses;
        int bj = programClass3.length;

        for (int i = 0; i < bj; i += 1) {
            ProgramClass programClass6 = programClass3[i];
            arrayList.add(programClass6);
            if (programClass6.hasVersionedVariants()) {
                Iterator iterator8 = programClass6.getVersionedVariants().iterator();

                while (iterator8.hasNext()) {
                    ClassFileBase classFileBase = (ClassFileBase) iterator8.next();
                    arrayList.add((ProgramClass) classFileBase);
                }
            }
        }

        ProgramClass[] programClass4 = ((com.zelix.klassmaster.classfile.ProgramClass[]) (arrayList.toArray(new ProgramClass[arrayList.size()])));
        this.autoReflectionHandledClasses = new IndexedValueRelation(programClass4, 4, false);
        this.referenceObfuscatedClasses = new IndexedValueRelation(programClass4, 4, false);
        this.parameterChangedClasses = new IndexedValueRelation(programClass4, 4, false);
        this.classesByArchive = new ListMultimap(this.sourceArchives.length);
        ProgramClass[] programClass5 = this.programClasses;
        int bm = programClass5.length;

        for (int i = 0; i < bm; i += 1) {
            ProgramClass programClass7 = programClass5[i];
            Enumeration enumeration1 = programClass7.enumerateInputLocations();

            while (enumeration1.hasMoreElements()) {
                InputFileLocation inputFileLocation2 = (InputFileLocation) enumeration1.nextElement();
                if (inputFileLocation2.isArchiveEntry()) {
                    SourceArchive sourceArchive3 = inputFileLocation2.getSourceArchive();
                    this.classesByArchive.addValue(sourceArchive3, programClass7);
                    if (!sourceArchive3.hasModuleName()) {
                        this.hasClassesOutsideArchives = true;
                    }
                } else {
                    this.hasClassesOutsideArchives = true;
                }
            }
        }

        this.classesByArchive.trimToSize();
        this.rootPackageNode.buildFromClasses(this.programClasses);

        try {
            this.classHierarchy = new ClassHierarchy(this.programClasses);
        } catch (ZKMProcessingException zkmProcessingException) {
            messageReporter1.reportFatalError("FATAL ERROR:", zkmProcessingException.getMessage());
        }

        this.indexMethods();
        this.indexFields();

        try {
            this.resolveReferences(
                    this.methodHandleTargets,
                    this.bootstrapMethodHandleTargets,
                    scriptEnvironment1 != null ? scriptEnvironment1.getIgnoreMissingReferencesSpec() : null,
                    scriptEnvironment1
            );
        } catch (ZKMClassNotFoundException zkmClassNotFoundException) {
            messageReporter1.reportProblem("ERROR:", zkmClassNotFoundException.getMessage());
            this.openErrorMessage = zkmClassNotFoundException.getMessage();
            if (operationStatusCallback != null) {
                operationStatusCallback.setStatus("'" + zkmClassNotFoundException.getClassName() + "' not found");
            }
        } catch (MemberNotFoundException memberNotFoundException) {
            messageReporter1.reportProblem("ERROR:", memberNotFoundException.getMessage());
            this.openErrorMessage = memberNotFoundException.getMessage();
            if (operationStatusCallback != null) {
                operationStatusCallback.setStatus("'" + memberNotFoundException.getMessage());
            }
        } catch (ZKMProcessingException zkmProcessingException4) {
            messageReporter1.reportFatalError("FATAL ERROR:", zkmProcessingException4.getMessage());
        }

        NestedMultiMap nestedMultiMap = new NestedMultiMap(this.programClasses.length * 5, 7, 2);
        NestedMultiMap nestedMultiMap1 = new NestedMultiMap(this.programClasses.length * 5, 7, 2);
        NestedMultiMap nestedMultiMap2 = new NestedMultiMap(this.programClasses.length * 5, 7, 2);
        this.collectBytecodeReferences(nestedMultiMap, nestedMultiMap1, nestedMultiMap2);

        try {
            this.analyzeClassCode(nestedMultiMap, nestedMultiMap1, nestedMultiMap2, printWriter1, mutableInt, this.verbose, messageReporter1);
        } catch (ZKMProcessingException zkmProcessingException3) {
            MessageReporter messageReporter2;
            String text5;
            if (operationStatusCallback != null) {
                operationStatusCallback.setStatus((String) null);
                messageReporter2 = messageReporter1;
                text5 = "FATAL ERROR:";
            } else {
                messageReporter2 = messageReporter1;
                text5 = "FATAL ERROR:";
            }

            messageReporter2.reportFatalError(text5, zkmProcessingException3.getMessage());
        }

        try {
            this.indexArchiveResourceFiles();
        } catch (ZKMProcessingException zkmProcessingException2) {
            MessageReporter messageReporter3;
            String text6;
            if (operationStatusCallback != null) {
                operationStatusCallback.setStatus((String) null);
                messageReporter3 = messageReporter1;
                text6 = "FATAL ERROR:";
            } else {
                messageReporter3 = messageReporter1;
                text6 = "FATAL ERROR:";
            }

            messageReporter3.reportFatalError(text6, zkmProcessingException2.getMessage());
        }

        ListMultimap listMultimap = new ListMultimap();
        int bo = 0;
        int bu = 0;

        for (SourceArchive[] sourceArchives3 = this.sourceArchives; bu < sourceArchives3.length; sourceArchives3 = this.sourceArchives) {
            if (this.skippedArchives == null || !this.skippedArchives.contains(this.sourceArchives[bo])) {
                String fileName = this.sourceArchives[bo].getFileName();
                ListMultimap listMultimap1;
                String text7;
                SourceArchive[] sourceArchives4;
                if (!ZKMFileUtils.caseSensitiveFileSystem) {
                    fileName = fileName.toLowerCase();
                    listMultimap1 = listMultimap;
                    text7 = fileName;
                    sourceArchives4 = this.sourceArchives;
                } else {
                    listMultimap1 = listMultimap;
                    text7 = fileName;
                    sourceArchives4 = this.sourceArchives;
                }

                listMultimap1.addValue(text7, sourceArchives4[bo]);
            }

            bo += 1;
            bu = bo;
        }

        for (int i = 0; i < inputFileLocations1.length; i += 1) {
            try {
                JadFile jadFile1 = new JadFile(inputFileLocations1[i]);
                long br = -1L;

                try {
                    br = jadFile1.getJarSize();
                } catch (JadFileException jadFileException) {
                    messageReporter1.reportProblem("WARNING:", "Jad file '" + inputFileLocations1[i].getQualifiedName() + "' : " + jadFileException.getMessage());
                }

                String jarFileName = jadFile1.getJarFileName();
                if (!ZKMFileUtils.caseSensitiveFileSystem) {
                    jarFileName = jarFileName.toLowerCase();
                }

                List list1 = listMultimap.getValues(jarFileName);
                SourceArchive sourceArchive4 = null;
                if (list1 != null) {
                    if (list1.size() == 1) {
                        sourceArchive4 = (SourceArchive) list1.get(0);
                    } else {
                        for (int j = 0; j < list1.size(); j += 1) {
                            SourceArchive sourceArchive5 = (SourceArchive) list1.get(j);
                            if (sourceArchive5.getFileSize() == br) {
                                sourceArchive4 = sourceArchive5;
                                break;
                            }
                        }
                    }
                }

                HashMap hashMap;
                if (sourceArchive4 != null) {
                    hashMap = this.jadFileArchives;
                } else {
                    messageReporter1.reportProblem(
                            "WARNING:",
                            "JAD file '"
                                    + jadFile1.getJadFilePath()
                                    + "' has no associated JAR file '"
                                    + jarFileName
                                    + "'"
                                    + (br > -1L && list1 != null && list1.size() > 0 ? " with length " + br : "")
                                    + ". Cannot automatically update JAR size in JAD file."
                    );
                    hashMap = this.jadFileArchives;
                }

                hashMap.put(jadFile1, sourceArchive4);
            } catch (ZKMException zkmException) {
                messageReporter1.reportError("ERROR:", "Jad file '" + inputFileLocations1[i].getQualifiedName() + "' : " + zkmException.getMessage());
            }
        }

        this.xmlFileLocations = inputFileLocations2;
        InputFileLocation[] inputFileLocations5 = this.xmlFileLocations;
        int bq = inputFileLocations5.length;

        for (int i = 0; i < bq; i += 1) {
            InputFileLocation inputFileLocation3 = inputFileLocations5[i];
            this.resourceFileIndex.addFile(inputFileLocation3.getFile());
        }

        this.yamlFileLocations = inputFileLocations3;
        this.propertiesFileLocations = inputFileLocations4;
        this.resourceReferencedClasses = ZKMUtils.createHashMap(ZKMUtils.getPrimeCapacity(this.programClasses.length));
        this.resourceReferencedFields = ZKMUtils.createHashMap(ZKMUtils.getPrimeCapacity(this.programClasses.length * 5));
        this.resourceReferencedMethods = ZKMUtils.createHashMap(ZKMUtils.getPrimeCapacity(this.programClasses.length * 5));
        this.xmlReferencedMethods = new TwoKeyMap(ZKMUtils.getPrimeCapacity(this.programClasses.length * 5));
        this.manifestEntryMethods = ZKMUtils.createHashMap();
        new ResourceFileAnalyzer(
                this.sourceArchives,
                this.skippedArchives,
                this.skippedXmlFiles,
                this.skippedYamlFiles,
                this.filteredOutFiles,
                Collections.enumeration(this.jadFileArchives.keySet()),
                new ArrayEnumeration(this.xmlFileLocations),
                this.resourceFileIndex,
                new ArrayEnumeration(this.yamlFileLocations),
                new ArrayEnumeration(this.propertiesFileLocations),
                this,
                this.classResolver,
                messageReporter1,
                this.resourceReferencedClasses,
                this.resourceReferencedFields,
                this.resourceReferencedMethods,
                this.xmlReferencedMethods,
                this.manifestEntryMethods
        );
        this.setChanged();
        this.notifyObservers();
        dialogCallback1.onDialogCancelled();
        long value2 = System.currentTimeMillis();
        StringBuilder stringBuilder3 = new StringBuilder();
        if (this.programClasses.length > 0) {
            stringBuilder3.append(this.programClasses.length + " class" + (this.programClasses.length > 1 ? "es" : ""));
        }

        if (this.moduleInfoClasses.length > 0) {
            if (stringBuilder3.length() > 0) {
                stringBuilder3.append(" and ");
            }

            stringBuilder3.append(this.moduleInfoClasses.length + " " + "module-info.class" + " class" + (this.moduleInfoClasses.length > 1 ? "es" : ""));
        }

        if (stringBuilder3.length() > 0) {
            stringBuilder3.append(" opened in " + String.format("%d seconds. ", (value2 - value) / 1000L));
        } else {
            stringBuilder3.append("No classes opened. ");
        }

        stringBuilder3.append((runtime1.totalMemory() - runtime1.freeMemory()) / 1024L + "K of memory used.");
        this.statusHolder.setValue(stringBuilder3.toString());
        stringBuilder3.append(" " + runtime1.freeMemory() / 1024L + "K of memory free.");
        printWriter2.println(stringBuilder3.toString());
        return this.getTotalClassCount();
    }

    public void applyPackageRenamesToResources(HashMap hashMap,
            MessageReporter messageReporter1) throws ZKMException, IOException {
        EnumerableMap enumerableMap = new EnumerableMap(hashMap);
        HashMap hashMap1 = ZKMUtils.createHashMap();
        Iterator iterator = this.resourceFileNames.iterator();

        while (iterator.hasNext()) {
            String text = (String) iterator.next();
            String text2 = ResourcePathTranslator.renameResourceParentPath(text, enumerableMap);
            String text3 = null;
            if (!text2.equals(text)) {
                iterator.remove();
                text3 = ((java.lang.String) (hashMap1.put(text2, text)));
            }

            if (text3 != null || text2.equals(text) && hashMap1.containsKey(text2)) {
                messageReporter1.reportFatalError(
                        "File path clash",
                        "Files '"
                                + (text3 == null ? (String) hashMap1.get(text2) : text3)
                                + "' and '"
                                + text
                                + "' both mapped to '"
                                + text2
                                + "' after package name changes. Did you specify inconsistent input change logs?"
                );
            }
        }

        iterator = hashMap1.keySet().iterator();

        while (iterator.hasNext()) {
            String text4 = (String) iterator.next();
            this.resourceFileNames.add(text4);
        }
    }

    @Override
    public final void registerField(ProgramClass programClass1, FieldInfo fieldInfo) {
        String sourceName = fieldInfo.getSourceName();
        FieldInfo fieldInfo1 = (FieldInfo) this.fieldsBySignature.putValue(fieldInfo.getSignature(), programClass1, fieldInfo);
        String[] strings = new String[]{
                fieldInfo1 == null
                        ? ""
                        : "Duplicate field (1) '" + programClass1.getLocationName() + "' '" + fieldInfo.toDisplayString() + "' : '" + fieldInfo1.toDisplayString() + "'"
        };
        ZKMAssert.assertTrue(fieldInfo1 == null, strings);
        FieldInfo fieldInfo2 = (FieldInfo) this.fieldsByName.putValue(sourceName, programClass1, fieldInfo, fieldInfo);
        strings = new String[]{
                fieldInfo2 == null
                        ? ""
                        : "Duplicate field (2) '" + programClass1.getLocationName() + "' '" + fieldInfo.toDisplayString() + "' : '" + fieldInfo2.toDisplayString() + "'"
        };
        ZKMAssert.assertTrue(fieldInfo2 == null, strings);
        FieldInfo fieldInfo3 = (FieldInfo) this.fieldsByClassNameDesc.putValue(programClass1.getClassName(), sourceName, fieldInfo.getDescriptor(), fieldInfo);
        strings = new String[]{
                fieldInfo3 == null
                        ? ""
                        : "Duplicate field (3) '" + programClass1.getLocationName() + "' '" + fieldInfo.toDisplayString() + "' : '" + fieldInfo3.toDisplayString() + "'"
        };
        ZKMAssert.assertTrue(fieldInfo3 == null, strings);
    }

    public void resetClassReferences(ClassFileBase[] classFileBases, ScriptEnvironment scriptEnvironment1,
            boolean flag) throws ZKMException, IOException {
        for (int i = 0; i < classFileBases.length; i++) {
            ClassFileBase classFileBase = classFileBases[i];
            boolean flag2 = flag;
            ClassRepository classRepository2 = this;
            ScriptEnvironment scriptEnvironment2 = scriptEnvironment1;
            classFileBase.updateMethodReferences(scriptEnvironment2, classRepository2, flag2);
            if (classFileBase.hasVersionedVariants()) {
                Iterator iterator = classFileBase.getVersionedVariants().iterator();

                while (iterator.hasNext()) {
                    ClassFileBase classFileBase1 = (ClassFileBase) iterator.next();
                    flag2 = flag;
                    classRepository2 = this;
                    scriptEnvironment2 = scriptEnvironment1;
                    classFileBase1.updateMethodReferences(scriptEnvironment2, classRepository2, flag2);
                }
            }
        }
    }

    @Override
    public final boolean implementsAnnotatedInterfaceByOriginalName(String text, String text2,
            ASTComplexAnnotationSpecifier complexAnnotationSpecifier) throws ZKMException, IOException {
        try {
            boolean flag = text2.indexOf(42) != -1;
            return this.implementsAnnotatedInterfaceOriginal(text, text2, flag, complexAnnotationSpecifier);
        } catch (StackOverflowError stackOverflowError) {
            String text3 = "reporting corrupt inheritance heirarchy";
            ClassFileBase classFileBase = this.classResolver.getClassFile(text, text3);
            throw new CorruptHierarchyException(
                    stackOverflowError.getMessage() + " : Class " + classFileBase.getDisplayLocationName() + " has corrupt hierarchy (D)", stackOverflowError
            );
        }
    }

    public void removeStringRefsFrom(TwoKeyMap twoKeyMap, Set set1) {
        SnapshotEnumeration snapshotEnumeration = new SnapshotEnumeration(twoKeyMap.keys());

        while (snapshotEnumeration.hasMoreElements()) {
            Object context = snapshotEnumeration.nextElement();
            Map map1 = twoKeyMap.getInnerMap(context);
            CollectionSnapshotEnumeration collectionSnapshotEnumeration = new CollectionSnapshotEnumeration(map1.keySet());

            while (collectionSnapshotEnumeration.hasMoreElements()) {
                TrackedValue trackedValue = (TrackedValue) collectionSnapshotEnumeration.nextElement();
                if (trackedValue instanceof StringConstantNameRef) {
                    ResolvedStringConstant resolvedStringConstant = ((StringConstantNameRef) trackedValue).getStringConstant();
                    if (set1.contains(resolvedStringConstant)) {
                        twoKeyMap.removeValue(context, trackedValue);
                    }
                }
            }
        }
    }

    public final RootPackageNode getRootPackageNode() {
        return this.rootPackageNode;
    }

    public Set getMethodHandleTargets() {
        return this.methodHandleTargets;
    }

    public boolean isModuleInfoFile(InputFileLocation inputFileLocation) {
        String name = inputFileLocation.getName();
        String text;
        if (inputFileLocation.isPlainFile()) {
            text = name.substring(name.lastIndexOf(ZKMFileUtils.FILE_SEPARATOR) + 1);
            if (!ZKMFileUtils.caseSensitiveFileSystem) {
                text = text.toLowerCase();
            }
        } else {
            text = name.substring(name.lastIndexOf("/") + 1);
        }

        return text.equals("module-info.class");
    }

    public boolean extendsAnnotatedClass(String text, String text2, boolean flag,
            ASTComplexAnnotationSpecifier complexAnnotationSpecifier) throws ZKMException, IOException {
        if (text.equals("java/lang/Object")) {
            return false;
        } else if (text.equals(text2)) {
            return false;
        } else {
            String superclassName = this.getSuperclassName(text);
            if (!flag && superclassName.equals(text2)) {
                return complexAnnotationSpecifier.matchesAnyAnnotation(this.getClassAnnotations(superclassName, null, false));
            } else if (flag
                    && ZKMStringUtils.matchesWildcard(superclassName, text2)
                    && complexAnnotationSpecifier.matchesAnyAnnotation(this.getClassAnnotations(superclassName, null, false))) {
                return true;
            } else {
                return superclassName.equals("java/lang/Object") ? false : this.extendsAnnotatedClass(superclassName, text2, flag, complexAnnotationSpecifier);
            }
        }
    }

    public boolean isLongConstantsEncrypted() {
        return this.longConstantsEncrypted;
    }

    public void markIntegerConstantsEncrypted() {
        this.integerConstantsEncrypted = true;
    }

    public boolean isClasspathChanged() {
        return this.classpathChanged;
    }

    public final synchronized void obfuscate(ChangeLogInputFile[] changeLogInputFiles, boolean flag,
            PrintWriter printWriter, String text, String text2, List list1, List list2, List list3, List list4,
            List list5, List list6, List list7, List list8, List list9, List list10, List list11, List list12,
            List list13, List list14, List list15, List list16, List list17, List list18, List list19, List list20,
            List list21, List list22, List list23, boolean flag2, String text3, boolean flag3, boolean flag4,
            boolean flag5, boolean flag6, boolean flag7, boolean flag8, int value, int value2, int bc, int bd, int be,
            int bf, int bg, int bh, int bi, int bj, boolean flag9, String text4, int bk, int bm, String text5,
            String text6, int bn, boolean flag10, String text7, boolean flag11, boolean flag12, boolean flag13,
            MixedCaseNamesMode mixedCaseNamesMode1, boolean flag14, boolean flag15, int bo, String text8,
            Integer integer, String text9, String text10, String text11, String text12, boolean flag16,
            MessageReporter messageReporter1, DialogCallback dialogCallback1,
            ScriptEnvironment scriptEnvironment1) throws ZKMException, IOException {
        if (text11 != null && text11.length() > 0) {
            this.newFieldNames = ObfuscationEngine.readNameListFile(text11, "newFieldNameFile", scriptEnvironment1);
        }

        if (text12 != null && text12.length() > 0) {
            this.newMethodNames = ObfuscationEngine.readNameListFile(text12, "newMethodNameFile", scriptEnvironment1);
        }

        new ObfuscationEngine(
                this,
                this.programClasses,
                this.moduleInfoClasses,
                this.rootPackageNode,
                this.statusHolder,
                changeLogInputFiles,
                flag,
                printWriter,
                text,
                text2,
                list1,
                list2,
                list3,
                list4,
                list5,
                list6,
                list7,
                list8,
                list9,
                list10,
                list11,
                list12,
                list13,
                list14,
                list15,
                list16,
                list17,
                list18,
                list19,
                list20,
                list21,
                list22,
                list23,
                flag2,
                text3,
                flag3,
                flag4,
                flag5,
                flag6,
                flag7,
                flag8,
                value,
                value2,
                bc,
                bd,
                be,
                bf,
                bg,
                bh,
                bi,
                bj,
                flag9,
                text4,
                bk,
                bm,
                text5,
                text6,
                this.autoReflectionLookupClass,
                this.autoReflectionMap,
                this.autoReflectionHandledClasses,
                bn,
                flag10,
                text7,
                this.referenceLookupClass,
                this.referenceObfuscationMap,
                this.referenceObfuscatedClasses,
                flag11,
                flag12,
                flag13,
                mixedCaseNamesMode1,
                flag14,
                flag15,
                bo,
                text8,
                integer,
                text9,
                text10,
                this.newFieldNames,
                this.newMethodNames,
                flag16,
                new ReadOnlyMultiMapView(this.classesByArchive),
                this.methodKeyTriple,
                this.methodKeyMap,
                this.parameterChangedClasses,
                this.manifestEntryMethods,
                messageReporter1,
                dialogCallback1,
                scriptEnvironment1
        );
    }

    public final void reindexRenamedField(ProgramClass programClass1, FieldInfo fieldInfo, String text) {
        String sourceName = fieldInfo.getSourceName();
        String descriptor = fieldInfo.getDescriptor();
        String className = programClass1.getClassName();
        FieldInfo fieldInfo1 = (FieldInfo) this.fieldsByName.removeValue(text, programClass1, fieldInfo);
        fieldInfo1 = (FieldInfo) this.fieldsByName.putValue(sourceName, programClass1, fieldInfo, fieldInfo);
        fieldInfo1 = (FieldInfo) this.fieldsByClassNameDesc.removeValue(className, text, descriptor);
        fieldInfo1 = (FieldInfo) this.fieldsByClassNameDesc.putValue(className, sourceName, descriptor, fieldInfo);
        fieldInfo1 = (FieldInfo) this.fieldsBySignature.removeValue(new FieldSignature(text, fieldInfo.getDescriptor()), programClass1);
        fieldInfo1 = (FieldInfo) this.fieldsBySignature.putValue(fieldInfo.getSignature(), programClass1, fieldInfo);
    }

    @Override
    public boolean isHierarchyMarked() {
        return this.methodNamesObfuscated;
    }

    @Override
    public final boolean isSubclassByOriginalName(String text, String text2) throws ZKMException, IOException {
        try {
            boolean flag = text2.indexOf(42) != -1;
            return this.isSubclassOfOriginal(text, text2, flag);
        } catch (StackOverflowError stackOverflowError) {
            ClassFileBase classFileBase = this.classResolver
                    .getClassFile((String) ZKMUtils.mapOrSelf(text, this.originalToCurrentName), "reporting corrupt inheritance hierarchy");
            throw new CorruptHierarchyException(
                    stackOverflowError.getMessage() + " : Class " + classFileBase.getDisplayLocationName() + " has corrupt inheritance hierarchy (C) '" + text + "'",
                    stackOverflowError
            );
        }
    }

    @Override
    public final FieldInfo findField(String text, String text2, String text3) {
        String text4 = text3;
        ThreeKeyConcurrentMap threeKeyConcurrentMap;
        if (!ConstantPoolEntry.isFieldDescriptor(text4)) {
            text4 = ConstantPoolEntry.toDescriptor(text4);
            threeKeyConcurrentMap = this.fieldsByClassNameDesc;
        } else {
            threeKeyConcurrentMap = this.fieldsByClassNameDesc;
        }

        return (FieldInfo) threeKeyConcurrentMap.getValue(text, text2, text4);
    }

    public final Enumeration enumerateHierarchyNodes() {
        return this.classHierarchy.enumerateOrderedNodes();
    }

    public ReadOnlyMultiMap getFieldSignatureChanges() {
        return new ReadOnlyMultiMap(this.fieldSignatureChanges);
    }

    public synchronized void renameFieldPrefix(String text, String text2) throws ZKMException, IOException {
        String text3 = FieldInfo.toIndefiniteArticleName(text);
        String text4 = FieldInfo.toIndefiniteArticleName(text2);
        Enumeration enumeration = this.fieldsByName.keys();
        HashMap hashMap = ZKMUtils.createHashMap();
        TwoKeyMap twoKeyMap = new TwoKeyMap();

        while (enumeration.hasMoreElements()) {
            String text5 = (String) enumeration.nextElement();
            if (text5.startsWith(text3)) {
                Enumeration enumeration1 = this.fieldsByName.getTwoKeyMap(text5).keys();

                while (enumeration1.hasMoreElements()) {
                    ProgramClass programClass1 = (ProgramClass) enumeration1.nextElement();
                    if (!hashMap.containsKey(programClass1)) {
                        programClass1.renameFieldsWithPrefix(text3, text4, twoKeyMap, this);
                        hashMap.put(programClass1, programClass1);
                    }
                }
            }
        }

        int index = 0;
        int index2 = index;

        for (ProgramClass[] programClass2 = this.programClasses; index2 < programClass2.length; programClass2 = this.programClasses) {
            this.programClasses[index].updateFieldReferences((ScriptEnvironment) null, this);
            index2 = ++index;
        }
    }

    public void trim(TrimOptions trimOptions1, List list1, List list2, List list3, List list4, PrintWriter printWriter,
            MessageReporter messageReporter1, DialogCallback dialogCallback1,
            OperationStatusCallback operationStatusCallback,
            ScriptEnvironment scriptEnvironment1) throws ZKMException, IOException {
        if (this.classpathChanged) {
            messageReporter1.reportFatalError(
                    "FATAL ERROR:", "Classpath has been changed but the classes have not been reopened. You must reopen the classes. (B)"
            );
        } else if (!this.hasProgramClasses()) {
            messageReporter1.reportInfo("TRIM MESSAGE:", "No classes opened other than module-info.class so no classes, fields or methods were trimmed.");
        } else {
            this.statusHolder.setValue("Performing trim analysis");

            try {
                FixedClassesExclusionSet fixedClassesExclusionSet1 = null;
                if (list4 != null && list4.size() > 0) {
                    fixedClassesExclusionSet1 = new FixedClassesExclusionSet(this, list4, scriptEnvironment1);
                    scriptEnvironment1.setFixedClassesExclusionSet(fixedClassesExclusionSet1);
                }

                ExistingSerializedClassesHandler existingSerializedClassesHandler = null;
                if (list3 != null && list3.size() > 0) {
                    existingSerializedClassesHandler = new ExistingSerializedClassesHandler(this, list3, scriptEnvironment1, fixedClassesExclusionSet1, null);
                }

                TrimProcessor trimProcessor1 = new TrimProcessor(
                        this,
                        this.classHierarchy,
                        list1,
                        list2,
                        trimOptions1,
                        scriptEnvironment1,
                        this.reflectionTargetsByCaller,
                        existingSerializedClassesHandler,
                        fixedClassesExclusionSet1
                );
                int index = 0;
                int bg = 0;

                for (ProgramClass[] programClass12 = this.programClasses; bg < programClass12.length; programClass12 = this.programClasses) {
                    ProgramClass programClass1 = this.programClasses[index];
                    if (fixedClassesExclusionSet1 == null || !fixedClassesExclusionSet1.isClassExcluded(programClass1)) {
                        programClass1.trimAttributes(trimProcessor1, trimOptions1, scriptEnvironment1, printWriter);
                    }

                    index += 1;
                    bg = index;
                }

                trimProcessor1.performTrim();
                Thread.yield();
                if (!trimProcessor1.hasNoExcludedClasses()) {
                    label466:
                    {
                        ObservableHolder observableHolder;
                        if (trimProcessor1.hasNoIncludedClasses()) {
                            if (trimProcessor1.hasNoIncludedFields()) {
                                if (trimProcessor1.hasNoIncludedMethods()) {
                                    messageReporter1.reportInfo("TRIM MESSAGE:", "No classes, fields or methods were trimmed.");
                                    this.statusHolder.setValue("Trimming unused attributes");
                                    break label466;
                                }

                                observableHolder = this.statusHolder;
                            } else {
                                observableHolder = this.statusHolder;
                            }
                        } else {
                            observableHolder = this.statusHolder;
                        }

                        observableHolder.setValue("Trimming unused classes, fields and methods");
                    }

                    ArrayList arrayList = trimProcessor1.getKeptClassesWithTrimmedFields();

                    for (int i = 0; i < arrayList.size(); i += 1) {
                        ProgramClass programClass2 = (ProgramClass) arrayList.get(i);
                        String className = programClass2.getClassName();
                        EnumerableMap enumerableMap = trimProcessor1.getTrimmedFieldsOfClass(programClass2);
                        programClass2.removeFields(enumerableMap);
                        if (!programClass2.isVersionedVariant()) {
                            Enumeration enumeration = enumerableMap.keys();

                            while (enumeration.hasMoreElements()) {
                                FieldInfo fieldInfo = (FieldInfo) enumeration.nextElement();
                                FieldInfo fieldInfo2 = (FieldInfo) this.fieldsByClassNameDesc.removeValue(className, fieldInfo.getSourceName(), fieldInfo.getDescriptor());
                                this.fieldSignatureChanges.removeValue(programClass2, fieldInfo.getOriginalSignature());
                            }
                        }
                    }

                    ArrayList arrayList1 = trimProcessor1.getKeptClassesWithTrimmedMethods();

                    for (int i = 0; i < arrayList1.size(); i += 1) {
                        ProgramClass programClass4 = (ProgramClass) arrayList1.get(i);
                        EnumerableMap enumerableMap1 = trimProcessor1.getTrimmedMethodsOfClass(programClass4);
                        programClass4.removeMethods(enumerableMap1);
                        if (!programClass4.isVersionedVariant()) {
                            Enumeration enumeration4 = enumerableMap1.keys();

                            while (enumeration4.hasMoreElements()) {
                                MethodInfo methodInfo3 = (MethodInfo) enumeration4.nextElement();
                                MethodInfo methodInfo7 = (MethodInfo) this.methodsByClass.removeValue(programClass4, methodInfo3.getSignature());
                                this.methodsByClassAndNameType.removeValue(programClass4, methodInfo3.getNameTypeSignature(), methodInfo3);
                                this.methodSignatureChanges.removeValue(programClass4, methodInfo3.getOriginalSignature());
                            }
                        }

                        Iterator iterator1 = this.bootstrapMethodHandleTargets.iterator();

                        while (iterator1.hasNext()) {
                            MethodInfo methodInfo4 = (MethodInfo) iterator1.next();
                            if (enumerableMap1.containsKey(methodInfo4)) {
                                iterator1.remove();
                            }
                        }

                        Iterator iterator2 = this.methodHandleTargets.iterator();

                        while (iterator2.hasNext()) {
                            MethodInfo methodInfo1 = (MethodInfo) iterator2.next();
                            if (enumerableMap1.containsKey(methodInfo1)) {
                                iterator2.remove();
                            }
                        }
                    }

                    Enumeration enumeration1 = trimProcessor1.getIncludedClasses();

                    while (enumeration1.hasMoreElements()) {
                        ProgramClass programClass5 = (ProgramClass) enumeration1.nextElement();
                        this.fieldsByClassNameDesc.removeTwoKeyMap(programClass5.getClassName());
                        this.methodsByClass.removeInnerMap(programClass5);
                        this.methodsByClassAndNameType.removeMultimap(programClass5);
                        Map map1 = this.classNameStringRefs.removeInnerMap(programClass5);
                        if (map1 != null) {
                            Iterator iterator4 = map1.keySet().iterator();

                            while (iterator4.hasNext()) {
                                TrackedValue trackedValue = (TrackedValue) iterator4.next();
                                if (trackedValue instanceof StringConstantNameRef) {
                                    StringConstantNameRef stringConstantNameRef = (StringConstantNameRef) trackedValue;
                                    this.classNameStringConstants.remove(stringConstantNameRef.getStringConstant());
                                }
                            }
                        }
                    }

                    Thread.yield();
                    Enumeration enumeration2 = trimProcessor1.enumerateTrimmedFields();

                    while (enumeration2.hasMoreElements()) {
                        FieldInfo fieldInfo1 = (FieldInfo) enumeration2.nextElement();
                        if (!fieldInfo1.getProgramClass().isVersionedVariant()) {
                            FieldInfo fieldInfo3 = (FieldInfo) this.fieldsByName.removeValue(fieldInfo1.getSourceName(), fieldInfo1.getProgramClass(), fieldInfo1);
                            FieldInfo fieldInfo4 = (FieldInfo) this.fieldsBySignature.removeValue(fieldInfo1.getSignature(), fieldInfo1.getProgramClass());
                            this.fieldNameStringRefs.removeInnerMap(fieldInfo1);
                        }
                    }

                    Enumeration enumeration3 = trimProcessor1.enumerateTrimmedMethods();

                    while (enumeration3.hasMoreElements()) {
                        MethodInfo methodInfo2 = (MethodInfo) enumeration3.nextElement();
                        ProgramClass programClass6 = methodInfo2.getOwnerProgramClass();
                        if (!programClass6.isVersionedVariant()) {
                            this.methodDeclaringClasses.removeValue(methodInfo2.getJvmName(), methodInfo2.getSignature(), programClass6);
                            this.methodNameStringRefs.removeInnerMap(methodInfo2);
                            this.reflectionTargetsByCaller.removeKey(methodInfo2);
                            this.reflectionCallSites.removeKey(methodInfo2);
                        }
                    }

                    this.classHierarchy.trimInnerClassesAttributes(trimProcessor1);
                    this.classHierarchy.trimNestAttributes(trimProcessor1);
                    this.classHierarchy.trimPermittedSubclasses(trimProcessor1);
                    ArrayList arrayList2 = new ArrayList(this.programClasses.length);
                    int bf = 0;
                    bg = 0;

                    for (ProgramClass[] programClass10 = this.programClasses; bg < programClass10.length; programClass10 = this.programClasses) {
                        ProgramClass programClass7 = this.programClasses[bf];
                        if (trimProcessor1.isClassOrOuterExcluded(programClass7)) {
                            arrayList2.add(programClass7);
                        } else {
                            String className2 = programClass7.getClassName();
                            String text = (String) this.currentToOriginalName.remove(className2);
                            if (text != null) {
                                String text2 = (String) this.originalToCurrentName.remove(text);
                            }

                            if (this.fieldSignatureChanges != null) {
                                this.fieldSignatureChanges.removeInnerMap(className2);
                            }

                            if (this.methodSignatureChanges != null) {
                                this.methodSignatureChanges.removeInnerMap(className2);
                            }
                        }

                        bf += 1;
                        bg = bf;
                    }

                    Iterator iterator3 = this.bootstrapMethodHandleTargets.iterator();

                    while (iterator3.hasNext()) {
                        MethodInfo methodInfo5 = (MethodInfo) iterator3.next();
                        if (trimProcessor1.isClassIncluded(methodInfo5.getOwnerProgramClass())) {
                            iterator3.remove();
                        }
                    }

                    Iterator iterator5 = this.methodHandleTargets.iterator();

                    while (iterator5.hasNext()) {
                        MethodInfo methodInfo6 = (MethodInfo) iterator5.next();
                        if (trimProcessor1.isClassIncluded(methodInfo6.getOwnerProgramClass())) {
                            iterator5.remove();
                        }
                    }

                    this.programClasses = ((com.zelix.klassmaster.classfile.ProgramClass[]) (arrayList2.toArray(new ProgramClass[arrayList2.size()])));
                    Arrays.sort(this.programClasses);
                    ClassHierarchyNode.disposeAllNodes();
                    this.classHierarchy.build(this.programClasses);
                    this.rootPackageNode.buildFromClasses(this.programClasses);
                    ArrayList arrayList3 = new ArrayList(this.programClasses.length);
                    ProgramClass[] programClass8 = this.programClasses;
                    int index2 = programClass8.length;

                    for (int i = 0; i < index2; i += 1) {
                        ProgramClass programClass3 = programClass8[i];
                        if (!programClass3.isGenerated()) {
                            arrayList3.add(programClass3);
                            if (programClass3.hasVersionedVariants()) {
                                Iterator iterator = programClass3.getVersionedVariants().iterator();

                                while (iterator.hasNext()) {
                                    ClassFileBase classFileBase = (ClassFileBase) iterator.next();
                                    arrayList3.add((ProgramClass) classFileBase);
                                }
                            }
                        }
                    }

                    programClass8 = ((com.zelix.klassmaster.classfile.ProgramClass[]) (arrayList3.toArray(new ProgramClass[arrayList3.size()])));
                    this.autoReflectionHandledClasses.retainValues(programClass8);
                    this.referenceObfuscatedClasses.retainValues(programClass8);
                    this.parameterChangedClasses.retainValues(programClass8);
                    index2 = 0;
                    bg = 0;

                    for (ProgramClass[] programClass11 = this.programClasses; bg < programClass11.length; programClass11 = this.programClasses) {
                        ProgramClass programClass9 = this.programClasses[index2];
                        programClass9.trimUnusedReferences(trimProcessor1);
                        if (programClass9.hasVersionedVariants()) {
                            Iterator iterator6 = programClass9.getVersionedVariants().iterator();

                            while (iterator6.hasNext()) {
                                ClassFileBase classFileBase1 = (ClassFileBase) iterator6.next();
                                ((ProgramClass) classFileBase1).trimUnusedReferences(trimProcessor1);
                            }
                        }

                        index2 += 1;
                        bg = index2;
                    }

                    trimProcessor1.reportTrimmedMembers(printWriter, this, false);
                    ClassMemberSets classMemberSets = scriptEnvironment1.getTrimExclusionMemberSets();
                    classMemberSets.retainAcceptedMembers(trimProcessor1);
                    this.setChanged();
                    this.notifyObservers();
                    return;
                }

                MessageReporter messageReporter2;
                String text3;
                if (operationStatusCallback != null) {
                    operationStatusCallback.setStatus((String) null);
                    messageReporter2 = messageReporter1;
                    text3 = "TRIM ERROR:";
                } else {
                    messageReporter2 = messageReporter1;
                    text3 = "TRIM ERROR:";
                }

                String text4 = "All classes would be trimmed. You must change the trim exclusions to specify all application entry points.";
                String text5 = text3;
                messageReporter2.reportSeriousError(text5, text4);
            } catch (ClassLoadFailureException classLoadFailureException) {
                messageReporter1.reportError("FILE ERROR:", classLoadFailureException.getMessage());
                return;
            } catch (ZKMProcessingException zkmProcessingException) {
                messageReporter1.reportError("SERIOUS ERROR:", zkmProcessingException.getMessage());
                return;
            } finally {
                dialogCallback1.onDialogCancelled();
            }
        }
    }

    private boolean isSubclassOf(String text, String text2, boolean flag) throws ZKMException, IOException {
        if (text.equals("java/lang/Object")) {
            return false;
        }

        if (text2.equals("java/lang/Object")) {
            return true;
        }

        if (text.equals(text2)) {
            return false;
        }

        Boolean boolean1 = (Boolean) this.superclassCache.getValue(text2, text);
        if (boolean1 != null) {
            return boolean1;
        }

        label47:
        {
            String superclassName = this.getSuperclassName(text);
            String text3;
            String text4;
            if (!flag) {
                if (superclassName.equals(text2)) {
                    break label47;
                }

                text3 = superclassName;
                text4 = "java/lang/Object";
            } else {
                if (ZKMStringUtils.matchesWildcard(superclassName, text2)) {
                    break label47;
                }

                text3 = superclassName;
                text4 = "java/lang/Object";
            }

            if (text3.equals(text4)) {
                this.superclassCache.putValue(text2, text, CACHED_FALSE);
                return false;
            }

            boolean subclassOf = this.isSubclassOf(superclassName, text2, flag);
            this.superclassCache.putValue(text2, text, subclassOf ? CACHED_TRUE : CACHED_FALSE);
            return subclassOf;
        }

        this.superclassCache.putValue(text2, text, CACHED_TRUE);
        return true;
    }

    @Override
    public final synchronized Enumeration enumerateClassesDeclaringMethod(MethodSignature methodSignature1) {
        List list1 = this.methodDeclaringClasses.getValues(methodSignature1.getName(), methodSignature1);
        return list1 != null ? Collections.enumeration(list1) : null;
    }

    public void readInputClass(InputFileLocation inputFileLocation, List list1, List list2,
            ListenerRegistry listenerRegistry1, Map map1, Map map2, PairMultiMap pairMultiMap,
            PairMultiMap pairMultiMap1, ThreeKeyMultiMap threeKeyMultiMap, PrintWriter printWriter,
            Runtime runtime1) throws ZKMException, IOException {
        try {
            MutableInt mutableInt = new MutableInt(0);
            ClassFileInputStream classFileInputStream = ClassFileInputStream.fromStream(inputFileLocation.openInputStream(mutableInt), mutableInt.getValue());
            int index = 0;
            boolean flag = false;
            long value = 2000L;
            MutableInt mutableInt1 = new MutableInt();

            do {
                try {
                    if (this.isModuleInfoFile(inputFileLocation)) {
                        boolean versionedEntryPath = false;
                        if (inputFileLocation.isArchiveEntry()) {
                            versionedEntryPath = ArchiveManifest.isVersionedEntryPath(inputFileLocation.getName(), mutableInt1);
                        }

                        ModuleInfoClass moduleInfoClass = new ModuleInfoClass(
                                classFileInputStream, inputFileLocation, this.statusHolder, listenerRegistry1, printWriter, threeKeyMultiMap
                        );
                        String moduleName = moduleInfoClass.getModuleName();
                        if (versionedEntryPath) {
                            pairMultiMap1.addPair(moduleName, moduleInfoClass, integerCache.valueOf(mutableInt1.getValue()));
                        } else {
                            ModuleInfoClass moduleInfoClass1 = ((com.zelix.klassmaster.classfile.ModuleInfoClass) (map2.put(moduleName, moduleInfoClass)));
                            if (moduleInfoClass1 != null) {
                                map2.put(moduleName, moduleInfoClass1);
                                InputFileLocation inputFileLocation1 = moduleInfoClass1.getInputLocation();
                                if (inputFileLocation.isPlainFile() && inputFileLocation1.isPlainFile()) {
                                    throw new ClassFileFormatException(
                                            "Module '"
                                                    + moduleInfoClass.getModuleName()
                                                    + "' found more than once. File "
                                                    + inputFileLocation1.getName()
                                                    + " used. File "
                                                    + inputFileLocation.getName()
                                                    + " ignored."
                                    );
                                }

                                moduleInfoClass1.addInputLocation(inputFileLocation);
                                if (!Arrays.equals(moduleInfoClass.getClassDigest(), moduleInfoClass1.getClassDigest())) {
                                    throw new ClassFileFormatException(
                                            "Multiple versions of module '"
                                                    + moduleInfoClass.getModuleName()
                                                    + "' detected. File "
                                                    + inputFileLocation1.getQualifiedName()
                                                    + " used. File "
                                                    + inputFileLocation.getQualifiedName()
                                                    + " ignored."
                                    );
                                }
                            } else {
                                list2.add(moduleInfoClass);
                            }
                        }

                        if (!inputFileLocation.isArchiveEntry()) {
                            throw new ZKMProcessingException(
                                    "Module '" + moduleInfoClass.getModuleName() + "' not in an archive. : '" + inputFileLocation.getName() + "'"
                            );
                        }
                    } else {
                        boolean versionedEntryPath2 = false;
                        if (inputFileLocation.isArchiveEntry()) {
                            versionedEntryPath2 = ArchiveManifest.isVersionedEntryPath(inputFileLocation.getName(), mutableInt1);
                        }

                        ProgramClass programClass1 = new ProgramClass(
                                classFileInputStream, inputFileLocation, this.statusHolder, listenerRegistry1, printWriter, threeKeyMultiMap
                        );
                        String className = programClass1.getClassName();
                        if (versionedEntryPath2) {
                            pairMultiMap.addPair(className, programClass1, integerCache.valueOf(mutableInt1.getValue()));
                        } else {
                            ProgramClass programClass2 = ((com.zelix.klassmaster.classfile.ProgramClass) (map1.put(className, programClass1)));
                            if (programClass2 != null) {
                                map1.put(className, programClass2);
                                InputFileLocation inputFileLocation2 = programClass2.getInputLocation();
                                if (inputFileLocation.isPlainFile() && inputFileLocation2.isPlainFile()) {
                                    throw new ClassFileFormatException(
                                            "Class "
                                                    + ZKMUtils.slashesToDots(className)
                                                    + " found more than once. File "
                                                    + inputFileLocation2.getName()
                                                    + " used. File "
                                                    + inputFileLocation.getName()
                                                    + " ignored."
                                    );
                                }

                                programClass2.addInputLocation(inputFileLocation);
                                if (!Arrays.equals(programClass1.getClassDigest(), programClass2.getClassDigest())) {
                                    throw new ClassFileFormatException(
                                            "Multiple versions of class "
                                                    + ZKMUtils.slashesToDots(className)
                                                    + " detected. File "
                                                    + inputFileLocation2.getQualifiedName()
                                                    + " used. File "
                                                    + inputFileLocation.getQualifiedName()
                                                    + " ignored."
                                    );
                                }
                            } else {
                                list1.add(programClass1);
                            }
                        }
                    }

                    flag = true;
                } catch (OutOfMemoryError outOfMemoryError) {
                    index++;
                    runtime1.gc();
                    this.statusHolder
                            .setValue("Waiting for garbage collection. Retry " + index + ". " + (runtime1.totalMemory() - runtime1.freeMemory()) + "bytes used.");
                    value *= index;

                    try {
                        Thread.sleep(value);
                    } catch (InterruptedException interruptedException1) {
                        classFileInputStream.reset();
                        continue;
                    }

                    classFileInputStream.reset();
                }
            } while (!flag && index < 2);

            Thread.yield();
            if (!flag) {
                this.statusHolder.setValue("Insufficient Memory");
                throw new ZKMProcessingException("Insufficient Memory to open classes");
            }
        } catch (FileNotFoundException fileNotFoundException) {
            throw new ZKMProcessingException("File not found: " + fileNotFoundException.getMessage());
        } catch (ClassFileFormatException classFileFormatException) {
            printWriter.println("ERROR: " + classFileFormatException.getMessage());
        } catch (IOException iOException) {
            throw new ZKMProcessingException("IOException: " + iOException.getMessage());
        } catch (OutOfMemoryError outOfMemoryError1) {
            runtime1.gc();
            this.statusHolder.setValue("Insufficient Memory (2)");

            try {
                Thread.sleep(2000L);
            } catch (InterruptedException interruptedException) {}

            throw new ZKMProcessingException("Insufficient Memory to open classes");
        }
    }

    @Override
    public final boolean isSubclass(String text, String text2) throws ZKMException, IOException {
        try {
            boolean flag = text2.indexOf(42) != -1;
            return this.isSubclassOf(text, text2, flag);
        } catch (StackOverflowError stackOverflowError) {
            ClassFileBase classFileBase = this.classResolver.getClassFile(text, "reporting corrupt inheritance hierarchy");
            throw new CorruptHierarchyException(
                    stackOverflowError.getMessage() + " : Class " + classFileBase.getDisplayLocationName() + " has corrupt inheritance hierarchy (A)",
                    stackOverflowError
            );
        }
    }

    public final synchronized void renameField(FieldInfo fieldInfo, String name) throws ZKMException, IOException {
        ProgramClass programClass1 = fieldInfo.getProgramClass();
        if (this.fieldsByClassNameDesc.containsKeys(programClass1.getClassName(), name, fieldInfo.getDescriptor())) {
            throw new DuplicateFieldException();
        }

        fieldInfo.setName(name);
        int index = 0;
        int index2 = 0;

        for (ProgramClass[] programClass2 = this.programClasses; index2 < programClass2.length; programClass2 = this.programClasses) {
            this.programClasses[index].updateFieldReferences((ScriptEnvironment) null, this);
            index2 = ++index;
        }

        this.indexFields();
    }

    public void markLongConstantsEncrypted() {
        this.longConstantsEncrypted = true;
    }

    public void checkSharedNameString(Map map1, ResolvedStringConstant resolvedStringConstant, Object triple2,
            String text, ClassFileComponent classFileComponent, HashMap hashMap,
            ScriptEnvironment scriptEnvironment1) throws IOException {
        Triple triple = (Triple) map1.get(resolvedStringConstant);
        if (triple != null) {
            String text2 = (String) triple.getFirst();
            String text3 = (String) triple.getSecond();
            ClassFileComponent classFileComponent1 = (ClassFileComponent) triple.getThird();
            if (!text3.equals(text)) {
                String componentKindName = this.getComponentKindName(classFileComponent1);
                String componentKindName2 = this.getComponentKindName(classFileComponent);
                String text4 = ZKMUtils.slashesToDots((String) ZKMUtils.mapOrSelf(resolvedStringConstant.getOwnerClassName(), hashMap));
                String text5 = (String) ZKMUtils.mapOrSelf(classFileComponent1.getClassName(), hashMap);
                String text6 = (String) ZKMUtils.mapOrSelf(classFileComponent.getClassName(), hashMap);
                String text7 = ZKMUtils.slashesToDots(text5);
                String text8 = ZKMUtils.slashesToDots(text6);
                String locationName = classFileComponent1.getLocationName();
                String locationName2 = classFileComponent.getLocationName();
                StringBuilder stringBuilder = new StringBuilder();
                if (text7.equals(text8)) {
                    if (componentKindName.equals(componentKindName2)) {
                        stringBuilder.append(
                                "The one String '"
                                        + text2
                                        + "' in class '"
                                        + text4
                                        + "' is used to access two different "
                                        + componentKindName
                                        + "s which will be given different names. The "
                                        + componentKindName
                                        + " name '"
                                        + text2
                                        + "' must be excluded from obfuscation in the class '"
                                        + text7
                                        + "' in file '"
                                        + locationName
                                        + "'. (a)"
                        );
                    } else {
                        stringBuilder.append(
                                "The one String '"
                                        + text2
                                        + "' in class '"
                                        + text4
                                        + "' is used to access a "
                                        + componentKindName
                                        + " and a "
                                        + componentKindName2
                                        + " which will be given different names. The "
                                        + componentKindName
                                        + " and "
                                        + componentKindName2
                                        + " names '"
                                        + text2
                                        + "' must be excluded from obfuscation in class '"
                                        + text7
                                        + "' in file '"
                                        + locationName
                                        + "'. (b)"
                        );
                    }
                } else if (componentKindName.equals(componentKindName2)) {
                    stringBuilder.append(
                            "The one String '"
                                    + text2
                                    + "' in class '"
                                    + text4
                                    + "' is used to access two different "
                                    + componentKindName
                                    + "s which will be given different names. The "
                                    + componentKindName
                                    + " name '"
                                    + text2
                                    + "' must be excluded from obfuscation in the classes '"
                                    + text7
                                    + "' and '"
                                    + text8
                                    + "' in files '"
                                    + locationName
                                    + "' and '"
                                    + locationName2
                                    + "'. (c)"
                    );
                } else {
                    stringBuilder.append(
                            "The one String '"
                                    + text2
                                    + "' in class '"
                                    + text4
                                    + "' is used to access a "
                                    + componentKindName
                                    + " and a "
                                    + componentKindName2
                                    + " which will be given different names. The "
                                    + componentKindName
                                    + " name in class '"
                                    + text7
                                    + "' and "
                                    + componentKindName2
                                    + " name in class '"
                                    + text8
                                    + "' must be excluded from obfuscation.  Files names are '"
                                    + locationName
                                    + "' and '"
                                    + locationName2
                                    + "'. (d)"
                    );
                }

                scriptEnvironment1.logSeriousError_v(stringBuilder.toString());
            }

            map1.put(resolvedStringConstant, new Triple(text2, text, classFileComponent));
        } else {
            map1.put(resolvedStringConstant, new Triple(triple2, text, classFileComponent));
        }
    }

    @Override
    public final boolean hasFieldNamed(String text, String text2) {
        return this.fieldsByClassNameDesc.containsKeyPair(text, text2);
    }

    public void updateNameStringConstants(HashMap hashMap, HashMap hashMap1, HashMap hashMap2,
            ScriptEnvironment scriptEnvironment1) throws ZKMException, IOException {
        HashMap hashMap3 = ZKMUtils.createHashMap();
        TwoKeyMap twoKeyMap = new TwoKeyMap();
        Iterator iterator = this.classNameStringRefs.keySet().iterator();

        while (iterator.hasNext()) {
            ClassFileBase classFileBase = (ClassFileBase) iterator.next();
            if (hashMap.containsKey(classFileBase.getClassName())) {
                Map map1 = this.classNameStringRefs.getInnerMap(classFileBase);
                Iterator iterator1 = map1.entrySet().iterator();

                while (iterator1.hasNext()) {
                    Entry entry = (Entry) iterator1.next();
                    TrackedValue trackedValue = (TrackedValue) entry.getKey();
                    if (trackedValue instanceof StringConstantNameRef) {
                        ResolvedStringConstant resolvedStringConstant = ((StringConstantNameRef) trackedValue).getStringConstant();
                        twoKeyMap.putValue(classFileBase, resolvedStringConstant, resolvedStringConstant.getEditableValue());
                        Integer integer = (Integer) entry.getValue();
                        String dottedClassName;
                        ClassRepository classRepository2;
                        HashMap hashMap4;
                        ResolvedStringConstant resolvedStringConstant5;
                        String valueString;
                        if (integer == 0) {
                            dottedClassName = classFileBase.getDottedClassName();
                            classRepository2 = this;
                            hashMap4 = hashMap3;
                            resolvedStringConstant5 = resolvedStringConstant;
                            valueString = resolvedStringConstant.getValueString();
                        } else {
                            StringBuffer stringBuffer = new StringBuffer();
                            stringBuffer.append(ZKMStringUtils.pad("", 76, integer, 91));
                            stringBuffer.append("L");
                            stringBuffer.append(classFileBase.getDottedClassName());
                            stringBuffer.append(";");
                            dottedClassName = stringBuffer.toString();
                            classRepository2 = this;
                            hashMap4 = hashMap3;
                            resolvedStringConstant5 = resolvedStringConstant;
                            valueString = resolvedStringConstant.getValueString();
                        }

                        classRepository2.checkSharedNameString(hashMap4, resolvedStringConstant5, valueString, dottedClassName, classFileBase, hashMap, scriptEnvironment1);
                        resolvedStringConstant.setValueFromString(dottedClassName);
                    }
                }
            }
        }

        EnumerableMap enumerableMap = new EnumerableMap(hashMap2);
        Enumeration enumeration = this.resourceNameStringRefs.keys();

        while (enumeration.hasMoreElements()) {
            String text = (String) enumeration.nextElement();
            boolean flag = text.indexOf(47) == -1;
            String text2 = ZKMUtils.dotsToSlashes(text);
            String text3 = (String) hashMap1.get(text2);
            ClassFileBase classFileBase1 = null;
            if (text3 != null) {
                classFileBase1 = ClassHierarchyNode.findClassFile(text3);
            }

            String packagePath = ClassFileBase.getPackagePath(text2);
            if (packagePath.length() > 0) {
                List list1 = this.resourceNameStringRefs.getValues(text);

                for (int i = 0; i < list1.size(); i++) {
                    TrackedValue trackedValue1 = (TrackedValue) list1.get(i);
                    if (trackedValue1 instanceof StringConstantNameRef) {
                        ResolvedStringConstant resolvedStringConstant1 = ((StringConstantNameRef) trackedValue1).getStringConstant();
                        String valueFromString = ResourcePathTranslator.renameResourceParentPath(text2, enumerableMap);
                        if (classFileBase1 != null
                                && classFileBase1.isProgramClass()
                                && twoKeyMap.containsKeys((ProgramClass) classFileBase1, resolvedStringConstant1)
                                && !classFileBase1.getClassName().equals(ZKMUtils.dotsToSlashes(valueFromString))) {
                            scriptEnvironment1.logSeriousError_v(
                                    "The one String '"
                                            + (String) twoKeyMap.getValue((ProgramClass) classFileBase1, resolvedStringConstant1)
                                            + "' is used to access both a resource and the class '"
                                            + classFileBase1.getDottedClassName()
                                            + "'.  The class is renamed but the resource cannot be renamed. The class name must be excluded from obfuscation."
                            );
                        }

                        if (!valueFromString.equals(text2)) {
                            if (flag) {
                                valueFromString = ZKMUtils.slashesToDots(valueFromString);
                            }

                            resolvedStringConstant1.setValueFromString(valueFromString);
                        }
                    }
                }
            }
        }

        Enumeration enumeration1 = this.packageNameStringRefs.keys();

        while (enumeration1.hasMoreElements()) {
            String text4 = (String) enumeration1.nextElement();
            if (hashMap2.containsKey(text4)) {
                Map map2 = this.packageNameStringRefs.getInnerMap(text4);
                Iterator iterator2 = map2.keySet().iterator();

                while (iterator2.hasNext()) {
                    TrackedValue trackedValue2 = (TrackedValue) iterator2.next();
                    if (trackedValue2 instanceof StringConstantNameRef) {
                        ResolvedStringConstant resolvedStringConstant2 = ((StringConstantNameRef) trackedValue2).getStringConstant();
                        String text5 = (String) hashMap2.get(text4);
                        String valueFromString2 = ZKMUtils.slashesToDots(text5);
                        resolvedStringConstant2.setValueFromString(valueFromString2);
                    }
                }
            }
        }

        Enumeration enumeration2 = this.fieldNameStringRefs.keys();

        while (enumeration2.hasMoreElements()) {
            AbstractFieldInfo abstractFieldInfo = (AbstractFieldInfo) enumeration2.nextElement();
            Map map3 = this.fieldNameStringRefs.getInnerMap(abstractFieldInfo);
            Iterator iterator3 = map3.keySet().iterator();

            while (iterator3.hasNext()) {
                TrackedValue trackedValue3 = (TrackedValue) iterator3.next();
                if (trackedValue3 instanceof StringConstantNameRef) {
                    ResolvedStringConstant resolvedStringConstant3 = ((StringConstantNameRef) trackedValue3).getStringConstant();
                    if (!abstractFieldInfo.getSourceName().equals(resolvedStringConstant3.getEditableValue())) {
                        this.checkSharedNameString(
                                hashMap3,
                                resolvedStringConstant3,
                                resolvedStringConstant3.getValueString(),
                                abstractFieldInfo.getSourceName(),
                                abstractFieldInfo,
                                hashMap,
                                scriptEnvironment1
                        );
                        resolvedStringConstant3.setValueFromString(abstractFieldInfo.getSourceName());
                    } else {
                        this.checkSharedNameString(
                                hashMap3,
                                resolvedStringConstant3,
                                resolvedStringConstant3.getValueString(),
                                abstractFieldInfo.getSourceName(),
                                abstractFieldInfo,
                                hashMap,
                                scriptEnvironment1
                        );
                    }
                }
            }
        }

        Enumeration enumeration3 = this.methodNameStringRefs.keys();

        while (enumeration3.hasMoreElements()) {
            AbstractMethodInfo abstractMethodInfo = (AbstractMethodInfo) enumeration3.nextElement();
            Map map4 = this.methodNameStringRefs.getInnerMap(abstractMethodInfo);
            Iterator iterator4 = map4.keySet().iterator();

            while (iterator4.hasNext()) {
                TrackedValue trackedValue4 = (TrackedValue) iterator4.next();
                if (trackedValue4 instanceof StringConstantNameRef) {
                    StringConstantNameRef stringConstantNameRef = (StringConstantNameRef) trackedValue4;
                    ResolvedStringConstant resolvedStringConstant4 = stringConstantNameRef.getStringConstant();
                    if (stringConstantNameRef.isFullSignature()) {
                        if (!abstractMethodInfo.getNameAndDescriptor().equals(resolvedStringConstant4.getEditableValue())) {
                            resolvedStringConstant4.setValueFromString(abstractMethodInfo.getNameAndDescriptor());
                        }
                    } else if (stringConstantNameRef.hasAccessorPrefix()) {
                        String accessorPrefix = stringConstantNameRef.getAccessorPrefix();
                        String jvmName = abstractMethodInfo.getJvmName();
                        if (jvmName.startsWith(accessorPrefix) && jvmName.length() > accessorPrefix.length()) {
                            String valueFromString3 = MethodSignature.toPropertyName(abstractMethodInfo.getJvmName(), accessorPrefix);
                            resolvedStringConstant4.setValueFromString(valueFromString3);
                        } else {
                            scriptEnvironment1.logWarning(
                                    "Could not update property '"
                                            + resolvedStringConstant4.getValueString()
                                            + "' to reflect method '"
                                            + abstractMethodInfo.getOriginalNameWithParameters()
                                            + "' in class '"
                                            + abstractMethodInfo.getDottedClassName()
                                            + "' which has been renamed to '"
                                            + abstractMethodInfo.getSourceName()
                                            + "'"
                            );
                        }
                    } else if (!abstractMethodInfo.getJvmName().equals(resolvedStringConstant4.getEditableValue())) {
                        this.checkSharedNameString(
                                hashMap3,
                                resolvedStringConstant4,
                                resolvedStringConstant4.getValueString(),
                                abstractMethodInfo.getJvmName(),
                                abstractMethodInfo,
                                hashMap,
                                scriptEnvironment1
                        );
                        resolvedStringConstant4.setValueFromString(abstractMethodInfo.getJvmName());
                    } else {
                        this.checkSharedNameString(
                                hashMap3,
                                resolvedStringConstant4,
                                resolvedStringConstant4.getValueString(),
                                abstractMethodInfo.getJvmName(),
                                abstractMethodInfo,
                                hashMap,
                                scriptEnvironment1
                        );
                    }
                }
            }
        }
    }

    public boolean isParametersObfuscated() {
        return this.parametersObfuscated;
    }

    public void analyzeClassCode(NestedMultiMap nestedMultiMap, NestedMultiMap nestedMultiMap1,
            NestedMultiMap nestedMultiMap2, PrintWriter printWriter, MutableInt mutableInt, boolean flag,
            MessageReporter messageReporter1) throws ZKMException, IOException {
        HashSet hashSet = ZKMUtils.createHashSet();
        HashMap hashMap = ZKMUtils.createHashMap();
        int index = 0;
        int bc = 0;

        for (ProgramClass[] programClass3 = this.programClasses; bc < programClass3.length; programClass3 = this.programClasses) {
            this.programClasses[index].findReflectionApiCalls(hashSet, hashMap, this, messageReporter1);
            if (this.programClasses[index].hasVersionedVariants()) {
                Iterator iterator = this.programClasses[index].getVersionedVariants().iterator();

                while (iterator.hasNext()) {
                    ClassFileBase classFileBase = (ClassFileBase) iterator.next();
                    ((ProgramClass) classFileBase).findReflectionApiCalls(hashSet, hashMap, this, messageReporter1);
                }
            }

            bc = ++index;
        }

        Map map1 = Collections.unmodifiableMap(hashMap);
        HashMap hashMap3 = ZKMUtils.createHashMap();
        HashMap hashMap4 = ZKMUtils.createHashMap();
        HashMap hashMap1 = ZKMUtils.createHashMap();
        HashMap hashMap2 = ZKMUtils.createHashMap();
        SoftReferenceMap softReferenceMap = new SoftReferenceMap("GC");
        String text = ZKMStringUtils.pad("", 76, 4, 32);
        CommonSuperTypeResolver commonSuperTypeResolver1 = new CommonSuperTypeResolver(this, this.classResolver);
        ArrayList arrayList = new ArrayList();
        int index2 = 0;
        bc = 0;

        for (ProgramClass[] programClass2 = this.programClasses; bc < programClass2.length; programClass2 = this.programClasses) {
            ProgramClass programClass1 = this.programClasses[index2];
            programClass1.reportReflectionApiCalls(
                    hashSet,
                    map1,
                    nestedMultiMap,
                    this.classpathLoader,
                    nestedMultiMap1,
                    nestedMultiMap2,
                    printWriter,
                    mutableInt,
                    this,
                    commonSuperTypeResolver1,
                    text,
                    hashMap3,
                    hashMap4,
                    hashMap1,
                    hashMap2,
                    softReferenceMap,
                    this.classNameStringRefs,
                    this.resourceNameStringRefs,
                    this.fieldNameStringRefs,
                    this.methodNameStringRefs,
                    this.packageNameStringRefs,
                    this.classNameStringConstants,
                    this.reflectionTargetsByCaller,
                    messageReporter1,
                    arrayList,
                    flag
            );
            if ((HiddenOptionFlags.TRANSLATE_KOTLIN || HiddenOptionFlags.TRANSLATE_KOTLIN_METADATA)
                    && programClass1.isFinal()
                    && this.isSubclass(programClass1.getClassName(), "kotlin/jvm/internal/CallableReference")) {
                this.registerKotlinCallableReference(programClass1);
                if (programClass1.hasVersionedVariants()) {
                    Iterator iterator1 = programClass1.getVersionedVariants().iterator();

                    while (iterator1.hasNext()) {
                        ClassFileBase classFileBase1 = (ClassFileBase) iterator1.next();
                        this.registerKotlinCallableReference((ProgramClass) classFileBase1);
                    }
                }
            }

            if (programClass1.hasVersionedVariants()) {
                Iterator iterator3 = programClass1.getVersionedVariants().iterator();

                while (iterator3.hasNext()) {
                    ClassFileBase classFileBase2 = (ClassFileBase) iterator3.next();
                    ((ProgramClass) classFileBase2)
                            .reportReflectionApiCalls(
                                    hashSet,
                                    map1,
                                    nestedMultiMap,
                                    this.classpathLoader,
                                    nestedMultiMap1,
                                    nestedMultiMap2,
                                    printWriter,
                                    mutableInt,
                                    this,
                                    commonSuperTypeResolver1,
                                    text,
                                    hashMap3,
                                    hashMap4,
                                    hashMap1,
                                    hashMap2,
                                    softReferenceMap,
                                    this.classNameStringRefs,
                                    this.resourceNameStringRefs,
                                    this.fieldNameStringRefs,
                                    this.methodNameStringRefs,
                                    this.packageNameStringRefs,
                                    this.classNameStringConstants,
                                    this.reflectionTargetsByCaller,
                                    messageReporter1,
                                    arrayList,
                                    flag
                            );
                }
            }

            bc = ++index2;
        }

        Iterator iterator2 = arrayList.iterator();

        while (iterator2.hasNext()) {
            ReflectionCallSite reflectionCallSite = (ReflectionCallSite) iterator2.next();
            this.reflectionCallSites.addValue((MethodInfo) reflectionCallSite.getMethodBytecode().getMethod(), reflectionCallSite);
        }
    }

    public List getSuperclasses(String text) throws ZKMException, IOException {
        ArrayList arrayList = new ArrayList();
        String text2 = "Searching for superclasses of '" + text + "'";
        ClassFileBase classFileBase = this.classResolver.getClassFile(text, text2);
        String superclassName = classFileBase.getSuperclassName();

        try {
            do {
                ClassFileBase classFileBase1 = this.classResolver.getClassFile(superclassName, text2);
                arrayList.add(classFileBase1);
                superclassName = classFileBase1.getSuperclassName();
            } while (superclassName != null);

            return arrayList;
        } catch (StackOverflowError stackOverflowError) {
            throw new CorruptHierarchyException(
                    stackOverflowError.getMessage() + " : Class " + classFileBase.getDisplayLocationName() + " has corrupt inheritance hierarchy (D)",
                    stackOverflowError
            );
        }
    }

    public void removeNameStringRefs(Set set1) {
        if (set1 != null && set1.size() > 0) {
            this.removeStringRefsFrom(this.classNameStringRefs, set1);
            SnapshotEnumeration snapshotEnumeration = new SnapshotEnumeration(this.resourceNameStringRefs.keys());

            while (snapshotEnumeration.hasMoreElements()) {
                String text = (String) snapshotEnumeration.nextElement();
                List list1 = this.resourceNameStringRefs.getValues(text);

                for (int i = 0; i < list1.size(); i++) {
                    TrackedValue trackedValue = (TrackedValue) list1.get(i);
                    if (trackedValue instanceof StringConstantNameRef) {
                        ResolvedStringConstant resolvedStringConstant = ((StringConstantNameRef) trackedValue).getStringConstant();
                        if (set1.contains(resolvedStringConstant)) {
                            this.resourceNameStringRefs.removeValue(text, trackedValue);
                        }
                    }
                }
            }

            this.removeStringRefsFrom(this.packageNameStringRefs, set1);
            this.removeStringRefsFrom(this.fieldNameStringRefs, set1);
            this.removeStringRefsFrom(this.methodNameStringRefs, set1);
        }
    }

    @Override
    public final boolean implementsAnnotatedInterface(String text, String text2,
            ASTComplexAnnotationSpecifier complexAnnotationSpecifier) throws ZKMException, IOException {
        try {
            boolean flag = text2.indexOf(42) != -1;
            return this.implementsAnnotatedInterface(text, text2, flag, complexAnnotationSpecifier);
        } catch (StackOverflowError stackOverflowError) {
            String text3 = "reporting corrupt inheritance heirarchy";
            ClassFileBase classFileBase = this.classResolver.getClassFile(text, text3);
            throw new CorruptHierarchyException(
                    stackOverflowError.getMessage() + " : Class " + classFileBase.getDisplayLocationName() + " has corrupt hierarchy (B)", stackOverflowError
            );
        }
    }

    @Override
    public String lookupNewClassName(Object context) {
        return (String) this.currentToOriginalName.get(context);
    }

    @Override
    public List getNewMethodNames() {
        return this.newMethodNames;
    }

    public final ClasspathClassLoader getClasspathLoader() {
        return this.classpathLoader;
    }

    public Map getResourceReferencedFields() {
        return this.resourceReferencedFields;
    }

    public void snapshotPreRenameCaches() {
        if (!this.classNamesChanged) {
            this.preRenameSuperclassCache = this.superclassCache.deepCopy();
            this.preRenameInterfaceCache = this.interfaceCache.deepCopy();
            this.preRenameAnnotationCache = this.annotationCache.deepCopy();
            this.classNamesChanged = true;
        }

        this.clearHierarchyCaches();
    }

    public InputFileLocation[] getYamlFileLocations() {
        InputFileLocation[] inputFileLocations = new InputFileLocation[this.yamlFileLocations.length];
        System.arraycopy(this.yamlFileLocations, 0, inputFileLocations, 0, this.yamlFileLocations.length);
        return inputFileLocations;
    }

    public KlassMaster getApplication() {
        return this.application;
    }

    @Override
    public boolean hasOriginalNameCaches() {
        return this.classNamesChanged;
    }

    @Override
    public final synchronized Enumeration enumerateFieldsNamed(String text) {
        TwoKeyMap twoKeyMap = this.fieldsByName.getTwoKeyMap(text);
        return twoKeyMap != null ? twoKeyMap.keys() : null;
    }

    @Override
    public final synchronized Enumeration enumerateMethodSignaturesNamed(String text) {
        ListMultimap listMultimap = this.methodDeclaringClasses.getMultimap(text);
        return listMultimap != null ? listMultimap.allValues() : null;
    }

    public void loadObjectMethods() throws ZKMException, IOException {
        try {
            for (AbstractMethodInfo abstractMethodInfo : this.classResolver.getClassFile("java/lang/Object").getDeclaredMethods()) {
                this.objectMethods.put(abstractMethodInfo.getSignature(), abstractMethodInfo);
            }
        } catch (ClassFileLoadException classFileLoadException) {
            ZKMAssert.assertTrue(
                    false, new String[]{"Could not find java/lang/Object" + (this.classpath != null ? " in '" + this.classpath.getClasspath() + "'" : "") + "."}
            );
        }
    }

    public void recordMethodSignatureChanges(ClassFileBase[] classFileBases) {
        this.methodSignatureChanges = new TwoKeyMap();

        for (ClassFileBase classFileBase : classFileBases) {
            for (AbstractMethodInfo abstractMethodInfo : classFileBase.getDeclaredMethods()) {
                this.methodSignatureChanges.putValue(classFileBase, abstractMethodInfo.getOriginalSignature(), abstractMethodInfo.getSignature());
            }
        }
    }

    public final void applyNameChanges(ClassFileBase[] classFileBases, ClassFileBase[] classFileBases1, int value,
            int value2, HashMap hashMap, HashMap hashMap1,
            MessageReporter messageReporter1) throws ZKMException, IOException {
        if (classFileBases != null) {
            for (int i = 0; i < classFileBases.length; i++) {
                ClassFileBase classFileBase = classFileBases[i];
                classFileBase.remapClassNames(value, value2, hashMap, this.classNameStringConstants, this.resourceFileNames, hashMap1, messageReporter1);
                if (classFileBase.hasVersionedVariants()) {
                    Iterator iterator = classFileBase.getVersionedVariants().iterator();

                    while (iterator.hasNext()) {
                        ((ClassFileBase) iterator.next())
                                .remapClassNames(value, value2, hashMap, this.classNameStringConstants, this.resourceFileNames, hashMap1, messageReporter1);
                    }
                }
            }
        }

        if (classFileBases1 != null) {
            for (int i = 0; i < classFileBases1.length; i++) {
                classFileBases1[i].remapClassNames(value, value2, hashMap, this.classNameStringConstants, this.resourceFileNames, hashMap1, messageReporter1);
            }
        }
    }

    public void indexArchiveResourceFiles() throws ZKMProcessingException {
        int index = 0;
        int index2 = 0;

        for (SourceArchive[] sourceArchives1 = this.sourceArchives; index2 < sourceArchives1.length; sourceArchives1 = this.sourceArchives) {
            SourceArchive sourceArchive1 = this.sourceArchives[index];
            if (this.skippedArchives == null || !this.skippedArchives.contains(sourceArchive1)) {
                ArchiveZipFile archiveZipFile = null;
                boolean flag = false;

                try {
                    flag = true;
                    archiveZipFile = new ArchiveZipFile(sourceArchive1.getFilePath());
                    Enumeration<? extends ZipEntry> enumeration = archiveZipFile.entries();

                    while (enumeration.hasMoreElements()) {
                        ZipEntry zipEntry1 = (ZipEntry) enumeration.nextElement();
                        if (!zipEntry1.isDirectory()) {
                            String name = zipEntry1.getName();
                            if (!name.endsWith(".class")) {
                                this.resourceFileNames.add(name);
                                if (ZKMFileUtils.isXmlFileName(name)) {
                                    this.resourceFileIndex.addArchiveEntry(name, sourceArchive1);
                                }
                            }
                        }
                    }

                    flag = false;
                } catch (IOException iOException2) {
                    StringBuffer stringBuffer = new StringBuffer();
                    stringBuffer.append("'" + sourceArchive1.getFilePath() + "' ");
                    if (!sourceArchive1.getFilePath().equals(sourceArchive1.getQualifiedPath())) {
                        stringBuffer.append(": \"" + sourceArchive1.getQualifiedPath() + "\" ");
                    }

                    stringBuffer.append(iOException2.toString());
                    throw new ZKMProcessingException(stringBuffer.toString());
                } finally {
                    if (flag) {
                        if (archiveZipFile != null) {
                            try {
                                com.zelix.klassmaster.util.ZKMUtils.<java.io.IOException>mayThrow();
                                archiveZipFile.close();
                            } catch (IOException iOException) {}
                        }
                    }
                }

                try {
                    com.zelix.klassmaster.util.ZKMUtils.<java.io.IOException>mayThrow();
                    archiveZipFile.close();
                } catch (IOException iOException1) {}
            }

            index2 = ++index;
        }

        List list1 = ZKMFileUtils.getExtraXmlFilePatterns();
        if (list1 != null) {
            Iterator iterator = list1.iterator();

            while (iterator.hasNext()) {
                String text = (String) iterator.next();
                if (text.indexOf("*") != 0) {
                    throw new ZKMProcessingException(
                            "All elements in 'ZKM_EXTRA_XML_FILE_TYPES' System property must start with the '*' wildcard. : '"
                                    + text
                                    + "' : '"
                                    + HiddenOptionFlags.EXTRA_XML_FILE_TYPES
                                    + "'"
                    );
                }
            }
        }
    }

    @Override
    public final MethodInfo[] findMatchingMethods(ProgramClass programClass1,
            FieldNameTypeSignature fieldNameTypeSignature) {
        MethodInfo[] methodInfos = null;
        if (fieldNameTypeSignature.hasReturnType()) {
            MethodSignature methodSignature1 = new MethodSignature(fieldNameTypeSignature);
            MethodInfo methodInfo1 = (MethodInfo) this.methodsByClass.getValue(programClass1, methodSignature1);
            if (methodInfo1 != null) {
                methodInfos = new MethodInfo[]{methodInfo1};
            }
        }

        List list1 = this.methodsByClassAndNameType.getValues(programClass1, fieldNameTypeSignature);
        if (list1 != null) {
            methodInfos = new MethodInfo[list1.size()];
            methodInfos = ((com.zelix.klassmaster.classfile.MethodInfo[]) (list1.toArray(methodInfos)));
        }

        return methodInfos;
    }

    public boolean isVerbose() {
        return this.verbose;
    }

    public final boolean isOpenedWithoutErrors() {
        return this.openErrorMessage == null;
    }

    public Set getBootstrapMethodHandleTargets() {
        return this.bootstrapMethodHandleTargets;
    }

    public void removeMethodCalls(List list1, List list2,
            ScriptEnvironment scriptEnvironment1) throws ZKMException, IOException {
        this.statusHolder.setValue("Performing remove method call analysis");
        ListMultimap listMultimap = new ListMultimap();

        for (ProgramClass programClass1 : this.programClasses) {
            programClass1.collectMethodCallSites(listMultimap);
        }

        new CommonSuperTypeResolver(this, this.classResolver);
        RemoveMethodCallsHandler removeMethodCallsHandler = new RemoveMethodCallsHandler(this, listMultimap, list1, list2, scriptEnvironment1);
        SetMultiMap setMultiMap = new SetMultiMap();
        Iterator iterator1 = listMultimap.entrySet().iterator();

        while (iterator1.hasNext()) {
            Entry entry = (Entry) iterator1.next();
            AbstractMethodInfo abstractMethodInfo = (AbstractMethodInfo) entry.getKey();
            Iterator iterator = ((List) entry.getValue()).iterator();

            while (iterator.hasNext()) {
                MethodBytecode methodBytecode1 = (MethodBytecode) iterator.next();
                if (removeMethodCallsHandler.shouldRemoveCall(abstractMethodInfo, methodBytecode1)) {
                    setMultiMap.addValue(methodBytecode1, abstractMethodInfo);
                }
            }
        }

        if (setMultiMap.isEmpty()) {
            scriptEnvironment1.logWarning("Remove Method Calls : No methods matched for removal.", true);
        } else {
            iterator1 = setMultiMap.entrySet().iterator();

            while (iterator1.hasNext()) {
                Entry entry1 = (Entry) iterator1.next();
                MethodBytecode methodBytecode2 = (MethodBytecode) entry1.getKey();
                methodBytecode2.removeMethodCalls((Set) entry1.getValue(), scriptEnvironment1);
            }
        }
    }

    public void analyzeMethodStacks(CommonSuperTypeResolver commonSuperTypeResolver1,
            ScriptEnvironment scriptEnvironment1) throws ZKMException, IOException {
        ProgramClass[] programClass1 = this.programClasses;
        int count = programClass1.length;

        for (int i = 0; i < count; i++) {
            programClass1[i].analyzeMethodFlows(commonSuperTypeResolver1, this, scriptEnvironment1);
        }
    }

    public boolean implementsInterfaceOriginal(String text, String text2, boolean flag) throws ZKMException, IOException {
        if (text.equals("java/lang/Object")) {
            return false;
        }

        Boolean boolean1 = (Boolean) this.preRenameInterfaceCache.getValue(text2, text);
        if (boolean1 != null) {
            return boolean1;
        }

        ObservableHolder observableHolder = new ObservableHolder();
        Enumeration enumeration = this.getOriginalInterfaceNames(text, observableHolder);

        TwoKeyMap twoKeyMap;
        while (true) {
            if (!enumeration.hasMoreElements()) {
                String originalSuperclassName = this.getOriginalSuperclassName(text);
                boolean flag2 = this.implementsInterfaceOriginal(originalSuperclassName, text2, flag);
                this.preRenameInterfaceCache.putValue(text2, text, flag2 ? CACHED_TRUE : CACHED_FALSE);
                return flag2;
            }

            String text3 = (String) enumeration.nextElement();
            String hierarchyGapMessage;
            if (HiddenOptionFlags.TEST_HIERARCHY
                    && (
                    hierarchyGapMessage = ClassHierarchyNode.getHierarchyGapMessage(
                            (ClassFileBase) observableHolder.getValue(),
                            this.classResolver.getClassFile((String) ZKMUtils.mapOrSelf(text3, this.originalToCurrentName)),
                            2
                    )
            )
                    != null) {
                throw new ZKMRuntimeException(hierarchyGapMessage);
            }

            if (!flag) {
                if (text3.equals(text2)) {
                    twoKeyMap = this.preRenameInterfaceCache;
                    break;
                }
            } else if (ZKMStringUtils.matchesWildcard(text3, text2)) {
                twoKeyMap = this.preRenameInterfaceCache;
                break;
            }

            boolean flag3 = this.implementsInterfaceOriginal(text3, text2, flag);
            if (flag3) {
                this.preRenameInterfaceCache.putValue(text2, text, CACHED_TRUE);
                return true;
            }
        }

        twoKeyMap.putValue(text2, text, CACHED_TRUE);
        return true;
    }

    public void refreshClassReferences(ClassFileBase[] classFileBases,
            ScriptEnvironment scriptEnvironment1) throws ZKMException, IOException {
        for (int i = 0; i < classFileBases.length; i++) {
            ClassFileBase classFileBase = classFileBases[i];
            classFileBase.updateFieldReferences(scriptEnvironment1, this);
            if (classFileBase.hasVersionedVariants()) {
                Iterator iterator = classFileBase.getVersionedVariants().iterator();

                while (iterator.hasNext()) {
                    ((ClassFileBase) iterator.next()).updateFieldReferences(scriptEnvironment1, this);
                }
            }
        }
    }

    public InputFileLocation[] getPropertiesFileLocations() {
        InputFileLocation[] inputFileLocations = new InputFileLocation[this.propertiesFileLocations.length];
        System.arraycopy(this.propertiesFileLocations, 0, inputFileLocations, 0, this.propertiesFileLocations.length);
        return inputFileLocations;
    }

    public final int getTotalClassCount() {
        int value = 0;
        if (this.programClasses != null) {
            value = this.programClasses.length;
        }

        if (this.moduleInfoClasses != null) {
            value += this.moduleInfoClasses.length;
        }

        return value;
    }

    public HashMap findJ2meClasses() throws ZKMException, IOException {
        HashMap hashMap = ZKMUtils.createHashMap();
        int count = this.programClasses.length;
        HashMap hashMap1 = ZKMUtils.createHashMap(ZKMUtils.getPrimeCapacity(this.sourceArchives.length));
        int index = 0;
        int be = 0;

        for (SourceArchive[] sourceArchives1 = this.sourceArchives; be < sourceArchives1.length; sourceArchives1 = this.sourceArchives) {
            SourceArchive sourceArchive1 = this.sourceArchives[index];
            if (this.skippedArchives == null || !this.skippedArchives.contains(sourceArchive1)) {
                try {
                    if (sourceArchive1.isCldc10()) {
                        hashMap1.put(sourceArchive1, cldc10ArchiveMarker);
                    } else if (sourceArchive1.hasMicroEditionConfiguration()) {
                        hashMap1.put(sourceArchive1, cldcArchiveMarker);
                    }
                } catch (ZKMException zkmException) {
                    throw new ZKMProcessingException(zkmException.getMessage());
                }
            }

            be = ++index;
        }

        boolean flag = false;

        for (int i = 0; i < count; i++) {
            try {
                if (this.isSubclass(this.programClasses[i].getClassName(), "javax/microedition/midlet/MIDlet")) {
                    Enumeration enumeration = this.programClasses[i].enumerateInputLocations();

                    while (enumeration.hasMoreElements()) {
                        InputFileLocation inputFileLocation = (InputFileLocation) enumeration.nextElement();
                        SourceArchive sourceArchive2 = inputFileLocation.getSourceArchive();
                        if (sourceArchive2 != null) {
                            if (!hashMap1.containsKey(sourceArchive2)) {
                                hashMap1.put(sourceArchive2, cldc10ArchiveMarker);
                            }
                        } else {
                            flag = true;
                        }
                    }
                }
            } catch (ZKMClassNotFoundException zkmClassNotFoundException) {} catch (ClassFileLoadException classFileLoadException) {}
        }

        for (int i = 0; i < count; i++) {
            boolean flag2 = false;
            boolean flag3 = true;
            boolean flag4 = false;
            Enumeration enumeration1 = this.programClasses[i].enumerateInputLocations();

            while (enumeration1.hasMoreElements()) {
                SourceArchive sourceArchive3 = ((InputFileLocation) enumeration1.nextElement()).getSourceArchive();
                if (sourceArchive3 != null) {
                    Integer integer = (Integer) hashMap1.get(sourceArchive3);
                    if (integer != null) {
                        flag2 = true;
                        if (integer.equals(cldc10ArchiveMarker)) {
                            flag3 = false;
                        }
                    }
                } else {
                    flag4 = true;
                }
            }

            if (flag4 && flag && !flag2) {
                flag2 = true;
                flag3 = false;
            }

            if (flag2) {
                hashMap.put(this.programClasses[i], flag3 ? Boolean.TRUE : Boolean.FALSE);
            }
        }

        return hashMap;
    }

    public boolean implementsAnnotatedInterface(String text, String text2, boolean flag,
            ASTComplexAnnotationSpecifier complexAnnotationSpecifier) throws ZKMException, IOException {
        if (text.equals("java/lang/Object")) {
            return false;
        }

        ObservableHolder observableHolder = new ObservableHolder();
        Enumeration enumeration = this.getInterfaceNames(text, observableHolder);

        while (enumeration.hasMoreElements()) {
            String text3 = (String) enumeration.nextElement();
            String hierarchyGapMessage;
            if (HiddenOptionFlags.TEST_HIERARCHY
                    && (hierarchyGapMessage = ClassHierarchyNode.getHierarchyGapMessage((ClassFileBase) observableHolder.getValue(), this.classResolver.getClassFile(text3), 2))
                    != null) {
                throw new ZKMRuntimeException(hierarchyGapMessage);
            }

            if (!flag && text3.equals(text2)) {
                return complexAnnotationSpecifier.matchesAnyAnnotation(this.getClassAnnotations(text3, null, false));
            }

            if (flag
                    && ZKMStringUtils.matchesWildcard(text3, text2)
                    && complexAnnotationSpecifier.matchesAnyAnnotation(this.getClassAnnotations(text3, null, false))) {
                return true;
            }

            boolean flag2 = this.implementsAnnotatedInterface(text3, text2, flag, complexAnnotationSpecifier);
            if (flag2) {
                return true;
            }
        }

        String superclassName = this.getSuperclassName(text);
        return this.implementsAnnotatedInterface(superclassName, text2, flag, complexAnnotationSpecifier);
    }

    @Override
    public final void registerMethod(MethodInfo methodInfo1, ProgramClass programClass1) {
        MethodSignature methodSignature1 = methodInfo1.getSignature();
        this.methodDeclaringClasses.addValue(methodInfo1.getJvmName(), methodSignature1, programClass1);
        MethodInfo methodInfo2 = (MethodInfo) this.methodsByClass.putValue(programClass1, methodSignature1, methodInfo1);
        if (methodInfo2 != null) {
            ZKMAssert.assertTrue(
                    false,
                    new String[]{
                            "Duplicate method in class '"
                                    + programClass1.getDottedClassName()
                                    + "' opened from "
                                    + programClass1.getLocationName()
                                    + " - "
                                    + methodSignature1
                                    + " : "
                                    + methodInfo2.getSignature().toDeclarationString()
                                    + ""
                    }
            );
        }

        this.methodsByClassAndNameType.addValue(programClass1, methodSignature1.getNameTypeSignature(), methodInfo1);
    }

    public List getReflectedClasses(Object context) {
        ArrayList arrayList = new ArrayList();
        List list1 = this.reflectionTargetsByCaller.getValues(context);
        if (list1 != null) {
            Iterator iterator = list1.iterator();

            while (iterator.hasNext()) {
                ClassFileComponent classFileComponent = (ClassFileComponent) iterator.next();
                if (classFileComponent instanceof ProgramClass && ((ProgramClass) classFileComponent).isProgramClass()) {
                    arrayList.add((ProgramClass) classFileComponent);
                }
            }
        }

        return arrayList;
    }

    @Override
    public Set getClassAnnotations(String text, Integer integer, boolean flag) throws ZKMException, IOException {
        Boolean boolean1 = flag;
        Integer integer1 = integer;
        String text2 = text;
        return this.getClassAnnotations(true, text2, integer1, boolean1);
    }

    @Override
    public final FieldInfo[] findFieldsByName(String text, String text2) {
        Map map1 = this.fieldsByClassNameDesc.getInnerMap(text, text2);
        if (map1 == null) {
            return null;
        }

        FieldInfo[] fieldInfos = new FieldInfo[map1.size()];
        int index = 0;
        Iterator iterator = map1.values().iterator();

        while (iterator.hasNext()) {
            fieldInfos[index++] = (FieldInfo) iterator.next();
        }

        return fieldInfos;
    }

    public Enumeration getInterfaceNames(String text,
            ObservableHolder observableHolder) throws ZKMException, IOException {
        ClassFileBase classFileBase;
        String[] strings;
        label24:
        {
            ClassHierarchyNode classHierarchyNode = ClassHierarchyNode.findNode(text);
            ClasspathClassLoader classpathClassLoader1;
            if (classHierarchyNode != null) {
                if (!classHierarchyNode.hasNoClassFile()) {
                    classFileBase = classHierarchyNode.getClassFile();
                    strings = classHierarchyNode.getInterfaceNames();
                    break label24;
                }

                classpathClassLoader1 = this.classpathLoader;
            } else {
                classpathClassLoader1 = this.classpathLoader;
            }

            classFileBase = classpathClassLoader1.getClassFile(text);
            strings = classFileBase.getInterfaceNames();
        }

        for (String text2 : strings) {
            this.interfaceCache.putValue(text2, text, CACHED_TRUE);
        }

        observableHolder.setValue(classFileBase);
        return new ArrayEnumeration(strings);
    }

    public void setPropertiesSaveFiles(HashMap hashMap) {
        this.propertiesSaveFiles = hashMap;
    }

    @Override
    public boolean isHierarchySealed() {
        return this.fieldNamesObfuscated;
    }

    public List readInputClasses(InputFileLocation[] inputFileLocations, List list1, Runtime runtime1,
            PrintWriter printWriter, PrintWriter printWriter1,
            PrintWriter printWriter2) throws ZKMException, IOException {
        ThreeKeyMultiMap threeKeyMultiMap = new ThreeKeyMultiMap(4, 3, 100, HiddenOptionFlags.USE_PARALLEL);
        Vector vector = new Vector(inputFileLocations.length);
        AbstractMap abstractMap = HiddenOptionFlags.USE_PARALLEL
                ? new ConcurrentHashMap(ZKMUtils.getPrimeCapacity(inputFileLocations.length))
                : ZKMUtils.createHashMap(ZKMUtils.getPrimeCapacity(inputFileLocations.length));
        PairMultiMap pairMultiMap = new PairMultiMap(HiddenOptionFlags.USE_PARALLEL);
        PairMultiMap pairMultiMap1 = new PairMultiMap(HiddenOptionFlags.USE_PARALLEL);
        AbstractMap abstractMap1 = HiddenOptionFlags.USE_PARALLEL ? new ConcurrentHashMap() : ZKMUtils.createHashMap();
        ListenerRegistry listenerRegistry1 = new ListenerRegistry(HiddenOptionFlags.USE_PARALLEL);
        List<InputFileLocation> list2 = Arrays.asList(inputFileLocations);
        if (HiddenOptionFlags.USE_PARALLEL && HiddenOptionFlags.PROCESSOR_COUNT >= 2) {
            Vector vector1 = new Vector();
            list2.parallelStream()
                    .forEach(
                            inputFileLocation1 -> {
                                try {
                                    try {
                                        this.readInputClass(
                                                inputFileLocation1,
                                                vector,
                                                list1,
                                                listenerRegistry1,
                                                abstractMap,
                                                abstractMap1,
                                                pairMultiMap,
                                                pairMultiMap1,
                                                threeKeyMultiMap,
                                                printWriter,
                                                runtime1
                                        );
                                    } catch (ZKMProcessingException zkmProcessingException) {
                                        vector1.add(zkmProcessingException);
                                    }
                                } catch (Throwable throwable) {
                                    throw ZKMUtils.<RuntimeException>sneakyThrow(throwable);
                                }
                            }
                    );
            if (!vector1.isEmpty()) {
                throw (ZKMProcessingException) vector1.get(0);
            }
        } else {
            Iterator iterator = list2.iterator();

            while (iterator.hasNext()) {
                InputFileLocation inputFileLocation = (InputFileLocation) iterator.next();
                this.readInputClass(
                        inputFileLocation,
                        vector,
                        list1,
                        listenerRegistry1,
                        abstractMap,
                        abstractMap1,
                        pairMultiMap,
                        pairMultiMap1,
                        threeKeyMultiMap,
                        printWriter,
                        runtime1
                );
            }
        }

        if (!pairMultiMap.isEmpty()) {
            this.resolveMultiReleaseClasses(vector, abstractMap, pairMultiMap, printWriter, printWriter2);
        }

        if (!pairMultiMap1.isEmpty()) {
            this.resolveMultiReleaseModules(list1, abstractMap1, pairMultiMap1, printWriter, printWriter2);
        }

        for (int i = 0; i < inputFileLocations.length; i++) {
            inputFileLocations[i].releaseResources();
        }

        this.analyzeUnknownAttributes(threeKeyMultiMap);
        return vector;
    }

    public void applyMethodRenamesToVersions(ClassFileBase[] classFileBases,
            TwoKeyMap twoKeyMap) throws ZKMException, IOException {
        for (int i = 0; i < classFileBases.length; i++) {
            ClassFileBase classFileBase = classFileBases[i];
            if (classFileBase.hasVersionedVariants()) {
                classFileBase.applyMethodRenames(twoKeyMap);
            }
        }
    }

    public void setXmlSaveFiles(HashMap hashMap) {
        this.xmlSaveFiles = hashMap;
    }

    @Override
    public final FieldInfo[] findFieldsBySignature(Object context) {
        Map map1 = this.fieldsBySignature.getInnerMap(context);
        if (map1 == null) {
            return null;
        }

        FieldInfo[] fieldInfos = new FieldInfo[map1.size()];
        int index = 0;
        Iterator iterator = map1.values().iterator();

        while (iterator.hasNext()) {
            FieldInfo fieldInfo = (FieldInfo) iterator.next();
            fieldInfos[index++] = fieldInfo;
        }

        return fieldInfos;
    }

    public final boolean hasNoClassesOpened() {
        return this.programClasses == null || this.programClasses.length == 0 && (this.moduleInfoClasses == null || this.moduleInfoClasses.length == 0);
    }

    public Set getAnnotations(boolean flag, String text, Integer integer) throws ZKMException, IOException {
        try {
            if (this.annotationCache.containsKey(text)) {
                return new LinkedHashSet(this.annotationCache.getValues(text));
            }

            LinkedHashSet linkedHashSet = new LinkedHashSet(13);
            String text2 = "analyzing the annotations of class '" + ZKMUtils.slashesToDots(text) + "'";
            this.collectAnnotations(flag, text, integer, linkedHashSet, false, text2);
            this.annotationCache.putValueSet(text, linkedHashSet);
            return linkedHashSet;
        } catch (StackOverflowError stackOverflowError) {
            String text3 = "reporting corrupt inheritance hierarchy";
            ClassFileBase classFileBase = this.classResolver.getClassFile(text, text3);
            throw new CorruptHierarchyException(
                    stackOverflowError.getMessage() + " : Class " + classFileBase.getDisplayLocationName() + " has corrupt hierarchy (C)", stackOverflowError
            );
        }
    }

    public void recordClassDigests(Object context, int value, int value2) throws ZKMException, IOException {
        String name = context.getClass().getName();
        Set set1 = this.classDigests;
        ClasspathClassLoader classpathClassLoader1 = this.selfClassLoader;
        Boolean boolean1 = false;
        collectClassDigests(name, value, value2, set1, classpathClassLoader1, (List) null, boolean1);
    }

    public String getOriginalSuperclassName(String text) throws ZKMException, IOException {
        String originalClassName;
        ClassFileBase classFileBase;
        label27:
        {
            ClassHierarchyNode classHierarchyNode = ClassHierarchyNode.findNode((String) ZKMUtils.mapOrSelf(text, this.originalToCurrentName));
            ClasspathClassLoader classpathClassLoader1;
            if (classHierarchyNode != null) {
                if (!classHierarchyNode.hasNoClassFile()) {
                    classFileBase = classHierarchyNode.getClassFile();
                    ClassHierarchyNode classHierarchyNode1 = classHierarchyNode.getSuperclassNode();
                    originalClassName = classHierarchyNode1.getOriginalClassName();
                    break label27;
                }

                classpathClassLoader1 = this.classpathLoader;
            } else {
                classpathClassLoader1 = this.classpathLoader;
            }

            classFileBase = classpathClassLoader1.getClassFile(text);
            originalClassName = classFileBase.getSuperclassName();
        }

        TwoKeyMap twoKeyMap;
        if (HiddenOptionFlags.TEST_HIERARCHY) {
            if (!classFileBase.isGenerated()) {
                String hierarchyGapMessage;
                if ((
                        hierarchyGapMessage = ClassHierarchyNode.getHierarchyGapMessage(
                                classFileBase, this.classResolver.getClassFile((String) ZKMUtils.mapOrSelf(originalClassName, this.originalToCurrentName)), 1
                        )
                )
                        != null) {
                    throw new ZKMRuntimeException(hierarchyGapMessage);
                }

                twoKeyMap = this.preRenameSuperclassCache;
            } else {
                twoKeyMap = this.preRenameSuperclassCache;
            }
        } else {
            twoKeyMap = this.preRenameSuperclassCache;
        }

        twoKeyMap.putValue(originalClassName, text, CACHED_TRUE);
        return originalClassName;
    }

    public final synchronized void saveAll(int value, boolean flag, boolean flag2, String text, File file1,
            MessageReporter messageReporter1, ScriptEnvironment scriptEnvironment1,
            DialogCallback dialogCallback1) throws ZKMException, IOException {
        scriptEnvironment1.getMessageCount();
        scriptEnvironment1.getWarningCount();
        scriptEnvironment1.getErrorCount();
        scriptEnvironment1.getSeriousErrorCount();
        scriptEnvironment1.clearLoggedMessages();
        CommonSuperTypeResolver commonSuperTypeResolver1 = new CommonSuperTypeResolver(this, this.classResolver);
        int value2 = this.autoReflectionHandledClasses.getKeyCount() + this.referenceObfuscatedClasses.getKeyCount() + this.parameterChangedClasses.getKeyCount();
        IndexedValueRelation indexedValueRelation = new IndexedValueRelation((IndexedValueRelation) this.autoReflectionHandledClasses, value2);
        indexedValueRelation.mergeFrom((IndexedValueRelation) this.referenceObfuscatedClasses);
        indexedValueRelation.mergeFrom((IndexedValueRelation) this.parameterChangedClasses);
        new ClassArchiveSaver(
                this.programClasses,
                this.moduleInfoClasses,
                this.sourceArchives,
                this.skippedArchives,
                this.skippedClassFiles,
                this.skippedXmlFiles,
                this.skippedYamlFiles,
                this.skippedPropertiesFiles,
                this.filteredOutFiles,
                this.jadFileArchives,
                this.xmlFileLocations,
                this.yamlFileLocations,
                this.propertiesFileLocations,
                this.archiveSaveFiles,
                this.jadSaveFiles,
                this.xmlSaveFiles,
                this.yamlSaveFiles,
                this.propertiesSaveFiles,
                this.getCumulativeNameMap(),
                this.getOriginalToCurrentNameMap(),
                this.getCurrentToOriginalNameMap(),
                this.getFieldSignatureChanges(),
                this.getMethodSignatureChanges(),
                this,
                file1,
                value,
                flag,
                flag2,
                text,
                messageReporter1,
                scriptEnvironment1,
                commonSuperTypeResolver1,
                scriptEnvironment1.getFixedClassesExclusionSet(),
                indexedValueRelation,
                this.resourceFileIndex,
                this.statusHolder
        );
        dialogCallback1.onDialogCancelled();
    }

    public boolean implementsAnnotatedInterfaceOriginal(String text, String text2, boolean flag,
            ASTComplexAnnotationSpecifier complexAnnotationSpecifier) throws ZKMException, IOException {
        if (text.equals("java/lang/Object")) {
            return false;
        }

        ObservableHolder observableHolder = new ObservableHolder();
        Enumeration enumeration = this.getOriginalInterfaceNames(text, observableHolder);

        while (enumeration.hasMoreElements()) {
            String text3 = (String) enumeration.nextElement();
            String hierarchyGapMessage;
            if (HiddenOptionFlags.TEST_HIERARCHY
                    && (
                    hierarchyGapMessage = ClassHierarchyNode.getHierarchyGapMessage(
                            (ClassFileBase) observableHolder.getValue(),
                            this.classResolver.getClassFile((String) ZKMUtils.mapOrSelf(text3, this.originalToCurrentName)),
                            2
                    )
            )
                    != null) {
                throw new ZKMRuntimeException(hierarchyGapMessage);
            }

            if (!flag && text3.equals(text2)) {
                return complexAnnotationSpecifier.matchesAnyAnnotation(this.getClassAnnotations(text3, null, true));
            }

            if (flag
                    && ZKMStringUtils.matchesWildcard(text3, text2)
                    && complexAnnotationSpecifier.matchesAnyAnnotation(this.getClassAnnotations(text3, null, true))) {
                return true;
            }

            boolean flag2 = this.implementsAnnotatedInterfaceOriginal(text3, text2, flag, complexAnnotationSpecifier);
            if (flag2) {
                return true;
            }
        }

        String originalSuperclassName = this.getOriginalSuperclassName(text);
        return this.implementsAnnotatedInterfaceOriginal(originalSuperclassName, text2, flag, complexAnnotationSpecifier);
    }

    @Override
    public final boolean declaresMethod(MethodSignature methodSignature1, ProgramClass programClass1) {
        return this.methodsByClass.containsKeys(programClass1, methodSignature1);
    }

    public boolean markParametersObfuscated() {
        this.parametersObfuscated = true;
        return true;
    }

    public void markFieldNamesObfuscated() {
        this.fieldNamesObfuscated = true;
    }

    public ListMultimap getReflectionCallSites() {
        return this.reflectionCallSites;
    }

    public boolean extendsAnnotatedClassOriginal(String text, String text2, boolean flag,
            ASTComplexAnnotationSpecifier complexAnnotationSpecifier) throws ZKMException, IOException {
        if (text.equals("java/lang/Object")) {
            return false;
        } else if (text.equals(text2)) {
            return false;
        } else {
            String originalSuperclassName = this.getOriginalSuperclassName(text);
            if (!flag && originalSuperclassName.equals(text2)) {
                return complexAnnotationSpecifier.matchesAnyAnnotation(this.getClassAnnotations(originalSuperclassName, null, true));
            } else if (flag
                    && ZKMStringUtils.matchesWildcard(originalSuperclassName, text2)
                    && complexAnnotationSpecifier.matchesAnyAnnotation(this.getClassAnnotations(originalSuperclassName, null, true))) {
                return true;
            } else {
                return originalSuperclassName.equals("java/lang/Object") ? false : this.extendsAnnotatedClassOriginal(originalSuperclassName, text2, flag, complexAnnotationSpecifier);
            }
        }
    }

    public Set getClassDigests() {
        return this.classDigests;
    }

    public InputFileLocation[] getXmlFileLocations() {
        InputFileLocation[] inputFileLocations = new InputFileLocation[this.xmlFileLocations.length];
        System.arraycopy(this.xmlFileLocations, 0, inputFileLocations, 0, this.xmlFileLocations.length);
        return inputFileLocations;
    }

    @Override
    public Set getClassAnnotations(Object context, String text, Integer integer,
            boolean flag) throws ZKMException, IOException {
        boolean flag2 = (Boolean) context;
        Set set1;
        if (flag && HiddenOptionFlags.MATCH_ORIGINAL_NAMES && this.hasOriginalNameCaches()) {
            String text2 = (String) ZKMUtils.mapOrSelf(text, this.currentToOriginalName);
            set1 = this.getOriginalAnnotations(flag2, text, text2, integer);
        } else {
            set1 = this.getAnnotations(flag2, text, integer);
        }

        return set1;
    }

    public Set getInputRootDirectories() throws ZKMClassNotFoundException {
        HashSet hashSet = ZKMUtils.createHashSet();
        if (this.sourceArchives != null) {
            int index = 0;
            int be = 0;

            for (SourceArchive[] sourceArchives1 = this.sourceArchives; be < sourceArchives1.length; sourceArchives1 = this.sourceArchives) {
                if (this.skippedArchives == null || !this.skippedArchives.contains(this.sourceArchives[index])) {
                    String name = this.sourceArchives[index].getName();
                    File file1 = new File(name);
                    File file2 = file1.getParentFile();
                    if (file2 != null) {
                        hashSet.add(file2);
                    }
                }

                be = ++index;
            }
        }

        int bc = 0;
        int bd = 0;

        for (ProgramClass[] programClass2 = this.programClasses; bd < programClass2.length; programClass2 = this.programClasses) {
            ProgramClass programClass1 = this.programClasses[bc];
            if (!programClass1.isGenerated()) {
                Enumeration enumeration = this.programClasses[bc].enumerateInputLocations();

                while (enumeration.hasMoreElements()) {
                    InputFileLocation inputFileLocation = (InputFileLocation) enumeration.nextElement();
                    if (inputFileLocation.isPlainFile()) {
                        File file3 = inputFileLocation.getFile().getParentFile();
                        if (file3 != null) {
                            String absolutePath = file3.getAbsolutePath();
                            if (absolutePath.endsWith(File.separator) && absolutePath.length() > 1) {
                                absolutePath = absolutePath.substring(0, absolutePath.length() - 1);
                            }

                            String packagePath = programClass1.getPackagePath();
                            if (packagePath.length() == 0) {
                                hashSet.add(file3);
                            } else {
                                packagePath = packagePath.replace('/', File.separatorChar);
                                int index2 = absolutePath.indexOf(packagePath);
                                if (index2 > -1) {
                                    String text = absolutePath.substring(0, index2);
                                    hashSet.add(new File(text));
                                }
                            }
                        }
                    }
                }
            }

            bd = ++bc;
        }

        return hashSet;
    }

    public boolean hasReflectionCallSites() {
        return this.reflectionCallSites.getKeyCount() > 0;
    }

    public EnumerableMap getCumulativeNameMap() {
        return this.cumulativeNameMapping.getMappingCopy();
    }

    private boolean implementsInterface(String text, String text2, boolean flag) throws ZKMException, IOException {
        if (text.equals("java/lang/Object")) {
            return false;
        }

        Boolean boolean1 = (Boolean) this.interfaceCache.getValue(text2, text);
        if (boolean1 != null) {
            return boolean1;
        }

        ObservableHolder observableHolder = new ObservableHolder();
        Enumeration enumeration = this.getInterfaceNames(text, observableHolder);

        while (enumeration.hasMoreElements()) {
            String text3 = (String) enumeration.nextElement();
            String hierarchyGapMessage;
            if (HiddenOptionFlags.TEST_HIERARCHY
                    && (hierarchyGapMessage = ClassHierarchyNode.getHierarchyGapMessage((ClassFileBase) observableHolder.getValue(), this.classResolver.getClassFile(text3), 2))
                    != null) {
                throw new ZKMRuntimeException(hierarchyGapMessage);
            }

            if (!flag ? text3.equals(text2) : ZKMStringUtils.matchesWildcard(text3, text2)) {
                this.interfaceCache.putValue(text2, text, CACHED_TRUE);
                return true;
            }

            boolean flag2 = this.implementsInterface(text3, text2, flag);
            if (flag2) {
                this.interfaceCache.putValue(text2, text, CACHED_TRUE);
                return true;
            }
        }

        String superclassName = this.getSuperclassName(text);
        boolean flag3 = this.implementsInterface(superclassName, text2, flag);
        this.interfaceCache.putValue(text2, text, flag3 ? CACHED_TRUE : CACHED_FALSE);
        return flag3;
    }

    public final boolean isOpened() {
        return this.programClasses != null;
    }

    public EnumerableMap getOriginalToCurrentNameMap() {
        return new EnumerableMap(this.originalToCurrentName);
    }

    public void setJadSaveFiles(HashMap hashMap) {
        this.jadSaveFiles = hashMap;
    }

    public void clearHierarchyCaches() {
        this.superclassCache.clear();
        this.interfaceCache.clear();
        this.annotationCache.clear();
    }

    @Override
    public final Enumeration enumerateProgramClasses() {
        return new ArrayEnumeration(this.programClasses);
    }

    @Override
    public final boolean containsField(FieldSignature fieldSignature, ProgramClass programClass1) {
        return this.fieldsBySignature.containsKeys(fieldSignature, programClass1);
    }

    public TwoKeyMap getXmlReferencedMethods() {
        return this.xmlReferencedMethods;
    }

    public final ModuleInfoClass[] getModuleInfoClasses() {
        ModuleInfoClass[] moduleInfoClass = new ModuleInfoClass[this.moduleInfoClasses.length];
        System.arraycopy(this.moduleInfoClasses, 0, moduleInfoClass, 0, this.moduleInfoClasses.length);
        return moduleInfoClass;
    }

    public ClassHierarchy getClassHierarchy() {
        return this.classHierarchy;
    }

    public String getOpenErrorMessage() {
        return this.openErrorMessage;
    }

    public void recordNameChanges(ClassFileBase[] classFileBases) {
        this.originalToCurrentName = ZKMUtils.createHashMap();
        this.fieldSignatureChanges = new TwoKeyMap();
        this.methodSignatureChanges = new TwoKeyMap();

        for (ClassFileBase classFileBase : classFileBases) {
            String originalClassName = classFileBase.getOriginalClassName();
            String className = classFileBase.getClassName();
            this.originalToCurrentName.put(originalClassName, className);

            for (AbstractFieldInfo abstractFieldInfo : classFileBase.getFields()) {
                this.fieldSignatureChanges.putValue(classFileBase, abstractFieldInfo.getOriginalSignature(), abstractFieldInfo.getSignature());
            }

            for (AbstractMethodInfo abstractMethodInfo : classFileBase.getDeclaredMethods()) {
                this.methodSignatureChanges.putValue(classFileBase, abstractMethodInfo.getOriginalSignature(), abstractMethodInfo.getSignature());
            }
        }

        this.currentToOriginalName = ZKMUtils.invertMap(this.originalToCurrentName);
    }

    public final synchronized List findSubclasses() throws ZKMException, IOException {
        ArrayList arrayList = null;
        int index = 0;
        int index2 = 0;

        for (ProgramClass[] programClass1 = this.programClasses; index2 < programClass1.length; programClass1 = this.programClasses) {
            if (this.isSubclass(this.programClasses[index].getClassName(), "java/applet/Applet")) {
                if (arrayList == null) {
                    arrayList = new ArrayList();
                }

                arrayList.add(this.programClasses[index]);
            }

            index2 = ++index;
        }

        return arrayList;
    }

    public final boolean hasProgramClasses() {
        return this.programClasses != null && this.programClasses.length > 0;
    }

    public final synchronized void refreshIndexes() throws ZKMException, IOException {
        ClassHierarchyNode.rehashNodeRegistry();
        this.indexMethods();
        this.indexFields();
        this.classHierarchy.rehashCollections();
        this.setChanged();
        this.notifyObservers();
        ZKMUtils.getHiddenOptionIndex();
    }

    public void resolveReferences(Set set1, Set set2, IgnoreMissingReferencesSpec ignoreMissingReferencesSpec1,
            ScriptEnvironment scriptEnvironment1) throws ZKMException, IOException {
        int index = 0;
        int index2 = 0;

        for (ProgramClass[] programClass4 = this.programClasses; index2 < programClass4.length; programClass4 = this.programClasses) {
            ProgramClass programClass1 = this.programClasses[index];
            programClass1.resolveReferences(set1, this, this.classResolver, ignoreMissingReferencesSpec1, scriptEnvironment1);
            if (programClass1.hasVersionedVariants()) {
                Iterator iterator = programClass1.getVersionedVariants().iterator();

                while (iterator.hasNext()) {
                    ClassFileBase classFileBase = (ClassFileBase) iterator.next();
                    ((ProgramClass) classFileBase).resolveReferences(set1, this, this.classResolver, ignoreMissingReferencesSpec1, scriptEnvironment1);
                }
            }

            index2 = ++index;
        }

        index = 0;
        index2 = 0;

        for (ProgramClass[] programClass3 = this.programClasses; index2 < programClass3.length; programClass3 = this.programClasses) {
            ProgramClass programClass2 = this.programClasses[index];
            programClass2.collectBootstrapMethodHandleTargets(set2);
            if (programClass2.hasVersionedVariants()) {
                Iterator iterator1 = programClass2.getVersionedVariants().iterator();

                while (iterator1.hasNext()) {
                    ClassFileBase classFileBase1 = (ClassFileBase) iterator1.next();
                    ((ProgramClass) classFileBase1).collectBootstrapMethodHandleTargets(set2);
                }
            }

            index2 = ++index;
        }
    }

    public int mergeCumulativeNameMapping(Map map1) {
        return this.cumulativeNameMapping.composeWith(map1);
    }

    public final void applyNameChangesToAll(HashMap hashMap, HashMap hashMap1,
            MessageReporter messageReporter1) throws ZKMException, IOException {
        this.applyNameChanges(this.programClasses, this.moduleInfoClasses, 0, 0, hashMap, hashMap1, messageReporter1);
    }

    public final void indexFields() {
        this.fieldsByName = new ThreeKeyConcurrentMap(Math.max(15, this.programClasses.length * 5));
        this.fieldsBySignature = new TwoKeyMap(Math.max(15, this.programClasses.length * 5));
        this.fieldsByClassNameDesc = new ThreeKeyConcurrentMap(this.programClasses.length, 5);
        int index = 0;
        int index2 = 0;

        for (ProgramClass[] programClass1 = this.programClasses; index2 < programClass1.length; programClass1 = this.programClasses) {
            this.programClasses[index].registerFields(this);
            index2 = ++index;
        }
    }

    public void setYamlSaveFiles(HashMap hashMap) {
        this.yamlSaveFiles = hashMap;
    }

    public void setArchiveSaveFiles(HashMap hashMap) {
        this.archiveSaveFiles = hashMap;
    }

    public Map getResourceReferencedMethods() {
        return this.resourceReferencedMethods;
    }

    public void markMethodNamesObfuscated() {
        this.methodNamesObfuscated = true;
    }

    public boolean isSubclassOfOriginal(String text, String text2, boolean flag) throws ZKMException, IOException {
        if (text.equals("java/lang/Object")) {
            return false;
        }

        if (text2.equals("java/lang/Object")) {
            return true;
        }

        if (text.equals(text2)) {
            return false;
        }

        Boolean boolean1 = (Boolean) this.preRenameSuperclassCache.getValue(text2, text);
        if (boolean1 != null) {
            return boolean1;
        }

        TwoKeyMap twoKeyMap;
        label46:
        {
            String originalSuperclassName = this.getOriginalSuperclassName(text);
            if (!flag) {
                if (originalSuperclassName.equals(text2)) {
                    twoKeyMap = this.preRenameSuperclassCache;
                    break label46;
                }
            } else if (ZKMStringUtils.matchesWildcard(originalSuperclassName, text2)) {
                twoKeyMap = this.preRenameSuperclassCache;
                break label46;
            }

            if (originalSuperclassName.equals("java/lang/Object")) {
                this.preRenameSuperclassCache.putValue(text2, text, CACHED_FALSE);
                return false;
            }

            boolean subclassOfOriginal = this.isSubclassOfOriginal(originalSuperclassName, text2, flag);
            this.preRenameSuperclassCache.putValue(text2, text, subclassOfOriginal ? CACHED_TRUE : CACHED_FALSE);
            return subclassOfOriginal;
        }

        twoKeyMap.putValue(text2, text, CACHED_TRUE);
        return true;
    }

    @Override
    public final MethodInfo findDeclaredMethod(Object context, Object context2) {
        return (MethodInfo) this.methodsByClass.getValue(context, context2);
    }

    public ReadOnlyMultiMap getMethodSignatureChanges() {
        return new ReadOnlyMultiMap(this.methodSignatureChanges);
    }

    public String getComponentKindName(ClassFileComponent classFileComponent) {
        if (classFileComponent instanceof ProgramClass) {
            return "class";
        } else if (classFileComponent instanceof FieldInfo) {
            return "field";
        } else {
            return classFileComponent instanceof MethodInfo ? "method" : "unknown";
        }
    }

    public void releaseResources() {
        if (this.classpathLoader != null) {
            this.classpathLoader.releaseReaders();
        }

        if (this.classResolver != null) {
            this.classResolver.releaseLoader();
        }

        if (this.selfClassLoader != null) {
            this.selfClassLoader.releaseReaders();
            this.programClasses = null;
        } else {
            this.programClasses = null;
        }

        this.classHierarchy = null;
        this.methodDeclaringClasses = null;
        this.methodsByClass = null;
        this.methodsByClassAndNameType = null;
        this.fieldsByName = null;
        this.fieldsBySignature = null;
        this.fieldsByClassNameDesc = null;
        this.resourceFileIndex.clear();
    }

    public void analyzeUnknownAttributes(ThreeKeyMultiMap threeKeyMultiMap) {
        Enumeration enumeration = threeKeyMultiMap.keys();

        while (enumeration.hasMoreElements()) {
            String text = (String) enumeration.nextElement();
            NestedMultiMap nestedMultiMap = threeKeyMultiMap.getNestedMultiMap(text);
            Enumeration enumeration1 = nestedMultiMap.keys();

            while (enumeration1.hasMoreElements()) {
                String text2 = (String) enumeration1.nextElement();
                ListMultimap listMultimap = nestedMultiMap.getMultimap(text2);
                boolean flag = true;
                boolean flag2 = false;
                ArrayList arrayList = null;
                HashSet hashSet = ZKMUtils.createHashSet();
                Enumeration enumeration2 = listMultimap.keys();

                while (enumeration2.hasMoreElements()) {
                    UnknownAttribute unknownAttribute = (UnknownAttribute) enumeration2.nextElement();
                    hashSet.add(unknownAttribute.getOwningClass());
                    List list1 = listMultimap.getValues(unknownAttribute);
                    if (arrayList == null) {
                        arrayList = new ArrayList(list1.size());

                        for (int i = 0; i < list1.size(); i++) {
                            Object context = list1.get(i);
                            arrayList.add(context.getClass().getName());
                        }
                    } else {
                        if (list1.size() != arrayList.size()) {
                            flag = false;
                            break;
                        }

                        for (int i = 0; i < list1.size(); i++) {
                            String text3 = (String) arrayList.get(i);
                            if (!list1.get(i).getClass().getName().equals(text3)) {
                                flag2 = true;
                                if (!text3.equals("java.lang.Object")) {
                                    arrayList.set(i, "java.lang.Object");
                                }
                            }
                        }
                    }
                }

                if (!flag) {
                    enumeration2 = listMultimap.keys();

                    while (enumeration2.hasMoreElements()) {
                        UnknownAttribute unknownAttribute1 = (UnknownAttribute) enumeration2.nextElement();
                        unknownAttribute1.setParsedAsIndices();
                        unknownAttribute1.setCommonAcrossClasses(false);
                    }
                } else {
                    boolean commonAcrossClasses = hashSet.size() > 7;
                    Enumeration enumeration3 = listMultimap.keys();

                    while (enumeration3.hasMoreElements()) {
                        UnknownAttribute unknownAttribute2 = (UnknownAttribute) enumeration3.nextElement();
                        unknownAttribute2.setCommonAcrossClasses(commonAcrossClasses);
                        if (flag2) {
                            for (int i = 0; i < arrayList.size(); i++) {
                                String text4 = (String) arrayList.get(i);
                                if (text4.equals("java.lang.Object")) {
                                    unknownAttribute2.clearReferenceAt(i);
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    public void collectBytecodeReferences(NestedMultiMap nestedMultiMap, NestedMultiMap nestedMultiMap1,
            NestedMultiMap nestedMultiMap2) {
        int count = this.programClasses.length;

        for (int i = 0; i < count; i++) {
            this.programClasses[i].indexMemberReferences(nestedMultiMap, nestedMultiMap1, nestedMultiMap2, integerCache);
        }
    }
}
