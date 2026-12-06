package com.zelix.klassmaster.classfile.hierarchy;

import com.zelix.klassmaster.classfile.ClassFileBase;
import com.zelix.klassmaster.classfile.insn.VerifierType;
import com.zelix.klassmaster.config.HiddenOptionFlags;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.util.SyncIndexedSet;
import com.zelix.klassmaster.util.TwoKeyMap;
import com.zelix.klassmaster.util.ZKMStringUtils;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Map;

public class CommonSuperTypeResolver {
    public final TwoKeyMap commonSuperTypeCache = new TwoKeyMap(HiddenOptionFlags.USE_PARALLEL);
    private final ClassHierarchyQuery hierarchyQuery;
    private final ClassResolver classResolver;
    private Map versionByThread = ZKMUtils.createHashMap();

    public CommonSuperTypeResolver(ClassHierarchyQuery classHierarchyQuery, ClassResolver classResolver1) {
        this.hierarchyQuery = classHierarchyQuery;
        this.classResolver = classResolver1;
    }

    public static String toClassDescriptor(String text) {
        return text.charAt(text.length() - 1) != ';' ? 'L' + text + ';' : text;
    }

    public static String stripClassDescriptor(String text) {
        int count = text.length();
        if (text.charAt(0) == 'L' && text.charAt(count - 1) == ';') {
            text = text.substring(1, count - 1);
        }

        return text;
    }

    public boolean isInterfaceType(VerifierType verifierType, String text) throws ZKMException, IOException {
        String text2 = stripClassDescriptor(verifierType.getDescriptor());
        return text2.charAt(0) == '[' ? false : this.classResolver.getVersionedClass(text2, this.getThreadVersion(), text).isInterface();
    }

    public void clearCache() {
        this.commonSuperTypeCache.clear();
    }

    public String getCommonArraySuperType(String text, String text2, String text3) throws ZKMException, IOException {
        int index = text.lastIndexOf("[") + 1;
        int count = text2.lastIndexOf("[") + 1;
        String text4 = text.substring(index);
        String text5 = text2.substring(count);
        if (index != count) {
            String text6;
            if (index < count) {
                text6 = text4;
            } else {
                text6 = text5;
            }

            return text6.startsWith("L") && text6.endsWith(";")
                    ? ZKMStringUtils.pad("", 76, Math.min(index, count), 91) + "Ljava/lang/Object;"
                    : ZKMStringUtils.pad("", 76, Math.min(index, count) - 1, 91) + "Ljava/lang/Object;";
        } else if (text4.length() == 1 && text5.length() == 1) {
            if (text4.equals(text5)) {
                return text;
            }
            return index == 1 ? "Ljava/lang/Object;" : ZKMStringUtils.pad("", 76, index - 1, 91) + "Ljava/lang/Object;";
        } else {
            String text7;
            if (text4.length() != 1) {
                if (text5.length() != 1) {
                    String commonSuperType = this.getCommonSuperType(text4, text5, text3);
                    return ZKMStringUtils.pad(commonSuperType, 82, commonSuperType.length() + index, 91);
                }

                text7 = "Ljava/lang/Object;";
            } else {
                text7 = "Ljava/lang/Object;";
            }

            return text7;
        }
    }

    public boolean isArrayAssignableTo(String text, String text2, String text3) throws ZKMException, IOException {
        int index = text.lastIndexOf("[") + 1;
        int count = text2.lastIndexOf("[") + 1;
        String text4 = text.substring(index);
        String text5 = text2.substring(count);
        if (index < count) {
            return false;
        } else if (index > count) {
            return text5.equals("Ljava/lang/Object;");
        } else if (text4.length() == 1 && text5.length() == 1) {
            return text4.equals(text5);
        } else {
            return text4.length() != 1 && text5.length() != 1 ? this.isAssignableTo(text4, text5, text3) : false;
        }
    }

