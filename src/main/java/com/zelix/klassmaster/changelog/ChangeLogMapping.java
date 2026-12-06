package com.zelix.klassmaster.changelog;

import com.zelix.klassmaster.archive.TempFileManager;
import com.zelix.klassmaster.archive.ZKMFileUtils;
import com.zelix.klassmaster.changelog.parser.ChangeLogSimpleNode;
import com.zelix.klassmaster.classfile.*;
import com.zelix.klassmaster.classfile.constpool.ConstantPoolEntry;
import com.zelix.klassmaster.classfile.hierarchy.*;
import com.zelix.klassmaster.config.HiddenOptionFlags;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.obfuscator.exclude.NameExclusionSet;
import com.zelix.klassmaster.obfuscator.parameters.AddedParameter;
import com.zelix.klassmaster.obfuscator.parameters.ChangedMethodDescriptor;
import com.zelix.klassmaster.obfuscator.parameters.MethodParameterExclusions;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.util.*;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.Map.Entry;

public class ChangeLogMapping extends AbstractChangeLog {
    public final Map canonicalClassTriples = ZKMUtils.createHashMap();
    public final boolean looseChangeLog;
    public Set parameterObfuscatedMethods;
    public Map removedClassMappings;
    public boolean errorsFound;
    public TwoKeyMap reverseFieldMappings;
    public ObjectTriple methodParameterChangeClasses;
    public int packageCount;
    public int classCount;
    public String autoReflectionClass;
    public boolean parsingComplete;
    public String sourceFileSuffix;
    public ThreeKeyMultiMap reverseMethodMappings;
    public TwoKeyMap methodMappings;
    public TwoKeyMap fieldMappings;
    public Map classMappings;
    public Map paramChangeNodeDataByMethod;
    public Map packageMappings;
    public Map paramChangeNodeDataByClass;
    public NestedMultiMap removedClassFieldMappings;
    public TwoKeyMap reversePackageMappings;
    public NestedMultiMap lineNumberMappings;
    public String referenceObfuscationClass;
    public Map parameterChangeKeysByClass;
    public NestedMultiMap rawMethodMappings;
    public Map parameterChangeKeysByMethod;
    public Map reverseClassMappings;
    public Map sourceNameMappings;
    public boolean flowObfuscationDataPresent;
    public Map addedParametersByMethod;
    public NestedMultiMap rawFieldMappings;
    public Set traceBackEntries = ZKMUtils.createHashSet();
    public SetMultiMap forwardClassEntries = new SetMultiMap();
    public Set flowDataClasses = ZKMUtils.createHashSet();
    public List flowEntryList = new ArrayList();
    public Map memberClassEntries = ZKMUtils.createHashMap();
    public Map moduleAutoReflectionClasses = ZKMUtils.createHashMap();
    public Map moduleReferenceObfuscationClasses = ZKMUtils.createHashMap();
    public Map moduleMethodParameterChangeClasses = ZKMUtils.createHashMap();
    public boolean fieldsHaveTypes = true;
    public boolean methodsHaveReturnTypes = true;
    public String changeLogName;
    public ScriptEnvironment scriptEnvironment;

    public ChangeLogMapping(String text, ScriptEnvironment scriptEnvironment1) {
        this(text, scriptEnvironment1, false);
    }

    public ChangeLogMapping(String text, ScriptEnvironment scriptEnvironment1, boolean looseChangeLog) {
        this.changeLogName = text;
        this.scriptEnvironment = scriptEnvironment1;
        this.looseChangeLog = looseChangeLog;
    }

    public static String decodeFlowFieldType(String text, List list1, String text2) {
        char index = text.charAt(0);
        if (index >= '0' && index <= '5') {
            switch (index) {
                case '1':
                    return "Z";
                case '2':
                    return "I";
                case '3':
                    return "Ljava/lang/String;";
                case '4':
                    return "[I";
                case '5':
                    return "[Ljava/lang/String;";
                default:
                    return null;
            }
        } else {
            int nonDigitPrefixLength = AbstractChangeLog.getNonDigitPrefixLength(text);
            int bc = (int) ZKMUtils.parseCustomBase(text.substring(0, nonDigitPrefixLength), "MQoSAkmVrHyDwxKuhLPOURetTIFYqWnpbzfjEsXcZlNCdvgJGBia");
            String internalClassName;
            if (bc < list1.size() && list1.get(bc) != null) {
                ChangeLogMemberEntry changeLogMemberEntry = (ChangeLogMemberEntry) list1.get(bc);
                internalClassName = changeLogMemberEntry.getInternalClassName();
            } else {
                if (bc != list1.size()) {
                    return null;
                }

                internalClassName = ZKMUtils.dotsToSlashes(text2);
            }

            return "[L" + internalClassName + ';';
        }
    }

    public static String getSimpleName(String text) {
        int value = text.lastIndexOf(46);
        return value == -1 ? text : text.substring(value + 1);
    }

    public static String substringAfterLast(String text, int value) {
        int value2 = text.lastIndexOf(value);
        return value2 != -1 ? text.substring(value2 + 1) : text;
    }

    public static ListMultimap groupEntriesByClass(Set set1) {
        ListMultimap listMultimap = new ListMultimap(set1.size());
        Iterator iterator = set1.iterator();

        while (iterator.hasNext()) {
            ChangeLogMemberEntry changeLogMemberEntry = (ChangeLogMemberEntry) iterator.next();
            listMultimap.addValue(changeLogMemberEntry.getClassName(), changeLogMemberEntry);
        }

        return listMultimap;
    }

    public static MethodSignature createChangedMethodSignature(AbstractMethodInfo abstractMethodInfo,
            AddedParameter[] addedParameters1) {
        String text = ChangedMethodDescriptor.buildParameterDescriptor(
                MethodSignature.splitParameterDescriptors(abstractMethodInfo.getDescriptor()), addedParameters1
        );
        return new MethodSignature(abstractMethodInfo.getJvmName(), text, abstractMethodInfo.getReturnDescriptor());
    }

    public static String derivePackageName(String text, String text2, String text3) {
        int index = ZKMStringUtils.countChar(text, '.') + (text.length() > 0 ? 1 : 0);
        int count = ZKMStringUtils.countChar(text2, '.') + (text2.length() > 0 ? 1 : 0);
        int bc = ZKMStringUtils.countChar(text3, '.') + (text3.length() > 0 ? 1 : 0);
        String text4;
        if (index == count + 1) {
            text4 = text3 + "." + getSimpleName(text);
        } else if (index == count) {
            if (!text.equals(text2) && bc >= count) {
                text4 = getPackageName(text3) + "." + getSimpleName(text);
            } else {
                text4 = text3;
            }
        } else if (index < count) {
            text4 = text3;
        } else {
            int bd = 0;

            for (int i = 0; i < count; i++) {
                bd = text.indexOf(46, bd);
            }

            text4 = text3 + "." + text.substring(bd + 1);
        }

        return text4;
    }

    public static String readChangeLogEncoding(File file1) throws ZKMException, IOException {
        BufferedReader bufferedReader = null;
        ObservableHolder observableHolder = new ObservableHolder(null);
        String text = null;

        try {
            bufferedReader = ZKMFileUtils.openReaderDetectingCharset(file1, observableHolder);
            text = bufferedReader.readLine();
        } catch (IOException iOException1) {} finally {
            if (bufferedReader != null) {
                try {
                    bufferedReader.close();
                } catch (IOException iOException) {}
            }
        }

        if (text != null) {
            StringTokenizer stringTokenizer = new StringTokenizer(text);

            while (stringTokenizer.hasMoreTokens()) {
                String text2 = stringTokenizer.nextToken();
                if (text2.startsWith("encoding=")) {
                    if (text2.length() > "encoding=".length() + 2) {
                        String text3 = text2.substring("encoding=".length() + 1, text2.length() - 1).trim();
                        if (text3.trim().length() > 0) {
                            return text3.trim();
                        }
                    }
                    break;
                }
            }
        }

        return (String) observableHolder.getValue();
    }

    public static String describeSourceFile(String text, ScriptEnvironment scriptEnvironment1) {
        File file1 = new File(text);
        if (TempFileManager.isZkmTempFile(file1)) {
            String originalName = TempFileManager.getOriginalName(file1.getAbsolutePath());
            if (originalName != null) {
                return " : Original file is \"" + new File(originalName).getAbsolutePath() + "\"";
            }

            File file2 = scriptEnvironment1.getDefaultDirectory();
            File file3 = new File(file2, "ZKM_saved_ChangeLog.txt");
            if (file3.exists()) {
                file3.delete();
            }

            try {
                ZKMFileUtils.copyFile(text, file3.getAbsolutePath());
                return " : Contents saved to \"" + file3.getAbsolutePath() + "\"";
            } catch (IOException iOException) {
                return "";
            }
        } else {
            return "";
        }
    }

    public static String getPackageName(String text) {
        int value = text.lastIndexOf(46);
        return value == -1 ? "" : text.substring(0, value);
    }

    public static boolean isAggressiveMethodOverloading(final File file) throws ZKMException {
        BufferedReader openReader = null;
        try {
            openReader = ZKMFileUtils.openReader(file);
            final String line = openReader.readLine();
            if (line != null) {
                final StringTokenizer stringTokenizer = new StringTokenizer(line);
                while (stringTokenizer.hasMoreTokens()) {
                    if (stringTokenizer.nextToken().equals("aggessiveMethodOverloading")) {
                        return true;
                    }
                }
            }
        } catch (final IOException exception) {} finally {
            if (openReader != null) {
                try {
                    openReader.close();
                } catch (final IOException exception2) {}
            }
        }
        return false;
    }

    public void applyLooseParameterExclusions(MethodParameterExclusions methodParameterExclusions, Set set1,
            HashMap hashMap) {
        if (this.addedParametersByMethod != null) {
            boolean flag = false;
            HashMap hashMap1 = ZKMUtils.createHashMap(ZKMUtils.getPrimeCapacity(this.addedParametersByMethod.size()));
            Iterator iterator = this.addedParametersByMethod.entrySet().iterator();

            while (iterator.hasNext()) {
                Entry entry = (Entry) iterator.next();
                AbstractMethodInfo abstractMethodInfo = (AbstractMethodInfo) entry.getKey();
                AddedParameter[] addedParameters1 = (AddedParameter[]) entry.getValue();
                if (abstractMethodInfo.isProgramMember()) {
                    if (!methodParameterExclusions.isMethodExcluded((MethodInfo) abstractMethodInfo)) {
                        if (addedParameters1.length > 0) {
                            hashMap1.put(abstractMethodInfo, AddedParameter.EMPTY_ARRAY);
                            MethodSignature methodSignature1 = createChangedMethodSignature(abstractMethodInfo, addedParameters1);
                            this.logWarning(
                                    "Method '"
                                            + abstractMethodInfo.getModifierString()
                                            + " "
                                            + abstractMethodInfo.getOriginalNameWithParameters()
                                            + "' in class '"
                                            + abstractMethodInfo.getOriginalDottedName()
                                            + "' could not have its parameter list changed to '"
                                            + methodSignature1.formatSignature()
                                            + "' because it has been excluded and the input change log is specified as loose. Its parameter list will not be changed."
                            );
                            flag = true;
                        } else {
                            hashMap1.put(abstractMethodInfo, addedParameters1);
                        }
                    } else if (addedParameters1.length == 0) {
                        this.logWarning(
                                "Method '"
                                        + abstractMethodInfo.getModifierString()
                                        + " "
                                        + abstractMethodInfo.getOriginalNameWithParameters()
                                        + "' in class '"
                                        + abstractMethodInfo.getOriginalDottedName()
                                        + "' appears in the change log as not having its parameter list changed but it has not been excluded from parameter list changing. The method may have its parameter list changed because the change log is specified as loose. (A)"
                        );
                        flag = true;
                    } else {
                        hashMap1.put(abstractMethodInfo, addedParameters1);
                    }
                } else {
                    hashMap1.put(abstractMethodInfo, addedParameters1);
                }
            }

            if (flag) {
                Map map1 = this.addedParametersByMethod;
                this.addedParametersByMethod = hashMap1;
                map1.clear();
                this.checkAddedParameterClashes(hashMap);
            }
        } else {
            Iterator iterator1 = set1.iterator();

            while (iterator1.hasNext()) {
                MethodInfo methodInfo1 = (MethodInfo) iterator1.next();
                this.logWarning(
                        "Method '"
                                + methodInfo1.getModifierString()
                                + " "
                                + methodInfo1.getOriginalNameWithParameters()
                                + "' in class '"
                                + methodInfo1.getOriginalDottedName()
                                + "' appears in the change log as not having its parameter list changed but it has not been excluded from parameter list changing. The method may have its parameter list changed because the change log is specified as loose. (B)"
                );
            }
        }
    }

    public List getMethodsWithAddedParameters() {
        if (this.addedParametersByMethod != null) {
            ArrayList arrayList = new ArrayList(this.addedParametersByMethod.size());
            Iterator iterator = this.addedParametersByMethod.entrySet().iterator();

            while (iterator.hasNext()) {
                Entry entry = (Entry) iterator.next();
                AddedParameter[] addedParameters1 = (AddedParameter[]) entry.getValue();
                if (addedParameters1 != null && addedParameters1.length > 0) {
                    arrayList.add(entry.getKey());
                }
            }

            return arrayList;
        }
        return new ArrayList();
    }

    public void putPackageMapping(String text, String text2, boolean flag) {
        com.zelix.klassmaster.util.TwoKeyMap twoKeyMap = null;
        if (this.packageMappings == null) {
            int primeCapacity = ZKMUtils.getPrimeCapacity(Math.min(this.packageCount, 5));
            this.packageMappings = ZKMUtils.createHashMap(primeCapacity);
            this.reversePackageMappings = new TwoKeyMap(primeCapacity);
        }

        Map map1;
        if (text.length() > 0) {
            if (text2.length() == 0) {
                this.reportError("Default package is mapped to \"" + text + "\". Current version cannot handle remapping of default package name.");
                map1 = this.packageMappings;
            } else {
                map1 = this.packageMappings;
            }
        } else {
            map1 = this.packageMappings;
        }

        String text3 = ((java.lang.String) (map1.put(text2, text)));
        if (text3 != null && !text3.equals(text)) {
            this.reportError("Package \"" + text2 + "\" is mapped to \"" + text3 + "\" and \"" + text + "\"");
        }

        StringTokenizer stringTokenizer = new StringTokenizer(text2, ".");
        StringBuffer stringBuffer = new StringBuffer(text2.length());

        while (true) {
            if (!stringTokenizer.hasMoreTokens()) {
                twoKeyMap = this.reversePackageMappings;
                break;
            }

            String text4 = stringTokenizer.nextToken();
            if (stringBuffer.length() > 0) {
                stringBuffer.append(".");
            }

            stringBuffer.append(text4);
            if (stringBuffer.length() == text2.length()) {
                twoKeyMap = this.reversePackageMappings;
                break;
            }

            String text5 = stringBuffer.toString();
            if (!this.packageMappings.containsKey(text5)) {
                if (flag) {
                    this.reportError("Package \"" + text2 + "\" is not preceded by a mapping for \"" + text5 + "\"");
                } else {
                    this.packageMappings.put(text5, text5);
                    this.reversePackageMappings.putValue(text5, text5, text5);
                }
            }
        }

        String text6 = (String) twoKeyMap.putValue(text, text2, text2);
    }

    public void resolveMethodMappings(HashMap hashMap, HashMap hashMap1, ClassMemberLookup classMemberLookup1,
            CommonSuperTypeResolver commonSuperTypeResolver1,
            ClasspathClassLoader classpathClassLoader1) throws ZKMException, IOException {
        this.methodMappings = new TwoKeyMap(this.classCount);
        if (this.rawMethodMappings != null) {
            TwoKeyMap twoKeyMap = new TwoKeyMap(this.classCount);
            TwoKeyMap twoKeyMap1 = null;
            TwoKeyMap twoKeyMap2 = null;
            NestedMultiMap nestedMultiMap;
            if (this.hasParameterChangeData()) {
                twoKeyMap1 = new TwoKeyMap(this.classCount);
                twoKeyMap2 = new TwoKeyMap(this.classCount);
                Iterator iterator = this.addedParametersByMethod.entrySet().iterator();

                while (iterator.hasNext()) {
                    Entry entry = (Entry) iterator.next();
                    AbstractMethodInfo abstractMethodInfo = (AbstractMethodInfo) entry.getKey();
                    twoKeyMap2.putValue(abstractMethodInfo.getClassName(), abstractMethodInfo.getSignature(), entry.getValue());
                }

                nestedMultiMap = this.rawMethodMappings;
            } else {
                nestedMultiMap = this.rawMethodMappings;
            }

            Enumeration enumeration = nestedMultiMap.keys();

            while (enumeration.hasMoreElements()) {
                String text = (String) enumeration.nextElement();
                String text2 = ZKMUtils.dotsToSlashes(text);
                String text3 = (String) hashMap.get(text2);
                String text4;
                if (text3 == null) {
                    text3 = text2;
                    text4 = text;
                } else {
                    text4 = ZKMUtils.slashesToDots(text3);
                }

                String text5 = ClassFileBase.stripPackage(text2);
                ClassFileBase.stripPackage(text3);
                ClassFileBase classFileBase = ClassHierarchyNode.findClassFile(text3);
                if (classFileBase == null) {
                    classFileBase = classpathClassLoader1.findClassFile(text2);
                    nestedMultiMap = this.rawMethodMappings;
                } else {
                    nestedMultiMap = this.rawMethodMappings;
                }

                Iterator iterator1 = nestedMultiMap.getMultimap(text).entrySet().iterator();

                while (iterator1.hasNext()) {
                    Entry entry1 = (Entry) iterator1.next();
                    ChangeLogMemberKey changeLogMemberKey = (ChangeLogMemberKey) entry1.getKey();
                    String name = changeLogMemberKey.getName();
                    String type = changeLogMemberKey.getType();
                    String parameterTypes = changeLogMemberKey.getParameterTypes();
                    String text6 = MethodSignature.parseParameterList(parameterTypes, hashMap);
                    List list1 = (List) entry1.getValue();
                    if (this.methodsHaveReturnTypes) {
                        int bc = list1.size();
                        if (bc == 1) {
                            NewNameMapping newNameMapping2 = (NewNameMapping) list1.get(0);
                            String text7 = MethodSignature.javaTypeToDescriptor(type, hashMap);
                            String name2 = changeLogMemberKey.getName();
                            String newName = newNameMapping2.getNewName();
                            ChangeLogMethodSignature changeLogMethodSignature1 = new ChangeLogMethodSignature(
                                    newName, text6, text7, newNameMapping2.isParametersObfuscated()
                            );
                            MethodSignature methodSignature2 = new MethodSignature(name2, text6, text7);
                            if (classFileBase.isProgramClass()) {
                                if (classMemberLookup1.declaresMethod(methodSignature2, (ProgramClass) classFileBase)) {
                                    this.putResolvedMethodMapping(
                                            text, text4, methodSignature2, changeLogMethodSignature1, hashMap1, twoKeyMap, twoKeyMap1, twoKeyMap2
                                    );
                                }
                            } else {
                                AbstractMethodInfo abstractMethodInfo1 = classFileBase.findMethod(methodSignature2);
                                if (abstractMethodInfo1 != null) {
                                    this.putResolvedMethodMapping(
                                            text, text4, methodSignature2, changeLogMethodSignature1, hashMap1, twoKeyMap, twoKeyMap1, twoKeyMap2
                                    );
                                } else if (!changeLogMemberKey.isPrivate() && !name2.equals("<clinit>")) {
                                    this.logWarning(
                                            "Contains method '"
                                                    + methodSignature2.formatDeclaration(hashMap1)
                                                    + "' in class '"
                                                    + text
                                                    + "' but there is no corresponding method in "
                                                    + classFileBase.getLocationName()
                                                    + " (1)."
                                    );
                                }
                            }
                        } else if (bc > 1) {
                            this.reportError(
                                    "Methods with the signature \""
                                            + name
                                            + "("
                                            + parameterTypes
                                            + ")\" in class \""
                                            + text
                                            + "\" appears "
                                            + bc
                                            + " times but there are no method return types to distinguish them."
                            );
                        }
                    } else {
                        String newName2 = null;

                        for (int i = 0; i < list1.size(); i++) {
                            NewNameMapping newNameMapping = (NewNameMapping) list1.get(i);
                            if (newName2 == null) {
                                newName2 = newNameMapping.getNewName();
                            } else if (!newNameMapping.getNewName().equals(newName2)) {
                                this.reportError(
                                        "Two methods with the signature \""
                                                + name
                                                + "("
                                                + parameterTypes
                                                + ")\" in class \""
                                                + text
                                                + "\" are mapped to the different new method names \""
                                                + newName2
                                                + "\" and \""
                                                + newNameMapping.getNewName()
                                                + "\""
                                );
                            }
                        }

                        FieldNameTypeSignature fieldNameTypeSignature = new FieldNameTypeSignature(name, text6);
                        AbstractMethodInfo[] abstractMethodInfos;
                        if (classFileBase.isProgramClass()) {
                            abstractMethodInfos = classMemberLookup1.findMatchingMethods((ProgramClass) classFileBase, fieldNameTypeSignature);
                        } else {
                            abstractMethodInfos = classFileBase.findMethodsByNameAndType(fieldNameTypeSignature);
                        }

                        if (abstractMethodInfos == null) {
                            if (!classFileBase.isProgramClass()) {
                                this.logWarning(
                                        "Contains method '"
                                                + fieldNameTypeSignature.getNameWithParameters(hashMap1)
                                                + "' in class '"
                                                + text
                                                + "' but there is no corresponding method in "
                                                + classFileBase.getLocationName()
                                                + " (2)."
                                );
                            }
                        } else {
                            Comparator<AbstractMethodInfo> comparator1 = (abstractMethodInfo2, abstractMethodInfo3) -> {
                                try {
                                    if (abstractMethodInfo2.equals(abstractMethodInfo3)) {
                                        return 0;
                                    }
                                    return ClassRepository.hasCompatibleSignature(abstractMethodInfo2, abstractMethodInfo3, commonSuperTypeResolver1) ? 1 : -1;
                                } catch (Throwable throwable) {
                                    throw ZKMUtils.<RuntimeException>sneakyThrow(throwable);
                                }
                            };
                            Arrays.sort(abstractMethodInfos, comparator1);

                            for (int i = 0; i < list1.size(); i++) {
                                if (i < abstractMethodInfos.length) {
                                    String returnDescriptor = abstractMethodInfos[0].getSignature().getReturnDescriptor();
                                    NewNameMapping newNameMapping1 = (NewNameMapping) list1.get(i);
                                    String name3 = changeLogMemberKey.getName();
                                    String newName3 = newNameMapping1.getNewName();
                                    if (name3.equals(text5)) {
                                        name3 = "<init>";
                                        newName3 = "<init>";
                                    }

                                    MethodSignature methodSignature1 = new MethodSignature(name3, text6, returnDescriptor);
                                    ChangeLogMethodSignature changeLogMethodSignature = new ChangeLogMethodSignature(newName3, text6, returnDescriptor, false);
                                    this.putResolvedMethodMapping(
                                            text, text4, methodSignature1, changeLogMethodSignature, hashMap1, twoKeyMap, twoKeyMap1, twoKeyMap2
                                    );
                                }
                            }
                        }
                    }
                }
            }

            this.rawMethodMappings = null;
        }
    }

