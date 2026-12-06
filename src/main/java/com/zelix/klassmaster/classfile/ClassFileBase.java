package com.zelix.klassmaster.classfile;

import com.zelix.klassmaster.archive.InputFileLocation;
import com.zelix.klassmaster.archive.TempFileManager;
import com.zelix.klassmaster.classfile.attribute.*;
import com.zelix.klassmaster.classfile.constpool.ClassConstantBase;
import com.zelix.klassmaster.classfile.constpool.ConstantPoolEntry;
import com.zelix.klassmaster.classfile.constpool.ResolvedClassConstant;
import com.zelix.klassmaster.classfile.hierarchy.*;
import com.zelix.klassmaster.config.HiddenOptionFlags;
import com.zelix.klassmaster.engine.ProcessingStatistics;
import com.zelix.klassmaster.exceptions.*;
import com.zelix.klassmaster.log.MessageReporter;
import com.zelix.klassmaster.obfuscator.parameters.MethodParameterChangeSet;
import com.zelix.klassmaster.obfuscator.rename.MethodRenamer;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.util.*;

import java.io.*;
import java.util.*;
import java.util.Map.Entry;

public abstract class ClassFileBase extends ClassFileComponent implements Comparable, NamedTypeRef {
    private static String marker;

    static {
        if (getMarker() != null) {
            setMarker();
        }
    }

    public final byte[] classDigest;
    public final int creationKind;
    public InnerClassEntry innerClassEntry;
    public boolean packageReferencedFromXml;
    public int fieldCount;
    public int methodCount;
    public boolean referencedFromXml;
    public String className;
    public String originalClassName;
    public AccessFlags accessFlags;
    public ClassConstantBase[] interfaces;
    public Attribute[] attributes;
    public String lowerCaseClassName;
    public int constantPoolCount;
    public Integer releaseVersion;
    public int majorVersion;
    public int minorVersion;
    public List versionedVariants;
    public ClassConstantBase thisClassConstant;
    public int attributeCount;
    public ClassFileBase baseVersionClass;
    public ClassConstantBase superClassConstant;
    public int interfaceCount;
    public boolean innerClassesTrimPending = false;
    public boolean innerClassesRemovalPending = false;
    public boolean permittedSubclassesPresent = false;
    public boolean enclosingMethodPresent = false;
    public boolean fromArchive;
    private List inputLocations = HiddenOptionFlags.USE_PARALLEL ? new Vector(1) : new ArrayList(1);

    public ClassFileBase(InputFileLocation inputFileLocation, byte[] classDigest, int creationKind) {
        super(null);
        this.inputLocations.add(inputFileLocation);
        if (!inputFileLocation.isPlainFile()) {
            this.fromArchive = true;
        } else {
            this.fromArchive = false;
        }

        this.classDigest = classDigest;
        this.creationKind = creationKind;
    }

    public static String extractClassName(String text) {
        return extractClassName(text, null);
    }

    public static String substringBeforeLast(String text, char character) {
        int value = text.lastIndexOf(character);
        return value == -1 ? "" : text.substring(0, value);
    }

    public static boolean isSignaturePolymorphicOwner(String text) {
        return text.equals("java/lang/invoke/MethodHandle") || text.equals("java/lang/invoke/VarHandle");
    }

    public static String getPackagePath(String text) {
        return substringBeforeLast(text, '/');
    }

    public static String stripOuterClassPrefix(String text) {
        int index = text.lastIndexOf("$");
        String text2;
        if (index == text.length() - 1) {
            text2 = text;
        } else if (index > -1) {
            text2 = text.substring(index + 1);
        } else {
            text2 = text;
        }

        return text2;
    }

    public static String descriptorToClassName(String text) {
        int index = text.lastIndexOf("[") + 1;
        String text2 = text.substring(index);
        if (index > 0 && text2.length() == 1) {
            return null;
        }

        String text3;
        if (text2.startsWith("L") && text2.endsWith(";")) {
            text3 = text2.substring(1, text2.length() - 1);
        } else {
            text3 = text2;
        }

        return toInternalName(text3);
    }

    public static String extractClassName(String text, MutableInt mutableInt) {
        int value = text.lastIndexOf("[") + 1;
        if (mutableInt != null) {
            mutableInt.setValue(value);
        }

        String text2 = text.substring(value);
        if (value > 0 && text2.length() == 1) {
            return null;
        } else if (text2.startsWith("L") && text2.endsWith(";")) {
            return toInternalName(text2.substring(1, text2.length() - 1));
        } else {
            return text2.length() > 1 ? toInternalName(text2) : null;
        }
    }

    public static String getMarker() {
        return marker;
    }

    public static String toDottedName(String text) {
        return text.replace('/', '.');
    }

    public static void setMarker() {
        marker = "T4iqpc";
    }

    public static String toTypeDescriptor(String text, int index) {
        String text2 = toInternalName(text);
        text2 = "L" + text2 + ";";
        if (index > 0) {
            text2 = ZKMStringUtils.pad(text2, 82, text2.length() + index, 91);
        }

        return text2;
    }

    public static String toInternalName(String text) {
        return text.replace('.', '/');
    }

    public static String stripPackage(String text) {
        int index = text.lastIndexOf("/");
        String text2;
        if (index > -1) {
            text2 = text.substring(index + 1);
        } else {
            text2 = text;
        }

        return text2;
    }

    public String getPackageName() {
        String className2 = this.getClassName();
        int value = className2.lastIndexOf(47);
        return value == -1 ? "" : className2.substring(0, value).replace('/', '.');
    }

    @Override
    public String getOriginalClassName() {
        return this.originalClassName;
    }

    public final boolean hasSuperFlag() {
        return this.accessFlags.isSuper();
    }

    public final void renameMethods(ClassHierarchyNode classHierarchyNode,
            MethodRenamer methodRenamer1) throws ZKMException, IOException {
        AbstractMethodInfo[] abstractMethodInfos = this.getDeclaredMethods();

        for (int i = 0; i < this.methodCount; i++) {
            AbstractMethodInfo abstractMethodInfo = abstractMethodInfos[i];
            if (!abstractMethodInfo.isStaticInitializer() && !abstractMethodInfo.isConstructor()) {
                methodRenamer1.applyChangeLogMethodMapping(classHierarchyNode, this, abstractMethodInfo);
            }
        }
    }