    public boolean isAssignableTo(String text, String text2, String text3) throws ZKMException, IOException {
        if (text.equals(text2)) {
            return true;
        }

        text = stripClassDescriptor(text);
        text2 = stripClassDescriptor(text2);
        Integer integer = this.getThreadVersion();
        if (text.charAt(0) == '[') {
            if (text2.charAt(0) == '[') {
                return this.isArrayAssignableTo(text, text2, text3);
            }

            ClassFileBase classFileBase2 = this.classResolver.getVersionedClass(text2, integer, text3);
            return classFileBase2.isInterface() ? text2.equals("java/lang/Cloneable") : text2.equals("java/lang/Object");
        }
        if (text2.charAt(0) == '[') {
            return false;
        }
        ClassFileBase classFileBase = this.classResolver.getVersionedClass(text, integer, text3);
        ClassFileBase classFileBase1 = this.classResolver.getVersionedClass(text2, integer, text3);
        if (classFileBase.isInterface()) {
            return classFileBase1.isInterface() ? this.isSameOrImplements(text, text2) : text2.equals("java/lang/Object");
        }
        if (classFileBase1.isInterface()) {
            if (HiddenOptionFlags.LENIENT_INTERFACE_SUPERTYPE) {
                return !this.isSameOrImplements(text, text2) ? text.equals("java/lang/Object") : true;
            }
            return this.isSameOrImplements(text, text2);
        }
        return this.isSameOrSubclass(text, text2);
    }

    public boolean isSameOrImplements(String text, String text2) throws ZKMException, IOException {
        return text.equals(text2) ? true : this.hierarchyQuery.implementsInterface(text, text2);
    }

    public Integer getThreadVersion() {
        return (Integer) this.versionByThread.get(ZKMUtils.getCurrentThreadId());
    }

    public void setThreadVersion(Object context) {
        this.versionByThread.put(ZKMUtils.getCurrentThreadId(), context);
    }

    public String getCommonSuperType(String text, String text2, String text3) throws ZKMException, IOException {
        Integer integer = this.getThreadVersion();
        if (text.equals(text2)) {
            return text;
        }

        String commonArraySuperType = (String) this.commonSuperTypeCache.getValue(text, text2);
        if (commonArraySuperType != null) {
            return commonArraySuperType;
        }

        String text4 = stripClassDescriptor(text);
        String text5 = stripClassDescriptor(text2);
        TwoKeyMap twoKeyMap;
        if (text4.charAt(0) == '[') {
            if (text5.charAt(0) == '[') {
                commonArraySuperType = this.getCommonArraySuperType(text4, text5, text3);
                twoKeyMap = this.commonSuperTypeCache;
            } else {
                ClassFileBase classFileBase1 = this.classResolver.getVersionedClass(text5, integer, text3);
                if (classFileBase1.isInterface()) {
                    if (text5.equals("java/lang/Cloneable")) {
                        commonArraySuperType = "Ljava/lang/Cloneable;";
                        twoKeyMap = this.commonSuperTypeCache;
                    } else {
                        commonArraySuperType = "Ljava/lang/Object;";
                        twoKeyMap = this.commonSuperTypeCache;
                    }
                } else {
                    commonArraySuperType = "Ljava/lang/Object;";
                    twoKeyMap = this.commonSuperTypeCache;
                }
            }
        } else if (text5.charAt(0) == '[') {
            ClassFileBase classFileBase = this.classResolver.getVersionedClass(text4, integer, text3);
            if (classFileBase.isInterface()) {
                if (text4.equals("java/lang/Cloneable")) {
                    commonArraySuperType = "Ljava/lang/Cloneable;";
                    twoKeyMap = this.commonSuperTypeCache;
                } else {
                    commonArraySuperType = "Ljava/lang/Object;";
                    twoKeyMap = this.commonSuperTypeCache;
                }
            } else {
                commonArraySuperType = "Ljava/lang/Object;";
                twoKeyMap = this.commonSuperTypeCache;
            }
        } else {
            ClassFileBase classFileBase2 = this.classResolver.getVersionedClass(text4, integer, text3);
            ClassFileBase classFileBase3 = this.classResolver.getVersionedClass(text5, integer, text3);
            if (!classFileBase2.isInterface() && !classFileBase3.isInterface()) {
                ArrayList arrayList = classFileBase2.getSuperclassChain(this.classResolver, integer);
                ArrayList arrayList1 = classFileBase3.getSuperclassChain(this.classResolver, integer);
                int count = arrayList.size();
                if (arrayList1.contains(text4)) {
                    commonArraySuperType = toClassDescriptor(text4);
                    twoKeyMap = this.commonSuperTypeCache;
                } else if (arrayList.contains(text5)) {
                    commonArraySuperType = toClassDescriptor(text5);
                    twoKeyMap = this.commonSuperTypeCache;
                } else {
                    for (int i = 0; i < count; i++) {
                        String text6 = (String) arrayList.get(i);
                        if (arrayList1.indexOf(text6) != -1) {
                            commonArraySuperType = toClassDescriptor(text6);
                            if (commonArraySuperType.equals("Ljava/lang/Object;")) {
                                commonArraySuperType = this.findCommonInterface(text4, classFileBase2, text5, classFileBase3);
                            }
                            break;
                        }
                    }

                    if (commonArraySuperType == null) {
                        commonArraySuperType = "Ljava/lang/Object;";
                        twoKeyMap = this.commonSuperTypeCache;
                    } else {
                        twoKeyMap = this.commonSuperTypeCache;
                    }
                }
            } else {
                commonArraySuperType = this.findCommonInterface(text4, classFileBase2, text5, classFileBase3);
                twoKeyMap = this.commonSuperTypeCache;
            }
        }

        twoKeyMap.putValue(text, text2, commonArraySuperType);
        this.commonSuperTypeCache.putValue(text2, text, commonArraySuperType);
        return commonArraySuperType;
    }

