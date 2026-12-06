package com.zelix.klassmaster.classfile;

import com.zelix.klassmaster.classfile.constpool.ConstantPoolEntry;
import com.zelix.klassmaster.classfile.hierarchy.ClassHierarchyQuery;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.util.ZKMAssert;
import com.zelix.klassmaster.util.ZKMStringUtils;
import com.zelix.klassmaster.util.ZKMUtils;

import java.beans.Introspector;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.StringTokenizer;

public class MethodSignature extends MemberSignatureBase {
    public static final Map PRIMITIVE_TYPE_DESCRIPTORS = ZKMUtils.createHashMap(17);
    public static final MethodSignature DEFAULT_CONSTRUCTOR = new MethodSignature("<init>()V");
    public static final MethodSignature STATIC_INITIALIZER = new MethodSignature("<clinit>()V");
    public static final MethodSignature MAIN_METHOD = new MethodSignature("main([Ljava/lang/String;)V");
    private static final Set METHOD_HANDLE_POLYMORPHIC_NAMES;
    private static final Set VAR_HANDLE_POLYMORPHIC_NAMES;

    static {
        new MethodSignature("invoke([Ljava/lang/Object;)Ljava/lang/Object;");
        new MethodSignature("invokeExact([Ljava/lang/Object;)Ljava/lang/Object;");
        METHOD_HANDLE_POLYMORPHIC_NAMES = ZKMUtils.createHashSet();
        VAR_HANDLE_POLYMORPHIC_NAMES = ZKMUtils.createHashSet();
        PRIMITIVE_TYPE_DESCRIPTORS.put("byte", "B");
        PRIMITIVE_TYPE_DESCRIPTORS.put("char", "C");
        PRIMITIVE_TYPE_DESCRIPTORS.put("double", "D");
        PRIMITIVE_TYPE_DESCRIPTORS.put("float", "F");
        PRIMITIVE_TYPE_DESCRIPTORS.put("int", "I");
        PRIMITIVE_TYPE_DESCRIPTORS.put("long", "J");
        PRIMITIVE_TYPE_DESCRIPTORS.put("short", "S");
        PRIMITIVE_TYPE_DESCRIPTORS.put("boolean", "Z");
        PRIMITIVE_TYPE_DESCRIPTORS.put("void", "V");
        METHOD_HANDLE_POLYMORPHIC_NAMES.add("invoke");
        METHOD_HANDLE_POLYMORPHIC_NAMES.add("invokeExact");
        METHOD_HANDLE_POLYMORPHIC_NAMES.add("invokeBasic");
        METHOD_HANDLE_POLYMORPHIC_NAMES.add("linkToVirtual");
        METHOD_HANDLE_POLYMORPHIC_NAMES.add("linkToStatic");
        METHOD_HANDLE_POLYMORPHIC_NAMES.add("linkToSpecial");
        METHOD_HANDLE_POLYMORPHIC_NAMES.add("linkToInterface");
        VAR_HANDLE_POLYMORPHIC_NAMES.add("get");
        VAR_HANDLE_POLYMORPHIC_NAMES.add("set");
        VAR_HANDLE_POLYMORPHIC_NAMES.add("getVolatile");
        VAR_HANDLE_POLYMORPHIC_NAMES.add("setVolatile");
        VAR_HANDLE_POLYMORPHIC_NAMES.add("getOpaque");
        VAR_HANDLE_POLYMORPHIC_NAMES.add("setOpaque");
        VAR_HANDLE_POLYMORPHIC_NAMES.add("getAcquire");
        VAR_HANDLE_POLYMORPHIC_NAMES.add("setRelease");
        VAR_HANDLE_POLYMORPHIC_NAMES.add("compareAndSet");
        VAR_HANDLE_POLYMORPHIC_NAMES.add("compareAndExchange");
        VAR_HANDLE_POLYMORPHIC_NAMES.add("compareAndExchangeAcquire");
        VAR_HANDLE_POLYMORPHIC_NAMES.add("compareAndExchangeRelease");
        VAR_HANDLE_POLYMORPHIC_NAMES.add("weakCompareAndSet");
        VAR_HANDLE_POLYMORPHIC_NAMES.add("weakCompareAndSetPlain");
        VAR_HANDLE_POLYMORPHIC_NAMES.add("weakCompareAndSetAcquire");
        VAR_HANDLE_POLYMORPHIC_NAMES.add("weakCompareAndSetRelease");
        VAR_HANDLE_POLYMORPHIC_NAMES.add("getAndSet");
        VAR_HANDLE_POLYMORPHIC_NAMES.add("getAndSetAcquire");
        VAR_HANDLE_POLYMORPHIC_NAMES.add("getAndSetRelease");
        VAR_HANDLE_POLYMORPHIC_NAMES.add("getAndAdd");
        VAR_HANDLE_POLYMORPHIC_NAMES.add("getAndAddAcquire");
        VAR_HANDLE_POLYMORPHIC_NAMES.add("getAndAddReleasegetAndAddRelease");
        VAR_HANDLE_POLYMORPHIC_NAMES.add("getAndBitwiseOr");
        VAR_HANDLE_POLYMORPHIC_NAMES.add("getAndBitwiseOrAcquire");
        VAR_HANDLE_POLYMORPHIC_NAMES.add("getAndBitwiseOrRelease");
        VAR_HANDLE_POLYMORPHIC_NAMES.add("getAndBitwiseAnd");
        VAR_HANDLE_POLYMORPHIC_NAMES.add("getAndBitwiseAndAcquire");
        VAR_HANDLE_POLYMORPHIC_NAMES.add("getAndBitwiseAndRelease");
        VAR_HANDLE_POLYMORPHIC_NAMES.add("getAndBitwiseXor");
        VAR_HANDLE_POLYMORPHIC_NAMES.add("getAndBitwiseXorAcquire");
        VAR_HANDLE_POLYMORPHIC_NAMES.add("getAndBitwiseXorRelease");
    }