    public String getOuterClassName() {
        if (this.innerClassEntry != null) {
            String commonOuterPrefix = this.innerClassEntry.getCommonOuterPrefix();
            if (commonOuterPrefix != null) {
                if (commonOuterPrefix.equals(this.getClassName())) {
                    return null;
                }

                return commonOuterPrefix;
            }

            String enclosingClassName = this.getEnclosingClassName();
            if (enclosingClassName != null) {
                String className2 = this.getClassName();
                if (className2.startsWith(enclosingClassName)) {
                    commonOuterPrefix = enclosingClassName;
                } else {
                    commonOuterPrefix = className2;

                    while (commonOuterPrefix != null && !enclosingClassName.startsWith(commonOuterPrefix)) {
                        int index = commonOuterPrefix.lastIndexOf("$");
                        if (index > 0) {
                            commonOuterPrefix = commonOuterPrefix.substring(0, index);
                        } else {
                            commonOuterPrefix = null;
                        }
                    }
                }

                return commonOuterPrefix;
            }
        }

        return null;
    }

    public void makePublic() {
        this.accessFlags.makePublic();
    }

    public final Set getAnnotationTypes() {
        HashSet hashSet = null;

        for (int i = 0; i < this.attributeCount; i++) {
            if (this.attributes[i] instanceof AnnotationsAttribute) {
                if (hashSet == null) {
                    hashSet = ZKMUtils.createHashSet(13);
                }

                String[] strings = ((AnnotationsAttribute) this.attributes[i]).getAnnotationTypeNames();

                for (int j = 0; j < strings.length; j++) {
                    hashSet.add(strings[j]);
                }
            }
        }

        return hashSet;
    }

    @Override
    public final String getClassName() {
        return this.className;
    }

    public int getInnerClassAccessFlags() {
        return this.innerClassEntry != null ? this.innerClassEntry.getAccessFlags() : -1;
    }

    public final Map computeInheritedMethods(MethodOverrideAnalyzer methodOverrideAnalyzer,
            ObservableHolder observableHolder, ScriptEnvironment scriptEnvironment1,
            Random random1) throws ZKMException, IOException {
        String className2 = this.getClassName();
        boolean flag = true;
        String text;
        String text2;
        if (random1.nextInt(23) == 0) {
            if (observableHolder.isValueNull()) {
                String text3 = TempFileManager.findTempFilePath(scriptEnvironment1.getLogFileName());
                BufferedReader bufferedReader = null;

                try {
                    if (text3 != null) {
                        File file1 = new File(text3);
                        if (file1.exists()) {
                            bufferedReader = new BufferedReader(new InputStreamReader(new FileInputStream(file1), "UTF-8"));
                            ArrayList arrayList = new ArrayList();
                            boolean flag2 = false;

                            String text4;
                            while ((text4 = bufferedReader.readLine()) != null && !flag2) {
                                arrayList.add(text4);
                                if (text4.indexOf("47 078 740 093") > -1) {
                                    flag2 = true;
                                    String text5 = ((String) arrayList.get(arrayList.size() - 3)).trim();
                                    long value = ZKMUtils.computeStringHash(text5);
                                    if (value != 2088943589338982045L) {
                                        observableHolder.setValue(Boolean.FALSE);
                                    } else {
                                        observableHolder.setValue(Boolean.TRUE);
                                    }

                                    String text6 = ((String) arrayList.get(arrayList.size() - 5)).trim().substring(3, 10);
                                    StringTokenizer stringTokenizer = new StringTokenizer(text6, ".");
                                    double number = Integer.parseInt(stringTokenizer.nextToken()) * 365.25;
                                    number += Integer.parseInt(stringTokenizer.nextToken()) * 30.4;
                                    number += Integer.parseInt(stringTokenizer.nextToken());
                                    number *= 1440.0;
                                    if ((long) number > 14117040L) {
                                        observableHolder.setValue(Boolean.FALSE);
                                    }
                                }
                            }
                        }
                    }
                } catch (Exception exception) {} finally {
                    if (bufferedReader != null) {
                        try {
                            bufferedReader.close();
                        } catch (IOException iOException) {}
                    }
                }
            }

            flag = !observableHolder.isValueNull() ? (Boolean) observableHolder.getValue() : true;
            if (!flag) {
                if (scriptEnvironment1.getPendingMarkerCount() == 0) {
                    scriptEnvironment1.incrementPendingMarkerCount();
                    text = className2;
                    text2 = "java/lang/Object";
                } else {
                    text = className2;
                    text2 = "java/lang/Object";
                }
            } else {
                text = className2;
                text2 = "java/lang/Object";
            }
        } else {
            text = className2;
            text2 = "java/lang/Object";
        }

        HashMap hashMap;
        if (!text.equals(text2) && !this.isModule() && flag) {
            String superclassName = this.getSuperclassName();
            String text7 = "looking for superclass of '" + this.getLocationName() + "'";
            Map map1 = methodOverrideAnalyzer.getOrBuildVisibleMethodOwners(superclassName, observableHolder, scriptEnvironment1, random1, text7);
            hashMap = ZKMUtils.copyToHashMap(map1);
        } else {
            hashMap = ZKMUtils.createHashMap();
        }

        Vector vector = new Vector();
        int bc = 0;
        int bf = 0;

        for (int i = this.interfaceCount; bf < i; i = this.interfaceCount) {
            String interfaceName = this.getInterfaceName(bc);
            String text8 = "looking implemented interface of '" + this.getLocationName() + "'";
            Map map3 = methodOverrideAnalyzer.getOrBuildVisibleMethodOwners(interfaceName, observableHolder, scriptEnvironment1, random1, text8);
            vector.add(map3);
            bf = ++bc;
        }

        for (int i = 0; i < vector.size(); i++) {
            Map map2 = (Map) vector.elementAt(i);
            Iterator iterator = map2.entrySet().iterator();

            while (iterator.hasNext()) {
                Entry entry = (Entry) iterator.next();
                MethodSignature methodSignature1 = (MethodSignature) entry.getKey();
                ClassFileBase classFileBase1 = (ClassFileBase) entry.getValue();
                String className3 = classFileBase1.getClassName();
                if (!className3.equals("java/lang/Object")) {
                    ClassFileBase classFileBase2 = methodOverrideAnalyzer.findTopOverriddenOwner(classFileBase1, methodSignature1);
                    if (classFileBase2 != null && classFileBase2 != classFileBase1) {
                        classFileBase1 = classFileBase2;
                        className3 = classFileBase2.getClassName();
                    }

                    if (classFileBase1 != this) {
                        ClassFileBase classFileBase3 = ((com.zelix.klassmaster.classfile.ClassFileBase) (hashMap.put(methodSignature1, classFileBase1)));
                        if (classFileBase3 != null && classFileBase1 != classFileBase3) {
                            ClassHierarchyNode classHierarchyNode = ClassHierarchyNode.findNode(className3);
                            ClassHierarchyNode classHierarchyNode1 = ClassHierarchyNode.findNode(classFileBase3.getClassName());
                            if (classHierarchyNode1 != null && !classHierarchyNode1.hasNoClassFile()) {
                                this.propagateMethodImplementation(methodOverrideAnalyzer, classFileBase3, methodSignature1, classFileBase1);
                            } else if (classHierarchyNode != null && !classHierarchyNode.hasNoClassFile()) {
                                this.propagateMethodImplementation(methodOverrideAnalyzer, classFileBase1, methodSignature1, classFileBase3);
                                hashMap.put(methodSignature1, classFileBase3);
                            }
                        }
                    }
                }
            }
        }

        HashMap hashMap1 = ZKMUtils.copyToHashMap(hashMap);
        AbstractMethodInfo[] abstractMethodInfos = this.getDeclaredMethods();

        for (int i = 0; i < this.methodCount; i++) {
            abstractMethodInfos[i].addToInheritedMethods(methodOverrideAnalyzer, hashMap1, ClassHierarchyNode.isUnknownClass(className2), this);
        }

        methodOverrideAnalyzer.putOverriddenMethodOwners(className2, hashMap);
        methodOverrideAnalyzer.putVisibleMethodOwners(className2, hashMap1);
        return hashMap1;
    }

