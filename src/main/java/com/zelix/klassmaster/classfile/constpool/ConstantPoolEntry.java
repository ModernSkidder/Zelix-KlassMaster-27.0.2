package com.zelix.klassmaster.classfile.constpool;

import com.zelix.klassmaster.classfile.ClassFileBase;
import com.zelix.klassmaster.classfile.ClassFileInputStream;
import com.zelix.klassmaster.classfile.MethodSignature;
import com.zelix.klassmaster.classfile.ProgramClass;
import com.zelix.klassmaster.classfile.hierarchy.ClassHierarchyNode;
import com.zelix.klassmaster.exceptions.ClassFileFormatException;
import com.zelix.klassmaster.util.BooleanFlag;
import com.zelix.klassmaster.util.ZKMAssert;
import com.zelix.klassmaster.util.ZKMStringUtils;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.DataOutputStream;
import java.io.IOException;
import java.util.*;

public abstract class ConstantPoolEntry implements Comparable {
    public static final Map PRIMITIVE_TYPE_NAMES;
    public static final Map PRIMITIVE_WRAPPER_CLASSES;
    public static final Map WRAPPER_TO_PRIMITIVE;
    private static int flowKey;

    static {
        if (getFlowKey() != 0) {
            setFlowKey();
        }

        PRIMITIVE_TYPE_NAMES = ZKMUtils.createHashMap(17);
        PRIMITIVE_WRAPPER_CLASSES = ZKMUtils.createHashMap(17);
        WRAPPER_TO_PRIMITIVE = ZKMUtils.createHashMap(17);
        PRIMITIVE_TYPE_NAMES.put("B", "byte");
        PRIMITIVE_TYPE_NAMES.put("C", "char");
        PRIMITIVE_TYPE_NAMES.put("D", "double");
        PRIMITIVE_TYPE_NAMES.put("F", "float");
        PRIMITIVE_TYPE_NAMES.put("I", "int");
        PRIMITIVE_TYPE_NAMES.put("J", "long");
        PRIMITIVE_TYPE_NAMES.put("S", "short");
        PRIMITIVE_TYPE_NAMES.put("Z", "boolean");
        PRIMITIVE_TYPE_NAMES.put("V", "void");
        PRIMITIVE_WRAPPER_CLASSES.put("B", "java/lang/Byte");
        PRIMITIVE_WRAPPER_CLASSES.put("C", "java/lang/Character");
        PRIMITIVE_WRAPPER_CLASSES.put("D", "java/lang/Double");
        PRIMITIVE_WRAPPER_CLASSES.put("F", "java/lang/Float");
        PRIMITIVE_WRAPPER_CLASSES.put("I", "java/lang/Integer");
        PRIMITIVE_WRAPPER_CLASSES.put("J", "java/lang/Long");
        PRIMITIVE_WRAPPER_CLASSES.put("S", "java/lang/Short");
        PRIMITIVE_WRAPPER_CLASSES.put("Z", "java/lang/Boolean");
        PRIMITIVE_WRAPPER_CLASSES.put("V", "java/lang/Void");
        WRAPPER_TO_PRIMITIVE.put("java/lang/Byte", "B");
        WRAPPER_TO_PRIMITIVE.put("java/lang/Character", "C");
        WRAPPER_TO_PRIMITIVE.put("java/lang/Double", "D");
        WRAPPER_TO_PRIMITIVE.put("java/lang/Float", "F");
        WRAPPER_TO_PRIMITIVE.put("java/lang/Integer", "I");
        WRAPPER_TO_PRIMITIVE.put("java/lang/Long", "J");
        WRAPPER_TO_PRIMITIVE.put("java/lang/Short", "S");
        WRAPPER_TO_PRIMITIVE.put("java/lang/Boolean", "Z");
        WRAPPER_TO_PRIMITIVE.put("java/lang/Void", "V");
    }

    public int index;
    public AbstractConstantPool constantPool;

    public ConstantPoolEntry(int index, AbstractConstantPool abstractConstantPool) {
        this.index = index;
        this.constantPool = abstractConstantPool;
    }

