package com.zelix.klassmaster.obfuscator.parameters;

import com.zelix.klassmaster.classfile.*;
import com.zelix.klassmaster.classfile.hierarchy.ClassHierarchyNode;
import com.zelix.klassmaster.classfile.hierarchy.MethodOverrideAnalyzer;
import com.zelix.klassmaster.config.HiddenOptionFlags;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.util.MutableInt;
import com.zelix.klassmaster.util.ObservableHolder;
import com.zelix.klassmaster.util.SetMultiMap;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.IOException;
import java.util.*;

public class ParameterListGenerator {
    public final MethodOverrideAnalyzer overrideAnalyzer;
    public final MethodParameterChangeSet changeSet;
    public final boolean randomizeLayouts;
    public final Random random;

    public ParameterListGenerator(MethodParameterChangeSet methodParameterChangeSet, boolean randomizeLayouts,
            Random random1) {
        this.overrideAnalyzer = methodParameterChangeSet.getOverrideAnalyzer();
        this.changeSet = methodParameterChangeSet;
        this.randomizeLayouts = randomizeLayouts;
        this.random = random1;
    }

    public static List listCandidateDescriptors(boolean flag, MethodSignature methodSignature1, boolean flag2,
            char[] chars) {
        ArrayList arrayList = new ArrayList();
        String name = methodSignature1.getName();
        String descriptor = methodSignature1.getDescriptor();
        String returnPart = MethodSignature.getReturnPart(descriptor);
        List list1 = MethodSignature.splitParameterDescriptors(descriptor);
        ChangedMethodDescriptor changedMethodDescriptor = null;
        ExtraParamLayoutGenerator extraParamLayoutGenerator = new ExtraParamLayoutGenerator();
        HashSet hashSet = ZKMUtils.createHashSet();

        while (true) {
            changedMethodDescriptor = extraParamLayoutGenerator.nextLayout(flag, list1, returnPart, chars, changedMethodDescriptor, flag2);
            if (changedMethodDescriptor == null) {
                return arrayList;
            }

            String descriptor2 = changedMethodDescriptor.getDescriptor();
            if (hashSet.add(descriptor2)) {
                new MethodSignature(name, descriptor2);
                arrayList.add(changedMethodDescriptor);
            }
        }
    }

    public ChangedMethodDescriptor generateForStaticMethod(ClassHierarchyNode classHierarchyNode,
            MethodInfo methodInfo1, SetMultiMap setMultiMap, Map map1, Map map2, boolean flag,
            boolean flag2) throws ZKMException, IOException {
        return this.generateDescriptor(classHierarchyNode, methodInfo1, setMultiMap, classHierarchyNode.isInterface(), map1, map2, flag, flag2);
    }

    public final ChangedMethodDescriptor generateDescriptor(ClassHierarchyNode classHierarchyNode,
            MethodInfo methodInfo1, SetMultiMap setMultiMap, boolean flag, Map map1, Map map2, boolean flag2,
            boolean flag3) throws ZKMException, IOException {
        boolean flag4 = false;
        boolean flag5 = false;
        if (this.randomizeLayouts) {
            int value = 1;
            if (HiddenOptionFlags.EXTRA_PARAMETER_ODDS != null) {
                try {
                    value = Integer.parseInt(HiddenOptionFlags.EXTRA_PARAMETER_ODDS);
                } catch (Exception exception) {}
            }

            if (flag2 || HiddenOptionFlags.ALWAYS_ADD_EXTRA_PARAMETERS || this.random.nextInt(value) == 0) {
                flag4 = true;
            }

            int value2;
            Random random1;
            value2 = 4;
            label62:
            if (HiddenOptionFlags.EXTRA_PARAMETER_COUNT != null) {
                try {
                    value2 = Integer.parseInt(HiddenOptionFlags.EXTRA_PARAMETER_COUNT);
                } catch (Exception exception1) {
                    random1 = this.random;
                    break label62;
                }

                random1 = this.random;
            } else {
                label77:
                {
                    byte bd;
                    if (!flag2) {
                        if (!HiddenOptionFlags.ALWAYS_ADD_EXTRA_PARAMETERS) {
                            random1 = this.random;
                            break label77;
                        }

                        bd = 25;
                    } else {
                        bd = 25;
                    }

                    value2 = bd;
                    random1 = this.random;
                }
            }

            if (random1.nextInt(value2) == 0) {
                flag5 = true;
            }
        }

        char[][] bc;
        if (flag5) {
            bc = new char[ExtraParamLayoutGenerator.PARAM_TYPE_LAYOUTS.length][];
            System.arraycopy(ExtraParamLayoutGenerator.PARAM_TYPE_LAYOUTS, 0, bc, 0, ExtraParamLayoutGenerator.PARAM_TYPE_LAYOUTS.length);
            ZKMUtils.shuffleArray(bc, ZKMUtils.createRandom(131));
        } else {
            bc = ExtraParamLayoutGenerator.PARAM_TYPE_LAYOUTS;
        }

        MethodSignature methodSignature1 = methodInfo1.getSignature();
        boolean varargs = methodInfo1.isVarargs();
        if (varargs) {
            List list1 = MethodSignature.splitParameterDescriptors(methodSignature1.getDescriptor());
            if (list1.size() == 0) {
                return null;
            }
        }

        ChangedMethodDescriptor changedMethodDescriptor;
        if (!flag4 && !HiddenOptionFlags.SKIP_PARAMETER_LIST_REUSE) {
            changedMethodDescriptor = this.findSequentialDescriptor(classHierarchyNode, methodInfo1, methodSignature1, varargs, setMultiMap, flag, map1, map2, flag3, bc);
        } else {
            changedMethodDescriptor = this.findShuffledDescriptor(classHierarchyNode, methodInfo1, methodSignature1, varargs, setMultiMap, flag, map1, map2, flag3, bc);
        }

        return changedMethodDescriptor;
    }