    public void markHasEnclosingMethod() {
        this.enclosingMethodPresent = true;
    }

    public void resolveInnerClassEntry() {
        if (!this.isModule()) {
            for (int i = 0; i < this.attributeCount; i++) {
                if (this.attributes[i] instanceof InnerClassesAttribute) {
                    InnerClassesAttribute innerClassesAttribute = (InnerClassesAttribute) this.attributes[i];
                    if (innerClassesAttribute.valid) {
                        this.innerClassEntry = innerClassesAttribute.findEntryForClass(this.thisClassConstant);
                    }
                    break;
                }
            }
        }
    }

    public boolean hasPermittedSubclasses() {
        return this.permittedSubclassesPresent;
    }

    public final String getModifierString() {
        return this.accessFlags.getModifierString();
    }

    public boolean isGenerated() throws ZKMClassNotFoundException {
        return this.creationKind != 0;
    }

    @Override
    public String getClassSimpleName() {
        String className2 = this.getClassName();
        int value = className2.lastIndexOf(47);
        return value == -1 ? className2 : className2.substring(value + 1);
    }

    public boolean isInnerClassesTrimPending() {
        return this.innerClassesTrimPending;
    }

    public byte[] getClassDigest() {
        return this.classDigest.clone();
    }

    public boolean isStaticInnerClass() {
        return this.innerClassEntry != null && this.innerClassEntry.isStatic();
    }

    public boolean isInnerClass() {
        return this.innerClassEntry != null;
    }

    public void clearInnerClassInfo() {
        this.innerClassEntry = null;
        this.enclosingMethodPresent = false;
    }

    public final String[] getInterfaceNames() {
        String[] strings;
        if (this.interfaces == null) {
            strings = new String[0];
        } else {
            strings = new String[this.interfaces.length];
            int index = 0;
            int index2 = 0;

            for (ClassConstantBase[] classConstantBases = this.interfaces; index2 < classConstantBases.length; classConstantBases = this.interfaces) {
                strings[index] = this.interfaces[index].getClassName();
                index2 = ++index;
            }
        }

        return strings;
    }

    public final boolean isAbstract() {
        return this.accessFlags.isAbstract();
    }

    public final boolean isFinal() {
        return this.accessFlags.isFinal();
    }

    public List getAllVersions() {
        ArrayList arrayList;
        if (this.versionedVariants != null) {
            arrayList = new ArrayList(this.versionedVariants.size() + 1);
            arrayList.add(this);
            arrayList.addAll(this.versionedVariants);
        } else if (this.baseVersionClass != null) {
            arrayList = new ArrayList(this.baseVersionClass.versionedVariants.size() + 1);
            arrayList.add(this.baseVersionClass);
            arrayList.addAll(this.baseVersionClass.versionedVariants);
        } else {
            arrayList = new ArrayList(1);
            arrayList.add(this);
        }

        return arrayList;
    }

    public InputFileLocation getInputLocation() {
        return this.inputLocations != null && this.inputLocations.size() != 0 ? (InputFileLocation) this.inputLocations.get(0) : null;
    }

    public void setHasPermittedSubclasses() {
        this.permittedSubclassesPresent = true;
    }

    public String getOriginalPackagePath() {
        return getPackagePath(this.originalClassName);
    }

    public int getInputLocationCount() {
        return this.inputLocations.size();
    }

    public abstract AbstractMethodInfo[] getDeclaredMethods();