    private final String returnDescriptor;
    private final int hash;
    private FieldNameTypeSignature nameTypeSignature;

    public MethodSignature(MemberSignatureBase memberSignatureBase) {
        super(memberSignatureBase);
        if (memberSignatureBase instanceof MethodSignature) {
            MethodSignature methodSignature2 = (MethodSignature) memberSignatureBase;
            this.returnDescriptor = methodSignature2.returnDescriptor;
        } else if (memberSignatureBase instanceof FieldNameTypeSignature) {
            FieldNameTypeSignature fieldNameTypeSignature = (FieldNameTypeSignature) memberSignatureBase;
            this.returnDescriptor = fieldNameTypeSignature.getReturnDescriptor();
            ZKMAssert.assertNotNull(this.returnDescriptor, "Null return type in '" + this.name + this.parameterDescriptor + "'");
        } else {
            this.returnDescriptor = null;
        }

        this.hash = (this.name + this.parameterDescriptor + this.returnDescriptor).hashCode();
    }

    public MethodSignature(String text, String text2) {
        super(text, text2);
        this.returnDescriptor = text2.substring(this.parameterDescriptor.length()).intern();
        this.hash = (text + this.parameterDescriptor + this.returnDescriptor).hashCode();
    }

    private MethodSignature(String text, String text2, String text3, int hash,
            FieldNameTypeSignature fieldNameTypeSignature) {
        super(text, text2);
        this.returnDescriptor = text3.intern();
        this.hash = hash;
        this.nameTypeSignature = fieldNameTypeSignature;
    }

    public MethodSignature(String text, String text2, String text3) {
        super(text, text2);
        this.returnDescriptor = text3.intern();
        this.hash = (text + text2 + text3).hashCode();
    }

    public MethodSignature(String text) {
        this(text.substring(0, text.indexOf("(")), text.substring(text.indexOf("(")));
    }

    public static List splitParameterDescriptors(String text) {
        return ConstantPoolEntry.getParameterTypes(text);
    }

    public static String formatParameterTypes(String text, Map map1) {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append('(');
        List list1 = ConstantPoolEntry.getParameterTypes(text);
        int count = list1.size();

        for (int i = 0; i < count; i++) {
            String text2 = (String) list1.get(i);
            stringBuilder.append(descriptorToJavaType(text2, map1));
            if (i + 1 < count) {
                stringBuilder.append(", ");
            }
        }

        return stringBuilder.append(')').toString();
    }

    public static String parseParameterList(String text, Map map1) {
        String text2;
        if (text != null) {
            if (text.length() != 0) {
                StringBuffer stringBuffer = new StringBuffer();
                stringBuffer.append("(");
                StringTokenizer stringTokenizer = new StringTokenizer(text, ",");

                while (stringTokenizer.hasMoreTokens()) {
                    String text3 = stringTokenizer.nextToken().trim();
                    stringBuffer.append(javaTypeToDescriptor(text3, map1));
                }

                return stringBuffer.append(')').toString();
            }

            text2 = "()";
        } else {
            text2 = "()";
        }

        return text2;
    }

