package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.archive.InputFileLocation;
import com.zelix.klassmaster.archive.ZKMFileUtils;
import com.zelix.klassmaster.classfile.*;
import com.zelix.klassmaster.classfile.constpool.ConstantPoolEntry;
import com.zelix.klassmaster.classfile.hierarchy.ClassHierarchyNode;
import com.zelix.klassmaster.classfile.hierarchy.ClassHierarchyQuery;
import com.zelix.klassmaster.classfile.insn.MethodBytecode;
import com.zelix.klassmaster.config.GroupingsSpec;
import com.zelix.klassmaster.config.HiddenOptionFlags;
import com.zelix.klassmaster.exceptions.ClassFileLoadException;
import com.zelix.klassmaster.exceptions.ZKMClassNotFoundException;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.obfuscator.constants.IntegerEncryptionExclusions;
import com.zelix.klassmaster.obfuscator.constants.LongEncryptionExclusionHandler;
import com.zelix.klassmaster.obfuscator.exceptions.ExceptionObfuscationExclusions;
import com.zelix.klassmaster.obfuscator.exclude.*;
import com.zelix.klassmaster.obfuscator.flow.FlowObfuscationExclusions;
import com.zelix.klassmaster.obfuscator.parameters.MethodParameterExclusions;
import com.zelix.klassmaster.obfuscator.references.ReferenceObfuscationExclusions;
import com.zelix.klassmaster.obfuscator.reflection.ReflectionAccessMatcher;
import com.zelix.klassmaster.obfuscator.string.StringEncryptionExclusionSpec;
import com.zelix.klassmaster.obfuscator.trim.RemoveMethodCallsHandler;
import com.zelix.klassmaster.obfuscator.trim.TrimProcessor;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.ScriptStatementInfo;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;
import com.zelix.klassmaster.util.*;

import java.io.IOException;
import java.util.*;