    public static ConstantPoolEntry readEntry(int value, ClassFileInputStream classFileInputStream,
            ConstantPool constantPool1) throws ClassFileFormatException, IOException {
        int value2 = classFileInputStream.readUnsignedByte();
        switch (value2) {
            case 1:
                return new ConstantUtf8(value, classFileInputStream, constantPool1);
            case 2:
            case 13:
            case 14:
            default:
                throw new ClassFileFormatException(
                        "Class file '" + constantPool1.getClassLocation() + "' is corrupt. Tag '" + value2 + "' at " + value + " is invalid (1)"
                );
            case 3:
                return new ConstantInteger(value, classFileInputStream, constantPool1);
            case 4:
                return new ConstantFloat(value, classFileInputStream, constantPool1);
            case 5:
                return new ConstantLong(value, classFileInputStream, constantPool1);
            case 6:
                return new ConstantDouble(value, classFileInputStream, constantPool1);
            case 7:
                return new ConstantClass(value, classFileInputStream, constantPool1);
            case 8:
                return new ConstantString(value, classFileInputStream, constantPool1);
            case 9:
                return new ConstantFieldref(value, classFileInputStream, constantPool1);
            case 10:
                return new ConstantMethodref(value, classFileInputStream, constantPool1);
            case 11:
                return new ConstantInterfaceMethodref(value, classFileInputStream, constantPool1);
            case 12:
                return new ConstantNameAndType(value, classFileInputStream, constantPool1);
            case 15:
                return new ConstantMethodHandle(value, classFileInputStream, constantPool1);
            case 16:
                return new ConstantMethodType(value, classFileInputStream, constantPool1);
            case 17:
                return new ConstantDynamic(value, classFileInputStream, constantPool1);
            case 18:
                return new ConstantInvokeDynamic(value, classFileInputStream, constantPool1);
            case 19:
                return new ConstantModule(value, classFileInputStream, constantPool1);
            case 20:
                return new ConstantPackage(value, classFileInputStream, constantPool1);
        }
    }

    public static boolean isMethodDescriptor(String text) {
        return text.charAt(0) == '(' && text.indexOf(")") > 0;
    }

    public static String getReturnDescriptor(String text) {
        return text.substring(text.indexOf(")") + 1);
    }

    public static String getWrapperClassName(Object context) {
        return (String) PRIMITIVE_WRAPPER_CLASSES.get(context);
    }

    public static String getTagName(ConstantPoolTag constantPoolTag) {
        switch (ConstantTagOrdinalSwitchMap.TAG_SWITCH_TABLE[constantPoolTag.ordinal()]) {
            case 1:
                return "CONSTANT_Utf8";
            case 2:
                return "CONSTANT_Integer";
            case 3:
                return "CONSTANT_Float";
            case 4:
                return "CONSTANT_Long";
            case 5:
                return "CONSTANT_Double";
            case 6:
                return "CONSTANT_Class";
            case 7:
                return "CONSTANT_String";
            case 8:
                return "CONSTANT_Fieldref";
            case 9:
                return "CONSTANT_Methodref";
            case 10:
                return "CONSTANT_InterfaceMethodref";
            case 11:
                return "CONSTANT_NameAndType";
            case 12:
                return "CONSTANT_MethodHandle";
            case 13:
                return "CONSTANT_MethodType";
            case 14:
                return "CONSTANT_Dynamic";
            case 15:
                return "CONSTANT_InvokeDynamic";
            case 16:
                return "CONSTANT_Module";
            case 17:
                return "CONSTANT_Package";
            default:
                return "";
        }
    }

    public static String getPrimitiveTypeName(Object context) {
        return (String) PRIMITIVE_TYPE_NAMES.get(context);
    }

    public static String getStackWrapperClassName(String text) {
        String text2 = text;
        Map map1;
        switch (text2.charAt(0)) {
            case 'B':
            case 'C':
            case 'S':
                text2 = "I";
                map1 = PRIMITIVE_WRAPPER_CLASSES;
                break;
            default:
                map1 = PRIMITIVE_WRAPPER_CLASSES;
        }

        return (String) map1.get(text2);
    }

    public static int countParameterSlots(List list1) {
        int index2 = 0;
        Iterator iterator = list1.iterator();

        while (iterator.hasNext()) {
            if (isWideType((String) iterator.next())) {
                index2 += 2;
            } else {
                index2++;
            }
        }

        return index2;
    }