    public static String descriptorToJavaType(String text, Map map1) {
        String text2 = "";
        String text3 = ConstantPoolEntry.descriptorToJavaType(text, false, false);
        if (text3.endsWith("]")) {
            int value = text3.indexOf(91);
            text2 = text3.substring(value);
            text3 = text3.substring(0, value);
        }

        String text4 = (String) ZKMUtils.mapOrSelf(text3, map1);
        return text4.replace('/', '.') + text2;
    }

    public static final String getParameterPart(String text) {
        return text.substring(0, text.lastIndexOf(")") + 1);
    }

    public static String javaTypeToDescriptor(String text) {
        return javaTypeToDescriptor(text, (Map) null);
    }

    public static MethodSignature remapClassNames(MethodSignature methodSignature1, Map map1) {
        String descriptor = methodSignature1.getDescriptor();
        String text = remapDescriptor(descriptor, map1);
        return text.equals(descriptor) ? methodSignature1 : new MethodSignature(methodSignature1.getName(), text);
    }

    public static boolean isSignaturePolymorphic(String text, String text2,
            ClassHierarchyQuery classHierarchyQuery) throws ZKMException, IOException {
        if (METHOD_HANDLE_POLYMORPHIC_NAMES.contains(text2)) {
            return text.equals("java/lang/invoke/MethodHandle") ? true : classHierarchyQuery.isSubclass(text, "java/lang/invoke/MethodHandle");
        } else if (VAR_HANDLE_POLYMORPHIC_NAMES.contains(text2)) {
            return text.equals("java/lang/invoke/VarHandle") ? true : classHierarchyQuery.isSubclass(text, "java/lang/invoke/VarHandle");
        } else {
            return false;
        }
    }

    public static boolean isPrimitiveKeyword(Object context) {
        return PRIMITIVE_TYPE_DESCRIPTORS.containsKey(context);
    }

    public static String remapDescriptor(String text, Map map1) {
        List list1 = ConstantPoolEntry.getParameterTypes(text);
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("(");

        for (int i = 0; i < list1.size(); i++) {
            String text2 = remapTypeDescriptor((String) list1.get(i), map1);
            stringBuilder.append(text2);
        }

        stringBuilder.append(")");
        String text3 = text.substring(text.indexOf(")") + 1);
        String text4 = remapTypeDescriptor(text3, map1);
        stringBuilder.append(text4);
        return stringBuilder.toString();
    }

    public static String toPropertyName(String text, String text2) {
        String text3 = text.substring(text2.length());
        return text3.length() > 0 ? Introspector.decapitalize(text3) : "";
    }

    public static String toTypeDescriptor(String text) {
        String text2 = text.replace('.', '/');
        StringBuilder stringBuilder = new StringBuilder(Math.max(text2.length(), 16));
        int count = text2.length();
        if ((count > 1 || count == 1 && !ConstantPoolEntry.isPrimitiveDescriptor(text2)) && text2.charAt(0) != '[' && text2.charAt(count - 1) != ';') {
            stringBuilder.append('L');
            stringBuilder.append(text2);
            stringBuilder.append(';');
            return stringBuilder.toString();
        }

        int index = text2.lastIndexOf(91);
        if (index > -1 && (index < count - 2 || index < count - 1 && !ConstantPoolEntry.isPrimitiveDescriptor(text2.substring(index + 1)))) {
            String text3 = text2.substring(index + 1);
            if (text3.charAt(0) != 'L' && text3.charAt(text3.length() - 1) != ';') {
                stringBuilder.append(text2.substring(0, index + 1));
                stringBuilder.append('L');
                stringBuilder.append(text3);
                stringBuilder.append(';');
                return stringBuilder.toString();
            }
        }

        return text2;
    }

    public static String remapTypeDescriptor(String text, Map map1) {
        int index = 0;

        for (int i = 0; i < text.length() && text.charAt(i) == '['; i++) {
            index++;
        }

        String text2 = text.substring(index);
        String text3;
        if (text2.length() > 1) {
            text2 = text2.substring(1, text2.length() - 1);
            text3 = "L" + (String) ZKMUtils.mapOrSelf(text2, map1) + ";";
        } else {
            text3 = text2;
        }

        return index > 0 ? text.substring(0, index) + text3 : text3;
    }

