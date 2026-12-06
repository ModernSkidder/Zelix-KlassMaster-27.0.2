package com.zelix.klassmaster.changelog;

import com.zelix.klassmaster.classfile.MethodSignature;
import com.zelix.klassmaster.config.HiddenOptionFlags;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.obfuscator.flow.OpaquePredicateField;
import com.zelix.klassmaster.obfuscator.parameters.AddedParameter;
import com.zelix.klassmaster.obfuscator.parameters.ChangedMethodDescriptor;
import com.zelix.klassmaster.util.*;

import java.io.IOException;
import java.util.*;

public abstract class AbstractChangeLog {
    public static final IntegerCache INTEGER_CACHE = IntegerCache.getInstance();
    public static final char[] ENCODING_CHARS = "8WSNy5E-tIAreXQwVzuqnBoskGYJgKP2pfhFD$Z3TRbLc714xHdiO6UC9Mj_0amvl".toCharArray();
    public static final char PAD_CHAR = "8WSNy5E-tIAreXQwVzuqnBoskGYJgKP2pfhFD$Z3TRbLc714xHdiO6UC9Mj_0amvl".charAt(0);
    public static final char POSITIVE_MARKER_CHAR = ENCODING_CHARS[ENCODING_CHARS.length - 2];
    public static final char NEGATIVE_MARKER_CHAR = ENCODING_CHARS[ENCODING_CHARS.length - 1];
    public static final int[] EMPTY_INT_ARRAY = new int[0];
    public boolean parameterChangeDataPresent = false;
    public boolean paramChangeNodeDataPresent = false;
    public boolean parameterObfuscationPresent = false;

    public static String encodeMemberClassData(int value, int value2, String text, boolean flag, boolean flag2,
            Random random1) {
        String number = value + ZKMStringUtils.pad(String.valueOf(value2), 82, 4, 48);
        int bc = 0;

        for (int i = 0; i < text.length(); i++) {
            bc += text.charAt(i);
        }

        String number2 = Long.toOctalString(Long.parseLong(number));
        long be = Long.parseLong(number2) + bc;
        StringBuilder stringBuilder = new StringBuilder();
        String text2 = String.valueOf(be);
        stringBuilder.append(text2);
        if (flag) {
            char bf = (char) (random1.nextInt(26) + 65);
            stringBuilder.append(' ');
            stringBuilder.append(bf);
        }

        if (flag2) {
            char bg = (char) (random1.nextInt(26) + 97);
            if (!flag) {
                stringBuilder.append(' ');
            }

            stringBuilder.append(bg);
        }

        return stringBuilder.toString();
    }

    public static String encodeOpaquePredicateData(OpaquePredicateField opaquePredicateField, Random random1) {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("0");
        String text = opaquePredicateField.getFieldName() + " " + opaquePredicateField.getFieldType() + "java.lang.Object[]";
        stringBuilder.append(ZKMUtils.md5Hex(text));
        if (opaquePredicateField.hasSetter()) {
            stringBuilder.append(" a");
            String text2 = opaquePredicateField.getSetterName() + opaquePredicateField.getSetterDescriptor() + "java.lang.Object[]";
            stringBuilder.append(ZKMUtils.md5Hex(text2));
        }

        if (opaquePredicateField.hasGetter()) {
            stringBuilder.append(" b");
            String text3 = opaquePredicateField.getGetterName() + opaquePredicateField.getGetterDescriptor() + "java.lang.Object[]";
            stringBuilder.append(ZKMUtils.md5Hex(text3));
        }

        if (opaquePredicateField.hasNegatedGetter()) {
            stringBuilder.append(" c");
            String text4 = opaquePredicateField.getNegatedGetterName() + opaquePredicateField.getNegatedGetterDescriptor() + "java.lang.Object[]";
            stringBuilder.append(ZKMUtils.md5Hex(text4));
        }

        char text5;
        StringBuilder stringBuilder1;
        char text6;
        if (opaquePredicateField.isNonZeroValue()) {
            text5 = (char) (random1.nextInt(26) + 65);
            stringBuilder1 = stringBuilder;
            text6 = ' ';
        } else {
            text5 = (char) (random1.nextInt(26) + 97);
            stringBuilder1 = stringBuilder;
            text6 = ' ';
        }

        stringBuilder1.append(text6);
        stringBuilder.append(text5);
        return stringBuilder.toString();
    }