    public Set collectAnnotationValues(String text, String text2, boolean flag) {
        HashSet hashSet = ZKMUtils.createHashSet(13);

        for (int i = 0; i < this.attributeCount; i++) {
            if (this.attributes[i] instanceof AnnotationsAttribute) {
                AnnotationsAttribute annotationsAttribute = (AnnotationsAttribute) this.attributes[i];
                AnnotationEntry annotationEntry = annotationsAttribute.findAnnotation(text, flag);
                if (annotationEntry != null) {
                    String elementClassValue = annotationEntry.getElementClassValue(text2, flag);
                    if (elementClassValue != null && !elementClassValue.startsWith("[")) {
                        hashSet.add(elementClassValue);
                    }
                }
            }
        }

        AbstractFieldInfo[] abstractFieldInfos = this.getFields();

        for (int i = 0; i < abstractFieldInfos.length; i++) {
            Set set1 = abstractFieldInfos[i].collectAnnotationValues(text, text2, flag);
            hashSet.addAll(set1);
        }

        AbstractMethodInfo[] abstractMethodInfos = this.getDeclaredMethods();

        for (int i = 0; i < abstractMethodInfos.length; i++) {
            Set set2 = abstractMethodInfos[i].collectAnnotationValues(text, text2, flag);
            hashSet.addAll(set2);
        }

        return hashSet;
    }

    public AbstractMethodInfo findMethod(MethodSignature methodSignature1) {
        AbstractMethodInfo[] abstractMethodInfos = this.getDeclaredMethods();

        for (int i = 0; i < abstractMethodInfos.length; i++) {
            if (abstractMethodInfos[i].getSignature().equals(methodSignature1)) {
                return abstractMethodInfos[i];
            }
        }

        return null;
    }

    public boolean isPackageReferencedFromXml() {
        return this.packageReferencedFromXml;
    }

    public void setInnerClassesRemovalPending() {
        this.innerClassesTrimPending = false;
        this.innerClassesRemovalPending = true;
    }

    public int getMinorVersion() {
        return this.minorVersion;
    }

    public void setMinorVersion(int minorVersion) {
        this.minorVersion = minorVersion;
    }

    public boolean hasEnclosingMethod() {
        return this.enclosingMethodPresent;
    }

    public boolean supportsJava7() {
        return JavaRuntimeVersion.isAtLeastJava7(this.majorVersion);
    }

    public SyncIndexedSet collectAllInterfaces(ClassResolver classResolver1,
            Integer integer) throws ZKMException, IOException {
        HashSet hashSet = ZKMUtils.createHashSet();
        hashSet.add(this);
        return this.collectAllInterfaces(hashSet, classResolver1, integer);
    }

    public void trimInnerClassesAttribute() {
        if (this.innerClassesTrimPending) {
            for (int i = 0; i < this.attributeCount; i++) {
                if (this.attributes[i] instanceof InnerClassesAttribute) {
                    ((InnerClassesAttribute) this.attributes[i]).syncInnerNames();
                }
            }
        }
    }

    public String getEnclosingClassName() {
        if (this.innerClassEntry != null) {
            for (int i = 0; i < this.attributeCount; i++) {
                if (this.attributes[i] instanceof EnclosingMethodAttribute) {
                    EnclosingMethodAttribute enclosingMethodAttribute = (EnclosingMethodAttribute) this.attributes[i];
                    if (enclosingMethodAttribute.isValid()) {
                        return enclosingMethodAttribute.getEnclosingClassName();
                    }
                    break;
                }
            }

            String outerClassName = this.innerClassEntry.getOuterClassName();
            if (outerClassName != null) {
                return outerClassName;
            }

            String className2 = this.getClassName();
            String innerSimpleName = this.innerClassEntry.getInnerSimpleName();
            if (innerSimpleName != null && innerSimpleName.trim().length() > 0 && className2.endsWith(innerSimpleName)) {
                String text = className2.substring(0, className2.length() - innerSimpleName.length());
                if (text.endsWith("$")) {
                    text = text.substring(0, text.length() - 1);
                }

                if (ClassHierarchyNode.findNode(text) != null) {
                    return text;
                }

                String text2 = this.resolveAnonymousOuterClass(text);
                if (text2 != null) {
                    return text2;
                }
            }

            int index = className2.lastIndexOf("$");
            if (index > -1 && index < className2.length() - 1) {
                outerClassName = className2.substring(0, index);
                if (ClassHierarchyNode.findNode(outerClassName) != null) {
                    return outerClassName;
                }

                String text3 = this.resolveAnonymousOuterClass(outerClassName);
                if (text3 != null) {
                    return text3;
                }
            }
        }

        return null;
    }

    @Override
    public final boolean isPrimitive() {
        return false;
    }

    public abstract AbstractFieldInfo[] getFields();

    public final void setAnnotationFlag() {
        this.accessFlags.setAnnotation();
    }

    public final boolean isModule() {
        return this.accessFlags.isModule();
    }

    public int getInterfaceCount() {
        return this.interfaceCount;
    }

    public boolean isFromArchive() {
        return this.fromArchive;
    }

    public ClassFileBase getBaseVersionClass() {
        return this.baseVersionClass;
    }

    public void addInputLocation(InputFileLocation inputFileLocation) {
        this.inputLocations.add(inputFileLocation);
        if (inputFileLocation.isPlainFile()) {
            this.fromArchive = false;
        }
    }

    public String resolveAnonymousOuterClass(String text) {
        String text2 = text;
        int index = text2.lastIndexOf("$");
        if (index > -1 && index < text2.length() - 1 && NumericStringUtil.isInteger(text2.substring(index + 1))) {
            text2 = text2.substring(0, index);
            if (ClassHierarchyNode.findNode(text2) != null) {
                return text2;
            }
        }

        return null;
    }

    public void propagateMethodImplementation(MethodOverrideAnalyzer methodOverrideAnalyzer,
            ClassFileBase classFileBase, MethodSignature methodSignature1, ClassFileBase classFileBase1) {
        if (classFileBase != classFileBase1) {
            String className2 = classFileBase.getClassName();
            methodOverrideAnalyzer.putVisibleMethodOwner(className2, methodSignature1, classFileBase1);
            ClassFileBase classFileBase2 = methodOverrideAnalyzer.putOverriddenMethodOwner(className2, methodSignature1, classFileBase1);
            if (!ClassHierarchyNode.isUnknownClass(classFileBase1.getClassName()) && classFileBase1.isInterface()) {
                while (
                        classFileBase2 != null
                                && classFileBase2 != classFileBase1
                                && !ClassHierarchyNode.isUnknownClass(classFileBase2.getClassName())
                                && classFileBase2.isInterface()
                ) {
                    String className3 = classFileBase2.getClassName();
                    methodOverrideAnalyzer.putVisibleMethodOwner(className3, methodSignature1, classFileBase1);
                    ClassFileBase classFileBase3 = classFileBase2;
                    classFileBase2 = methodOverrideAnalyzer.putOverriddenMethodOwner(className3, methodSignature1, classFileBase1);
                    ZKMAssert.assertTrue(
                            classFileBase2 == null || classFileBase2 != classFileBase3,
                            new String[]{"Loop: " + classFileBase.getDottedClassName() + " " + (classFileBase2 != null ? classFileBase2.getDottedClassName() : "null")}
                    );
                }
            }
        }
    }

