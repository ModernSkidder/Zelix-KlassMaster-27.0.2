package com.zelix.klassmaster.obfuscator.rename;

import com.zelix.klassmaster.classfile.AbstractFieldInfo;
import com.zelix.klassmaster.classfile.FieldInfo;
import com.zelix.klassmaster.classfile.FieldSignature;
import com.zelix.klassmaster.classfile.ProgramClass;
import com.zelix.klassmaster.classfile.hierarchy.ClassHierarchyNode;
import com.zelix.klassmaster.config.HiddenOptionFlags;
import com.zelix.klassmaster.util.ListMultimap;
import com.zelix.klassmaster.util.NumericStringUtil;
import com.zelix.klassmaster.util.SetMultiMap;
import com.zelix.klassmaster.util.TwoKeyMap;

import java.util.*;

public class DefaultFieldNameGenerator extends FieldNameAssigner {
    static {
        try {
            staticInit();
        } catch (Exception exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    public SequentialNameGenerator nameGenerator;
    public String consumedMarker = "";
    public boolean letterStartNames;
    public boolean asciiNames;
    public String namePrefix;
    public boolean reuseNames;
    public List nameFileNames;

    public DefaultFieldNameGenerator(int value, boolean asciiNames, boolean letterStartNames, boolean flag, String text,
            boolean reuseNames, List list1) {
        super(value, flag);
        this.letterStartNames = letterStartNames;
        this.asciiNames = asciiNames;
        this.namePrefix = text;
        this.reuseNames = reuseNames;
        this.nameFileNames = list1;
    }

    private static void staticInit() {}

    @Override
    public String assignFieldName(ClassHierarchyNode classHierarchyNode, FieldInfo fieldInfo, String text, String text2,
            Map map1, ListMultimap listMultimap, ListMultimap listMultimap1, Map map2, boolean flag, Map map3,
            HashMap hashMap, SetMultiMap setMultiMap, TwoKeyMap twoKeyMap) {
        if (super.keepInnerClassInfoMode == 1 || ((!text.startsWith("this$") || !flag) && !text.startsWith("this+") || !NumericStringUtil.isInteger(text.substring("this$".length()))) && (!text.startsWith("val$") || !flag) && !text.startsWith("val+")) {
            ProgramClass programClass1 = classHierarchyNode.getProgramClass();
            if (this.reuseNames) {
                List list1 = listMultimap.getValues(text2);
                if (list1 != null) {
                    for (int i = 0; i < list1.size(); i++) {
                        String text3 = (String) list1.get(i);
                        if (text3 != this.consumedMarker) {
                            String text4 = text3;
                            List list2;
                            int value;
                            String text5;
                            if (!text4.equals(text)) {
                                if (this.isNameAvailable(text, text4, fieldInfo, map2, map1, setMultiMap, twoKeyMap, programClass1, map3, hashMap)) {
                                    map2.put(text4, fieldInfo);
                                    list1.set(i, this.consumedMarker);
                                    return text4;
                                }

                                list2 = list1;
                                value = i;
                                text5 = this.consumedMarker;
                            } else {
                                list2 = list1;
                                value = i;
                                text5 = this.consumedMarker;
                            }

                            list2.set(value, text5);
                        }
                    }
                }
            }

            boolean flag2 = HiddenOptionFlags.MARK_RENAMED_LOCALS;

            String text6;
            do {
                text6 = this.nextNameForClass(classHierarchyNode);
                if (flag2) {
                    text6 = text + '_' + text6;
                }
            } while (!this.isNameAvailable(text, text6, fieldInfo, map2, map1, setMultiMap, twoKeyMap, programClass1, map3, hashMap));

            map1.put(text6, fieldInfo);
            map2.put(text6, fieldInfo);
            listMultimap1.addValue(text2, text6);
            return text6;
        }
        map1.put(text, fieldInfo);
        map2.put(text, fieldInfo);
        return null;
    }

    public boolean isNameAvailable(String text, String text2, FieldInfo fieldInfo, Map map1, Map map2,
            SetMultiMap setMultiMap, TwoKeyMap twoKeyMap, ProgramClass programClass1, Map map3, HashMap hashMap) {
        if (text.equals(text2)) {
            return false;
        }

        if (map1.containsKey(text2)) {
            return false;
        }

        if (setMultiMap.containsValue(programClass1, new FieldSignature(text2, fieldInfo.getDescriptor()))) {
            return false;
        }

        Map map4 = twoKeyMap.getInnerMap(programClass1);
        if (map4 != null) {
            Iterator iterator = map4.keySet().iterator();

            while (iterator.hasNext()) {
                FieldInfo fieldInfo1 = (FieldInfo) iterator.next();
                if (this.hasAssignedName(text2, fieldInfo1, map3, hashMap)) {
                    return false;
                }
            }
        }

        Enumeration enumeration = programClass1.enumerateInheritedReferencedFields();
        if (enumeration != null) {
            while (enumeration.hasMoreElements()) {
                AbstractFieldInfo abstractFieldInfo = (AbstractFieldInfo) enumeration.nextElement();
                if (this.hasAssignedName(text2, abstractFieldInfo, map3, hashMap)) {
                    return false;
                }
            }
        }

        return !map2.containsKey(text2) || this.reuseNames;
    }

    public boolean hasAssignedName(String text, AbstractFieldInfo abstractFieldInfo, Map map1, HashMap hashMap) {
        return map1 != null && text.equals(map1.get(abstractFieldInfo)) || text.equals(hashMap.get(abstractFieldInfo));
    }

    public String nextNameForClass(ClassHierarchyNode classHierarchyNode) {
        if (classHierarchyNode != super.currentClassNode) {
            super.currentClassNode = classHierarchyNode;
            if (!this.asciiNames) {
                this.nameGenerator = new SequentialNameGenerator(
                        SequentialNameGenerator.UNICODE_MIXED_CASE_CHARS, SequentialNameGenerator.UNICODE_MIXED_CASE_CHARS, this.nameFileNames, super.randomizeNames
                );
            } else if (this.letterStartNames) {
                if (HiddenOptionFlags.ALT_FIELD_NAME_CHARS) {
                    this.nameGenerator = new SequentialNameGenerator(
                            SequentialNameGenerator.LETTER_CHARS, SequentialNameGenerator.ALPHANUMERIC_CHARS, this.nameFileNames, super.randomizeNames
                    );
                } else {
                    this.nameGenerator = new SequentialNameGenerator(
                            SequentialNameGenerator.LETTER_UNDERSCORE_CHARS, SequentialNameGenerator.IDENTIFIER_CHARS, this.nameFileNames, super.randomizeNames
                    );
                }
            } else {
                this.nameGenerator = new SequentialNameGenerator(
                        SequentialNameGenerator.DIGIT_CHARS, SequentialNameGenerator.IDENTIFIER_CHARS, this.nameFileNames, super.randomizeNames
                );
            }
        }

        return this.nameGenerator.nextPrefixedName(this.namePrefix);
    }
}