    public static final String formatMemberSignature(String text, String text2) {
        StringBuilder stringBuilder = new StringBuilder();
        int index2 = text2.indexOf(41);
        if (index2 > -1) {
            stringBuilder.append(descriptorToJavaType(text2.substring(index2 + 1)));
            stringBuilder.append(' ');
            stringBuilder.append(text);
            stringBuilder.append('(');
            List list1 = getParameterJavaTypes(text2);
            int count = list1.size();

            for (int i = 0; i < count; i++) {
                stringBuilder.append((String) list1.get(i));
                if (i < count - 1) {
                    stringBuilder.append(", ");
                }
            }

            stringBuilder.append(')');
        } else {
            stringBuilder.append(descriptorToJavaType(text2));
            stringBuilder.append(' ');
            stringBuilder.append(text);
        }

        return stringBuilder.toString();
    }

    public static List getReferencedProgramClasses(String text) {
        ArrayList arrayList = new ArrayList();
        List list1 = getParameterAndReturnTypes(text);

        for (int i = 0; i < list1.size(); i++) {
            ProgramClass programClass1 = findProgramClassByDescriptor((String) list1.get(i));
            if (programClass1 != null) {
                arrayList.add(programClass1);
            }
        }

        return arrayList;
    }

    public static List parseParameterTypes(String text, boolean flag) {
        int value;
        String parameterPart;
        int be;
        be = ConstantPoolTag.getFlowSeed();
        parameterPart = MethodSignature.getParameterPart(text);
        value = be;
        be = (byte) (flag ? 1 : 0);
        label123:
        if (value == 0) {
            if (flag) {
                String text2 = parameterPart;
                if (value == 0) {
                    if (parameterPart.length() < 2) {
                        return null;
                    }

                    text2 = parameterPart;
                }

                be = text2.charAt(0);
                if (value == 0) {
                    if (be != 40) {
                        return null;
                    }

                    be = parameterPart.charAt(parameterPart.length() - 1);
                }

                if (value != 0) {
                    break label123;
                }

                if (be != 41) {
                    return null;
                }
            }

            be = parameterPart.length();
        }

        if (value == 0) {
            be = be >= 2 ? 1 : 0;
        }

        ZKMAssert.assertTrue(be != 0, new String[]{"'" + parameterPart + "' : '" + text + "'"});
        parameterPart = parameterPart.substring(1, parameterPart.indexOf(41));
        ArrayList arrayList = new ArrayList();

        while (true) {
            if (parameterPart.length() != 0) {
                if (value != 0) {
                    break;
                }

                int bc = 0;

                int bd;
                label99:
                {
                    label98:
                    {
                        while (true) {
                            if (parameterPart.charAt(bc) == '[') {
                                bc++;
                                if (value != 0) {
                                    break;
                                }

                                if (value == 0) {
                                    continue;
                                }
                            }

                            be = parameterPart.charAt(bc);
                            if (value != 0) {
                                break label98;
                            }

                            if (be == 76) {
                                bd = parameterPart.indexOf(59);
                                be = (byte) (flag ? 1 : 0);
                                if (value == 0) {
                                    if (!flag) {
                                        break label99;
                                    }

                                    be = bd;
                                }

                                if (value == 0) {
                                    if (be == -1) {
                                        return null;
                                    }

                                    be = bd;
                                }

                                if (be == bc + 1) {
                                    return null;
                                }
                                break label99;
                            }
                            break;
                        }

                        be = bc;
                    }

                    bd = be;
                }

                String text3 = parameterPart.substring(0, bd + 1);
                be = (byte) ((arrayList.add(text3)) ? 1 : 0);
                label79:
                if (value == 0) {
                    if (flag) {
                        be = text3.length();
                        if (value != 0) {
                            break label79;
                        }

                        if (be == 1 && PRIMITIVE_TYPE_NAMES.get(text3) == null) {
                            return null;
                        }
                    }

                    be = bd;
                }

                label72:
                {
                    if (be == parameterPart.length() - 1) {
                        parameterPart = "";
                        if (value == 0) {
                            break label72;
                        }
                    }

                    parameterPart = parameterPart.substring(bd + 1);
                }

                if (value == 0) {
                    continue;
                }
            }

            arrayList.trimToSize();
            break;
        }

        return arrayList;
    }