    public String getReferenceObfuscationClass() {
        return this.referenceObfuscationClass;
    }

    @Override
    public void setReferenceObfuscationClass(Object context) {
        this.referenceObfuscationClass = (String) context;
    }

    public MethodSignature withAddedParameters(MethodSignature methodSignature1, Object context, TwoKeyMap twoKeyMap) {
        AddedParameter[] addedParameters1 = (AddedParameter[]) twoKeyMap.getValue(context, methodSignature1);
        if (addedParameters1 == null) {
            return methodSignature1;
        }

        String text = ChangedMethodDescriptor.buildParameterDescriptor(
                MethodSignature.splitParameterDescriptors(methodSignature1.getParameterDescriptor()), addedParameters1
        );
        return new MethodSignature(methodSignature1.getName(), text, methodSignature1.getReturnDescriptor());
    }

    @Override
    public void addMemberFlowObfuscationData(Object context, Object list) {
        String text = (String) context;
        ChangeLogSimpleNode.getOpaqueStrings();
        if (this.classMappings != null && this.classMappings.containsKey(text)) {
            String text2 = (String) this.classMappings.get(text);
            String text3 = (String) ((List) list).get(0);

            try {
                int[] values = AbstractChangeLog.decodeIntPair(text3, ZKMUtils.dotsToSlashes(text2));
                ChangeLogMemberEntry changeLogMemberEntry = (ChangeLogMemberEntry) this.flowEntryList.get(values[0]);
                ChangeLogMemberEntry changeLogMemberEntry1 = (ChangeLogMemberEntry) this.flowEntryList.get(values[1]);
                if (changeLogMemberEntry != null && changeLogMemberEntry1 != null) {
                    ObjectPair objectPair = new ObjectPair(changeLogMemberEntry, changeLogMemberEntry1);
                    this.memberClassEntries.put(text, objectPair);
                }
            } catch (NumberFormatException numberFormatException) {
                this.reportError("Corrupt Data:  '" + text3 + "' for " + "MemberClass:" + " '" + text + "' => '" + text2 + "' (D)");
            } catch (IndexOutOfBoundsException indexOutOfBoundsException) {
                this.reportError("Corrupt Data:  '" + text3 + "' for " + "MemberClass:" + " '" + text + "' => '" + text2 + "' (E)");
            }
        } else {
            String text4 = "MemberClass: '" + text + "' does not exist in the main body of the change log";
            this.reportError(text4);
        }
    }

    public void mergeTraceBackEntries(ChangeLogMapping changeLogMapping2, Map map1) throws ZKMException, IOException {
        if (this.traceBackEntries == null) {
            this.traceBackEntries = ZKMUtils.createHashSetFrom(changeLogMapping2.traceBackEntries);
        } else {
            ArrayList arrayList = new ArrayList(changeLogMapping2.traceBackEntries);
            Collections.sort(arrayList);
            String text = null;
            ListMultimap listMultimap = groupEntriesByClass(this.traceBackEntries);
            ArrayList arrayList1 = null;
            Iterator iterator = arrayList.iterator();

            while (iterator.hasNext()) {
                ChangeLogMemberEntry changeLogMemberEntry = (ChangeLogMemberEntry) iterator.next();
                String className = changeLogMemberEntry.getClassName();
                if (text == null || !className.equals(text)) {
                    text = className;
                    List list1 = listMultimap.getValues(className);
                    if (list1 != null) {
                        arrayList1 = new ArrayList(list1);
                        Collections.sort(arrayList1);
                    } else {
                        arrayList1 = null;
                    }
                }

                Set set1;
                if (arrayList1 != null) {
                    if (arrayList1.size() > 0) {
                        if (changeLogMemberEntry.getFieldName() == null) {
                            ChangeLogMemberEntry changeLogMemberEntry3 = (ChangeLogMemberEntry) arrayList1.remove(0);
                            map1.put(new IdentityValueHolder(changeLogMemberEntry), new IdentityValueHolder(changeLogMemberEntry3));
                            continue;
                        }

                        ChangeLogMemberEntry changeLogMemberEntry2 = null;
                        int index = arrayList1.indexOf(changeLogMemberEntry);
                        if (index > -1) {
                            changeLogMemberEntry2 = (ChangeLogMemberEntry) arrayList1.remove(index);
                        }

                        if (changeLogMemberEntry2 != null) {
                            if (!changeLogMemberEntry2.getFieldDescriptor().equals(changeLogMemberEntry.getFieldDescriptor())) {
                                this.logError(
                                        "Field '"
                                                + changeLogMemberEntry2.getFieldName()
                                                + "' in class '"
                                                + className
                                                + "' has type '"
                                                + ConstantPoolEntry.descriptorToJavaType(changeLogMemberEntry2.getFieldDescriptor())
                                                + "' in this log but type '"
                                                + ConstantPoolEntry.descriptorToJavaType(changeLogMemberEntry.getFieldDescriptor())
                                                + "' in '"
                                                + changeLogMapping2.changeLogName
                                                + "'. Logs could not be fully merged. You must distribute this application as a whole. (1)"
                                );
                            }

                            if (changeLogMemberEntry.hasSetterMethod()) {
                                if (changeLogMemberEntry2.hasSetterMethod()) {
                                    if (!changeLogMemberEntry2.getSetterMethodName().equals(changeLogMemberEntry.getSetterMethodName())) {
                                        this.logError(
                                                "Method '"
                                                        + changeLogMemberEntry2.getSetterMethodName()
                                                        + '('
                                                        + changeLogMemberEntry2.getFieldTypeName()
                                                        + ")' in class '"
                                                        + className
                                                        + "' in this log is inconsistent with method '"
                                                        + changeLogMemberEntry.getSetterMethodName()
                                                        + '('
                                                        + changeLogMemberEntry.getFieldTypeName()
                                                        + ")' in '"
                                                        + changeLogMapping2.changeLogName
                                                        + "'. Logs could not be fully merged. You must distribute this application as a whole. (1)"
                                        );
                                    }

                                    if (!changeLogMemberEntry2.getGetterMethodName().equals(changeLogMemberEntry.getGetterMethodName())) {
                                        this.logError(
                                                "Method '"
                                                        + changeLogMemberEntry2.getFieldTypeName()
                                                        + " "
                                                        + changeLogMemberEntry2.getGetterMethodName()
                                                        + "()' in class '"
                                                        + className
                                                        + "' in this log is inconsistent with method '"
                                                        + changeLogMemberEntry.getFieldTypeName()
                                                        + " "
                                                        + changeLogMemberEntry.getGetterMethodName()
                                                        + "()' in '"
                                                        + changeLogMapping2.changeLogName
                                                        + "'. Logs could not be fully merged. You must distribute this application as a whole. (1)"
                                        );
                                    }

                                    if (changeLogMemberEntry2.getAltGetterMethodName() != null
                                            && !changeLogMemberEntry2.getAltGetterMethodName().equals(changeLogMemberEntry.getAltGetterMethodName())) {
                                        this.logError(
                                                "Method '"
                                                        + changeLogMemberEntry2.getFieldTypeName()
                                                        + " "
                                                        + changeLogMemberEntry2.getAltGetterMethodName()
                                                        + "()' in class '"
                                                        + className
                                                        + "' in this log is inconsistent with method '"
                                                        + changeLogMemberEntry.getFieldTypeName()
                                                        + " "
                                                        + changeLogMemberEntry.getAltGetterMethodName()
                                                        + "()' in '"
                                                        + changeLogMapping2.changeLogName
                                                        + "'. Logs could not be fully merged. You must distribute this application as a whole. (1)"
                                        );
                                    }

                                    if (changeLogMemberEntry2.isAlternateVariant() != changeLogMemberEntry.isAlternateVariant()) {
                                        this.logError(
                                                "Field '"
                                                        + changeLogMemberEntry2.getFieldName()
                                                        + "' in class '"
                                                        + className
                                                        + "' in this log is inconsistent in nature with the equivalent field in '"
                                                        + changeLogMapping2.changeLogName
                                                        + "'. Logs could not be fully merged. You must distribute this application as a whole. (1)"
                                        );
                                    }
                                } else {
                                    changeLogMemberEntry2.setSetterMethodName(changeLogMemberEntry.getSetterMethodName());
                                    changeLogMemberEntry2.setGetterMethodName(changeLogMemberEntry.getGetterMethodName());
                                    changeLogMemberEntry2.setAltGetterMethodName(changeLogMemberEntry.getAltGetterMethodName());
                                    changeLogMemberEntry2.setNewSetterMethodName(changeLogMemberEntry.getNewSetterMethodName());
                                    changeLogMemberEntry2.setNewGetterMethodName(changeLogMemberEntry.getNewGetterMethodName());
                                    changeLogMemberEntry2.setNewAltGetterMethodName(changeLogMemberEntry.getNewAltGetterMethodName());
                                    changeLogMemberEntry2.setAlternateVariant(changeLogMemberEntry.isAlternateVariant());
                                }
                            }

                            map1.put(new IdentityValueHolder(changeLogMemberEntry), new IdentityValueHolder(changeLogMemberEntry2));
                        } else {
                            Iterator iterator1 = arrayList1.iterator();

                            while (iterator1.hasNext()) {
                                ChangeLogMemberEntry changeLogMemberEntry1 = (ChangeLogMemberEntry) iterator1.next();
                                if (changeLogMemberEntry1.getFieldName() == null) {
                                    changeLogMemberEntry2 = changeLogMemberEntry1;
                                    iterator1.remove();
                                }
                            }

                            if (changeLogMemberEntry2 != null) {
                                this.traceBackEntries.remove(changeLogMemberEntry2);
                                this.traceBackEntries.add(changeLogMemberEntry);
                                map1.put(new IdentityValueHolder(changeLogMemberEntry2), new IdentityValueHolder(changeLogMemberEntry));
                            } else {
                                this.traceBackEntries.add(changeLogMemberEntry);
                            }
                        }
                        continue;
                    }

                    set1 = this.traceBackEntries;
                } else {
                    set1 = this.traceBackEntries;
                }

                set1.add(changeLogMemberEntry);
            }
        }
    }

    public boolean isNewClassName(String text) throws IOException {
        return this.reverseClassMappings != null && this.reverseClassMappings.containsKey(ZKMUtils.slashesToDots(text));
    }

    @Override
    public void addSourceNameMapping(Object context, Object context2) {
        if (this.sourceNameMappings == null) {
            this.sourceNameMappings = ZKMUtils.createHashMap(ZKMUtils.getPrimeCapacity(this.classCount));
        }

        this.sourceNameMappings.put(context, context2);
    }

    public ArrayList getOldClassNames() {
        ArrayList arrayList = new ArrayList(this.classCount);
        if (this.classMappings != null) {
            CollectionSnapshotEnumeration collectionSnapshotEnumeration = new CollectionSnapshotEnumeration(this.classMappings.keySet());

            while (collectionSnapshotEnumeration.hasMoreElements()) {
                String text = (String) collectionSnapshotEnumeration.nextElement();
                arrayList.add(ZKMUtils.dotsToSlashes(text));
            }
        }

        return arrayList;
    }

    @Override
    public void addPackageFlowObfuscationData(Object context, Object context2,
            Object list) throws ZKMException, IOException {
        String text = (String) context;
        List list1 = (List) list;
        String text2 = (String) context2;
        if (!this.errorsFound) {
            this.addFlowObfuscationEntry(text2, list1, false, "ForwardClass:", text);
        }
    }

    public void logMessage(String text) {
        this.scriptEnvironment.logMessage("Input change log '" + this.changeLogName + "': " + text + this.getSourceFileSuffix());
    }

    public String getNewPackageName(String text) throws IOException {
        if (this.packageMappings == null) {
            return null;
        }

        String text2 = (String) this.packageMappings.get(ZKMUtils.slashesToDots(text));
        if (text2 == null) {
            return null;
        }

        String text3 = ZKMUtils.dotsToSlashes(text2);
        return text3.equals(text) ? null : text3;
    }

    public String getNewClassName(String text) throws IOException {
        if (this.classMappings == null) {
            return null;
        }

        String text2 = ZKMUtils.slashesToDots(text);
        String text3 = (String) this.classMappings.get(text2);
        return text3 != null && !text3.equals(text2) ? ZKMUtils.dotsToSlashes(text3) : null;
    }

    public String getModuleReferenceObfuscationClass(Object context) {
        return (String) this.moduleReferenceObfuscationClasses.get(context);
    }

    public boolean hasLineNumberMappings() {
        return this.lineNumberMappings != null && this.lineNumberMappings.getKeyCount() > 0;
    }

    public boolean hasAddedParameters(Object context) {
        if (this.addedParametersByMethod == null) {
            return false;
        }

        AddedParameter[] addedParameters1 = (AddedParameter[]) this.addedParametersByMethod.get(context);
        return addedParameters1 == null ? false : addedParameters1.length > 0;
    }

    @Override
    public void incrementClassCount() {
        this.classCount++;
    }

    public Enumeration getSortedTraceBackEntries() {
        ArrayList arrayList = new ArrayList(this.traceBackEntries);
        Collections.sort(arrayList);
        return Collections.enumeration(arrayList);
    }

    @Override
    public void addModuleMethodParameterChangeClasses(Object list, Object context) {
        List list1 = (List) list;
        ObjectTriple objectTriple = new ObjectTriple(list1.get(0), list1.get(1), list1.get(2));
        Map map1;
        if (this.canonicalClassTriples.containsKey(objectTriple)) {
            objectTriple = (ObjectTriple) this.canonicalClassTriples.get(objectTriple);
            map1 = this.moduleMethodParameterChangeClasses;
        } else {
            map1 = this.moduleMethodParameterChangeClasses;
        }

        map1.put(context, objectTriple);
    }

    public Set getPackagesMappedTo(String text) throws IOException {
        if (this.reversePackageMappings == null) {
            return null;
        }

        Map map1 = this.reversePackageMappings.getInnerMap(ZKMUtils.slashesToDots(text));
        if (map1 == null) {
            return null;
        }

        HashSet hashSet = ZKMUtils.createHashSet(ZKMUtils.getPrimeCapacity(map1.size()));
        Iterator iterator = map1.keySet().iterator();

        while (iterator.hasNext()) {
            String text2 = ZKMUtils.dotsToSlashes((String) iterator.next());
            hashSet.add(text2);
        }

        return hashSet;
    }

    public boolean containsMethodMapping(String text, String text2, String[] strings, String text3) throws IOException {
        if (this.rawMethodMappings != null) {
            String text4 = ZKMUtils.slashesToDots(text);
            String text5 = this.joinTypeNames(strings);
            String text6 = text3;
            String text7 = text5;
            String text8 = text2;
            ChangeLogMemberKey changeLogMemberKey = this.createMethodKey(text8, text7, text6);
            return this.rawMethodMappings.containsInnerKey(text4, changeLogMemberKey);
        }
        return false;
    }

    public boolean hasPackageMapping(String text) throws IOException {
        return this.packageMappings != null && this.packageMappings.containsKey(ZKMUtils.slashesToDots(text));
    }

