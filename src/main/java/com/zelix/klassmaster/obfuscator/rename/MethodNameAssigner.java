package com.zelix.klassmaster.obfuscator.rename;

import com.zelix.klassmaster.classfile.AbstractMethodInfo;
import com.zelix.klassmaster.classfile.MethodInfo;
import com.zelix.klassmaster.classfile.MethodSignature;
import com.zelix.klassmaster.classfile.ProgramClass;
import com.zelix.klassmaster.classfile.hierarchy.ClassHierarchyNode;
import com.zelix.klassmaster.config.HiddenOptionFlags;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.obfuscator.exclude.NameExclusionSet;
import com.zelix.klassmaster.obfuscator.parameters.MethodParameterExclusions;
import com.zelix.klassmaster.util.DisableableMap;
import com.zelix.klassmaster.util.ListMultimap;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class MethodNameAssigner extends MethodNameGeneratorBase {
    public final boolean letterStartNames;
    public final String namePrefix;
    public final boolean reuseNames;
    public final Map generatorsByDescriptor;
    public ClassHierarchyNode currentClassNode;
    public boolean asciiNames;
    public List nameFileNames;

    public MethodNameAssigner(MethodRenamer methodRenamer1, NameExclusionSet nameExclusionSet,
            MethodParameterExclusions methodParameterExclusions, boolean asciiNames, boolean letterStartNames,
            boolean flag, String text, boolean reuseNames, List list1) {
        super(methodRenamer1, nameExclusionSet, methodParameterExclusions, flag);
        this.asciiNames = asciiNames;
        this.letterStartNames = letterStartNames;
        this.namePrefix = text;
        this.reuseNames = reuseNames;
        this.generatorsByDescriptor = ZKMUtils.createHashMap();
        this.nameFileNames = list1;
    }

    @Override
    public String assignMethodName(ClassHierarchyNode classHierarchyNode, MethodInfo methodInfo1, Map map1,
            ListMultimap listMultimap, boolean flag, Map map2, Map map3, Map map4, DisableableMap disableableMap,
            DisableableMap disableableMap1, Set set1, boolean flag2, boolean flag3) throws ZKMException, IOException {
        MethodSignature methodSignature1 = methodInfo1.getSignature();
        methodSignature1.getDescriptor();
        String packedDescriptor;
        if (flag3) {
            packedDescriptor = MethodParameterExclusions.getPackedDescriptor(methodInfo1);
        } else {
            packedDescriptor = methodSignature1.getDescriptor();
        }

        ProgramClass programClass1 = classHierarchyNode.getProgramClass();
        if (this.reuseNames) {
            List list1 = listMultimap.getValues(packedDescriptor);
            if (list1 != null) {
                for (int i = 0; i < list1.size(); i++) {
                    String text = (String) list1.get(i);
                    MethodSignature methodSignature2 = new MethodSignature(text, methodSignature1.getDescriptor());
                    MethodSignature methodSignature3 = new MethodSignature(text, packedDescriptor);
                    if (!methodSignature2.equals(methodSignature1)
                            && !map2.containsKey(methodSignature2)
                            && !super.overrideAnalyzer.isSignatureReserved(methodSignature2)
                            && !super.overrideAnalyzer
                            .isReserved(classHierarchyNode, super.overrideAnalyzer.isFullDescriptorMode() ? methodSignature2 : methodSignature2.getNameTypeSignature())
                            && (
                            !flag3
                                    || !map2.containsKey(methodSignature3)
                                    && !super.overrideAnalyzer.isSignatureReserved(methodSignature3)
                                    && !super.overrideAnalyzer
                                    .isReserved(
                                            classHierarchyNode, super.overrideAnalyzer.isFullDescriptorMode() ? methodSignature3 : methodSignature3.getNameTypeSignature()
                                    )
                    )) {
                        AbstractMethodInfo abstractMethodInfo = (AbstractMethodInfo) map1.get(methodSignature2);
                        if (abstractMethodInfo != null) {
                            ProgramClass programClass2 = (ProgramClass) programClass1.findInheritedMethodReferrer(abstractMethodInfo);
                            if (programClass2 == null) {
                                if (flag3 && !methodInfo1.getSourceName().equals(text)) {
                                    methodInfo1.setNameChanged(true);
                                }

                                return text;
                            }
                        }
                    }
                }
            }
        }

        String text2 = this.assignNewName(classHierarchyNode, methodInfo1, map1, flag, map2, map3, map4, disableableMap, disableableMap1, set1, flag2, flag3);
        listMultimap.addValue(packedDescriptor, text2);
        return text2;
    }

    @Override
    public String nextCandidateName(ClassHierarchyNode classHierarchyNode, String text) {
        Map map1;
        if (classHierarchyNode != this.currentClassNode) {
            this.generatorsByDescriptor.clear();
            this.currentClassNode = classHierarchyNode;
            map1 = this.generatorsByDescriptor;
        } else {
            map1 = this.generatorsByDescriptor;
        }

        SequentialNameGenerator sequentialNameGenerator = (SequentialNameGenerator) map1.get(text);
        if (sequentialNameGenerator == null) {
            if (!this.asciiNames) {
                sequentialNameGenerator = new SequentialNameGenerator(
                        SequentialNameGenerator.UNICODE_MIXED_CASE_CHARS, SequentialNameGenerator.UNICODE_MIXED_CASE_CHARS, this.nameFileNames, super.randomizeNames
                );
                map1 = this.generatorsByDescriptor;
            } else if (this.letterStartNames) {
                if (HiddenOptionFlags.ALT_METHOD_NAME_CHARS) {
                    sequentialNameGenerator = new SequentialNameGenerator(
                            SequentialNameGenerator.LETTER_CHARS, SequentialNameGenerator.ALPHANUMERIC_CHARS, this.nameFileNames, super.randomizeNames
                    );
                    map1 = this.generatorsByDescriptor;
                } else {
                    sequentialNameGenerator = new SequentialNameGenerator(
                            SequentialNameGenerator.LETTER_UNDERSCORE_CHARS, SequentialNameGenerator.IDENTIFIER_CHARS, this.nameFileNames, super.randomizeNames
                    );
                    map1 = this.generatorsByDescriptor;
                }
            } else {
                sequentialNameGenerator = new SequentialNameGenerator(
                        SequentialNameGenerator.DIGIT_CHARS, SequentialNameGenerator.IDENTIFIER_CHARS, this.nameFileNames, super.randomizeNames
                );
                map1 = this.generatorsByDescriptor;
            }

            map1.put(text, sequentialNameGenerator);
        }

        return sequentialNameGenerator.nextPrefixedName(this.namePrefix);
    }
}