    public ClassResolver getClassResolver() {
        return this.classResolver;
    }

    public ClassHierarchyQuery getHierarchyQuery() {
        return this.hierarchyQuery;
    }

    public String mergeVerifierTypes(VerifierType verifierType, VerifierType verifierType1,
            String text) throws ZKMException, IOException {
        return this.getCommonSuperType(verifierType.getDescriptor(), verifierType1.getDescriptor(), text);
    }

    public boolean isVerifierTypeAssignable(VerifierType verifierType, VerifierType verifierType1,
            String text) throws ZKMException, IOException {
        return this.isAssignableTo(verifierType.getDescriptor(), verifierType1.getDescriptor(), text);
    }

    public String findCommonInterface(String text, ClassFileBase classFileBase, String text2,
            ClassFileBase classFileBase1) throws ZKMException, IOException {
        Integer integer = this.getThreadVersion();
        String text3 = null;
        SyncIndexedSet syncIndexedSet = classFileBase.collectAllInterfaces(this.classResolver, integer);
        SyncIndexedSet syncIndexedSet1 = classFileBase1.collectAllInterfaces(this.classResolver, integer);
        int count = syncIndexedSet.size();
        if (classFileBase.isInterface() && syncIndexedSet1.contains(text)) {
            text3 = toClassDescriptor(text);
        }

        if (text3 == null && classFileBase1.isInterface() && syncIndexedSet.contains(text2)) {
            text3 = toClassDescriptor(text2);
        }

        if (text3 == null) {
            for (int i = 0; i < count; i++) {
                String text4 = (String) syncIndexedSet.getElementAt(i);
                if (syncIndexedSet1.indexOfElement(text4) != -1) {
                    text3 = toClassDescriptor(text4);
                    break;
                }
            }

            if (text3 == null) {
                text3 = "Ljava/lang/Object;";
            }
        }

        return text3;
    }

    public boolean isDescriptorAssignable(String text, String text2) throws ZKMException, IOException {
        if (text.equals(text2)) {
            return true;
        }

        if (text.length() > 1 && text2.length() > 1) {
            return this.isAssignableTo(text, text2, null);
        }

        if (text.length() == 1 && text2.length() == 1) {
            char character = text.charAt(0);
            char character2 = text2.charAt(0);
            switch (character) {
                case 'B':
                    return character2 == 'B' || character2 == 'C' || character2 == 'I' || character2 == 'J';
                case 'C':
                    return character2 == 'C' || character2 == 'I' || character2 == 'J';
                case 'D':
                    return character2 == 'D';
                case 'E':
                case 'G':
                case 'H':
                case 'K':
                case 'L':
                case 'M':
                case 'N':
                case 'O':
                case 'P':
                case 'Q':
                case 'R':
                case 'T':
                case 'U':
                case 'W':
                case 'X':
                case 'Y':
                default:
                    return false;
                case 'F':
                    return character2 == 'F' || character2 == 'D';
                case 'I':
                    return character2 == 'I' || character2 == 'J';
                case 'J':
                    return character2 == 'J';
                case 'S':
                    return character2 == 'S' || character2 == 'I' || character2 == 'J';
                case 'V':
                    return character2 == 'V';
                case 'Z':
                    return character2 == 'Z';
            }
        } else {
            return false;
        }
    }

    public Integer clearThreadVersion() {
        return (Integer) this.versionByThread.remove(ZKMUtils.getCurrentThreadId());
    }

    public boolean isSameOrSubclass(String text, String text2) throws ZKMException, IOException {
        return text.equals(text2) ? true : this.hierarchyQuery.isSubclass(text, text2);
    }
}