    public void checkAddedParameterClashes(HashMap hashMap) {
        TwoKeyMap twoKeyMap = new TwoKeyMap();
        TwoKeyMap twoKeyMap1 = new TwoKeyMap();
        Iterator iterator = this.addedParametersByMethod.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry entry = (Entry) iterator.next();
            AbstractMethodInfo abstractMethodInfo = (AbstractMethodInfo) entry.getKey();
            MethodSignature methodSignature1 = abstractMethodInfo.getOriginalSignature();
            String text = ChangedMethodDescriptor.buildParameterDescriptor(
                    MethodSignature.splitParameterDescriptors(abstractMethodInfo.getParameterDescriptor()), (AddedParameter[]) entry.getValue()
            );
            MethodSignature methodSignature2 = new MethodSignature(abstractMethodInfo.getJvmName(), text, abstractMethodInfo.getReturnDescriptor());
            if ((MethodSignature) twoKeyMap.putValue(abstractMethodInfo.getOwningClass(), methodSignature1, methodSignature2) != null) {
                MethodSignature methodSignature3 = MethodSignature.remapClassNames(methodSignature2, hashMap);
                this.reportError(
                        "Method '"
                                + abstractMethodInfo.getModifierString()
                                + " "
                                + abstractMethodInfo.toOriginalDisplayString()
                                + "' in class '"
                                + abstractMethodInfo.getOriginalDottedName()
                                + "' could not be changed to '"
                                + methodSignature3
                                + "' because of a method signature clash."
                );
            }

            MethodSignature methodSignature5 = (MethodSignature) twoKeyMap1.putValue(abstractMethodInfo.getOwningClass(), methodSignature2, methodSignature1);
            if (methodSignature5 != null) {
                MethodSignature methodSignature4 = MethodSignature.remapClassNames(methodSignature2, hashMap);
                this.reportError(
                        "Method '"
                                + abstractMethodInfo.getModifierString()
                                + " "
                                + abstractMethodInfo.toOriginalDisplayString()
                                + "' in class '"
                                + abstractMethodInfo.getOriginalDottedName()
                                + "' could not be changed to '"
                                + methodSignature4
                                + "' because of a method '"
                                + methodSignature5
                                + "' is mapped to the same new signature."
                );
            }
        }
    }

    public boolean hasErrors() {
        return this.errorsFound;
    }

    public ChangeLogMethodSignature reconcileInheritedMethodMapping(String text, String text2,
            MethodSignature methodSignature1, ChangeLogMethodSignature changeLogMethodSignature,
            HashMap hashMap) throws IOException {
        String text3 = ZKMUtils.slashesToDots(text2);
        String text4 = ZKMUtils.slashesToDots(text);
        MethodSignature methodSignature2 = (MethodSignature) this.methodMappings.removeValue(text4, methodSignature1);
        ChangeLogMethodSignature changeLogMethodSignature1 = (ChangeLogMethodSignature) this.methodMappings
                .putValue(text3, methodSignature1, changeLogMethodSignature);
        if (changeLogMethodSignature1 != null && !changeLogMethodSignature1.equals(changeLogMethodSignature)) {
            String text5 = (String) hashMap.get(text);
            if (text5 == null) {
                text5 = text4;
            }

            String text6 = (String) hashMap.get(text2);
            if (text6 == null) {
                text6 = text3;
            }

            String text7 = "Method '"
                    + methodSignature1.getNameWithParameters(hashMap)
                    + " in class '"
                    + text5
                    + "' is mapped to new name '"
                    + changeLogMethodSignature.getName()
                    + "' but the corresponding method in class '"
                    + text6
                    + "' is mapped to new name '"
                    + changeLogMethodSignature1.getName()
                    + "'. Using mapping of '"
                    + changeLogMethodSignature1.getName()
                    + "' for both methods.";
            this.logWarning(text7);
            this.methodMappings.putValue(text3, methodSignature1, changeLogMethodSignature1);
            return changeLogMethodSignature1;
        }
        return changeLogMethodSignature;
    }

    public ListMultimap getSortedForwardClassEntries() {
        ListMultimap listMultimap = new ListMultimap(this.forwardClassEntries.getKeyCount());
        Enumeration enumeration = this.forwardClassEntries.keys();

        while (enumeration.hasMoreElements()) {
            String text = (String) enumeration.nextElement();
            Set set1 = this.forwardClassEntries.getValues(text);
            ArrayList arrayList = new ArrayList(set1.size());
            Iterator iterator = set1.iterator();

            while (iterator.hasNext()) {
                ChangeLogMemberEntry changeLogMemberEntry = (ChangeLogMemberEntry) iterator.next();
                arrayList.add(changeLogMemberEntry);
            }

            Collections.sort(arrayList);
            listMultimap.putValues(text, arrayList);
        }

        return listMultimap;
    }

    public MethodSignature getNewMethodSignature(String text, Object context) throws IOException {
        if (this.methodMappings == null) {
            return null;
        }
        ChangeLogMethodSignature changeLogMethodSignature = (ChangeLogMethodSignature) this.methodMappings.getValue(ZKMUtils.slashesToDots(text), context);
        if (changeLogMethodSignature != null) {
            return changeLogMethodSignature.isParametersObfuscated()
                    ? new MethodSignature(changeLogMethodSignature.getName(), "([Ljava/lang/Object;)", changeLogMethodSignature.getReturnDescriptor())
                    : new MethodSignature(
                    changeLogMethodSignature.getName(), changeLogMethodSignature.getParameterDescriptor(), changeLogMethodSignature.getReturnDescriptor()
            );
        }
        return null;
    }

    public ChangeLogClassKey findFieldKeyByHash(String text, Object context) {
        Iterator iterator = this.rawFieldMappings.getMultimap(text).keySet().iterator();

        while (iterator.hasNext()) {
            ChangeLogClassKey changeLogClassKey = (ChangeLogClassKey) iterator.next();
            if (ZKMUtils.md5Hex(changeLogClassKey.getName() + " " + MethodSignature.javaTypeToDescriptor(changeLogClassKey.getType()) + "java.lang.Object[]")
                    .equals(context)) {
                return changeLogClassKey;
            }
        }

        return null;
    }

    public void putRawMethodMapping(Object context, ChangeLogMemberKey changeLogMemberKey, Object context2) {
        if (this.rawMethodMappings == null) {
            this.rawMethodMappings = new NestedMultiMap(this.classCount, 5, 5);
        }

        this.rawMethodMappings.addValue(context, changeLogMemberKey, context2);
        if (changeLogMemberKey.getType() != null) {
            this.methodsHaveReturnTypes = true;
        } else {
            this.methodsHaveReturnTypes = false;
        }
    }

    public ArrayList listFieldEntries(String text) {
        ArrayList arrayList = new ArrayList();
        if (this.rawFieldMappings != null) {
            ListMultimap listMultimap = this.rawFieldMappings.getMultimap(text);
            if (listMultimap != null) {
                Enumeration enumeration = listMultimap.keys();

                while (enumeration.hasMoreElements()) {
                    ChangeLogClassKey changeLogClassKey = (ChangeLogClassKey) enumeration.nextElement();
                    StringBuilder stringBuilder = new StringBuilder();
                    stringBuilder.append(changeLogClassKey.getType());
                    stringBuilder.append(" ");
                    stringBuilder.append(changeLogClassKey.getName());
                    arrayList.add(stringBuilder.toString());
                }
            }
        }

        return arrayList;
    }

    public ObjectTriple getModuleMethodParameterChangeClasses(Object context) {
        return (ObjectTriple) this.moduleMethodParameterChangeClasses.get(context);
    }

    public boolean hasFlowData(String text) throws IOException {
        return this.flowDataClasses.contains(ZKMUtils.slashesToDots(text));
    }

    public AddedParameter[] reconcileAddedParameters(AbstractMethodInfo abstractMethodInfo,
            AbstractMethodInfo abstractMethodInfo1, AddedParameter[] addedParameters1) {
        AddedParameter[] addedParameters3 = (AddedParameter[]) this.addedParametersByMethod.remove(abstractMethodInfo);
        boolean addedParametersEntry = this.hasAddedParametersEntry(abstractMethodInfo1);
        AddedParameter[] addedParameters2 = ((com.zelix.klassmaster.obfuscator.parameters.AddedParameter[]) (this.addedParametersByMethod.put(abstractMethodInfo1, addedParameters1)));
        if (addedParametersEntry) {
            if (addedParameters1.length == 0 && addedParameters2.length > 0) {
                MethodSignature methodSignature4 = createChangedMethodSignature(abstractMethodInfo1, addedParameters1);
                String text = "Method '"
                        + abstractMethodInfo.getOriginalNameWithParameters()
                        + " in class '"
                        + abstractMethodInfo.getOriginalDottedName()
                        + "' is specified to have no parameter list change but the corresponding method in class '"
                        + abstractMethodInfo1.getOriginalDottedName()
                        + "' is mapped to new parameter list '"
                        + methodSignature4.toDeclarationString()
                        + "'. Using mapping of '"
                        + methodSignature4.toDeclarationString()
                        + "' for both methods.";
                this.logWarning(text);
                this.addedParametersByMethod.put(abstractMethodInfo1, addedParameters2);
                return addedParameters2;
            }

            if (addedParameters1.length > 0 && addedParameters2.length == 0) {
                MethodSignature methodSignature3 = createChangedMethodSignature(abstractMethodInfo, addedParameters1);
                String text2 = "Method '"
                        + abstractMethodInfo.getOriginalNameWithParameters()
                        + " in class '"
                        + abstractMethodInfo.getOriginalDottedName()
                        + "' is mapped to new parameter list '"
                        + methodSignature3.toDeclarationString()
                        + "' but the corresponding method in class '"
                        + abstractMethodInfo1.getOriginalDottedName()
                        + "' is specified to have no parameter list change. Using a specification of no parameter list change for both methods.";
                this.logWarning(text2);
                this.addedParametersByMethod.put(abstractMethodInfo1, addedParameters2);
                return addedParameters2;
            }

            if (!ZKMUtils.arraysEqual(addedParameters1, addedParameters2)) {
                MethodSignature methodSignature1 = createChangedMethodSignature(abstractMethodInfo, addedParameters1);
                MethodSignature methodSignature2 = createChangedMethodSignature(abstractMethodInfo1, addedParameters1);
                String text3 = "Method '"
                        + abstractMethodInfo.getOriginalNameWithParameters()
                        + " in class '"
                        + abstractMethodInfo.getOriginalDottedName()
                        + "' is mapped to parameter list '"
                        + methodSignature1.toDeclarationString()
                        + "' but the corresponding method in class '"
                        + abstractMethodInfo1.getOriginalDottedName()
                        + "' is mapped to parameter list '"
                        + methodSignature2.toDeclarationString()
                        + "'. Using mapping of '"
                        + methodSignature2.toDeclarationString()
                        + "' for both methods.";
                this.logWarning(text3);
                this.addedParametersByMethod.put(abstractMethodInfo1, addedParameters2);
                return addedParameters2;
            }
        }

        return addedParameters1;
    }

    public void logWarning(String text) {
        this.scriptEnvironment.logWarning("Input change log '" + this.changeLogName + "': " + text + this.getSourceFileSuffix());
    }

    public boolean hasNewPackageName(String text) throws IOException {
        return this.getNewPackageName(text) != null;
    }

    public Enumeration getRenamedFields(String text) throws IOException {
        String text2 = text;
        text2 = ZKMUtils.slashesToDots(text2);
        if (this.reverseFieldMappings != null) {
            Map map1 = this.reverseFieldMappings.getInnerMap(text2);
            if (map1 != null) {
                ArrayList arrayList = new ArrayList(map1.size());
                Iterator iterator = map1.entrySet().iterator();

                while (iterator.hasNext()) {
                    Entry entry = (Entry) iterator.next();
                    FieldSignature fieldSignature = (FieldSignature) entry.getKey();
                    FieldSignature fieldSignature1 = (FieldSignature) entry.getValue();
                    if (!fieldSignature.equals(fieldSignature1)) {
                        arrayList.add(fieldSignature);
                    }
                }

                return Collections.enumeration(arrayList);
            }
        }

        return null;
    }

    public void mergePackageMappings(ChangeLogMapping changeLogMapping2) {
        ArrayList arrayList = new ArrayList(changeLogMapping2.packageMappings.keySet());
        Collections.sort(arrayList);
        int count = arrayList.size();

        for (int i = 0; i < count; i++) {
            String text = (String) arrayList.get(i);
            if (this.packageMappings != null && this.packageMappings.containsKey(text)) {
                String text2 = (String) this.packageMappings.get(text);
                String text3 = (String) changeLogMapping2.packageMappings.get(text);
                if (!text2.equals(text3)) {
                    this.logWarning(
                            "Package name \""
                                    + text
                                    + "\" mapping clash while merging with \""
                                    + changeLogMapping2.changeLogName
                                    + "\". Will be mapped to \""
                                    + text2
                                    + "\" and not \""
                                    + text3
                                    + "\""
                    );
                }
            } else {
                String text4 = (String) changeLogMapping2.packageMappings.get(text);
                int bc = text.lastIndexOf(46);
                if (bc == -1) {
                    this.putPackageMapping(text4, text, false);
                } else {
                    String text5 = text.substring(0, bc);
                    String text6 = (String) this.packageMappings.get(text5);
                    String text7 = (String) changeLogMapping2.packageMappings.get(text5);
                    if (text7.equals(text4)) {
                        this.putPackageMapping(text6, text, false);
                        if (!text4.equals(text6)) {
                            this.logWarning(
                                    "Package name \""
                                            + text
                                            + "\" partial mapping clash (A) while merging with \""
                                            + changeLogMapping2.changeLogName
                                            + "\". Will be mapped to \""
                                            + text6
                                            + "\" and not \""
                                            + text4
                                            + "\""
                            );
                        }
                    } else {
                        int bd = ZKMStringUtils.countChar(text4, '.') + 1;
                        String text8;
                        if (ZKMStringUtils.countChar(text7, '.') + 1 >= bd) {
                            text8 = text6;
                        } else {
                            int be = text4.lastIndexOf(46);
                            String text9 = text4.substring(be + 1);
                            text8 = text6 + "." + text9;
                        }

                        this.putPackageMapping(text8, text, false);
                        if (!text4.equals(text8)) {
                            this.logWarning(
                                    "Package name \""
                                            + text
                                            + "\" partial mapping clash (B) while merging with \""
                                            + changeLogMapping2.changeLogName
                                            + "\". Will be mapped to \""
                                            + text8
                                            + "\" and not \""
                                            + text4
                                            + "\""
                            );
                        }
                    }
                }
            }
        }
    }

    public ChangeLogMethodSignature lookupMethodMapping(String text, Object context) throws IOException {
        return this.methodMappings == null ? null : (ChangeLogMethodSignature) this.methodMappings.getValue(ZKMUtils.slashesToDots(text), context);
    }

    public ArrayList getMethodMappingPairs(String text) throws IOException {
        String text2 = text;
        text2 = ZKMUtils.slashesToDots(text2);
        if (this.methodMappings != null) {
            Map map1 = this.methodMappings.getInnerMap(text2);
            if (map1 != null) {
                ArrayList arrayList = new ArrayList();
                Iterator iterator = map1.entrySet().iterator();

                while (iterator.hasNext()) {
                    Entry entry = (Entry) iterator.next();
                    arrayList.add(new ObjectPair(entry.getKey(), entry.getValue()));
                }

                return arrayList;
            }
        }

        return null;
    }

    public void resolveFieldMappings(HashMap hashMap, HashMap hashMap1, SetMultiMap setMultiMap,
            ClassMemberLookup classMemberLookup1,
            ClasspathClassLoader classpathClassLoader1) throws ZKMException, IOException {
        this.fieldMappings = new TwoKeyMap(this.classCount);
        this.reverseFieldMappings = new TwoKeyMap(this.classCount);
        if (this.rawFieldMappings != null) {
            Enumeration enumeration = this.rawFieldMappings.keys();

            while (enumeration.hasMoreElements()) {
                String text = (String) enumeration.nextElement();
                String text2 = ZKMUtils.dotsToSlashes(text);
                String text3 = (String) hashMap.get(text2);
                String text4;
                if (text3 == null) {
                    text3 = text2;
                    text4 = text;
                } else {
                    text4 = ZKMUtils.slashesToDots(text3);
                }

                ClassFileBase classFileBase = ClassHierarchyNode.findClassFile(text3);
                if (classFileBase == null) {
                    classFileBase = classpathClassLoader1.findClassFile(text2);
                }

                boolean programClass = classFileBase.isProgramClass();
                ListMultimap listMultimap = this.rawFieldMappings.getMultimap(text);
                Enumeration enumeration1 = listMultimap.keys();

                label103:
                while (enumeration1.hasMoreElements()) {
                    ChangeLogClassKey changeLogClassKey = (ChangeLogClassKey) enumeration1.nextElement();
                    String name = changeLogClassKey.getName();
                    String type = changeLogClassKey.getType();
                    List list1 = listMultimap.getValues(changeLogClassKey);
                    int count = list1.size();
                    if (this.fieldsHaveTypes) {
                        if (count > 1) {
                            this.reportFatalError("Field \"" + type + " " + name + "\" in class \"" + text + "\" appears more than once in log.");
                        }

                        String text5 = (String) list1.get(0);
                        String text6 = MethodSignature.javaTypeToDescriptor(type, hashMap);
                        AbstractFieldInfo abstractFieldInfo;
                        if (programClass) {
                            abstractFieldInfo = classMemberLookup1.findField(text3, name, text6);
                        } else {
                            abstractFieldInfo = classFileBase.findField(name, text6);
                        }

                        FieldSignature fieldSignature3 = new FieldSignature(name, text6);
                        if (abstractFieldInfo == null && (programClass || setMultiMap == null || !setMultiMap.containsValue(classFileBase, fieldSignature3))) {
                            if (!programClass && !changeLogClassKey.isPrivate()) {
                                this.logWarning(
                                        "Contains field '"
                                                + fieldSignature3.formatDeclaration(hashMap1)
                                                + "' in class '"
                                                + text
                                                + "' but there is no corresponding field in "
                                                + classFileBase.getLocationName()
                                                + " (1)."
                                );
                            }
                        } else {
                            FieldSignature fieldSignature5 = new FieldSignature(text5, text6);
                            this.putResolvedFieldMapping(text, text4, fieldSignature3, fieldSignature5, hashMap1);
                        }
                    } else if (count > 1) {
                        this.reportError(
                                "There are " + count + " field entries named \"" + name + "\" for class \"" + text + "\" but no field types are present in log."
                        );
                    } else {
                        String text7 = (String) list1.get(0);
                        if (!programClass && setMultiMap != null) {
                            Set set1 = setMultiMap.getValues(classFileBase);
                            if (set1 != null) {
                                Iterator iterator = set1.iterator();

                                while (iterator.hasNext()) {
                                    FieldSignature fieldSignature = (FieldSignature) iterator.next();
                                    if (fieldSignature.getName().equals(name)) {
                                        FieldSignature fieldSignature1 = new FieldSignature(text7, fieldSignature.getDescriptor());
                                        this.putResolvedFieldMapping(text, text4, fieldSignature, fieldSignature1, hashMap1);
                                        continue label103;
                                    }
                                }
                            }
                        }

                        AbstractFieldInfo[] abstractFieldInfos;
                        if (programClass) {
                            abstractFieldInfos = classMemberLookup1.findFieldsByName(text3, name);
                        } else {
                            abstractFieldInfos = classFileBase.findFieldsByName(name);
                        }

                        if (abstractFieldInfos != null && abstractFieldInfos.length != 0) {
                            if (abstractFieldInfos.length == 1) {
                                AbstractFieldInfo abstractFieldInfo1 = abstractFieldInfos[0];
                                String descriptor = abstractFieldInfo1.getDescriptor();
                                FieldSignature fieldSignature4 = new FieldSignature(name, descriptor);
                                FieldSignature fieldSignature2 = new FieldSignature(text7, descriptor);
                                this.putResolvedFieldMapping(text, text4, fieldSignature4, fieldSignature2, hashMap1);
                            } else {
                                this.reportError(
                                        "There are "
                                                + abstractFieldInfos.length
                                                + " fields named \""
                                                + name
                                                + "\" in class \""
                                                + text
                                                + "\" but no field types are present in log."
                                );
                            }
                        } else if (!classFileBase.isProgramClass()) {
                            this.logWarning(
                                    "Contains field '"
                                            + name
                                            + "' in class '"
                                            + text
                                            + "' but there is no corresponding field in "
                                            + classFileBase.getLocationName()
                                            + " (2)."
                            );
                        }
                    }
                }
            }
        }
    }

    public List findOriginalMethods(String text, Object context) throws IOException {
        if (this.reverseMethodMappings == null) {
            this.buildReverseMethodMappings();
        }

        ArrayList arrayList = new ArrayList();
        if (this.reverseMethodMappings != null) {
            String text2 = ZKMUtils.slashesToDots(text);
            NestedMultiMap nestedMultiMap = this.reverseMethodMappings.getNestedMultiMap(text2);
            Enumeration enumeration = nestedMultiMap.keys();

            while (enumeration.hasMoreElements()) {
                ComparableKeyValue comparableKeyValue = (ComparableKeyValue) enumeration.nextElement();
                if (((String) comparableKeyValue.getKey()).equals(context)) {
                    ListMultimap listMultimap = nestedMultiMap.getMultimap(comparableKeyValue);
                    Enumeration enumeration1 = listMultimap.keys();

                    while (enumeration1.hasMoreElements()) {
                        String text3 = (String) enumeration1.nextElement();
                        String text4 = this.mapTypeList(text3, this.reverseClassMappings);
                        Iterator iterator = listMultimap.getValues(text3).iterator();

                        while (iterator.hasNext()) {
                            String text5 = (String) iterator.next();
                            arrayList.add(text5 + "(" + text4 + ")");
                        }
                    }
                }
            }
        }

        return arrayList;
    }

    public boolean isMethodRenamed(String text, MethodSignature methodSignature1) throws IOException {
        return this.lookupNewMethodName(text, methodSignature1) != null;
    }

    @Override
    public boolean acceptsFieldChanges() {
        return true;
    }

    public String getOriginalFieldName(String text, String text2, String text3) throws IOException {
        return this.lookupOriginalFieldName(text, text2, text3, this.rawFieldMappings);
    }

    public String lookupNewFieldName(String text, String text2, String text3,
            NestedMultiMap nestedMultiMap) throws IOException {
        if (nestedMultiMap != null) {
            String text4 = ZKMUtils.slashesToDots(text);
            ChangeLogClassKey changeLogClassKey = this.createFieldKey(text2, text3);
            List list1 = nestedMultiMap.getValues(text4, changeLogClassKey);
            if (list1 == null) {
                return null;
            }

            if (list1.size() == 1) {
                String text5 = (String) list1.get(0);
                return text2.equals(text5) ? null : text5;
            }

            if (this.methodsHaveReturnTypes) {
                String text6 = text3;
                this.reportFatalError("Class '" + text4 + "' has multiple fields '" + text6 + " " + text2 + "'.");
            } else {
                this.reportFatalError("Class '" + text4 + "' has multiple fields named '" + text2 + "' but field type not present.");
            }

            return null;
        }
        return null;
    }

    public boolean hasClassMapping(String text) throws IOException {
        return this.classMappings != null && this.classMappings.containsKey(ZKMUtils.slashesToDots(text));
    }

    public void mergeForwardClassEntries(ChangeLogMapping changeLogMapping2,
            TwoKeyMap twoKeyMap) throws ZKMException, IOException {
        if (this.forwardClassEntries == null) {
            this.forwardClassEntries = changeLogMapping2.forwardClassEntries.deepCopy();
        } else {
            Enumeration enumeration = changeLogMapping2.forwardClassEntries.keys();

            while (enumeration.hasMoreElements()) {
                String text = (String) enumeration.nextElement();
                Set set1 = changeLogMapping2.forwardClassEntries.getValues(text);
                if (this.forwardClassEntries.containsKey(text)) {
                    ArrayList arrayList = new ArrayList(set1);
                    Collections.sort(arrayList);
                    String text2 = null;
                    ListMultimap listMultimap = groupEntriesByClass(this.forwardClassEntries.getValues(text));
                    ArrayList arrayList1 = null;

                    for (int i = 0; i < arrayList.size(); i++) {
                        ChangeLogMemberEntry changeLogMemberEntry = (ChangeLogMemberEntry) arrayList.get(i);
                        String className = changeLogMemberEntry.getClassName();
                        if (text2 == null || !className.equals(text2)) {
                            text2 = className;
                            List list1 = listMultimap.getValues(className);
                            if (list1 != null) {
                                arrayList1 = new ArrayList(list1);
                                Collections.sort(arrayList1);
                            } else {
                                arrayList1 = null;
                            }
                        }

                        SetMultiMap setMultiMap;
                        if (arrayList1 != null) {
                            if (arrayList1.size() > 0) {
                                if (changeLogMemberEntry.getFieldName() == null) {
                                    ChangeLogMemberEntry changeLogMemberEntry3 = (ChangeLogMemberEntry) arrayList1.remove(0);
                                    twoKeyMap.putValue(text, new IdentityValueHolder(changeLogMemberEntry), new IdentityValueHolder(changeLogMemberEntry3));
                                    continue;
                                }

                                ChangeLogMemberEntry changeLogMemberEntry2 = null;
                                int index = arrayList1.indexOf(changeLogMemberEntry);
                                if (index > -1) {
                                    changeLogMemberEntry2 = (ChangeLogMemberEntry) arrayList1.remove(index);
                                }

                                if (changeLogMemberEntry2 != null) {
                                    if (!changeLogMemberEntry2.getFieldDescriptor().equals(changeLogMemberEntry.getFieldDescriptor())) {
                                        this.logError(
                                                "Field '"
                                                        + changeLogMemberEntry2.getFieldName()
                                                        + "' in class '"
                                                        + className
                                                        + "' has type '"
                                                        + ConstantPoolEntry.descriptorToJavaType(changeLogMemberEntry2.getFieldDescriptor())
                                                        + "' in this log but type '"
                                                        + ConstantPoolEntry.descriptorToJavaType(changeLogMemberEntry.getFieldDescriptor())
                                                        + "' in '"
                                                        + changeLogMapping2.changeLogName
                                                        + "'. Logs could not be fully merged. You must distribute this application as a whole. (2)"
                                        );
                                        if (changeLogMemberEntry.hasSetterMethod()) {
                                            if (changeLogMemberEntry2.hasSetterMethod()) {
                                                if (!changeLogMemberEntry2.getSetterMethodName().equals(changeLogMemberEntry.getSetterMethodName())) {
                                                    this.logError(
                                                            "Method '"
                                                                    + changeLogMemberEntry2.getSetterMethodName()
                                                                    + '('
                                                                    + changeLogMemberEntry2.getFieldTypeName()
                                                                    + ")' in class '"
                                                                    + className
                                                                    + "' in this log is inconsistent with method '"
                                                                    + changeLogMemberEntry.getSetterMethodName()
                                                                    + '('
                                                                    + changeLogMemberEntry.getFieldTypeName()
                                                                    + ")' in '"
                                                                    + changeLogMapping2.changeLogName
                                                                    + "'. Logs could not be fully merged. You must distribute this application as a whole. (1)"
                                                    );
                                                }

                                                if (!changeLogMemberEntry2.getGetterMethodName().equals(changeLogMemberEntry.getGetterMethodName())) {
                                                    this.logError(
                                                            "Method '"
                                                                    + changeLogMemberEntry2.getFieldTypeName()
                                                                    + " "
                                                                    + changeLogMemberEntry2.getGetterMethodName()
                                                                    + "()' in class '"
                                                                    + className
                                                                    + "' in this log is inconsistent with method '"
                                                                    + changeLogMemberEntry.getFieldTypeName()
                                                                    + " "
                                                                    + changeLogMemberEntry.getGetterMethodName()
                                                                    + "()' in '"
                                                                    + changeLogMapping2.changeLogName
                                                                    + "'. Logs could not be fully merged. You must distribute this application as a whole. (1)"
                                                    );
                                                }

                                                if (changeLogMemberEntry2.getAltGetterMethodName() != null
                                                        && !changeLogMemberEntry2.getAltGetterMethodName().equals(changeLogMemberEntry.getAltGetterMethodName())) {
                                                    this.logError(
                                                            "Method '"
                                                                    + changeLogMemberEntry2.getFieldTypeName()
                                                                    + " "
                                                                    + changeLogMemberEntry2.getAltGetterMethodName()
                                                                    + "()' in class '"
                                                                    + className
                                                                    + "' in this log is inconsistent with method '"
                                                                    + changeLogMemberEntry.getFieldTypeName()
                                                                    + " "
                                                                    + changeLogMemberEntry.getAltGetterMethodName()
                                                                    + "()' in '"
                                                                    + changeLogMapping2.changeLogName
                                                                    + "'. Logs could not be fully merged. You must distribute this application as a whole. (1)"
                                                    );
                                                }

                                                if (changeLogMemberEntry2.isAlternateVariant() != changeLogMemberEntry.isAlternateVariant()) {
                                                    this.logError(
                                                            "Field '"
                                                                    + changeLogMemberEntry2.getFieldName()
                                                                    + "' in class '"
                                                                    + className
                                                                    + "' in this log is inconsistent in nature with the equivalent field in '"
                                                                    + changeLogMapping2.changeLogName
                                                                    + "'. Logs could not be fully merged. You must distribute this application as a whole. (1)"
                                                    );
                                                }
                                            } else {
                                                changeLogMemberEntry2.setSetterMethodName(changeLogMemberEntry.getSetterMethodName());
                                                changeLogMemberEntry2.setGetterMethodName(changeLogMemberEntry.getGetterMethodName());
                                                changeLogMemberEntry2.setAltGetterMethodName(changeLogMemberEntry.getAltGetterMethodName());
                                                changeLogMemberEntry2.setNewSetterMethodName(changeLogMemberEntry.getNewSetterMethodName());
                                                changeLogMemberEntry2.setNewGetterMethodName(changeLogMemberEntry.getNewGetterMethodName());
                                                changeLogMemberEntry2.setNewAltGetterMethodName(changeLogMemberEntry.getNewAltGetterMethodName());
                                                changeLogMemberEntry2.setAlternateVariant(changeLogMemberEntry.isAlternateVariant());
                                            }
                                        }
                                    }

                                    twoKeyMap.putValue(text, new IdentityValueHolder(changeLogMemberEntry), new IdentityValueHolder(changeLogMemberEntry2));
                                    continue;
                                }

                                Iterator iterator = arrayList1.iterator();

                                while (iterator.hasNext()) {
                                    ChangeLogMemberEntry changeLogMemberEntry1 = (ChangeLogMemberEntry) iterator.next();
                                    if (changeLogMemberEntry1.getFieldName() == null) {
                                        changeLogMemberEntry2 = changeLogMemberEntry1;
                                        iterator.remove();
                                    }
                                }

                                if (changeLogMemberEntry2 != null) {
                                    this.forwardClassEntries.removeValue(text, changeLogMemberEntry2);
                                    this.forwardClassEntries.addValue(text, changeLogMemberEntry);
                                    twoKeyMap.putValue(text, new IdentityValueHolder(changeLogMemberEntry2), new IdentityValueHolder(changeLogMemberEntry));
                                } else {
                                    this.forwardClassEntries.addValue(text, changeLogMemberEntry);
                                }
                                continue;
                            }

                            setMultiMap = this.forwardClassEntries;
                        } else {
                            setMultiMap = this.forwardClassEntries;
                        }

                        setMultiMap.addValue(text, changeLogMemberEntry);
                    }
                } else {
                    this.forwardClassEntries.addValues(text, set1);
                }
            }
        }
    }

    public void removeExcludedParameterObfuscatedMethods(MethodParameterExclusions methodParameterExclusions,
            MethodOverrideAnalyzer methodOverrideAnalyzer) {
        if (this.parameterObfuscatedMethods != null) {
            Iterator iterator = this.parameterObfuscatedMethods.iterator();

            while (iterator.hasNext()) {
                AbstractMethodInfo abstractMethodInfo = (AbstractMethodInfo) iterator.next();
                if (abstractMethodInfo.isProgramMember()) {
                    AbstractMethodInfo abstractMethodInfo1 = methodOverrideAnalyzer.findRootMethod(abstractMethodInfo);
                    if (!methodParameterExclusions.isMethodExcluded((MethodInfo) abstractMethodInfo)
                            || abstractMethodInfo1 != null
                            && abstractMethodInfo1.isProgramMember()
                            && !methodParameterExclusions.isMethodExcluded((MethodInfo) abstractMethodInfo1)) {
                        iterator.remove();
                        this.logWarning(
                                "Method '"
                                        + abstractMethodInfo.getModifierString()
                                        + " "
                                        + abstractMethodInfo.getOriginalNameWithParameters()
                                        + "' in class '"
                                        + abstractMethodInfo.getOriginalDottedName()
                                        + "' could not have its parameter list obfuscated because it has been directly or indirectly excluded from "
                                        + "Method Parameter Obfuscation"
                                        + " and the input change log is specified as loose. Its parameter list will not be obfuscated. (A)"
                        );
                    }
                }
            }
        }
    }

    public String getModuleAutoReflectionClass(Object context) {
        return (String) this.moduleAutoReflectionClasses.get(context);
    }

    public boolean isParameterObfuscatedMethod(Object context) {
        return this.parameterObfuscatedMethods != null && this.parameterObfuscatedMethods.contains(context);
    }

    public void mergeMemberClassEntries(ChangeLogMapping changeLogMapping2, HashMap hashMap,
            TwoKeyMap twoKeyMap) throws ZKMException, IOException {
        if (this.memberClassEntries == null) {
            this.memberClassEntries = ZKMUtils.copyToHashMap(changeLogMapping2.memberClassEntries);
        } else {
            Iterator iterator = changeLogMapping2.memberClassEntries.entrySet().iterator();

            while (iterator.hasNext()) {
                Entry entry = (Entry) iterator.next();
                String text = (String) entry.getKey();
                ObjectPair objectPair = (ObjectPair) entry.getValue();
                if (!this.memberClassEntries.containsKey(text)) {
                    this.memberClassEntries.put(text, objectPair);
                }
            }

            IdentityValueHolder identityValueHolder1 = new IdentityValueHolder();
            Iterator iterator1 = this.memberClassEntries.entrySet().iterator();

            while (iterator1.hasNext()) {
                Entry entry1 = (Entry) iterator1.next();
                String text2 = (String) entry1.getKey();
                String packageName = getPackageName(text2);
                ObjectPair objectPair1 = (ObjectPair) entry1.getValue();
                ChangeLogMemberEntry changeLogMemberEntry = (ChangeLogMemberEntry) objectPair1.getFirst();
                ChangeLogMemberEntry changeLogMemberEntry1 = (ChangeLogMemberEntry) objectPair1.getSecond();
                identityValueHolder1.setValue(changeLogMemberEntry);
                IdentityValueHolder identityValueHolder;
                if ((identityValueHolder = (IdentityValueHolder) hashMap.get(identityValueHolder1)) != null) {
                    objectPair1.setFirst(identityValueHolder.getValue());
                }

                identityValueHolder1.setValue(changeLogMemberEntry1);
                if ((identityValueHolder = (IdentityValueHolder) twoKeyMap.getValue(packageName, identityValueHolder1)) != null) {
                    objectPair1.setSecond(identityValueHolder.getValue());
                }
            }
        }
    }

    public String getSourceFileSuffix() {
        if (this.sourceFileSuffix != null) {
            return this.sourceFileSuffix;
        }

        this.sourceFileSuffix = describeSourceFile(this.changeLogName, this.scriptEnvironment);
        return this.sourceFileSuffix;
    }

    public Set getParameterObfuscatedMethods() {
        return this.parameterObfuscatedMethods;
    }

    public boolean hasOriginalMethod(String text, String text2, String[] strings, String text3) throws IOException {
        if (this.reverseMethodMappings == null) {
            this.buildReverseMethodMappings();
        }

        if (this.reverseMethodMappings != null) {
            String text4 = ZKMUtils.slashesToDots(text);
            ComparableKeyValue comparableKeyValue = this.createNameTypeKey(text2, text3);
            String text5 = this.joinTypeNames(strings);
            return this.reverseMethodMappings.containsKeys(text4, comparableKeyValue, text5);
        }
        return false;
    }

    @Override
    public void addModuleAutoReflectionClass(Object context, Object context2) {
        String text = (String) this.moduleAutoReflectionClasses.put(context2, context);
    }

    public void addRawMethodMapping(String text, String text2, String text3, String text4,
            String text5) throws IOException {
        String text6 = ZKMUtils.slashesToDots(text);
        ChangeLogMemberKey changeLogMemberKey = this.createMethodKeyForDescriptor(text2, text3, text4);
        NewNameMapping newNameMapping = this.createNewNameMapping(text5, text3);
        this.rawMethodMappings.addValue(text6, changeLogMemberKey, newNameMapping);
    }

    public void removePackageMapping(String text) throws IOException {
        String text2 = text;
        if (text2 != null) {
            text2 = ZKMUtils.slashesToDots(text2);
        }

        if (this.packageMappings != null) {
            String text3 = (String) this.packageMappings.get(text2);
            this.packageMappings.remove(text2);
            this.reversePackageMappings.removeValue(text3, text2);
            this.logWarning("Package '" + text2 + "' no longer appears in the opened classes and will be assumed to be no longer used.");
        }
    }

    public boolean isLookupClass(String text) throws IOException {
        String text2 = ZKMUtils.slashesToDots(text);
        return this.autoReflectionClass != null && this.autoReflectionClass.equals(text2)
                || this.referenceObfuscationClass != null && this.referenceObfuscationClass.equals(text2);
    }

    public void removeRawMethodMapping(String text, String text2, String text3, String text4) throws IOException {
        String text5 = ZKMUtils.slashesToDots(text);
        ChangeLogMemberKey changeLogMemberKey = this.createMethodKeyForDescriptor(text2, text3, text4);
        this.rawMethodMappings.removeInnerKey(text5, changeLogMemberKey);
    }

    public boolean isNewPackageName(String text) throws IOException {
        return this.reversePackageMappings != null && this.reversePackageMappings.containsKey(ZKMUtils.slashesToDots(text));
    }

    public boolean hasClassesOpenedFromFileSystem() {
        return this.scriptEnvironment.isLooseClassFilesLoaded();
    }

    public void renameRawMethodMapping(String text, String text2, String text3, String text4,
            String text5) throws IOException {
        String text6 = ZKMUtils.slashesToDots(text);
        ChangeLogMemberKey changeLogMemberKey = this.createMethodKeyForDescriptor(text2, text3, text4);
        List list1 = this.rawMethodMappings.getValues(text6, changeLogMemberKey);
        if (list1.size() == 1) {
            NewNameMapping newNameMapping = (NewNameMapping) list1.get(0);
            this.rawMethodMappings.removeInnerKey(text6, changeLogMemberKey);
            ChangeLogMemberKey changeLogMemberKey1 = this.createMethodKeyForDescriptor(text5, text3, changeLogMemberKey.getType());
            this.rawMethodMappings.addValue(text6, changeLogMemberKey1, newNameMapping);
        } else {
            this.reportFatalError(
                    "Class '"
                            + text6
                            + "' has multiple method mappings for method '"
                            + changeLogMemberKey.getType()
                            + " "
                            + changeLogMemberKey.getName()
                            + '('
                            + text3
                            + ")'."
            );
        }
    }

    public boolean isFieldRenamed(String text, FieldSignature fieldSignature) throws IOException {
        return this.getResolvedNewFieldName(text, fieldSignature) != null;
    }

    public void logError(String text) {
        this.scriptEnvironment.logError("Input change log '" + this.changeLogName + "': " + text + this.getSourceFileSuffix());
    }

    @Override
    public void addClassMapping(Object context, Object context2) {
        String text = (String) context2;
        String text2 = (String) context;
        if (this.classMappings == null) {
            int primeCapacity = ZKMUtils.getPrimeCapacity(this.classCount);
            this.classMappings = ZKMUtils.createHashMap(primeCapacity);
            this.reverseClassMappings = ZKMUtils.createHashMap(primeCapacity);
        }

        String text3 = ((java.lang.String) (this.classMappings.put(text, text2)));
        Map map1;
        if (text3 != null) {
            this.reportError("Class \"" + text + "\" appears more than once.");
            map1 = this.reverseClassMappings;
        } else {
            map1 = this.reverseClassMappings;
        }

        String text4 = ((java.lang.String) (map1.put(text2, text)));
        if (text4 != null) {
            this.reportError("Classes \"" + text4 + "\" and \"" + text + "\" are both mapped to \"" + text2 + "\"");
        }
    }

    public boolean isLoose() {
        return this.looseChangeLog;
    }

    public void addFlowObfuscationEntry(String text, List list1, boolean flag, String text2,
            String text3) throws ZKMException, IOException {
        this.flowObfuscationDataPresent = true;
        String text4 = flag ? "" : " for package '" + text3 + "'";
        if (this.classMappings != null && this.classMappings.containsKey(text)) {
            String text5 = ZKMUtils.dotsToSlashes((String) ZKMUtils.mapOrSelf(text, this.classMappings));
            boolean flag2 = false;
            String name2 = null;
            String text6 = null;
            String text7 = null;
            String text8 = null;
            String text9 = null;
            boolean flag3 = false;
            if (list1.size() < 2) {
                this.flowEntryList.add(null);
            } else {
                if (((String) list1.get(0)).charAt(0) == '0') {
                    for (int i = 0; i < list1.size(); i++) {
                        String text10 = (String) list1.get(i);
                        if (text10.length() > 1) {
                            char character = text10.charAt(0);
                            if (character == '0') {
                                text10 = text10.substring(1);
                                ChangeLogClassKey changeLogClassKey = this.findFieldKeyByHash(text, text10);
                                name2 = changeLogClassKey.getName();
                                text6 = MethodSignature.javaTypeToDescriptor(changeLogClassKey.getType());
                                if (text6 == null) {
                                    this.reportError("Corrupt Data: '" + text10 + "' for " + text2 + text4 + " '" + ZKMUtils.slashesToDots(text) + "' (C)");
                                    flag2 = true;
                                    break;
                                }
                            } else {
                                text10 = text10.substring(1);
                                ChangeLogMemberKey changeLogMemberKey = this.findMethodKeyByHash(text, text10);
                                String name3 = changeLogMemberKey.getName();
                                switch (character) {
                                    case 'a':
                                        text7 = name3;
                                        break;
                                    case 'b':
                                        text8 = name3;
                                        break;
                                    case 'c':
                                        text9 = name3;
                                }
                            }
                        } else {
                            flag3 = text10.charAt(0) >= 'A' && text10.charAt(0) <= 'Z';
                        }
                    }
                } else {
                    for (int i = 0; i < list1.size(); i++) {
                        if (i == 0) {
                            String text11 = (String) list1.get(i);
                            if ((text11.charAt(0) < '1' || text11.charAt(0) > '5')
                                    && "MQoSAkmVrHyDwxKuhLPOURetTIFYqWnpbzfjEsXcZlNCdvgJGBia".indexOf(text11.charAt(0)) == -1) {
                                this.reportError("Corrupt Data: '" + text11 + "' for " + text2 + text4 + " '" + ZKMUtils.slashesToDots(text) + "' (A)");
                                flag2 = true;
                                break;
                            }

                            try {
                                name2 = AbstractChangeLog.decodePrefixedName(text11, text5);
                            } catch (NumberFormatException numberFormatException) {
                                this.reportError("Corrupt Data: '" + text11 + "' for " + text2 + text4 + " '" + ZKMUtils.slashesToDots(text) + "' (B)");
                                flag2 = true;
                                break;
                            }

                            text6 = decodeFlowFieldType(text11, this.flowEntryList, text);
                            if (text6 == null) {
                                this.reportError("Corrupt Data: '" + text11 + "' for " + text2 + text4 + " '" + ZKMUtils.slashesToDots(text) + "' (C)");
                                flag2 = true;
                                break;
                            }
                        } else {
                            String text12 = (String) list1.get(i);
                            if (text12.length() > 1) {
                                String text13;
                                try {
                                    text13 = AbstractChangeLog.decodeName(text12.substring(1), text5);
                                } catch (NumberFormatException numberFormatException1) {
                                    this.reportError("Corrupt Data: '" + text12 + "' for " + text2 + text4 + " '" + ZKMUtils.slashesToDots(text) + "' (D)");
                                    flag2 = true;
                                    break;
                                }

                                switch (text12.charAt(0)) {
                                    case 'a':
                                        text7 = text13;
                                        break;
                                    case 'b':
                                        text8 = text13;
                                        break;
                                    case 'c':
                                        text9 = text13;
                                }
                            } else {
                                flag3 = text12.charAt(0) >= 'A' && text12.charAt(0) <= 'Z';
                            }
                        }
                    }
                }

                if (flag2) {
                    this.flowEntryList.add(null);
                } else {
                    ObservableHolder observableHolder = new ObservableHolder();
                    ChangeLogMemberEntry changeLogMemberEntry = new ChangeLogMemberEntry(
                            text, name2, text6, text7, text8, text9, flag3, text3, this, text2, observableHolder
                    );
                    if (!observableHolder.isValueNull()) {
                        this.reportError((String) observableHolder.getValue());
                    }

                    Set set1;
                    if (flag) {
                        boolean flag4 = this.traceBackEntries.add(changeLogMemberEntry);
                        if (!flag4) {
                            this.reportError(
                                    "Duplicate "
                                            + text2
                                            + " '"
                                            + ZKMUtils.slashesToDots(text)
                                            + "' entries with field name '"
                                            + changeLogMemberEntry.getFieldName()
                                            + "'"
                            );
                            set1 = this.flowDataClasses;
                        } else {
                            set1 = this.flowDataClasses;
                        }
                    } else {
                        boolean flag5 = this.forwardClassEntries.addValue(text3, changeLogMemberEntry);
                        if (!flag5) {
                            this.reportError(
                                    "Duplicate "
                                            + text2
                                            + text4
                                            + " '"
                                            + ZKMUtils.slashesToDots(text)
                                            + "' entries with field name '"
                                            + changeLogMemberEntry.getFieldName()
                                            + "'"
                            );
                            set1 = this.flowDataClasses;
                        } else {
                            set1 = this.flowDataClasses;
                        }
                    }

                    set1.add(text);
                    this.flowEntryList.add(changeLogMemberEntry);
                }
            }
        } else {
            this.reportError(
                    "Class '"
                            + ZKMUtils.slashesToDots(text)
                            + "' appears as a Flow Obfuscation "
                            + text2
                            + text4
                            + " but does not appear in the main part of the change log. (A)"
            );
            this.flowEntryList.add(null);
        }
    }

    public void resolveParameterChangeData(ClassResolver classResolver1) throws ZKMException, IOException {
        if (this.rawMethodMappings != null && this.hasParameterChangeData()) {
            this.parameterChangeKeysByMethod = ZKMUtils.createHashMap();
            this.addedParametersByMethod = ZKMUtils.createHashMap();
            this.parameterChangeKeysByClass = ZKMUtils.createHashMap();
            this.paramChangeNodeDataByMethod = ZKMUtils.createHashMap();
            this.paramChangeNodeDataByClass = ZKMUtils.createHashMap();
            ObservableHolder observableHolder = new ObservableHolder();
            Iterator iterator = this.rawMethodMappings.entrySet().iterator();

            while (iterator.hasNext()) {
                Entry entry = (Entry) iterator.next();
                String text = (String) entry.getKey();
                String text2 = ZKMUtils.dotsToSlashes(text);
                ClassFileBase classFileBase = classResolver1.getClassFile(text2);
                Iterator iterator1 = ((ListMultimap) entry.getValue()).entrySet().iterator();

                while (iterator1.hasNext()) {
                    Entry entry1 = (Entry) iterator1.next();
                    ChangeLogMemberKey changeLogMemberKey = (ChangeLogMemberKey) entry1.getKey();
                    String text3 = MethodSignature.javaTypeToDescriptor(changeLogMemberKey.getType());
                    String name = changeLogMemberKey.getName();
                    MethodSignature methodSignature1 = new MethodSignature(
                            name, MethodSignature.parseParameterList(changeLogMemberKey.getParameterTypes()), text3
                    );
                    NewNameMapping newNameMapping = (NewNameMapping) ((List) entry1.getValue()).get(0);
                    AbstractMethodInfo abstractMethodInfo = classFileBase.findMethod(methodSignature1);
                    String text4;
                    Map map2;
                    if (abstractMethodInfo == null) {
                        if (!methodSignature1.isStaticInitializer()) {
                            continue;
                        }

                        text4 = text;
                        map2 = this.classMappings;
                    } else {
                        text4 = text;
                        map2 = this.classMappings;
                    }

                    Map map1 = map2;
                    String text5 = text4;
                    String text6 = ZKMUtils.dotsToSlashes((String) ZKMUtils.mapOrSelf(text5, map1));
                    if (newNameMapping.hasParameterChangeData()) {
                        String parameterChangeData = newNameMapping.getParameterChangeData();
                        observableHolder.clearValue();
                        Long long1 = AbstractChangeLog.decodeParameterChangeData(
                                parameterChangeData, MethodSignature.parseParameterList(newNameMapping.getNewParameterTypes()), observableHolder, text6
                        );
                        if (abstractMethodInfo != null) {
                            this.parameterChangeKeysByMethod.put(abstractMethodInfo, long1);
                            this.addedParametersByMethod.put(abstractMethodInfo, observableHolder.getValue());
                        } else {
                            this.parameterChangeKeysByClass.put(classFileBase, long1);
                        }
                    } else if (abstractMethodInfo != null) {
                        this.addedParametersByMethod.put(abstractMethodInfo, AddedParameter.EMPTY_ARRAY);
                    }

                    if (newNameMapping.hasParamChangeNodeData() && HiddenOptionFlags.DEBUG_PARAMETER_CHANGE_LOG) {
                        this.setParamChangeNodeDataPresent();
                        String paramChangeNodeData = newNameMapping.getParamChangeNodeData();
                        MutableLong mutableLong4 = new MutableLong();
                        MutableLong mutableLong = new MutableLong();
                        MutableLong mutableLong1 = new MutableLong();
                        MutableLong mutableLong2 = new MutableLong();
                        MutableLong mutableLong3 = new MutableLong();
                        AbstractChangeLog.decodeParamChangeNodeData(paramChangeNodeData, mutableLong4, mutableLong, mutableLong1, mutableLong2, mutableLong3, text6);
                        long[] array = new long[]{
                                mutableLong4.getValue(), mutableLong.getValue(), mutableLong1.getValue(), mutableLong2.getValue(), mutableLong3.getValue()
                        };
                        if (abstractMethodInfo != null) {
                            this.paramChangeNodeDataByMethod.put(abstractMethodInfo, array);
                        } else {
                            this.paramChangeNodeDataByClass.put(classFileBase, array);
                        }
                    }
                }
            }
        }
    }

    public boolean hasMethodMapping(String text, MethodSignature methodSignature1) throws IOException {
        if (text.equals("com/zelix/b/TestInterface11")) {}

        return this.methodMappings != null && this.methodMappings.containsKeys(ZKMUtils.slashesToDots(text), methodSignature1);
    }

    public boolean hasAddedParametersEntry(Object context) {
        return this.addedParametersByMethod == null ? false : this.addedParametersByMethod.containsKey(context);
    }

    @Override
    public void addMethodMappings(String text, ListMultimap listMultimap) {
        ChangeLogSimpleNode.getOpaqueStrings();
        if (this.rawMethodMappings == null) {
            this.rawMethodMappings = new NestedMultiMap(this.classCount, 5, 5);
        }

        this.rawMethodMappings.putMultimap(text, listMultimap);
        if (!this.hasParameterChangeData()) {
            Enumeration enumeration = listMultimap.allValues();

            while (enumeration.hasMoreElements()) {
                NewNameMapping newNameMapping = (NewNameMapping) enumeration.nextElement();
                if (newNameMapping.hasParameterChangeData()) {
                    this.setParameterChangeDataPresent();
                    break;
                }
            }
        }

        if (!this.hasParameterObfuscation()) {
            Enumeration enumeration1 = listMultimap.allValues();

            while (enumeration1.hasMoreElements()) {
                NewNameMapping newNameMapping1 = (NewNameMapping) enumeration1.nextElement();
                if (newNameMapping1.isParametersObfuscated()) {
                    this.markParameterObfuscationPresent();
                    break;
                }
            }
        }
    }

    public void applyLooseClassAndPackageExclusions(NameExclusionSet nameExclusionSet) {
        if (nameExclusionSet != null) {
            HashMap hashMap = null;
            TwoKeyMap twoKeyMap = null;
            HashSet hashSet = null;
            if (this.packageMappings != null) {
                hashSet = ZKMUtils.createHashSet();
                hashMap = ZKMUtils.createHashMap(ZKMUtils.getPrimeCapacity(this.packageMappings.size()));
                twoKeyMap = new TwoKeyMap(this.reversePackageMappings.getKeyCount());
                ArrayList arrayList = new ArrayList(this.packageMappings.keySet());
                Collections.sort(arrayList);

                for (int i = 0; i < arrayList.size(); i++) {
                    String text = (String) arrayList.get(i);
                    String text2 = (String) this.packageMappings.get(text);
                    if (nameExclusionSet.isPackageExcluded(ZKMUtils.dotsToSlashes(text))) {
                        if (!text.equals(text2)) {
                            hashSet.add(text);
                            hashMap.put(text, text);
                            this.logWarning(
                                    "Package '"
                                            + text
                                            + "' could not be renamed to '"
                                            + text2
                                            + "' because it has been excluded and the input change log is specified as loose. It will not be renamed."
                            );
                            hashMap.put(text, text);
                            twoKeyMap.putValue(text, text, text);
                        } else {
                            hashMap.put(text, text2);
                            twoKeyMap.putValue(text2, text, text);
                        }
                    } else {
                        String packageName = getPackageName(text);
                        String text3 = (String) this.packageMappings.get(packageName);
                        String text4 = (String) hashMap.get(packageName);
                        if (hashSet.contains(packageName)) {
                            String text5 = derivePackageName(text2, text3, text4);
                            if (!text5.equals(text2)) {
                                hashSet.add(text);
                                this.logWarning(
                                        "Package '"
                                                + text
                                                + "' could not be renamed to '"
                                                + text2
                                                + "' because the mapping of its superpackage has been changed. It will be renamed to '"
                                                + text5
                                                + "'"
                                );
                            }

                            hashMap.put(text, text5);
                            twoKeyMap.putValue(text5, text, text);
                        } else if (nameExclusionSet.isPackageExcluded(ZKMUtils.dotsToSlashes(packageName)) && !text2.startsWith(text3 + ".")) {
                            String text6 = derivePackageName(text2, text3, text4);
                            if (!text6.equals(text2)) {
                                hashSet.add(text);
                                this.logWarning(
                                        "Package '"
                                                + text
                                                + "' could not be renamed to '"
                                                + text2
                                                + "' because its superpackage has been excluded. It will be renamed to '"
                                                + text6
                                                + "'"
                                );
                            }

                            hashMap.put(text, text6);
                            twoKeyMap.putValue(text6, text, text);
                        } else {
                            hashMap.put(text, text2);
                            twoKeyMap.putValue(text2, text, text);
                        }
                    }
                }
            }

            if (hashMap != null) {
                this.packageMappings.clear();
                this.reversePackageMappings.clear();
                this.packageMappings = hashMap;
                this.reversePackageMappings = twoKeyMap;
            }

            HashMap hashMap1 = null;
            HashMap hashMap2 = null;
            if (this.classMappings != null) {
                hashMap1 = ZKMUtils.createHashMap(ZKMUtils.getPrimeCapacity(this.classMappings.size()));
                hashMap2 = ZKMUtils.createHashMap(ZKMUtils.getPrimeCapacity(this.reverseClassMappings.size()));
                Iterator iterator = this.classMappings.entrySet().iterator();

                while (iterator.hasNext()) {
                    Entry entry = (Entry) iterator.next();
                    String text7 = (String) entry.getKey();
                    String text8 = (String) entry.getValue();
                    String simpleName = getSimpleName(text7);
                    String simpleName2 = getSimpleName(text8);
                    String packageName2 = getPackageName(text7);
                    String text9 = null;
                    if (hashMap != null) {
                        text9 = (String) hashMap.get(packageName2);
                    }

                    if (text9 == null) {
                        text9 = packageName2;
                    }

                    if (hashSet != null && hashSet.contains(packageName2)) {
                        String text10;
                        if (nameExclusionSet.isClassNameExcluded(ZKMUtils.dotsToSlashes(text7)) && !simpleName.equals(simpleName2)) {
                            text10 = text9 + "." + simpleName;
                            this.logWarning(
                                    "Class '"
                                            + text7
                                            + "' could not be renamed to '"
                                            + text8
                                            + "' because it has been excluded and the mapping of its package name has been changed. It will be renamed to '"
                                            + text10
                                            + "'"
                            );
                        } else {
                            text10 = text9 + "." + simpleName2;
                            this.logWarning(
                                    "Class '"
                                            + text7
                                            + "' could not be renamed to '"
                                            + text8
                                            + "' because the mapping of its package name has been changed. It will be renamed to '"
                                            + text10
                                            + "'"
                            );
                        }

                        hashMap1.put(text7, text10);
                        String text11 = ((java.lang.String) (hashMap2.put(text10, text7)));
                        if (text11 != null) {
                            this.reportFatalError(
                                    "Class name clash after package and class exclusions.  Both '"
                                            + text7
                                            + "' and '"
                                            + text11
                                            + "' are renamed to '"
                                            + text10
                                            + "'."
                            );
                        }
                    } else {
                        String text12;
                        if (nameExclusionSet.isClassNameExcluded(ZKMUtils.dotsToSlashes(text7)) && !simpleName.equals(simpleName2)) {
                            text12 = text9 + "." + simpleName;
                            this.logWarning(
                                    "Class '"
                                            + text7
                                            + "' could not be renamed to '"
                                            + text8
                                            + "' because it has been excluded. It will be renamed to '"
                                            + text12
                                            + "'"
                            );
                        } else {
                            text12 = text8;
                        }

                        hashMap1.put(text7, text12);
                        String text13 = ((java.lang.String) (hashMap2.put(text12, text7)));
                        if (text13 != null) {
                            this.reportFatalError(
                                    "Class name clash after class exclusions.  Both '" + text7 + "' and '" + text13 + "' are renamed to '" + text12 + "'."
                            );
                        }
                    }
                }
            }

            if (hashMap1 != null) {
                this.classMappings.clear();
                this.reverseClassMappings.clear();
                this.classMappings = hashMap1;
                this.reverseClassMappings = hashMap2;
            }
        }
    }

    public void removeMethodMapping(String text, MethodSignature methodSignature1) throws IOException {
        if (this.methodMappings != null) {
            MethodSignature methodSignature2 = (MethodSignature) this.methodMappings.removeValue(ZKMUtils.slashesToDots(text), methodSignature1);
        }
    }

    public ChangeLogMemberKey findMethodKeyByHash(String text, Object context) {
        Iterator iterator = this.rawMethodMappings.getMultimap(text).keySet().iterator();

        while (iterator.hasNext()) {
            ChangeLogMemberKey changeLogMemberKey = (ChangeLogMemberKey) iterator.next();
            if (ZKMUtils.md5Hex(
                            changeLogMemberKey.getName()
                                    + MethodSignature.parseParameterList(changeLogMemberKey.getParameterTypes())
                                    + MethodSignature.javaTypeToDescriptor(changeLogMemberKey.getType())
                                    + "java.lang.Object[]"
                    )
                    .equals(context)) {
                return changeLogMemberKey;
            }
        }

        return null;
    }

    public ChangeLogClassKey createFieldKey(String text, String text2) {
        String text3;
        boolean flag;
        if (ConstantPoolEntry.isFieldDescriptor(text2)) {
            text3 = ConstantPoolEntry.descriptorToJavaType(text2);
            flag = this.fieldsHaveTypes;
        } else {
            text3 = text2;
            flag = this.fieldsHaveTypes;
        }

        ChangeLogClassKey changeLogClassKey;
        if (flag) {
            changeLogClassKey = new ChangeLogClassKey(text, text3, 0);
        } else {
            changeLogClassKey = new ChangeLogClassKey(text, null, 0);
        }

        return changeLogClassKey;
    }

    @Override
    public void addPackageMapping(Object context, Object context2) {
        String text = (String) context;
        String text2 = (String) context2;
        this.putPackageMapping(text, text2, true);
    }

    public String getNewMethodName(String text, String text2, String[] strings, String text3) throws IOException {
        if (this.rawMethodMappings != null) {
            String text4 = ZKMUtils.slashesToDots(text);
            String text5 = this.joinTypeNames(strings);
            String text6 = text3;
            String text7 = text5;
            String text8 = text2;
            ChangeLogMemberKey changeLogMemberKey = this.createMethodKey(text8, text7, text6);
            List list1 = this.rawMethodMappings.getValues(text4, changeLogMemberKey);
            if (list1 != null && list1.size() > 0) {
                if (list1.size() == 1) {
                    NewNameMapping newNameMapping = (NewNameMapping) list1.get(0);
                    return !text2.equals(newNameMapping.getNewName()) ? newNameMapping.getNewName() : null;
                }
                this.reportError("Class '" + text4 + "' has multiple methods '" + text2 + "(" + text5 + ")'.");
                return null;
            }
            return null;
        }
        return null;
    }

    public void applyLooseMethodExclusions(NameExclusionSet nameExclusionSet, HashMap hashMap,
            ClassMemberLookup classMemberLookup1) throws IOException {
        if (this.methodMappings != null) {
            TwoKeyMap twoKeyMap = new TwoKeyMap(this.methodMappings.getKeyCount());
            TwoKeyMap twoKeyMap1 = new TwoKeyMap(this.methodMappings.getKeyCount());
            Iterator iterator = this.methodMappings.entrySet().iterator();

            while (iterator.hasNext()) {
                Entry entry = (Entry) iterator.next();
                String text = (String) entry.getKey();
                Iterator iterator1 = ((Map) entry.getValue()).entrySet().iterator();

                while (iterator1.hasNext()) {
                    Entry entry1 = (Entry) iterator1.next();
                    MethodSignature methodSignature1 = (MethodSignature) entry1.getKey();
                    ChangeLogMethodSignature changeLogMethodSignature = (ChangeLogMethodSignature) entry1.getValue();
                    ProgramClass programClass1 = ClassHierarchyNode.findProgramClass(ZKMUtils.dotsToSlashes(text));
                    MethodInfo methodInfo1 = classMemberLookup1.findDeclaredMethod(programClass1, methodSignature1);
                    String text2 = (String) ZKMUtils.mapOrSelf(ZKMUtils.dotsToSlashes(text), hashMap);
                    text2 = ZKMUtils.slashesToDots(text2);
                    if (nameExclusionSet.isMethodExcluded(methodInfo1)) {
                        if (!methodSignature1.getName().equals(changeLogMethodSignature.getName())) {
                            ChangeLogMethodSignature changeLogMethodSignature1 = new ChangeLogMethodSignature(
                                    methodSignature1.getName(),
                                    changeLogMethodSignature.getParameterDescriptor(),
                                    changeLogMethodSignature.getReturnDescriptor(),
                                    changeLogMethodSignature.isParametersObfuscated()
                            );
                            this.logWarning(
                                    "Method '"
                                            + methodSignature1.getNameWithParameters(hashMap)
                                            + "' in class '"
                                            + text2
                                            + "' could not be renamed to '"
                                            + changeLogMethodSignature.getName()
                                            + "' because it has been excluded and the input change log is specified as loose. It will not be renamed."
                            );
                            twoKeyMap.putValue(text, methodSignature1, changeLogMethodSignature1);
                            MethodSignature methodSignature2 = (MethodSignature) twoKeyMap1.putValue(text, changeLogMethodSignature1, methodSignature1);
                            if (methodSignature2 != null) {
                                this.reportFatalError(
                                        "Method name clash in class '"
                                                + text2
                                                + "' after method exclusions with a loose input change log.  Both '"
                                                + methodSignature1.getNameWithParameters(hashMap)
                                                + "' and '"
                                                + methodSignature2.getNameWithParameters(hashMap)
                                                + "' are renamed to '"
                                                + changeLogMethodSignature1.getNameWithParameters(hashMap)
                                                + "'. (1)"
                                );
                            }
                        } else {
                            twoKeyMap.putValue(text, methodSignature1, changeLogMethodSignature);
                            MethodSignature methodSignature3 = (MethodSignature) twoKeyMap1.putValue(text, changeLogMethodSignature, methodSignature1);
                            if (methodSignature3 != null) {
                                this.reportFatalError(
                                        "Method name clash in class '"
                                                + text2
                                                + "' after method exclusions with a loose input change log.  Both '"
                                                + methodSignature1.getNameWithParameters(hashMap)
                                                + "' and '"
                                                + methodSignature3.getNameWithParameters(hashMap)
                                                + "' are renamed to '"
                                                + changeLogMethodSignature.getNameWithParameters(hashMap)
                                                + "'. (2)"
                                );
                            }
                        }
                    } else {
                        twoKeyMap.putValue(text, methodSignature1, changeLogMethodSignature);
                        MethodSignature methodSignature4 = (MethodSignature) twoKeyMap1.putValue(text, changeLogMethodSignature, methodSignature1);
                        if (methodSignature4 != null) {
                            this.reportFatalError(
                                    "Method name clash in class '"
                                            + text2
                                            + "' after method exclusions with a loose input change log.  Both '"
                                            + methodSignature1.getNameWithParameters(hashMap)
                                            + "' and '"
                                            + methodSignature4.getNameWithParameters(hashMap)
                                            + "' are renamed to '"
                                            + changeLogMethodSignature.getNameWithParameters(hashMap)
                                            + "'. (3)"
                            );
                        }
                    }
                }
            }

            TwoKeyMap twoKeyMap2 = this.methodMappings;
            this.methodMappings = twoKeyMap;
            twoKeyMap1.clear();
            twoKeyMap2.clear();
        }
    }

    public void mergeMethodMappings(ChangeLogMapping changeLogMapping2, List list1) {
        if (this.rawMethodMappings != null && this.methodsHaveReturnTypes != changeLogMapping2.methodsHaveReturnTypes) {
            this.reportError(
                    "Change log methods "
                            + (this.methodsHaveReturnTypes ? "have return types" : "have no return types")
                            + " which is inconsistent with change log \""
                            + changeLogMapping2.changeLogName
                            + "\" whose methods "
                            + (changeLogMapping2.methodsHaveReturnTypes ? "have return types" : "have no return types")
                            + ". All method entries in change logs being merged must have return types or no method entries can have return types."
            );
        } else if (this.rawMethodMappings != null && this.hasParameterChangeData() != changeLogMapping2.hasParameterChangeData()) {
            this.reportError(
                    "Change log methods "
                            + (this.hasParameterChangeData() ? "have new method parameter data" : "have no new method parameter data")
                            + " which is inconsistent with change log \""
                            + changeLogMapping2.changeLogName
                            + "\" whose methods "
                            + (changeLogMapping2.hasParameterChangeData() ? "have new method parameter data" : "have no new method parameter data")
                            + ". All method entries in change logs being merged must have new method parameter data or no method entries can have new method parameter data."
            );
        } else {
            int count = list1.size();

            for (int i = 0; i < count; i++) {
                String text = (String) list1.get(i);
                ListMultimap listMultimap = changeLogMapping2.rawMethodMappings.getMultimap(text);
                if (listMultimap != null) {
                    EnumerationBackedList enumerationBackedList = new EnumerationBackedList(listMultimap.keys());
                    Collections.sort(enumerationBackedList);

                    for (int j = 0; j < enumerationBackedList.size(); j++) {
                        ChangeLogMemberKey changeLogMemberKey = (ChangeLogMemberKey) enumerationBackedList.get(j);
                        String name = changeLogMemberKey.getName();
                        String type = changeLogMemberKey.getType();
                        String parameterTypes = changeLogMemberKey.getParameterTypes();
                        List list2 = listMultimap.getValues(changeLogMemberKey);
                        if (list2.size() > 1) {
                            if (changeLogMapping2.methodsHaveReturnTypes) {
                                this.reportError(
                                        "More than one method \""
                                                + type
                                                + " "
                                                + name
                                                + "("
                                                + parameterTypes
                                                + ")\" appears in class \""
                                                + text
                                                + "\" in log \""
                                                + changeLogMapping2.changeLogName
                                                + "\"."
                                );
                            } else {
                                this.reportError(
                                        "More than one method \""
                                                + name
                                                + "("
                                                + parameterTypes
                                                + ")\" appears in class \""
                                                + text
                                                + "\" in log \""
                                                + changeLogMapping2.changeLogName
                                                + "\" but there are no method return types to allow the mappings to be distinguished."
                                );
                            }
                        } else {
                            NewNameMapping newNameMapping = (NewNameMapping) list2.get(0);
                            if (this.rawMethodMappings != null) {
                                List list3 = this.rawMethodMappings.getValues(text, changeLogMemberKey);
                                if (list3 != null && list3.size() > 0) {
                                    if (list3.size() > 1) {
                                        if (this.methodsHaveReturnTypes) {
                                            this.reportError(
                                                    "More than one method \"" + type + " " + name + "(" + parameterTypes + ")\" appears in class \"" + text + "\"."
                                            );
                                        } else {
                                            this.reportError(
                                                    "More than one method \""
                                                            + name
                                                            + "("
                                                            + parameterTypes
                                                            + ")\" appears in class \""
                                                            + text
                                                            + "\" there are no method return types to allow the mappings to be distinguished."
                                            );
                                        }
                                    } else {
                                        NewNameMapping newNameMapping1 = (NewNameMapping) list3.get(0);
                                        if (!newNameMapping1.equals(newNameMapping)) {
                                            if (newNameMapping1.getNewName().equals(newNameMapping.getNewName())
                                                    && newNameMapping1.getEffectiveParameterTypes().equals(newNameMapping.getEffectiveParameterTypes())) {
                                                if (newNameMapping1.getParameterChangeData() == null && newNameMapping.getParameterChangeData() != null
                                                        || newNameMapping1.getParameterChangeData() != null && newNameMapping.getParameterChangeData() == null
                                                        || newNameMapping1.getParameterChangeData() != null
                                                        && newNameMapping.getParameterChangeData() != null
                                                        && !newNameMapping1.getParameterChangeData().equals(newNameMapping.getParameterChangeData())) {
                                                    this.logWarning(
                                                            "Method \""
                                                                    + (type != null ? type + " " : "")
                                                                    + name
                                                                    + "("
                                                                    + parameterTypes
                                                                    + ")\" mapping clash in class \""
                                                                    + text
                                                                    + "\" while merging with \""
                                                                    + changeLogMapping2.changeLogName
                                                                    + "\". Parameter change data is different : '"
                                                                    + newNameMapping1.getParameterChangeData()
                                                                    + "'!='"
                                                                    + newNameMapping.getParameterChangeData()
                                                                    + ". The data from '"
                                                                    + this.getChangeLogName()
                                                                    + "' will be used."
                                                    );
                                                } else {
                                                    this.logWarning(
                                                            "Method \""
                                                                    + (type != null ? type + " " : "")
                                                                    + name
                                                                    + "("
                                                                    + parameterTypes
                                                                    + ")\" mapping clash in class \""
                                                                    + text
                                                                    + "\" while merging with \""
                                                                    + changeLogMapping2.changeLogName
                                                                    + "\". Change log '"
                                                                    + this.getChangeLogName()
                                                                    + "' says "
                                                                    + (newNameMapping1.isParametersObfuscated() ? "" : "not ")
                                                                    + "parameter obfuscated but '"
                                                                    + changeLogMapping2.changeLogName
                                                                    + "' says "
                                                                    + (newNameMapping.isParametersObfuscated() ? "" : "not ")
                                                                    + "parameter obfuscated. Will be treated as "
                                                                    + (newNameMapping1.isParametersObfuscated() ? "" : "not ")
                                                                    + "parameter obfuscated."
                                                    );
                                                }
                                            } else {
                                                this.logWarning(
                                                        "Method \""
                                                                + (type != null ? type + " " : "")
                                                                + name
                                                                + "("
                                                                + parameterTypes
                                                                + ")\" mapping clash in class \""
                                                                + text
                                                                + "\" while merging with \""
                                                                + changeLogMapping2.changeLogName
                                                                + "\". Will be mapped to \""
                                                                + newNameMapping1.getNameWithParameters()
                                                                + "\" and not \""
                                                                + newNameMapping.getNameWithParameters()
                                                                + "\""
                                                                + (newNameMapping1.isParametersObfuscated() ? " and will be parameter obfuscated." : ".")
                                                );
                                            }
                                        }
                                    }
                                } else {
                                    this.putRawMethodMapping(text, changeLogMemberKey, newNameMapping);
                                }
                            } else {
                                this.putRawMethodMapping(text, changeLogMemberKey, newNameMapping);
                            }
                        }
                    }
                }
            }
        }
    }

    @Override
    public void addFieldMappings(Object context, Object listMultimap2) {
        ListMultimap listMultimap = (ListMultimap) listMultimap2;
        String text = (String) context;
        if (this.rawFieldMappings == null) {
            this.rawFieldMappings = new NestedMultiMap(this.classCount, 5, 5);
        }

        this.rawFieldMappings.putMultimap(text, listMultimap);
    }

    public NewNameMapping createNewNameMapping(String text, String text2) {
        NewNameMapping newNameMapping;
        if (this.hasParameterChangeData()) {
            String text3 = this.mapTypeList(text2, this.classMappings);
            newNameMapping = new NewNameMapping(text, text3);
        } else {
            newNameMapping = new NewNameMapping(text);
        }

        return newNameMapping;
    }

    public boolean isRemovedClass(String text) throws IOException {
        return this.removedClassMappings != null && this.removedClassMappings.containsKey(ZKMUtils.slashesToDots(text));
    }

    public ListMultimap getLineNumberMappings(String text) throws IOException {
        if (this.lineNumberMappings == null) {
            return null;
        }

        String text2 = ZKMUtils.slashesToDots(text);
        return this.lineNumberMappings.getMultimap(text2);
    }

    public ArrayList getNewClassNames() {
        ArrayList arrayList = new ArrayList(this.classCount);
        if (this.reverseClassMappings != null) {
            CollectionSnapshotEnumeration collectionSnapshotEnumeration = new CollectionSnapshotEnumeration(this.reverseClassMappings.keySet());

            while (collectionSnapshotEnumeration.hasMoreElements()) {
                String text = (String) collectionSnapshotEnumeration.nextElement();
                arrayList.add(ZKMUtils.dotsToSlashes(text));
            }
        }

        return arrayList;
    }

    public boolean isSimpleNameChanged(String text) throws IOException {
        String newClassName = this.getNewClassName(text);
        if (newClassName != null) {
            String text2 = substringAfterLast(text, 47);
            return !substringAfterLast(newClassName, 47).equals(text2);
        }
        return false;
    }

    public void checkFieldTypeConsistency(List list1) {
        if (this.rawFieldMappings != null) {
            boolean flag = true;
            int count = list1.size();

            for (int i = 0; i < count; i++) {
                String text = (String) list1.get(i);
                ListMultimap listMultimap = this.rawFieldMappings.getMultimap(text);
                if (listMultimap != null) {
                    EnumerationBackedList enumerationBackedList = new EnumerationBackedList(listMultimap.keys());
                    Collections.sort(enumerationBackedList);

                    for (int j = 0; j < enumerationBackedList.size(); j++) {
                        ChangeLogClassKey changeLogClassKey = (ChangeLogClassKey) enumerationBackedList.get(j);
                        String name = changeLogClassKey.getName();
                        if (flag) {
                            flag = false;
                            this.fieldsHaveTypes = changeLogClassKey.getType() != null;
                        } else if (this.fieldsHaveTypes != (changeLogClassKey.getType() != null)) {
                            this.reportError(
                                    "Field \""
                                            + name
                                            + "\" in class \""
                                            + text
                                            + "\" "
                                            + (this.fieldsHaveTypes ? "has no type." : "has a type")
                                            + " which is inconsistent with the previous field entries. All field entries must have types or no field entries can have types."
                            );
                        }
                    }
                }
            }
        }
    }

    public ChangeLogMapping mergeWith(ChangeLogMapping changeLogMapping2) throws ZKMException, IOException {
        if (changeLogMapping2.packageMappings != null) {
            this.mergePackageMappings(changeLogMapping2);
        }

        if (this.hasErrors()) {
            return this;
        }

        ArrayList arrayList = null;
        if (changeLogMapping2.classMappings != null) {
            arrayList = new ArrayList(changeLogMapping2.classMappings.keySet());
            Collections.sort(arrayList);
            int count = arrayList.size();

            for (int i = 0; i < count; i++) {
                String text = (String) arrayList.get(i);
                if (this.classMappings != null && this.classMappings.containsKey(text)) {
                    String text2 = (String) this.classMappings.get(text);
                    String text3 = (String) changeLogMapping2.classMappings.get(text);
                    if (!text2.equals(text3)) {
                        this.logWarning(
                                "Class name \""
                                        + text
                                        + "\" mapping clash while merging with \""
                                        + changeLogMapping2.changeLogName
                                        + "\". Will be mapped to \""
                                        + text2
                                        + "\" and not \""
                                        + text3
                                        + "\""
                        );
                    }
                } else {
                    String text4 = (String) changeLogMapping2.classMappings.get(text);
                    if (this.reverseClassMappings != null && this.reverseClassMappings.containsKey(text4)) {
                        String text5 = (String) this.reverseClassMappings.get(text4);
                        this.reportError(
                                "Class name \""
                                        + text5
                                        + "\"  \""
                                        + text4
                                        + "\" mapping clash while merging with \""
                                        + changeLogMapping2.changeLogName
                                        + "\". Cannot also map \""
                                        + text
                                        + "\" to \""
                                        + text4
                                        + "\""
                        );
                    } else {
                        this.addClassMapping(text4, text);
                    }
                }
            }

            if (this.hasErrors()) {
                return this;
            }

            this.rebuildReverseClassMappings(changeLogMapping2.changeLogName);
        }

        if (this.hasErrors()) {
            return this;
        }

        if (changeLogMapping2.rawFieldMappings != null) {
            this.mergeFieldMappings(changeLogMapping2, arrayList);
        }

        if (this.hasErrors()) {
            return this;
        }

        if (changeLogMapping2.rawMethodMappings != null) {
            this.mergeMethodMappings(changeLogMapping2, arrayList);
        }

        if (this.hasErrors()) {
            return this;
        }

        HashMap hashMap = ZKMUtils.createHashMap();
        TwoKeyMap twoKeyMap = new TwoKeyMap();
        if (changeLogMapping2.traceBackEntries != null) {
            this.mergeTraceBackEntries(changeLogMapping2, hashMap);
        }

        if (changeLogMapping2.forwardClassEntries != null) {
            this.mergeForwardClassEntries(changeLogMapping2, twoKeyMap);
        }

        if (changeLogMapping2.memberClassEntries != null) {
            this.mergeMemberClassEntries(changeLogMapping2, hashMap, twoKeyMap);
        }

        if (this.hasErrors()) {
            return this;
        }

        if (changeLogMapping2.lineNumberMappings != null) {
            this.mergeLineNumberMappings(changeLogMapping2, arrayList);
        }

        if (changeLogMapping2.autoReflectionClass != null) {
            if (this.autoReflectionClass != null && !this.autoReflectionClass.equals(changeLogMapping2.autoReflectionClass)) {
                this.reportError(
                        "Clashing \"AutoReflectionClass:\" values. \""
                                + this.autoReflectionClass
                                + "\" clashes with \""
                                + changeLogMapping2.autoReflectionClass
                                + "\" in '"
                                + changeLogMapping2.getChangeLogName()
                                + "'."
                );
            } else {
                this.autoReflectionClass = changeLogMapping2.autoReflectionClass;
            }
        }

        if (changeLogMapping2.moduleAutoReflectionClasses != null && !changeLogMapping2.moduleAutoReflectionClasses.isEmpty()) {
            if (this.moduleAutoReflectionClasses == null) {
                this.moduleAutoReflectionClasses = ZKMUtils.createHashMap(ZKMUtils.getPrimeCapacity(changeLogMapping2.moduleAutoReflectionClasses.size()));
            }

            Iterator iterator = changeLogMapping2.moduleAutoReflectionClasses.entrySet().iterator();

            while (iterator.hasNext()) {
                Entry entry = (Entry) iterator.next();
                String text6 = (String) entry.getKey();
                String text7 = (String) entry.getValue();
                String text8 = (String) this.moduleAutoReflectionClasses.get(text6);
                Map map3;
                if (text8 != null) {
                    if (!text8.equals(text7)) {
                        this.reportError(
                                "Clashing \"AutoReflectionClass:\" values for module '"
                                        + text6
                                        + "'. \""
                                        + text8
                                        + "\" clashes with \""
                                        + text7
                                        + "\" in '"
                                        + changeLogMapping2.getChangeLogName()
                                        + "'."
                        );
                        continue;
                    }

                    map3 = this.moduleAutoReflectionClasses;
                } else {
                    map3 = this.moduleAutoReflectionClasses;
                }

                map3.put(text6, text7);
            }
        }

        if (changeLogMapping2.referenceObfuscationClass != null) {
            if (this.referenceObfuscationClass != null && !this.referenceObfuscationClass.equals(changeLogMapping2.referenceObfuscationClass)) {
                this.reportError(
                        "Clashing \"ObfuscateReferencesClass:\" values. \""
                                + this.referenceObfuscationClass
                                + "\" clashes with \""
                                + changeLogMapping2.referenceObfuscationClass
                                + "\" in '"
                                + changeLogMapping2.getChangeLogName()
                                + "'."
                );
            } else {
                this.referenceObfuscationClass = changeLogMapping2.referenceObfuscationClass;
            }
        }

        if (changeLogMapping2.moduleReferenceObfuscationClasses != null && !changeLogMapping2.moduleReferenceObfuscationClasses.isEmpty()) {
            if (this.moduleReferenceObfuscationClasses == null) {
                this.moduleReferenceObfuscationClasses = ZKMUtils.createHashMap(
                        ZKMUtils.getPrimeCapacity(changeLogMapping2.moduleReferenceObfuscationClasses.size())
                );
            }

            Iterator iterator1 = changeLogMapping2.moduleReferenceObfuscationClasses.entrySet().iterator();

            while (iterator1.hasNext()) {
                Entry entry1 = (Entry) iterator1.next();
                String text9 = (String) entry1.getKey();
                String text10 = (String) entry1.getValue();
                String text11 = (String) this.moduleReferenceObfuscationClasses.get(text9);
                Map map1;
                if (text11 != null) {
                    if (!text11.equals(text10)) {
                        this.reportError(
                                "Clashing \"ObfuscateReferencesClass:\" values for module '"
                                        + text9
                                        + "'. \""
                                        + text11
                                        + "\" clashes with \""
                                        + text10
                                        + "\" in '"
                                        + changeLogMapping2.getChangeLogName()
                                        + "'."
                        );
                        continue;
                    }

                    map1 = this.moduleReferenceObfuscationClasses;
                } else {
                    map1 = this.moduleReferenceObfuscationClasses;
                }

                map1.put(text9, text10);
            }
        }

        if (changeLogMapping2.methodParameterChangeClasses != null) {
            ObjectTriple objectTriple = changeLogMapping2.methodParameterChangeClasses;
            if (this.methodParameterChangeClasses != null && !this.methodParameterChangeClasses.equals(changeLogMapping2.methodParameterChangeClasses)) {
                this.reportError(
                        "Clashing \"MethodParameterChangeClasses:\" values. \"{"
                                + (String) this.methodParameterChangeClasses.getFirst()
                                + ", "
                                + (String) this.methodParameterChangeClasses.getSecond()
                                + ", "
                                + (String) this.methodParameterChangeClasses.getThird()
                                + "}\" clash with \"{"
                                + (String) objectTriple.getFirst()
                                + ", "
                                + (String) objectTriple.getSecond()
                                + ", "
                                + (String) objectTriple.getThird()
                                + "}\" in '"
                                + changeLogMapping2.getChangeLogName()
                                + "'."
                );
            } else if (this.methodParameterChangeClasses == null || !this.methodParameterChangeClasses.equals(objectTriple)) {
                this.methodParameterChangeClasses = new ObjectTriple(objectTriple.getFirst(), objectTriple.getSecond(), objectTriple.getThird());
            }
        }

        if (changeLogMapping2.moduleMethodParameterChangeClasses != null && !changeLogMapping2.moduleMethodParameterChangeClasses.isEmpty()) {
            if (this.moduleMethodParameterChangeClasses == null) {
                this.moduleMethodParameterChangeClasses = ZKMUtils.createHashMap(
                        ZKMUtils.getPrimeCapacity(changeLogMapping2.moduleMethodParameterChangeClasses.size())
                );
            }

            Iterator iterator2 = changeLogMapping2.moduleMethodParameterChangeClasses.entrySet().iterator();

            while (iterator2.hasNext()) {
                Entry entry2 = (Entry) iterator2.next();
                String text12 = (String) entry2.getKey();
                ObjectTriple objectTriple1 = (ObjectTriple) entry2.getValue();
                ObjectTriple objectTriple2 = (ObjectTriple) this.moduleMethodParameterChangeClasses.get(text12);
                if (objectTriple2 != null && !objectTriple2.equals(objectTriple1)) {
                    this.reportError(
                            "Clashing \"MethodParameterChangeClasses:\" values for module '"
                                    + text12
                                    + "'. \"{"
                                    + (String) objectTriple2.getFirst()
                                    + ", "
                                    + (String) objectTriple2.getSecond()
                                    + ", "
                                    + (String) objectTriple2.getThird()
                                    + "}\" clash with \"{"
                                    + (String) objectTriple1.getFirst()
                                    + ", "
                                    + (String) objectTriple1.getSecond()
                                    + ", "
                                    + (String) objectTriple1.getThird()
                                    + "}\" in '"
                                    + changeLogMapping2.getChangeLogName()
                                    + "'."
                    );
                } else {
                    Map map2;
                    if (objectTriple2 != null) {
                        if (objectTriple2.equals(objectTriple1)) {
                            continue;
                        }

                        map2 = this.moduleMethodParameterChangeClasses;
                    } else {
                        map2 = this.moduleMethodParameterChangeClasses;
                    }

                    map2.put(text12, new ObjectTriple(objectTriple1.getFirst(), objectTriple1.getSecond(), objectTriple1.getThird()));
                }
            }
        }

        this.changeLogName = this.changeLogName + "<-" + changeLogMapping2.changeLogName;
        return this;
    }

    public String toOriginalTypeName(String text) throws IOException {
        if (this.reverseClassMappings == null) {
            return text;
        }

        int index = text.indexOf(91);
        String text2;
        String text3;
        Map map1;
        if (index > -1) {
            text2 = text.substring(0, index);
            text3 = text.substring(index);
            map1 = this.reverseClassMappings;
        } else {
            text2 = text;
            text3 = "";
            map1 = this.reverseClassMappings;
        }

        String text4 = (String) map1.get(ZKMUtils.slashesToDots(text2));
        return text4 == null ? text : text4 + text3;
    }

    public String lookupNewMethodName(String text, MethodSignature methodSignature1) throws IOException {
        if (this.methodMappings == null) {
            return null;
        }

        MethodSignature methodSignature2 = (MethodSignature) this.methodMappings.getValue(ZKMUtils.slashesToDots(text), methodSignature1);
        if (methodSignature2 == null) {
            return null;
        }

        String name = methodSignature2.getName();
        return name.equals(methodSignature1.getName()) ? null : name;
    }

    public void collectParameterObfuscatedMethods(int index, ClassResolver classResolver1,
            int index2) throws ZKMException, IOException {
        ChangeLogSimpleNode.getOpaqueStrings();
        this.parameterObfuscatedMethods = ZKMUtils.createHashSet();
        if (this.hasParameterObfuscation()) {
            this.parameterObfuscatedMethods = ZKMUtils.createHashSet();
            Iterator iterator = this.rawMethodMappings.entrySet().iterator();

            while (iterator.hasNext()) {
                Entry entry = (Entry) iterator.next();
                String text = (String) entry.getKey();
                String text2 = ZKMUtils.dotsToSlashes(text);
                ClassFileBase classFileBase = classResolver1.getClassFile(text2);
                Iterator iterator1 = ((ListMultimap) entry.getValue()).entrySet().iterator();

                while (true) {
                    if (iterator1.hasNext()) {
                        Entry entry1 = (Entry) iterator1.next();
                        ChangeLogMemberKey changeLogMemberKey = (ChangeLogMemberKey) entry1.getKey();
                        String text3 = MethodSignature.javaTypeToDescriptor(changeLogMemberKey.getType());
                        String name2 = changeLogMemberKey.getName();
                        MethodSignature methodSignature1 = new MethodSignature(
                                name2, MethodSignature.parseParameterList(changeLogMemberKey.getParameterTypes()), text3
                        );
                        List list1 = (List) entry1.getValue();
                        if (index >= 0) {
                            NewNameMapping newNameMapping = (NewNameMapping) list1.get(0);
                            AbstractMethodInfo abstractMethodInfo = classFileBase.findMethod(methodSignature1);
                            if (index2 <= 0 || abstractMethodInfo != null) {
                                boolean parametersObfuscated = newNameMapping.isParametersObfuscated();
                                if (index2 > 0) {
                                    if (!parametersObfuscated) {
                                        continue;
                                    }

                                    parametersObfuscated = name2.equals(newNameMapping.getNewName());
                                }

                                if (!parametersObfuscated) {
                                    this.parameterObfuscatedMethods.add(abstractMethodInfo);
                                } else if (newNameMapping.isParametersObfuscated()) {
                                    this.reportFatalError(
                                            "Method '"
                                                    + abstractMethodInfo.toDisplayString()
                                                    + "' in class '"
                                                    + text
                                                    + "' is specified as having its parameters obfuscated but not having its name changed. This not supported. Has the change log been edited?"
                                    );
                                }
                            }
                            continue;
                        }
                    }

                    if (index > 0) {
                        break;
                    }
                }
            }
        }
    }

    public Map getMemberClassEntries() {
        return ZKMUtils.copyToHashMap(this.memberClassEntries);
    }

    public SetMultiMap getRenamedMethodSignatures() {
        SetMultiMap setMultiMap = new SetMultiMap(this.methodMappings.getKeyCount());
        Iterator iterator = this.methodMappings.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry entry = (Entry) iterator.next();
            String text = (String) entry.getKey();
            Iterator iterator1 = ((Map) entry.getValue()).entrySet().iterator();

            while (iterator1.hasNext()) {
                Entry entry1 = (Entry) iterator1.next();
                MethodSignature methodSignature1 = (MethodSignature) entry1.getKey();
                MethodSignature methodSignature2 = (MethodSignature) entry1.getValue();
                if (!methodSignature1.getName().equals(methodSignature2.getName())) {
                    setMultiMap.addValue(ZKMUtils.dotsToSlashes(text), methodSignature2);
                }
            }
        }

        return setMultiMap;
    }

    @Override
    public void incrementPackageCount() {
        this.packageCount++;
    }

    public void checkClassPackageNameClashes() {
        if (this.classMappings != null && this.packageMappings != null && this.scriptEnvironment.isLooseClassFilesLoaded()) {
            Iterator iterator = this.classMappings.entrySet().iterator();

            while (iterator.hasNext()) {
                Entry entry = (Entry) iterator.next();
                String text = (String) entry.getKey();
                String text2 = (String) entry.getValue();
                if (this.reversePackageMappings.containsKey(text2)) {
                    Map map1 = this.reversePackageMappings.getInnerMap(text2);
                    ArrayList arrayList = new ArrayList(map1.keySet());
                    Collections.sort(arrayList);
                    this.reportError(
                            "Class \""
                                    + text
                                    + "\" and package \""
                                    + (String) arrayList.get(0)
                                    + "\" are both remapped to \""
                                    + text2
                                    + "\". This could cause problems because some classes have been opened from the file system."
                    );
                }
            }

            if (this.autoReflectionClass != null && this.reverseClassMappings.containsKey(this.autoReflectionClass)) {
                this.reportError(
                        "Class \""
                                + this.autoReflectionClass
                                + "\" appears as the AutoReflection lookup class but it also appears as a new class name for the class '"
                                + (String) this.reverseClassMappings.get(this.autoReflectionClass)
                                + "'."
                );
            }

            if (this.referenceObfuscationClass != null && this.reverseClassMappings.containsKey(this.referenceObfuscationClass)) {
                this.reportError(
                        "Class \""
                                + this.referenceObfuscationClass
                                + "\" appears as the "
                                + "Reference Obfuscation"
                                + " lookup class but it also appears as a new class name for the class '"
                                + (String) this.reverseClassMappings.get(this.referenceObfuscationClass)
                                + "'."
                );
            }
        }
    }

    public void mergeLineNumberMappings(ChangeLogMapping changeLogMapping2, List list1) throws IOException {
        Iterator iterator = list1.iterator();

        while (iterator.hasNext()) {
            String text = (String) iterator.next();
            if (this.getLineNumberMappings(text) == null) {
                ListMultimap listMultimap = changeLogMapping2.getLineNumberMappings(text);
                if (listMultimap != null) {
                    if (this.lineNumberMappings == null) {
                        this.lineNumberMappings = new NestedMultiMap(changeLogMapping2.classCount);
                    }

                    this.lineNumberMappings.putMultimap(text, new ListMultimap(listMultimap));
                }
            }
        }
    }

    @Override
    public void addModuleReferenceObfuscationClass(Object context, Object context2) {
        String text = (String) this.moduleReferenceObfuscationClasses.put(context2, context);
    }

    public void putResolvedFieldMapping(String text, String text2, FieldSignature fieldSignature,
            FieldSignature fieldSignature1, HashMap hashMap) {
        TwoKeyMap twoKeyMap;
        if ((FieldSignature) this.fieldMappings.putValue(text2, fieldSignature, fieldSignature1) != null) {
            this.reportError("Field \"" + fieldSignature.formatDeclaration(hashMap) + "\" appears more than once in class \"" + text + "\"");
            twoKeyMap = this.reverseFieldMappings;
        } else {
            twoKeyMap = this.reverseFieldMappings;
        }

        FieldSignature fieldSignature2 = (FieldSignature) twoKeyMap.putValue(text2, fieldSignature1, fieldSignature);
        if (fieldSignature2 != null) {
            this.reportError(
                    "Fields \""
                            + fieldSignature2.formatDeclaration(hashMap)
                            + "\" and \""
                            + fieldSignature.formatDeclaration(hashMap)
                            + "\" are both mapped to \""
                            + fieldSignature1.formatDeclaration(hashMap)
                            + "\" in class \""
                            + text
                            + "\""
            );
        }
    }

    public String describeNewMethod(String text, String text2, String[] strings, String text3) throws IOException {
        if (this.rawMethodMappings == null) {
            return null;
        }

        String text4 = ZKMUtils.slashesToDots(text);
        String text5 = this.joinTypeNames(strings);
        String text6 = text3;
        String text7 = text5;
        String text8 = text2;
        ChangeLogMemberKey changeLogMemberKey = this.createMethodKey(text8, text7, text6);
        List list1 = this.rawMethodMappings.getValues(text4, changeLogMemberKey);
        if (list1 != null && list1.size() > 0) {
            if (list1.size() != 1) {
                this.reportError("Class '" + text4 + "' has multiple methods '" + text2 + "(" + text5 + ")'.");
                return null;
            }

            NewNameMapping newNameMapping = (NewNameMapping) list1.get(0);
            StringBuilder stringBuilder = new StringBuilder();

            for (int i = 0; i < strings.length; i++) {
                stringBuilder.append(strings[i]);
                if (i < strings.length - 1) {
                    stringBuilder.append(", ");
                }
            }

            String effectiveParameterTypes = newNameMapping.getEffectiveParameterTypes();
            if (!text2.equals(newNameMapping.getNewName()) || newNameMapping.isSignatureChanged() || effectiveParameterTypes != null && !effectiveParameterTypes.equals(stringBuilder.toString())) {
                StringBuilder stringBuilder1 = new StringBuilder();
                String type = changeLogMemberKey.getType();
                if (type != null && type.length() > 0) {
                    stringBuilder1.append(this.toOriginalTypeName(type));
                    stringBuilder1.append(' ');
                }

                stringBuilder1.append(newNameMapping.getNewName());
                stringBuilder1.append('(');
                stringBuilder1.append(effectiveParameterTypes);
                stringBuilder1.append(')');
                return stringBuilder1.toString();
            }
            return null;
        }
        return null;
    }

    public String getOriginalMethodName(String text, String text2, String[] strings, String text3) throws IOException {
        if (this.reverseMethodMappings == null) {
            this.buildReverseMethodMappings();
        }

        if (this.reverseMethodMappings != null) {
            String text4 = ZKMUtils.slashesToDots(text);
            ComparableKeyValue comparableKeyValue = this.createNameTypeKey(text2, text3);
            String text5 = this.joinTypeNames(strings);
            List list1 = this.reverseMethodMappings.getValues(text4, comparableKeyValue, text5);
            if (list1 != null && list1.size() > 0) {
                if (list1.size() == 1) {
                    String text6 = (String) list1.get(0);
                    return !text6.equals(text2) ? text6 : null;
                }
                this.reportError("Class '" + text4 + "' has multiple methods '" + text2 + "(" + text5 + ")'.");
                return null;
            }
            return null;
        }
        return null;
    }

    public void removeRawFieldMapping(String text, String text2, String text3) throws IOException {
        String text4 = ZKMUtils.slashesToDots(text);
        ChangeLogClassKey changeLogClassKey = this.createFieldKey(text2, text3);
        this.rawFieldMappings.removeInnerKey(text4, changeLogClassKey);
    }

    public void removeClassMapping(String text) throws IOException {
        String text2 = text;
        if (text2 != null) {
            text2 = ZKMUtils.slashesToDots(text2);
        }

        if (this.classMappings != null) {
            String text3 = (String) this.classMappings.get(text2);
            String text4 = (String) this.classMappings.remove(text2);
            Map map1;
            if (this.removedClassMappings == null) {
                this.removedClassMappings = ZKMUtils.createHashMap();
                map1 = this.removedClassMappings;
            } else {
                map1 = this.removedClassMappings;
            }

            map1.put(text2, text3);
            this.reverseClassMappings.remove(text3);
            if (this.rawFieldMappings != null) {
                ListMultimap listMultimap = this.rawFieldMappings.removeMultimap(text2);
                if (listMultimap != null) {
                    if (this.removedClassFieldMappings == null) {
                        this.removedClassFieldMappings = new NestedMultiMap();
                    }

                    this.removedClassFieldMappings.putMultimap(text2, listMultimap);
                }
            }

            if (this.rawMethodMappings != null) {
                this.rawMethodMappings.removeMultimap(text2);
            }

            if (this.memberClassEntries != null) {
                this.memberClassEntries.remove(text2);
            }

            if (this.sourceNameMappings != null) {
                this.sourceNameMappings.remove(text3);
            }

            if (this.lineNumberMappings != null) {
                this.lineNumberMappings.removeMultimap(text3);
            }

            this.logWarning("Class '" + text2 + "' no longer appears in the opened classes and will be assumed to be no longer used.");
        }
    }

    public Map getClassMappings() {
        return this.classMappings != null ? ZKMUtils.copyToHashMap(this.classMappings) : null;
    }

    public void putRawFieldMapping(Object context, ChangeLogClassKey changeLogClassKey, Object context2) {
        if (this.rawFieldMappings == null) {
            this.rawFieldMappings = new NestedMultiMap(this.classCount, 5, 5);
        }

        this.rawFieldMappings.addValue(context, changeLogClassKey, context2);
        if (changeLogClassKey.getType() != null) {
            this.fieldsHaveTypes = true;
        } else {
            this.fieldsHaveTypes = false;
        }
    }

    public void removeAddedParameters(Object context) {
        if (this.addedParametersByMethod != null) {
            AddedParameter[] addedParameters1 = (AddedParameter[]) this.addedParametersByMethod.remove(context);
        }
    }

    public Enumeration getFieldMappedClassNames() {
        if (this.fieldMappings == null) {
            return null;
        }

        ArrayList arrayList = new ArrayList(this.fieldMappings.getKeyCount());
        Enumeration enumeration = this.fieldMappings.keys();

        while (enumeration.hasMoreElements()) {
            String text = (String) enumeration.nextElement();
            arrayList.add(ZKMUtils.dotsToSlashes(text));
        }

        return Collections.enumeration(arrayList);
    }

    public Map getParameterChangeKeysByMethod() {
        HashMap hashMap = ZKMUtils.createHashMap(ZKMUtils.getPrimeCapacity(this.parameterChangeKeysByMethod.size()));
        Iterator iterator = this.parameterChangeKeysByMethod.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry entry = (Entry) iterator.next();
            hashMap.put((MethodInfo) entry.getKey(), entry.getValue());
        }

        return hashMap;
    }

    public ListMultimap copyRawMethodMappings(String text) {
        if (this.rawMethodMappings != null) {
            ListMultimap listMultimap = this.rawMethodMappings.getMultimap(text);
            return listMultimap == null ? null : new ListMultimap(listMultimap);
        }
        return null;
    }

    public String getSourceName(String text) throws IOException {
        if (this.sourceNameMappings != null) {
            String text2 = ZKMUtils.slashesToDots(text);
            return (String) this.sourceNameMappings.get(text2);
        }
        return null;
    }

    public List listMethodEntries(String text) {
        ArrayList arrayList = new ArrayList();
        if (this.rawMethodMappings != null) {
            ListMultimap listMultimap = this.rawMethodMappings.getMultimap(text);
            if (listMultimap != null) {
                StringBuilder stringBuilder = new StringBuilder();
                Enumeration enumeration = listMultimap.keys();

                while (enumeration.hasMoreElements()) {
                    ChangeLogMemberKey changeLogMemberKey = (ChangeLogMemberKey) enumeration.nextElement();
                    stringBuilder.setLength(0);
                    stringBuilder.append(changeLogMemberKey.getType());
                    stringBuilder.append(" ");
                    stringBuilder.append(changeLogMemberKey.getName());
                    stringBuilder.append('(');
                    stringBuilder.append(changeLogMemberKey.getParameterTypes());
                    stringBuilder.append(')');
                    arrayList.add(stringBuilder.toString());
                }
            }
        }

        return arrayList;
    }

    public ChangeLogMemberKey createMethodKey(String text, String text2, String text3) {
        String text4 = this.methodsHaveReturnTypes ? text3 : null;
        byte value = 0;
        String text5 = text4;
        String text6 = text2;
        String text7 = text;
        return new ChangeLogMemberKey(text7, text6, text5, value);
    }

    public void removeFieldMapping(String text, FieldSignature fieldSignature) throws IOException {
        String text2 = text;
        text2 = ZKMUtils.slashesToDots(text2);
        if (this.fieldMappings != null) {
            FieldSignature fieldSignature1 = (FieldSignature) this.fieldMappings.removeValue(text2, fieldSignature);
            FieldSignature fieldSignature2 = (FieldSignature) this.reverseFieldMappings.removeValue(text2, fieldSignature1);
        }
    }

    public ChangeLogMemberKey createMethodKeyForDescriptor(String text, String text2, String text3) {
        String text4;
        boolean flag;
        if (ConstantPoolEntry.isFieldDescriptor(text3)) {
            text4 = ConstantPoolEntry.descriptorToJavaType(text3);
            flag = this.methodsHaveReturnTypes;
        } else {
            text4 = text3;
            flag = this.methodsHaveReturnTypes;
        }

        ChangeLogMemberKey changeLogMemberKey;
        if (flag) {
            changeLogMemberKey = new ChangeLogMemberKey(text, text2, text4, 0);
        } else {
            changeLogMemberKey = new ChangeLogMemberKey(text, text2, null, 0);
        }

        return changeLogMemberKey;
    }

    public AddedParameter[] getAddedParameters(Object context) {
        return this.addedParametersByMethod == null ? null : (AddedParameter[]) this.addedParametersByMethod.get(context);
    }

    public void buildReverseMethodMappings() throws IOException {
        this.reverseMethodMappings = new ThreeKeyMultiMap();
        if (this.rawMethodMappings != null) {
            Enumeration enumeration = this.rawMethodMappings.keys();

            while (enumeration.hasMoreElements()) {
                String text = (String) enumeration.nextElement();
                String newClassName = this.getNewClassName(text);
                NestedMultiMap nestedMultiMap;
                if (newClassName == null) {
                    newClassName = text;
                    nestedMultiMap = this.rawMethodMappings;
                } else {
                    newClassName = ZKMUtils.slashesToDots(newClassName);
                    nestedMultiMap = this.rawMethodMappings;
                }

                ListMultimap listMultimap = nestedMultiMap.getMultimap(text);
                Enumeration enumeration1 = listMultimap.keys();

                while (enumeration1.hasMoreElements()) {
                    ChangeLogMemberKey changeLogMemberKey = (ChangeLogMemberKey) enumeration1.nextElement();
                    String parameterTypes = changeLogMemberKey.getParameterTypes();
                    String text2 = this.mapTypeList(parameterTypes, this.classMappings);
                    String type = changeLogMemberKey.getType();
                    String text3 = null;
                    if (type != null) {
                        text3 = AbstractChangeLog.mapTypeName(type, this.classMappings);
                    }

                    Iterator iterator = listMultimap.getValues(changeLogMemberKey).iterator();

                    while (iterator.hasNext()) {
                        NewNameMapping newNameMapping = (NewNameMapping) iterator.next();
                        ComparableKeyValue comparableKeyValue = new ComparableKeyValue(newNameMapping.getNewName(), text3);
                        String effectiveParameterTypes;
                        ThreeKeyMultiMap threeKeyMultiMap;
                        if (newNameMapping.hasParameterChangeData()) {
                            effectiveParameterTypes = newNameMapping.getEffectiveParameterTypes();
                            threeKeyMultiMap = this.reverseMethodMappings;
                        } else {
                            effectiveParameterTypes = text2;
                            threeKeyMultiMap = this.reverseMethodMappings;
                        }

                        threeKeyMultiMap.addValue(newClassName, comparableKeyValue, effectiveParameterTypes, changeLogMemberKey.getName());
                    }
                }
            }
        }
    }

    public List getLibraryMethodAddedParameters() {
        ArrayList arrayList = new ArrayList();
        if (this.addedParametersByMethod != null) {
            Iterator iterator = this.addedParametersByMethod.entrySet().iterator();

            while (iterator.hasNext()) {
                Entry entry = (Entry) iterator.next();
                AbstractMethodInfo abstractMethodInfo = (AbstractMethodInfo) entry.getKey();
                if (!abstractMethodInfo.isProgramMember()) {
                    arrayList.add(new ObjectPair(abstractMethodInfo, entry.getValue()));
                }
            }
        }

        return arrayList;
    }

    public String getChangeLogName() {
        return this.changeLogName;
    }

    public ListMultimap copyRawFieldMappings(String text) {
        if (this.rawFieldMappings != null) {
            ListMultimap listMultimap = this.rawFieldMappings.getMultimap(text);
            return listMultimap == null ? null : new ListMultimap(listMultimap);
        }
        return null;
    }

    public ComparableKeyValue createNameTypeKey(String text, String text2) {
        String text3 = this.methodsHaveReturnTypes ? text2 : null;
        String text4 = text;
        return new ComparableKeyValue(text4, text3);
    }

    public String getResolvedNewFieldName(String text, FieldSignature fieldSignature) throws IOException {
        if (this.fieldMappings == null) {
            return null;
        }

        FieldSignature fieldSignature1 = (FieldSignature) this.fieldMappings.getValue(ZKMUtils.slashesToDots(text), fieldSignature);
        return fieldSignature1 != null && !fieldSignature1.equals(fieldSignature) ? fieldSignature1.getName() : null;
    }

    public void applyLooseFieldExclusions(NameExclusionSet nameExclusionSet, HashMap hashMap,
            ClassMemberLookup classMemberLookup1) throws IOException {
        TwoKeyMap twoKeyMap = new TwoKeyMap(this.fieldMappings.getKeyCount());
        TwoKeyMap twoKeyMap1 = new TwoKeyMap(this.reverseFieldMappings.getKeyCount());
        Enumeration enumeration = this.fieldMappings.keys();

        while (enumeration.hasMoreElements()) {
            String text = (String) enumeration.nextElement();
            Iterator iterator = this.fieldMappings.getInnerMap(text).entrySet().iterator();

            while (iterator.hasNext()) {
                Entry entry = (Entry) iterator.next();
                FieldSignature fieldSignature = (FieldSignature) entry.getKey();
                FieldSignature fieldSignature1 = (FieldSignature) entry.getValue();
                FieldInfo fieldInfo = classMemberLookup1.findField(ZKMUtils.dotsToSlashes(text), fieldSignature.getName(), fieldSignature.getDescriptor());
                String text2 = (String) ZKMUtils.mapOrSelf(ZKMUtils.dotsToSlashes(text), hashMap);
                text2 = ZKMUtils.slashesToDots(text2);
                if (nameExclusionSet.isFieldExcluded(fieldInfo)) {
                    if (!fieldSignature.getName().equals(fieldSignature1.getName())) {
                        FieldSignature fieldSignature2 = (FieldSignature) fieldSignature.clone();
                        this.logWarning(
                                "Field '"
                                        + fieldSignature.getName()
                                        + "' in class '"
                                        + text2
                                        + "' could not be renamed to '"
                                        + fieldSignature1.getName()
                                        + "' because it has been excluded and the input change log is specified as loose. It will not be renamed."
                        );
                        twoKeyMap.putValue(text, fieldSignature, fieldSignature2);
                        FieldSignature fieldSignature3 = (FieldSignature) twoKeyMap1.putValue(text, fieldSignature2, fieldSignature);
                        if (fieldSignature3 != null) {
                            this.reportFatalError(
                                    "Field name clash in class '"
                                            + text2
                                            + "' after field exclusions.  Both '"
                                            + fieldSignature.getName()
                                            + "' and '"
                                            + fieldSignature3.getName()
                                            + "' are renamed to '"
                                            + fieldSignature2.getName()
                                            + "'. (1)"
                            );
                        }
                    } else {
                        twoKeyMap.putValue(text, fieldSignature, fieldSignature1);
                        FieldSignature fieldSignature4 = (FieldSignature) twoKeyMap1.putValue(text, fieldSignature1, fieldSignature);
                        if (fieldSignature4 != null) {
                            this.reportFatalError(
                                    "Field name clash in class '"
                                            + text2
                                            + "' after field exclusions.  Both '"
                                            + fieldSignature.getName()
                                            + "' and '"
                                            + fieldSignature4.getName()
                                            + "' are renamed to '"
                                            + fieldSignature1.getName()
                                            + "'. (2)"
                            );
                        }
                    }
                } else {
                    twoKeyMap.putValue(text, fieldSignature, fieldSignature1);
                    FieldSignature fieldSignature5 = (FieldSignature) twoKeyMap1.putValue(text, fieldSignature1, fieldSignature);
                    if (fieldSignature5 != null) {
                        this.reportFatalError(
                                "Field name clash in class '"
                                        + text2
                                        + "' after field exclusions.  Both '"
                                        + fieldSignature.getName()
                                        + "' and '"
                                        + fieldSignature5.getName()
                                        + "' are renamed to '"
                                        + fieldSignature1.getName()
                                        + "'. (3)"
                        );
                    }
                }
            }
        }

        this.fieldMappings = twoKeyMap;
        this.reverseFieldMappings = twoKeyMap1;
    }

    @Override
    public void addMainFlowObfuscationData(Object context, Object list) throws ZKMException, IOException {
        List list1 = (List) list;
        String text = (String) context;
        if (!this.errorsFound) {
            this.addFlowObfuscationEntry(text, list1, true, "TraceBackClass:", (String) null);
        }
    }

    public Map getParameterChangeKeysByClass() {
        return ZKMUtils.copyToHashMap(this.parameterChangeKeysByClass);
    }

    public ArrayList getRenamedPackageNames() {
        ArrayList arrayList = new ArrayList(this.packageCount);
        HashSet hashSet = ZKMUtils.createHashSet(ZKMUtils.getPrimeCapacity(this.packageCount));
        if (this.reversePackageMappings != null) {
            Enumeration enumeration = this.reversePackageMappings.keys();

            while (enumeration.hasMoreElements()) {
                String text = (String) enumeration.nextElement();
                Iterator iterator = this.reversePackageMappings.getInnerMap(text).keySet().iterator();

                while (iterator.hasNext()) {
                    String text2 = (String) iterator.next();
                    if (!text.equals(text2) && hashSet.add(text)) {
                        arrayList.add(ZKMUtils.dotsToSlashes(text));
                    }
                }
            }
        }

        return arrayList;
    }

    public void rebuildReverseClassMappings(String text) {
        this.reverseClassMappings.clear();
        Iterator iterator = this.classMappings.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry entry = (Entry) iterator.next();
            String text2 = (String) entry.getKey();
            String packageName = getPackageName(text2);
            String text3 = (String) entry.getValue();
            String simpleName = getSimpleName(text3);
            if (packageName.length() == 0) {
                String text4 = ((java.lang.String) (this.reverseClassMappings.put(text3, text2)));
                if (text4 != null) {
                    this.reportError(
                            "Mapping clash while merging with \""
                                    + text
                                    + "\". Class name \""
                                    + text4
                                    + "\"  \""
                                    + text3
                                    + "\". Cannot also map \""
                                    + text2
                                    + "\" to \""
                                    + text3
                                    + "\" (1)"
                    );
                    return;
                }
            } else {
                String text5 = (String) this.packageMappings.get(packageName);
                String value;
                if (text5.length() > 0) {
                    value = text5 + "." + simpleName;
                    entry.setValue(value);
                } else {
                    value = simpleName;
                    entry.setValue(value);
                }

                String text6 = ((java.lang.String) (this.reverseClassMappings.put(value, text2)));
                if (text6 != null) {
                    this.reportError(
                            "Mapping clash while merging with \""
                                    + text
                                    + "\". Class name \""
                                    + text6
                                    + "\" already mapped to \""
                                    + value
                                    + "\". Cannot also map \""
                                    + text2
                                    + "\" to \""
                                    + value
                                    + "\" (2)"
                    );
                    return;
                }
            }
        }
    }

    public void checkMemberTypeConsistency() {
        if (this.classMappings != null) {
            ArrayList arrayList = new ArrayList(this.classMappings.keySet());
            Collections.sort(arrayList);
            this.checkFieldTypeConsistency(arrayList);
            this.checkMethodReturnTypeConsistency(arrayList);
        }
    }

    public ArrayList getFieldMappingPairs(String text) throws IOException {
        String text2 = text;
        text2 = ZKMUtils.slashesToDots(text2);
        if (this.fieldMappings != null) {
            Map map1 = this.fieldMappings.getInnerMap(text2);
            if (map1 != null) {
                ArrayList arrayList = new ArrayList();
                Iterator iterator = map1.entrySet().iterator();

                while (iterator.hasNext()) {
                    Entry entry = (Entry) iterator.next();
                    arrayList.add(new ObjectPair(entry.getKey(), entry.getValue()));
                }

                return arrayList;
            }
        }

        return null;
    }

    public void derivePackageMappingsFromClasses() {
        if (this.classMappings != null) {
            HashMap hashMap = ZKMUtils.createHashMap();
            Iterator iterator = this.classMappings.entrySet().iterator();

            while (iterator.hasNext()) {
                Entry entry = (Entry) iterator.next();
                String text = (String) entry.getKey();
                String packageName = getPackageName(text);
                String text2 = (String) entry.getValue();
                String packageName2 = getPackageName(text2);
                String text3 = null;
                if (this.packageMappings != null) {
                    text3 = (String) this.packageMappings.get(packageName);
                }

                if (packageName.length() > 0) {
                    if (packageName.equals(packageName2)) {
                        if (text3 != null) {
                            if (!packageName2.equals(text3)) {
                                this.reportError(
                                        "Class \""
                                                + text
                                                + "\" is remapped to \""
                                                + text2
                                                + "\" but package '"
                                                + packageName
                                                + "\" should be remapped to \""
                                                + text3
                                                + "\" (1)"
                                );
                            }
                        } else {
                            String text4 = ((java.lang.String) (hashMap.put(packageName, packageName2)));
                            if (text4 != null && !packageName2.equals(text4)) {
                                this.reportError(
                                        "Class \""
                                                + text
                                                + "\" is remapped to \""
                                                + text2
                                                + "\" but the package remapping is inconsistent with that of another class : \""
                                                + packageName2
                                                + " != "
                                                + text4
                                                + "\"."
                                );
                            }
                        }
                    } else if (text3 != null) {
                        if (!packageName2.equals(text3)) {
                            this.reportError(
                                    "Class \""
                                            + text
                                            + "\" is remapped to \""
                                            + text2
                                            + "\" but package '"
                                            + packageName
                                            + "\" should be remapped to \""
                                            + text3
                                            + "\" (2)"
                            );
                        }
                    } else {
                        this.reportError("Class \"" + text + "\" is remapped to \"" + text2 + "\" but there is no corresponding packge level remapping.");
                    }
                } else if (packageName2.length() > 0) {
                    this.reportError("Class \"" + text + "\" is remapped to \"" + text2 + "\" but current version cannot handle remapping of default package.");
                }
            }

            Entry[] entrys = new Entry[hashMap.size()];
            hashMap.entrySet().toArray(entrys);
            StringKeyEntryComparator stringKeyEntryComparator = new StringKeyEntryComparator(this);
            Arrays.sort(entrys, stringKeyEntryComparator);

            for (int i = 0; i < entrys.length; i++) {
                this.putPackageMapping((String) entrys[i].getValue(), (String) entrys[i].getKey(), false);
            }
        }
    }

    public String lookupOriginalFieldName(String text, String text2, String text3,
            NestedMultiMap nestedMultiMap) throws IOException {
        if (nestedMultiMap != null) {
            String originalClassName = this.getOriginalClassName(text);
            if (originalClassName == null) {
                originalClassName = text;
            } else {
                originalClassName = ZKMUtils.slashesToDots(originalClassName);
            }

            String text4 = this.toOriginalTypeName(text3);
            if (text4 == null) {
                text4 = text3;
            } else {
                text4 = ZKMUtils.slashesToDots(text4);
            }

            ListMultimap listMultimap = nestedMultiMap.getMultimap(originalClassName);
            if (listMultimap == null) {
                return text2;
            }

            Iterator iterator = listMultimap.entrySet().iterator();

            while (iterator.hasNext()) {
                Entry entry = (Entry) iterator.next();
                ChangeLogClassKey changeLogClassKey = (ChangeLogClassKey) entry.getKey();
                if (changeLogClassKey.getType().equals(text4) && ((List) entry.getValue()).contains(text2)) {
                    return changeLogClassKey.getName();
                }
            }

            return text2;
        }
        return text2;
    }

    public boolean containsFieldMapping(String text, String text2, String text3) throws IOException {
        if (this.rawFieldMappings != null) {
            String text4 = ZKMUtils.slashesToDots(text);
            ChangeLogClassKey changeLogClassKey = this.createFieldKey(text2, text3);
            return this.rawFieldMappings.containsInnerKey(text4, changeLogClassKey);
        }
        return false;
    }

    public String getNewFieldName(String text, String text2, String text3) throws IOException {
        return this.lookupNewFieldName(text, text2, text3, this.rawFieldMappings);
    }

    public ArrayList getSortedPackageNames() {
        ArrayList arrayList = new ArrayList(this.packageCount);
        if (this.packageMappings != null) {
            Iterator iterator = this.packageMappings.keySet().iterator();

            while (iterator.hasNext()) {
                String text = (String) iterator.next();
                arrayList.add(ZKMUtils.dotsToSlashes(text));
            }
        }

        Collections.sort(arrayList);
        return arrayList;
    }

    public boolean hasFieldMapping(String text, FieldSignature fieldSignature) throws IOException {
        return this.fieldMappings != null && this.fieldMappings.containsKeys(ZKMUtils.slashesToDots(text), fieldSignature);
    }

    public void renameMappedClass(String text, String text2) throws IOException {
        String text3 = ZKMUtils.slashesToDots(text);
        String text4 = ZKMUtils.slashesToDots(text2);
        String text5;
        if (this.hasClassMapping(text3)) {
            text5 = (String) this.classMappings.get(text3);
            this.removeClassMapping(text3);
        } else {
            text5 = (String) this.removedClassMappings.get(text3);
        }

        this.addClassMapping(text5, text4);
    }

    public void mergeFieldMappings(ChangeLogMapping changeLogMapping2, List list1) {
        if (this.rawFieldMappings != null && this.fieldsHaveTypes != changeLogMapping2.fieldsHaveTypes) {
            this.reportError(
                    "Change log fields "
                            + (this.fieldsHaveTypes ? "have types" : "have no types")
                            + " which is inconsistent with change log \""
                            + changeLogMapping2.changeLogName
                            + "\" whose fields "
                            + (changeLogMapping2.fieldsHaveTypes ? "have types" : "have no types")
                            + ". All field entries in change logs being merged must have types or no field entries can have types."
            );
        } else {
            int count = list1.size();

            for (int i = 0; i < count; i++) {
                String text = (String) list1.get(i);
                ListMultimap listMultimap = changeLogMapping2.rawFieldMappings.getMultimap(text);
                if (listMultimap != null) {
                    EnumerationBackedList enumerationBackedList = new EnumerationBackedList(listMultimap.keys());
                    Collections.sort(enumerationBackedList);
                    int bc = enumerationBackedList.size();

                    for (int j = 0; j < bc; j++) {
                        ChangeLogClassKey changeLogClassKey = (ChangeLogClassKey) enumerationBackedList.get(j);
                        String name2 = changeLogClassKey.getName();
                        String type = changeLogClassKey.getType();
                        List list2 = listMultimap.getValues(changeLogClassKey);
                        if (list2.size() > 1) {
                            if (changeLogMapping2.fieldsHaveTypes) {
                                this.reportError(
                                        "More than one field \""
                                                + type
                                                + " "
                                                + name2
                                                + "\" appears in class \""
                                                + text
                                                + "\" in log \""
                                                + changeLogMapping2.changeLogName
                                                + "\"."
                                );
                            } else {
                                this.reportError(
                                        "More than one field with the name \""
                                                + name2
                                                + "\" appears in class \""
                                                + text
                                                + "\" in log \""
                                                + changeLogMapping2.changeLogName
                                                + "\" but there are no field types to allow the mappings to be distinguished."
                                );
                            }
                        } else {
                            String text2 = (String) list2.get(0);
                            if (this.rawFieldMappings != null) {
                                List list3 = this.rawFieldMappings.getValues(text, changeLogClassKey);
                                if (list3 != null && list3.size() > 0) {
                                    if (list3.size() == 1) {
                                        String text3 = (String) list3.get(0);
                                        if (!text3.equals(text2)) {
                                            this.logWarning(
                                                    "Field \""
                                                            + (type != null ? type + " " : "")
                                                            + name2
                                                            + "\" mapping clash in class \""
                                                            + text
                                                            + "\" while merging with \""
                                                            + changeLogMapping2.changeLogName
                                                            + "\". Will be mapped to \""
                                                            + text3
                                                            + "\" and not \""
                                                            + text2
                                                            + "\""
                                            );
                                        }
                                    } else if (list3.size() > 1) {
                                        if (this.fieldsHaveTypes) {
                                            this.reportError("More than one field \"" + type + " " + name2 + "\" appears in class \"" + text + "\" in log.");
                                        } else {
                                            this.reportError(
                                                    "More than one field with the name \""
                                                            + name2
                                                            + "\" appears in class \""
                                                            + text
                                                            + "\" in log but there are no field types to allow the mappings to be distinguished."
                                            );
                                        }
                                    }
                                } else {
                                    this.putRawFieldMapping(text, changeLogClassKey, text2);
                                }
                            } else {
                                this.putRawFieldMapping(text, changeLogClassKey, text2);
                            }
                        }
                    }
                }
            }
        }
    }

    public void putResolvedMethodMapping(String text, String text2, MethodSignature methodSignature1,
            ChangeLogMethodSignature changeLogMethodSignature, HashMap hashMap, TwoKeyMap twoKeyMap,
            TwoKeyMap twoKeyMap1, TwoKeyMap twoKeyMap2) {
        if ((MethodSignature) this.methodMappings.putValue(text2, methodSignature1, changeLogMethodSignature) != null) {
            this.reportError("Method '" + methodSignature1.getNameWithParameters(hashMap) + "' appears more than once in class '" + text + "'");
        }

        MethodSignature methodSignature2 = (MethodSignature) twoKeyMap.putValue(text2, changeLogMethodSignature, methodSignature1);
        String text3 = methodSignature1.formatParameters(hashMap);
        if (methodSignature2 != null) {
            this.reportError(
                    "Methods '"
                            + methodSignature2.getName()
                            + text3
                            + "' and '"
                            + methodSignature1.getName()
                            + text3
                            + "' are both mapped to the same name '"
                            + changeLogMethodSignature.getName()
                            + "' in class '"
                            + text
                            + "'"
            );
        }

        if (twoKeyMap1 != null) {
            MethodSignature methodSignature3 = this.withAddedParameters(changeLogMethodSignature, ZKMUtils.dotsToSlashes(text2), twoKeyMap2);
            MethodSignature methodSignature4 = (MethodSignature) twoKeyMap1.putValue(text2, methodSignature3, methodSignature1);
            if (methodSignature4 != null) {
                this.reportError(
                        "Methods '"
                                + methodSignature4.getNameWithParameters(hashMap)
                                + "' and '"
                                + methodSignature1.getNameWithParameters(hashMap)
                                + "' are both mapped to '"
                                + changeLogMethodSignature.toDeclarationString()
                                + "' in class '"
                                + text
                                + "'"
                );
            }
        }
    }

    public void addRawFieldMapping(String text, String text2, String text3, Object context) throws IOException {
        String text4 = ZKMUtils.slashesToDots(text);
        ChangeLogClassKey changeLogClassKey = this.createFieldKey(text2, text3);
        this.rawFieldMappings.addValue(text4, changeLogClassKey, context);
    }

    @Override
    public boolean acceptsLineNumberChanges() {
        return true;
    }

    public void checkMethodReturnTypeConsistency(List list1) {
        if (this.rawMethodMappings != null) {
            boolean flag = true;
            int count = list1.size();

            for (int i = 0; i < count; i++) {
                String text = (String) list1.get(i);
                ListMultimap listMultimap = this.rawMethodMappings.getMultimap(text);
                if (listMultimap != null) {
                    EnumerationBackedList enumerationBackedList = new EnumerationBackedList(listMultimap.keys());
                    Collections.sort(enumerationBackedList);

                    for (int j = 0; j < enumerationBackedList.size(); j++) {
                        ChangeLogMemberKey changeLogMemberKey = (ChangeLogMemberKey) enumerationBackedList.get(j);
                        String name = changeLogMemberKey.getName();
                        String type2 = changeLogMemberKey.getType();
                        if (flag) {
                            flag = false;
                            this.methodsHaveReturnTypes = type2 != null;
                        } else if (this.methodsHaveReturnTypes != (type2 != null)) {
                            this.reportError(
                                    "Method \""
                                            + name
                                            + "("
                                            + changeLogMemberKey.getParameterTypes()
                                            + ")\" in class \""
                                            + text
                                            + "\" "
                                            + (this.methodsHaveReturnTypes ? "has no return type" : "has a return type")
                                            + " which is inconsistent with the previous method entries. All method entries must have return types or no method entries can have return types."
                            );
                        }
                    }
                }
            }
        }
    }

    @Override
    public void addLineNumberMappings(String text, Map map1) {
        if (this.lineNumberMappings == null) {
            this.lineNumberMappings = new NestedMultiMap(this.classCount);
        }

        ListMultimap listMultimap = new ListMultimap(map1.size(), 3);
        Iterator iterator = map1.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry entry = (Entry) iterator.next();
            listMultimap.addValue(entry.getValue(), entry.getKey());
        }

        this.lineNumberMappings.putMultimap(text, listMultimap);
    }

    public void renameRawFieldMapping(String text, String text2, String text3, String text4) throws IOException {
        String text5 = ZKMUtils.slashesToDots(text);
        ChangeLogClassKey changeLogClassKey = this.createFieldKey(text2, text3);
        List list1 = this.rawFieldMappings.getValues(text5, changeLogClassKey);
        if (list1.size() == 1) {
            String text6 = (String) list1.get(0);
            this.rawFieldMappings.removeInnerKey(text5, changeLogClassKey);
            this.createFieldKey(text4, text3);
            this.rawFieldMappings.addValue(text5, changeLogClassKey, text6);
        } else {
            String text7 = ConstantPoolEntry.descriptorToJavaType(text3);
            this.reportFatalError("Class '" + text5 + "' has multiple field mappings for field '" + text7 + " " + text2 + "'.");
        }
    }

    public String getAutoReflectionClass() {
        return this.autoReflectionClass;
    }

    @Override
    public void setAutoReflectionClass(Object context) {
        this.autoReflectionClass = (String) context;
    }

    public void reportError(String text) {
        this.errorsFound = true;
        this.scriptEnvironment.logSeriousError_v("Input change log '" + this.changeLogName + "': " + text + this.getSourceFileSuffix());
    }

    public boolean hasTraceBackEntries() {
        return this.traceBackEntries != null && this.traceBackEntries.size() > 0;
    }

    public void reportFatalError(String text) {
        this.errorsFound = true;
        this.scriptEnvironment.logFatalError("Input change log '" + this.changeLogName + "': " + text + this.getSourceFileSuffix());
    }

    public ObjectTriple getMethodParameterChangeClasses() {
        return this.methodParameterChangeClasses;
    }

    @Override
    public void setMethodParameterChangeClasses(Object list) {
        List list1 = (List) list;
        ObjectTriple objectTriple = new ObjectTriple(list1.get(0), list1.get(1), list1.get(2));
        if (this.canonicalClassTriples.containsKey(objectTriple)) {
            objectTriple = (ObjectTriple) this.canonicalClassTriples.get(objectTriple);
        }

        this.methodParameterChangeClasses = objectTriple;
    }

    public Set getFlowEntryFieldNames(String text) throws IOException {
        HashSet hashSet = ZKMUtils.createHashSet();
        String text2 = ZKMUtils.slashesToDots(text);
        int index = 0;
        int index2 = 0;

        for (List list1 = this.flowEntryList; index2 < list1.size(); list1 = this.flowEntryList) {
            ChangeLogMemberEntry changeLogMemberEntry = (ChangeLogMemberEntry) this.flowEntryList.get(index);
            if (changeLogMemberEntry.getClassName().equals(text2)) {
                hashSet.add(changeLogMemberEntry.getFieldName());
            }

            index2 = ++index;
        }

        return hashSet;
    }

    public String getOriginalClassName(String text) throws IOException {
        if (this.reverseClassMappings == null) {
            return null;
        }

        String text2 = (String) this.reverseClassMappings.get(ZKMUtils.slashesToDots(text));
        return text2 == null ? null : ZKMUtils.dotsToSlashes(text2);
    }

    public void markParsingComplete() {
        this.parsingComplete = true;
    }

    public boolean isParameterListUnchanged(Object context) {
        if (this.addedParametersByMethod == null) {
            return false;
        }

        AddedParameter[] addedParameters1 = (AddedParameter[]) this.addedParametersByMethod.get(context);
        return addedParameters1 == null ? false : addedParameters1.length == 0;
    }
}
