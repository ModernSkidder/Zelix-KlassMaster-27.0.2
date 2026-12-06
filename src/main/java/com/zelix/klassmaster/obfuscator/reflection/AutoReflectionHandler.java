package com.zelix.klassmaster.obfuscator.reflection;

import com.zelix.klassmaster.archive.InputFileLocation;
import com.zelix.klassmaster.archive.SourceArchive;
import com.zelix.klassmaster.changelog.ChangeLogMapping;
import com.zelix.klassmaster.classfile.*;
import com.zelix.klassmaster.classfile.constpool.ConstantPool;
import com.zelix.klassmaster.classfile.constpool.ConstantPoolEntry;
import com.zelix.klassmaster.classfile.constpool.ResolvedMethodRefConstant;
import com.zelix.klassmaster.classfile.constpool.ResolvedStringConstant;
import com.zelix.klassmaster.classfile.hierarchy.*;
import com.zelix.klassmaster.classfile.insn.ConstantRefInstruction;
import com.zelix.klassmaster.classfile.insn.Instruction;
import com.zelix.klassmaster.classfile.insn.LocalVariableList;
import com.zelix.klassmaster.classfile.insn.SimpleInstruction;
import com.zelix.klassmaster.config.HiddenOptionFlags;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.exceptions.ZKMProcessingException;
import com.zelix.klassmaster.obfuscator.parameters.MethodKeyInjector;
import com.zelix.klassmaster.obfuscator.references.LookupClassFactory;
import com.zelix.klassmaster.obfuscator.references.SyntheticClassFactory;
import com.zelix.klassmaster.obfuscator.rename.IndexedNameGenerator;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.util.*;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.io.UnsupportedEncodingException;
import java.math.BigInteger;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;
import java.util.Map.Entry;

public class AutoReflectionHandler implements SyntheticClassFactory {
    public static final String[] COMMON_FIELD_NAME_PREFIXES = new String[]{"is"};
    public static final String[] COMMON_METHOD_NAME_PREFIXES = new String[]{"get", "set", "is"};
    public static final MethodSignature[] HASHTABLE_LOOKUP_METHOD_SIGS = new MethodSignature[]{
            new MethodSignature("a(Ljava/util/Hashtable;)V"),
            new MethodSignature("b(Ljava/util/Hashtable;)V"),
            new MethodSignature("c(Ljava/util/Hashtable;)V"),
            new MethodSignature("d(Ljava/util/Hashtable;)V"),
            new MethodSignature("e(Ljava/util/Hashtable;)V"),
            new MethodSignature("f(Ljava/util/Hashtable;)V"),
            new MethodSignature("g(Ljava/util/Hashtable;)V"),
            new MethodSignature("h(Ljava/util/Hashtable;)V"),
            new MethodSignature("i(Ljava/util/Hashtable;)V"),
            new MethodSignature("j(Ljava/util/Hashtable;)V"),
            new MethodSignature("k(Ljava/util/Hashtable;)V")
    };
    public static final MethodSignature[] CONCURRENT_MAP_LOOKUP_METHOD_SIGS = new MethodSignature[]{
            new MethodSignature("a(Ljava/util/concurrent/ConcurrentHashMap;)V"),
            new MethodSignature("b(Ljava/util/concurrent/ConcurrentHashMap;)V"),
            new MethodSignature("c(Ljava/util/concurrent/ConcurrentHashMap;)V"),
            new MethodSignature("d(Ljava/util/concurrent/ConcurrentHashMap;)V"),
            new MethodSignature("e(Ljava/util/concurrent/ConcurrentHashMap;)V"),
            new MethodSignature("f(Ljava/util/concurrent/ConcurrentHashMap;)V"),
            new MethodSignature("g(Ljava/util/concurrent/ConcurrentHashMap;)V"),
            new MethodSignature("h(Ljava/util/concurrent/ConcurrentHashMap;)V"),
            new MethodSignature("i(Ljava/util/concurrent/ConcurrentHashMap;)V"),
            new MethodSignature("j(Ljava/util/concurrent/ConcurrentHashMap;)V"),
            new MethodSignature("k(Ljava/util/concurrent/ConcurrentHashMap;)V")
    };
    public static final int MIN_SAFE_GUESS_LENGTH;
    public static final int MIN_LOOKUP_ENTRY_COUNT;

    static {
        int value = 11;
        if (HiddenOptionFlags.AUTO_REFLECTION_MIN_HASH_LENGTH != null) {
            try {
                int index = Integer.parseInt(HiddenOptionFlags.AUTO_REFLECTION_MIN_HASH_LENGTH);
                if (index >= 8) {
                    value = index;
                }
            } catch (NumberFormatException numberFormatException1) {}
        }

        MIN_SAFE_GUESS_LENGTH = value;
        int bc = 100;
        if (HiddenOptionFlags.AUTO_REFLECTION_MAX_CANDIDATES != null) {
            try {
                bc = Integer.parseInt(HiddenOptionFlags.AUTO_REFLECTION_MAX_CANDIDATES);
            } catch (NumberFormatException numberFormatException) {}
        }

        MIN_LOOKUP_ENTRY_COUNT = bc;
    }

    public final ReflectionAccessMatcher accessMatcher;
    public final ClassMemberLookup classMemberLookup;
    public final String digestAlgorithm;
    public final boolean randomizeNames;
    public final List candidateNames;

    public AutoReflectionHandler(ReflectionAccessMatcher reflectionAccessMatcher, List list1,
            ClassMemberLookup classMemberLookup1, String text, boolean randomizeNames) {
        this.accessMatcher = reflectionAccessMatcher;
        this.classMemberLookup = classMemberLookup1;
        this.digestAlgorithm = text;
        this.randomizeNames = randomizeNames;
        this.candidateNames = list1;
        ZKMAssert.assertTrue(true, new String[]{"MAX_RADIX is too small : 36 < 36"});
    }

    public static String digestToBase36(String text, MessageDigest messageDigest1) throws UnsupportedEncodingException {
        messageDigest1.reset();
        messageDigest1.update(text.getBytes("UTF-8"));
        return new BigInteger(messageDigest1.digest()).toString(36);
    }