    public ChangedMethodDescriptor findShuffledDescriptor(ClassHierarchyNode classHierarchyNode, MethodInfo methodInfo1,
            MethodSignature methodSignature1, boolean flag, SetMultiMap setMultiMap, boolean flag2, Map map1, Map map2,
            boolean flag3, char[][] charss) throws ZKMException, IOException {
        String name = methodSignature1.getName();
        HashSet hashSet = ZKMUtils.createHashSet();

        for (int i = 0; i < charss.length; i++) {
            char[] bc = charss[i];
            List list1 = listCandidateDescriptors(methodInfo1.hasLambdaArgCount(), methodSignature1, flag, bc);
            if (list1.size() > 1) {
                ZKMUtils.shuffleList(list1, this.random);
            }

            Iterator iterator = list1.iterator();

            while (iterator.hasNext()) {
                ChangedMethodDescriptor changedMethodDescriptor = (ChangedMethodDescriptor) iterator.next();
                String descriptor = changedMethodDescriptor.getDescriptor();
                if (hashSet.add(descriptor)) {
                    MethodSignature methodSignature2 = new MethodSignature(name, descriptor);
                    if (this.isDescriptorUsable(
                            classHierarchyNode, methodInfo1, changedMethodDescriptor, methodSignature2, methodSignature1, setMultiMap, map1, map2, flag3, flag2
                    )) {
                        return changedMethodDescriptor;
                    }
                }
            }
        }

        return null;
    }

    public final boolean isDescriptorUsable(ClassHierarchyNode classHierarchyNode, MethodInfo methodInfo1,
            ChangedMethodDescriptor changedMethodDescriptor, MethodSignature methodSignature1,
            MethodSignature methodSignature2, SetMultiMap setMultiMap, Map map1, Map map2, boolean flag,
            boolean flag2) throws ZKMException, IOException {
        FieldNameTypeSignature fieldNameTypeSignature = methodSignature1.getNameTypeSignature();
        MemberSignatureBase memberSignatureBase = flag ? methodSignature1 : fieldNameTypeSignature;
        if (methodSignature1.getDescriptor().equals(methodSignature2.getDescriptor())) {
            return false;
        }

        if ((!flag || !map1.containsKey(methodSignature1)) && (flag || !map2.containsKey(methodSignature1.getNameTypeSignature()))) {
            if (!methodSignature2.isConstructor() && setMultiMap.containsKey(memberSignatureBase)) {
                return false;
            } else if (this.overrideAnalyzer.isSignatureReserved(methodSignature1)) {
                return false;
            } else if (this.overrideAnalyzer.isReservedForOther(classHierarchyNode, methodSignature1, methodSignature2)) {
                return false;
            } else {
                return flag2 && !this.overrideAnalyzer.tryReserveGroupRename(classHierarchyNode, methodSignature1, methodSignature2, true, new ObservableHolder())
                        ? false
                        : this.isAddedParameterPlacementValid(methodInfo1, changedMethodDescriptor);
            }
        } else {
            return false;
        }
    }

    public ChangedMethodDescriptor generateForPrivateMethod(ClassHierarchyNode classHierarchyNode,
            MethodInfo methodInfo1, SetMultiMap setMultiMap, Map map1, Map map2, boolean flag,
            boolean flag2) throws ZKMException, IOException {
        return this.generateDescriptor(classHierarchyNode, methodInfo1, setMultiMap, classHierarchyNode.isInterface(), map1, map2, flag, flag2);
    }