    public static int getNonDigitPrefixLength(String text) {
        char index = text.charAt(0);
        if (index >= '0' && index <= '9') {
            return 1;
        }

        char[] chars = text.toCharArray();
        int bc = chars.length;

        for (int i = 1; i < chars.length; i++) {
            char be = text.charAt(i);
            if (be >= '0' && be <= '9') {
                bc = i;
                break;
            }
        }

        return bc;
    }

    public static String encodeParameterChangeData(ChangedMethodDescriptor changedMethodDescriptor, Long long1,
            String text) {
        int[] paramIndices;
        if (changedMethodDescriptor == null) {
            paramIndices = EMPTY_INT_ARRAY;
        } else {
            paramIndices = changedMethodDescriptor.getParamIndices();
        }

        String text2 = ZKMStringUtils.pad(ZKMUtils.toCustomBase(ZKMUtils.xorLongWithKey(long1, text), ENCODING_CHARS), 82, 8, ENCODING_CHARS[0]);
        long value = 0L;

        for (int i = 0; i < 3; i++) {
            if (i < paramIndices.length) {
                value |= paramIndices[i];
            } else {
                value |= 256L;
            }

            if (i < 2) {
                value <<= 9;
            }
        }

        long bd = ZKMUtils.xorLongWithKey(value, text);
        String text3 = ZKMStringUtils.pad(ZKMUtils.toCustomBase(bd, ENCODING_CHARS), 82, 6, ENCODING_CHARS[0]);
        return text2 + text3;
    }

    public static String getChangeLogEncoding() {
        return HiddenOptionFlags.NEW_CHANGE_LOG_ENCODING;
    }

    public static String encodeParamChangeNodeData(long value, long value2, long bc, long bd, long be, String text) {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(encodeSignedLong(value, text));
        stringBuilder.append(encodeSignedLong(value2, text));
        stringBuilder.append(encodeSignedLong(bc, text));
        stringBuilder.append(encodeSignedLong(bd, text));
        stringBuilder.append(encodeSignedLong(be, text));
        return stringBuilder.toString();
    }

    public static void decodeParamChangeNodeData(String text, MutableLong mutableLong, MutableLong mutableLong1,
            MutableLong mutableLong2, MutableLong mutableLong3, MutableLong mutableLong4, String text2) {
        String text3 = text.substring(0, 12);
        boolean flag = text3.charAt(0) == NEGATIVE_MARKER_CHAR;
        mutableLong.setValue(decodeLong(text3.substring(1), text2, flag));
        int value = 24;
        text3 = text.substring(12, 24);
        flag = text3.charAt(0) == NEGATIVE_MARKER_CHAR;
        mutableLong1.setValue(decodeLong(text3.substring(1), text2, flag));
        int value2 = value;
        value = value2 + 11 + 1;
        text3 = text.substring(value2, value);
        flag = text3.charAt(0) == NEGATIVE_MARKER_CHAR;
        mutableLong2.setValue(decodeLong(text3.substring(1), text2, flag));
        value2 = value;
        value = value2 + 11 + 1;
        text3 = text.substring(value2, value);
        flag = text3.charAt(0) == NEGATIVE_MARKER_CHAR;
        mutableLong3.setValue(decodeLong(text3.substring(1), text2, flag));
        value2 = value;
        value = value2 + 11 + 1;
        text3 = text.substring(value2, value);
        flag = text3.charAt(0) == NEGATIVE_MARKER_CHAR;
        mutableLong4.setValue(decodeLong(text3.substring(1), text2, flag));
    }

    public static String decodeName(String number, String text) {
        long value = Long.parseLong(number);
        int value2 = 0;

        for (int i = 0; i < text.length(); i++) {
            value2 += text.charAt(i);
        }

        long be = value - value2;
        String number2 = String.valueOf(Long.parseLong(String.valueOf(be), 8));
        StringBuilder stringBuilder = new StringBuilder();

        while (number2.length() > 3) {
            int bd = number2.length() - 3;
            String number3 = number2.substring(bd);
            stringBuilder.append((char) Integer.parseInt(number3));
            number2 = number2.substring(0, bd);
        }

        stringBuilder.append((char) Integer.parseInt(number2));
        return stringBuilder.reverse().toString();
    }