    public int getMethodCount() {
        return this.methodCount;
    }

    public String getInnerSimpleName() {
        return this.innerClassEntry != null ? this.innerClassEntry.getInnerSimpleName() : null;
    }

    public String getNestHostName() {
        for (int i = 0; i < this.attributeCount; i++) {
            if (this.attributes[i] instanceof NestHostAttribute) {
                NestHostAttribute nestHostAttribute = (NestHostAttribute) this.attributes[i];
                if (nestHostAttribute.valid) {
                    return nestHostAttribute.getHostClassName();
                }
            }
        }

        return null;
    }

    public void applyFieldRenames(TwoKeyMap twoKeyMap) throws ZKMException, IOException {
        Map map1 = twoKeyMap.getInnerMap(this.getClassName());
        if (map1 != null) {
            Iterator iterator = map1.entrySet().iterator();

            while (iterator.hasNext()) {
                Entry entry = (Entry) iterator.next();
                FieldSignature fieldSignature = (FieldSignature) entry.getKey();
                FieldSignature fieldSignature1 = (FieldSignature) entry.getValue();
                if (!fieldSignature.equals(fieldSignature1)) {
                    Iterator iterator1 = this.getVersionedVariants().iterator();

                    while (iterator1.hasNext()) {
                        AbstractFieldInfo abstractFieldInfo = ((ClassFileBase) iterator1.next()).findField(fieldSignature);
                        if (abstractFieldInfo != null) {
                            abstractFieldInfo.setName(fieldSignature1.getName());
                        }
                    }
                }
            }
        }
    }

    public final String getOriginalSimpleName() {
        int index = this.originalClassName.lastIndexOf("/");
        return index > 0 ? this.originalClassName.substring(index + 1) : this.originalClassName;
    }

    public final boolean isAnnotation() {
        return this.accessFlags.isAnnotation();
    }

    public void markReferencedFromXml() {
        this.referencedFromXml = true;
    }

    public final int getAccessFlags() {
        return this.accessFlags.getFlags();
    }

    @Override
    public String getPackagePath() {
        return substringBeforeLast(this.getClassName(), '/');
    }

    public final AbstractFieldInfo findField(Object context, Object context2) {
        AbstractFieldInfo[] abstractFieldInfos = this.getFields();

        for (int i = 0; i < abstractFieldInfos.length; i++) {
            if (abstractFieldInfos[i].getSourceName().equals(context) && abstractFieldInfos[i].getDescriptor().equals(context2)) {
                return abstractFieldInfos[i];
            }
        }

        return null;
    }

    @Override
    public String getOriginalDottedName() {
        return toDottedName(this.originalClassName);
    }

    public final int compareByName(ClassFileBase classFileBase1) {
        return this.getClassName().compareTo(classFileBase1.getClassName());
    }

    public AbstractFieldInfo findField(Object context) {
        AbstractFieldInfo[] abstractFieldInfos = this.getFields();

        for (int i = 0; i < abstractFieldInfos.length; i++) {
            if (abstractFieldInfos[i].getSignature().equals(context)) {
                return abstractFieldInfos[i];
            }
        }

        return null;
    }

    public final void renameClass(String text, HashMap hashMap) throws ZKMException, IOException {
        this.getConstantPool().renameThisClass(text);
        this.className = text;
        this.lowerCaseClassName = this.className.toLowerCase();
        if (!HiddenOptionFlags.KEEP_SOURCE_FILE_NAMES) {
            for (int i = 0; i < this.attributeCount; i++) {
                if (this.attributes[i] instanceof SourceFileAttribute) {
                    hashMap.put(this.className, ((SourceFileAttribute) this.attributes[i]).sourceFileName.getValue());
                    ((SourceFileAttribute) this.attributes[i]).sourceFileName.setValue(this.getSimpleName() + ".java");
                    break;
                }
            }
        }

        this.setChanged();
        this.notifyObservers(new MutableInt(0), this, null);
        if (this.hasVersionedVariants()) {
            Iterator iterator = this.getVersionedVariants().iterator();

            while (iterator.hasNext()) {
                ((ClassFileBase) iterator.next()).renameClass(text, hashMap);
            }
        }
    }

    public final String getSimpleName() {
        int index = this.className.lastIndexOf("/");
        return index > 0 ? this.className.substring(index + 1) : this.className;
    }

    public ArrayList getSuperclassChain(ClassResolver classResolver1, Integer integer) throws ZKMException, IOException {
        ArrayList arrayList = new ArrayList();
        HashSet hashSet = null;
        String superclassName = this.getSuperclassName();
        int index = 0;
        ClassFileBase classFileBase1 = this;
        ClassFileBase classFileBase2 = null;
        Integer integer1 = integer;

        while (superclassName != null) {
            arrayList.add(superclassName);
            String text = "looking for the superclass of '" + classFileBase1.getLocationName() + "'";
            classFileBase1 = classResolver1.getVersionedClass(superclassName, integer1, text);
            String hierarchyGapMessage;
            if (HiddenOptionFlags.TEST_HIERARCHY
                    && classFileBase2 != null
                    && (hierarchyGapMessage = ClassHierarchyNode.getHierarchyGapMessage(classFileBase2, classFileBase1, 1)) != null) {
                throw new ZKMRuntimeException(hierarchyGapMessage);
            }

            classFileBase2 = classFileBase1;
            superclassName = classFileBase1.getSuperclassName();
            integer1 = classFileBase1.hasReleaseVersion() ? classFileBase1.getReleaseVersion() : integer;
            if (index++ > 1000) {
                if (hashSet == null) {
                    hashSet = ZKMUtils.createHashSet();
                }

                if (!hashSet.add(superclassName)) {
                    throw new ZKMRuntimeException(
                            "Class '" + classFileBase1.getLocationName() + "' appears more than once in inheritance hierarchy of class '" + this.getLocationName() + "'"
                    );
                }
            }
        }

        return arrayList;
    }