    public int populateLookupClass(Map map1, TwoKeyMap twoKeyMap, TwoKeyMap twoKeyMap1, Set set1,
            ProgramClass programClass1, String text, MethodKeyInjector methodKeyInjector,
            ClassMemberLookup classMemberLookup1, ClassResolver classResolver1,
            ScriptEnvironment scriptEnvironment1) throws ZKMException, IOException {
        boolean flag = programClass1.supportsJava5();
        ConstantPool constantPool1 = programClass1.getClassConstantPool();

        MessageDigest messageDigest1;
        try {
            messageDigest1 = MessageDigest.getInstance(text);
        } catch (NoSuchAlgorithmException noSuchAlgorithmException) {
            throw new ZKMProcessingException(noSuchAlgorithmException.getMessage(), noSuchAlgorithmException);
        }

        int value = map1.size() + twoKeyMap.getValueCount() + twoKeyMap1.getValueCount();
        ArrayList arrayList2 = new ArrayList(ZKMUtils.getPrimeCapacity(value));
        MethodSignature[] methodSignatures;
        if (flag) {
            methodSignatures = CONCURRENT_MAP_LOOKUP_METHOD_SIGS;
        } else {
            methodSignatures = HASHTABLE_LOOKUP_METHOD_SIGS;
        }

        ArrayList arrayList3 = new ArrayList(methodSignatures.length);

        for (MethodSignature methodSignature1 : methodSignatures) {
            MethodInfo methodInfo1 = programClass1.findMethodBySignature(methodSignature1);
            arrayList3.add(methodInfo1);
        }

        Random random1 = ZKMUtils.createRandom(31);
        int bd = -1;

        while (++bd <= ReflectionLookupTemplate.KEY_SEPARATOR_CHARS.length) {
            String text2 = String.valueOf(ReflectionLookupTemplate.KEY_SEPARATOR_CHARS[bd]);
            Map map2 = this.buildClassLookupEntries(text2, map1);
            Map map3 = this.buildFieldLookupEntries(text2, twoKeyMap);
            Map map4 = this.buildMethodLookupEntries(text2, twoKeyMap1);
            boolean flag2 = false;
            ArrayList arrayList1 = new ArrayList();
            HashSet hashSet = ZKMUtils.createHashSet();
            String className = programClass1.getClassName();
            String text3 = flag ? "(Ljava/util/concurrent/ConcurrentHashMap;Ljava/lang/String;)V" : "(Ljava/util/Hashtable;Ljava/lang/String;)V";
            ArrayList arrayList = arrayList1;
            String text4 = text3;
            ResolvedMethodRefConstant resolvedMethodRefConstant = constantPool1.getOrAddMethodRef(
                    className, "a", text4, arrayList, classMemberLookup1, classResolver1
            );
            HashSet hashSet1 = ZKMUtils.createHashSet(ZKMUtils.getPrimeCapacity(value));
            hashSet1.addAll(map2.entrySet());
            hashSet1.addAll(map3.entrySet());
            hashSet1.addAll(map4.entrySet());
            if (hashSet1.size() < MIN_LOOKUP_ENTRY_COUNT) {
                this.addDecoyLookupEntries(hashSet1, map1, set1, map2, map3, map4);
            }

            ArrayList arrayList4 = new ArrayList(hashSet1);
            ZKMUtils.shuffleList(arrayList4, random1);
            ArrayList arrayList5 = new ArrayList();

            label97:
            {
                try {
                    this.encodeLookupChunks(arrayList4, arrayList5, hashSet, messageDigest1);
                } catch (DigestCollisionException digestCollisionException) {
                    flag2 = true;
                    break label97;
                }

                this.addChunkLoadInstructions(arrayList2, arrayList5, resolvedMethodRefConstant, constantPool1, arrayList1);
                if (set1 != null) {
                    Iterator iterator = set1.iterator();

                    while (iterator.hasNext()) {
                        String text5 = (String) iterator.next();
                        if (!hashSet.add(digestToBase36(text5, messageDigest1))) {
                            flag2 = true;
                        }
                    }
                }
            }

            if (!flag2) {
                programClass1.replaceStringConstant(String.valueOf('~'), text2);
                int be = arrayList2.size();
                if (be <= arrayList3.size() * 5950 && (HiddenOptionFlags.REFERENCE_OBFUSCATION_METHOD_KEYS || arrayList1.size() <= 65000)) {
                    if (methodKeyInjector != null) {
                        ClassFileBase[] classFileBases = new ClassFileBase[]{programClass1};
                        InheritedMemberAnalyzer inheritedMemberAnalyzer = new InheritedMemberAnalyzer(classFileBases, classResolver1);
                        MethodInfo methodInfo2 = programClass1.findMethodBySignature(MethodSignature.STATIC_INITIALIZER);
                        methodKeyInjector.initializeForMethod(methodInfo2, 0);
                        ArrayList arrayList6 = new ArrayList();
                        arrayList6.addAll(methodKeyInjector.buildKeyInitInstructions(methodInfo2, arrayList1, inheritedMemberAnalyzer, 9));
                        methodInfo2.insertInstructionsAtStart(arrayList6, 0, "Auto Reflection Handling");
                    }

                    constantPool1.appendEntries(arrayList1);
                    ZKMUtils.shuffleList(arrayList2, random1);
                    int bf = 0;
                    int bg = 0;
                    Iterator iterator1 = arrayList3.iterator();

                    while (iterator1.hasNext()) {
                        MethodInfo methodInfo3 = (MethodInfo) iterator1.next();
                        arrayList4 = new ArrayList(17850);
                        LocalVariableList localVariableList1 = methodInfo3.getLocalVariableList();
                        arrayList4.add(Instruction.createObjectLoad(0, localVariableList1, 9));
                        int bc = be - bf;
                        int bh = Math.min(5950, bc);
                        int bi = bf + bh;

                        for (int i = bf; i < bi; i++) {
                            for (Instruction instruction1 : (Instruction[]) arrayList2.get(i)) {
                                arrayList4.add(instruction1);
                                bg++;
                            }
                        }

                        bf = bi;
                        arrayList4.add(SimpleInstruction.forOpcode(87));
                        methodInfo3.insertInstructionsAtStart(arrayList4, 7, "Auto Reflection Handling");
                    }

                    return value;
                }

                scriptEnvironment1.logSeriousError_v(
                        "Auto Reflection Handling : Too many class, method and/or field name lookup mappings. : "
                                + be
                                + " : "
                                + arrayList1.size()
                                + " : Consider using ZKM Script 'accessedByReflection' statement to specify only those classes, fields and methods which are actually accessed by Reflection and for which the Reflection access has not been resolved by "
                                + "Zelix KlassMaster"
                                + "."
                                + ""
                );
                return 0;
            }
        }

        throw new ZKMProcessingException(
                "Unable to automatically handle Reflection calls after " + ReflectionLookupTemplate.KEY_SEPARATOR_CHARS.length + " attempts."
        );
    }

    public void addAccessibleFieldMappings(boolean flag, boolean flag2, Object context, boolean flag3, String text,
            MemberScope memberScope, String text2, TwoKeyMap twoKeyMap, TwoKeyMap twoKeyMap1, Map map1,
            ScriptEnvironment scriptEnvironment1) throws IOException {
        Map map2 = twoKeyMap.getInnerMap(text2);
        ProgramClass programClass1 = ClassHierarchyNode.findProgramClass(text2);
        if (map2 != null) {
            Iterator iterator = map2.entrySet().iterator();

            while (iterator.hasNext()) {
                Entry entry = (Entry) iterator.next();
                FieldSignature fieldSignature = (FieldSignature) entry.getKey();
                FieldSignature fieldSignature1 = (FieldSignature) entry.getValue();
                if (!fieldSignature1.getName().equals(fieldSignature.getName()) && (text == null || fieldSignature.getName().equals(text))) {
                    FieldInfo fieldInfo = programClass1.findFieldBySignature(fieldSignature1);
                    switch (ReflectionKindSwitchMap.MEMBER_SCOPE_SWITCH[memberScope.ordinal()]) {
                        case 1:
                            if (fieldInfo.isStatic()) {
                                continue;
                            }
                            break;
                        case 2:
                            if (!fieldInfo.isStatic()) {
                                continue;
                            }
                    }

                    if (fieldInfo.isPublic()
                            || flag && fieldInfo.isProtected()
                            || flag2 && fieldInfo.isPackagePrivate() && programClass1.getPackagePath().equals(context)
                            || flag3 && fieldInfo.isStrictlyPrivate()) {
                        twoKeyMap1.putValue(text2, fieldSignature, fieldSignature1);
                        this.checkFieldMappingHashStrength(text2, fieldSignature, fieldSignature1, map1, scriptEnvironment1);
                    }
                }
            }
        }
    }

    public Map buildFieldLookupEntries(String text, TwoKeyMap twoKeyMap) {
        HashMap hashMap = ZKMUtils.createHashMap();
        Enumeration enumeration = twoKeyMap.keys();

        while (enumeration.hasMoreElements()) {
            String text2 = (String) enumeration.nextElement();
            Iterator iterator = twoKeyMap.getInnerMap(text2).entrySet().iterator();

            while (iterator.hasNext()) {
                Entry entry = (Entry) iterator.next();
                FieldSignature fieldSignature = (FieldSignature) entry.getKey();
                FieldSignature fieldSignature1 = (FieldSignature) entry.getValue();
                StringBuilder stringBuilder = new StringBuilder();
                stringBuilder.append(text2);
                stringBuilder.append(text);
                stringBuilder.append(fieldSignature.getName());
                hashMap.put(stringBuilder.toString(), fieldSignature1.getName());
            }
        }

        return hashMap;
    }

    public void addFieldMappingsForHierarchy(String text, String text2, TwoKeyMap twoKeyMap, TwoKeyMap twoKeyMap1,
            Map map1, ClassMemberLookup classMemberLookup1,
            ScriptEnvironment scriptEnvironment1) throws ZKMException, IOException {
        Map map2 = map1;
        TwoKeyMap twoKeyMap3 = twoKeyMap1;
        TwoKeyMap twoKeyMap2 = twoKeyMap;
        String text3 = text;
        MemberScope memberScope = MemberScope.BOTH;
        String text4 = text2;
        Boolean boolean1 = false;
        this.addFieldMappingsWithSupertypes(false, false, (String) null, boolean1, text4, memberScope, text3, twoKeyMap2, twoKeyMap3, map2, scriptEnvironment1);
        ClassMemberLookup classMemberLookup2 = classMemberLookup1;
        Map map3 = map1;
        TwoKeyMap twoKeyMap5 = twoKeyMap1;
        TwoKeyMap twoKeyMap4 = twoKeyMap;
        String text5 = text;
        MemberScope memberScope1 = MemberScope.BOTH;
        String text6 = text2;
        Boolean boolean2 = false;
        this.addFieldMappingsWithSubclasses(
                false, false, (String) null, boolean2, text6, memberScope1, text5, twoKeyMap4, twoKeyMap5, map3, classMemberLookup2, scriptEnvironment1
        );
    }