public class ASTRenameFilterParameter extends ZKMScriptSimpleNode
        implements MemberSpecifierHandler, MemberSpecCollector, Comparable {
    public static final char CARET_TAG = "^".charAt(0);
    public boolean standaloneAnnotation;
    public ASTComplexFieldSpecifier fieldSpecifier;
    public ScriptStatementInfo statementInfo;
    public ASTComplexAnnotationSpecifier memberAnnotation;
    public int specificityScore;
    public ASTContainingClause containingClause;
    public String linkClassSuffix;
    public String archivePathPattern;
    public String referencingAnnotationComponent;
    public String linkMethodSignature;
    public String accessModifier;
    public ASTComplexMethodSpecifier methodSpecifier;
    public ClassNamePattern classNamePattern;
    public String fieldType;
    public ASTContainedInClause containedInClause;
    public int specifierKind;
    public AccessFlagsSpec classAccessFlags;
    public String referencingAnnotation;
    public ASTComplexAnnotationSpecifier extendsAnnotation;
    public String extendsClassName;
    public ScriptEnvironment scriptEnvironment;
    public AccessFlagsSpec memberAccessFlags;
    public boolean plusSignatureClasses;
    public PackagePatternSpec packagePattern;
    public ASTComplexAnnotationSpecifier[] parameterAnnotations;
    public MethodArgsPattern argsPattern;
    public String linkClassPrefix;
    public String parameterText;
    public ASTComplexAnnotationSpecifier classAnnotation;
    public ASTComplexModuleSpecifier moduleSpecifier;
    public String linkClassName;
    public String linkMethodPrefix;
    public Map classModifiers = ZKMUtils.createHashMap(19);
    public Map memberModifiers = ZKMUtils.createHashMap(19);
    public ArrayList linkPackageNames = new ArrayList();
    public List implementsAnnotations = new ArrayList();
    public List implementsNames = new ArrayList();
    public List throwsTypes = new ArrayList();
    public boolean enabled = true;

    public ASTRenameFilterParameter() {
        super(86);
    }

    public static boolean matchesParameterAnnotations(AbstractMethodInfo abstractMethodInfo,
            ASTComplexAnnotationSpecifier[] complexAnnotationSpecifiers, MethodArgsPattern methodArgsPattern1,
            ClassHierarchyQuery classHierarchyQuery) {
        if (complexAnnotationSpecifiers != null) {
            boolean flag = false;
            int parameterCount;
            if (HiddenOptionFlags.MATCH_ORIGINAL_NAMES && classHierarchyQuery.hasOriginalNameCaches()) {
                String originalDescriptor = abstractMethodInfo.getOriginalDescriptor();
                parameterCount = ConstantPoolEntry.getParameterTypes(originalDescriptor).size();
                flag = true;
            } else {
                parameterCount = abstractMethodInfo.getParameterCount();
            }

            if (methodArgsPattern1.isAnyArgs()) {
                if (complexAnnotationSpecifiers[0] == null) {
                    return true;
                }

                HashSet hashSet1 = ZKMUtils.createHashSet(23);

                for (int i = 0; i < parameterCount; i++) {
                    Enumeration enumeration1;
                    if (flag) {
                        enumeration1 = abstractMethodInfo.enumerateParameterAnnotationTypes(i);
                    } else {
                        enumeration1 = abstractMethodInfo.enumerateDeclaredParameterAnnotationTypes(i);
                    }

                    while (enumeration1.hasMoreElements()) {
                        String text = (String) enumeration1.nextElement();
                        if (flag) {
                            hashSet1.add(classHierarchyQuery.getOriginalClassName(text));
                        } else {
                            hashSet1.add(text);
                        }
                    }
                }

                return complexAnnotationSpecifiers[0].matchesAnyAnnotation(hashSet1);
            }

            if (complexAnnotationSpecifiers.length == parameterCount) {
                for (int i = 0; i < complexAnnotationSpecifiers.length; i++) {
                    if (complexAnnotationSpecifiers[i] != null) {
                        HashSet hashSet = ZKMUtils.createHashSet(13);
                        Enumeration enumeration;
                        if (flag) {
                            enumeration = abstractMethodInfo.enumerateParameterAnnotationTypes(i);
                        } else {
                            enumeration = abstractMethodInfo.enumerateDeclaredParameterAnnotationTypes(i);
                        }

                        while (enumeration.hasMoreElements()) {
                            String text2 = (String) enumeration.nextElement();
                            if (flag) {
                                hashSet.add(classHierarchyQuery.getOriginalClassName(text2));
                            } else {
                                hashSet.add(text2);
                            }
                        }

                        if (!complexAnnotationSpecifiers[i].matchesAnyAnnotation(hashSet)) {
                            return false;
                        }
                    }
                }
            }
        }

        return true;
    }

    public static boolean containsWildcard(String text) {
        return text.indexOf("*") != -1;
    }

    public static String toDottedName(String text) {
        return text.replace('/', '.');
    }

    public static String formatArgsWithAnnotations(MethodArgsPattern methodArgsPattern1,
            ASTComplexAnnotationSpecifier[] complexAnnotationSpecifiers) {
        java.lang.String text = null;
        int flowControlKey = ZKMScriptSimpleNode.getFlowControlKey();
        ZKMAssert.formatArray(complexAnnotationSpecifiers);
        int value = flowControlKey;
        StringBuilder stringBuilder = new StringBuilder();
        List list1 = ConstantPoolEntry.getParameterTypes(methodArgsPattern1.argsText);
        int count = list1.size();
        int bc = 0;

        while (true) {
            if (bc < count) {
                text = (String) list1.get(bc);
                if (value == 0) {
                    break;
                }

                label39:
                {
                    String text2 = text;
                    if (value != 0) {
                        if (complexAnnotationSpecifiers != null && complexAnnotationSpecifiers[bc] != null) {
                            stringBuilder.append(complexAnnotationSpecifiers[bc].getSpecText());
                            stringBuilder.append(' ');
                        }

                        stringBuilder.append(toJavaTypeName(text2));
                        if (value == 0) {
                            break label39;
                        }
                    }

                    if (bc < list1.size() - 1) {
                        stringBuilder.append(", ");
                    }

                    bc++;
                }

                if (value != 0) {
                    continue;
                }
            }

            text = stringBuilder.toString();
            break;
        }

        return text;
    }

    public static AccessFlagsSpec buildMemberAccessFlags(Map map1, int value) {
        AccessFlagsSpec accessFlagsSpec1 = null;
        Iterator iterator = map1.keySet().iterator();

        while (iterator.hasNext()) {
            if (accessFlagsSpec1 == null) {
                byte value2;
                if (value == 3) {
                    value2 = 2;
                } else if (value == 4) {
                    value2 = 3;
                } else {
                    value2 = 0;
                }

                accessFlagsSpec1 = new AccessFlagsSpec(value2);
            }

            boolean flag = false;
            String text = (String) iterator.next();
            if (text.startsWith("!")) {
                text = text.substring(1);
                flag = true;
            }

            if (flag) {
                if (text.equals("public")) {
                    accessFlagsSpec1.forbidPublic();
                } else if (text.equals("protected")) {
                    accessFlagsSpec1.forbidProtected();
                } else if (text.equals("private")) {
                    accessFlagsSpec1.forbidPrivate();
                } else if (text.equals("package")) {
                    accessFlagsSpec1.forbidPackage();
                } else if (text.equals("native")) {
                    accessFlagsSpec1.forbidNative();
                } else if (text.equals("static")) {
                    accessFlagsSpec1.forbidStatic();
                } else if (text.equals("final")) {
                    accessFlagsSpec1.forbidFinal();
                } else if (text.equals("synchronized")) {
                    accessFlagsSpec1.forbidSynchronized();
                } else if (text.equals("volatile")) {
                    accessFlagsSpec1.forbidBridge();
                } else if (text.equals("transient")) {
                    accessFlagsSpec1.forbidTransient();
                } else if (text.equals("abstract")) {
                    accessFlagsSpec1.forbidAbstract();
                } else if (text.equals("synthetic")) {
                    accessFlagsSpec1.forbidSynthetic();
                } else if (text.equals("enum")) {
                    accessFlagsSpec1.forbidEnum();
                } else if (text.equals("bridge")) {
                    accessFlagsSpec1.forbidVolatile();
                }
            } else if (text.equals("public")) {
                accessFlagsSpec1.requirePublic();
            } else if (text.equals("protected")) {
                accessFlagsSpec1.requireProtected();
            } else if (text.equals("private")) {
                accessFlagsSpec1.requirePrivate();
            } else if (text.equals("package")) {
                accessFlagsSpec1.requirePackage();
            } else if (text.equals("native")) {
                accessFlagsSpec1.requireNative();
            } else if (text.equals("static")) {
                accessFlagsSpec1.requireStatic();
            } else if (text.equals("final")) {
                accessFlagsSpec1.requireFinal();
            } else if (text.equals("synchronized")) {
                accessFlagsSpec1.requireSynchronized();
            } else if (text.equals("volatile")) {
                accessFlagsSpec1.requireVolatile();
            } else if (text.equals("transient")) {
                accessFlagsSpec1.requireTransient();
            } else if (text.equals("abstract")) {
                accessFlagsSpec1.requireAbstract();
            } else if (text.equals("synthetic")) {
                accessFlagsSpec1.requireSynthetic();
            } else if (text.equals("enum")) {
                accessFlagsSpec1.requireEnum();
            } else if (text.equals("bridge")) {
                accessFlagsSpec1.requireBridge();
            }
        }

        return accessFlagsSpec1;
    }

    public static boolean matchesAnnotations(Enumeration enumeration,
            ASTComplexAnnotationSpecifier complexAnnotationSpecifier, ClassHierarchyQuery classHierarchyQuery) {
        if (complexAnnotationSpecifier == null) {
            return true;
        }

        HashSet hashSet = ZKMUtils.createHashSet(13);

        while (enumeration.hasMoreElements()) {
            String text = (String) enumeration.nextElement();
            if (HiddenOptionFlags.MATCH_ORIGINAL_NAMES && classHierarchyQuery.hasOriginalNameCaches()) {
                hashSet.add(classHierarchyQuery.getOriginalClassName(text));
            } else {
                hashSet.add(text);
            }
        }

        return complexAnnotationSpecifier.matchesAnyAnnotation(hashSet);
    }

    public static String formatMethodSpec(ASTComplexAnnotationSpecifier complexAnnotationSpecifier,
            AccessFlagsSpec accessFlagsSpec1, DescribableSpec describableSpec, MethodArgsPattern methodArgsPattern1,
            ASTComplexAnnotationSpecifier[] complexAnnotationSpecifiers, List list1) {
        Boolean boolean1 = false;
        List list2 = list1;
        ASTComplexAnnotationSpecifier[] complexAnnotationSpecifiers1 = complexAnnotationSpecifiers;
        MethodArgsPattern methodArgsPattern2 = methodArgsPattern1;
        DescribableSpec describableSpec1 = describableSpec;
        Object context = null;
        Object describableSpec2 = null;
        return formatMemberSpec(
                complexAnnotationSpecifier,
                accessFlagsSpec1,
                (String) null,
                (DescribableSpec) describableSpec2,
                (String) context,
                describableSpec1,
                methodArgsPattern2,
                complexAnnotationSpecifiers1,
                list2,
                boolean1
        );
    }

    public static String formatMemberSpec(ASTComplexAnnotationSpecifier complexAnnotationSpecifier,
            AccessFlagsSpec accessFlagsSpec1, String text, DescribableSpec describableSpec, String text2,
            DescribableSpec describableSpec1, MethodArgsPattern methodArgsPattern1,
            ASTComplexAnnotationSpecifier[] complexAnnotationSpecifiers, List list1, boolean flag) {
        com.zelix.klassmaster.obfuscator.exclude.AccessFlagsSpec accessFlagsSpec2 = null;
        int flowPredicate = ZKMScriptSimpleNode.getFlowPredicate();
        StringBuilder stringBuilder = new StringBuilder();
        int value = flowPredicate;
        if (complexAnnotationSpecifier != null) {
            stringBuilder.append(complexAnnotationSpecifier.getSpecText());
        }

        if (accessFlagsSpec1 != null) {
            label153:
            {
                flowPredicate = stringBuilder.length();
                label145:
                if (value == 0) {
                    if (flowPredicate > 0) {
                        flowPredicate = stringBuilder.charAt(stringBuilder.length() - 1);
                        if (value != 0) {
                            break label145;
                        }

                        if (flowPredicate != 32) {
                            stringBuilder.append(' ');
                        }
                    }

                    accessFlagsSpec2 = accessFlagsSpec1;
                    if (value != 0) {
                        break label153;
                    }

                    flowPredicate = ((accessFlagsSpec1.isPackageRequired()) ? 1 : 0);
                }

                if (flowPredicate != 0) {
                    stringBuilder.append("package ");
                }

                accessFlagsSpec2 = accessFlagsSpec1;
            }

            if (accessFlagsSpec2.isPackageForbidden()) {
                stringBuilder.append("!package ");
            }

            stringBuilder.append(accessFlagsSpec1.toSpecString());
        }

        label135:
        if (text != null && value == 0) {
            if (stringBuilder.length() > 0) {
                if (value != 0) {
                    break label135;
                }

                if (stringBuilder.charAt(stringBuilder.length() - 1) != ' ') {
                    stringBuilder.append(' ');
                }
            }

            stringBuilder.append(toJavaTypeName(text));
        }

        label125:
        if (describableSpec != null && value == 0) {
            if (stringBuilder.length() > 0) {
                if (value != 0) {
                    break label125;
                }

                if (stringBuilder.charAt(stringBuilder.length() - 1) != ' ') {
                    stringBuilder.append(' ');
                }
            }

            stringBuilder.append(describableSpec.getSpecText());
        }

        if (text2 != null || describableSpec1 != null) {
            label158:
            {
                StringBuilder stringBuilder1 = stringBuilder;
                if (value == 0) {
                    if (stringBuilder.length() <= 0) {
                        break label158;
                    }

                    stringBuilder1 = stringBuilder;
                }

                int bf = stringBuilder.length();
                if (value == 0) {
                    if (stringBuilder1.charAt(bf - 1) == ' ') {
                        break label158;
                    }

                    stringBuilder1 = stringBuilder;
                    bf = 32;
                }

                stringBuilder1.append((char) bf);
            }

            label100:
            {
                if (text2 != null) {
                    stringBuilder.append(text2);
                    if (value == 0) {
                        break label100;
                    }
                }

                stringBuilder.append(describableSpec1.getSpecText());
            }

            StringBuilder stringBuilder2 = stringBuilder;
            char bd = '(';
            if (value == 0) {
                stringBuilder.append('(');
                if (methodArgsPattern1 != null) {
                    stringBuilder.append(formatArgsWithAnnotations(methodArgsPattern1, complexAnnotationSpecifiers));
                }

                stringBuilder2 = stringBuilder;
                bd = ')';
            }

            stringBuilder2.append(bd);
            flowPredicate = list1.size();
            if (value == 0) {
                if (flowPredicate > 0) {
                    stringBuilder.append(" throws ");
                    int bc = 0;

                    while (bc < list1.size()) {
                        stringBuilder.append(toDottedName((String) list1.get(bc)));
                        if (value != 0) {
                            return stringBuilder.toString();
                        }

                        if (value == 0) {
                            if (bc < list1.size() - 1) {
                                stringBuilder.append(", ");
                            }

                            bc++;
                        }

                        if (value != 0) {
                            break;
                        }
                    }
                }

                flowPredicate = (flag ? 1 : 0);
            }

            if (flowPredicate != 0) {
                stringBuilder.append(" +signatureClasses");
            }
        }

        return stringBuilder.toString();
    }

    public static boolean isAnyWildcard(String text) {
        return text.equals("*");
    }

    public static boolean matchesMethodAnnotations(AbstractMethodInfo abstractMethodInfo,
            ASTComplexAnnotationSpecifier complexAnnotationSpecifier, ClassHierarchyQuery classHierarchyQuery) {
        return matchesAnnotations(abstractMethodInfo.enumerateAnnotationTypes(), complexAnnotationSpecifier, classHierarchyQuery);
    }

    public static String toJavaTypeName(String text) {
        String text2 = text;
        label20:
        if (!text.equals("*")) {
            text2 = text;
            if (text.equals("?")) {
                break label20;
            }

            text2 = ConstantPoolEntry.descriptorToJavaType(text);

            String text3 = text2;
            return text3.replace('/', '.');
        }

        text2 = text;

        return text2;
    }

    public static String formatFieldSpec(ASTComplexAnnotationSpecifier complexAnnotationSpecifier,
            AccessFlagsSpec accessFlagsSpec1, String text, DescribableSpec describableSpec) {
        Boolean boolean1 = false;
        Object list = null;
        Object context = null;
        Object methodArgsPattern = null;
        Object describableSpec2 = null;
        return formatMemberSpec(
                complexAnnotationSpecifier,
                accessFlagsSpec1,
                text,
                describableSpec,
                (String) null,
                (DescribableSpec) describableSpec2,
                (MethodArgsPattern) methodArgsPattern,
                (ASTComplexAnnotationSpecifier[]) context,
                (List) list,
                boolean1
        );
    }

    public static boolean matchesAccessFlags(int value, AccessFlagsSpec accessFlagsSpec1) {
        return accessFlagsSpec1 == null ? true : accessFlagsSpec1.matches(value);
    }

    public static boolean matchesThrowsClause(ClassHierarchyQuery classHierarchyQuery,
            AbstractMethodInfo abstractMethodInfo, List list1,
            ObservableHolder observableHolder) throws ZKMException, IOException {
        if (list1.size() == 0) {
            return true;
        }

        ArrayList arrayList = abstractMethodInfo.getExceptionClassNames();
        if (arrayList.size() == 0) {
            return false;
        }

        for (int i = 0; i < list1.size(); i++) {
            boolean flag = false;
            String text = (String) list1.get(i);
            if (!containsWildcard(text)) {
                try {
                    label73:
                    if (!text.equals("java/lang/Throwable")) {
                        ObservableHolder observableHolder1;
                        String value;
                        if (HiddenOptionFlags.MATCH_ORIGINAL_NAMES && classHierarchyQuery.hasOriginalNameCaches()) {
                            if (classHierarchyQuery.isSubclassByOriginalName(text, "java/lang/Throwable")) {
                                break label73;
                            }

                            observableHolder1 = observableHolder;
                            value = "Method exclude parameter '<0>' in \"<1>\" statement at line <2> has a non-Throwable class in it's throws clause";
                        } else {
                            if (classHierarchyQuery.isSubclass(text, "java/lang/Throwable")) {
                                break label73;
                            }

                            observableHolder1 = observableHolder;
                            value = "Method exclude parameter '<0>' in \"<1>\" statement at line <2> has a non-Throwable class in it's throws clause";
                        }

                        observableHolder1.setValue(value);
                    }
                } catch (ZKMClassNotFoundException zkmClassNotFoundException) {
                    String className = zkmClassNotFoundException.getClassName();
                    if (!className.startsWith("java.rmi")) {
                        observableHolder.setValue(
                                "Error while executing \"<1>\" statement at line <2> while analysing '<0>' : class '"
                                        + ZKMUtils.slashesToDots(className)
                                        + "' not found. (A)"
                        );
                    }
                } catch (ClassFileLoadException classFileLoadException) {
                    observableHolder.setValue(
                            "Error while executing \"<1>\" statement at line <2> while analysing '<0>' : \""
                                    + ZKMUtils.slashesToDots(text)
                                    + "\" not found. : \""
                                    + classFileLoadException.getMessage()
                                    + "\" (A)"
                    );
                }
            }

            for (int j = 0; j < arrayList.size(); j++) {
                String text2 = (String) arrayList.get(j);

                try {
                    if (HiddenOptionFlags.MATCH_ORIGINAL_NAMES && classHierarchyQuery.hasOriginalNameCaches()) {
                        String originalClassName = classHierarchyQuery.getOriginalClassName(text2);
                        if (text.equals(originalClassName)
                                || containsWildcard(text) && ZKMStringUtils.matchesWildcard(originalClassName, text)
                                || classHierarchyQuery.isSubclassByOriginalName(originalClassName, text)) {
                            flag = true;
                            break;
                        }
                    } else if (text.equals(text2)
                            || containsWildcard(text) && ZKMStringUtils.matchesWildcard(text2, text)
                            || classHierarchyQuery.isSubclass(text2, text)) {
                        flag = true;
                        break;
                    }
                } catch (ZKMClassNotFoundException zkmClassNotFoundException1) {
                    observableHolder.setValue(
                            "Error while executing \"<1>\" statement at line <2> while analysing '<1>' : class '"
                                    + ZKMUtils.slashesToDots(zkmClassNotFoundException1.getClassName())
                                    + "' not found. (B)"
                    );
                } catch (ClassFileLoadException classFileLoadException1) {
                    observableHolder.setValue(
                            "Error while executing \"<1>\" statement at line <2> while analysing '<0>' : \"" + classFileLoadException1.getMessage() + "\" (B)"
                    );
                }
            }

            if (!flag) {
                return false;
            }
        }

        return true;
    }

    public static boolean matchesArgs(String text, MethodArgsPattern methodArgsPattern1) {
        String text2 = text.substring(0, text.indexOf(41) + 1);
        if (methodArgsPattern1 == null) {
            return text2.length() == 2;
        }
        return methodArgsPattern1.isAnyArgs() ? true : methodArgsPattern1.argsRegex.matcher(text2).matches();
    }

    public static boolean matchesFieldAnnotations(AbstractFieldInfo abstractFieldInfo,
            ASTComplexAnnotationSpecifier complexAnnotationSpecifier, ClassHierarchyQuery classHierarchyQuery) {
        return matchesAnnotations(abstractFieldInfo.enumerateAnnotationTypes(), complexAnnotationSpecifier, classHierarchyQuery);
    }

    public double computeFieldSpecificity() {
        ASTComplexAnnotationSpecifier complexAnnotationSpecifier = this.memberAnnotation;
        return this.fieldSpecifier.estimateMatchFraction(this.memberAccessFlags, complexAnnotationSpecifier);
    }

    public void applyFlowExclusion(FlowObfuscationExclusions flowObfuscationExclusions) throws ZKMException, IOException {
        if (this.enabled) {
            Set set1 = null;
            if (this.hasReferencingAnnotation()) {
                boolean flag = HiddenOptionFlags.MATCH_ORIGINAL_NAMES
                        && (
                        flowObfuscationExclusions.hasOriginalNameCaches()
                                || flowObfuscationExclusions.isHierarchySealed()
                                || flowObfuscationExclusions.isHierarchyMarked()
                );
                set1 = this.findAnnotationReferencingClasses(flowObfuscationExclusions.getCandidateClasses(), flag);
            }

            switch (this.specifierKind) {
                case 2:
                    this.excludeFlowClasses(flowObfuscationExclusions, flowObfuscationExclusions.getIncludedClasses(), set1);
                    break;
                case 3:
                    this.excludeFlowFieldHosts(flowObfuscationExclusions, flowObfuscationExclusions.getIncludedClasses(), set1);
                    break;
                case 4:
                    if (this.methodSpecifier.isLiteralName() && flowObfuscationExclusions.canUseMethodNameIndex()) {
                        Enumeration enumeration = flowObfuscationExclusions.findClassesDeclaringMethod(this.methodSpecifier.getSpecText());
                        if (enumeration != null) {
                            while (enumeration.hasMoreElements()) {
                                ProgramClass programClass1 = (ProgramClass) enumeration.nextElement();
                                String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass1);
                                String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
                                if (this.matchesClass(programClass1, set1, classMatchName, classSimpleMatchName, flowObfuscationExclusions)) {
                                    ArrayEnumeration arrayEnumeration = programClass1.enumerateMethods();

                                    while (arrayEnumeration.hasMoreElements()) {
                                        MethodInfo methodInfo1 = (MethodInfo) arrayEnumeration.nextElement();
                                        if (this.matchesMethod(flowObfuscationExclusions, methodInfo1)) {
                                            flowObfuscationExclusions.excludeMethod(methodInfo1, "exclusion parameter '" + this.parameterText + "'");
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        this.excludeFlowMethods(flowObfuscationExclusions, flowObfuscationExclusions.getIncludedMethods(), set1);
                    }
            }
        }
    }

    public void includeReferenceFields(ReferenceObfuscationExclusions referenceObfuscationExclusions,
            Enumeration enumeration, Set set1) throws ZKMException, IOException {
        while (enumeration.hasMoreElements()) {
            AbstractFieldInfo abstractFieldInfo = (AbstractFieldInfo) enumeration.nextElement();
            if (this.matchesField(abstractFieldInfo, referenceObfuscationExclusions)) {
                ClassFileBase classFileBase = abstractFieldInfo.getOwningClass();
                String classMatchName = AbstractExclusionSpec.getClassMatchName(classFileBase);
                String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(classFileBase);
                if (this.matchesClass(classFileBase, set1, classMatchName, classSimpleMatchName, referenceObfuscationExclusions)) {
                    if (this.containedInClause == null) {
                        String text = "inclusion parameter '" + this.parameterText + "'";
                        referenceObfuscationExclusions.includeFieldReference(abstractFieldInfo, (MethodBytecode) null, text);
                    } else {
                        Iterator iterator = referenceObfuscationExclusions.getReferencingMethods(abstractFieldInfo).iterator();

                        while (iterator.hasNext()) {
                            MethodBytecode methodBytecode1 = (MethodBytecode) iterator.next();
                            if (this.matchesContainedIn(referenceObfuscationExclusions, methodBytecode1)) {
                                referenceObfuscationExclusions.includeFieldReference(
                                        abstractFieldInfo, methodBytecode1, "inclusion parameter '" + this.parameterText + "'"
                                );
                            }
                        }
                    }
                }
            }
        }
    }

    public void excludeParameterMethods(MethodParameterExclusions methodParameterExclusions, Enumeration enumeration,
            Set set1) throws ZKMException, IOException {
        while (enumeration.hasMoreElements()) {
            MethodInfo methodInfo1 = (MethodInfo) enumeration.nextElement();
            if (this.matchesMethod(methodParameterExclusions, methodInfo1)) {
                ProgramClass programClass1 = methodInfo1.getOwnerProgramClass();
                String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass1);
                String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
                if (this.matchesClass(programClass1, set1, classMatchName, classSimpleMatchName, methodParameterExclusions)) {
                    methodParameterExclusions.excludeMethod(methodInfo1, "exclusion parameter '" + this.parameterText + "'");
                }
            }
        }
    }

    public void setLinkMethodSignature(String text) {
        this.linkMethodSignature = text;
        int value = this.linkMethodSignature.indexOf("<link>");
        this.linkMethodPrefix = this.linkMethodSignature.substring(0, value);
    }

    public boolean hasExtendsClause() {
        return this.extendsClassName != null;
    }

    public void unexcludeFlowFieldHosts(FlowObfuscationExclusions flowObfuscationExclusions, Enumeration enumeration,
            Set set1) throws ZKMException, IOException {
        while (enumeration.hasMoreElements()) {
            ProgramClass programClass1 = (ProgramClass) enumeration.nextElement();
            String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass1);
            String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
            if (this.matchesClass(programClass1, set1, classMatchName, classSimpleMatchName, flowObfuscationExclusions)) {
                flowObfuscationExclusions.unexcludeFromPredicateFields(programClass1, "unexclusion parameter '" + this.parameterText + "'");
            }
        }
    }

    public double computeClassSpecificity() {
        return this.hasLinkClassName() ? 0.05 : this.classNamePattern.computeSpecificity(this.classAccessFlags, this.classAnnotation);
    }

    public void applyExceptionExclusion(ExceptionObfuscationExclusions exceptionObfuscationExclusions) throws ZKMException, IOException {
        if (this.enabled) {
            Set set1 = null;
            if (this.hasReferencingAnnotation()) {
                boolean flag = HiddenOptionFlags.MATCH_ORIGINAL_NAMES
                        && (
                        exceptionObfuscationExclusions.hasOriginalNameCaches()
                                || exceptionObfuscationExclusions.isHierarchySealed()
                                || exceptionObfuscationExclusions.isHierarchyMarked()
                );
                set1 = this.findAnnotationReferencingClasses(exceptionObfuscationExclusions.getCandidateClasses(), flag);
            }

            switch (this.specifierKind) {
                case 2:
                    this.excludeExceptionClasses(exceptionObfuscationExclusions, exceptionObfuscationExclusions.getIncludedClasses(), set1);
                    break;
                case 4:
                    if (this.methodSpecifier.isLiteralName() && exceptionObfuscationExclusions.canUseMethodNameIndex()) {
                        Enumeration enumeration = exceptionObfuscationExclusions.findClassesDeclaringMethod(this.methodSpecifier.getSpecText());
                        if (enumeration != null) {
                            while (enumeration.hasMoreElements()) {
                                ProgramClass programClass1 = (ProgramClass) enumeration.nextElement();
                                String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass1);
                                String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
                                if (this.matchesClass(programClass1, set1, classMatchName, classSimpleMatchName, exceptionObfuscationExclusions)) {
                                    ArrayEnumeration arrayEnumeration = programClass1.enumerateMethods();

                                    while (arrayEnumeration.hasMoreElements()) {
                                        MethodInfo methodInfo1 = (MethodInfo) arrayEnumeration.nextElement();
                                        if (this.matchesMethod(exceptionObfuscationExclusions, methodInfo1)) {
                                            exceptionObfuscationExclusions.excludeMethod(methodInfo1, "exclusion parameter '" + this.parameterText + "'");
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        this.excludeExceptionMethods(exceptionObfuscationExclusions, exceptionObfuscationExclusions.getIncludedMethods(), set1);
                    }
            }
        }
    }

    public boolean hasContainingClause() {
        return this.containingClause != null;
    }

    public void addClassModifier(String text) {
        this.addModifier(text, this.classModifiers);
    }

    public boolean isInterfaceRequired() {
        return this.classAccessFlags.isInterfaceRequired();
    }

    public final boolean hasReferencingAnnotation() {
        return this.referencingAnnotation != null;
    }

    public void setModuleSpecifier(ASTComplexModuleSpecifier complexModuleSpecifier) {
        this.moduleSpecifier = complexModuleSpecifier;
    }

    public void unexcludeClassIfCaret(ExclusionHandlerBase exclusionHandlerBase,
            ProgramClass programClass1) throws ZKMException, IOException {
        if (this.classNamePattern.hasCaretTag()) {
            exclusionHandlerBase.unexcludeClass(programClass1, "unexclusion parameter '" + this.parameterText + "'");
        }
    }

    public void unexcludeReflectionMembers(ReflectionAccessMatcher reflectionAccessMatcher,
            ProgramClass programClass1) throws ZKMException, IOException {
        FieldInfo[] fieldInfos = programClass1.getFieldInfos();

        for (int i = 0; i < fieldInfos.length; i++) {
            reflectionAccessMatcher.markFieldNotAccessed(fieldInfos[i], "unexclusion parameter '" + this.parameterText + "'");
        }

        MethodInfo[] methodInfos = programClass1.getMethodInfos();

        for (int i = 0; i < methodInfos.length; i++) {
            MethodInfo methodInfo1 = methodInfos[i];
            if (!methodInfo1.isConstructor() && !methodInfo1.isStaticInitializer()) {
                reflectionAccessMatcher.markMethodNotAccessed(methodInfo1, "unexclusion parameter '" + this.parameterText + "'");
            }
        }
    }

    public void unexcludeNameFields(NameExclusionSet nameExclusionSet, Enumeration enumeration,
            Set set1) throws ZKMException, IOException {
        while (enumeration.hasMoreElements()) {
            FieldInfo fieldInfo = (FieldInfo) enumeration.nextElement();
            if (this.matchesField(fieldInfo, nameExclusionSet)) {
                ProgramClass programClass1 = fieldInfo.getProgramClass();
                String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass1);
                String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
                if (this.matchesClass(programClass1, set1, classMatchName, classSimpleMatchName, nameExclusionSet)) {
                    nameExclusionSet.unexcludeField(fieldInfo, "unexclusion parameter '" + this.parameterText + "'");
                    this.unexcludePackageIfCaret(nameExclusionSet, classMatchName);
                    this.unexcludeClassIfCaret(nameExclusionSet, programClass1);
                }
            }
        }
    }

    @Override
    public void setFieldType(String text) {
        this.fieldType = text;
    }

    public void setContainedInClause(ASTContainedInClause containedInClause2) {
        this.containedInClause = containedInClause2;
    }

    public void applyLongEncryptionUnexclusion(LongEncryptionExclusionHandler longEncryptionExclusionHandler) throws ZKMException, IOException {
        Set set1 = null;
        if (this.hasReferencingAnnotation()) {
            boolean flag = HiddenOptionFlags.MATCH_ORIGINAL_NAMES
                    && (
                    longEncryptionExclusionHandler.hasOriginalNameCaches()
                            || longEncryptionExclusionHandler.isHierarchySealed()
                            || longEncryptionExclusionHandler.isHierarchyMarked()
            );
            set1 = this.findAnnotationReferencingClasses(longEncryptionExclusionHandler.getCandidateClasses(), flag);
        }

        switch (this.specifierKind) {
            case 2:
                this.unexcludeLongEncryptionClasses(longEncryptionExclusionHandler, longEncryptionExclusionHandler.getCandidateClasses(), set1);
                break;
            case 3:
                if (this.fieldSpecifier.isLiteralName() && longEncryptionExclusionHandler.canUseFieldNameIndex()) {
                    Enumeration enumeration1 = longEncryptionExclusionHandler.findClassesDeclaringField(this.fieldSpecifier.getSpecText());
                    if (enumeration1 != null) {
                        while (enumeration1.hasMoreElements()) {
                            ProgramClass programClass2 = (ProgramClass) enumeration1.nextElement();
                            String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass2);
                            String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass2);
                            if (this.matchesClass(programClass2, set1, classMatchName, classSimpleMatchName, longEncryptionExclusionHandler)) {
                                ArrayEnumeration arrayEnumeration1 = programClass2.enumerateFields();

                                while (arrayEnumeration1.hasMoreElements()) {
                                    FieldInfo fieldInfo = (FieldInfo) arrayEnumeration1.nextElement();
                                    if (this.matchesField(fieldInfo, longEncryptionExclusionHandler)) {
                                        longEncryptionExclusionHandler.unexcludeField(fieldInfo, "unexclusion parameter '" + this.parameterText + "'");
                                    }
                                }
                            }
                        }
                    }
                } else {
                    this.unexcludeLongEncryptionFields(longEncryptionExclusionHandler, longEncryptionExclusionHandler.getCandidateFields(), set1);
                }
                break;
            case 4:
                if (this.methodSpecifier.isLiteralName() && longEncryptionExclusionHandler.canUseMethodNameIndex()) {
                    Enumeration enumeration = longEncryptionExclusionHandler.findClassesDeclaringMethod(this.methodSpecifier.getSpecText());
                    if (enumeration != null) {
                        while (enumeration.hasMoreElements()) {
                            ProgramClass programClass1 = (ProgramClass) enumeration.nextElement();
                            String classMatchName2 = AbstractExclusionSpec.getClassMatchName(programClass1);
                            String classSimpleMatchName2 = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
                            if (this.matchesClass(programClass1, set1, classMatchName2, classSimpleMatchName2, longEncryptionExclusionHandler)) {
                                ArrayEnumeration arrayEnumeration = programClass1.enumerateMethods();

                                while (arrayEnumeration.hasMoreElements()) {
                                    MethodInfo methodInfo1 = (MethodInfo) arrayEnumeration.nextElement();
                                    if (this.matchesMethod(longEncryptionExclusionHandler, methodInfo1)) {
                                        longEncryptionExclusionHandler.unexcludeMethod(methodInfo1, "unexclusion parameter '" + this.parameterText + "'");
                                    }
                                }
                            }
                        }
                    }
                } else {
                    this.unexcludeLongEncryptionMethods(longEncryptionExclusionHandler, longEncryptionExclusionHandler.getCandidateMethods(), set1);
                }
        }
    }

    @Override
    public void addParameterType(Object context) {
        this.throwsTypes.add(context);
    }

    public void checkPackagePattern() {
        if (this.packagePattern != null) {}
    }

    public void applyExceptionUnexclusion(ExceptionObfuscationExclusions exceptionObfuscationExclusions) throws ZKMException, IOException {
        if (this.enabled) {
            Set set1 = null;
            if (this.hasReferencingAnnotation()) {
                boolean flag = HiddenOptionFlags.MATCH_ORIGINAL_NAMES
                        && (
                        exceptionObfuscationExclusions.hasOriginalNameCaches()
                                || exceptionObfuscationExclusions.isHierarchySealed()
                                || exceptionObfuscationExclusions.isHierarchyMarked()
                );
                set1 = this.findAnnotationReferencingClasses(exceptionObfuscationExclusions.getCandidateClasses(), flag);
            }

            switch (this.specifierKind) {
                case 2:
                    this.unexcludeExceptionClasses(exceptionObfuscationExclusions, exceptionObfuscationExclusions.getCandidateClasses(), set1);
                    break;
                case 4:
                    if (this.methodSpecifier.isLiteralName() && exceptionObfuscationExclusions.canUseMethodNameIndex()) {
                        Enumeration enumeration = exceptionObfuscationExclusions.findClassesDeclaringMethod(this.methodSpecifier.getSpecText());
                        if (enumeration != null) {
                            while (enumeration.hasMoreElements()) {
                                ProgramClass programClass1 = (ProgramClass) enumeration.nextElement();
                                String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass1);
                                String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
                                if (this.matchesClass(programClass1, set1, classMatchName, classSimpleMatchName, exceptionObfuscationExclusions)) {
                                    ArrayEnumeration arrayEnumeration = programClass1.enumerateMethods();

                                    while (arrayEnumeration.hasMoreElements()) {
                                        MethodInfo methodInfo1 = (MethodInfo) arrayEnumeration.nextElement();
                                        if (this.matchesMethod(exceptionObfuscationExclusions, methodInfo1)) {
                                            exceptionObfuscationExclusions.unexcludeMethod(methodInfo1, "unexclusion parameter '" + this.parameterText + "'");
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        this.unexcludeExceptionMethods(exceptionObfuscationExclusions, exceptionObfuscationExclusions.getCandidateMethods(), set1);
                    }
            }
        }
    }

    public void excludeSerializedClasses(ExistingSerializedClassesHandler existingSerializedClassesHandler,
            Enumeration enumeration) throws ZKMException, IOException {
        Set set1 = null;
        if (this.hasReferencingAnnotation()) {
            boolean flag = HiddenOptionFlags.MATCH_ORIGINAL_NAMES
                    && (
                    existingSerializedClassesHandler.hasOriginalNameCaches()
                            || existingSerializedClassesHandler.isHierarchySealed()
                            || existingSerializedClassesHandler.isHierarchyMarked()
            );
            set1 = this.findAnnotationReferencingClasses(existingSerializedClassesHandler.getCandidateClasses(), flag);
        }

        while (enumeration.hasMoreElements()) {
            ProgramClass programClass1 = (ProgramClass) enumeration.nextElement();
            String className = programClass1.getClassName();
            String originalClassName = programClass1.getOriginalClassName();
            String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass1);
            String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
            boolean flag2 = HiddenOptionFlags.MATCH_ORIGINAL_NAMES && existingSerializedClassesHandler.hasOriginalNameCaches();

            try {
                if (this.matchesClass(programClass1, set1, classMatchName, classSimpleMatchName, existingSerializedClassesHandler) && !programClass1.isInterface()) {
                    if (!this.implementsNames.contains("java/io/Serializable") && !this.implementsNames.contains("java/io/Externalizable")) {
                        String text;
                        String text2;
                        if (flag2) {
                            text = originalClassName;
                            text2 = "java/io/Serializable";
                        } else {
                            text = className;
                            text2 = "java/io/Serializable";
                        }

                        String text3 = text2;
                        String text4 = text;
                        if (!existingSerializedClassesHandler.implementsInterface(text4, text3)) {
                            if (flag2) {
                                text = originalClassName;
                                text2 = "java/io/Externalizable";
                            } else {
                                text = className;
                                text2 = "java/io/Externalizable";
                            }

                            text3 = text2;
                            text4 = text;
                            if (!existingSerializedClassesHandler.implementsInterface(text4, text3)) {
                                continue;
                            }
                        }
                    }

                    existingSerializedClassesHandler.excludeClass(programClass1, "exclusion parameter '" + this.parameterText + "'");
                }
            } catch (ZKMClassNotFoundException zkmClassNotFoundException) {
                this.scriptEnvironment
                        .logWarning(
                                "Error while executing \""
                                        + this.getStatementName()
                                        + "\" statement at line "
                                        + this.getLineNumber()
                                        + " while analysing '"
                                        + this.parameterText
                                        + "' : class '"
                                        + ZKMUtils.slashesToDots(zkmClassNotFoundException.getClassName())
                                        + "' not found. (E)"
                        );
            } catch (ClassFileLoadException classFileLoadException) {
                this.scriptEnvironment
                        .logWarning(
                                "Error while executing \""
                                        + this.getStatementName()
                                        + "\" statement at line "
                                        + this.getLineNumber()
                                        + " while analysing '"
                                        + this.parameterText
                                        + "' : '"
                                        + classFileLoadException.getMessage()
                                        + "' (E)"
                        );
            }
        }
    }

    public void applyMethodParameterExclusion(MethodParameterExclusions methodParameterExclusions) throws ZKMException, IOException {
        if (this.enabled) {
            Set set1 = null;
            if (this.hasReferencingAnnotation()) {
                boolean flag = HiddenOptionFlags.MATCH_ORIGINAL_NAMES
                        && (
                        methodParameterExclusions.hasOriginalNameCaches()
                                || methodParameterExclusions.isHierarchySealed()
                                || methodParameterExclusions.isHierarchyMarked()
                );
                set1 = this.findAnnotationReferencingClasses(methodParameterExclusions.getCandidateClasses(), flag);
            }

            if (this.methodSpecifier.isLiteralName() && methodParameterExclusions.canUseMethodNameIndex()) {
                Enumeration enumeration = methodParameterExclusions.findClassesDeclaringMethod(this.methodSpecifier.getSpecText());
                if (enumeration != null) {
                    while (enumeration.hasMoreElements()) {
                        ProgramClass programClass1 = (ProgramClass) enumeration.nextElement();
                        String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass1);
                        String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
                        if (this.matchesClass(programClass1, set1, classMatchName, classSimpleMatchName, methodParameterExclusions)) {
                            ArrayEnumeration arrayEnumeration = programClass1.enumerateMethods();

                            while (arrayEnumeration.hasMoreElements()) {
                                MethodInfo methodInfo1 = (MethodInfo) arrayEnumeration.nextElement();
                                if (this.matchesMethod(methodParameterExclusions, methodInfo1)) {
                                    methodParameterExclusions.excludeMethod(methodInfo1, "exclusion parameter '" + this.parameterText + "'");
                                    this.unexcludeClassIfCaret(methodParameterExclusions, programClass1);
                                }
                            }
                        }
                    }
                }
            } else {
                this.excludeParameterMethods(methodParameterExclusions, methodParameterExclusions.getExcludedMethods(), set1);
            }
        }
    }

    public void addLinkPackageName(Object context) {
        this.linkPackageNames.add(context);
    }

    public void addImplementsAnnotation(Object context) {
        this.implementsAnnotations.add(context);
    }

    public void unexcludeReflectionMethods(ReflectionAccessMatcher reflectionAccessMatcher, Enumeration enumeration,
            Set set1) throws ZKMException, IOException {
        while (enumeration.hasMoreElements()) {
            MethodInfo methodInfo1 = (MethodInfo) enumeration.nextElement();
            if (this.matchesMethod(reflectionAccessMatcher, methodInfo1)) {
                ProgramClass programClass1 = methodInfo1.getOwnerProgramClass();
                String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass1);
                String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
                if (this.matchesClass(programClass1, set1, classMatchName, classSimpleMatchName, reflectionAccessMatcher)) {
                    reflectionAccessMatcher.markMethodNotAccessed(methodInfo1, "unexclusion parameter '" + this.parameterText + "'");
                    this.unexcludeClassIfCaret(reflectionAccessMatcher, programClass1);
                }
            }
        }
    }

    @Override
    public final boolean equals(Object astRenameFilterParameter) {
        boolean flag = astRenameFilterParameter instanceof ASTRenameFilterParameter;
        if (flag) {
            ASTRenameFilterParameter renameFilterParameter1 = (ASTRenameFilterParameter) astRenameFilterParameter;
            return this.parameterText.equals(renameFilterParameter1.parameterText);
        }

        flag = false;

        return flag;
    }

    public void excludeNameClass(NameExclusionSet nameExclusionSet, ProgramClass programClass1,
            Set set1) throws ZKMException, IOException {
        String packagePath = programClass1.getPackagePath();
        String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass1);
        String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
        if (this.matchesClass(programClass1, set1, classMatchName, classSimpleMatchName, nameExclusionSet)) {
            if (this.hasLinkClassName()) {
                nameExclusionSet.addClassLink(
                        programClass1, this.linkClassPrefix, this.linkClassSuffix, this.linkPackageNames, "exclusion parameter '" + this.parameterText + "'"
                );
            } else {
                nameExclusionSet.excludeClass(programClass1, "exclusion parameter '" + this.parameterText + "'");
            }

            this.excludePackageIfCaret(nameExclusionSet, packagePath);
            if (this.classNamePattern != null && this.classNamePattern.hasPlusTag()) {
                this.excludeNameMembers(nameExclusionSet, programClass1);
            }
        }
    }

    public void excludeFlowClasses(FlowObfuscationExclusions flowObfuscationExclusions, Enumeration enumeration,
            Set set1) throws ZKMException, IOException {
        while (enumeration.hasMoreElements()) {
            ProgramClass programClass1 = (ProgramClass) enumeration.nextElement();
            String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass1);
            String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
            if (this.matchesClass(programClass1, set1, classMatchName, classSimpleMatchName, flowObfuscationExclusions)) {
                flowObfuscationExclusions.excludeClass(programClass1, "exclusion parameter '" + this.parameterText + "'");
            }
        }
    }

    public void unexcludeTrimClass(TrimProcessor trimProcessor1, ProgramClass programClass1,
            Set set1) throws ZKMException, IOException {
        String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass1);
        String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
        if (this.matchesClass(programClass1, set1, classMatchName, classSimpleMatchName, trimProcessor1)) {
            trimProcessor1.unexcludeClass(programClass1, "unexclusion parameter '" + this.parameterText + "'");
            if (this.classNamePattern.hasPlusTag()) {
                this.unexcludeTrimMembers(trimProcessor1, programClass1);
            }
        }
    }

    public void excludeClassIfCaret(ExclusionSetBase exclusionSetBase,
            ProgramClass programClass1) throws ZKMException, IOException {
        if (this.classNamePattern.hasCaretTag()) {
            exclusionSetBase.excludeClass(programClass1, "exclusion parameter '" + this.parameterText + "'");
        }
    }

    public void addImplementsName(Object context) {
        this.implementsNames.add(context);
    }

    public void unexcludeFlowClasses(FlowObfuscationExclusions flowObfuscationExclusions, Enumeration enumeration,
            Set set1) throws ZKMException, IOException {
        while (enumeration.hasMoreElements()) {
            ProgramClass programClass1 = (ProgramClass) enumeration.nextElement();
            String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass1);
            String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
            if (this.matchesClass(programClass1, set1, classMatchName, classSimpleMatchName, flowObfuscationExclusions)) {
                flowObfuscationExclusions.unexcludeClass(programClass1, "unexclusion parameter '" + this.parameterText + "'");
            }
        }
    }

    public boolean isFieldSpecifier() {
        return this.specifierKind == 3;
    }

    @Override
    public void setFieldSpecifier(ASTComplexFieldSpecifier complexFieldSpecifier) {
        this.fieldSpecifier = complexFieldSpecifier;
    }

    public boolean matchesField(AbstractFieldInfo abstractFieldInfo, ClassHierarchyQuery classHierarchyQuery) {
        if (!matchesAccessFlags(abstractFieldInfo.getAccessFlags(), this.memberAccessFlags)) {
            return false;
        } else if (!this.matchesFieldName(abstractFieldInfo)) {
            return false;
        } else {
            return !this.matchesFieldType(abstractFieldInfo) ? false : matchesFieldAnnotations(abstractFieldInfo, this.memberAnnotation, classHierarchyQuery);
        }
    }

    public double computePackageSpecificity() {
        return this.packagePattern != null ? this.packagePattern.computeSpecificity() : 1.0;
    }

    public int computeSpecifierKind() {
        if (this.moduleSpecifier != null) {
            return 0;
        } else if (this.linkClassName == null && this.classNamePattern == null) {
            return 1;
        } else if (this.fieldSpecifier != null) {
            return 3;
        } else if (this.linkMethodSignature != null || this.methodSpecifier != null) {
            return 4;
        } else {
            return this.linkClassName == null && this.classNamePattern == null ? 99 : 2;
        }
    }

    public void excludeTrimFields(TrimProcessor trimProcessor1, Enumeration enumeration,
            Set set1) throws ZKMException, IOException {
        while (enumeration.hasMoreElements()) {
            FieldInfo fieldInfo = (FieldInfo) enumeration.nextElement();
            if (this.matchesField(fieldInfo, trimProcessor1)) {
                ProgramClass programClass1 = fieldInfo.getProgramClass();
                String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass1);
                String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
                if (this.matchesClass(programClass1, set1, classMatchName, classSimpleMatchName, trimProcessor1)) {
                    trimProcessor1.matchField(fieldInfo, "exclusion parameter '" + this.parameterText + "'");
                    this.warnPackageExclusionIgnored();
                    this.excludeClassIfCaret(trimProcessor1, programClass1);
                }
            }
        }
    }

    public void excludeTrimMembers(TrimProcessor trimProcessor1,
            ProgramClass programClass1) throws ZKMException, IOException {
        FieldInfo[] fieldInfos = programClass1.getFieldInfos();

        for (int i = 0; i < fieldInfos.length; i++) {
            trimProcessor1.matchField(fieldInfos[i], "exclusion parameter '" + this.parameterText + "'");
        }

        MethodInfo[] methodInfos = programClass1.getMethodInfos();

        for (int i = 0; i < methodInfos.length; i++) {
            MethodInfo methodInfo1 = methodInfos[i];
            trimProcessor1.matchMethod(methodInfo1, "exclusion parameter '" + this.parameterText + "'");
        }
    }

    public final boolean matchesExtendsAsInterface(ClassFileBase classFileBase,
            ClassHierarchyQuery classHierarchyQuery) throws ZKMException, IOException {
        boolean flag = false;

        try {
            if (this.extendsAnnotation != null) {
                flag = classHierarchyQuery.implementsAnnotatedInterface(classFileBase.getClassName(), this.extendsClassName, this.extendsAnnotation);
            } else if (HiddenOptionFlags.MATCH_ORIGINAL_NAMES && classHierarchyQuery.hasOriginalNameCaches()) {
                flag = classHierarchyQuery.implementsInterfaceByOriginalName(classFileBase.getOriginalClassName(), this.extendsClassName);
            } else {
                flag = classHierarchyQuery.implementsInterface(classFileBase.getClassName(), this.extendsClassName);
            }
        } catch (ZKMClassNotFoundException zkmClassNotFoundException) {
            this.scriptEnvironment
                    .logWarning(
                            "Error while executing \""
                                    + this.getStatementName()
                                    + "\" statement at line "
                                    + this.getLineNumber()
                                    + " while analysing '"
                                    + this.parameterText
                                    + "' : class '"
                                    + ZKMUtils.slashesToDots(zkmClassNotFoundException.getClassName())
                                    + "' not found. (G)"
                    );
        } catch (ClassFileLoadException classFileLoadException) {
            this.scriptEnvironment
                    .logWarning(
                            "Error while executing \""
                                    + this.getStatementName()
                                    + "\" statement at line "
                                    + this.getLineNumber()
                                    + " while analysing '"
                                    + this.parameterText
                                    + "' : '"
                                    + classFileLoadException.getMessage()
                                    + "' (G)"
                    );
        }

        return flag;
    }

    public void excludeStringEncryptionFields(StringEncryptionExclusionSpec stringEncryptionExclusionSpec,
            Enumeration enumeration, Set set1) throws ZKMException, IOException {
        while (enumeration.hasMoreElements()) {
            FieldInfo fieldInfo = (FieldInfo) enumeration.nextElement();
            if (this.matchesField(fieldInfo, stringEncryptionExclusionSpec)) {
                ProgramClass programClass1 = fieldInfo.getProgramClass();
                String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass1);
                String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
                if (this.matchesClass(programClass1, set1, classMatchName, classSimpleMatchName, stringEncryptionExclusionSpec)) {
                    stringEncryptionExclusionSpec.excludeField(fieldInfo, "exclusion parameter '" + this.parameterText + "'");
                }
            }
        }
    }

    public void excludeReferenceMethods(ReferenceObfuscationExclusions referenceObfuscationExclusions,
            Enumeration enumeration, Set set1) throws ZKMException, IOException {
        while (enumeration.hasMoreElements()) {
            AbstractMethodInfo abstractMethodInfo = (AbstractMethodInfo) enumeration.nextElement();
            if (this.matchesMethod(referenceObfuscationExclusions, abstractMethodInfo)) {
                ClassFileBase classFileBase = abstractMethodInfo.getOwningClass();
                String classMatchName = AbstractExclusionSpec.getClassMatchName(classFileBase);
                String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(classFileBase);
                if (this.matchesClass(classFileBase, set1, classMatchName, classSimpleMatchName, referenceObfuscationExclusions)) {
                    if (this.containedInClause == null) {
                        String text = "exclusion parameter '" + this.parameterText + "'";
                        referenceObfuscationExclusions.excludeMethodReference(abstractMethodInfo, (MethodBytecode) null, text);
                    } else {
                        Iterator iterator = referenceObfuscationExclusions.getReferencingMethods(abstractMethodInfo).iterator();

                        while (iterator.hasNext()) {
                            MethodBytecode methodBytecode1 = (MethodBytecode) iterator.next();
                            if (this.matchesContainedIn(referenceObfuscationExclusions, methodBytecode1)) {
                                referenceObfuscationExclusions.excludeMethodReference(
                                        abstractMethodInfo, methodBytecode1, "exclusion parameter '" + this.parameterText + "'"
                                );
                            }
                        }
                    }
                }
            }
        }
    }

    public final boolean containedInHasLinkMethod() {
        return this.containedInClause != null
                && this.containedInClause.getFilterParameter() != null
                && this.containedInClause.getFilterParameter().linkMethodSignature != null;
    }

    public final int getLineNumber() {
        return this.statementInfo.getStatementLine();
    }

    public boolean isAnyFieldWithoutType() {
        return this.fieldSpecifier == null ? false : this.fieldType == null && isAnyWildcard(this.fieldSpecifier.getChildDescription());
    }

    public void excludeTrimLinkedClasses(TrimProcessor trimProcessor1, Enumeration enumeration,
            Set set1) throws ZKMException, IOException {
        Enumeration enumeration1 = enumeration;
        HashMap hashMap = ZKMUtils.createHashMap();

        while (enumeration1.hasMoreElements()) {
            ProgramClass programClass1 = (ProgramClass) enumeration1.nextElement();
            String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass1);
            String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
            if (this.matchesClass(programClass1, set1, classMatchName, classSimpleMatchName, trimProcessor1)) {
                trimProcessor1.excludeClass(programClass1, "exclusion parameter '" + this.parameterText + "'");
                String className = programClass1.getClassName();
                if (classSimpleMatchName.length() > this.linkClassSuffix.length()) {
                    String text = className.substring(0, className.length() - this.linkClassSuffix.length());
                    hashMap.put(text, programClass1);
                }
            }
        }

        enumeration1 = trimProcessor1.getCandidateClasses();

        while (enumeration1.hasMoreElements()) {
            ProgramClass programClass2 = (ProgramClass) enumeration1.nextElement();
            String className2 = programClass2.getClassName();
            if (hashMap.containsKey(className2)) {
                ProgramClass programClass3 = (ProgramClass) hashMap.get(className2);
                trimProcessor1.excludeClass(
                        programClass2, "exclusion parameter '" + this.parameterText + "' matching class '" + programClass3.getDottedClassName() + "'"
                );
            }
        }
    }

    public void warnPlusTagIgnored(String text) {
        this.scriptEnvironment
                .logError(
                        "Class exclude parameter \""
                                + this.parameterText
                                + "\" in \""
                                + this.getStatementName()
                                + "\" statement at line "
                                + this.getLineNumber()
                                + "\" has a \""
                                + "+"
                                + "\" followed by a "
                                + text
                                + " specification. \""
                                + "+"
                                + "\" ignored.",
                        true
                );
    }

    public boolean isPrivateRequired() {
        return this.memberAccessFlags.isPrivateRequired();
    }

    public void setReferencingAnnotation(String text) {
        this.referencingAnnotation = text;
    }

    public void setReferencingAnnotationComponent(String text) {
        this.referencingAnnotationComponent = text;
    }

    public double computeMethodSpecificity() {
        return this.hasLinkMethodSignature() ? 0.05 : this.methodSpecifier.estimateMatchFraction(this.memberAccessFlags, this.argsPattern, this.memberAnnotation);
    }

    public String joinWithAnd(Vector vector) {
        StringBuffer stringBuffer = new StringBuffer();

        for (int i = 0; i < vector.size(); i++) {
            if (i == vector.size() - 1) {
                stringBuffer.append((String) vector.elementAt(i));
            } else if (i == vector.size() - 2) {
                stringBuffer.append((String) vector.elementAt(i) + " and ");
            } else {
                stringBuffer.append((String) vector.elementAt(i) + ", ");
            }
        }

        return stringBuffer.toString();
    }

    public void excludeTrimAnnotationTypes(TrimProcessor trimProcessor1, Enumeration enumeration,
            Set set1) throws ZKMException, IOException {
        while (enumeration.hasMoreElements()) {
            ClassFileBase classFileBase = (ClassFileBase) enumeration.nextElement();
            String packagePath = classFileBase.getPackagePath();
            String simpleName = classFileBase.getSimpleName();
            if (this.matchesClass(classFileBase, set1, packagePath, simpleName, trimProcessor1)) {
                trimProcessor1.addAnnotationRetainedClass(classFileBase, "exclusion parameter '" + this.parameterText + "'");
            }
        }
    }

    public final String getStatementName() {
        return this.statementInfo.getStatementName();
    }

    public void unexcludeNameMethods(NameExclusionSet nameExclusionSet, Enumeration enumeration,
            Set set1) throws ZKMException, IOException {
        while (enumeration.hasMoreElements()) {
            MethodInfo methodInfo1 = (MethodInfo) enumeration.nextElement();
            if (this.matchesMethod(nameExclusionSet, methodInfo1)) {
                ProgramClass programClass1 = methodInfo1.getOwnerProgramClass();
                String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass1);
                String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
                if (this.matchesClass(programClass1, set1, classMatchName, classSimpleMatchName, nameExclusionSet)) {
                    nameExclusionSet.unexcludeMethod(methodInfo1, "unexclusion parameter '" + this.parameterText + "'");
                    this.unexcludePackageIfCaret(nameExclusionSet, classMatchName);
                    this.unexcludeClassIfCaret(nameExclusionSet, programClass1);
                    if (this.plusSignatureClasses) {
                        this.unexcludeSignatureClasses(nameExclusionSet, methodInfo1);
                    }
                }
            }
        }
    }

    public final boolean hasLinkMethodSignature() {
        return this.linkMethodSignature != null;
    }

    public void addMemberModifier(String text) {
        this.addModifier(text, this.memberModifiers);
    }

    public void collectGroupingClasses(GroupingsSpec groupingsSpec1, HashSet hashSet) throws ZKMException, IOException {
        Set set1 = null;
        if (this.hasReferencingAnnotation()) {
            boolean flag = HiddenOptionFlags.MATCH_ORIGINAL_NAMES
                    && (groupingsSpec1.hasOriginalNameCaches() || groupingsSpec1.isHierarchySealed() || groupingsSpec1.isHierarchyMarked());
            set1 = this.findAnnotationReferencingClasses(groupingsSpec1.enumerateClasses(), flag);
        }

        Enumeration enumeration = groupingsSpec1.enumerateClasses();

        while (enumeration.hasMoreElements()) {
            ProgramClass programClass1 = (ProgramClass) enumeration.nextElement();
            String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass1);
            String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
            if (this.matchesClass(programClass1, set1, classMatchName, classSimpleMatchName, groupingsSpec1)) {
                hashSet.add(programClass1);
            }
        }
    }

    public boolean matchesMethodName(AbstractMethodInfo abstractMethodInfo) {
        if (this.hasLinkMethodSignature()) {
            String methodMatchName = AbstractExclusionSpec.getMethodMatchName(abstractMethodInfo);
            return methodMatchName.startsWith(this.linkMethodPrefix) && methodMatchName.length() > this.linkMethodPrefix.length();
        }
        return this.methodSpecifier.matchesName(AbstractExclusionSpec.getMethodMatchName(abstractMethodInfo));
    }

    public void excludeExceptionMethods(ExceptionObfuscationExclusions exceptionObfuscationExclusions,
            Enumeration enumeration, Set set1) throws ZKMException, IOException {
        while (enumeration.hasMoreElements()) {
            MethodInfo methodInfo1 = (MethodInfo) enumeration.nextElement();
            if (this.matchesMethod(exceptionObfuscationExclusions, methodInfo1)) {
                ProgramClass programClass1 = methodInfo1.getOwnerProgramClass();
                String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass1);
                String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
                if (this.matchesClass(programClass1, set1, classMatchName, classSimpleMatchName, exceptionObfuscationExclusions)) {
                    exceptionObfuscationExclusions.excludeMethod(methodInfo1, "exclusion parameter '" + this.parameterText + "'");
                }
            }
        }
    }

    public void applyTrimExclusion(TrimProcessor trimProcessor1) throws ZKMException, IOException {
        if (this.enabled) {
            Set set1 = null;
            if (this.hasReferencingAnnotation()) {
                boolean flag = HiddenOptionFlags.MATCH_ORIGINAL_NAMES
                        && (trimProcessor1.hasOriginalNameCaches() || trimProcessor1.isHierarchySealed() || trimProcessor1.isHierarchyMarked());
                set1 = this.findAnnotationReferencingClasses(trimProcessor1.getCandidateClasses(), flag);
            }

            switch (this.specifierKind) {
                case 2:
                    if (this.classNamePattern != null
                            && this.classNamePattern.isLiteralName()
                            && (this.packagePattern == null || this.packagePattern.isLiteralName())) {
                        ProgramClass programClass2 = this.findLiteralClass();
                        if (programClass2 != null) {
                            this.excludeTrimClass(trimProcessor1, programClass2, set1);
                        }
                    } else if (this.isClassPlusSpec()) {
                        this.excludeTrimClasses(trimProcessor1, trimProcessor1.getCandidateClasses(), set1);
                    } else if (this.hasLinkClassName()) {
                        this.excludeTrimLinkedClasses(trimProcessor1, trimProcessor1.getCandidateClasses(), set1);
                    } else {
                        this.excludeTrimClasses(trimProcessor1, trimProcessor1.getIncludedClasses(), set1);
                    }

                    if (trimProcessor1.isDeleteAnnotationAttributes() && this.standaloneAnnotation) {
                        this.excludeTrimAnnotationTypes(trimProcessor1, trimProcessor1.enumerateAnnotationTypes(), set1);
                    }
                    break;
                case 3:
                    if (this.fieldSpecifier.isLiteralName() && trimProcessor1.canUseFieldNameIndex()) {
                        Enumeration enumeration1 = trimProcessor1.findClassesDeclaringField(this.fieldSpecifier.getSpecText());
                        if (enumeration1 != null) {
                            while (enumeration1.hasMoreElements()) {
                                ProgramClass programClass3 = (ProgramClass) enumeration1.nextElement();
                                String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass3);
                                String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass3);
                                if (this.matchesClass(programClass3, set1, classMatchName, classSimpleMatchName, trimProcessor1)) {
                                    ArrayEnumeration arrayEnumeration1 = programClass3.enumerateFields();

                                    while (arrayEnumeration1.hasMoreElements()) {
                                        FieldInfo fieldInfo = (FieldInfo) arrayEnumeration1.nextElement();
                                        if (this.matchesField(fieldInfo, trimProcessor1)) {
                                            trimProcessor1.matchField(fieldInfo, "exclusion parameter '" + this.parameterText + "'");
                                            this.warnPackageExclusionIgnored();
                                            this.excludeClassIfCaret(trimProcessor1, programClass3);
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        this.excludeTrimFields(trimProcessor1, trimProcessor1.getIncludedFields(), set1);
                    }
                    break;
                case 4:
                    if (this.methodSpecifier.isLiteralName() && trimProcessor1.canUseMethodNameIndex()) {
                        Enumeration enumeration = trimProcessor1.findClassesDeclaringMethod(this.methodSpecifier.getSpecText());
                        if (enumeration != null) {
                            while (enumeration.hasMoreElements()) {
                                ProgramClass programClass1 = (ProgramClass) enumeration.nextElement();
                                String classMatchName2 = AbstractExclusionSpec.getClassMatchName(programClass1);
                                String classSimpleMatchName2 = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
                                if (this.matchesClass(programClass1, set1, classMatchName2, classSimpleMatchName2, trimProcessor1)) {
                                    ArrayEnumeration arrayEnumeration = programClass1.enumerateMethods();

                                    while (arrayEnumeration.hasMoreElements()) {
                                        MethodInfo methodInfo1 = (MethodInfo) arrayEnumeration.nextElement();
                                        if (this.matchesMethod(trimProcessor1, methodInfo1)) {
                                            trimProcessor1.matchMethod(methodInfo1, "exclusion parameter '" + this.parameterText + "'");
                                            this.warnPackageExclusionIgnored();
                                            this.excludeClassIfCaret(trimProcessor1, programClass1);
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        this.excludeTrimMethods(trimProcessor1, trimProcessor1.getIncludedMethods(), set1);
                    }
            }
        }
    }

    public void addModifier(String text, Map map1) {
        if (text.equals("public") || text.equals("protected") || text.equals("private") || text.equals("package")) {
            if (this.accessModifier == null) {
                this.accessModifier = text;
            } else if (!this.accessModifier.equals(text)) {
                this.scriptEnvironment
                        .logWarning(
                                "\""
                                        + text
                                        + "\" appears after \""
                                        + this.accessModifier
                                        + "\" in \""
                                        + this.getStatementName()
                                        + "\" statement at line "
                                        + this.getLineNumber()
                                        + ". \""
                                        + text
                                        + "\" ignored.",
                                true
                        );
                return;
            }
        }

        if (map1.put(text, text) != null) {
            this.scriptEnvironment
                    .logWarning(
                            "\"" + text + "\" appears more than once in \"" + this.getStatementName() + "\" statement at line " + this.getLineNumber() + ".", true
                    );
        }
    }

    public void unexcludeFlowMethods(FlowObfuscationExclusions flowObfuscationExclusions, Enumeration enumeration,
            Set set1) throws ZKMException, IOException {
        while (enumeration.hasMoreElements()) {
            MethodInfo methodInfo1 = (MethodInfo) enumeration.nextElement();
            if (this.matchesMethod(flowObfuscationExclusions, methodInfo1)) {
                ProgramClass programClass1 = methodInfo1.getOwnerProgramClass();
                String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass1);
                String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
                if (this.matchesClass(programClass1, set1, classMatchName, classSimpleMatchName, flowObfuscationExclusions)) {
                    flowObfuscationExclusions.unexcludeMethod(methodInfo1, "unexclusion parameter '" + this.parameterText + "'");
                }
            }
        }
    }

    public void applyTrimUnexclusion(TrimProcessor trimProcessor1) throws ZKMException, IOException {
        if (this.enabled) {
            Set set1 = null;
            if (this.hasReferencingAnnotation()) {
                boolean flag = HiddenOptionFlags.MATCH_ORIGINAL_NAMES
                        && (trimProcessor1.hasOriginalNameCaches() || trimProcessor1.isHierarchySealed() || trimProcessor1.isHierarchyMarked());
                set1 = this.findAnnotationReferencingClasses(trimProcessor1.getCandidateClasses(), flag);
            }

            switch (this.specifierKind) {
                case 2:
                    if (this.classNamePattern != null
                            && this.classNamePattern.isLiteralName()
                            && (this.packagePattern == null || this.packagePattern.isLiteralName())) {
                        ProgramClass programClass2 = this.findLiteralClass();
                        if (programClass2 != null) {
                            this.unexcludeTrimClass(trimProcessor1, programClass2, set1);
                        }
                    } else if (this.isClassPlusSpec()) {
                        this.unexcludeTrimClasses(trimProcessor1, trimProcessor1.getCandidateClasses(), set1);
                    } else {
                        this.unexcludeTrimClasses(trimProcessor1, trimProcessor1.getExcludedClasses(), set1);
                    }

                    if (trimProcessor1.isDeleteAnnotationAttributes() && this.standaloneAnnotation) {
                        this.unexcludeTrimAnnotationTypes(trimProcessor1, trimProcessor1.enumerateAnnotationTypes(), set1);
                    }
                    break;
                case 3:
                    if (this.fieldSpecifier.isLiteralName() && trimProcessor1.canUseFieldNameIndex()) {
                        Enumeration enumeration1 = trimProcessor1.findClassesDeclaringField(this.fieldSpecifier.getSpecText());
                        if (enumeration1 != null) {
                            while (enumeration1.hasMoreElements()) {
                                ProgramClass programClass3 = (ProgramClass) enumeration1.nextElement();
                                String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass3);
                                String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass3);
                                if (this.matchesClass(programClass3, set1, classMatchName, classSimpleMatchName, trimProcessor1)) {
                                    ArrayEnumeration arrayEnumeration1 = programClass3.enumerateFields();

                                    while (arrayEnumeration1.hasMoreElements()) {
                                        FieldInfo fieldInfo = (FieldInfo) arrayEnumeration1.nextElement();
                                        if (this.matchesField(fieldInfo, trimProcessor1)) {
                                            trimProcessor1.unmatchField(fieldInfo, "unexclusion parameter '" + this.parameterText + "'");
                                            this.warnTrimPackageExclusion();
                                            this.unexcludeClassIfCaret(trimProcessor1, programClass3);
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        this.unexcludeTrimFields(trimProcessor1, trimProcessor1.getExcludedFields(), set1);
                    }
                    break;
                case 4:
                    if (this.methodSpecifier.isLiteralName() && trimProcessor1.canUseMethodNameIndex()) {
                        Enumeration enumeration = trimProcessor1.findClassesDeclaringMethod(this.methodSpecifier.getSpecText());
                        if (enumeration != null) {
                            while (enumeration.hasMoreElements()) {
                                ProgramClass programClass1 = (ProgramClass) enumeration.nextElement();
                                String classMatchName2 = AbstractExclusionSpec.getClassMatchName(programClass1);
                                String classSimpleMatchName2 = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
                                if (this.matchesClass(programClass1, set1, classMatchName2, classSimpleMatchName2, trimProcessor1)) {
                                    ArrayEnumeration arrayEnumeration = programClass1.enumerateMethods();

                                    while (arrayEnumeration.hasMoreElements()) {
                                        MethodInfo methodInfo1 = (MethodInfo) arrayEnumeration.nextElement();
                                        if (this.matchesMethod(trimProcessor1, methodInfo1)) {
                                            trimProcessor1.unmatchMethod(methodInfo1, "unexclusion parameter '" + this.parameterText + "'");
                                            this.warnTrimPackageExclusion();
                                            this.unexcludeClassIfCaret(trimProcessor1, programClass1);
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        this.unexcludeTrimMethods(trimProcessor1, trimProcessor1.getExcludedMethods(), set1);
                    }
            }
        }
    }

    public boolean matchesMethod(ClassHierarchyQuery classHierarchyQuery,
            AbstractMethodInfo abstractMethodInfo) throws ZKMException, IOException {
        if (!matchesAccessFlags(abstractMethodInfo.getAccessFlags(), this.memberAccessFlags)) {
            return false;
        }

        if (!this.matchesMethodName(abstractMethodInfo)) {
            return false;
        }

        if (!matchesArgs(AbstractExclusionSpec.getMemberMatchDescriptor(abstractMethodInfo), this.argsPattern)) {
            return false;
        }

        if (!matchesMethodAnnotations(abstractMethodInfo, this.memberAnnotation, classHierarchyQuery)) {
            return false;
        }

        if (!matchesParameterAnnotations(abstractMethodInfo, this.parameterAnnotations, this.argsPattern, classHierarchyQuery)) {
            return false;
        }

        ObservableHolder observableHolder = new ObservableHolder();
        boolean flag = matchesThrowsClause(classHierarchyQuery, abstractMethodInfo, this.throwsTypes, observableHolder);
        if (!observableHolder.isValueNull()) {
            String text = (String) observableHolder.getValue();
            text = ZKMStringUtils.replaceAll(text, "<0>", this.parameterText);
            text = ZKMStringUtils.replaceAll(text, "<1>", this.getStatementName());
            text = ZKMStringUtils.replaceAll(text, "<2>", String.valueOf(this.getLineNumber()));
            this.scriptEnvironment.logWarning(text);
        }

        return flag;
    }

    public void unexcludeTrimMethods(TrimProcessor trimProcessor1, Enumeration enumeration,
            Set set1) throws ZKMException, IOException {
        while (enumeration.hasMoreElements()) {
            MethodInfo methodInfo1 = (MethodInfo) enumeration.nextElement();
            if (this.matchesMethod(trimProcessor1, methodInfo1)) {
                ProgramClass programClass1 = methodInfo1.getOwnerProgramClass();
                String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass1);
                String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
                if (this.matchesClass(programClass1, set1, classMatchName, classSimpleMatchName, trimProcessor1)) {
                    trimProcessor1.unmatchMethod(methodInfo1, "unexclusion parameter '" + this.parameterText + "'");
                    this.warnPackageExclusionIgnored();
                    this.unexcludeClassIfCaret(trimProcessor1, programClass1);
                }
            }
        }
    }

    public void applyFlowUnexclusion(FlowObfuscationExclusions flowObfuscationExclusions) throws ZKMException, IOException {
        if (this.enabled) {
            Set set1 = null;
            if (this.hasReferencingAnnotation()) {
                boolean flag = HiddenOptionFlags.MATCH_ORIGINAL_NAMES
                        && (
                        flowObfuscationExclusions.hasOriginalNameCaches()
                                || flowObfuscationExclusions.isHierarchySealed()
                                || flowObfuscationExclusions.isHierarchyMarked()
                );
                set1 = this.findAnnotationReferencingClasses(flowObfuscationExclusions.getCandidateClasses(), flag);
            }

            switch (this.specifierKind) {
                case 2:
                    this.unexcludeFlowClasses(flowObfuscationExclusions, flowObfuscationExclusions.getCandidateClasses(), set1);
                    break;
                case 3:
                    this.unexcludeFlowFieldHosts(flowObfuscationExclusions, flowObfuscationExclusions.getCandidateClasses(), set1);
                    break;
                case 4:
                    if (this.methodSpecifier.isLiteralName() && flowObfuscationExclusions.canUseMethodNameIndex()) {
                        Enumeration enumeration = flowObfuscationExclusions.findClassesDeclaringMethod(this.methodSpecifier.getSpecText());
                        if (enumeration != null) {
                            while (enumeration.hasMoreElements()) {
                                ProgramClass programClass1 = (ProgramClass) enumeration.nextElement();
                                String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass1);
                                String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
                                if (this.matchesClass(programClass1, set1, classMatchName, classSimpleMatchName, flowObfuscationExclusions)) {
                                    ArrayEnumeration arrayEnumeration = programClass1.enumerateMethods();

                                    while (arrayEnumeration.hasMoreElements()) {
                                        MethodInfo methodInfo1 = (MethodInfo) arrayEnumeration.nextElement();
                                        if (this.matchesMethod(flowObfuscationExclusions, methodInfo1)) {
                                            flowObfuscationExclusions.unexcludeMethod(methodInfo1, "unexclusion parameter '" + this.parameterText + "'");
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        this.unexcludeFlowMethods(flowObfuscationExclusions, flowObfuscationExclusions.getCandidateMethods(), set1);
                    }
            }
        }
    }

    public void applyReferenceExclusion(ReferenceObfuscationExclusions referenceObfuscationExclusions) throws ZKMException, IOException {
        if (this.enabled) {
            Set set1 = null;
            if (this.hasReferencingAnnotation()) {
                boolean flag = HiddenOptionFlags.MATCH_ORIGINAL_NAMES
                        && (
                        referenceObfuscationExclusions.hasOriginalNameCaches()
                                || referenceObfuscationExclusions.isHierarchySealed()
                                || referenceObfuscationExclusions.isHierarchyMarked()
                );
                set1 = this.findAnnotationReferencingClasses(referenceObfuscationExclusions.getMemberOwnerClasses(), flag);
            }

            switch (this.specifierKind) {
                case 3:
                    this.excludeReferenceFields(referenceObfuscationExclusions, referenceObfuscationExclusions.getMatchedFields(), set1);
                    break;
                case 4:
                    this.excludeReferenceMethods(referenceObfuscationExclusions, referenceObfuscationExclusions.getMatchedMethods(), set1);
            }
        }
    }

    public void applyStringEncryptionUnexclusion(StringEncryptionExclusionSpec stringEncryptionExclusionSpec) throws ZKMException, IOException {
        Set set1 = null;
        if (this.hasReferencingAnnotation()) {
            boolean flag = HiddenOptionFlags.MATCH_ORIGINAL_NAMES
                    && (
                    stringEncryptionExclusionSpec.hasOriginalNameCaches()
                            || stringEncryptionExclusionSpec.isHierarchySealed()
                            || stringEncryptionExclusionSpec.isHierarchyMarked()
            );
            set1 = this.findAnnotationReferencingClasses(stringEncryptionExclusionSpec.getCandidateClasses(), flag);
        }

        switch (this.specifierKind) {
            case 2:
                this.unexcludeStringEncryptionClasses(stringEncryptionExclusionSpec, stringEncryptionExclusionSpec.getCandidateClasses(), set1);
                break;
            case 3:
                if (this.fieldSpecifier.isLiteralName() && stringEncryptionExclusionSpec.canUseFieldNameIndex()) {
                    Enumeration enumeration1 = stringEncryptionExclusionSpec.findClassesDeclaringField(this.fieldSpecifier.getSpecText());
                    if (enumeration1 != null) {
                        while (enumeration1.hasMoreElements()) {
                            ProgramClass programClass2 = (ProgramClass) enumeration1.nextElement();
                            String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass2);
                            String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass2);
                            if (this.matchesClass(programClass2, set1, classMatchName, classSimpleMatchName, stringEncryptionExclusionSpec)) {
                                ArrayEnumeration arrayEnumeration1 = programClass2.enumerateFields();

                                while (arrayEnumeration1.hasMoreElements()) {
                                    FieldInfo fieldInfo = (FieldInfo) arrayEnumeration1.nextElement();
                                    if (this.matchesField(fieldInfo, stringEncryptionExclusionSpec)) {
                                        stringEncryptionExclusionSpec.unexcludeField(fieldInfo, "unexclusion parameter '" + this.parameterText + "'");
                                    }
                                }
                            }
                        }
                    }
                } else {
                    this.unexcludeStringEncryptionFields(stringEncryptionExclusionSpec, stringEncryptionExclusionSpec.getCandidateFields(), set1);
                }
                break;
            case 4:
                if (this.methodSpecifier.isLiteralName() && stringEncryptionExclusionSpec.canUseMethodNameIndex()) {
                    Enumeration enumeration = stringEncryptionExclusionSpec.findClassesDeclaringMethod(this.methodSpecifier.getSpecText());
                    if (enumeration != null) {
                        while (enumeration.hasMoreElements()) {
                            ProgramClass programClass1 = (ProgramClass) enumeration.nextElement();
                            String classMatchName2 = AbstractExclusionSpec.getClassMatchName(programClass1);
                            String classSimpleMatchName2 = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
                            if (this.matchesClass(programClass1, set1, classMatchName2, classSimpleMatchName2, stringEncryptionExclusionSpec)) {
                                ArrayEnumeration arrayEnumeration = programClass1.enumerateMethods();

                                while (arrayEnumeration.hasMoreElements()) {
                                    MethodInfo methodInfo1 = (MethodInfo) arrayEnumeration.nextElement();
                                    if (this.matchesMethod(stringEncryptionExclusionSpec, methodInfo1)) {
                                        stringEncryptionExclusionSpec.unexcludeMethod(methodInfo1, "unexclusion parameter '" + this.parameterText + "'");
                                    }
                                }
                            }
                        }
                    }
                } else {
                    this.unexcludeStringEncryptionMethods(stringEncryptionExclusionSpec, stringEncryptionExclusionSpec.getCandidateMethods(), set1);
                }
        }
    }

    public void excludeReflectionFields(ReflectionAccessMatcher reflectionAccessMatcher, Enumeration enumeration,
            Set set1) throws ZKMException, IOException {
        while (enumeration.hasMoreElements()) {
            FieldInfo fieldInfo = (FieldInfo) enumeration.nextElement();
            if (this.matchesField(fieldInfo, reflectionAccessMatcher)) {
                ProgramClass programClass1 = fieldInfo.getProgramClass();
                String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass1);
                String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
                if (this.matchesClass(programClass1, set1, classMatchName, classSimpleMatchName, reflectionAccessMatcher)) {
                    reflectionAccessMatcher.markFieldAccessed(fieldInfo, "exclusion parameter '" + this.parameterText + "'");
                    this.excludeClassIfCaret(reflectionAccessMatcher, programClass1);
                }
            }
        }
    }

    public boolean matchesClassName(String text) {
        return !this.hasLinkClassName()
                ? this.classNamePattern.matchesName(text)
                : text.endsWith(this.linkClassSuffix)
                && (this.linkClassPrefix.length() == 0 || text.startsWith(this.linkClassPrefix))
                && text.length() > this.linkClassPrefix.length() + this.linkClassSuffix.length();
    }

    public boolean isTransientRequired() {
        return this.memberAccessFlags.isTransientRequired();
    }

    public void excludeReferenceFields(ReferenceObfuscationExclusions referenceObfuscationExclusions,
            Enumeration enumeration, Set set1) throws ZKMException, IOException {
        while (enumeration.hasMoreElements()) {
            AbstractFieldInfo abstractFieldInfo = (AbstractFieldInfo) enumeration.nextElement();
            if (this.matchesField(abstractFieldInfo, referenceObfuscationExclusions)) {
                ClassFileBase classFileBase = abstractFieldInfo.getOwningClass();
                String classMatchName = AbstractExclusionSpec.getClassMatchName(classFileBase);
                String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(classFileBase);
                if (this.matchesClass(classFileBase, set1, classMatchName, classSimpleMatchName, referenceObfuscationExclusions)) {
                    if (this.containedInClause == null) {
                        String text = "exclusion parameter '" + this.parameterText + "'";
                        referenceObfuscationExclusions.excludeFieldReference(abstractFieldInfo, (MethodBytecode) null, text);
                    } else {
                        Iterator iterator = referenceObfuscationExclusions.getReferencingMethods(abstractFieldInfo).iterator();

                        while (iterator.hasNext()) {
                            MethodBytecode methodBytecode1 = (MethodBytecode) iterator.next();
                            if (this.matchesContainedIn(referenceObfuscationExclusions, methodBytecode1)) {
                                referenceObfuscationExclusions.excludeFieldReference(
                                        abstractFieldInfo, methodBytecode1, "exclusion parameter '" + this.parameterText + "'"
                                );
                            }
                        }
                    }
                }
            }
        }
    }

    public void excludeReflectionClasses(ReflectionAccessMatcher reflectionAccessMatcher, Enumeration enumeration,
            Set set1) throws ZKMException, IOException {
        while (enumeration.hasMoreElements()) {
            ProgramClass programClass1 = (ProgramClass) enumeration.nextElement();
            String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass1);
            String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
            if (this.matchesClass(programClass1, set1, classMatchName, classSimpleMatchName, reflectionAccessMatcher)) {
                reflectionAccessMatcher.excludeClass(programClass1, "exclusion parameter '" + this.parameterText + "'");
                if (this.classNamePattern != null && this.classNamePattern.hasPlusTag()) {
                    this.excludeReflectionMembers(reflectionAccessMatcher, programClass1);
                }
            }
        }
    }

    public void includeParameterMethods(MethodParameterExclusions methodParameterExclusions, Enumeration enumeration,
            Set set1) throws ZKMException, IOException {
        while (enumeration.hasMoreElements()) {
            MethodInfo methodInfo1 = (MethodInfo) enumeration.nextElement();
            if (MethodParameterExclusions.isEligible(methodInfo1) && this.matchesMethod(methodParameterExclusions, methodInfo1)) {
                ProgramClass programClass1 = methodInfo1.getOwnerProgramClass();
                String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass1);
                String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
                if (this.matchesClass(programClass1, set1, classMatchName, classSimpleMatchName, methodParameterExclusions)) {
                    methodParameterExclusions.includeMatchedMethod(methodInfo1, "inclusion parameter '" + this.parameterText + "'");
                }
            }
        }
    }

    public boolean containedInHasPlusSignature() {
        return this.containedInClause != null
                && this.containedInClause.getFilterParameter() != null
                && this.containedInClause.getFilterParameter().plusSignatureClasses;
    }

    public void unexcludeTrimClasses(TrimProcessor trimProcessor1, Enumeration enumeration,
            Set set1) throws ZKMException, IOException {
        while (enumeration.hasMoreElements()) {
            ProgramClass programClass1 = (ProgramClass) enumeration.nextElement();
            String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass1);
            String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
            if (this.matchesClass(programClass1, set1, classMatchName, classSimpleMatchName, trimProcessor1)) {
                trimProcessor1.unexcludeClass(programClass1, "unexclusion parameter '" + this.parameterText + "'");
                if (this.classNamePattern.hasPlusTag()) {
                    this.unexcludeTrimMembers(trimProcessor1, programClass1);
                }
            }
        }
    }

    public void unexcludeStringEncryptionMethods(StringEncryptionExclusionSpec stringEncryptionExclusionSpec,
            Enumeration enumeration, Set set1) throws ZKMException, IOException {
        while (enumeration.hasMoreElements()) {
            MethodInfo methodInfo1 = (MethodInfo) enumeration.nextElement();
            if (this.matchesMethod(stringEncryptionExclusionSpec, methodInfo1)) {
                ProgramClass programClass1 = methodInfo1.getOwnerProgramClass();
                String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass1);
                String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
                if (this.matchesClass(programClass1, set1, classMatchName, classSimpleMatchName, stringEncryptionExclusionSpec)) {
                    stringEncryptionExclusionSpec.unexcludeMethod(methodInfo1, "unexclusion parameter '" + this.parameterText + "'");
                }
            }
        }
    }

    public boolean matchesFieldType(AbstractFieldInfo abstractFieldInfo) {
        if (this.fieldType == null) {
            return true;
        }

        String memberMatchDescriptor = AbstractExclusionSpec.getMemberMatchDescriptor(abstractFieldInfo);
        return this.fieldType.equals(memberMatchDescriptor);
    }

    public void setLinkClassName(String text) {
        this.linkClassName = text;
        int value = text.indexOf("<link>");
        this.linkClassSuffix = text.substring(value + "<link>".length());
        this.linkClassPrefix = text.substring(0, value);
        this.accessModifier = null;
    }

    public int computeSpecificityScore() {
        int value = 1000;
        switch (this.specifierKind) {
            case 0:
                value = (int) (value * this.moduleSpecifier.estimateMatchFraction());
                break;
            case 1:
                value = (int) (1000 * this.computePackageSpecificity());
                break;
            case 2:
                value = (int) (value * this.computePackageSpecificity());
                value = (int) (value * this.computeClassSpecificity());
                break;
            case 3:
                value = (int) (value * this.computePackageSpecificity());
                value = (int) (value * this.computeClassSpecificity());
                value = (int) (value * this.computeFieldSpecificity());
                break;
            case 4:
                value = (int) (value * this.computePackageSpecificity());
                value = (int) (value * this.computeClassSpecificity());
                value = (int) (value * this.computeMethodSpecificity());
        }

        return value + this.countCaretTags() * 1001;
    }

    @Override
    public final int hashCode() {
        return this.parameterText.hashCode();
    }

    public void excludeFixedClasses(FixedClassesExclusionSet fixedClassesExclusionSet1,
            Enumeration enumeration) throws ZKMException, IOException {
        Set set1 = null;
        if (this.hasReferencingAnnotation()) {
            boolean flag = HiddenOptionFlags.MATCH_ORIGINAL_NAMES
                    && (
                    fixedClassesExclusionSet1.hasOriginalNameCaches()
                            || fixedClassesExclusionSet1.isHierarchySealed()
                            || fixedClassesExclusionSet1.isHierarchyMarked()
            );
            set1 = this.findAnnotationReferencingClasses(fixedClassesExclusionSet1.getCandidateClasses(), flag);
        }

        while (enumeration.hasMoreElements()) {
            ProgramClass programClass1 = (ProgramClass) enumeration.nextElement();
            String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass1);
            String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
            if (this.matchesClass(programClass1, set1, classMatchName, classSimpleMatchName, fixedClassesExclusionSet1)) {
                fixedClassesExclusionSet1.excludeClass(programClass1, "exclusion parameter '" + this.parameterText + "'");
            }
        }
    }

    public void includeReferenceMethods(ReferenceObfuscationExclusions referenceObfuscationExclusions,
            Enumeration enumeration, Set set1) throws ZKMException, IOException {
        while (enumeration.hasMoreElements()) {
            AbstractMethodInfo abstractMethodInfo = (AbstractMethodInfo) enumeration.nextElement();
            if (this.matchesMethod(referenceObfuscationExclusions, abstractMethodInfo)) {
                ClassFileBase classFileBase = abstractMethodInfo.getOwningClass();
                String classMatchName = AbstractExclusionSpec.getClassMatchName(classFileBase);
                String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(classFileBase);
                if (this.matchesClass(classFileBase, set1, classMatchName, classSimpleMatchName, referenceObfuscationExclusions)) {
                    if (this.containedInClause == null) {
                        String text = "inclusion parameter '" + this.parameterText + "'";
                        referenceObfuscationExclusions.includeMethodReference(abstractMethodInfo, (MethodBytecode) null, text);
                    } else {
                        Iterator iterator = referenceObfuscationExclusions.getReferencingMethods(abstractMethodInfo).iterator();

                        while (iterator.hasNext()) {
                            MethodBytecode methodBytecode1 = (MethodBytecode) iterator.next();
                            if (this.matchesContainedIn(referenceObfuscationExclusions, methodBytecode1)) {
                                referenceObfuscationExclusions.includeMethodReference(
                                        abstractMethodInfo, methodBytecode1, "inclusion parameter '" + this.parameterText + "'"
                                );
                            }
                        }
                    }
                }
            }
        }
    }

    public void warnPackageExclusionIgnored() {
        if (this.packagePattern != null && this.packagePattern.hasCaretTag()) {
            this.scriptEnvironment
                    .logWarning(
                            "\""
                                    + this.getStatementName()
                                    + "\" parameters cannot specify a package exclusion. Package exclusion in \""
                                    + this.parameterText
                                    + "\" in \""
                                    + this.getStatementName()
                                    + "\" statement at line "
                                    + this.getLineNumber()
                                    + " will be ignored.",
                            true
                    );
        }
    }

    public boolean isStandaloneAnnotation() {
        return this.standaloneAnnotation;
    }

    public void excludeFlowFieldHosts(FlowObfuscationExclusions flowObfuscationExclusions, Enumeration enumeration,
            Set set1) throws ZKMException, IOException {
        while (enumeration.hasMoreElements()) {
            ProgramClass programClass1 = (ProgramClass) enumeration.nextElement();
            String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass1);
            String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
            if (this.matchesClass(programClass1, set1, classMatchName, classSimpleMatchName, flowObfuscationExclusions)) {
                flowObfuscationExclusions.excludeFromPredicateFields(programClass1, "exclusion parameter '" + this.parameterText + "'");
            }
        }
    }

    public boolean isMemberFinalRequired() {
        return this.memberAccessFlags.isFinalRequired();
    }

    public void applyMethodParameterInclusion(MethodParameterExclusions methodParameterExclusions) throws ZKMException, IOException {
        if (this.enabled) {
            Set set1 = null;
            if (this.hasReferencingAnnotation()) {
                boolean flag = HiddenOptionFlags.MATCH_ORIGINAL_NAMES
                        && (
                        methodParameterExclusions.hasOriginalNameCaches()
                                || methodParameterExclusions.isHierarchySealed()
                                || methodParameterExclusions.isHierarchyMarked()
                );
                set1 = this.findAnnotationReferencingClasses(methodParameterExclusions.getCandidateClasses(), flag);
            }

            if (this.methodSpecifier.isLiteralName() && methodParameterExclusions.canUseMethodNameIndex()) {
                Enumeration enumeration = methodParameterExclusions.findClassesDeclaringMethod(this.methodSpecifier.getSpecText());
                if (enumeration != null) {
                    while (enumeration.hasMoreElements()) {
                        ProgramClass programClass1 = (ProgramClass) enumeration.nextElement();
                        String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass1);
                        String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
                        if (this.matchesClass(programClass1, set1, classMatchName, classSimpleMatchName, methodParameterExclusions)) {
                            ArrayEnumeration arrayEnumeration = programClass1.enumerateMethods();

                            while (arrayEnumeration.hasMoreElements()) {
                                MethodInfo methodInfo1 = (MethodInfo) arrayEnumeration.nextElement();
                                if (MethodParameterExclusions.isEligible(methodInfo1) && this.matchesMethod(methodParameterExclusions, methodInfo1)) {
                                    methodParameterExclusions.includeMatchedMethod(methodInfo1, "exclusion parameter '" + this.parameterText + "'");
                                    this.excludeClassIfCaret(methodParameterExclusions, programClass1);
                                }
                            }
                        }
                    }
                }
            } else {
                this.includeParameterMethods(methodParameterExclusions, methodParameterExclusions.getIncludedMethods(), set1);
            }
        }
    }

    public void applyFixedClassesExclusion(FixedClassesExclusionSet fixedClassesExclusionSet1) throws ZKMException, IOException {
        this.excludeFixedClasses(fixedClassesExclusionSet1, fixedClassesExclusionSet1.getIncludedClasses());
    }

    public void unexcludeLongEncryptionFields(LongEncryptionExclusionHandler longEncryptionExclusionHandler,
            Enumeration enumeration, Set set1) throws ZKMException, IOException {
        while (enumeration.hasMoreElements()) {
            FieldInfo fieldInfo = (FieldInfo) enumeration.nextElement();
            if (this.matchesField(fieldInfo, longEncryptionExclusionHandler)) {
                ProgramClass programClass1 = fieldInfo.getProgramClass();
                String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass1);
                String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
                if (this.matchesClass(programClass1, set1, classMatchName, classSimpleMatchName, longEncryptionExclusionHandler)) {
                    longEncryptionExclusionHandler.unexcludeField(fieldInfo, "unexclusion parameter '" + this.parameterText + "'");
                }
            }
        }
    }

    public void excludeStringEncryptionClasses(StringEncryptionExclusionSpec stringEncryptionExclusionSpec,
            Enumeration enumeration, Set set1) throws ZKMException, IOException {
        while (enumeration.hasMoreElements()) {
            ProgramClass programClass1 = (ProgramClass) enumeration.nextElement();
            String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass1);
            String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
            if (this.matchesClass(programClass1, set1, classMatchName, classSimpleMatchName, stringEncryptionExclusionSpec)) {
                stringEncryptionExclusionSpec.excludeClass(programClass1, "exclusion parameter '" + this.parameterText + "'");
            }
        }
    }

    public void applyIntegerEncryptionUnexclusion(IntegerEncryptionExclusions integerEncryptionExclusions) throws ZKMException, IOException {
        Set set1 = null;
        if (this.hasReferencingAnnotation()) {
            boolean flag = HiddenOptionFlags.MATCH_ORIGINAL_NAMES
                    && (
                    integerEncryptionExclusions.hasOriginalNameCaches()
                            || integerEncryptionExclusions.isHierarchySealed()
                            || integerEncryptionExclusions.isHierarchyMarked()
            );
            set1 = this.findAnnotationReferencingClasses(integerEncryptionExclusions.getCandidateClasses(), flag);
        }

        switch (this.specifierKind) {
            case 2:
                this.unexcludeIntegerEncryptionClasses(integerEncryptionExclusions, integerEncryptionExclusions.getCandidateClasses(), set1);
                break;
            case 3:
                if (this.fieldSpecifier.isLiteralName() && integerEncryptionExclusions.canUseFieldNameIndex()) {
                    Enumeration enumeration1 = integerEncryptionExclusions.findClassesDeclaringField(this.fieldSpecifier.getSpecText());
                    if (enumeration1 != null) {
                        while (enumeration1.hasMoreElements()) {
                            ProgramClass programClass2 = (ProgramClass) enumeration1.nextElement();
                            String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass2);
                            String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass2);
                            if (this.matchesClass(programClass2, set1, classMatchName, classSimpleMatchName, integerEncryptionExclusions)) {
                                ArrayEnumeration arrayEnumeration1 = programClass2.enumerateFields();

                                while (arrayEnumeration1.hasMoreElements()) {
                                    FieldInfo fieldInfo = (FieldInfo) arrayEnumeration1.nextElement();
                                    if (this.matchesField(fieldInfo, integerEncryptionExclusions)) {
                                        integerEncryptionExclusions.unexcludeField(fieldInfo, "unexclusion parameter '" + this.parameterText + "'");
                                    }
                                }
                            }
                        }
                    }
                } else {
                    this.unexcludeIntegerEncryptionFields(integerEncryptionExclusions, integerEncryptionExclusions.getCandidateFields(), set1);
                }
                break;
            case 4:
                if (this.methodSpecifier.isLiteralName() && integerEncryptionExclusions.canUseMethodNameIndex()) {
                    Enumeration enumeration = integerEncryptionExclusions.findClassesDeclaringMethod(this.methodSpecifier.getSpecText());
                    if (enumeration != null) {
                        while (enumeration.hasMoreElements()) {
                            ProgramClass programClass1 = (ProgramClass) enumeration.nextElement();
                            String classMatchName2 = AbstractExclusionSpec.getClassMatchName(programClass1);
                            String classSimpleMatchName2 = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
                            if (this.matchesClass(programClass1, set1, classMatchName2, classSimpleMatchName2, integerEncryptionExclusions)) {
                                ArrayEnumeration arrayEnumeration = programClass1.enumerateMethods();

                                while (arrayEnumeration.hasMoreElements()) {
                                    MethodInfo methodInfo1 = (MethodInfo) arrayEnumeration.nextElement();
                                    if (this.matchesMethod(integerEncryptionExclusions, methodInfo1)) {
                                        integerEncryptionExclusions.unexcludeMethod(methodInfo1, "unexclusion parameter '" + this.parameterText + "'");
                                    }
                                }
                            }
                        }
                    }
                } else {
                    this.unexcludeIntegerEncryptionMethods(integerEncryptionExclusions, integerEncryptionExclusions.getCandidateMethods(), set1);
                }
        }
    }

    public void validateModifiers() {
        if (this.classAccessFlags != null) {
            if (this.isInterfaceRequired() && this.isClassFinalRequired()) {
                this.setEnabled();
                this.scriptEnvironment
                        .logWarning(
                                "Class exclude parameter \""
                                        + this.parameterText
                                        + "\" in \""
                                        + this.getStatementName()
                                        + "\" statement at line "
                                        + this.getLineNumber()
                                        + "\" has the invalid combination of modifiers : interface and final. The parameter will be ignored.",
                                true
                        );
            }

            if (this.isAbstractRequired() && this.isClassFinalRequired()) {
                this.setEnabled();
                this.scriptEnvironment
                        .logWarning(
                                "Class exclude parameter \""
                                        + this.parameterText
                                        + "\" in \""
                                        + this.getStatementName()
                                        + "\" statement at line "
                                        + this.getLineNumber()
                                        + "\" has the invalid combination of modifiers : abstract and final. The parameter will be ignored.",
                                true
                        );
            }

            if (this.classAccessFlags.isContradictory()) {
                this.setEnabled();
                this.scriptEnvironment
                        .logWarning(
                                "Class exclude parameter \""
                                        + this.parameterText
                                        + "\" in \""
                                        + this.getStatementName()
                                        + "\" statement at line "
                                        + this.getLineNumber()
                                        + "\" has a contradictory combination of modifiers. The parameter will be ignored.",
                                true
                        );
            }
        }

        if (this.memberAccessFlags != null) {
            Vector vector = new Vector();
            switch (this.specifierKind) {
                case 3:
                    if (this.isSynchronizedRequired()) {
                        vector.addElement("synchronized");
                    }

                    if (this.isNativeRequired()) {
                        vector.addElement("native");
                    }

                    if (this.isMemberAbstractRequired()) {
                        vector.addElement("abstract");
                    }

                    if (vector.size() > 0) {
                        this.setEnabled();
                        this.scriptEnvironment
                                .logWarning(
                                        "Field exclude parameter \""
                                                + this.parameterText
                                                + "\" in \""
                                                + this.getStatementName()
                                                + "\" statement at line "
                                                + this.getLineNumber()
                                                + "\" has modifiers that are invalid for fields : "
                                                + this.joinWithAnd(vector)
                                                + ". They will be ignored.",
                                        true
                                );
                    }

                    if (this.isVolatileRequired() && this.isMemberFinalRequired()) {
                        this.setEnabled();
                        this.scriptEnvironment
                                .logWarning(
                                        "Field exclude parameter \""
                                                + this.parameterText
                                                + "\" in \""
                                                + this.getStatementName()
                                                + "\" statement at line "
                                                + this.getLineNumber()
                                                + "\" has the invalid combination of modifiers : final and volatile. The parameter will be ignored.",
                                        true
                                );
                    }
                    break;
                case 4:
                    if (this.isTransientRequired()) {
                        vector.addElement("transient");
                    }

                    if (this.isTransientRequired()) {
                        vector.addElement("enum");
                    }

                    if (vector.size() > 0) {
                        this.setEnabled();
                        this.scriptEnvironment
                                .logWarning(
                                        "Method exclude parameter \""
                                                + this.parameterText
                                                + "\" in \""
                                                + this.getStatementName()
                                                + "\" statement at line "
                                                + this.getLineNumber()
                                                + "\" has modifiers that are invalid for methods : "
                                                + this.joinWithAnd(vector)
                                                + ". They will be ignored.",
                                        true
                                );
                    }

                    if (this.isMemberAbstractRequired() && this.isPrivateRequired()) {
                        this.setEnabled();
                        this.scriptEnvironment
                                .logWarning(
                                        "Method exclude parameter \""
                                                + this.parameterText
                                                + "\" in \""
                                                + this.getStatementName()
                                                + "\" statement at line "
                                                + this.getLineNumber()
                                                + "\" has the invalid combination of modifiers : abstract and private. The parameter will be ignored.",
                                        true
                                );
                    }

                    if (this.isMemberAbstractRequired() && this.isStaticRequired()) {
                        this.setEnabled();
                        this.scriptEnvironment
                                .logWarning(
                                        "Method exclude parameter \""
                                                + this.parameterText
                                                + "\" in \""
                                                + this.getStatementName()
                                                + "\" statement at line "
                                                + this.getLineNumber()
                                                + "\" has the invalid combination of modifiers : abstract and static. The parameter will be ignored.",
                                        true
                                );
                    }

                    if (this.isMemberAbstractRequired() && this.isMemberFinalRequired()) {
                        this.setEnabled();
                        this.scriptEnvironment
                                .logWarning(
                                        "Method exclude parameter \""
                                                + this.parameterText
                                                + "\" in \""
                                                + this.getStatementName()
                                                + "\" statement at line "
                                                + this.getLineNumber()
                                                + "\" has the invalid combination of modifiers : abstract and final. The parameter will be ignored.",
                                        true
                                );
                    }

                    if (this.isMemberAbstractRequired() && this.isNativeRequired()) {
                        this.setEnabled();
                        this.scriptEnvironment
                                .logWarning(
                                        "Method exclude parameter \""
                                                + this.parameterText
                                                + "\" in \""
                                                + this.getStatementName()
                                                + "\" statement at line "
                                                + this.getLineNumber()
                                                + "\" has the invalid combination of modifiers : abstract and native. The parameter will be ignored.",
                                        true
                                );
                    }

                    if (this.isMemberAbstractRequired() && this.isSynchronizedRequired()) {
                        this.setEnabled();
                        this.scriptEnvironment
                                .logWarning(
                                        "Method exclude parameter \""
                                                + this.parameterText
                                                + "\" in \""
                                                + this.getStatementName()
                                                + "\" statement at line "
                                                + this.getLineNumber()
                                                + "\" has the invalid combination of modifiers : abstract and synchronized. The parameter will be ignored.",
                                        true
                                );
                    }
            }

            if (this.memberAccessFlags.isContradictory()) {
                this.setEnabled();
                this.scriptEnvironment
                        .logWarning(
                                "Member exclude parameter \""
                                        + this.parameterText
                                        + "\" in \""
                                        + this.getStatementName()
                                        + "\" statement at line "
                                        + this.getLineNumber()
                                        + "\" has a contradictory combination of modifiers. The parameter will be ignored.",
                                true
                        );
            }
        }
    }

    public void excludeReflectionMethods(ReflectionAccessMatcher reflectionAccessMatcher, Enumeration enumeration,
            Set set1) throws ZKMException, IOException {
        while (enumeration.hasMoreElements()) {
            MethodInfo methodInfo1 = (MethodInfo) enumeration.nextElement();
            if (this.matchesMethod(reflectionAccessMatcher, methodInfo1)) {
                ProgramClass programClass1 = methodInfo1.getOwnerProgramClass();
                String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass1);
                String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
                if (this.matchesClass(programClass1, set1, classMatchName, classSimpleMatchName, reflectionAccessMatcher)) {
                    reflectionAccessMatcher.markMethodAccessed(methodInfo1, "exclusion parameter '" + this.parameterText + "'");
                    this.excludeClassIfCaret(reflectionAccessMatcher, programClass1);
                }
            }
        }
    }

    public void unexcludePackageIfCaret(NameExclusionSet nameExclusionSet, String text) throws IOException {
        if (this.packagePattern != null && this.packagePattern.hasCaretTag()) {
            nameExclusionSet.unexcludePackage(text, "unexclusion parameter '" + this.parameterText + "'");
        }
    }

    public boolean hasPlusSignatureClasses() {
        return this.plusSignatureClasses;
    }

    public void checkClassNamePattern() {
        if (this.classNamePattern != null) {}
    }

    public boolean isClassFinalRequired() {
        return this.classAccessFlags.isFinalRequired();
    }

    @Override
    public int compareTo(Object astRenameFilterParameter) {
        return this.compareSpecificity((ASTRenameFilterParameter) astRenameFilterParameter);
    }

    public void excludeIntegerEncryptionClasses(IntegerEncryptionExclusions integerEncryptionExclusions,
            Enumeration enumeration, Set set1) throws ZKMException, IOException {
        while (enumeration.hasMoreElements()) {
            ProgramClass programClass1 = (ProgramClass) enumeration.nextElement();
            String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass1);
            String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
            if (this.matchesClass(programClass1, set1, classMatchName, classSimpleMatchName, integerEncryptionExclusions)) {
                integerEncryptionExclusions.excludeClass(programClass1, "exclusion parameter '" + this.parameterText + "'");
            }
        }
    }

    public void excludeNameMembers(NameExclusionSet nameExclusionSet,
            ProgramClass programClass1) throws ZKMException, IOException {
        FieldInfo[] fieldInfos = programClass1.getFieldInfos();

        for (int i = 0; i < fieldInfos.length; i++) {
            nameExclusionSet.excludeField(fieldInfos[i], "exclusion parameter '" + this.parameterText + "'");
        }

        MethodInfo[] methodInfos = programClass1.getMethodInfos();

        for (int i = 0; i < methodInfos.length; i++) {
            MethodInfo methodInfo1 = methodInfos[i];
            if (!methodInfo1.isConstructor() && !methodInfo1.isStaticInitializer()) {
                nameExclusionSet.excludeMethod(methodInfo1, "exclusion parameter '" + this.parameterText + "'");
            }
        }
    }

    public void setMemberAnnotation(ASTComplexAnnotationSpecifier complexAnnotationSpecifier) {
        this.memberAnnotation = complexAnnotationSpecifier;
    }

    public void excludeLongEncryptionClasses(LongEncryptionExclusionHandler longEncryptionExclusionHandler,
            Enumeration enumeration, Set set1) throws ZKMException, IOException {
        while (enumeration.hasMoreElements()) {
            ProgramClass programClass1 = (ProgramClass) enumeration.nextElement();
            String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass1);
            String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
            if (this.matchesClass(programClass1, set1, classMatchName, classSimpleMatchName, longEncryptionExclusionHandler)) {
                longEncryptionExclusionHandler.excludeClass(programClass1, "exclusion parameter '" + this.parameterText + "'");
            }
        }
    }

    public void unexcludeIntegerEncryptionClasses(IntegerEncryptionExclusions integerEncryptionExclusions,
            Enumeration enumeration, Set set1) throws ZKMException, IOException {
        while (enumeration.hasMoreElements()) {
            ProgramClass programClass1 = (ProgramClass) enumeration.nextElement();
            String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass1);
            String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
            if (this.matchesClass(programClass1, set1, classMatchName, classSimpleMatchName, integerEncryptionExclusions)) {
                integerEncryptionExclusions.unexcludeClass(programClass1, "unexclusion parameter '" + this.parameterText + "'");
            }
        }
    }

    public void unexcludeStringEncryptionFields(StringEncryptionExclusionSpec stringEncryptionExclusionSpec,
            Enumeration enumeration, Set set1) throws ZKMException, IOException {
        while (enumeration.hasMoreElements()) {
            FieldInfo fieldInfo = (FieldInfo) enumeration.nextElement();
            if (this.matchesField(fieldInfo, stringEncryptionExclusionSpec)) {
                ProgramClass programClass1 = fieldInfo.getProgramClass();
                String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass1);
                String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
                if (this.matchesClass(programClass1, set1, classMatchName, classSimpleMatchName, stringEncryptionExclusionSpec)) {
                    stringEncryptionExclusionSpec.unexcludeField(fieldInfo, "unexclusion parameter '" + this.parameterText + "'");
                }
            }
        }
    }

    public void checkPlusTagUsage() {
        if (this.classNamePattern != null && this.classNamePattern.hasPlusTag()) {
            if (this.specifierKind == 3) {
                this.warnPlusTagIgnored("field");
            } else if (this.specifierKind == 4) {
                this.warnPlusTagIgnored("method");
            }
        }
    }

    public void applyRemoveMethodCallsExclusion(RemoveMethodCallsHandler removeMethodCallsHandler) throws ZKMException, IOException {
        if (this.enabled) {
            Set set1 = null;
            if (this.hasReferencingAnnotation()) {
                boolean flag = HiddenOptionFlags.MATCH_ORIGINAL_NAMES
                        && (
                        removeMethodCallsHandler.hasOriginalNameCaches()
                                || removeMethodCallsHandler.isHierarchySealed()
                                || removeMethodCallsHandler.isHierarchyMarked()
                );
                set1 = this.findAnnotationReferencingClasses(removeMethodCallsHandler.getMemberOwnerClasses(), flag);
            }

            switch (this.specifierKind) {
                case 4:
                    this.excludeRemoveMethodCalls(removeMethodCallsHandler, removeMethodCallsHandler.getMatchedMethods(), set1);
            }
        }
    }

    public final boolean matchesImplementsClause(ClassFileBase classFileBase,
            ClassHierarchyQuery classHierarchyQuery) throws ZKMException, IOException {
        for (int i = 0; i < this.implementsNames.size(); i++) {
            String text = (String) this.implementsNames.get(i);
            ASTComplexAnnotationSpecifier complexAnnotationSpecifier = (ASTComplexAnnotationSpecifier) this.implementsAnnotations.get(i);

            try {
                if (classFileBase.isGenerated()) {
                    return false;
                }

                boolean flag;
                if (complexAnnotationSpecifier != null) {
                    if (HiddenOptionFlags.MATCH_ORIGINAL_NAMES && classHierarchyQuery.hasOriginalNameCaches()) {
                        flag = classHierarchyQuery.implementsAnnotatedInterfaceByOriginalName(
                                classFileBase.getOriginalClassName(), text, complexAnnotationSpecifier
                        );
                    } else {
                        flag = classHierarchyQuery.implementsAnnotatedInterface(classFileBase.getClassName(), text, complexAnnotationSpecifier);
                    }
                } else if (HiddenOptionFlags.MATCH_ORIGINAL_NAMES && classHierarchyQuery.hasOriginalNameCaches()) {
                    flag = classHierarchyQuery.implementsInterfaceByOriginalName(classFileBase.getOriginalClassName(), text);
                } else {
                    flag = classHierarchyQuery.implementsInterface(classFileBase.getClassName(), text);
                }

                if (!flag) {
                    return false;
                }
            } catch (ZKMClassNotFoundException zkmClassNotFoundException) {
                this.scriptEnvironment
                        .logWarning(
                                "Error while executing \""
                                        + this.getStatementName()
                                        + "\" statement at line "
                                        + this.getLineNumber()
                                        + " while analysing '"
                                        + this.parameterText
                                        + "' : class '"
                                        + ZKMUtils.slashesToDots(zkmClassNotFoundException.getClassName())
                                        + "' not found. (D)"
                        );
            } catch (ClassFileLoadException classFileLoadException) {
                this.scriptEnvironment
                        .logWarning(
                                "Error while executing \""
                                        + this.getStatementName()
                                        + "\" statement at line "
                                        + this.getLineNumber()
                                        + " while analysing '"
                                        + this.parameterText
                                        + "' : "
                                        + classFileLoadException.getMessage()
                                        + " (D)"
                        );
            }
        }

        return true;
    }

    public void excludeRemoveMethodCalls(RemoveMethodCallsHandler removeMethodCallsHandler, Enumeration enumeration,
            Set set1) throws ZKMException, IOException {
        while (enumeration.hasMoreElements()) {
            AbstractMethodInfo abstractMethodInfo = (AbstractMethodInfo) enumeration.nextElement();
            if (this.matchesMethod(removeMethodCallsHandler, abstractMethodInfo)) {
                ClassFileBase classFileBase = abstractMethodInfo.getOwningClass();
                String classMatchName = AbstractExclusionSpec.getClassMatchName(classFileBase);
                String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(classFileBase);
                if (this.matchesClass(classFileBase, set1, classMatchName, classSimpleMatchName, removeMethodCallsHandler)) {
                    if (this.containedInClause == null) {
                        String text = "exclusion parameter '" + this.parameterText + "'";
                        removeMethodCallsHandler.excludeMethodCall(abstractMethodInfo, (MethodBytecode) null, text);
                    } else {
                        Iterator iterator = removeMethodCallsHandler.getCallers(abstractMethodInfo).iterator();

                        while (iterator.hasNext()) {
                            MethodBytecode methodBytecode1 = (MethodBytecode) iterator.next();
                            if (this.matchesContainedIn(removeMethodCallsHandler, methodBytecode1)) {
                                removeMethodCallsHandler.excludeMethodCall(abstractMethodInfo, methodBytecode1, "exclusion parameter '" + this.parameterText + "'");
                            }
                        }
                    }
                }
            }
        }
    }

    public void unexcludeIntegerEncryptionMethods(IntegerEncryptionExclusions integerEncryptionExclusions,
            Enumeration enumeration, Set set1) throws ZKMException, IOException {
        while (enumeration.hasMoreElements()) {
            MethodInfo methodInfo1 = (MethodInfo) enumeration.nextElement();
            if (this.matchesMethod(integerEncryptionExclusions, methodInfo1)) {
                ProgramClass programClass1 = methodInfo1.getOwnerProgramClass();
                String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass1);
                String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
                if (this.matchesClass(programClass1, set1, classMatchName, classSimpleMatchName, integerEncryptionExclusions)) {
                    integerEncryptionExclusions.unexcludeMethod(methodInfo1, "unexclusion parameter '" + this.parameterText + "'");
                }
            }
        }
    }

    public void excludeSignatureClasses(NameExclusionSet nameExclusionSet,
            MethodInfo methodInfo1) throws ZKMException, IOException {
        ArrayList arrayList = methodInfo1.getDescriptorProgramClasses();

        for (int i = 0; i < arrayList.size(); i++) {
            ProgramClass programClass1 = (ProgramClass) arrayList.get(i);
            String packagePath = programClass1.getPackagePath();
            nameExclusionSet.excludePackage(packagePath, "exclusion parameter '" + this.parameterText + "'");
            nameExclusionSet.excludeClass(programClass1, "exclusion parameter '" + this.parameterText + "'");
        }
    }

    public void excludeStringEncryptionMethods(StringEncryptionExclusionSpec stringEncryptionExclusionSpec,
            Enumeration enumeration, Set set1) throws ZKMException, IOException {
        while (enumeration.hasMoreElements()) {
            MethodInfo methodInfo1 = (MethodInfo) enumeration.nextElement();
            if (this.matchesMethod(stringEncryptionExclusionSpec, methodInfo1)) {
                ProgramClass programClass1 = methodInfo1.getOwnerProgramClass();
                String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass1);
                String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
                if (this.matchesClass(programClass1, set1, classMatchName, classSimpleMatchName, stringEncryptionExclusionSpec)) {
                    stringEncryptionExclusionSpec.excludeMethod(methodInfo1, "exclusion parameter '" + this.parameterText + "'");
                }
            }
        }
    }

    public void unexcludeNameClass(NameExclusionSet nameExclusionSet, ProgramClass programClass1,
            Set set1) throws ZKMException, IOException {
        String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass1);
        String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
        if (this.matchesClass(programClass1, set1, classMatchName, classSimpleMatchName, nameExclusionSet)) {
            nameExclusionSet.unexcludeClassInternal(programClass1, "unexclusion parameter '" + this.parameterText + "'", false);
            this.unexcludePackageIfCaret(nameExclusionSet, classMatchName);
            if (this.classNamePattern != null && this.classNamePattern.hasPlusTag()) {
                this.unexcludeNameMembers(nameExclusionSet, programClass1);
            }
        }
    }

    public void includeRemoveMethodCalls(RemoveMethodCallsHandler removeMethodCallsHandler, Enumeration enumeration,
            Set set1) throws ZKMException, IOException {
        while (enumeration.hasMoreElements()) {
            AbstractMethodInfo abstractMethodInfo = (AbstractMethodInfo) enumeration.nextElement();
            if (this.matchesMethod(removeMethodCallsHandler, abstractMethodInfo)) {
                ClassFileBase classFileBase = abstractMethodInfo.getOwningClass();
                String classMatchName = AbstractExclusionSpec.getClassMatchName(classFileBase);
                String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(classFileBase);
                if (this.matchesClass(classFileBase, set1, classMatchName, classSimpleMatchName, removeMethodCallsHandler)) {
                    if (this.containedInClause == null) {
                        String text = "inclusion parameter '" + this.parameterText + "'";
                        removeMethodCallsHandler.includeMethodCall(abstractMethodInfo, (MethodBytecode) null, text);
                    } else {
                        Iterator iterator = removeMethodCallsHandler.getCallers(abstractMethodInfo).iterator();

                        while (iterator.hasNext()) {
                            MethodBytecode methodBytecode1 = (MethodBytecode) iterator.next();
                            if (this.matchesContainedIn(removeMethodCallsHandler, methodBytecode1)) {
                                removeMethodCallsHandler.includeMethodCall(abstractMethodInfo, methodBytecode1, "inclusion parameter '" + this.parameterText + "'");
                            }
                        }
                    }
                }
            }
        }
    }

    public int compareSpecificity(ASTRenameFilterParameter renameFilterParameter1) {
        if (this.specificityScore < renameFilterParameter1.specificityScore) {
            return -1;
        }
        return this.specificityScore == renameFilterParameter1.specificityScore ? 0 : 1;
    }

    public void buildClassAccessFlags() {
        Iterator iterator = this.classModifiers.keySet().iterator();
        if (iterator.hasNext()) {
            this.classAccessFlags = new AccessFlagsSpec(1);
        }

        while (iterator.hasNext()) {
            boolean flag = false;
            String text = (String) iterator.next();
            if (text.startsWith("!")) {
                text = text.substring(1);
                flag = true;
            }

            if (flag) {
                if (text.equals("public")) {
                    this.classAccessFlags.forbidPublic();
                } else if (text.equals("package")) {
                    this.classAccessFlags.forbidPackage();
                } else if (text.equals("final")) {
                    this.classAccessFlags.forbidFinal();
                } else if (text.equals("interface")) {
                    this.classAccessFlags.forbidInterface();
                } else if (text.equals("abstract")) {
                    this.classAccessFlags.forbidAbstract();
                } else if (text.equals("synthetic")) {
                    this.classAccessFlags.forbidSynthetic();
                } else if (text.equals("enum")) {
                    this.classAccessFlags.forbidEnum();
                } else if (text.equals("annotation")) {
                    this.classAccessFlags.forbidAnnotation();
                }
            } else if (text.equals("public")) {
                this.classAccessFlags.requirePublic();
            } else if (text.equals("package")) {
                this.classAccessFlags.requirePackage();
            } else if (text.equals("final")) {
                this.classAccessFlags.requireFinal();
            } else if (text.equals("interface")) {
                this.classAccessFlags.requireInterface();
            } else if (text.equals("abstract")) {
                this.classAccessFlags.requireAbstract();
            } else if (text.equals("synthetic")) {
                this.classAccessFlags.requireSynthetic();
            } else if (text.equals("enum")) {
                this.classAccessFlags.requireEnum();
            } else if (text.equals("annotation")) {
                this.classAccessFlags.requireAnnotation();
            }
        }

        this.memberAccessFlags = buildMemberAccessFlags(this.memberModifiers, this.specifierKind);
    }

    public void excludeIntegerEncryptionMethods(IntegerEncryptionExclusions integerEncryptionExclusions,
            Enumeration enumeration, Set set1) throws ZKMException, IOException {
        while (enumeration.hasMoreElements()) {
            MethodInfo methodInfo1 = (MethodInfo) enumeration.nextElement();
            if (this.matchesMethod(integerEncryptionExclusions, methodInfo1)) {
                ProgramClass programClass1 = methodInfo1.getOwnerProgramClass();
                String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass1);
                String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
                if (this.matchesClass(programClass1, set1, classMatchName, classSimpleMatchName, integerEncryptionExclusions)) {
                    integerEncryptionExclusions.excludeMethod(methodInfo1, "exclusion parameter '" + this.parameterText + "'");
                }
            }
        }
    }

    public void applyLongEncryptionExclusion(LongEncryptionExclusionHandler longEncryptionExclusionHandler) throws ZKMException, IOException {
        Set set1 = null;
        if (this.hasReferencingAnnotation()) {
            boolean flag = HiddenOptionFlags.MATCH_ORIGINAL_NAMES
                    && (
                    longEncryptionExclusionHandler.hasOriginalNameCaches()
                            || longEncryptionExclusionHandler.isHierarchySealed()
                            || longEncryptionExclusionHandler.isHierarchyMarked()
            );
            set1 = this.findAnnotationReferencingClasses(longEncryptionExclusionHandler.getCandidateClasses(), flag);
        }

        switch (this.specifierKind) {
            case 2:
                this.excludeLongEncryptionClasses(longEncryptionExclusionHandler, longEncryptionExclusionHandler.getIncludedClasses(), set1);
                break;
            case 3:
                if (this.fieldSpecifier.isLiteralName() && longEncryptionExclusionHandler.canUseFieldNameIndex()) {
                    Enumeration enumeration1 = longEncryptionExclusionHandler.findClassesDeclaringField(this.fieldSpecifier.getSpecText());
                    if (enumeration1 != null) {
                        while (enumeration1.hasMoreElements()) {
                            ProgramClass programClass2 = (ProgramClass) enumeration1.nextElement();
                            String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass2);
                            String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass2);
                            if (this.matchesClass(programClass2, set1, classMatchName, classSimpleMatchName, longEncryptionExclusionHandler)) {
                                ArrayEnumeration arrayEnumeration1 = programClass2.enumerateFields();

                                while (arrayEnumeration1.hasMoreElements()) {
                                    FieldInfo fieldInfo = (FieldInfo) arrayEnumeration1.nextElement();
                                    if (this.matchesField(fieldInfo, longEncryptionExclusionHandler)) {
                                        longEncryptionExclusionHandler.excludeField(fieldInfo, "exclusion parameter '" + this.parameterText + "'");
                                    }
                                }
                            }
                        }
                    }
                } else {
                    this.excludeLongEncryptionFields(longEncryptionExclusionHandler, longEncryptionExclusionHandler.getIncludedFields(), set1);
                }
                break;
            case 4:
                if (this.methodSpecifier.isLiteralName() && longEncryptionExclusionHandler.canUseMethodNameIndex()) {
                    Enumeration enumeration = longEncryptionExclusionHandler.findClassesDeclaringMethod(this.methodSpecifier.getSpecText());
                    if (enumeration != null) {
                        while (enumeration.hasMoreElements()) {
                            ProgramClass programClass1 = (ProgramClass) enumeration.nextElement();
                            String classMatchName2 = AbstractExclusionSpec.getClassMatchName(programClass1);
                            String classSimpleMatchName2 = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
                            if (this.matchesClass(programClass1, set1, classMatchName2, classSimpleMatchName2, longEncryptionExclusionHandler)) {
                                ArrayEnumeration arrayEnumeration = programClass1.enumerateMethods();

                                while (arrayEnumeration.hasMoreElements()) {
                                    MethodInfo methodInfo1 = (MethodInfo) arrayEnumeration.nextElement();
                                    if (this.matchesMethod(longEncryptionExclusionHandler, methodInfo1)) {
                                        longEncryptionExclusionHandler.excludeMethod(methodInfo1, "exclusion parameter '" + this.parameterText + "'");
                                    }
                                }
                            }
                        }
                    }
                } else {
                    this.excludeLongEncryptionMethods(longEncryptionExclusionHandler, longEncryptionExclusionHandler.getIncludedMethods(), set1);
                }
        }
    }

    public void warnTrimPackageExclusion() {
        this.warnPackageExclusionIgnored();
    }

    public void applyNameExclusion(NameExclusionSet nameExclusionSet) throws ZKMException, IOException {
        if (this.enabled) {
            Set set1 = null;
            int value;
            if (this.hasReferencingAnnotation()) {
                boolean flag = HiddenOptionFlags.MATCH_ORIGINAL_NAMES
                        && (nameExclusionSet.hasOriginalNameCaches() || nameExclusionSet.isHierarchySealed() || nameExclusionSet.isHierarchyMarked());
                set1 = this.findAnnotationReferencingClasses(nameExclusionSet.getInputClassFiles(), flag);
                value = this.specifierKind;
            } else {
                value = this.specifierKind;
            }

            switch (value) {
                case 0:
                    Enumeration enumeration3 = nameExclusionSet.getIncludedModules();

                    while (enumeration3.hasMoreElements()) {
                        ModuleInfoClass moduleInfoClass = (ModuleInfoClass) enumeration3.nextElement();
                        if (this.matchesModule(moduleInfoClass)) {
                            nameExclusionSet.excludeModule(moduleInfoClass, "exclusion parameter '" + this.parameterText + "'");
                        }
                    }
                    break;
                case 1:
                    Enumeration enumeration = nameExclusionSet.getIncludedPackages();

                    while (enumeration.hasMoreElements()) {
                        String text = (String) enumeration.nextElement();
                        if (this.matchesPackageName(text)) {
                            nameExclusionSet.excludePackage(text, "exclusion parameter '" + this.parameterText + "'");
                        }
                    }
                    break;
                case 2:
                    if (this.classNamePattern == null
                            || !this.classNamePattern.isLiteralName()
                            || this.packagePattern != null && !this.packagePattern.isLiteralName()) {
                        if (!this.hasCaretTag() && !this.isClassPlusSpec() && !this.hasLinkClassName()) {
                            this.excludeNameClasses(nameExclusionSet, nameExclusionSet.getIncludedClasses(), set1);
                        } else {
                            this.excludeNameClasses(nameExclusionSet, nameExclusionSet.getCandidateClasses(), set1);
                        }
                    } else {
                        ProgramClass programClass4 = this.findLiteralClass();
                        if (programClass4 != null) {
                            this.excludeNameClass(nameExclusionSet, programClass4, set1);
                        }
                    }
                    break;
                case 3:
                    if (this.classNamePattern == null
                            || !this.classNamePattern.isLiteralName()
                            || this.packagePattern != null && !this.packagePattern.isLiteralName()) {
                        if (this.fieldSpecifier.isLiteralName() && nameExclusionSet.canUseFieldNameIndex()) {
                            Enumeration enumeration2 = nameExclusionSet.findClassesDeclaringField(this.fieldSpecifier.getSpecText());
                            if (enumeration2 != null) {
                                while (enumeration2.hasMoreElements()) {
                                    ProgramClass programClass5 = (ProgramClass) enumeration2.nextElement();
                                    String packagePath = programClass5.getPackagePath();
                                    String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass5);
                                    String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass5);
                                    if (this.matchesClass(programClass5, set1, classMatchName, classSimpleMatchName, nameExclusionSet)) {
                                        ArrayEnumeration arrayEnumeration1 = programClass5.enumerateFields();

                                        while (arrayEnumeration1.hasMoreElements()) {
                                            FieldInfo fieldInfo = (FieldInfo) arrayEnumeration1.nextElement();
                                            if (this.matchesField(fieldInfo, nameExclusionSet)) {
                                                nameExclusionSet.excludeField(fieldInfo, "exclusion parameter '" + this.parameterText + "'");
                                                this.excludePackageIfCaret(nameExclusionSet, packagePath);
                                                this.excludeClassIfCaret(nameExclusionSet, programClass5);
                                            }
                                        }
                                    }
                                }
                            }
                        } else if (this.hasCaretTag()) {
                            this.excludeNameFields(nameExclusionSet, nameExclusionSet.getCandidateFields(), set1);
                        } else {
                            this.excludeNameFields(nameExclusionSet, nameExclusionSet.getIncludedFields(), set1);
                        }
                    } else {
                        ProgramClass programClass3 = this.findLiteralClass();
                        if (programClass3 != null) {
                            this.excludeNameFields(nameExclusionSet, programClass3.enumerateFields(), set1);
                        }
                    }
                    break;
                case 4:
                    if (this.classNamePattern == null
                            || !this.classNamePattern.isLiteralName()
                            || this.packagePattern != null && !this.packagePattern.isLiteralName()) {
                        if (this.hasLinkMethodSignature()) {
                            this.excludeNameMethods(nameExclusionSet, nameExclusionSet.getCandidateMethods(), set1);
                        } else if (this.methodSpecifier.isLiteralName() && nameExclusionSet.canUseMethodNameIndex()) {
                            Enumeration enumeration1 = nameExclusionSet.findClassesDeclaringMethod(this.methodSpecifier.getSpecText());
                            if (enumeration1 != null) {
                                while (enumeration1.hasMoreElements()) {
                                    ProgramClass programClass2 = (ProgramClass) enumeration1.nextElement();
                                    String packagePath2 = programClass2.getPackagePath();
                                    String classMatchName2 = AbstractExclusionSpec.getClassMatchName(programClass2);
                                    String classSimpleMatchName2 = AbstractExclusionSpec.getClassSimpleMatchName(programClass2);
                                    if (this.matchesClass(programClass2, set1, classMatchName2, classSimpleMatchName2, nameExclusionSet)) {
                                        ArrayEnumeration arrayEnumeration = programClass2.enumerateMethods();

                                        while (arrayEnumeration.hasMoreElements()) {
                                            MethodInfo methodInfo1 = (MethodInfo) arrayEnumeration.nextElement();
                                            if (this.matchesMethod(nameExclusionSet, methodInfo1)) {
                                                nameExclusionSet.excludeMethod(methodInfo1, "exclusion parameter '" + this.parameterText + "'");
                                                this.excludePackageIfCaret(nameExclusionSet, packagePath2);
                                                this.excludeClassIfCaret(nameExclusionSet, programClass2);
                                                if (this.plusSignatureClasses) {
                                                    this.excludeSignatureClasses(nameExclusionSet, methodInfo1);
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        } else if (!this.hasCaretTag() && !this.hasPlusSignatureClasses()) {
                            this.excludeNameMethods(nameExclusionSet, nameExclusionSet.getIncludedMethods(), set1);
                        } else {
                            this.excludeNameMethods(nameExclusionSet, nameExclusionSet.getCandidateMethods(), set1);
                        }
                    } else {
                        ProgramClass programClass1 = this.findLiteralClass();
                        if (programClass1 != null) {
                            this.excludeNameMethods(nameExclusionSet, programClass1.enumerateMethods(), set1);
                        }
                    }
            }
        }
    }

    public final boolean matchesExtendsClause(ClassFileBase classFileBase,
            ClassHierarchyQuery classHierarchyQuery) throws ZKMException, IOException {
        boolean subclassByOriginalName;
        if (this.extendsClassName != null) {
            try {
                if (classFileBase.isGenerated()) {
                    return this.extendsClassName.equals("java/lang/Object") && this.extendsAnnotation == null;
                }

                if (this.extendsAnnotation != null) {
                    if (HiddenOptionFlags.MATCH_ORIGINAL_NAMES && classHierarchyQuery.hasOriginalNameCaches()) {
                        subclassByOriginalName = classHierarchyQuery.extendsAnnotatedClassByOriginalName(
                                classFileBase.getOriginalClassName(), this.extendsClassName, this.extendsAnnotation
                        );
                    } else {
                        subclassByOriginalName = classHierarchyQuery.extendsAnnotatedClass(classFileBase.getClassName(), this.extendsClassName, this.extendsAnnotation);
                    }
                } else if (HiddenOptionFlags.MATCH_ORIGINAL_NAMES && classHierarchyQuery.hasOriginalNameCaches()) {
                    subclassByOriginalName = classHierarchyQuery.isSubclassByOriginalName(classFileBase.getOriginalClassName(), this.extendsClassName);
                } else {
                    subclassByOriginalName = classHierarchyQuery.isSubclass(classFileBase.getClassName(), this.extendsClassName);
                }
            } catch (ZKMClassNotFoundException zkmClassNotFoundException) {
                this.scriptEnvironment
                        .logWarning(
                                "Error while executing \""
                                        + this.getStatementName()
                                        + "\" statement at line "
                                        + this.getLineNumber()
                                        + " while analysing '"
                                        + this.parameterText
                                        + "' : class '"
                                        + ZKMUtils.slashesToDots(zkmClassNotFoundException.getClassName())
                                        + "' not found. (C)"
                        );
                subclassByOriginalName = false;
            } catch (ClassFileLoadException classFileLoadException) {
                this.scriptEnvironment
                        .logWarning(
                                "Error while executing \""
                                        + this.getStatementName()
                                        + "\" statement at line "
                                        + this.getLineNumber()
                                        + " while analysing '"
                                        + this.parameterText
                                        + "' : "
                                        + classFileLoadException.getMessage()
                                        + " (C)"
                        );
                subclassByOriginalName = false;
            }
        } else {
            subclassByOriginalName = true;
        }

        return (subclassByOriginalName || !this.scriptEnvironment.isProGuardMappingInputEnabled() || classFileBase.isGenerated() || HiddenOptionFlags.MATCH_UNRESOLVED_SUPERTYPES)
                && (subclassByOriginalName || !HiddenOptionFlags.SKIP_SUPERTYPE_MATCHING)
                ? subclassByOriginalName
                : this.matchesExtendsAsInterface(classFileBase, classHierarchyQuery);
    }

    public boolean matchesMethodSpec(ClassHierarchyQuery classHierarchyQuery, ClassFileBase classFileBase, String text,
            String text2) throws ZKMException, IOException {
        Object set = null;
        String packagePath = classFileBase.getPackagePath();
        String simpleName = classFileBase.getSimpleName();
        if (this.matchesClass(classFileBase, (Set)set, packagePath, simpleName, classHierarchyQuery)) {
            return this.isClassPlusSpec() ? true : this.methodSpecifier.matchesName(text) && matchesArgs(text2, this.argsPattern);
        }
        return false;
    }

    public boolean isSynchronizedRequired() {
        return this.memberAccessFlags.isSynchronizedRequired();
    }

    public final boolean matchesArchivePath(ClassFileBase classFileBase) {
        if (this.archivePathPattern != null) {
            Enumeration enumeration = classFileBase.enumerateInputLocations();

            while (enumeration.hasMoreElements()) {
                String archivePath = ((InputFileLocation) enumeration.nextElement()).getArchivePath();
                if (archivePath != null) {
                    if (this.archivePathPattern.length() > 0) {
                        archivePath = archivePath.replace('\\', '/');
                        if (!ZKMFileUtils.caseSensitiveFileSystem) {
                            archivePath = archivePath.toLowerCase();
                        }

                        String text = "*" + this.archivePathPattern;
                        if (ZKMStringUtils.matchesWildcard(archivePath, text)) {
                            return true;
                        }
                    }
                } else if (this.archivePathPattern.length() == 0) {
                    return true;
                }
            }

            return false;
        }
        return true;
    }

    public Set findAnnotationReferencingClasses(Enumeration enumeration, boolean flag) {
        HashSet hashSet = ZKMUtils.createHashSet();

        while (enumeration.hasMoreElements()) {
            Iterator iterator = ((ClassFileBase) enumeration.nextElement())
                    .collectAnnotationValues(this.referencingAnnotation, this.referencingAnnotationComponent, flag)
                    .iterator();

            while (iterator.hasNext()) {
                ProgramClass programClass1 = ClassHierarchyNode.findProgramClass((String) iterator.next());
                if (programClass1 != null) {
                    hashSet.add(programClass1);
                }
            }
        }

        return hashSet;
    }

    @Override
    public void execute(Object scriptStatementInfo, Object scriptEnvironment2) throws ZKMException, IOException {
        this.scriptEnvironment = (ScriptEnvironment) scriptEnvironment2;
        this.statementInfo = (ScriptStatementInfo) scriptStatementInfo;
        int count = this.jjtGetNumChildren();

        for (int i = 0; i < count; i++) {
            this.jjtGetChild(i).execute(this, this.scriptEnvironment);
        }

        this.specifierKind = this.computeSpecifierKind();
        this.buildClassAccessFlags();
        this.checkPackagePattern();
        this.checkClassNamePattern();
        this.specificityScore = this.computeSpecificityScore();
        this.parameterText = this.toScriptText();
        this.checkPlusTagUsage();
        this.validateModifiers();
    }

    public void setArchivePathPattern(String text) {
        if (text != null) {
            this.archivePathPattern = text.replace('\\', '/');
            if (!ZKMFileUtils.caseSensitiveFileSystem && !this.archivePathPattern.equals(this.archivePathPattern.toLowerCase())) {
                this.scriptEnvironment
                        .logMessage(
                                "\""
                                        + this.archivePathPattern
                                        + "\" converted to \""
                                        + this.archivePathPattern.toLowerCase()
                                        + "\" in \""
                                        + this.getStatementName()
                                        + "\" statement at line "
                                        + this.getLineNumber()
                                        + " because file system \""
                                        + ZKMFileUtils.OS_NAME
                                        + "\" is case insensitive.",
                                true
                        );
                this.archivePathPattern = this.archivePathPattern.toLowerCase();
            }
        }
    }

    public void setParameterAnnotations(ASTComplexAnnotationSpecifier[] complexAnnotationSpecifiers) {
        this.parameterAnnotations = complexAnnotationSpecifiers;
    }

    public void setArgsPattern(MethodArgsPattern methodArgsPattern1) {
        this.argsPattern = methodArgsPattern1;
    }

    public final String toScriptText() {
        com.zelix.klassmaster.script.parser.ast.ASTRenameFilterParameter renameFilterParameter2 = null;
        int flowPredicate = ZKMScriptSimpleNode.getFlowPredicate();
        StringBuilder stringBuilder = new StringBuilder();
        int value = flowPredicate;
        ASTRenameFilterParameter renameFilterParameter1 = this;
        if (value == 0) {
            if (this.containedInClause != null) {
                stringBuilder.append(this.containedInClause.toScriptText());
                stringBuilder.append(' ');
            }

            renameFilterParameter1 = this;
        }

        if (value == 0) {
            if (renameFilterParameter1.classAnnotation != null) {
                stringBuilder.append(this.classAnnotation.getSpecText());
                stringBuilder.append(' ');
            }

            renameFilterParameter1 = this;
        }

        label231:
        if (value == 0) {
            if (renameFilterParameter1.classAccessFlags != null) {
                renameFilterParameter1 = this;
                if (value != 0) {
                    break label231;
                }

                if (this.classAccessFlags.isPackageRequired()) {
                    stringBuilder.append("package ");
                }
            }

            renameFilterParameter1 = this;
        }

        label224:
        if (value == 0) {
            if (renameFilterParameter1.classAccessFlags != null) {
                renameFilterParameter1 = this;
                if (value != 0) {
                    break label224;
                }

                if (this.classAccessFlags.isPackageForbidden()) {
                    stringBuilder.append("!package ");
                }
            }

            renameFilterParameter1 = this;
        }

        label244:
        {
            label237:
            {
                if (value == 0) {
                    if (!renameFilterParameter1.standaloneAnnotation) {
                        String text;
                        label210:
                        {
                            ASTRenameFilterParameter renameFilterParameter3 = this;
                            if (value == 0) {
                                if (this.classAccessFlags == null) {
                                    text = "";
                                    break label210;
                                }

                                renameFilterParameter3 = this;
                            }

                            text = renameFilterParameter3.classAccessFlags.toSpecString();
                        }

                        stringBuilder.append(text);
                        renameFilterParameter2 = this;
                        if (value == 0) {
                            if (this.referencingAnnotation != null) {
                                stringBuilder.append('@');
                                stringBuilder.append(toDottedName(this.referencingAnnotation));
                                stringBuilder.append('(');
                                stringBuilder.append(this.referencingAnnotationComponent);
                                stringBuilder.append('=');
                            }

                            renameFilterParameter2 = this;
                        }

                        if (value == 0) {
                            if (renameFilterParameter2.archivePathPattern != null) {
                                stringBuilder.append("\"");
                                stringBuilder.append(this.archivePathPattern);
                                stringBuilder.append("\"");
                                stringBuilder.append("!");
                            }

                            renameFilterParameter2 = this;
                        }

                        if (value == 0) {
                            if (renameFilterParameter2.packagePattern != null) {
                                stringBuilder.append(this.packagePattern.getSpecText());
                            }

                            renameFilterParameter2 = this;
                        }

                        label200:
                        {
                            label240:
                            {
                                if (value == 0) {
                                    if (renameFilterParameter2.linkClassName != null) {
                                        stringBuilder.append(this.linkClassName);
                                        if (value == 0) {
                                            break label240;
                                        }
                                    }

                                    renameFilterParameter2 = this;
                                }

                                if (value != 0) {
                                    break label200;
                                }

                                if (renameFilterParameter2.classNamePattern != null) {
                                    stringBuilder.append(this.classNamePattern.getSpecText());
                                }
                            }

                            renameFilterParameter2 = this;
                        }

                        if (value == 0) {
                            if (renameFilterParameter2.referencingAnnotation != null) {
                                stringBuilder.append(')');
                            }

                            renameFilterParameter2 = this;
                        }

                        if (value == 0) {
                            if (renameFilterParameter2.containingClause != null) {
                                stringBuilder.append(' ' + this.containingClause.toScriptText());
                            }

                            renameFilterParameter2 = this;
                        }

                        if (value == 0) {
                            if (renameFilterParameter2.extendsClassName != null && value == 0) {
                                stringBuilder.append(" extends ");
                                if (this.extendsAnnotation != null) {
                                    stringBuilder.append(this.extendsAnnotation.getSpecText());
                                    stringBuilder.append(" ");
                                }

                                stringBuilder.append(toDottedName(this.extendsClassName));
                            }

                            renameFilterParameter2 = this;
                        }

                        if (value != 0) {
                            break label244;
                        }

                        if (renameFilterParameter2.implementsNames.size() <= 0) {
                            break label237;
                        }

                        stringBuilder.append(" implements ");
                        int index = 0;

                        while (index < this.implementsNames.size()) {
                            if (value != 0) {
                                break label237;
                            }

                            if (this.implementsAnnotations.get(index) != null) {
                                stringBuilder.append(((ASTComplexAnnotationSpecifier) this.implementsAnnotations.get(index)).getSpecText());
                                stringBuilder.append(" ");
                            }

                            stringBuilder.append(toDottedName((String) this.implementsNames.get(index)));
                            if (value == 0) {
                                if (index < this.implementsNames.size() - 1) {
                                    stringBuilder.append(", ");
                                }

                                index++;
                            }

                            if (value != 0) {
                                break;
                            }
                        }

                        if (value == 0) {
                            break label237;
                        }
                    }

                    if (value != 0) {
                        break label237;
                    }

                    stringBuilder.append('@');
                    renameFilterParameter1 = this;
                }

                if (renameFilterParameter1.packagePattern != null) {
                    stringBuilder.append(this.packagePattern.getSpecText());
                }

                stringBuilder.append(this.classNamePattern.getSpecText());
            }

            renameFilterParameter2 = this;
        }

        if (value == 0) {
            if (renameFilterParameter2.linkPackageNames.size() > 0) {
                stringBuilder.append(" search ");
                int bc = 0;
                flowPredicate = 0;

                for (ArrayList arrayList = this.linkPackageNames; flowPredicate < arrayList.size(); arrayList = this.linkPackageNames) {
                    stringBuilder.append(((String) this.linkPackageNames.get(bc)).replace('/', '.'));
                    if (value == 0) {
                        if (bc < this.linkPackageNames.size() - 1) {
                            stringBuilder.append(", ");
                        }

                        bc++;
                    }

                    if (value != 0) {
                        break;
                    }

                    flowPredicate = bc;
                }
            }

            renameFilterParameter2 = this;
        }

        label148:
        {
            String text2 = formatMemberSpec(
                    renameFilterParameter2.memberAnnotation,
                    this.memberAccessFlags,
                    this.fieldType,
                    this.fieldSpecifier,
                    this.linkMethodSignature,
                    this.methodSpecifier,
                    this.argsPattern,
                    this.parameterAnnotations,
                    this.throwsTypes,
                    this.plusSignatureClasses
            );
            if (value == 0) {
                if (text2.length() <= 0) {
                    break label148;
                }

                stringBuilder.append(' ');
            }

            stringBuilder.append(text2);
        }

        if (this.moduleSpecifier != null) {
            stringBuilder.append(this.moduleSpecifier.getSpecText());
        }

        return stringBuilder.toString();
    }

    public boolean isNativeRequired() {
        return this.memberAccessFlags.isNativeRequired();
    }

    public boolean matchesClass(ClassFileBase classFileBase, Set set1, String text, String text2,
            ClassHierarchyQuery classHierarchyQuery) throws ZKMException, IOException {
        if (set1 != null && !set1.contains(classFileBase)) {
            return false;
        } else if (!this.matchesClassName(text2)) {
            return false;
        } else if (!this.matchesPackageName(text)) {
            return false;
        } else if (!matchesAccessFlags(classFileBase.getAccessFlags(), this.classAccessFlags)) {
            return false;
        } else if (!this.matchesArchivePath(classFileBase)) {
            return false;
        } else if (!this.matchesContainingClause(classFileBase, classHierarchyQuery)) {
            return false;
        } else if (!this.matchesExtendsClause(classFileBase, classHierarchyQuery)) {
            return false;
        } else {
            return !this.matchesImplementsClause(classFileBase, classHierarchyQuery) ? false : this.matchesClassAnnotation(classFileBase, classHierarchyQuery);
        }
    }

    public boolean matchesCaretClassName(String text) {
        return this.classNamePattern != null && this.classNamePattern.hasCaretTag() ? this.classNamePattern.matchesName(text) : false;
    }

    public void unexcludeReflectionFields(ReflectionAccessMatcher reflectionAccessMatcher, Enumeration enumeration,
            Set set1) throws ZKMException, IOException {
        while (enumeration.hasMoreElements()) {
            FieldInfo fieldInfo = (FieldInfo) enumeration.nextElement();
            if (this.matchesField(fieldInfo, reflectionAccessMatcher)) {
                ProgramClass programClass1 = fieldInfo.getProgramClass();
                String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass1);
                String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
                if (this.matchesClass(programClass1, set1, classMatchName, classSimpleMatchName, reflectionAccessMatcher)) {
                    reflectionAccessMatcher.markFieldNotAccessed(fieldInfo, "unexclusion parameter '" + this.parameterText + "'");
                    this.unexcludeClassIfCaret(reflectionAccessMatcher, programClass1);
                }
            }
        }
    }

    public boolean isVolatileRequired() {
        return this.memberAccessFlags.isVolatileRequired();
    }

    public void unexcludeStringEncryptionClasses(StringEncryptionExclusionSpec stringEncryptionExclusionSpec,
            Enumeration enumeration, Set set1) throws ZKMException, IOException {
        while (enumeration.hasMoreElements()) {
            ProgramClass programClass1 = (ProgramClass) enumeration.nextElement();
            String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass1);
            String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
            if (this.matchesClass(programClass1, set1, classMatchName, classSimpleMatchName, stringEncryptionExclusionSpec)) {
                stringEncryptionExclusionSpec.unexcludeClass(programClass1, "unexclusion parameter '" + this.parameterText + "'");
            }
        }
    }

    public void excludeTrimClasses(TrimProcessor trimProcessor1, Enumeration enumeration,
            Set set1) throws ZKMException, IOException {
        while (enumeration.hasMoreElements()) {
            ProgramClass programClass1 = (ProgramClass) enumeration.nextElement();
            this.excludeTrimClass(trimProcessor1, programClass1, set1);
        }
    }

    public void unexcludeTrimMembers(TrimProcessor trimProcessor1,
            ProgramClass programClass1) throws ZKMException, IOException {
        FieldInfo[] fieldInfos = programClass1.getFieldInfos();

        for (int i = 0; i < fieldInfos.length; i++) {
            trimProcessor1.unmatchField(fieldInfos[i], "unexclusion parameter '" + this.parameterText + "'");
        }

        MethodInfo[] methodInfos = programClass1.getMethodInfos();

        for (int i = 0; i < methodInfos.length; i++) {
            MethodInfo methodInfo1 = methodInfos[i];
            trimProcessor1.unmatchMethod(methodInfo1, "unexclusion parameter '" + this.parameterText + "'");
        }
    }

    public void applyStringEncryptionExclusion(StringEncryptionExclusionSpec stringEncryptionExclusionSpec) throws ZKMException, IOException {
        Set set1 = null;
        if (this.hasReferencingAnnotation()) {
            boolean flag = HiddenOptionFlags.MATCH_ORIGINAL_NAMES
                    && (
                    stringEncryptionExclusionSpec.hasOriginalNameCaches()
                            || stringEncryptionExclusionSpec.isHierarchySealed()
                            || stringEncryptionExclusionSpec.isHierarchyMarked()
            );
            set1 = this.findAnnotationReferencingClasses(stringEncryptionExclusionSpec.getCandidateClasses(), flag);
        }

        switch (this.specifierKind) {
            case 2:
                this.excludeStringEncryptionClasses(stringEncryptionExclusionSpec, stringEncryptionExclusionSpec.getIncludedClasses(), set1);
                break;
            case 3:
                if (this.fieldSpecifier.isLiteralName() && stringEncryptionExclusionSpec.canUseFieldNameIndex()) {
                    Enumeration enumeration1 = stringEncryptionExclusionSpec.findClassesDeclaringField(this.fieldSpecifier.getSpecText());
                    if (enumeration1 != null) {
                        while (enumeration1.hasMoreElements()) {
                            ProgramClass programClass2 = (ProgramClass) enumeration1.nextElement();
                            String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass2);
                            String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass2);
                            if (this.matchesClass(programClass2, set1, classMatchName, classSimpleMatchName, stringEncryptionExclusionSpec)) {
                                ArrayEnumeration arrayEnumeration1 = programClass2.enumerateFields();

                                while (arrayEnumeration1.hasMoreElements()) {
                                    FieldInfo fieldInfo = (FieldInfo) arrayEnumeration1.nextElement();
                                    if (this.matchesField(fieldInfo, stringEncryptionExclusionSpec)) {
                                        stringEncryptionExclusionSpec.excludeField(fieldInfo, "exclusion parameter '" + this.parameterText + "'");
                                    }
                                }
                            }
                        }
                    }
                } else {
                    this.excludeStringEncryptionFields(stringEncryptionExclusionSpec, stringEncryptionExclusionSpec.getIncludedFields(), set1);
                }
                break;
            case 4:
                if (this.methodSpecifier.isLiteralName() && stringEncryptionExclusionSpec.canUseMethodNameIndex()) {
                    Enumeration enumeration = stringEncryptionExclusionSpec.findClassesDeclaringMethod(this.methodSpecifier.getSpecText());
                    if (enumeration != null) {
                        while (enumeration.hasMoreElements()) {
                            ProgramClass programClass1 = (ProgramClass) enumeration.nextElement();
                            String classMatchName2 = AbstractExclusionSpec.getClassMatchName(programClass1);
                            String classSimpleMatchName2 = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
                            if (this.matchesClass(programClass1, set1, classMatchName2, classSimpleMatchName2, stringEncryptionExclusionSpec)) {
                                ArrayEnumeration arrayEnumeration = programClass1.enumerateMethods();

                                while (arrayEnumeration.hasMoreElements()) {
                                    MethodInfo methodInfo1 = (MethodInfo) arrayEnumeration.nextElement();
                                    if (this.matchesMethod(stringEncryptionExclusionSpec, methodInfo1)) {
                                        stringEncryptionExclusionSpec.excludeMethod(methodInfo1, "exclusion parameter '" + this.parameterText + "'");
                                    }
                                }
                            }
                        }
                    }
                } else {
                    this.excludeStringEncryptionMethods(stringEncryptionExclusionSpec, stringEncryptionExclusionSpec.getIncludedMethods(), set1);
                }
        }
    }

    public void excludeLongEncryptionMethods(LongEncryptionExclusionHandler longEncryptionExclusionHandler,
            Enumeration enumeration, Set set1) throws ZKMException, IOException {
        while (enumeration.hasMoreElements()) {
            MethodInfo methodInfo1 = (MethodInfo) enumeration.nextElement();
            if (this.matchesMethod(longEncryptionExclusionHandler, methodInfo1)) {
                ProgramClass programClass1 = methodInfo1.getOwnerProgramClass();
                String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass1);
                String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
                if (this.matchesClass(programClass1, set1, classMatchName, classSimpleMatchName, longEncryptionExclusionHandler)) {
                    longEncryptionExclusionHandler.excludeMethod(methodInfo1, "exclusion parameter '" + this.parameterText + "'");
                }
            }
        }
    }

    public void excludeExceptionClasses(ExceptionObfuscationExclusions exceptionObfuscationExclusions,
            Enumeration enumeration, Set set1) throws ZKMException, IOException {
        while (enumeration.hasMoreElements()) {
            ProgramClass programClass1 = (ProgramClass) enumeration.nextElement();
            String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass1);
            String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
            if (this.matchesClass(programClass1, set1, classMatchName, classSimpleMatchName, exceptionObfuscationExclusions)) {
                exceptionObfuscationExclusions.excludeClass(programClass1, "exclusion parameter '" + this.parameterText + "'");
            }
        }
    }

    public void excludeNameFields(NameExclusionSet nameExclusionSet, Enumeration enumeration,
            Set set1) throws ZKMException, IOException {
        while (enumeration.hasMoreElements()) {
            FieldInfo fieldInfo = (FieldInfo) enumeration.nextElement();
            if (this.matchesField(fieldInfo, nameExclusionSet)) {
                ProgramClass programClass1 = fieldInfo.getProgramClass();
                String packagePath = programClass1.getPackagePath();
                String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass1);
                String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
                if (this.matchesClass(programClass1, set1, classMatchName, classSimpleMatchName, nameExclusionSet)) {
                    nameExclusionSet.excludeField(fieldInfo, "exclusion parameter '" + this.parameterText + "'");
                    this.excludePackageIfCaret(nameExclusionSet, packagePath);
                    this.excludeClassIfCaret(nameExclusionSet, programClass1);
                }
            }
        }
    }

    public List getPackageSegments() {
        return this.packagePattern != null ? this.packagePattern.getNameSegments() : new ArrayList();
    }

    public void applyReflectionUnexclusion(ReflectionAccessMatcher reflectionAccessMatcher) throws ZKMException, IOException {
        if (this.enabled) {
            Set set1 = null;
            if (this.hasReferencingAnnotation()) {
                boolean flag = HiddenOptionFlags.MATCH_ORIGINAL_NAMES
                        && (
                        reflectionAccessMatcher.hasOriginalNameCaches() || reflectionAccessMatcher.isHierarchySealed() || reflectionAccessMatcher.isHierarchyMarked()
                );
                set1 = this.findAnnotationReferencingClasses(reflectionAccessMatcher.getCandidateClasses(), flag);
            }

            switch (this.specifierKind) {
                case 2:
                    if (!this.hasCaretTag() && !this.isClassPlusSpec()) {
                        this.unexcludeReflectionClasses(reflectionAccessMatcher, reflectionAccessMatcher.getExcludedClasses(), set1);
                    } else {
                        this.unexcludeReflectionClasses(reflectionAccessMatcher, reflectionAccessMatcher.getCandidateClasses(), set1);
                    }
                    break;
                case 3:
                    if (this.fieldSpecifier.isLiteralName() && reflectionAccessMatcher.canUseFieldNameIndex()) {
                        Enumeration enumeration1 = reflectionAccessMatcher.findClassesDeclaringField(this.fieldSpecifier.getSpecText());
                        if (enumeration1 != null) {
                            while (enumeration1.hasMoreElements()) {
                                ProgramClass programClass2 = (ProgramClass) enumeration1.nextElement();
                                String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass2);
                                String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass2);
                                if (this.matchesClass(programClass2, set1, classMatchName, classSimpleMatchName, reflectionAccessMatcher)) {
                                    ArrayEnumeration arrayEnumeration1 = programClass2.enumerateFields();

                                    while (arrayEnumeration1.hasMoreElements()) {
                                        FieldInfo fieldInfo = (FieldInfo) arrayEnumeration1.nextElement();
                                        if (this.matchesField(fieldInfo, reflectionAccessMatcher)) {
                                            reflectionAccessMatcher.markFieldNotAccessed(fieldInfo, "unexclusion parameter '" + this.parameterText + "'");
                                            this.unexcludeClassIfCaret(reflectionAccessMatcher, programClass2);
                                        }
                                    }
                                }
                            }
                        }
                    } else if (this.hasCaretTag()) {
                        this.unexcludeReflectionFields(reflectionAccessMatcher, reflectionAccessMatcher.getCandidateFields(), set1);
                    } else {
                        this.unexcludeReflectionFields(reflectionAccessMatcher, reflectionAccessMatcher.getExcludedFields(), set1);
                    }
                    break;
                case 4:
                    if (this.methodSpecifier.isLiteralName() && reflectionAccessMatcher.canUseMethodNameIndex()) {
                        Enumeration enumeration = reflectionAccessMatcher.findClassesDeclaringMethod(this.methodSpecifier.getSpecText());
                        if (enumeration != null) {
                            while (enumeration.hasMoreElements()) {
                                ProgramClass programClass1 = (ProgramClass) enumeration.nextElement();
                                String classMatchName2 = AbstractExclusionSpec.getClassMatchName(programClass1);
                                String classSimpleMatchName2 = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
                                if (this.matchesClass(programClass1, set1, classMatchName2, classSimpleMatchName2, reflectionAccessMatcher)) {
                                    ArrayEnumeration arrayEnumeration = programClass1.enumerateMethods();

                                    while (arrayEnumeration.hasMoreElements()) {
                                        MethodInfo methodInfo1 = (MethodInfo) arrayEnumeration.nextElement();
                                        if (this.matchesMethod(reflectionAccessMatcher, methodInfo1)) {
                                            reflectionAccessMatcher.markMethodNotAccessed(methodInfo1, "unexclusion parameter '" + this.parameterText + "'");
                                            this.unexcludeClassIfCaret(reflectionAccessMatcher, programClass1);
                                        }
                                    }
                                }
                            }
                        }
                    } else if (this.hasCaretTag()) {
                        this.unexcludeReflectionMethods(reflectionAccessMatcher, reflectionAccessMatcher.getCandidateMethods(), set1);
                    } else {
                        this.unexcludeReflectionMethods(reflectionAccessMatcher, reflectionAccessMatcher.getExcludedMethods(), set1);
                    }
            }
        }
    }

    public void applyReflectionExclusion(ReflectionAccessMatcher reflectionAccessMatcher) throws ZKMException, IOException {
        if (this.enabled) {
            Set set1 = null;
            if (this.hasReferencingAnnotation()) {
                boolean flag = HiddenOptionFlags.MATCH_ORIGINAL_NAMES
                        && (
                        reflectionAccessMatcher.hasOriginalNameCaches() || reflectionAccessMatcher.isHierarchySealed() || reflectionAccessMatcher.isHierarchyMarked()
                );
                set1 = this.findAnnotationReferencingClasses(reflectionAccessMatcher.getCandidateClasses(), flag);
            }

            switch (this.specifierKind) {
                case 2:
                    if (!this.hasCaretTag() && !this.isClassPlusSpec()) {
                        this.excludeReflectionClasses(reflectionAccessMatcher, reflectionAccessMatcher.getIncludedClasses(), set1);
                    } else {
                        this.excludeReflectionClasses(reflectionAccessMatcher, reflectionAccessMatcher.getCandidateClasses(), set1);
                    }
                    break;
                case 3:
                    if (this.fieldSpecifier.isLiteralName() && reflectionAccessMatcher.canUseFieldNameIndex()) {
                        Enumeration enumeration1 = reflectionAccessMatcher.findClassesDeclaringField(this.fieldSpecifier.getSpecText());
                        if (enumeration1 != null) {
                            while (enumeration1.hasMoreElements()) {
                                ProgramClass programClass2 = (ProgramClass) enumeration1.nextElement();
                                String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass2);
                                String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass2);
                                if (this.matchesClass(programClass2, set1, classMatchName, classSimpleMatchName, reflectionAccessMatcher)) {
                                    ArrayEnumeration arrayEnumeration1 = programClass2.enumerateFields();

                                    while (arrayEnumeration1.hasMoreElements()) {
                                        FieldInfo fieldInfo = (FieldInfo) arrayEnumeration1.nextElement();
                                        if (this.matchesField(fieldInfo, reflectionAccessMatcher)) {
                                            reflectionAccessMatcher.markFieldAccessed(fieldInfo, "exclusion parameter '" + this.parameterText + "'");
                                            this.excludeClassIfCaret(reflectionAccessMatcher, programClass2);
                                        }
                                    }
                                }
                            }
                        }
                    } else if (this.hasCaretTag()) {
                        this.excludeReflectionFields(reflectionAccessMatcher, reflectionAccessMatcher.getCandidateFields(), set1);
                    } else {
                        this.excludeReflectionFields(reflectionAccessMatcher, reflectionAccessMatcher.getIncludedFields(), set1);
                    }
                    break;
                case 4:
                    if (this.methodSpecifier.isLiteralName() && reflectionAccessMatcher.canUseMethodNameIndex()) {
                        Enumeration enumeration = reflectionAccessMatcher.findClassesDeclaringMethod(this.methodSpecifier.getSpecText());
                        if (enumeration != null) {
                            while (enumeration.hasMoreElements()) {
                                ProgramClass programClass1 = (ProgramClass) enumeration.nextElement();
                                String classMatchName2 = AbstractExclusionSpec.getClassMatchName(programClass1);
                                String classSimpleMatchName2 = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
                                if (this.matchesClass(programClass1, set1, classMatchName2, classSimpleMatchName2, reflectionAccessMatcher)) {
                                    ArrayEnumeration arrayEnumeration = programClass1.enumerateMethods();

                                    while (arrayEnumeration.hasMoreElements()) {
                                        MethodInfo methodInfo1 = (MethodInfo) arrayEnumeration.nextElement();
                                        if (this.matchesMethod(reflectionAccessMatcher, methodInfo1)) {
                                            reflectionAccessMatcher.markMethodAccessed(methodInfo1, "exclusion parameter '" + this.parameterText + "'");
                                            this.excludeClassIfCaret(reflectionAccessMatcher, programClass1);
                                        }
                                    }
                                }
                            }
                        }
                    } else if (this.hasCaretTag()) {
                        this.excludeReflectionMethods(reflectionAccessMatcher, reflectionAccessMatcher.getCandidateMethods(), set1);
                    } else {
                        this.excludeReflectionMethods(reflectionAccessMatcher, reflectionAccessMatcher.getIncludedMethods(), set1);
                    }
            }
        }
    }

    public void excludeNameMethods(NameExclusionSet nameExclusionSet, Enumeration enumeration,
            Set set1) throws ZKMException, IOException {
        while (enumeration.hasMoreElements()) {
            MethodInfo methodInfo1 = (MethodInfo) enumeration.nextElement();
            if (this.matchesMethod(nameExclusionSet, methodInfo1)) {
                ProgramClass programClass1 = methodInfo1.getOwnerProgramClass();
                String packagePath = programClass1.getPackagePath();
                String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass1);
                String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
                if (this.matchesClass(programClass1, set1, classMatchName, classSimpleMatchName, nameExclusionSet)) {
                    if (this.hasLinkMethodSignature()) {
                        nameExclusionSet.addMethodLink(methodInfo1, this.linkMethodPrefix, null, "exclusion parameter '" + this.parameterText + "'");
                    } else {
                        nameExclusionSet.excludeMethod(methodInfo1, "exclusion parameter '" + this.parameterText + "'");
                        this.excludePackageIfCaret(nameExclusionSet, packagePath);
                        this.excludeClassIfCaret(nameExclusionSet, programClass1);
                        if (this.plusSignatureClasses) {
                            this.excludeSignatureClasses(nameExclusionSet, methodInfo1);
                        }
                    }
                }
            }
        }
    }

    public void unexcludeNameClasses(NameExclusionSet nameExclusionSet, Enumeration enumeration,
            Set set1) throws ZKMException, IOException {
        while (enumeration.hasMoreElements()) {
            ProgramClass programClass1 = (ProgramClass) enumeration.nextElement();
            this.unexcludeNameClass(nameExclusionSet, programClass1, set1);
        }
    }

    public void excludeFlowMethods(FlowObfuscationExclusions flowObfuscationExclusions, Enumeration enumeration,
            Set set1) throws ZKMException, IOException {
        while (enumeration.hasMoreElements()) {
            MethodInfo methodInfo1 = (MethodInfo) enumeration.nextElement();
            if (this.matchesMethod(flowObfuscationExclusions, methodInfo1)) {
                ProgramClass programClass1 = methodInfo1.getOwnerProgramClass();
                String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass1);
                String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
                if (this.matchesClass(programClass1, set1, classMatchName, classSimpleMatchName, flowObfuscationExclusions)) {
                    flowObfuscationExclusions.excludeMethod(methodInfo1, "exclusion parameter '" + this.parameterText + "'");
                }
            }
        }
    }

    public void excludeIntegerEncryptionFields(IntegerEncryptionExclusions integerEncryptionExclusions,
            Enumeration enumeration, Set set1) throws ZKMException, IOException {
        while (enumeration.hasMoreElements()) {
            FieldInfo fieldInfo = (FieldInfo) enumeration.nextElement();
            if (this.matchesField(fieldInfo, integerEncryptionExclusions)) {
                ProgramClass programClass1 = fieldInfo.getProgramClass();
                String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass1);
                String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
                if (this.matchesClass(programClass1, set1, classMatchName, classSimpleMatchName, integerEncryptionExclusions)) {
                    integerEncryptionExclusions.excludeField(fieldInfo, "exclusion parameter '" + this.parameterText + "'");
                }
            }
        }
    }

    public boolean matchesFieldName(AbstractFieldInfo abstractFieldInfo) {
        return this.fieldSpecifier.matchesName(AbstractExclusionSpec.getFieldMatchName(abstractFieldInfo));
    }

    public void unexcludeReflectionClasses(ReflectionAccessMatcher reflectionAccessMatcher, Enumeration enumeration,
            Set set1) throws ZKMException, IOException {
        while (enumeration.hasMoreElements()) {
            ProgramClass programClass1 = (ProgramClass) enumeration.nextElement();
            String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass1);
            String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
            if (this.matchesClass(programClass1, set1, classMatchName, classSimpleMatchName, reflectionAccessMatcher)) {
                reflectionAccessMatcher.unexcludeClass(programClass1, "unexclusion parameter '" + this.parameterText + "'");
                if (this.classNamePattern != null && this.classNamePattern.hasPlusTag()) {
                    this.unexcludeReflectionMembers(reflectionAccessMatcher, programClass1);
                }
            }
        }
    }

    public final int countCaretTags() {
        int index = 0;
        if (this.packagePattern != null && this.packagePattern.hasCaretTag()) {
            index++;
        }

        if (this.classNamePattern != null && this.classNamePattern.hasCaretTag()) {
            index++;
        }

        return index;
    }

    public void applyRemoveMethodCallsInclusion(RemoveMethodCallsHandler removeMethodCallsHandler) throws ZKMException, IOException {
        if (this.enabled) {
            Set set1 = null;
            if (this.hasReferencingAnnotation()) {
                boolean flag = HiddenOptionFlags.MATCH_ORIGINAL_NAMES
                        && (
                        removeMethodCallsHandler.hasOriginalNameCaches()
                                || removeMethodCallsHandler.isHierarchySealed()
                                || removeMethodCallsHandler.isHierarchyMarked()
                );
                set1 = this.findAnnotationReferencingClasses(removeMethodCallsHandler.getMemberOwnerClasses(), flag);
            }

            switch (this.specifierKind) {
                case 4:
                    this.includeRemoveMethodCalls(removeMethodCallsHandler, removeMethodCallsHandler.getUnmatchedMethods(), set1);
            }
        }
    }

    public void unexcludeLongEncryptionMethods(LongEncryptionExclusionHandler longEncryptionExclusionHandler,
            Enumeration enumeration, Set set1) throws ZKMException, IOException {
        while (enumeration.hasMoreElements()) {
            MethodInfo methodInfo1 = (MethodInfo) enumeration.nextElement();
            if (this.matchesMethod(longEncryptionExclusionHandler, methodInfo1)) {
                ProgramClass programClass1 = methodInfo1.getOwnerProgramClass();
                String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass1);
                String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
                if (this.matchesClass(programClass1, set1, classMatchName, classSimpleMatchName, longEncryptionExclusionHandler)) {
                    longEncryptionExclusionHandler.unexcludeMethod(methodInfo1, "unexclusion parameter '" + this.parameterText + "'");
                }
            }
        }
    }

    @Override
    public String toString() {
        return this.toScriptText();
    }

    public final boolean matchesContainingClause(ClassFileBase classFileBase,
            ClassHierarchyQuery classHierarchyQuery) throws ZKMException, IOException {
        return this.containingClause != null ? this.containingClause.containsMatchingMember(classFileBase, classHierarchyQuery) : true;
    }

    public void excludeTrimClass(TrimProcessor trimProcessor1, ProgramClass programClass1,
            Set set1) throws ZKMException, IOException {
        String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass1);
        String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
        if (this.matchesClass(programClass1, set1, classMatchName, classSimpleMatchName, trimProcessor1)) {
            trimProcessor1.excludeClass(programClass1, "exclusion parameter '" + this.parameterText + "'");
            if (this.classNamePattern.hasPlusTag()) {
                this.excludeTrimMembers(trimProcessor1, programClass1);
            }
        }
    }

    public boolean matchesQualifiedClassName(String text) {
        return !this.matchesClassName(ClassFileBase.stripPackage(text)) ? false : this.matchesPackageName(ClassFileBase.getPackagePath(text));
    }

    public void markStandaloneAnnotation() {
        this.standaloneAnnotation = true;
    }

    public void applySerializedClassesExclusion(ExistingSerializedClassesHandler existingSerializedClassesHandler) throws ZKMException, IOException {
        this.excludeSerializedClasses(existingSerializedClassesHandler, existingSerializedClassesHandler.getIncludedClasses());
    }

    public final boolean hasCaretTag() {
        return this.countCaretTags() > 0;
    }

    public void unexcludeSignatureClasses(NameExclusionSet nameExclusionSet,
            MethodInfo methodInfo1) throws ZKMException, IOException {
        ArrayList arrayList = methodInfo1.getDescriptorProgramClasses();

        for (int i = 0; i < arrayList.size(); i++) {
            ProgramClass programClass1 = (ProgramClass) arrayList.get(i);
            String packagePath = programClass1.getPackagePath();
            nameExclusionSet.unexcludePackage(packagePath, "unexclusion parameter '" + this.parameterText + "'");
            nameExclusionSet.unexcludeClassInternal(programClass1, "unexclusion parameter '" + this.parameterText + "'", false);
        }
    }

    public void excludeLongEncryptionFields(LongEncryptionExclusionHandler longEncryptionExclusionHandler,
            Enumeration enumeration, Set set1) throws ZKMException, IOException {
        while (enumeration.hasMoreElements()) {
            FieldInfo fieldInfo = (FieldInfo) enumeration.nextElement();
            if (this.matchesField(fieldInfo, longEncryptionExclusionHandler)) {
                ProgramClass programClass1 = fieldInfo.getProgramClass();
                String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass1);
                String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
                if (this.matchesClass(programClass1, set1, classMatchName, classSimpleMatchName, longEncryptionExclusionHandler)) {
                    longEncryptionExclusionHandler.excludeField(fieldInfo, "exclusion parameter '" + this.parameterText + "'");
                }
            }
        }
    }

    public void unexcludeExceptionClasses(ExceptionObfuscationExclusions exceptionObfuscationExclusions,
            Enumeration enumeration, Set set1) throws ZKMException, IOException {
        while (enumeration.hasMoreElements()) {
            ProgramClass programClass1 = (ProgramClass) enumeration.nextElement();
            String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass1);
            String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
            if (this.matchesClass(programClass1, set1, classMatchName, classSimpleMatchName, exceptionObfuscationExclusions)) {
                exceptionObfuscationExclusions.unexcludeClass(programClass1, "unexclusion parameter '" + this.parameterText + "'");
            }
        }
    }

    public void excludePackageIfCaret(NameExclusionSet nameExclusionSet, String text) throws IOException {
        if (this.packagePattern != null && this.packagePattern.hasCaretTag()) {
            nameExclusionSet.excludePackage(text, "exclusion parameter '" + this.parameterText + "'");
        }
    }

    public void unexcludeExceptionMethods(ExceptionObfuscationExclusions exceptionObfuscationExclusions,
            Enumeration enumeration, Set set1) throws ZKMException, IOException {
        while (enumeration.hasMoreElements()) {
            MethodInfo methodInfo1 = (MethodInfo) enumeration.nextElement();
            if (this.matchesMethod(exceptionObfuscationExclusions, methodInfo1)) {
                ProgramClass programClass1 = methodInfo1.getOwnerProgramClass();
                String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass1);
                String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
                if (this.matchesClass(programClass1, set1, classMatchName, classSimpleMatchName, exceptionObfuscationExclusions)) {
                    exceptionObfuscationExclusions.unexcludeMethod(methodInfo1, "unexclusion parameter '" + this.parameterText + "'");
                }
            }
        }
    }

    public void excludeNameClasses(NameExclusionSet nameExclusionSet, Enumeration enumeration,
            Set set1) throws ZKMException, IOException {
        while (enumeration.hasMoreElements()) {
            ProgramClass programClass1 = (ProgramClass) enumeration.nextElement();
            this.excludeNameClass(nameExclusionSet, programClass1, set1);
        }
    }

    public final boolean containedInHasCaretTag() {
        return this.containedInClause != null
                && this.containedInClause.getFilterParameter() != null
                && this.containedInClause.getFilterParameter().countCaretTags() > 0;
    }

    public boolean isContainedInMethodSpec() {
        return this.containedInClause == null
                || this.containedInClause.getFilterParameter() == null
                || this.containedInClause.getFilterParameter().specifierKind == 4;
    }

    public void setPlusSignatureClasses() {
        this.plusSignatureClasses = true;
    }

    public void setClassAnnotation(ASTComplexAnnotationSpecifier complexAnnotationSpecifier) {
        this.classAnnotation = complexAnnotationSpecifier;
    }

    public boolean matchesContainedIn(ClassHierarchyQuery classHierarchyQuery,
            MethodBytecode methodBytecode1) throws ZKMException, IOException {
        ASTRenameFilterParameter renameFilterParameter1;
        if (this.containedInClause != null && (renameFilterParameter1 = this.containedInClause.getFilterParameter()) != null) {
            AbstractMethodInfo abstractMethodInfo = methodBytecode1.getMethod();
            if (renameFilterParameter1.matchesMethod(classHierarchyQuery, abstractMethodInfo)) {
                ClassFileBase classFileBase = abstractMethodInfo.getOwningClass();
                String classMatchName = AbstractExclusionSpec.getClassMatchName(classFileBase);
                String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(classFileBase);
                if (renameFilterParameter1.matchesClass(classFileBase, null, classMatchName, classSimpleMatchName, classHierarchyQuery)) {
                    return true;
                }
            }

            return false;
        }
        return true;
    }

    public boolean isAbstractRequired() {
        return this.classAccessFlags.isAbstractRequired();
    }

    public boolean hasImplementsClause() {
        return !this.implementsNames.isEmpty();
    }

    public void applyIntegerEncryptionExclusion(IntegerEncryptionExclusions integerEncryptionExclusions) throws ZKMException, IOException {
        Set set1 = null;
        if (this.hasReferencingAnnotation()) {
            boolean flag = HiddenOptionFlags.MATCH_ORIGINAL_NAMES
                    && (
                    integerEncryptionExclusions.hasOriginalNameCaches()
                            || integerEncryptionExclusions.isHierarchySealed()
                            || integerEncryptionExclusions.isHierarchyMarked()
            );
            set1 = this.findAnnotationReferencingClasses(integerEncryptionExclusions.getCandidateClasses(), flag);
        }

        switch (this.specifierKind) {
            case 2:
                this.excludeIntegerEncryptionClasses(integerEncryptionExclusions, integerEncryptionExclusions.getIncludedClasses(), set1);
                break;
            case 3:
                if (this.fieldSpecifier.isLiteralName() && integerEncryptionExclusions.canUseFieldNameIndex()) {
                    Enumeration enumeration1 = integerEncryptionExclusions.findClassesDeclaringField(this.fieldSpecifier.getSpecText());
                    if (enumeration1 != null) {
                        while (enumeration1.hasMoreElements()) {
                            ProgramClass programClass2 = (ProgramClass) enumeration1.nextElement();
                            String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass2);
                            String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass2);
                            if (this.matchesClass(programClass2, set1, classMatchName, classSimpleMatchName, integerEncryptionExclusions)) {
                                ArrayEnumeration arrayEnumeration1 = programClass2.enumerateFields();

                                while (arrayEnumeration1.hasMoreElements()) {
                                    FieldInfo fieldInfo = (FieldInfo) arrayEnumeration1.nextElement();
                                    if (this.matchesField(fieldInfo, integerEncryptionExclusions)) {
                                        integerEncryptionExclusions.excludeField(fieldInfo, "exclusion parameter '" + this.parameterText + "'");
                                    }
                                }
                            }
                        }
                    }
                } else {
                    this.excludeIntegerEncryptionFields(integerEncryptionExclusions, integerEncryptionExclusions.getIncludedFields(), set1);
                }
                break;
            case 4:
                if (this.methodSpecifier.isLiteralName() && integerEncryptionExclusions.canUseMethodNameIndex()) {
                    Enumeration enumeration = integerEncryptionExclusions.findClassesDeclaringMethod(this.methodSpecifier.getSpecText());
                    if (enumeration != null) {
                        while (enumeration.hasMoreElements()) {
                            ProgramClass programClass1 = (ProgramClass) enumeration.nextElement();
                            String classMatchName2 = AbstractExclusionSpec.getClassMatchName(programClass1);
                            String classSimpleMatchName2 = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
                            if (this.matchesClass(programClass1, set1, classMatchName2, classSimpleMatchName2, integerEncryptionExclusions)) {
                                ArrayEnumeration arrayEnumeration = programClass1.enumerateMethods();

                                while (arrayEnumeration.hasMoreElements()) {
                                    MethodInfo methodInfo1 = (MethodInfo) arrayEnumeration.nextElement();
                                    if (this.matchesMethod(integerEncryptionExclusions, methodInfo1)) {
                                        integerEncryptionExclusions.excludeMethod(methodInfo1, "exclusion parameter '" + this.parameterText + "'");
                                    }
                                }
                            }
                        }
                    }
                } else {
                    this.excludeIntegerEncryptionMethods(integerEncryptionExclusions, integerEncryptionExclusions.getIncludedMethods(), set1);
                }
        }
    }

    public boolean isMethodSpecifier() {
        return this.specifierKind == 4;
    }

    public void setMethodSpecifier(ASTComplexMethodSpecifier complexMethodSpecifier) {
        this.methodSpecifier = complexMethodSpecifier;
    }

    private boolean matchesClassAnnotation(ClassFileBase classFileBase,
            ClassHierarchyQuery classHierarchyQuery) throws ZKMException, IOException {
        if (this.classAnnotation != null) {
            boolean flag;
            if (this.classAnnotation.isLiteralName()) {
                flag = false;
                String specText = this.classAnnotation.getSpecText();
                String text = ZKMUtils.dotsToSlashes(specText.substring(1));

                try {
                    ClassFileBase classFileBase1 = classHierarchyQuery.getClassResolver().getClassFile(text);
                    if (classFileBase1.hasAnnotation("java/lang/annotation/Inherited")) {
                        flag = true;
                    }
                } catch (ClassFileLoadException classFileLoadException) {
                    String text2 = "Error while executing \""
                            + this.getStatementName()
                            + "\" statement at line "
                            + this.getLineNumber()
                            + " while analysing '"
                            + this.parameterText
                            + "' : '"
                            + classFileLoadException.getMessage()
                            + "' : While looking for class '"
                            + text
                            + "'. (F)";
                    this.scriptEnvironment.logError(text2);
                }
            } else {
                flag = true;
            }

            try {
                Integer integer1 = classFileBase.hasReleaseVersion() ? classFileBase.getReleaseVersion() : null;
                boolean flag2 = HiddenOptionFlags.MATCH_ORIGINAL_NAMES && classHierarchyQuery.hasOriginalNameCaches();
                String className = classFileBase.getClassName();
                Boolean boolean1 = flag2;
                Integer integer = integer1;
                String text3 = className;
                Set set1 = classHierarchyQuery.getClassAnnotations(flag, text3, integer, boolean1);
                return this.classAnnotation.matchesAnyAnnotation(set1);
            } catch (ZKMClassNotFoundException zkmClassNotFoundException) {
                String text4 = "Error while executing \""
                        + this.getStatementName()
                        + "\" statement at line "
                        + this.getLineNumber()
                        + " while analysing '"
                        + this.parameterText
                        + "' : class '"
                        + ZKMUtils.slashesToDots(zkmClassNotFoundException.getClassName())
                        + "' not found while examining class '"
                        + classFileBase.getDottedClassName()
                        + "'. (G)";
                if (!HiddenOptionFlags.RENAME_FILTER_ERRORS_NOT_FATAL) {
                    this.scriptEnvironment.logFatalError(text4);
                } else {
                    this.scriptEnvironment.logError(text4);
                }

                return false;
            } catch (ClassFileLoadException classFileLoadException1) {
                String text5 = "Error while executing \""
                        + this.getStatementName()
                        + "\" statement at line "
                        + this.getLineNumber()
                        + " while analysing '"
                        + this.parameterText
                        + "' : '"
                        + classFileLoadException1.getMessage()
                        + "' : While examining class '"
                        + classFileBase.getDottedClassName()
                        + "'. (H)";
                if (!HiddenOptionFlags.RENAME_FILTER_ERRORS_NOT_FATAL) {
                    this.scriptEnvironment.logFatalError(text5);
                } else {
                    this.scriptEnvironment.logError(text5);
                }

                return false;
            }
        } else {
            return true;
        }
    }

    public boolean isStaticRequired() {
        return this.memberAccessFlags.isStaticRequired();
    }

    public boolean hasClassCaretTag() {
        return this.classNamePattern != null && this.classNamePattern.hasCaretTag();
    }

    public void setExtendsClassName(String text) {
        this.extendsClassName = text;
    }

    public void setEnabled() {
        this.enabled = false;
    }

    public boolean matchesPackageName(String text) {
        return this.packagePattern != null ? this.packagePattern.matchesName(text) : text.length() == 0;
    }

    public boolean isMemberAbstractRequired() {
        return this.memberAccessFlags.isAbstractRequired();
    }

    public void unexcludeTrimAnnotationTypes(TrimProcessor trimProcessor1, Enumeration enumeration,
            Set set1) throws ZKMException, IOException {
        while (enumeration.hasMoreElements()) {
            ClassFileBase classFileBase = (ClassFileBase) enumeration.nextElement();
            String packagePath = classFileBase.getPackagePath();
            String simpleName = classFileBase.getSimpleName();
            if (this.matchesClass(classFileBase, set1, packagePath, simpleName, trimProcessor1)) {
                trimProcessor1.removeAnnotationRetainedClass(classFileBase, "unexclusion parameter '" + this.parameterText + "'");
            }
        }
    }

    public void unexcludeIntegerEncryptionFields(IntegerEncryptionExclusions integerEncryptionExclusions,
            Enumeration enumeration, Set set1) throws ZKMException, IOException {
        while (enumeration.hasMoreElements()) {
            FieldInfo fieldInfo = (FieldInfo) enumeration.nextElement();
            if (this.matchesField(fieldInfo, integerEncryptionExclusions)) {
                ProgramClass programClass1 = fieldInfo.getProgramClass();
                String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass1);
                String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
                if (this.matchesClass(programClass1, set1, classMatchName, classSimpleMatchName, integerEncryptionExclusions)) {
                    integerEncryptionExclusions.unexcludeField(fieldInfo, "unexclusion parameter '" + this.parameterText + "'");
                }
            }
        }
    }

    public void unexcludeLongEncryptionClasses(LongEncryptionExclusionHandler longEncryptionExclusionHandler,
            Enumeration enumeration, Set set1) throws ZKMException, IOException {
        while (enumeration.hasMoreElements()) {
            ProgramClass programClass1 = (ProgramClass) enumeration.nextElement();
            String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass1);
            String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
            if (this.matchesClass(programClass1, set1, classMatchName, classSimpleMatchName, longEncryptionExclusionHandler)) {
                longEncryptionExclusionHandler.unexcludeClass(programClass1, "unexclusion parameter '" + this.parameterText + "'");
            }
        }
    }

    public void setExtendsAnnotation(ASTComplexAnnotationSpecifier complexAnnotationSpecifier) {
        this.extendsAnnotation = complexAnnotationSpecifier;
    }

    public void unexcludeNameMembers(NameExclusionSet nameExclusionSet,
            ProgramClass programClass1) throws ZKMException, IOException {
        FieldInfo[] fieldInfos = programClass1.getFieldInfos();

        for (int i = 0; i < fieldInfos.length; i++) {
            nameExclusionSet.unexcludeField(fieldInfos[i], "unexclusion parameter '" + this.parameterText + "'");
        }

        MethodInfo[] methodInfos = programClass1.getMethodInfos();

        for (int i = 0; i < methodInfos.length; i++) {
            MethodInfo methodInfo1 = methodInfos[i];
            if (!methodInfo1.isConstructor() && !methodInfo1.isStaticInitializer()) {
                nameExclusionSet.unexcludeMethod(methodInfo1, "unexclusion parameter '" + this.parameterText + "'");
            }
        }
    }

    public boolean matchesModule(ModuleInfoClass moduleInfoClass) {
        return this.moduleSpecifier != null ? this.moduleSpecifier.matchesName(moduleInfoClass.getModuleName()) : false;
    }

    public void setClassNamePattern(ClassNamePattern classNamePattern1) {
        this.classNamePattern = classNamePattern1;
        this.accessModifier = null;
    }

    public void setPackagePattern(PackagePatternSpec packagePatternSpec) {
        this.packagePattern = packagePatternSpec;
    }

    public void excludeReflectionMembers(ReflectionAccessMatcher reflectionAccessMatcher,
            ProgramClass programClass1) throws ZKMException, IOException {
        FieldInfo[] fieldInfos = programClass1.getFieldInfos();

        for (int i = 0; i < fieldInfos.length; i++) {
            reflectionAccessMatcher.markFieldAccessed(fieldInfos[i], "exclusion parameter '" + this.parameterText + "'");
        }

        MethodInfo[] methodInfos = programClass1.getMethodInfos();

        for (int i = 0; i < methodInfos.length; i++) {
            MethodInfo methodInfo1 = methodInfos[i];
            if (!methodInfo1.isConstructor() && !methodInfo1.isStaticInitializer()) {
                reflectionAccessMatcher.markMethodAccessed(methodInfo1, "exclusion parameter '" + this.parameterText + "'");
            }
        }
    }

    public boolean isClassPlusSpec() {
        return this.isClassSpecifier() && this.classNamePattern != null && this.classNamePattern.hasPlusTag();
    }

    public boolean isPackageSpecifier() {
        return this.specifierKind == 1;
    }

    public boolean isClassSpecifier() {
        return this.specifierKind == 2;
    }

    public boolean matchesFieldSpec(ClassHierarchyQuery classHierarchyQuery, ClassFileBase classFileBase, String text,
            Object context) throws ZKMException, IOException {
        Object set = null;
        String packagePath = classFileBase.getPackagePath();
        String simpleName = classFileBase.getSimpleName();
        if (this.matchesClass(classFileBase, (Set)set, packagePath, simpleName, classHierarchyQuery)) {
            return this.isClassPlusSpec() ? true : this.fieldSpecifier.matchesName(text) && (this.fieldType == null || this.fieldType.equals(context));
        }
        return false;
    }

    public void excludeTrimMethods(TrimProcessor trimProcessor1, Enumeration enumeration,
            Set set1) throws ZKMException, IOException {
        while (enumeration.hasMoreElements()) {
            MethodInfo methodInfo1 = (MethodInfo) enumeration.nextElement();
            if (this.matchesMethod(trimProcessor1, methodInfo1)) {
                ProgramClass programClass1 = methodInfo1.getOwnerProgramClass();
                String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass1);
                String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
                if (this.matchesClass(programClass1, set1, classMatchName, classSimpleMatchName, trimProcessor1)) {
                    trimProcessor1.matchMethod(methodInfo1, "exclusion parameter '" + this.parameterText + "'");
                    this.warnPackageExclusionIgnored();
                    this.excludeClassIfCaret(trimProcessor1, programClass1);
                }
            }
        }
    }

    public void unexcludeTrimFields(TrimProcessor trimProcessor1, Enumeration enumeration,
            Set set1) throws ZKMException, IOException {
        while (enumeration.hasMoreElements()) {
            FieldInfo fieldInfo = (FieldInfo) enumeration.nextElement();
            if (this.matchesField(fieldInfo, trimProcessor1)) {
                ProgramClass programClass1 = fieldInfo.getProgramClass();
                String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass1);
                String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass1);
                if (this.matchesClass(programClass1, set1, classMatchName, classSimpleMatchName, trimProcessor1)) {
                    trimProcessor1.unmatchField(fieldInfo, "unexclusion parameter '" + this.parameterText + "'");
                    this.warnPackageExclusionIgnored();
                    this.unexcludeClassIfCaret(trimProcessor1, programClass1);
                }
            }
        }
    }

    public void applyNameUnexclusion(NameExclusionSet nameExclusionSet) throws ZKMException, IOException {
        if (this.enabled) {
            Set set1 = null;
            int value;
            if (this.hasReferencingAnnotation()) {
                boolean flag = HiddenOptionFlags.MATCH_ORIGINAL_NAMES
                        && (nameExclusionSet.hasOriginalNameCaches() || nameExclusionSet.isHierarchySealed() || nameExclusionSet.isHierarchyMarked());
                set1 = this.findAnnotationReferencingClasses(nameExclusionSet.getInputClassFiles(), flag);
                value = this.specifierKind;
            } else {
                value = this.specifierKind;
            }

            switch (value) {
                case 1:
                    Enumeration enumeration = nameExclusionSet.getExcludedPackages();

                    while (enumeration.hasMoreElements()) {
                        String text = (String) enumeration.nextElement();
                        if (this.matchesPackageName(text)) {
                            nameExclusionSet.unexcludePackage(text, "unexclusion parameter '" + this.parameterText + "'");
                        }
                    }
                    break;
                case 2:
                    if (this.classNamePattern == null
                            || !this.classNamePattern.isLiteralName()
                            || this.packagePattern != null && !this.packagePattern.isLiteralName()) {
                        if (!this.hasCaretTag() && !this.isClassPlusSpec()) {
                            this.unexcludeNameClasses(nameExclusionSet, nameExclusionSet.getExcludedClasses(), set1);
                        } else {
                            this.unexcludeNameClasses(nameExclusionSet, nameExclusionSet.getCandidateClasses(), set1);
                        }
                    } else {
                        ProgramClass programClass4 = this.findLiteralClass();
                        if (programClass4 != null) {
                            this.unexcludeNameClass(nameExclusionSet, programClass4, set1);
                        }
                    }
                    break;
                case 3:
                    if (this.classNamePattern == null
                            || !this.classNamePattern.isLiteralName()
                            || this.packagePattern != null && !this.packagePattern.isLiteralName()) {
                        if (this.fieldSpecifier.isLiteralName() && nameExclusionSet.canUseFieldNameIndex()) {
                            Enumeration enumeration2 = nameExclusionSet.findClassesDeclaringField(this.fieldSpecifier.getSpecText());
                            if (enumeration2 != null) {
                                while (enumeration2.hasMoreElements()) {
                                    ProgramClass programClass5 = (ProgramClass) enumeration2.nextElement();
                                    String classMatchName = AbstractExclusionSpec.getClassMatchName(programClass5);
                                    String classSimpleMatchName = AbstractExclusionSpec.getClassSimpleMatchName(programClass5);
                                    if (this.matchesClass(programClass5, set1, classMatchName, classSimpleMatchName, nameExclusionSet)) {
                                        ArrayEnumeration arrayEnumeration1 = programClass5.enumerateFields();

                                        while (arrayEnumeration1.hasMoreElements()) {
                                            FieldInfo fieldInfo = (FieldInfo) arrayEnumeration1.nextElement();
                                            if (this.matchesField(fieldInfo, nameExclusionSet)) {
                                                nameExclusionSet.unexcludeField(fieldInfo, "unexclusion parameter '" + this.parameterText + "'");
                                                this.unexcludePackageIfCaret(nameExclusionSet, classMatchName);
                                                this.unexcludeClassIfCaret(nameExclusionSet, programClass5);
                                            }
                                        }
                                    }
                                }
                            }
                        } else if (this.hasCaretTag()) {
                            this.unexcludeNameFields(nameExclusionSet, nameExclusionSet.getCandidateFields(), set1);
                        } else {
                            this.unexcludeNameFields(nameExclusionSet, nameExclusionSet.getExcludedFields(), set1);
                        }
                    } else {
                        ProgramClass programClass3 = this.findLiteralClass();
                        if (programClass3 != null) {
                            this.unexcludeNameFields(nameExclusionSet, programClass3.enumerateFields(), set1);
                        }
                    }
                    break;
                case 4:
                    if (this.classNamePattern == null
                            || !this.classNamePattern.isLiteralName()
                            || this.packagePattern != null && !this.packagePattern.isLiteralName()) {
                        if (this.methodSpecifier.isLiteralName() && nameExclusionSet.canUseMethodNameIndex()) {
                            Enumeration enumeration1 = nameExclusionSet.findClassesDeclaringMethod(this.methodSpecifier.getSpecText());
                            if (enumeration1 != null) {
                                while (enumeration1.hasMoreElements()) {
                                    ProgramClass programClass2 = (ProgramClass) enumeration1.nextElement();
                                    String classMatchName2 = AbstractExclusionSpec.getClassMatchName(programClass2);
                                    String classSimpleMatchName2 = AbstractExclusionSpec.getClassSimpleMatchName(programClass2);
                                    if (this.matchesClass(programClass2, set1, classMatchName2, classSimpleMatchName2, nameExclusionSet)) {
                                        ArrayEnumeration arrayEnumeration = programClass2.enumerateMethods();

                                        while (arrayEnumeration.hasMoreElements()) {
                                            MethodInfo methodInfo1 = (MethodInfo) arrayEnumeration.nextElement();
                                            if (this.matchesMethod(nameExclusionSet, methodInfo1)) {
                                                nameExclusionSet.unexcludeMethod(methodInfo1, "unexclusion parameter '" + this.parameterText + "'");
                                                this.unexcludePackageIfCaret(nameExclusionSet, classMatchName2);
                                                this.unexcludeClassIfCaret(nameExclusionSet, programClass2);
                                                if (this.plusSignatureClasses) {
                                                    this.unexcludeSignatureClasses(nameExclusionSet, methodInfo1);
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        } else if (!this.hasCaretTag() && !this.hasPlusSignatureClasses()) {
                            this.unexcludeNameMethods(nameExclusionSet, nameExclusionSet.getExcludedMethods(), set1);
                        } else {
                            this.unexcludeNameMethods(nameExclusionSet, nameExclusionSet.getCandidateMethods(), set1);
                        }
                    } else {
                        ProgramClass programClass1 = this.findLiteralClass();
                        if (programClass1 != null) {
                            this.unexcludeNameMethods(nameExclusionSet, programClass1.enumerateMethods(), set1);
                        }
                    }
            }
        }
    }

    public void applyReferenceInclusion(ReferenceObfuscationExclusions referenceObfuscationExclusions) throws ZKMException, IOException {
        if (this.enabled) {
            Set set1 = null;
            if (this.hasReferencingAnnotation()) {
                boolean flag = HiddenOptionFlags.MATCH_ORIGINAL_NAMES
                        && (
                        referenceObfuscationExclusions.hasOriginalNameCaches()
                                || referenceObfuscationExclusions.isHierarchySealed()
                                || referenceObfuscationExclusions.isHierarchyMarked()
                );
                set1 = this.findAnnotationReferencingClasses(referenceObfuscationExclusions.getMemberOwnerClasses(), flag);
            }

            switch (this.specifierKind) {
                case 3:
                    this.includeReferenceFields(referenceObfuscationExclusions, referenceObfuscationExclusions.getUnmatchedFields(), set1);
                    break;
                case 4:
                    this.includeReferenceMethods(referenceObfuscationExclusions, referenceObfuscationExclusions.getUnmatchedMethods(), set1);
            }
        }
    }

    public ProgramClass findLiteralClass() {
        String text;
        char character;
        if (this.packagePattern != null) {
            StringBuilder stringBuilder = new StringBuilder();
            stringBuilder.append(this.packagePattern.getNamePattern());
            stringBuilder.append(this.classNamePattern.getNamePattern());
            String text2 = stringBuilder.toString();
            text = text2;
            character = '.';
        } else {
            String namePattern = this.classNamePattern.getNamePattern();
            text = namePattern;
            character = '.';
        }

        String text3 = text.replace(character, '/');
        return ClassHierarchyNode.findProgramClass(text3);
    }

    public final boolean hasLinkClassName() {
        return this.linkClassName != null;
    }

    public void setContainingClause(ASTContainingClause containingClause2) {
        this.containingClause = containingClause2;
    }
}