    public String getLowerCaseName() {
        return this.lowerCaseClassName;
    }

    public void readClassConstants(int value, Integer integer, int[] values,
            ListMultimap listMultimap) throws ClassFileFormatException {
        ConstantPoolEntry constantPoolEntry = this.getConstantPoolEntry(value);
        if (!(constantPoolEntry instanceof ClassConstantBase)) {
            throw new ClassFileFormatException(this.getLocationName() + " : " + "Invalid Constant Pool index" + " (A)");
        }

        this.thisClassConstant = (ClassConstantBase) constantPoolEntry;
        this.className = this.thisClassConstant.getClassName();
        this.lowerCaseClassName = this.className.toLowerCase();
        this.originalClassName = this.className;
        if (listMultimap != null) {
            listMultimap.addValue((ResolvedClassConstant) this.thisClassConstant, (ProgramClass) this);
        }

        if (!this.accessFlags.isModule()) {
            ConstantPoolEntry constantPoolEntry1 = this.getConstantPoolEntry(integer);
            if (!(constantPoolEntry1 instanceof ClassConstantBase)) {
                if (!this.getClassName().equals("java/lang/Object")) {
                    throw new ClassFileFormatException(this.getLocationName() + " : " + "Invalid Constant Pool index" + " (B)");
                }
            } else {
                this.superClassConstant = (ClassConstantBase) constantPoolEntry1;
                if (listMultimap != null && this.superClassConstant instanceof ResolvedClassConstant) {
                    listMultimap.addValue((ResolvedClassConstant) this.superClassConstant, (ProgramClass) this);
                }
            }
        }

        this.interfaces = new ClassConstantBase[values.length];
        int bc = 0;
        int bd = 0;

        for (int i = this.interfaceCount; bd < i; i = this.interfaceCount) {
            ConstantPoolEntry constantPoolEntry2 = this.getConstantPoolEntry(values[bc]);
            if (!(constantPoolEntry2 instanceof ClassConstantBase)) {
                throw new ClassFileFormatException(this.getLocationName() + " : " + "Invalid Constant Pool index" + " (C)");
            }

            this.interfaces[bc] = (ClassConstantBase) constantPoolEntry2;
            if (listMultimap != null && this.interfaces[bc] instanceof ResolvedClassConstant) {
                listMultimap.addValue((ResolvedClassConstant) this.interfaces[bc], (ProgramClass) this);
            }

            bd = ++bc;
        }
    }

    public Integer getReleaseVersion() {
        return this.releaseVersion;
    }

    public void setReleaseVersion(Integer integer) {
        this.releaseVersion = integer;
    }

    public abstract boolean isProgramClass();

    public void readMagicAndVersion(ClassFileInputStream classFileInputStream) throws ClassFileFormatException, IOException {
        int value = classFileInputStream.readInt();
        if (value != -889275714) {
            throw new ClassFileFormatException("'" + this.getLocationName() + "' is not a valid class file : '" + Integer.toHexString(value) + "'");
        }
        this.minorVersion = classFileInputStream.readUnsignedShort();
        this.majorVersion = classFileInputStream.readUnsignedShort();
        if (this.majorVersion < 45 || this.majorVersion == 45 && this.minorVersion < 3) {
            throw new ClassFileFormatException("'" + this.getLocationName() + "' is an incompatible version. : " + this.majorVersion + "." + this.minorVersion);
        }
    }

    public void markPackageReferencedFromXml() {
        this.packageReferencedFromXml = true;
    }

    public boolean isPublic() {
        return this.accessFlags.isPublic();
    }

    public boolean hasReleaseVersion() {
        return this.releaseVersion != null;
    }

    public boolean isRenamed() {
        return !this.originalClassName.equals(this.className);
    }

    public String getSuperclassName() {
        return this.superClassConstant != null ? this.superClassConstant.getClassName() : null;
    }

    public void setInnerClassesTrimPending() {
        this.innerClassesTrimPending = true;
        this.innerClassesRemovalPending = false;
    }

    public final boolean isInterface() {
        return this.accessFlags.isInterface();
    }

    public boolean supportsJava19() {
        return JavaRuntimeVersion.isAtLeastJava19(this.majorVersion);
    }

    public final void collectStatistics(ProcessingStatistics processingStatistics1) {
        processingStatistics1.incrementClassCount();
        processingStatistics1.addPackageName(this.getPackagePath());
        AbstractMethodInfo[] abstractMethodInfos = this.getDeclaredMethods();
        int count = abstractMethodInfos.length;

        for (int i = 0; i < count; i++) {
            abstractMethodInfos[i].collectStatistics(processingStatistics1);
        }
    }

    public final AbstractFieldInfo[] findFieldsByName(Object context) {
        ArrayList arrayList = new ArrayList();
        AbstractFieldInfo[] abstractFieldInfos = this.getFields();

        for (int i = 0; i < abstractFieldInfos.length; i++) {
            if (abstractFieldInfos[i].getSourceName().equals(context)) {
                arrayList.add(abstractFieldInfos[i]);
            }
        }

        AbstractFieldInfo[] abstractFieldInfos1 = new AbstractFieldInfo[arrayList.size()];
        return ((com.zelix.klassmaster.classfile.AbstractFieldInfo[]) (arrayList.toArray(abstractFieldInfos1)));
    }

    public ClassConstantBase getThisClassConstant() {
        return this.thisClassConstant;
    }

    public boolean supportsJava9() {
        return JavaRuntimeVersion.isAtLeastJava9(this.majorVersion);
    }

    public final String getTypeDescriptor() {
        return 'L' + this.className + ';';
    }

    @Override
    public String getInputPath() {
        return ((InputFileLocation) this.inputLocations.get(0)).getName();
    }

    public String getInterfaceName(int index) {
        return this.interfaces[index].getClassName();
    }

    public boolean supportsJava4() {
        return JavaRuntimeVersion.isAtLeastJava4(this.majorVersion);
    }