    public void checkClassMappingHashStrength(String text, String text2,
            ScriptEnvironment scriptEnvironment1) throws IOException {
        String text3 = ClassFileBase.stripPackage(text);
        String text4 = ClassFileBase.stripPackage(text2);
        String packagePath = ClassFileBase.getPackagePath(text);
        String packagePath2 = ClassFileBase.getPackagePath(text2);
        if (packagePath.equals(packagePath2)) {
            if (text3.length() < MIN_SAFE_GUESS_LENGTH) {
                scriptEnvironment1.logWarning(
                        "Auto Reflection Handling : AutoReflection hash is "
                                + (text3.length() < 8 ? "very " : "")
                                + "vulnerable to brute force attack : Class mapping '"
                                + ZKMUtils.slashesToDots(text)
                                + "'=>'"
                                + ZKMUtils.slashesToDots(text2)
                                + "'. Only "
                                + text3.length()
                                + " characters have to be guessed in class name. If class is not actually accessed via Reflection then use ZKM Script 'accessedByReflection' statement to specify only those classes, methods and fields that are accessed by Reflection. (A)"
                );
            }
        } else {
            StringTokenizer stringTokenizer = new StringTokenizer(packagePath, "/");
            StringTokenizer stringTokenizer1 = new StringTokenizer(packagePath2, "/");
            int count = 0;
            int index = 0;
            String text5 = "";
            int bc = stringTokenizer.countTokens();

            for (int i = 0; i < bc; i++) {
                String text6 = stringTokenizer.nextToken();
                if (stringTokenizer1.hasMoreTokens()) {
                    String text7 = stringTokenizer1.nextToken();
                    if (!text6.equals(text7)) {
                        text5 = text6;
                        if (text6.length() > count) {
                            count = text6.length();
                        }
                    }
                } else {
                    index += text5.length();
                    text5 = "";
                    index += text6.length() + (index > 0 ? 1 : 0);
                    if (text6.length() > count) {
                        count = text6.length();
                    }
                }
            }

            int be = Math.max(count, index);
            if (text3.equals(text4)) {
                if (be < MIN_SAFE_GUESS_LENGTH) {
                    scriptEnvironment1.logWarning(
                            "Auto Reflection Handling : AutoReflection hash is "
                                    + (be < 8 ? "very " : "")
                                    + "vulnerable to brute force attack : Class mapping '"
                                    + ZKMUtils.slashesToDots(text)
                                    + "'=>'"
                                    + ZKMUtils.slashesToDots(text2)
                                    + "'. As few as "
                                    + be
                                    + " characters would have to be guessed in package name. If class is not actually accessed via Reflection then use ZKM Script 'accessedByReflection' statement to specify only those classes, methods and fields that are accessed by Reflection. (B)"
                    );
                }
            } else {
                int bf = Math.max(be, text3.length() + index + (index > 0 ? 1 : 0));
                if (bf < MIN_SAFE_GUESS_LENGTH) {
                    scriptEnvironment1.logWarning(
                            "Auto Reflection Handling : AutoReflection hash is "
                                    + (bf < 8 ? "very " : "")
                                    + "vulnerable to brute force attack : Class mapping '"
                                    + ZKMUtils.slashesToDots(text)
                                    + "'=>'"
                                    + ZKMUtils.slashesToDots(text2)
                                    + "'. As few as "
                                    + bf
                                    + " characters have to be guessed in package or class name. If class is not actually accessed via Reflection then use ZKM Script 'accessedByReflection' statement to specify only those classes, methods and fields that are accessed by Reflection. (C)"
                    );
                }
            }
        }
    }

    public void addDecoyLookupEntries(Set set1, Map map1, Set set2, Map map2, Map map3, Map map4) {
        Random random1 = ZKMUtils.createRandom(32);
        int value = MIN_LOOKUP_ENTRY_COUNT - set1.size();
        HashMap hashMap = ZKMUtils.createHashMap(ZKMUtils.getPrimeCapacity(value));
        Collection collection1 = map1.values();
        HashSet hashSet = ZKMUtils.createHashSetFrom(set2);
        hashSet.removeAll(collection1);
        int count;
        if (map2.size() == 0) {
            count = 0;
        } else if (map4.size() == 0 && map3.size() == 0) {
            count = Math.min(value, hashSet.size());
        } else {
            count = Math.min(value / 2, hashSet.size());
        }

        HashSet hashSet1 = ZKMUtils.createHashSet();
        int bc = value - count;
        Iterator iterator = hashSet.iterator();

        for (int i = 0; i < count; i++) {
            String text = this.generateUniqueDecoyKey(random1, hashSet1);
            String text2 = (String) iterator.next();
            hashMap.put(text, text2);
        }

        IndexedNameGenerator indexedNameGenerator = new IndexedNameGenerator();

        for (int i = 0; i < bc; i++) {
            String text3 = this.generateUniqueDecoyKey(random1, hashSet1);
            hashMap.put(text3, indexedNameGenerator.getNonKeywordName(random1.nextInt(200)));
        }

        set1.addAll(hashMap.entrySet());
    }

    public String encryptMappedName(String text, String text2,
            MessageDigest messageDigest1) throws UnsupportedEncodingException {
        messageDigest1.reset();
        byte[] bytes = (text + messageDigest1.getAlgorithm()).getBytes("UTF-8");
        messageDigest1.update(bytes);
        byte[] values = messageDigest1.digest();
        char[] bc = text2.toCharArray();
        StringBuffer stringBuffer = new StringBuffer(bc.length);

        for (int i = 0; i < bc.length; i++) {
            char be = bc[i];
            byte bf;
            if (i < values.length - 1) {
                bf = values[i];
            } else {
                bf = values[i % values.length];
            }

            stringBuffer.append((char) (be ^ (char) bf));
        }

        return stringBuffer.toString();
    }

    public void warnNoMatchingMembers(ReflectionCallSite reflectionCallSite, boolean flag, boolean flag2,
            MemberCategory memberCategory, ScriptEnvironment scriptEnvironment1) {
        String text;
        if (flag && flag2) {
            text = "net affect of 'accessedByReflection' and 'accessedByReflectionExclude' statements specifies";
        } else if (flag) {
            text = "'accessedByReflection' statement specifies";
        } else {
            text = "'accessedByReflectionExclude' statement leaves";
        }

        scriptEnvironment1.logWarning(
                "AutoReflection : A "
                        + memberCategory.toString().toLowerCase()
                        + " is accessed by reflection in '"
                        + reflectionCallSite.getClassName()
                        + "' but "
                        + text
                        + " no corresponding "
                        + memberCategory.toString().toLowerCase()
                        + " as accessed by Reflection."
        );
    }

    public void checkFieldMappingHashStrength(String text, FieldSignature fieldSignature,
            FieldSignature fieldSignature1, Map map1, ScriptEnvironment scriptEnvironment1) throws IOException {
        String name2 = fieldSignature.getName();
        int count = name2.length();
        String text2 = null;

        for (String text3 : COMMON_FIELD_NAME_PREFIXES) {
            if (name2.startsWith(text3)) {
                text2 = text3;
                break;
            }
        }

        if (text2 != null) {
            int index = count - text2.length();
            if (index < MIN_SAFE_GUESS_LENGTH) {
                String text4 = (String) ZKMUtils.mapOrSelf(text, map1);
                scriptEnvironment1.logWarning(
                        "Auto Reflection Handling : AutoReflection hash is "
                                + (count < 8 ? "very " : "")
                                + "vulnerable to brute force attack : Field mapping '"
                                + fieldSignature.formatDeclaration(map1)
                                + "'=>'"
                                + fieldSignature1.formatDeclaration(map1)
                                + "' in class '"
                                + ZKMUtils.slashesToDots(text4)
                                + "'. Given that the prefix '"
                                + text2
                                + "' is common, only "
                                + index
                                + " characters have to be guessed in field name. If field is not actually accessed via Reflection then use ZKM Script 'accessedByReflection' statement to specify only those classes, methods and fields that are accessed by Reflection. (A)"
                );
            }
        } else if (count < MIN_SAFE_GUESS_LENGTH) {
            String text5 = (String) ZKMUtils.mapOrSelf(text, map1);
            scriptEnvironment1.logWarning(
                    "Auto Reflection Handling : AutoReflection hash is "
                            + (count < 8 ? "very " : "")
                            + "vulnerable to brute force attack : Field mapping '"
                            + fieldSignature.formatDeclaration(map1)
                            + "'=>'"
                            + fieldSignature1.formatDeclaration(map1)
                            + "' in class '"
                            + ZKMUtils.slashesToDots(text5)
                            + "'. Only "
                            + count
                            + " characters have to be guessed in field name. If field is not actually accessed via Reflection then use ZKM Script 'accessedByReflection' statement to specify only those classes, methods and fields that are accessed by Reflection. (B)"
            );
        }
    }

    public void checkMethodMappingHashStrength(String text, MethodSignature methodSignature1,
            MethodSignature methodSignature2, Map map1, ScriptEnvironment scriptEnvironment1) throws IOException {
        String name2 = methodSignature1.getName();
        int count = name2.length();
        String text2 = null;

        for (String text3 : COMMON_METHOD_NAME_PREFIXES) {
            if (name2.startsWith(text3)) {
                text2 = text3;
                break;
            }
        }

        if (text2 != null) {
            int index = count - text2.length();
            if (index < MIN_SAFE_GUESS_LENGTH) {
                String text4 = (String) ZKMUtils.mapOrSelf(text, map1);
                scriptEnvironment1.logWarning(
                        "Auto Reflection Handling : AutoReflection hash is "
                                + (index < 8 ? "very " : "")
                                + "vulnerable to brute force attack : Method mapping '"
                                + methodSignature1.getNameWithParameters(map1)
                                + "'=>'"
                                + methodSignature2.getNameWithParameters(map1)
                                + "' in class '"
                                + ZKMUtils.slashesToDots(text4)
                                + "'. Given that the prefix '"
                                + text2
                                + "' is common, only "
                                + index
                                + " characters have to be guessed in method name. If method is not actually accessed via Reflection then use ZKM Script 'accessedByReflection' statement to specify only those classes, methods and fields that are accessed by Reflection. (A)"
                );
            }
        } else if (count < MIN_SAFE_GUESS_LENGTH) {
            String text5 = (String) ZKMUtils.mapOrSelf(text, map1);
            scriptEnvironment1.logWarning(
                    "Auto Reflection Handling : AutoReflection hash is "
                            + (count < 8 ? "very " : "")
                            + "vulnerable to brute force attack : Method mapping '"
                            + methodSignature1.getNameWithParameters(map1)
                            + "'=>'"
                            + methodSignature2.getNameWithParameters(map1)
                            + "' in class '"
                            + ZKMUtils.slashesToDots(text5)
                            + "'. Only "
                            + count
                            + " characters have to be guessed in method name. If method is not actually accessed via Reflection then use ZKM Script 'accessedByReflection' statement to specify only those classes, methods and fields that are accessed by Reflection. (B)"
            );
        }
    }