    public static List getParameterClassForNames(String text) {
        List list1 = getParameterTypes(text);
        int count = list1.size();

        for (int i = 0; i < count; i++) {
            String text2 = (String) list1.get(i);
            list1.set(i, toClassForNameFormat(text2));
        }

        return list1;
    }

    public static String descriptorToJavaType(String text, boolean flag) {
        return descriptorToJavaType(text, flag, true);
    }

    public static String stripClassDescriptor(String text) {
        int count = text.length();
        return count > 2 && text.charAt(0) == 'L' && text.charAt(count - 1) == ';' ? text.substring(1, count - 1) : text;
    }

    public static boolean isWideType(String text) {
        return text.equals("J") || text.equals("D");
    }

    public static int getCommaChar() {
        return 44;
    }

    public static String remapDescriptorClassNames(String text, HashMap hashMap) {
        int value = 0;
        String text2 = text;

        for (byte bc = 76; (value = text2.indexOf(bc, value)) != -1; bc = 76) {
            int value2 = text.indexOf(59, value);
            if (value2 == -1) {
                break;
            }

            String text3 = text.substring(value + 1, value2);
            String text4 = null;
            if (text3.indexOf(46) > 0 && text3.lastIndexOf(46) < text3.length() && text3.indexOf(47) == -1) {
                text4 = text3.replace('.', '/');
            }

            String text5 = (String) hashMap.get(text4 == null ? text3 : text4);
            if (text5 != null) {
                if (text4 != null) {
                    text5 = text5.replace('/', '.');
                }

                if (!text5.equals(text3)) {
                    text = text.substring(0, value + 1) + text5 + text.substring(value2);
                    value2 = value2 + text5.length() - text3.length();
                }
            }

            value = value2;
            text2 = text;
        }

        return text;
    }

    public static List getParameterTypes(String text) {
        return parseParameterTypes(text, false);
    }

    public static boolean isFieldDescriptor(String text) {
        if (text.indexOf(",") <= -1 && text.indexOf(93) <= -1 && text.indexOf(46) <= -1 && text.indexOf(" ") <= -1) {
            int index2 = 0;

            while (text.charAt(index2) == '[') {
                index2++;
            }

            String text2 = text.substring(index2);
            if (text2.startsWith("L")) {
                return text2.endsWith(";") || text2.length() > 2;
            }
            return text2.length() == 1 ? PRIMITIVE_TYPE_NAMES.containsKey(text2) : false;
        }
        return false;
    }

    public static List getParameterAndReturnTypes(String text) {
        List list1 = getParameterTypes(text);
        String returnDescriptor = getReturnDescriptor(text);
        list1.add(returnDescriptor);
        return list1;
    }

    public static String getWrapperPrimitiveDescriptor(Object context) {
        return (String) WRAPPER_TO_PRIMITIVE.get(context);
    }

    public static List getStackParameterTypes(ResolvedNameAndType resolvedNameAndType) {
        List list1 = getParameterTypes(resolvedNameAndType.getDescriptor());
        int count = list1.size();

        for (int i = 0; i < count; i++) {
            String text = (String) list1.get(i);
            if (text.equals("B") || text.equals("C") || text.equals("S") || text.equals("Z")) {
                list1.set(i, "I");
            }
        }

        return list1;
    }

    public static String toDescriptor(String text) {
        if (text.length() == 1) {
            return isPrimitiveDescriptor(text) ? text : "L" + text + ";";
        }

        int index2 = text.indexOf("[]");
        String text2;
        String text3;
        byte be;
        if (index2 > -1) {
            text2 = text.substring(0, index2);
            text3 = text2;
            be = 91;
        } else {
            text2 = text;
            text3 = text2;
            be = 91;
        }

        int index3 = text3.lastIndexOf(be);
        if (index3 > -1) {
            text2 = text2.substring(index3 + 1);
        }

        if (text2.length() == 1) {
            if (!isPrimitiveDescriptor(text2)) {
                text2 = "L" + text2 + ";";
            }
        } else {
            text2 = text2.replace('.', '/');
            if (!text2.startsWith("L") || !text2.endsWith(";")) {
                text2 = "L" + text2 + ";";
            }
        }

        int bc = 0;
        if (index2 > -1) {
            bc = ZKMStringUtils.countOccurrences(text, "[]");
        } else if (index3 > -1) {
            bc = index3 + 1;
        }

        for (int i = 0; i < bc; i++) {
            text2 = '[' + text2;
        }

        return text2;
    }