    public static long decodeLong(String text, String text2, boolean flag) {
        long value = ZKMUtils.parseCustomBase(text, "8WSNy5E-tIAreXQwVzuqnBoskGYJgKP2pfhFD$Z3TRbLc714xHdiO6UC9Mj_0amvl");
        if (flag) {
            value *= -1L;
        }

        return ZKMUtils.xorLongWithKey(value, text2);
    }

    public static String encodeLongMagnitude(long value, String text, BooleanFlag booleanFlag) {
        long index = ZKMUtils.xorLongWithKey(value, text);
        long bc;
        if (index < 0L) {
            booleanFlag.setValue(true);
            bc = index * -1L;
        } else {
            booleanFlag.setValue(false);
            bc = index;
        }

        return ZKMUtils.toCustomBase(bc, ENCODING_CHARS);
    }

    public static String mapTypeName(String text, Map map1) {
        int index = text.indexOf(91);
        String text2;
        String text3;
        if (index > -1) {
            text2 = text.substring(0, index);
            text3 = text.substring(index);
        } else {
            text2 = text;
            text3 = "";
        }

        if (!MethodSignature.isPrimitiveKeyword(text2)) {
            String text4 = (String) ZKMUtils.mapOrSelf(text2, map1);
            return text4 + text3;
        }
        return text;
    }

    public static AddedParameter[] createAddedParameters(String text, List list1) {
        AddedParameter[] addedParameters1 = new AddedParameter[list1.size()];
        List list2 = MethodSignature.splitParameterDescriptors(text);

        for (int i = 0; i < list1.size(); i++) {
            int value = (Integer) list1.get(i);
            String text2 = (String) list2.get(value);
            addedParameters1[i] = new AddedParameter(value, ((String) list2.get(value)).charAt(0));
        }

        return addedParameters1;
    }

    public static Long decodeShortParameterChangeData(String text, String text2, ObservableHolder observableHolder,
            String text3) throws ZKMException, IOException {
        long value = ZKMUtils.xorLongWithKey(ZKMUtils.parseCustomBase(text, "8WSNy5E-tIAreXQwVzuqnBoskGYJgKP2pfhFD$Z3TRbLc714xHdiO6UC9Mj_0amvl"), text3);
        ArrayList arrayList = new ArrayList();

        for (int i = 0; i < 3; i++) {
            int bc = (int) (value & 511L);
            long bd;
            byte be;
            if (bc <= 255) {
                arrayList.add(INTEGER_CACHE.valueOf(bc));
                bd = value;
                be = 9;
            } else {
                bd = value;
                be = 9;
            }

            value = bd >>> be;
        }

        Collections.reverse(arrayList);
        observableHolder.setValue(createAddedParameters(text2, arrayList));
        return value;
    }

    public static String decodePrefixedName(String text, String text2) {
        String text3 = text;
        int nonDigitPrefixLength = getNonDigitPrefixLength(text3);
        text3 = text3.substring(nonDigitPrefixLength);
        return decodeName(text3, text2);
    }

    public static String encodeSignedLong(long value, String text) {
        BooleanFlag booleanFlag = new BooleanFlag();
        String text2 = encodeLongMagnitude(value, text, booleanFlag);
        char character;
        if (booleanFlag.getValue()) {
            character = NEGATIVE_MARKER_CHAR;
        } else {
            character = POSITIVE_MARKER_CHAR;
        }

        return character + ZKMStringUtils.pad(text2, 82, 11, PAD_CHAR);
    }