    public boolean supportsJava6() {
        return JavaRuntimeVersion.isAtLeastJava6(this.majorVersion);
    }

    @Override
    public String getDisplayLocationName() {
        String qualifiedName = ((InputFileLocation) this.inputLocations.get(0)).getQualifiedName();
        String text = TempFileManager.replaceTempPaths(qualifiedName);
        if (!qualifiedName.equals(text)) {
            StringBuilder stringBuilder = new StringBuilder();
            stringBuilder.append(text);
            stringBuilder.append(" (");
            stringBuilder.append(qualifiedName);
            stringBuilder.append(")");
            return stringBuilder.toString();
        }
        return qualifiedName;
    }

    public boolean supportsJava8() {
        return JavaRuntimeVersion.isAtLeastJava8(this.majorVersion);
    }

    @Override
    public final String getDottedClassName() {
        return this.className.replace('/', '.');
    }

    public boolean supportsJava5() {
        return JavaRuntimeVersion.isAtLeastJava5(this.majorVersion);
    }

    public final void applyParameterChanges(ClassHierarchyNode classHierarchyNode,
            MethodParameterChangeSet methodParameterChangeSet) throws ZKMException, IOException {
        AbstractMethodInfo[] abstractMethodInfos = this.getDeclaredMethods();

        for (int i = 0; i < this.methodCount; i++) {
            AbstractMethodInfo abstractMethodInfo = abstractMethodInfos[i];
            if (!abstractMethodInfo.isStaticInitializer()) {
                methodParameterChangeSet.validateMappedSignature(classHierarchyNode, this, abstractMethodInfo);
            }
        }
    }

    public SyncIndexedSet collectAllInterfaces(HashSet hashSet, ClassResolver classResolver1,
            Integer integer) throws ZKMException, IOException {
        SyncIndexedSet syncIndexedSet = new SyncIndexedSet();
        int index = 0;
        int bg = 0;

        for (int i = this.interfaceCount; bg < i; i = this.interfaceCount) {
            String className2 = this.interfaces[index].getClassName();
            syncIndexedSet.add(className2);
            bg = ++index;
        }

        index = 0;
        int bd = syncIndexedSet.size();
        Integer integer1 = integer;

        while (index < bd) {
            for (int i = index; i < bd; i++) {
                String text = (String) syncIndexedSet.getElementAt(i);
                String text2 = "looking for an interface implemented by '" + this.getLocationName() + "'";
                ClassFileBase classFileBase1 = classResolver1.getVersionedClass(text, integer1, text2);
                integer1 = classFileBase1.hasReleaseVersion() ? classFileBase1.getReleaseVersion() : integer;
                String hierarchyGapMessage;
                if (HiddenOptionFlags.TEST_HIERARCHY && (hierarchyGapMessage = ClassHierarchyNode.getHierarchyGapMessage(this, classFileBase1, 2)) != null) {
                    throw new ZKMRuntimeException(hierarchyGapMessage);
                }

                if (hashSet.add(classFileBase1)) {
                    String[] strings = classFileBase1.getInterfaceNames();

                    for (int j = 0; j < strings.length; j++) {
                        syncIndexedSet.add(strings[j]);
                    }
                }
            }

            index = bd;
            bd = syncIndexedSet.size();
        }

        String superclassName = this.getSuperclassName();
        if (superclassName != null) {
            String text3 = "looking for the superclass of '" + this.getLocationName() + "'";
            ClassFileBase classFileBase2 = classResolver1.getVersionedClass(superclassName, integer1, text3);
            if (classFileBase2.hasReleaseVersion()) {
                classFileBase2.getReleaseVersion();
            }

            String hierarchyGapMessage2;
            if (HiddenOptionFlags.TEST_HIERARCHY && (hierarchyGapMessage2 = ClassHierarchyNode.getHierarchyGapMessage(this, classFileBase2, 1)) != null) {
                throw new ZKMRuntimeException(hierarchyGapMessage2);
            }

            if (hashSet.add(classFileBase2)) {
                SyncIndexedSet syncIndexedSet1 = classFileBase2.collectAllInterfaces(hashSet, classResolver1, integer);
                int be = 0;
                bg = 0;

                for (int i = syncIndexedSet1.size(); bg < i; i = syncIndexedSet1.size()) {
                    String text4 = (String) syncIndexedSet1.getElementAt(be);
                    syncIndexedSet.add(text4);
                    bg = ++be;
                }
            }
        }

        return syncIndexedSet;
    }

    @Override
    public abstract ConstantPoolEntry getConstantPoolEntry(int value);

    public final Enumeration enumerateAnnotationTypes() {
        Set set1 = this.getAnnotationTypes();
        return set1 == null ? new EmptyEnumeration() : Collections.enumeration(set1);
    }

    public final AbstractMethodInfo[] findMethodsByNameAndType(FieldNameTypeSignature fieldNameTypeSignature) {
        AbstractMethodInfo[] abstractMethodInfos = this.getDeclaredMethods();
        ArrayList arrayList = new ArrayList();

        for (int i = 0; i < abstractMethodInfos.length; i++) {
            if (abstractMethodInfos[i].getJvmName().equals(fieldNameTypeSignature.getName())
                    && abstractMethodInfos[i].getParameterDescriptor().equals(fieldNameTypeSignature.getParameterDescriptor())) {
                arrayList.add(abstractMethodInfos[i]);
            }
        }

        if (arrayList.size() == 0) {
            return null;
        }

        AbstractMethodInfo[] abstractMethodInfos1 = new AbstractMethodInfo[arrayList.size()];
        return ((com.zelix.klassmaster.classfile.AbstractMethodInfo[]) (arrayList.toArray(abstractMethodInfos1)));
    }

    @Override
    public int compareTo(Object classFileBase) {
        return this.compareByName((ClassFileBase) classFileBase);
    }

    public String formatInheritedAnnotations(ClassHierarchyQuery classHierarchyQuery) throws ZKMException, IOException {
        StringBuilder stringBuilder = new StringBuilder();

        Iterator iterator;
        try {
            iterator = classHierarchyQuery.getClassAnnotations(this.getClassName(), this.hasReleaseVersion() ? this.getReleaseVersion() : null, true).iterator();
        } catch (ClassFileLoadException classFileLoadException) {
            return this.formatAnnotations();
        }

        while (iterator.hasNext()) {
            stringBuilder.append('@');
            String text = (String) iterator.next();
            stringBuilder.append(toDottedName(text));
            stringBuilder.append(" ");
        }

        return stringBuilder.toString();
    }

