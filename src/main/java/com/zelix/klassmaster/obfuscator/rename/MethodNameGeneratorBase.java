package com.zelix.klassmaster.obfuscator.rename;

import com.zelix.klassmaster.classfile.*;
import com.zelix.klassmaster.classfile.hierarchy.ClassHierarchyNode;
import com.zelix.klassmaster.classfile.hierarchy.MethodOverrideAnalyzer;
import com.zelix.klassmaster.config.HiddenOptionFlags;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.obfuscator.exclude.NameExclusionSet;
import com.zelix.klassmaster.obfuscator.parameters.MethodParameterExclusions;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.util.*;

import java.io.IOException;
import java.util.*;

public abstract class MethodNameGeneratorBase {
    static {
        try {
            staticInit();
        } catch (Exception exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    public final MethodOverrideAnalyzer overrideAnalyzer;
    public final MethodParameterExclusions parameterExclusions;
    public final MethodRenamer methodRenamer;
    public final NameExclusionSet exclusionSet;
    public final boolean randomizeNames;
    public final ScriptEnvironment scriptEnvironment;
    private final HashMap nameCache;

    public MethodNameGeneratorBase(MethodRenamer methodRenamer1, NameExclusionSet nameExclusionSet,
            MethodParameterExclusions methodParameterExclusions, boolean randomizeNames) {
        this.overrideAnalyzer = methodRenamer1.getOverrideAnalyzer();
        this.parameterExclusions = methodParameterExclusions;
        this.methodRenamer = methodRenamer1;
        this.exclusionSet = nameExclusionSet;
        this.randomizeNames = randomizeNames;
        this.scriptEnvironment = methodRenamer1.getScriptEnvironment();
        this.nameCache = ZKMUtils.createHashMap();
    }

    private static void staticInit() {}

    public abstract String nextCandidateName(ClassHierarchyNode classHierarchyNode, String text);

    public String generateUniqueName(ClassHierarchyNode classHierarchyNode, MethodSignature methodSignature1,
            String text, Map map1, boolean flag, Map map2, Map map3, Map map4, DisableableMap disableableMap,
            DisableableMap disableableMap1, Set set1, boolean flag2, boolean flag3) throws ZKMException, IOException {
        Boolean boolean4 = flag3;
        Boolean boolean3 = true;
        Boolean boolean2 = flag2;
        Set set2 = set1;
        DisableableMap disableableMap3 = disableableMap1;
        DisableableMap disableableMap2 = disableableMap;
        Map map8 = map4;
        Map map7 = map3;
        Map map6 = map2;
        Boolean boolean1 = flag;
        Map map5 = map1;
        String text2 = text;
        MethodSignature methodSignature2 = methodSignature1;
        ClassHierarchyNode classHierarchyNode1 = classHierarchyNode;
        return this.generatePrefixedUniqueName(
                (String) null,
                classHierarchyNode1,
                methodSignature2,
                text2,
                map5,
                boolean1,
                map6,
                map7,
                map8,
                disableableMap2,
                disableableMap3,
                set2,
                boolean2,
                boolean3,
                boolean4
        );
    }

    public boolean hasParameterExclusion(MethodInfo methodInfo1) {
        if (this.parameterExclusions == null) {
            return false;
        }
        AbstractMethodInfo abstractMethodInfo = this.overrideAnalyzer.findRootMethod(methodInfo1);
        if (abstractMethodInfo != null) {
            return abstractMethodInfo.isProgramMember() ? this.parameterExclusions.isMethodExcluded((MethodInfo) abstractMethodInfo) : false;
        }
        return this.parameterExclusions.isMethodExcluded(methodInfo1);
    }

    public final String assignNewNameForNode(ClassHierarchyNode classHierarchyNode, MethodInfo methodInfo1, Map map1,
            Map map2, Map map3, Map map4, DisableableMap disableableMap, DisableableMap disableableMap1, Set set1,
            boolean flag, boolean flag2) throws ZKMException, IOException {
        return this.assignNewName(
                classHierarchyNode, methodInfo1, map1, classHierarchyNode.isInterface(), map2, map3, map4, disableableMap, disableableMap1, set1, flag, flag2
        );
    }

    public final String assignNewName(ClassHierarchyNode classHierarchyNode, MethodInfo methodInfo1, Map map1,
            boolean flag, Map map2, Map map3, Map map4, DisableableMap disableableMap, DisableableMap disableableMap1,
            Set set1, boolean flag2, boolean flag3) throws ZKMException, IOException {
        MethodSignature methodSignature1 = methodInfo1.getSignature();
        String descriptor = methodSignature1.getDescriptor();
        AbstractMethodInfo abstractMethodInfo = null;
        if (!methodInfo1.isStrictlyPrivate() && !methodInfo1.isStatic()) {
            abstractMethodInfo = this.overrideAnalyzer.findRootMethod(methodInfo1);
        }

        AbstractMethodInfo abstractMethodInfo1;
        NameExclusionSet nameExclusionSet;
        if (abstractMethodInfo != null) {
            abstractMethodInfo1 = abstractMethodInfo;
            nameExclusionSet = this.exclusionSet;
        } else {
            abstractMethodInfo1 = methodInfo1;
            nameExclusionSet = this.exclusionSet;
        }

        String linkPrefix = nameExclusionSet.getLinkPrefix(abstractMethodInfo1);
        String text;
        if (linkPrefix != null && this.exclusionSet.isInLinkedGroup(abstractMethodInfo1)) {
            Set set2 = this.exclusionSet.getSamePrefixGroupMethods(abstractMethodInfo1);
            Set set3 = this.exclusionSet.getEquivalentMethods(abstractMethodInfo1);
            ObservableHolder observableHolder = new ObservableHolder();
            ObjectPair objectPair = this.methodRenamer.findAssignedNamePair(set2, observableHolder);
            ObservableHolder observableHolder1 = new ObservableHolder();
            ObjectPair objectPair1 = this.methodRenamer.findAssignedNamePair(set3, observableHolder1);
            if (objectPair == null && objectPair1 == null) {
                ArrayList arrayList = new ArrayList(set3.size());

                boolean flag4;
                do {
                    flag4 = true;
                    arrayList.clear();
                    text = this.generatePrefixedUniqueName(
                            linkPrefix, classHierarchyNode, methodSignature1, descriptor, map1, flag, map2, map3, map4, disableableMap, disableableMap1, set1, flag2, true, flag3
                    );
                    String text2 = text.substring(linkPrefix.length());
                    Iterator iterator = set3.iterator();

                    while (iterator.hasNext()) {
                        AbstractMethodInfo abstractMethodInfo2 = (AbstractMethodInfo) iterator.next();
                        if (abstractMethodInfo2.isProgramMember()) {
                            MethodInfo methodInfo2 = (MethodInfo) abstractMethodInfo2;
                            String linkPrefix2 = this.exclusionSet.getLinkPrefix(methodInfo2);
                            MethodSignature methodSignature2 = methodInfo2.getSignature();
                            MethodSignature methodSignature3 = new MethodSignature(linkPrefix2 + text2, methodInfo2.getDescriptor());
                            Boolean boolean4 = flag3;
                            Boolean boolean3 = false;
                            Boolean boolean2 = flag;
                            Boolean boolean1 = flag2;
                            if (!this.isNameAvailable(
                                    classHierarchyNode,
                                    methodSignature3,
                                    methodSignature2,
                                    map1,
                                    map2,
                                    map3,
                                    map4,
                                    disableableMap,
                                    disableableMap1,
                                    set1,
                                    (String) null,
                                    boolean1,
                                    boolean2,
                                    boolean3,
                                    boolean4
                            )) {
                                flag4 = false;
                                break;
                            }

                            arrayList.add(new Quadruple(classHierarchyNode, methodSignature3, methodSignature2, methodInfo2));
                        }
                    }
                } while (!flag4);

                set1.add(MethodSignature.toPropertyName(text, linkPrefix));
                Iterator iterator1 = arrayList.iterator();

                while (iterator1.hasNext()) {
                    Quadruple quadruple = (Quadruple) iterator1.next();
                    ObservableHolder observableHolder2 = new ObservableHolder();
                    boolean flag5;
                    if (((ClassHierarchyNode) quadruple.getFirst()).isInterface()) {
                        flag5 = this.overrideAnalyzer
                                .tryReserveRename(
                                        (ClassHierarchyNode) quadruple.getFirst(),
                                        (MethodSignature) quadruple.getSecond(),
                                        (MethodSignature) quadruple.getThird(),
                                        observableHolder2
                                );
                    } else {
                        flag5 = this.overrideAnalyzer
                                .tryReserveMethodRename(
                                        (ClassHierarchyNode) quadruple.getFirst(),
                                        (MethodSignature) quadruple.getSecond(),
                                        (MethodSignature) quadruple.getThird(),
                                        (AbstractMethodInfo) quadruple.getFourth(),
                                        observableHolder2
                                );
                    }

                    if (!flag5) {
                        ZKMAssert.assertTrue(
                                false,
                                new String[]{
                                        "Unable to record '"
                                                + quadruple.getThird()
                                                + "'->'"
                                                + quadruple.getSecond()
                                                + "' in class '"
                                                + ((ClassHierarchyNode) quadruple.getFirst()).getJavaClassName()
                                                + "' : '"
                                                + ((MethodInfo) quadruple.getFourth()).buildDeclaration()
                                                + "' : '"
                                                + (observableHolder2.isValueNull() ? "null" : ((MemberSignatureBase) observableHolder2.getValue()).formatSignature())
                                                + "' : Related to '"
                                                + methodInfo1.toDisplayString()
                                                + "' in '"
                                                + methodInfo1.getInputPath()
                                                + "'"
                                }
                        );
                    }
                }
            } else if (objectPair != null) {
                text = (String) objectPair.getSecond();
            } else {
                text = linkPrefix + ((String) objectPair1.getSecond()).substring(((String) observableHolder1.getValue()).length());
            }
        } else {
            text = this.generateUniqueName(
                    classHierarchyNode, methodSignature1, descriptor, map1, flag, map2, map3, map4, disableableMap, disableableMap1, set1, flag2, flag3
            );
        }

        if (flag3 && text != null && !text.equals(abstractMethodInfo1.getSourceName())) {
            abstractMethodInfo1.setNameChanged(true);
            if (abstractMethodInfo1 != methodInfo1) {
                methodInfo1.setNameChanged(true);
            }
        }

        return text;
    }

    public String generatePrefixedUniqueName(String text, ClassHierarchyNode classHierarchyNode,
            MethodSignature methodSignature1, String text2, Map map1, boolean flag, Map map2, Map map3, Map map4,
            DisableableMap disableableMap, DisableableMap disableableMap1, Set set1, boolean flag2, boolean flag3,
            boolean flag4) throws ZKMException, IOException {
        String descriptor;
        if (flag2) {
            descriptor = methodSignature1.getDescriptor();
        } else {
            descriptor = methodSignature1.getParameterDescriptor();
        }

        String text3;
        MethodSignature methodSignature2;
        do {
            text3 = this.nextCandidateName(classHierarchyNode, descriptor);
            if (HiddenOptionFlags.MARK_RENAMED_LOCALS) {
                text3 = methodSignature1.getName() + '_' + text3;
            }

            if (text != null) {
                text3 = MethodSignature.toAccessorName(text, text3);
            }

            methodSignature2 = new MethodSignature(text3, text2);
        } while (
                !this.isNameAvailable(
                        classHierarchyNode, methodSignature2, methodSignature1, map1, map2, map3, map4, disableableMap, disableableMap1, set1, text, flag2, flag, flag3, flag4
                )
        );

        return text3;
    }

    public final String resolveNewMethodName(ClassHierarchyNode classHierarchyNode, MethodInfo methodInfo1, Map map1,
            boolean flag, Map map2, Map map3, Map map4, DisableableMap disableableMap, DisableableMap disableableMap1,
            Set set1, boolean flag2, boolean flag3) throws ZKMException, IOException {
        MethodSignature methodSignature1 = methodInfo1.getSignature();
        ObservableHolder observableHolder = null;
        if (classHierarchyNode.isInterface()) {
            observableHolder = this.overrideAnalyzer.getInterfaceMethodGroup(classHierarchyNode, methodSignature1);
        }

        String groupNewName;
        if (observableHolder != null) {
            groupNewName = this.overrideAnalyzer.getGroupNewName(observableHolder);
            if (groupNewName == null) {
                ClassFileBase classFileBase = this.overrideAnalyzer.getRootMethodClass(methodInfo1);
                if (classFileBase != null) {
                    String className = classFileBase.getClassName();
                    ClassHierarchyNode classHierarchyNode1 = ClassHierarchyNode.findNode(className);
                    if (classHierarchyNode1 == null || classHierarchyNode1.hasNoClassFile()) {
                        groupNewName = null;
                    } else if (!classHierarchyNode1.isProgramClass()) {
                        groupNewName = this.methodRenamer.getNewMethodName(className, methodSignature1);
                    } else {
                        groupNewName = this.assignNewName(classHierarchyNode, methodInfo1, map1, flag, map2, map3, map4, disableableMap, disableableMap1, set1, flag2, flag3);
                    }
                } else {
                    groupNewName = this.assignNewName(classHierarchyNode, methodInfo1, map1, flag, map2, map3, map4, disableableMap, disableableMap1, set1, flag2, flag3);
                }

                if (groupNewName != null) {
                    this.overrideAnalyzer.setGroupNewName(observableHolder, groupNewName);
                }
            } else if (flag3 && !methodInfo1.getSourceName().equals(groupNewName)) {
                AbstractMethodInfo abstractMethodInfo = this.overrideAnalyzer.findRootMethod(methodInfo1);
                if (abstractMethodInfo != null && abstractMethodInfo.isNameChanged()) {
                    methodInfo1.setNameChanged(true);
                }
            }
        } else {
            ClassFileBase classFileBase1 = this.overrideAnalyzer.getRootMethodClass(methodInfo1);
            if (classFileBase1 != null) {
                ClassHierarchyNode classHierarchyNode2 = ClassHierarchyNode.findNode(classFileBase1.getClassName());
                if (classHierarchyNode2 != null && !classHierarchyNode2.hasNoClassFile()) {
                    groupNewName = this.methodRenamer.getNewMethodName(classFileBase1.getClassName(), methodSignature1);
                    if (flag3 && !methodInfo1.getSourceName().equals(groupNewName)) {
                        AbstractMethodInfo abstractMethodInfo1 = this.overrideAnalyzer.findRootMethod(methodInfo1);
                        if (abstractMethodInfo1.isNameChanged()) {
                            methodInfo1.setNameChanged(true);
                        }
                    }
                } else {
                    groupNewName = null;
                }
            } else {
                groupNewName = this.assignNewName(classHierarchyNode, methodInfo1, map1, flag, map2, map3, map4, disableableMap, disableableMap1, set1, flag2, flag3);
            }
        }

        return groupNewName;
    }

    public final boolean isNameAvailable(ClassHierarchyNode classHierarchyNode, MethodSignature methodSignature1,
            MethodSignature methodSignature2, Map map1, Map map2, Map map3, Map map4, DisableableMap disableableMap,
            DisableableMap disableableMap1, Set set1, String text, boolean flag, boolean flag2, boolean flag3,
            boolean flag4) throws ZKMException, IOException {
        MethodSignature methodSignature3 = null;
        if (flag4) {
            methodSignature3 = new MethodSignature(methodSignature1.getName(), MethodParameterExclusions.getPackedSignatureDescriptor(methodSignature1));
        }

        if (methodSignature1.getName().equals(methodSignature2.getName())) {
            return false;
        }

        if (!disableableMap.isDisabled() && disableableMap.containsKey(methodSignature1.getName())) {
            return false;
        }

        if (!disableableMap1.isDisabled() && disableableMap1.containsKey(methodSignature1.getName())) {
            return false;
        }

        if ((!flag || !map2.containsKey(methodSignature1)) && (flag || !map4.containsKey(methodSignature1.getNameTypeSignature()))) {
            if (!flag4 || (!flag || !map2.containsKey(methodSignature3)) && (flag || !map4.containsKey(methodSignature3.getNameTypeSignature()))) {
                if ((!flag || !map1.containsKey(methodSignature1)) && (flag || !map3.containsKey(methodSignature1.getNameTypeSignature()))) {
                    MethodOverrideAnalyzer methodOverrideAnalyzer;
                    if (flag4) {
                        if (flag && map1.containsKey(methodSignature3)) {
                            return false;
                        }

                        if (!flag) {
                            if (map3.containsKey(methodSignature3.getNameTypeSignature())) {
                                return false;
                            }

                            methodOverrideAnalyzer = this.overrideAnalyzer;
                        } else {
                            methodOverrideAnalyzer = this.overrideAnalyzer;
                        }
                    } else {
                        methodOverrideAnalyzer = this.overrideAnalyzer;
                    }

                    if (methodOverrideAnalyzer.isSignatureReserved(methodSignature1)) {
                        return false;
                    } else if (flag4 && this.overrideAnalyzer.isSignatureReserved(methodSignature3)) {
                        return false;
                    } else if (this.overrideAnalyzer.isReservedForOther(classHierarchyNode, methodSignature1, methodSignature2)) {
                        return false;
                    } else if (flag4 && this.overrideAnalyzer.isReservedForOther(classHierarchyNode, methodSignature3, methodSignature2)) {
                        return false;
                    } else if (flag2
                            && !this.overrideAnalyzer.tryReserveGroupRename(classHierarchyNode, methodSignature1, methodSignature2, flag3, new ObservableHolder())) {
                        return false;
                    } else {
                        return flag4
                                && flag2
                                && !this.overrideAnalyzer.tryReserveGroupRename(classHierarchyNode, methodSignature3, methodSignature2, flag3, new ObservableHolder())
                                ? false
                                : text == null || !set1.contains(MethodSignature.toPropertyName(methodSignature1.getName(), text));
                    }
                } else {
                    return false;
                }
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    public abstract String assignMethodName(ClassHierarchyNode classHierarchyNode, MethodInfo methodInfo1, Map map1,
            ListMultimap listMultimap, boolean flag, Map map2, Map map3, Map map4, DisableableMap disableableMap,
            DisableableMap disableableMap1, Set set1, boolean flag2, boolean flag3) throws ZKMException, IOException;
}