    public static List getParameterJavaTypes(String text) {
        java.util.List list2 = null;
        int flowSeed = ConstantPoolTag.getFlowSeed();
        List list1 = getParameterTypes(text);
        int value = flowSeed;
        int count = list1.size();
        int bc = 0;

        while (true) {
            if (bc < count) {
                list2 = list1;
                if (value != 0) {
                    break;
                }

                String text2 = (String) list1.get(bc);
                list1.set(bc, descriptorToJavaType(text2));
                bc++;
                if (value == 0) {
                    continue;
                }
            }

            list2 = list1;
            break;
        }

        return list2;
    }

    public static String descriptorToJavaType(String text, boolean flag, boolean flag2) {
        java.lang.String text2 = null;
        java.lang.String text3 = null;
        java.lang.String text4 = null;
        java.lang.String text5 = null;
        java.lang.String text6 = null;
        String text7;
        label109:
        {
            int flowSeed = ConstantPoolTag.getFlowSeed();
            int bd = text.indexOf(")");
            if (bd > -1) {
                text7 = text.substring(bd + 1);
                break label109;
            }

            text7 = text;
        }

        int be = 0;
        int bf = 0;

        byte bg;
        label113:
        {
            while (true) {
                if (bf < text7.length()) {

                    text6 = text7;

                    if (text7.charAt(bf) == '[') {
                        be++;
                        bf++;
                        continue;
                    }
                }

                text5 = text7;

                text7 = text7.substring(be);
                break;
            }

            text6 = text7;

            if (text6.charAt(0) == 'L') {
                bg = ((byte) (flag ? 1 : 0));
                int bi;
                if (flag) {
                    text4 = text7;
                    if (text7.length() <= 2) {
                        return null;
                    }

                    text4 = text7;

                    bi = text7.length();

                    if (text4.charAt(bi - 1) != ';') {
                        return null;
                    }
                }

                text4 = text7;
                bi = 1;

                text7 = text4.substring(bi, text7.length() - 1);
                bg = ((byte) (flag2 ? 1 : 0));

                if (bg == 0) {
                    break label113;
                }

                text7 = text7.replace('/', '.');
                break label113;
            }

            text5 = (String) PRIMITIVE_TYPE_NAMES.get(String.valueOf(text7.charAt(0)));

            String text8 = text5;
            if (flag) {
                text3 = text8;

                if (text8 == null) {
                    return null;
                }
            }

            text3 = text8;

            text7 = text3;
        }

        bg = 0;

        bf = bg;

        while (true) {
            if (bf < be) {
                text2 = text7 + "[]";

                text7 = text2;
                bf++;
                continue;
            }

            text2 = text7;
            break;
        }

        return text2;
    }

    public static ClassFileBase lookupClassByDescriptor(String text) {
        String text2 = ClassFileBase.extractClassName(text);
        if (text2 != null) {
            ClassFileBase classFileBase = ClassHierarchyNode.findClassFile(text2);
            if (classFileBase != null) {
                return classFileBase;
            }
        }

        return null;
    }

    public static String toClassForNameFormat(String text) {
        String text2 = text.replace('.', '/');
        StringBuilder stringBuilder = new StringBuilder();
        int index2 = 0;

        for (int i = 0; i < text.length() && text.charAt(i) == '['; i++) {
            index2++;
        }

        stringBuilder.append(text2.substring(0, index2));
        text2 = text2.substring(index2);
        if (text2.charAt(0) == 'L') {
            if (text2.length() <= 2 || text2.charAt(text2.length() - 1) != ';') {
                return null;
            }

            if (index2 != 0) {
                text2 = text2.replace('/', '.');
            }

            stringBuilder.append(text2);
        } else {
            stringBuilder.append(text2.charAt(0));
        }

        return stringBuilder.toString();
    }

    public static void setFlowKey() {
        flowKey = 43;
    }

    public static boolean isPrimitiveDescriptor(String text) {
        return text.length() == 1 && PRIMITIVE_TYPE_NAMES.containsKey(text);
    }