    public void printIncludedMappings(EnumerableMap enumerableMap, Map map1, TwoKeyMap twoKeyMap, TwoKeyMap twoKeyMap1,
            PrintWriter printWriter) throws IOException {
        Iterator iterator = map1.keySet().iterator();

        while (iterator.hasNext()) {
            String text = (String) iterator.next();
            printWriter.println("\tIncluded AutoReflection mapping for class '" + ZKMUtils.slashesToDots(text) + "'");
        }

        iterator = twoKeyMap.keySet().iterator();

        while (iterator.hasNext()) {
            String text2 = (String) iterator.next();
            String text3 = (String) ZKMUtils.mapOrSelf(text2, enumerableMap);
            Map map2 = twoKeyMap.getInnerMap(text2);
            Iterator iterator1 = map2.entrySet().iterator();

            while (iterator1.hasNext()) {
                Entry entry = (Entry) iterator1.next();
                printWriter.println(
                        "\tIncluded AutoReflection mapping for field '"
                                + MethodSignature.descriptorToJavaType(((FieldSignature) entry.getKey()).getDescriptor(), enumerableMap)
                                + " "
                                + ((FieldSignature) entry.getKey()).getName()
                                + "' in class '"
                                + ZKMUtils.slashesToDots(text3)
                                + "'"
                );
            }
        }

        iterator = twoKeyMap1.keySet().iterator();

        while (iterator.hasNext()) {
            String text4 = (String) iterator.next();
            String text5 = (String) ZKMUtils.mapOrSelf(text4, enumerableMap);
            Map map3 = twoKeyMap1.getInnerMap(text4);
            Iterator iterator2 = map3.entrySet().iterator();

            while (iterator2.hasNext()) {
                Entry entry1 = (Entry) iterator2.next();
                printWriter.println(
                        "\tIncluded AutoReflection mapping for method '"
                                + ((MethodSignature) entry1.getKey()).getName()
                                + MethodSignature.formatParameterTypes(((MethodSignature) entry1.getKey()).getDescriptor(), enumerableMap)
                                + "' in class '"
                                + ZKMUtils.slashesToDots(text5)
                                + "'"
                );
            }
        }
    }