    public static String javaTypeToDescriptor(String text, Map map1) {
        StringBuilder stringBuilder = new StringBuilder(Math.max(text.length(), 16));
        int count = 0;
        int index = text.indexOf("[]");
        String text2;
        if (index > -1) {
            count = ZKMStringUtils.countOccurrences(text, "[]");
            text2 = text.substring(0, index);
        } else {
            text2 = text;
        }

        for (int i = 0; i < count; i++) {
            stringBuilder.append("[");
        }

        StringTokenizer stringTokenizer = new StringTokenizer(text2, ".");
        int bd = stringTokenizer.countTokens();
        if (bd == 1) {
            String text3 = stringTokenizer.nextToken();
            String text4 = (String) PRIMITIVE_TYPE_DESCRIPTORS.get(text3);
            if (text4 != null) {
                stringBuilder.append(text4);
            } else {
                text3 = (String) ZKMUtils.mapOrSelf(text3, map1);
                stringBuilder.append("L");
                stringBuilder.append(text3);
                stringBuilder.append(";");
            }
        } else {
            StringBuilder stringBuilder1 = new StringBuilder();

            for (int i = 0; i < bd; i++) {
                if (i > 0) {
                    stringBuilder1.append("/");
                }

                stringBuilder1.append(stringTokenizer.nextToken());
            }

            String text5 = (String) ZKMUtils.mapOrSelf(stringBuilder1.toString(), map1);
            stringBuilder.append("L");
            stringBuilder.append(text5);
            stringBuilder.append(";");
        }

        return stringBuilder.toString();
    }

    public static String parseParameterList(String text) {
        return parseParameterList(text, (Map) null);
    }

    public static String toAccessorName(String text, String text2) {
        StringBuilder stringBuilder = new StringBuilder(text.length() + text2.length());
        stringBuilder.append(text);
        char character = text2.charAt(0);
        if (!Character.isLowerCase(character) || text.length() <= 0 || text2.length() != 1 && Character.isUpperCase(text2.charAt(1))) {
            stringBuilder.append(text2);
        } else {
            stringBuilder.append(Character.toUpperCase(character));
            stringBuilder.append(text2.substring(1));
        }

        return stringBuilder.toString();
    }

    public static final String getReturnPart(String text) {
        return text.substring(text.lastIndexOf(")") + 1);
    }

    public String toDeclarationString() {
        return ConstantPoolEntry.descriptorToJavaType(this.returnDescriptor) + " " + this.formatSignature();
    }

    public String formatDeclaration(Map map1, String text) {
        return this.formatReturnType(map1) + " " + (text != null && this.isConstructor() ? text : this.name) + this.formatParameters(map1);
    }

    public String toDisplayString() {
        StringBuilder stringBuilder = new StringBuilder();
        if (this.returnDescriptor != null && this.returnDescriptor.length() > 0) {
            stringBuilder.append(ConstantPoolEntry.descriptorToJavaType(this.returnDescriptor));
            stringBuilder.append(" ");
        }

        stringBuilder.append(this.formatSignature());
        return stringBuilder.toString();
    }

    @Override
    public Object clone() {
        return new MethodSignature(this.name, this.parameterDescriptor, this.returnDescriptor, this.hash, this.nameTypeSignature);
    }

    public final String getDescriptor() {
        StringBuilder stringBuilder = new StringBuilder(this.parameterDescriptor.length() + this.returnDescriptor.length());
        stringBuilder.append(this.parameterDescriptor);
        stringBuilder.append(this.returnDescriptor);
        return stringBuilder.toString();
    }

    @Override
    public int hashCode() {
        return this.hash;
    }

    @Override
    public String toString() {
        return ConstantPoolEntry.descriptorToJavaType(this.returnDescriptor) + " " + this.formatSignature();
    }

    public FieldNameTypeSignature getNameTypeSignature() {
        if (this.nameTypeSignature == null) {
            this.nameTypeSignature = new FieldNameTypeSignature(this.name, this.parameterDescriptor, this.returnDescriptor);
        }

        return this.nameTypeSignature;
    }

    public String formatReturnType(Map map1) {
        return descriptorToJavaType(this.returnDescriptor, map1);
    }

    @Override
    public final String getReturnDescriptor() {
        return this.returnDescriptor;
    }

    @Override
    public boolean equals(Object methodSignature) {
        if (methodSignature != null && methodSignature instanceof MethodSignature) {
            MethodSignature methodSignature2 = (MethodSignature) methodSignature;
            return this.hash == methodSignature2.hash
                    && this.name == methodSignature2.name
                    && this.parameterDescriptor == methodSignature2.parameterDescriptor
                    && this.returnDescriptor == methodSignature2.returnDescriptor;
        }
        return false;
    }

    public String formatDeclaration(Map map1) {
        return this.formatDeclaration(map1, (String) null);
    }
}