    public static ConstantPoolEntry readLibraryEntry(int value, ClassFileInputStream classFileInputStream,
            AbstractConstantPool abstractConstantPool) throws ClassFileFormatException, IOException {
        int value2 = classFileInputStream.readUnsignedByte();
        switch (value2) {
            case 1:
                return new ConstantUtf8(value, classFileInputStream, abstractConstantPool);
            case 2:
            case 13:
            case 14:
            default:
                throw new ClassFileFormatException(
                        "Class file '" + abstractConstantPool.getClassLocation() + "' is corrupt. Tag '" + value2 + "' at " + value + " is invalid (2)"
                );
            case 3:
                return new ConstantInteger(value, classFileInputStream, abstractConstantPool);
            case 4:
                return new ConstantFloat(value, classFileInputStream, abstractConstantPool);
            case 5:
                return new ConstantLong(value, classFileInputStream, abstractConstantPool);
            case 6:
                return new ConstantDouble(value, classFileInputStream, abstractConstantPool);
            case 7:
                return new ConstantClass(value, classFileInputStream, abstractConstantPool);
            case 8:
                return new ConstantString(value, classFileInputStream, abstractConstantPool);
            case 9:
                return new ConstantFieldref(value, classFileInputStream, abstractConstantPool);
            case 10:
                return new ConstantMethodref(value, classFileInputStream, abstractConstantPool);
            case 11:
                return new ConstantInterfaceMethodref(value, classFileInputStream, abstractConstantPool);
            case 12:
                return new ConstantNameAndType(value, classFileInputStream, abstractConstantPool);
            case 15:
                return new ConstantMethodHandle(value, classFileInputStream, abstractConstantPool);
            case 16:
                return new ConstantMethodType(value, classFileInputStream, abstractConstantPool);
            case 17:
                return new ConstantDynamic(value, classFileInputStream, abstractConstantPool);
            case 18:
                return new ConstantInvokeDynamic(value, classFileInputStream, abstractConstantPool);
            case 19:
                return new ConstantModule(value, classFileInputStream, abstractConstantPool);
            case 20:
                return new ConstantPackage(value, classFileInputStream, abstractConstantPool);
        }
    }

    public static int getFlowKey() {
        return flowKey;
    }

    public static String parseClassNameCandidate(String text) {
        String text2 = text;
        int count = text2.length();
        if (text2.endsWith(";")) {
            StringBuffer stringBuffer = new StringBuffer();
            String text3;
            int bi;
            if (!text2.startsWith("[")) {
                if (!text2.startsWith("L")) {
                    return null;
                }

                stringBuffer.append('L');
                text3 = text2;
                bi = stringBuffer.length();
            } else {
                stringBuffer.append('[');

                for (int i = 1; i < count; i++) {
                    char bc = text2.charAt(i);
                    if (bc != '[') {
                        if (bc != 'L') {
                            return null;
                        }

                        stringBuffer.append('L');
                        break;
                    }

                    stringBuffer.append('[');
                }

                text3 = text2;
                bi = stringBuffer.length();
            }

            text2 = text3.substring(bi, count - 1);
        }

        String text4;
        if (text2.indexOf(46) != -1) {
            text4 = text2.replace('.', '/');
        } else {
            text4 = text2;
        }

        int bh = text2.length();
        int bd = text2.indexOf(46);
        int be = text2.lastIndexOf(46);
        int bf = text2.indexOf(47);
        int bg = text2.lastIndexOf(47);
        return text4.length() < 3
                || !Character.isJavaIdentifierStart(text4.charAt(0))
                || (bd <= 0 || be >= bh - 1 || bf != -1) && (bf <= 0 || bg >= bh - 1 || bd != -1)
                ? null
                : text4;
    }

    public static String descriptorToJavaType(String text) {
        return descriptorToJavaType(text, false, true);
    }