    public ClassFileBase selectVersionForRelease(Integer integer) {
        ClassFileBase classFileBase1 = this;
        if (this.versionedVariants != null) {
            Iterator iterator = this.versionedVariants.iterator();

            while (iterator.hasNext()) {
                ClassFileBase classFileBase2 = (ClassFileBase) iterator.next();
                if (classFileBase2.releaseVersion <= integer) {
                    classFileBase1 = classFileBase2;
                }
            }
        }

        return classFileBase1;
    }

    public String formatAnnotations() {
        StringBuffer stringBuffer = new StringBuffer();
        Enumeration enumeration = this.enumerateAnnotationTypes();

        while (enumeration.hasMoreElements()) {
            stringBuffer.append('@');
            String text = (String) enumeration.nextElement();
            stringBuffer.append(toDottedName(text));
            stringBuffer.append(" ");
        }

        return stringBuffer.toString();
    }

    public boolean isMultiRelease() {
        return this.hasVersionedVariants() || this.hasReleaseVersion();
    }

    public int getFieldCount() {
        return this.fieldCount;
    }

    public abstract void updateFieldReferences(ScriptEnvironment scriptEnvironment1,
            ClassMemberLookup classMemberLookup1) throws ZKMException, IOException;

    public boolean isReferencedFromXml() {
        return this.referencedFromXml;
    }

    @Override
    public String getLocationName() {
        return ((InputFileLocation) this.inputLocations.get(0)).getQualifiedName();
    }

    public abstract void remapClassNames(int value, int value2, HashMap hashMap, Object context, Object context2,
            HashMap hashMap1, MessageReporter messageReporter1) throws ZKMException, IOException;

    public boolean hasAnnotation(Object context) {
        for (int i = 0; i < this.attributeCount; i++) {
            if (this.attributes[i] instanceof AnnotationsAttribute) {
                String[] strings = ((AnnotationsAttribute) this.attributes[i]).getAnnotationTypeNames();

                for (int j = 0; j < strings.length; j++) {
                    if (strings[j].equals(context)) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    @Override
    public boolean isClassFile() {
        return true;
    }

    public boolean hasVersionedVariants() {
        return this.versionedVariants != null && this.versionedVariants.size() > 0;
    }

    public void applyMethodRenames(TwoKeyMap twoKeyMap) throws ZKMException, IOException {
        Map map1 = twoKeyMap.getInnerMap(this.getClassName());
        if (map1 != null) {
            Iterator iterator = map1.entrySet().iterator();

            while (iterator.hasNext()) {
                Entry entry = (Entry) iterator.next();
                MethodSignature methodSignature1 = (MethodSignature) entry.getKey();
                MethodSignature methodSignature2 = (MethodSignature) entry.getValue();
                if (!methodSignature1.equals(methodSignature2)) {
                    Iterator iterator1 = this.getVersionedVariants().iterator();

                    while (iterator1.hasNext()) {
                        AbstractMethodInfo abstractMethodInfo = ((ClassFileBase) iterator1.next()).findMethod(methodSignature1);
                        if (abstractMethodInfo != null) {
                            abstractMethodInfo.setName(methodSignature2.getName());
                        }
                    }
                }
            }
        }
    }

    @Override
    public ClassFileBase getOwningClass() {
        return this;
    }

    public int getCreationKind() {
        return this.creationKind;
    }

    public abstract void updateMethodReferences(ScriptEnvironment scriptEnvironment1,
            ClassMemberLookup classMemberLookup1, Object context) throws ZKMException, IOException;

    public List findMethodsByName(Object context) {
        ArrayList arrayList = new ArrayList();
        AbstractMethodInfo[] abstractMethodInfos = this.getDeclaredMethods();

        for (int i = 0; i < abstractMethodInfos.length; i++) {
            if (abstractMethodInfos[i].getJvmName().equals(context)) {
                arrayList.add(abstractMethodInfos[i]);
            }
        }

        return arrayList;
    }

    public boolean isInnerClassesRemovalPending() {
        return this.innerClassesRemovalPending;
    }

    public final void setFinal() {
        this.accessFlags.setFinal(false);
    }

    public List getVersionedVariants() {
        return this.versionedVariants != null ? new ArrayList(this.versionedVariants) : new ArrayList(0);
    }

    public int getMajorVersion() {
        return this.majorVersion;
    }

    public void setMajorVersion(int majorVersion) {
        this.majorVersion = majorVersion;
    }

    public final void propagateParameterChanges(MethodParameterChangeSet methodParameterChangeSet) {
        AbstractMethodInfo[] abstractMethodInfos = this.getDeclaredMethods();

        for (int i = 0; i < this.methodCount; i++) {
            methodParameterChangeSet.checkOverriddenMapping(abstractMethodInfos[i]);
        }
    }

    public void addVersionedVariant(ClassFileBase classFileBase1, Integer integer) {
        if (this.versionedVariants == null) {
            this.versionedVariants = new ArrayList();
        }

        classFileBase1.baseVersionClass = this;
        classFileBase1.setReleaseVersion(integer);
        this.versionedVariants.add(classFileBase1);
        if (this.versionedVariants.size() > 1) {
            Collections.sort(this.versionedVariants, (classFileBase, classFileBase1x) -> ((ClassFileBase) classFileBase).releaseVersion - ((ClassFileBase) classFileBase1x).releaseVersion);
        }
    }

    public final void propagateMethodRenames(MethodRenamer methodRenamer1) throws IOException {
        AbstractMethodInfo[] abstractMethodInfos = this.getDeclaredMethods();

        for (int i = 0; i < this.methodCount; i++) {
            methodRenamer1.checkChangeLogOverrideMapping(this, abstractMethodInfos[i]);
        }
    }

    public boolean isVersionedVariant() {
        return this.baseVersionClass != null;
    }

    public Enumeration enumerateInputLocations() {
        return Collections.enumeration(this.inputLocations);
    }
}