    public void processReflectionCallSites(ListMultimap listMultimap, EnumerableMap enumerableMap,
            EnumerableMap enumerableMap1, ReadOnlyMultiMap readOnlyMultiMap, ReadOnlyMultiMap readOnlyMultiMap1,
            Map map1, TwoKeyMap twoKeyMap, TwoKeyMap twoKeyMap1, boolean flag, boolean flag2,
            ClassMemberLookup classMemberLookup1, ScriptEnvironment scriptEnvironment1) throws ZKMException, IOException {
        HashMap hashMap1 = ZKMUtils.createHashMap(ZKMUtils.getPrimeCapacity(enumerableMap.size()));
        HashMap hashMap2 = ZKMUtils.createHashMap(ZKMUtils.getPrimeCapacity(enumerableMap1.size()));
        TwoKeyMap twoKeyMap4 = new TwoKeyMap(ZKMUtils.getPrimeCapacity(readOnlyMultiMap.getKeyCount()), false);
        TwoKeyMap twoKeyMap5 = new TwoKeyMap(ZKMUtils.getPrimeCapacity(readOnlyMultiMap1.getKeyCount()), false);
        this.collectAccessedMappings(enumerableMap, readOnlyMultiMap, readOnlyMultiMap1, hashMap1, hashMap2, twoKeyMap4, twoKeyMap5);
        boolean flag3 = false;
        boolean flag4 = false;
        boolean flag5 = false;
        boolean flag6 = false;
        boolean flag7 = false;
        boolean flag8 = false;
        boolean flag9 = false;
        boolean flag10 = false;
        Iterator iterator = listMultimap.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry entry = (Entry) iterator.next();
            ((MethodInfo) entry.getKey()).getOwnerProgramClass().getClassName();
            Iterator iterator1 = ((List) entry.getValue()).iterator();

            while (iterator1.hasNext()) {
                ReflectionCallSite reflectionCallSite = (ReflectionCallSite) iterator1.next();
                ReflectionTargetScope reflectionTargetScope = reflectionCallSite.getApiMethod().getTargetScope();
                String memberName = reflectionCallSite.getMemberName();
                switch (ReflectionKindSwitchMap.TARGET_SCOPE_SWITCH[reflectionTargetScope.ordinal()]) {
                    case 1:
                        if (flag3) {
                            break;
                        }

                        flag3 = true;
                        if (hashMap1.size() == 0) {
                            this.warnNoMatchingMembers(reflectionCallSite, flag, flag2, MemberCategory.CLASS, scriptEnvironment1);
                        } else {
                            Iterator iterator3 = hashMap1.entrySet().iterator();

                            while (iterator3.hasNext()) {
                                Entry entry2 = (Entry) iterator3.next();
                                String text = (String) entry2.getKey();
                                String text2 = (String) entry2.getValue();
                                if (!text.equals(text2)) {
                                    map1.put(text, text2);
                                    this.checkClassMappingHashStrength(text, text2, scriptEnvironment1);
                                }
                            }
                        }
                        break;
                    case 2:
                        if (flag7 || flag5 || flag6) {
                            break;
                        }

                        if (twoKeyMap5.getKeyCount() == 0) {
                            this.warnNoMatchingMembers(reflectionCallSite, flag, flag2, MemberCategory.METHOD, scriptEnvironment1);
                        } else {
                            if (reflectionCallSite.hasResolvedTargetClasses()) {
                                List list4 = reflectionCallSite.getTargetClassNames();
                                Iterator iterator7 = list4.iterator();

                                while (iterator7.hasNext()) {
                                    String text3 = (String) iterator7.next();
                                    String text4 = (String) ZKMUtils.mapOrSelf(text3, enumerableMap);
                                    ScriptEnvironment scriptEnvironment3 = scriptEnvironment1;
                                    ClassMemberLookup classMemberLookup2 = classMemberLookup1;
                                    HashMap hashMap3 = hashMap2;
                                    TwoKeyMap twoKeyMap6 = twoKeyMap1;
                                    TwoKeyMap twoKeyMap7 = twoKeyMap5;
                                    String text5 = memberName;
                                    String text6 = text4;
                                    this.addMethodMappingsForHierarchy(text6, text5, twoKeyMap7, twoKeyMap6, hashMap3, classMemberLookup2, scriptEnvironment3);
                                }
                                break;
                            }

                            this.addAllMethodMappings(twoKeyMap5, twoKeyMap1, true, memberName, MemberScope.BOTH, hashMap2, scriptEnvironment1);
                            flag7 = memberName == null;
                        }
                        break;
                    case 3:
                        if (flag10 || flag8 || flag9) {
                            break;
                        }

                        if (twoKeyMap4.getKeyCount() == 0) {
                            this.warnNoMatchingMembers(reflectionCallSite, flag, flag2, MemberCategory.FIELD, scriptEnvironment1);
                        } else {
                            if (reflectionCallSite.hasResolvedTargetClasses()) {
                                List list3 = reflectionCallSite.getTargetClassNames();
                                Iterator iterator6 = list3.iterator();

                                while (iterator6.hasNext()) {
                                    String text7 = (String) iterator6.next();
                                    String text8 = (String) ZKMUtils.mapOrSelf(text7, enumerableMap);
                                    this.addFieldMappingsForHierarchy(text8, memberName, twoKeyMap4, twoKeyMap, hashMap2, classMemberLookup1, scriptEnvironment1);
                                }
                                break;
                            }

                            this.addAllFieldMappings(twoKeyMap4, twoKeyMap, true, memberName, MemberScope.BOTH, hashMap2, scriptEnvironment1);
                            flag10 = memberName == null;
                        }
                        break;
                    case 4:
                        if (flag5 || flag6) {
                            break;
                        }

                        if (twoKeyMap5.getKeyCount() == 0) {
                            this.warnNoMatchingMembers(reflectionCallSite, flag, flag2, MemberCategory.METHOD, scriptEnvironment1);
                        } else {
                            if (reflectionCallSite.hasResolvedTargetClasses()) {
                                List list2 = reflectionCallSite.getTargetClassNames();
                                Iterator iterator5 = list2.iterator();

                                while (iterator5.hasNext()) {
                                    String text9 = (String) iterator5.next();
                                    String text10 = (String) ZKMUtils.mapOrSelf(text9, enumerableMap);
                                    this.addMethodMappingsWithSubclasses(
                                            true,
                                            true,
                                            ClassFileBase.getPackagePath(text10),
                                            true,
                                            memberName,
                                            MemberScope.BOTH,
                                            text10,
                                            twoKeyMap5,
                                            twoKeyMap1,
                                            hashMap2,
                                            classMemberLookup1,
                                            scriptEnvironment1
                                    );
                                }
                                break;
                            }

                            this.addAllMethodMappings(twoKeyMap5, twoKeyMap1, false, memberName, MemberScope.BOTH, hashMap2, scriptEnvironment1);
                            flag5 = memberName == null;
                            flag6 = memberName == null;
                            flag7 = memberName == null;
                        }
                        break;
                    case 5:
                    case 6:
                        if (flag8 || flag9) {
                            break;
                        }

                        if (twoKeyMap4.getKeyCount() == 0) {
                            this.warnNoMatchingMembers(reflectionCallSite, flag, flag2, MemberCategory.FIELD, scriptEnvironment1);
                        } else {
                            if (reflectionCallSite.hasResolvedTargetClasses()) {
                                List list1 = reflectionCallSite.getTargetClassNames();
                                Iterator iterator4 = list1.iterator();

                                while (iterator4.hasNext()) {
                                    String text11 = (String) iterator4.next();
                                    String text12 = (String) ZKMUtils.mapOrSelf(text11, enumerableMap);
                                    this.addFieldMappingsWithSubclasses(
                                            true,
                                            true,
                                            ClassFileBase.getPackagePath(text12),
                                            true,
                                            memberName,
                                            MemberScope.BOTH,
                                            text12,
                                            twoKeyMap4,
                                            twoKeyMap,
                                            hashMap2,
                                            classMemberLookup1,
                                            scriptEnvironment1
                                    );
                                }
                                break;
                            }

                            this.addAllFieldMappings(twoKeyMap4, twoKeyMap, false, memberName, MemberScope.BOTH, hashMap2, scriptEnvironment1);
                            flag8 = memberName == null;
                            flag9 = memberName == null;
                            flag10 = memberName == null;
                        }
                        break;
                    case 7:
                    case 8:
                        MemberScope memberScope2;
                        if (reflectionTargetScope == ReflectionTargetScope.ALL_VIRTUAL_METHODS_ACCESSIBLE_FROM_CLASS) {
                            memberScope2 = MemberScope.INSTANCE;
                        } else {
                            memberScope2 = MemberScope.STATIC;
                        }

                        if ((memberScope2 != MemberScope.INSTANCE || flag5) && (memberScope2 != MemberScope.STATIC || flag6)) {
                            break;
                        }

                        if (twoKeyMap5.getKeyCount() == 0) {
                            this.warnNoMatchingMembers(reflectionCallSite, flag, flag2, MemberCategory.METHOD, scriptEnvironment1);
                        } else if (reflectionCallSite.hasResolvedTargetClasses()) {
                            List list6 = reflectionCallSite.getTargetClassNames();
                            Iterator iterator9 = list6.iterator();

                            while (iterator9.hasNext()) {
                                String text13 = (String) iterator9.next();
                                String text14 = (String) ZKMUtils.mapOrSelf(text13, enumerableMap);
                                String packagePath = ClassFileBase.getPackagePath(text14);
                                ScriptEnvironment scriptEnvironment2 = scriptEnvironment1;
                                HashMap hashMap = hashMap2;
                                TwoKeyMap twoKeyMap2 = twoKeyMap1;
                                TwoKeyMap twoKeyMap3 = twoKeyMap5;
                                String text15 = text14;
                                MemberScope memberScope = memberScope2;
                                String text16 = memberName;
                                this.addMethodMappingsWithSupertypes(
                                        true, true, packagePath, true, text16, memberScope, text15, twoKeyMap3, twoKeyMap2, hashMap, scriptEnvironment2
                                );
                                this.addMethodMappingsWithSubclasses(
                                        true,
                                        true,
                                        ClassFileBase.getPackagePath(text14),
                                        true,
                                        memberName,
                                        memberScope2,
                                        text14,
                                        twoKeyMap5,
                                        twoKeyMap1,
                                        hashMap2,
                                        classMemberLookup1,
                                        scriptEnvironment1
                                );
                            }
                        } else {
                            this.addAllMethodMappings(twoKeyMap5, twoKeyMap1, false, memberName, memberScope2, hashMap2, scriptEnvironment1);
                            if (memberScope2 == MemberScope.INSTANCE) {
                                flag5 = memberName == null;
                            } else {
                                flag6 = memberName == null;
                            }
                        }
                        break;
                    case 9:
                    case 10:
                        MemberScope memberScope1;
                        if (reflectionTargetScope == ReflectionTargetScope.ALL_INSTANCE_FIELDS_ACCESSIBLE_FROM_CLASS) {
                            memberScope1 = MemberScope.INSTANCE;
                        } else {
                            memberScope1 = MemberScope.STATIC;
                        }

                        if (flag10 || (memberScope1 != MemberScope.INSTANCE || flag8) && (memberScope1 != MemberScope.STATIC || flag9)) {
                            break;
                        }

                        if (twoKeyMap4.getKeyCount() == 0) {
                            this.warnNoMatchingMembers(reflectionCallSite, flag, flag2, MemberCategory.FIELD, scriptEnvironment1);
                        } else if (reflectionCallSite.hasResolvedTargetClasses()) {
                            List list5 = reflectionCallSite.getTargetClassNames();
                            Iterator iterator8 = list5.iterator();

                            while (iterator8.hasNext()) {
                                String text17 = (String) iterator8.next();
                                String text18 = (String) ZKMUtils.mapOrSelf(text17, enumerableMap);
                                this.addFieldMappingsWithSupertypes(
                                        true,
                                        true,
                                        ClassFileBase.getPackagePath(text18),
                                        true,
                                        memberName,
                                        memberScope1,
                                        text18,
                                        twoKeyMap4,
                                        twoKeyMap,
                                        hashMap2,
                                        scriptEnvironment1
                                );
                                this.addFieldMappingsWithSubclasses(
                                        true,
                                        true,
                                        ClassFileBase.getPackagePath(text18),
                                        true,
                                        memberName,
                                        memberScope1,
                                        text18,
                                        twoKeyMap4,
                                        twoKeyMap,
                                        hashMap2,
                                        classMemberLookup1,
                                        scriptEnvironment1
                                );
                            }
                        } else {
                            this.addAllFieldMappings(twoKeyMap4, twoKeyMap, true, memberName, memberScope1, hashMap2, scriptEnvironment1);
                            if (memberScope1 == MemberScope.INSTANCE) {
                                flag8 = memberName == null;
                            } else {
                                flag9 = memberName == null;
                            }
                        }
                        break;
                    case 11:
                        if (!flag3 && !flag4) {
                            flag4 = true;
                            if (hashMap1.size() == 0) {
                                this.warnNoMatchingMembers(reflectionCallSite, flag, flag2, MemberCategory.CLASS, scriptEnvironment1);
                            } else {
                                Iterator iterator2 = hashMap1.entrySet().iterator();

                                while (iterator2.hasNext()) {
                                    Entry entry1 = (Entry) iterator2.next();
                                    String text19 = (String) entry1.getKey();
                                    String text20 = (String) entry1.getValue();
                                    if (!text19.equals(text20) && classMemberLookup1.isSubclass(text20, "java/util/ListResourceBundle")) {
                                        map1.put(text19, text20);
                                        this.checkClassMappingHashStrength(text19, text20, scriptEnvironment1);
                                    }
                                }
                            }
                        }
                    case 12:
                }
            }
        }
    }

    public Map buildClassLookupEntries(String text, Map map1) {
        HashMap hashMap = ZKMUtils.createHashMap();
        Iterator iterator = map1.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry entry = (Entry) iterator.next();
            StringBuilder stringBuilder = new StringBuilder();
            stringBuilder.append((String) entry.getKey());
            stringBuilder.append(text);
            hashMap.put(stringBuilder.toString(), entry.getValue());
        }

        return hashMap;
    }

    public void addChunkLoadInstructions(List list1, List list2, ResolvedMethodRefConstant resolvedMethodRefConstant,
            ConstantPool constantPool1, List list3) {
        Iterator iterator = list2.iterator();

        while (iterator.hasNext()) {
            String text = (String) iterator.next();
            Instruction[] instructions1 = this.createChunkLoadInstructions(text, resolvedMethodRefConstant, constantPool1, list3);
            list1.add(instructions1);
        }
    }

    public void encodeLookupChunks(List list1, List list2, Set set1,
            MessageDigest messageDigest1) throws DigestCollisionException, UnsupportedEncodingException {
        int count = list1.size();
        int index = 0;
        int bc = 0;
        StringBuilder stringBuilder = new StringBuilder();

        for (Iterator iterator = list1.iterator(); iterator.hasNext(); index++) {
            Entry entry = (Entry) iterator.next();
            StringBuilder stringBuilder1 = new StringBuilder();
            String text = (String) entry.getKey();
            String text2 = (String) entry.getValue();
            String text3 = digestToBase36(text, messageDigest1);
            if (!set1.add(text3)) {
                throw new DigestCollisionException();
            }

            String text4 = this.encryptMappedName(text, text2, messageDigest1);
            stringBuilder1.append((char) text4.length());
            stringBuilder1.append(text4);
            stringBuilder1.append((char) text3.length());
            stringBuilder1.append(text3);
            int bd = ZKMUtils.getModifiedUtf8Length(stringBuilder1.toString());
            if (bd > 16384) {
                ZKMAssert.assertTrue(false, new String[]{text4.length() + " : " + bd, text4.substring(0, 100)});
            }

            if (bc + bd > 16384 || list2.size() == 0 && count > 3 && index == count - 2) {
                list2.add(stringBuilder.toString());
                bc = 0;
                stringBuilder.setLength(0);
            }

            bc += bd;
            stringBuilder.append(stringBuilder1);
        }

        if (bc > 0) {
            list2.add(stringBuilder.toString());
        }
    }

    public Instruction[] createChunkLoadInstructions(String text, ResolvedMethodRefConstant resolvedMethodRefConstant,
            ConstantPool constantPool1, List list1) {
        ResolvedStringConstant resolvedStringConstant = constantPool1.addStringConstant(text, list1);
        return new Instruction[]{
                SimpleInstruction.forOpcode(89), new ConstantRefInstruction(19, resolvedStringConstant), new ConstantRefInstruction(184, resolvedMethodRefConstant)
        };
    }

    public void addMethodMappingsWithSubclasses(boolean flag, boolean flag2, String text, boolean flag3, String text2,
            MemberScope memberScope, String text3, TwoKeyMap twoKeyMap, TwoKeyMap twoKeyMap1, Map map1,
            ClassMemberLookup classMemberLookup1, ScriptEnvironment scriptEnvironment1) throws ZKMException, IOException {
        this.addAccessibleMethodMappings(flag, flag2, text, flag3, text2, memberScope, text3, twoKeyMap, twoKeyMap1, map1, scriptEnvironment1);
        Iterator iterator = map1.keySet().iterator();

        while (iterator.hasNext()) {
            String text4 = (String) iterator.next();
            if (classMemberLookup1.isSubclass(text4, text3)) {
                this.addAccessibleMethodMappings(
                        flag, flag2, ClassFileBase.getPackagePath(text4), flag3, text2, memberScope, text4, twoKeyMap, twoKeyMap1, map1, scriptEnvironment1
                );
            }
        }
    }

    public void addAllFieldMappings(TwoKeyMap twoKeyMap, TwoKeyMap twoKeyMap1, boolean flag, String text,
            MemberScope memberScope, Map map1, ScriptEnvironment scriptEnvironment1) throws IOException {
        Enumeration enumeration = twoKeyMap.keys();

        while (enumeration.hasMoreElements()) {
            String text2 = (String) enumeration.nextElement();
            ProgramClass programClass1 = ClassHierarchyNode.findProgramClass(text2);
            Map map2 = twoKeyMap.getInnerMap(text2);
            if (map2 != null) {
                Iterator iterator = map2.entrySet().iterator();

                while (iterator.hasNext()) {
                    Entry entry = (Entry) iterator.next();
                    FieldSignature fieldSignature = (FieldSignature) entry.getKey();
                    FieldSignature fieldSignature1 = (FieldSignature) entry.getValue();
                    FieldInfo fieldInfo = programClass1.findFieldBySignature(fieldSignature1);
                    if (!fieldSignature1.getName().equals(fieldSignature.getName())
                            && (text == null || fieldSignature.getName().equals(text))
                            && (!flag || fieldInfo.isPublic())
                            && (
                            memberScope == MemberScope.BOTH
                                    || memberScope == MemberScope.INSTANCE && !fieldInfo.isStatic()
                                    || memberScope == MemberScope.STATIC && fieldInfo.isStatic()
                    )) {
                        twoKeyMap1.putValue(text2, fieldSignature, fieldSignature1);
                        this.checkFieldMappingHashStrength(text2, fieldSignature, fieldSignature1, map1, scriptEnvironment1);
                    }
                }
            }
        }
    }

    public Set createAutoReflectionClasses(Set set1, ObservableHolder observableHolder, Map map1, Map map2,
            ChangeLogMapping changeLogMapping1, String text, SetMultiMap setMultiMap, SetMultiMap setMultiMap1,
            ReadOnlyMultiMapView readOnlyMultiMapView, EnumerableMap enumerableMap, EnumerableMap enumerableMap1,
            EnumerableMap enumerableMap2, String text2, boolean flag, ClasspathClassLoader classpathClassLoader1,
            ScriptEnvironment scriptEnvironment1) throws ZKMException, IOException {
        Set set2 = set1;
        HashSet hashSet = ZKMUtils.createHashSet();
        HashSet hashSet1 = ZKMUtils.createHashSet();
        HashSet hashSet2 = ZKMUtils.createHashSet();
        set2 = LookupClassFactory.partitionClassesByModule(set2, hashSet1, hashSet2, hashSet);
        int count = hashSet2.size();
        HashSet hashSet3 = ZKMUtils.createHashSet();
        Object context = null;
        HashSet hashSet4 = ZKMUtils.createHashSet();
        if (changeLogMapping1 != null) {
            String autoReflectionClass = changeLogMapping1.getAutoReflectionClass();
            if (autoReflectionClass != null) {
                String value = LookupClassFactory.validateChangeLogLookupName(
                        "AutoReflectionClass:", autoReflectionClass, "autoReflectionPackage", text, "Auto Reflection Handling", hashSet, changeLogMapping1, enumerableMap2
                );
                if (value != null) {
                    observableHolder.setValue(value);
                    hashSet3.add(value);
                    hashSet4.add(ZKMUtils.dotsToSlashes(value));
                    Iterator iterator = hashSet1.iterator();

                    while (iterator.hasNext()) {
                        ProgramClass programClass1 = (ProgramClass) iterator.next();
                        map2.put(programClass1, value);
                    }
                }
            }

            Iterator iterator2 = readOnlyMultiMapView.keySet().iterator();

            while (iterator2.hasNext()) {
                SourceArchive sourceArchive1 = (SourceArchive) iterator2.next();
                String moduleName = sourceArchive1.getModuleName();
                String moduleAutoReflectionClass = changeLogMapping1.getModuleAutoReflectionClass(moduleName);
                if (moduleAutoReflectionClass != null) {
                    String text3 = LookupClassFactory.validateChangeLogLookupName(
                            "AutoReflectionClass:",
                            moduleAutoReflectionClass,
                            "autoReflectionPackage",
                            text,
                            "Auto Reflection Handling",
                            setMultiMap1.getValues(sourceArchive1),
                            changeLogMapping1,
                            enumerableMap2
                    );
                    if (text3 != null) {
                        map1.put(sourceArchive1, text3);
                        hashSet3.add(text3);
                        hashSet4.add(ZKMUtils.dotsToSlashes(text3));
                        Iterator iterator1 = readOnlyMultiMapView.getValues(sourceArchive1).iterator();

                        while (iterator1.hasNext()) {
                            ProgramClass programClass2 = (ProgramClass) iterator1.next();
                            map2.put(programClass2, text3);
                        }
                    }
                }
            }

            if ((count == 0 || !observableHolder.isValueNull()) && readOnlyMultiMapView.getKeyCount() == map1.size()) {
                LookupClassFactory.assignClassesToLookupNames(observableHolder, map1, hashSet2, map2, readOnlyMultiMapView);
                return hashSet3;
            }

            if (count > 0) {
                String referenceObfuscationClass = changeLogMapping1.getReferenceObfuscationClass();
                if (referenceObfuscationClass != null) {
                    hashSet4.add(ZKMUtils.dotsToSlashes(referenceObfuscationClass));
                }
            }

            iterator2 = readOnlyMultiMapView.keySet().iterator();

            while (iterator2.hasNext()) {
                SourceArchive sourceArchive2 = (SourceArchive) iterator2.next();
                String moduleName2 = sourceArchive2.getModuleName();
                String moduleReferenceObfuscationClass = changeLogMapping1.getModuleReferenceObfuscationClass(moduleName2);
                if (moduleReferenceObfuscationClass != null) {
                    hashSet4.add(ZKMUtils.dotsToSlashes(moduleReferenceObfuscationClass));
                }
            }
        }

        ClasspathClassLoader classpathClassLoader2 = classpathClassLoader1;
        List list1 = this.candidateNames;
        Boolean boolean2 = this.randomizeNames;
        Boolean boolean1 = flag;
        String text4 = text2;
        HashSet hashSet7 = hashSet4;
        EnumerableMap enumerableMap5 = enumerableMap2;
        EnumerableMap enumerableMap4 = enumerableMap1;
        EnumerableMap enumerableMap3 = enumerableMap;
        SetMultiMap setMultiMap3 = setMultiMap1;
        SetMultiMap setMultiMap2 = setMultiMap;
        ReadOnlyMultiMapView readOnlyMultiMapView1 = readOnlyMultiMapView;
        HashSet hashSet6 = hashSet2;
        HashSet hashSet5 = hashSet1;
        String text5 = text;
        Map map4 = map2;
        Map map3 = map1;
        ObservableHolder observableHolder1 = observableHolder;
        return LookupClassFactory.assignLookupClassNames(
                set2,
                (String) context,
                observableHolder1,
                map3,
                map4,
                "autoReflectionPackage",
                text5,
                hashSet5,
                hashSet6,
                readOnlyMultiMapView1,
                setMultiMap2,
                setMultiMap3,
                enumerableMap3,
                enumerableMap4,
                enumerableMap5,
                hashSet7,
                text4,
                boolean1,
                boolean2,
                list1,
                classpathClassLoader2,
                scriptEnvironment1
        );
    }

    public void addAccessibleMethodMappings(boolean flag, boolean flag2, Object context, boolean flag3, String text,
            MemberScope memberScope, String text2, TwoKeyMap twoKeyMap, TwoKeyMap twoKeyMap1, Map map1,
            ScriptEnvironment scriptEnvironment1) throws IOException {
        Map map2 = twoKeyMap.getInnerMap(text2);
        ProgramClass programClass1 = ClassHierarchyNode.findProgramClass(text2);
        if (map2 != null) {
            Iterator iterator = map2.entrySet().iterator();

            while (iterator.hasNext()) {
                Entry entry = (Entry) iterator.next();
                MethodSignature methodSignature1 = (MethodSignature) entry.getKey();
                MethodSignature methodSignature2 = (MethodSignature) entry.getValue();
                if (!methodSignature2.getName().equals(methodSignature1.getName()) && (text == null || methodSignature1.getName().equals(text))) {
                    MethodInfo methodInfo1 = programClass1.findMethodBySignature(methodSignature2);
                    switch (ReflectionKindSwitchMap.MEMBER_SCOPE_SWITCH[memberScope.ordinal()]) {
                        case 1:
                            if (methodInfo1.isStatic()) {
                                continue;
                            }
                            break;
                        case 2:
                            if (!methodInfo1.isStatic()) {
                                continue;
                            }
                    }

                    if (methodInfo1.isPublic()
                            || flag && methodInfo1.isProtected()
                            || flag2 && methodInfo1.isPackagePrivate() && programClass1.getPackagePath().equals(context)
                            || flag3 && methodInfo1.isStrictlyPrivate()) {
                        twoKeyMap1.putValue(text2, methodSignature1, methodSignature2);
                        this.checkMethodMappingHashStrength(text2, methodSignature1, methodSignature2, map1, scriptEnvironment1);
                    }
                }
            }
        }
    }

    @Override
    public ProgramClass createSyntheticClass(String text, int value, int index, int bc,
            Object context) throws ZKMException {
        int bd = value;
        if (HiddenOptionFlags.AUTO_REFLECTION_OVERRIDE_INDEX != null && HiddenOptionFlags.AUTO_REFLECTION_OVERRIDE_LENGTH != null) {
            try {
                bd = Integer.parseInt(HiddenOptionFlags.AUTO_REFLECTION_OVERRIDE_INDEX);
            } catch (NumberFormatException numberFormatException1) {}
        }

        int be;
        label54:
        {
            be = bc;
            String text2 = HiddenOptionFlags.AUTO_REFLECTION_OVERRIDE_INDEX;
            if (index >= 0) {
                if (HiddenOptionFlags.AUTO_REFLECTION_OVERRIDE_INDEX == null) {
                    break label54;
                }

                text2 = HiddenOptionFlags.AUTO_REFLECTION_OVERRIDE_LENGTH;
            }

            if (text2 != null) {
                try {
                    be = Integer.parseInt(HiddenOptionFlags.AUTO_REFLECTION_OVERRIDE_LENGTH);
                } catch (NumberFormatException numberFormatException) {}
            }
        }

        try {
            byte[] bf;
            label47:
            {
                byte[] bg;
                if (bd >= 49) {
                    bf = ReflectionLookupTemplate.JAVA5_LOOKUP_CLASS_BYTES;
                    if (index > 0) {
                        break label47;
                    }

                    bg = ReflectionLookupTemplate.LEGACY_LOOKUP_CLASS_BYTES;
                } else {
                    bg = ReflectionLookupTemplate.LEGACY_LOOKUP_CLASS_BYTES;
                }

                bf = bg;
            }

            ClassFileInputStream classFileInputStream = ClassFileInputStream.fromBytes(bf, false);
            InputFileLocation inputFileLocation = InputFileLocation.createNamedPlaceholder("AutoReflection." + text);
            ObservableHolder observableHolder = new ObservableHolder();
            ListenerRegistry listenerRegistry1 = new ListenerRegistry();
            PrintWriter printWriter = new PrintWriter(new StringWriter());
            new PrintWriter(new StringWriter());
            ThreeKeyMultiMap threeKeyMultiMap = new ThreeKeyMultiMap();
            ProgramClass programClass1 = new ProgramClass(
                    classFileInputStream, inputFileLocation, observableHolder, listenerRegistry1, printWriter, threeKeyMultiMap, 9
            );
            Object[] objects = new Object[]{null, 109121987136612L};
            objects[0] = 9;
            programClass1.setMethodsCreationKind((Integer) objects[0]);
            ProgramClass programClass2;
            byte bi;
            String text3;
            if (!this.digestAlgorithm.equals("SHA-512")) {
                programClass1.replaceStringConstant("SHA-512", this.digestAlgorithm);
                programClass2 = programClass1;
                text3 = text;
                bi = 13;
            } else {
                programClass2 = programClass1;
                text3 = text;
                bi = 13;
            }

            HashMap hashMap = ZKMUtils.createHashMap(bi);
            String text4 = text3;
            programClass2.renameClass(text4, hashMap);
            programClass1.setMajorVersion(bd);
            Object[] objects1 = new Object[]{null, 118477269378260L};
            objects1[0] = be;
            programClass1.setMinorVersion((Integer) objects1[0]);
            return programClass1;
        } catch (IOException iOException) {
            throw new AutoReflectionException("AutoReflection (A) : " + iOException.getMessage(), iOException);
        } catch (ZKMProcessingException zkmProcessingException) {
            throw new AutoReflectionException("AutoReflection (B) : " + zkmProcessingException.getMessage(), zkmProcessingException);
        }
    }

    public void addAllMethodMappings(TwoKeyMap twoKeyMap, TwoKeyMap twoKeyMap1, boolean flag, String text,
            MemberScope memberScope, Map map1, ScriptEnvironment scriptEnvironment1) throws IOException {
        Enumeration enumeration = twoKeyMap.keys();

        while (enumeration.hasMoreElements()) {
            String text2 = (String) enumeration.nextElement();
            ProgramClass programClass1 = ClassHierarchyNode.findProgramClass(text2);
            Map map2 = twoKeyMap.getInnerMap(text2);
            if (map2 != null) {
                Iterator iterator = map2.entrySet().iterator();

                while (iterator.hasNext()) {
                    Entry entry = (Entry) iterator.next();
                    MethodSignature methodSignature1 = (MethodSignature) entry.getKey();
                    MethodSignature methodSignature2 = (MethodSignature) entry.getValue();
                    MethodInfo methodInfo1 = programClass1.findMethodBySignature(methodSignature2);
                    if (!methodSignature2.getName().equals(methodSignature1.getName())
                            && (!flag || methodInfo1.isPublic())
                            && (text == null || methodSignature1.getName().equals(text))
                            && (
                            memberScope == MemberScope.BOTH
                                    || memberScope == MemberScope.INSTANCE && !methodInfo1.isStatic()
                                    || memberScope == MemberScope.STATIC && methodInfo1.isStatic()
                    )) {
                        twoKeyMap1.putValue(text2, methodSignature1, methodSignature2);
                        this.checkMethodMappingHashStrength(text2, methodSignature1, methodSignature2, map1, scriptEnvironment1);
                    }
                }
            }
        }
    }

    public Map buildMethodLookupEntries(String text, TwoKeyMap twoKeyMap) {
        HashMap hashMap = ZKMUtils.createHashMap();
        Enumeration enumeration = twoKeyMap.keys();

        while (enumeration.hasMoreElements()) {
            String text2 = (String) enumeration.nextElement();
            Iterator iterator = twoKeyMap.getInnerMap(text2).entrySet().iterator();

            while (iterator.hasNext()) {
                Entry entry = (Entry) iterator.next();
                MethodSignature methodSignature1 = (MethodSignature) entry.getKey();
                MethodSignature methodSignature2 = (MethodSignature) entry.getValue();
                StringBuilder stringBuilder = new StringBuilder();
                stringBuilder.append(text2);
                stringBuilder.append(text);
                stringBuilder.append(methodSignature1.getName());
                stringBuilder.append(text);
                Iterator iterator1 = ConstantPoolEntry.getParameterTypes(methodSignature2.getDescriptor()).iterator();

                while (iterator1.hasNext()) {
                    String text3 = (String) iterator1.next();
                    if (text3.startsWith("L") && text3.endsWith(";")) {
                        text3 = text3.substring(1, text3.length() - 1);
                    }

                    stringBuilder.append(text3);
                    stringBuilder.append(text);
                }

                hashMap.put(stringBuilder.toString(), methodSignature2.getName());
            }
        }

        return hashMap;
    }

    public void addFieldMappingsWithSubclasses(boolean flag, boolean flag2, String text, boolean flag3, String text2,
            MemberScope memberScope, String text3, TwoKeyMap twoKeyMap, TwoKeyMap twoKeyMap1, Map map1,
            ClassMemberLookup classMemberLookup1, ScriptEnvironment scriptEnvironment1) throws ZKMException, IOException {
        this.addAccessibleFieldMappings(flag, flag2, text, flag3, text2, memberScope, text3, twoKeyMap, twoKeyMap1, map1, scriptEnvironment1);
        Iterator iterator = map1.keySet().iterator();

        while (iterator.hasNext()) {
            String text4 = (String) iterator.next();
            if (classMemberLookup1.isSubclass(text4, text3)) {
                this.addAccessibleFieldMappings(
                        flag, flag2, ClassFileBase.getPackagePath(text4), flag3, text2, memberScope, text4, twoKeyMap, twoKeyMap1, map1, scriptEnvironment1
                );
            }
        }
    }

    public void addMethodMappingsWithSupertypes(boolean flag, boolean flag2, String text, boolean flag3, String text2,
            MemberScope memberScope, String text3, TwoKeyMap twoKeyMap, TwoKeyMap twoKeyMap1, Map map1,
            ScriptEnvironment scriptEnvironment1) throws IOException {
        this.addAccessibleMethodMappings(flag, flag2, text, flag3, text2, memberScope, text3, twoKeyMap, twoKeyMap1, map1, scriptEnvironment1);
        ProgramClass programClass1 = ClassHierarchyNode.findProgramClass(text3);
        if (programClass1 != null) {
            String superclassName = programClass1.getSuperclassName();
            ProgramClass programClass2 = ClassHierarchyNode.findProgramClass(superclassName);
            if (programClass2 != null && programClass2.isProgramClass()) {
                this.addMethodMappingsWithSupertypes(flag, flag2, text, false, text2, memberScope, superclassName, twoKeyMap, twoKeyMap1, map1, scriptEnvironment1);
            }

            for (String text4 : programClass1.getInterfaceNames()) {
                ProgramClass programClass3 = ClassHierarchyNode.findProgramClass(text4);
                if (programClass3 != null && programClass3.isProgramClass()) {
                    this.addMethodMappingsWithSupertypes(flag, flag2, text, false, text2, memberScope, text4, twoKeyMap, twoKeyMap1, map1, scriptEnvironment1);
                }
            }
        }
    }

    public void addFieldMappingsWithSupertypes(boolean flag, boolean flag2, String text, boolean flag3, String text2,
            MemberScope memberScope, String text3, TwoKeyMap twoKeyMap, TwoKeyMap twoKeyMap1, Map map1,
            ScriptEnvironment scriptEnvironment1) throws IOException {
        this.addAccessibleFieldMappings(flag, flag2, text, flag3, text2, memberScope, text3, twoKeyMap, twoKeyMap1, map1, scriptEnvironment1);
        ProgramClass programClass1 = ClassHierarchyNode.findProgramClass(text3);
        if (programClass1 != null) {
            String superclassName = programClass1.getSuperclassName();
            ProgramClass programClass2 = ClassHierarchyNode.findProgramClass(superclassName);
            if (programClass2 != null && programClass2.isProgramClass()) {
                this.addFieldMappingsWithSupertypes(flag, flag2, text, false, text2, memberScope, superclassName, twoKeyMap, twoKeyMap1, map1, scriptEnvironment1);
            }

            for (String text4 : programClass1.getInterfaceNames()) {
                ProgramClass programClass3 = ClassHierarchyNode.findProgramClass(text4);
                if (programClass3 != null && programClass3.isProgramClass()) {
                    this.addFieldMappingsWithSupertypes(flag, flag2, text, false, text2, memberScope, text4, twoKeyMap, twoKeyMap1, map1, scriptEnvironment1);
                }
            }
        }
    }

    public void addMethodMappingsForHierarchy(String text, String text2, TwoKeyMap twoKeyMap, TwoKeyMap twoKeyMap1,
            Map map1, ClassMemberLookup classMemberLookup1,
            ScriptEnvironment scriptEnvironment1) throws ZKMException, IOException {
        Map map2 = map1;
        TwoKeyMap twoKeyMap3 = twoKeyMap1;
        TwoKeyMap twoKeyMap2 = twoKeyMap;
        String text3 = text;
        MemberScope memberScope = MemberScope.BOTH;
        String text4 = text2;
        Boolean boolean1 = false;
        this.addMethodMappingsWithSupertypes(
                false, false, (String) null, boolean1, text4, memberScope, text3, twoKeyMap2, twoKeyMap3, map2, scriptEnvironment1
        );
        ClassMemberLookup classMemberLookup2 = classMemberLookup1;
        Map map3 = map1;
        TwoKeyMap twoKeyMap5 = twoKeyMap1;
        TwoKeyMap twoKeyMap4 = twoKeyMap;
        String text5 = text;
        MemberScope memberScope1 = MemberScope.BOTH;
        String text6 = text2;
        Boolean boolean2 = false;
        this.addMethodMappingsWithSubclasses(
                false, false, (String) null, boolean2, text6, memberScope1, text5, twoKeyMap4, twoKeyMap5, map3, classMemberLookup2, scriptEnvironment1
        );
    }

    public void collectAccessedMappings(EnumerableMap enumerableMap, ReadOnlyMultiMap readOnlyMultiMap,
            ReadOnlyMultiMap readOnlyMultiMap1, Map map1, Map map2, TwoKeyMap twoKeyMap, TwoKeyMap twoKeyMap1) {
        Iterator iterator = enumerableMap.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry entry = (Entry) iterator.next();
            String text = (String) entry.getKey();
            String text2 = (String) entry.getValue();
            if (this.accessMatcher == null || this.accessMatcher.isClassNameExcluded(text2)) {
                map1.put(text, text2);
                map2.put(text2, text);
            }
        }

        Enumeration enumeration = readOnlyMultiMap.keys();

        while (enumeration.hasMoreElements()) {
            ClassFileBase classFileBase = (ClassFileBase) enumeration.nextElement();
            String className = classFileBase.getClassName();
            EnumerableMap enumerableMap1 = readOnlyMultiMap.getInnerMap(classFileBase);
            Iterator iterator1 = enumerableMap1.entrySet().iterator();

            while (iterator1.hasNext()) {
                Entry entry1 = (Entry) iterator1.next();
                FieldSignature fieldSignature = (FieldSignature) entry1.getKey();
                FieldSignature fieldSignature1 = (FieldSignature) entry1.getValue();
                FieldInfo fieldInfo = this.classMemberLookup.findField(ZKMUtils.dotsToSlashes(className), fieldSignature1.getName(), fieldSignature1.getDescriptor());
                Object[] objects = new Object[]{className, fieldSignature, fieldSignature1};
                ZKMAssert.assertNotNullArgs(fieldInfo, objects);
                if (this.accessMatcher == null || this.accessMatcher.isFieldExcluded(fieldInfo)) {
                    twoKeyMap.putValue(className, fieldSignature, fieldSignature1);
                }
            }
        }

        Enumeration enumeration1 = readOnlyMultiMap1.keys();

        while (enumeration1.hasMoreElements()) {
            ClassFileBase classFileBase1 = (ClassFileBase) enumeration1.nextElement();
            String className2 = classFileBase1.getClassName();
            if (classFileBase1.isProgramClass()) {
                EnumerableMap enumerableMap2 = readOnlyMultiMap1.getInnerMap(classFileBase1);
                Iterator iterator2 = enumerableMap2.entrySet().iterator();

                while (iterator2.hasNext()) {
                    Entry entry2 = (Entry) iterator2.next();
                    MethodSignature methodSignature1 = (MethodSignature) entry2.getKey();
                    MethodSignature methodSignature2 = (MethodSignature) entry2.getValue();
                    MethodInfo methodInfo1 = this.classMemberLookup.findDeclaredMethod((ProgramClass) classFileBase1, methodSignature2);
                    Object[] objects1 = new Object[]{classFileBase1, className2, methodSignature1, methodSignature2};
                    ZKMAssert.assertNotNullArgs(methodInfo1, objects1);
                    if (this.accessMatcher == null || this.accessMatcher.isMethodExcluded(methodInfo1)) {
                        twoKeyMap1.putValue(className2, methodSignature1, methodSignature2);
                    }
                }
            }
        }
    }

    public String generateUniqueDecoyKey(Random random1, Set set1) {
        char[] bc = ReflectionLookupTemplate.DECOY_KEY_PAD_CHARS;

        while (true) {
            char character = bc[random1.nextInt(ReflectionLookupTemplate.DECOY_KEY_PAD_CHARS.length)];
            String text = Long.toString(random1.nextLong(), 36);
            byte bd;
            byte be;
            if (random1.nextBoolean()) {
                bd = 82;
                be = 17;
            } else {
                bd = 76;
                be = 17;
            }

            String text2 = ZKMStringUtils.pad(text, bd, Math.max(be, text.length() + 1), character);
            char[] chars = text2.toCharArray();
            ZKMUtils.shuffleChars(chars);
            text2 = new String(chars);
            if (set1.add(text2)) {
                return text2;
            }

            bc = ReflectionLookupTemplate.DECOY_KEY_PAD_CHARS;
        }
    }
}