    public static boolean isValidMethodDescriptor(String text) {
        if (text.length() < 2 || text.charAt(0) != '(' || text.indexOf(")") == -1) {
            return false;
        }

        if (text.indexOf(",") <= -1 && text.indexOf("]") <= -1 && text.indexOf(" ") <= -1) {
            String text2 = text.substring(1, text.lastIndexOf(")"));
            if (text.lastIndexOf(")") < text.length() - 1) {
                text2 = text2 + text.substring(text.lastIndexOf(")") + 1);
            }

            while (text2.length() != 0) {
                int index2 = 0;

                while (text2.charAt(index2) == '[') {
                    index2++;
                }

                int value;
                if (text2.charAt(index2) == 'L') {
                    value = text2.indexOf(59);
                    if (value == -1 || value == index2 + 1) {
                        return false;
                    }
                } else {
                    value = index2;
                }

                String text3 = text2.substring(0, value + 1);
                if (text3.length() == 1 && PRIMITIVE_TYPE_NAMES.get(text3) == null) {
                    return false;
                }

                if (value == text2.length() - 1) {
                    text2 = "";
                } else {
                    text2 = text2.substring(value + 1);
                }
            }

            return true;
        }
        return false;
    }

    public static ProgramClass findProgramClassByDescriptor(String text) {
        String text2 = ClassFileBase.extractClassName(text);
        if (text2 != null) {
            ProgramClass programClass1 = ClassHierarchyNode.findProgramClass(text2);
            if (programClass1 != null) {
                return programClass1;
            }
        }

        return null;
    }

    public static String remapClassNameString(String text, Map map1, BooleanFlag booleanFlag) {
        booleanFlag.setValue(false);
        String text2 = text;
        int count = text2.length();
        StringBuilder stringBuilder = null;
        String text3 = null;
        if (text2.endsWith(";")) {
            stringBuilder = new StringBuilder();
            if (text2.startsWith("[")) {
                stringBuilder.append('[');

                for (int i = 1; i < count; i++) {
                    char bc = text2.charAt(i);
                    if (bc != '[') {
                        if (bc != 'L') {
                            return text;
                        }

                        stringBuilder.append('L');
                        break;
                    }

                    stringBuilder.append('[');
                }
            } else {
                if (!text2.startsWith("L")) {
                    return text;
                }

                stringBuilder.append('L');
            }

            text3 = ";";
            text2 = text2.substring(stringBuilder.length(), count - 1);
        }

        boolean flag = false;
        String text4;
        if (text2.indexOf(46) != -1 && text2.indexOf(47) == -1) {
            text4 = text2.replace('.', '/');
            flag = true;
        } else {
            text4 = text2;
        }

        String text5 = (String) map1.get(text4);
        booleanFlag.setValue(text5 != null);
        int bd = text2.length();
        int be = text2.indexOf(46);
        int bf = text2.lastIndexOf(46);
        int bg = text2.indexOf(47);
        int bh = text2.lastIndexOf(47);
        if (text5 != null && !text5.equals(text4) && text4.length() >= 3 && Character.isJavaIdentifierStart(text4.charAt(0)) && (be > 0 && bf < bd - 1 && bg == -1 || bg > 0 && bh < bd - 1 && be == -1)) {
            if (flag) {
                text5 = text5.replace('/', '.');
            }

            StringBuilder stringBuilder1 = new StringBuilder();
            if (stringBuilder != null) {
                stringBuilder1.append(stringBuilder.toString());
            }

            stringBuilder1.append(text5);
            if (text3 != null) {
                stringBuilder1.append(text3);
            }

            return stringBuilder1.toString();
        }
        return text;
    }

    public static List getReferencedClasses(String text) {
        ArrayList arrayList = new ArrayList();
        List list1 = getParameterAndReturnTypes(text);

        for (int i = 0; i < list1.size(); i++) {
            ClassFileBase classFileBase = lookupClassByDescriptor((String) list1.get(i));
            if (classFileBase != null) {
                if (classFileBase.isMultiRelease()) {
                    arrayList.addAll(classFileBase.getAllVersions());
                } else {
                    arrayList.add(classFileBase);
                }
            }
        }

        return arrayList;
    }