    public ChangedMethodDescriptor generateForVirtualMethod(ClassHierarchyNode classHierarchyNode,
            MethodInfo methodInfo1, SetMultiMap setMultiMap, boolean flag, Map map1, Map map2, boolean flag2,
            boolean flag3) throws ZKMException, IOException {
        MethodSignature methodSignature1 = methodInfo1.getSignature();
        ObservableHolder observableHolder = null;
        if (classHierarchyNode.isInterface()) {
            observableHolder = this.overrideAnalyzer.getInterfaceMethodGroup(classHierarchyNode, methodSignature1);
        }

        ChangedMethodDescriptor changedMethodDescriptor;
        if (observableHolder != null) {
            changedMethodDescriptor = this.overrideAnalyzer.getGroupChangedDescriptor(observableHolder);
            if (changedMethodDescriptor == null) {
                AbstractMethodInfo abstractMethodInfo = this.overrideAnalyzer.findRootMethod(methodInfo1);
                if (abstractMethodInfo != null) {
                    String className = abstractMethodInfo.getClassName();
                    ClassHierarchyNode classHierarchyNode1 = ClassHierarchyNode.findNode(className);
                    if (classHierarchyNode1 == null || classHierarchyNode1.hasNoClassFile()) {
                        changedMethodDescriptor = null;
                    } else if (!classHierarchyNode1.isProgramClass()) {
                        changedMethodDescriptor = this.changeSet.getChangedDescriptor(abstractMethodInfo);
                    } else {
                        changedMethodDescriptor = this.generateDescriptor(classHierarchyNode, methodInfo1, setMultiMap, flag, map1, map2, flag2, flag3);
                    }
                } else {
                    changedMethodDescriptor = this.generateDescriptor(classHierarchyNode, methodInfo1, setMultiMap, flag, map1, map2, flag2, flag3);
                }

            }
        } else {
            AbstractMethodInfo abstractMethodInfo1 = this.overrideAnalyzer.findRootMethod(methodInfo1);
            if (abstractMethodInfo1 != null) {
                ClassHierarchyNode classHierarchyNode2 = ClassHierarchyNode.findNode(abstractMethodInfo1.getClassName());
                if (classHierarchyNode2 != null && !classHierarchyNode2.hasNoClassFile()) {
                    changedMethodDescriptor = this.changeSet.getChangedDescriptor(abstractMethodInfo1);
                } else {
                    changedMethodDescriptor = null;
                }
            } else {
                changedMethodDescriptor = this.generateDescriptor(classHierarchyNode, methodInfo1, setMultiMap, flag, map1, map2, flag2, flag3);
            }
        }

        return changedMethodDescriptor;
    }

    public ChangedMethodDescriptor findSequentialDescriptor(ClassHierarchyNode classHierarchyNode,
            MethodInfo methodInfo1, MethodSignature methodSignature1, boolean flag, SetMultiMap setMultiMap,
            boolean flag2, Map map1, Map map2, boolean flag3, char[][] charss) throws ZKMException, IOException {
        String name = methodSignature1.getName();
        String descriptor = methodSignature1.getDescriptor();
        String returnPart = MethodSignature.getReturnPart(descriptor);
        List list1 = MethodSignature.splitParameterDescriptors(descriptor);
        ChangedMethodDescriptor changedMethodDescriptor = null;
        MutableInt mutableInt = new MutableInt();
        ExtraParamLayoutGenerator extraParamLayoutGenerator = new ExtraParamLayoutGenerator();
        HashSet hashSet = ZKMUtils.createHashSet();

        while (true) {
            changedMethodDescriptor = extraParamLayoutGenerator.nextLayoutWithTypes(
                    methodInfo1.hasLambdaArgCount(), list1, returnPart, mutableInt, changedMethodDescriptor, flag, charss
            );
            if (changedMethodDescriptor == null) {
                return null;
            }

            String descriptor2 = changedMethodDescriptor.getDescriptor();
            if (hashSet.add(descriptor2)) {
                MethodSignature methodSignature2 = new MethodSignature(name, descriptor2);
                if (this.isDescriptorUsable(
                        classHierarchyNode, methodInfo1, changedMethodDescriptor, methodSignature2, methodSignature1, setMultiMap, map1, map2, flag3, flag2
                )) {
                    return changedMethodDescriptor;
                }
            }
        }
    }

    public boolean isAddedParameterPlacementValid(MethodInfo methodInfo1,
            ChangedMethodDescriptor changedMethodDescriptor) {
        if (!methodInfo1.hasLambdaArgCount()) {
            return true;
        }

        int lambdaArgCount = methodInfo1.getLambdaArgCount();
        if (lambdaArgCount > 0) {
            AddedParameter[] addedParameters1 = changedMethodDescriptor.getAddedParameters();
            AddedParameter addedParameter = addedParameters1[addedParameters1.length - 1];
            List list1 = MethodSignature.splitParameterDescriptors(methodInfo1.getDescriptor());
            if (addedParameter.getIndex() >= list1.size() + addedParameters1.length - lambdaArgCount) {
                return false;
            }
        }

        return true;
    }
}