    public static Long decodeParameterChangeData(String text, String text2, ObservableHolder observableHolder,
            String text3) throws ZKMException, IOException {
        if (text.length() < 14) {
            return decodeShortParameterChangeData(text, text2, observableHolder, text3);
        }

        String text4 = text.substring(0, 8);
        String text5 = text.substring(8);
        long value = ZKMUtils.xorLongWithKey(ZKMUtils.parseCustomBase(text4, "8WSNy5E-tIAreXQwVzuqnBoskGYJgKP2pfhFD$Z3TRbLc714xHdiO6UC9Mj_0amvl"), text3);
        long value2 = ZKMUtils.xorLongWithKey(ZKMUtils.parseCustomBase(text5, "8WSNy5E-tIAreXQwVzuqnBoskGYJgKP2pfhFD$Z3TRbLc714xHdiO6UC9Mj_0amvl"), text3);
        ArrayList arrayList = new ArrayList();

        for (int i = 0; i < 3; i++) {
            int bd = (int) (value2 & 511L);
            long be;
            byte bf;
            if (bd <= 255) {
                arrayList.add(INTEGER_CACHE.valueOf(bd));
                be = value2;
                bf = 9;
            } else {
                be = value2;
                bf = 9;
            }

            value2 = be >>> bf;
        }

        Collections.reverse(arrayList);
        observableHolder.setValue(createAddedParameters(text2, arrayList));
        return value;
    }

    public static int[] decodeIntPair(String number, String text) {
        long value = Long.parseLong(number);
        int value2 = 0;

        for (int i = 0; i < text.length(); i++) {
            value2 += text.charAt(i);
        }

        long bg = value - value2;
        String text2 = String.valueOf(Long.parseLong(String.valueOf(bg), 8));
        if (text2.length() < 5) {
            text2 = ZKMStringUtils.pad(text2, 82, 5, 48);
        }

        int bd = text2.length();
        int be = Integer.parseInt(text2.substring(0, bd - 4));
        int bf = Integer.parseInt(text2.substring(bd - 4));
        return new int[]{be, bf};
    }

    public abstract void addSourceNameMapping(Object context, Object context2);

    public abstract void addModuleReferenceObfuscationClass(Object context, Object context2);

    public abstract void setMethodParameterChangeClasses(Object context);

    public abstract void incrementClassCount();

    public abstract boolean acceptsFieldChanges();

    public Integer getCachedInteger(int value) {
        return INTEGER_CACHE.valueOf(value);
    }

    public abstract void setAutoReflectionClass(Object context);

    public void setParameterChangeDataPresent() {
        this.parameterChangeDataPresent = true;
    }

    public abstract void addClassMapping(Object context, Object context2);

    public abstract void addLineNumberMappings(String text, Map map1);

    public abstract void addModuleAutoReflectionClass(Object context, Object context2);

    public abstract void incrementPackageCount();

    public abstract void addPackageFlowObfuscationData(Object context, Object context2,
            Object context3) throws ZKMException, IOException;

    public abstract void addPackageMapping(Object context, Object context2);

    public void setParamChangeNodeDataPresent() {
        this.paramChangeNodeDataPresent = true;
    }

    public abstract void setReferenceObfuscationClass(Object context);

    public String mapTypeList(String text, Map map1) {
        if (text != null && text.length() != 0) {
            StringBuilder stringBuilder = new StringBuilder();
            StringTokenizer stringTokenizer = new StringTokenizer(text, ",");

            while (stringTokenizer.hasMoreTokens()) {
                String text2 = stringTokenizer.nextToken().trim();
                stringBuilder.append(mapTypeName(text2, map1));
                if (stringTokenizer.hasMoreTokens()) {
                    stringBuilder.append(", ");
                }
            }

            return stringBuilder.toString();
        }
        return "";
    }

    public String joinTypeNames(String[] strings) {
        StringBuilder stringBuilder = new StringBuilder();

        for (int i = 0; i < strings.length; i++) {
            stringBuilder.append(strings[i]);
            if (i < strings.length - 1) {
                stringBuilder.append(", ");
            }
        }

        return stringBuilder.toString();
    }

    public abstract void addFieldMappings(Object context, Object context2);

    public abstract void addModuleMethodParameterChangeClasses(Object context, Object context2);

    public abstract void addMethodMappings(String text, ListMultimap listMultimap);

    public abstract void addMainFlowObfuscationData(Object context, Object context2) throws ZKMException, IOException;

    public boolean hasParameterObfuscation() {
        return this.parameterObfuscationPresent;
    }

    public abstract void addMemberFlowObfuscationData(Object context, Object context2);

    public boolean hasParameterChangeData() {
        return this.parameterChangeDataPresent;
    }

    public void markParameterObfuscationPresent() {
        this.parameterObfuscationPresent = true;
    }

    public abstract boolean acceptsLineNumberChanges();
}