    public static String remapQualifiedName(String text, Map map1, boolean flag) {
        if (text != null && text.length() != 0) {
            boolean flag2 = false;
            if (text.indexOf(".") > -1 && text.indexOf("/") == -1) {
                flag2 = true;
            }

            String text2 = flag2 ? text.replace(".", "/") : text;
            String text3;
            if (flag) {
                text3 = (String) ZKMUtils.mapOrSelf(text2, map1);
            } else if ((text.indexOf(".") != -1 || text.indexOf("/") != -1)
                    && (text.indexOf(".") == -1 || text.indexOf("/") == -1)
                    && text.charAt(0) != '.'
                    && text.charAt(0) != '/'
                    && text.charAt(text.length() - 1) != '.'
                    && text.charAt(text.length() - 1) != '/') {
                text3 = text.replace(".", "/");
                StringTokenizer stringTokenizer = new StringTokenizer(text3, "/");
                boolean flag3 = true;

                while (stringTokenizer.hasMoreTokens()) {
                    String text4 = stringTokenizer.nextToken();
                    if (!ConstantPool.isIdentifierPath(text4)) {
                        flag3 = false;
                        break;
                    }

                    if (text4.length() < 2) {
                        flag3 = false;
                        break;
                    }
                }

                if (flag3) {
                    text3 = (String) ZKMUtils.mapOrSelf(text2, map1);
                } else {
                    text3 = text;
                }
            } else {
                text3 = text;
            }

            return flag2 ? text3.replace("/", ".") : text3;
        }
        return text;
    }

    public static String getStackReturnType(ResolvedNameAndType resolvedNameAndType) {
        String descriptor = resolvedNameAndType.getDescriptor();
        String returnDescriptor;
        if (isMethodDescriptor(descriptor)) {
            returnDescriptor = getReturnDescriptor(descriptor);
        } else {
            returnDescriptor = descriptor;
        }

        if (returnDescriptor.equals("V")) {
            return null;
        }
        return !returnDescriptor.equals("B") && !returnDescriptor.equals("C") && !returnDescriptor.equals("S") && !returnDescriptor.equals("Z") ? returnDescriptor : "I";
    }

    public boolean isLongOrDouble() {
        ConstantPoolTag constantPoolTag = this.getTag();
        return constantPoolTag.equals(ConstantPoolTag.LONG) || constantPoolTag.equals(ConstantPoolTag.DOUBLE);
    }

    @Override
    public int compareTo(Object constantPoolEntry) {
        return this.compareIndex((ConstantPoolEntry) constantPoolEntry);
    }

    @Override
    public final boolean equals(Object context) {
        return super.equals(context);
    }

    public abstract ConstantPoolTag getTag();

    public int compareIndex(ConstantPoolEntry constantPoolEntry1) {
        if (this.index < constantPoolEntry1.index) {
            return -1;
        }
        return this.index == constantPoolEntry1.index ? 0 : 1;
    }

    public final int getIndex() {
        return this.index;
    }

    public final void setIndex(int index) {
        this.index = index;
    }

    public abstract void writeTo(DataOutputStream dataOutputStream) throws IOException;

    public boolean isUnresolved() {
        return false;
    }

    public String getDisplayString() {
        return this.getValueString();
    }

    public boolean isWellFormed() {
        return true;
    }

    public final ClassFileBase getOwnerClass() {
        return this.constantPool.getClassFile();
    }

    public void writeRemappedTo(DataOutputStream dataOutputStream, Map map1) throws IOException {
        this.writeTo(dataOutputStream);
    }

    public final String getOwnerJavaName() {
        return this.constantPool.getExternalClassName();
    }

    public final String getOwnerClassName() {
        return this.constantPool.getClassName();
    }

    public int getSlotCount() {
        return 1;
    }

    public final String getOwnerLocationDescription() {
        return this.constantPool.getClassLocationDescription();
    }

    public String getAbbreviatedValue() {
        return this.getValueString();
    }

    public String getValueString() {
        return "";
    }

    public final ClassFileBase selectVersionedClass(ClassFileBase classFileBase) {
        ClassFileBase classFileBase2 = this.getOwnerClass();
        ClassFileBase classFileBase1;
        if (classFileBase2.isVersionedVariant() && classFileBase.hasVersionedVariants()) {
            classFileBase1 = classFileBase.selectVersionForRelease(classFileBase2.getReleaseVersion());
        } else {
            classFileBase1 = classFileBase;
        }

        return classFileBase1;
    }

    @Override
    public final int hashCode() {
        return super.hashCode();
    }

    public final String getOwnerFilePath() {
        return this.constantPool.getClassLocation();
    }

    public final ProgramClass selectVersionedProgramClass(ProgramClass programClass1) {
        return (ProgramClass) this.selectVersionedClass(programClass1);
    }
}
