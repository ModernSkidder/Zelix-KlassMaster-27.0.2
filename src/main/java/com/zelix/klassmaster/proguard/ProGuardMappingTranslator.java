package com.zelix.klassmaster.proguard;

import com.zelix.klassmaster.classfile.ClassFileBase;
import com.zelix.klassmaster.config.HiddenOptionFlags;
import com.zelix.klassmaster.util.ListMultimap;
import com.zelix.klassmaster.util.ZKMUtils;

import java.util.*;
import java.util.Map.Entry;

public class ProGuardMappingTranslator {
    public final Map packageMappings = new TreeMap();
    public final Map classMappings = new LinkedHashMap();
    public final Set warnings = new LinkedHashSet();
    public final ListMultimap fieldMappings = new ListMultimap();
    public final ListMultimap methodMappings = new ListMultimap();
    public final String mappingFileName;

    public ProGuardMappingTranslator(String text) {
        this.mappingFileName = text;
    }

    public static String getPackagePrefix(String text, int count) {
        StringTokenizer stringTokenizer = new StringTokenizer(text, ".");
        int count2 = stringTokenizer.countTokens();
        StringBuilder stringBuilder = new StringBuilder();

        for (int i = 0; i < count && i < count2; i++) {
            if (stringBuilder.length() > 0) {
                stringBuilder.append(".");
            }

            stringBuilder.append(stringTokenizer.nextToken());
        }

        return stringBuilder.toString();
    }

    public void addClassMapping(String text, String text2) {
        String text3 = ((java.lang.String) (this.classMappings.put(text, text2)));
        String text4;
        byte be;
        if (text3 != null) {
            if (!text3.equals(text2)) {
                this.addWarning("Old class name '" + text + "' is mapped to more than one new class name. : '" + text3 + "' and '" + text2 + "'");
                text4 = text;
                be = 46;
            } else {
                this.addWarning("Class mapping '" + text + " -> " + text2 + "' appears more than once.");
                text4 = text;
                be = 46;
            }
        } else {
            text4 = text;
            be = 46;
        }

        char character = (char) be;
        String text5 = text4;
        String text6 = ClassFileBase.substringBeforeLast(text5, character);
        if (text6.length() > 0) {
            String text7 = ClassFileBase.substringBeforeLast(text2, '.');
            this.addPackageMapping(text6, text7);
        }
    }

    public void addFieldMapping(Object context, String text, String text2, String text3) {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(text);
        stringBuilder.append(' ');
        stringBuilder.append(text2);
        ListMultimap listMultimap;
        if (text2.equals(text3)) {
            stringBuilder.append('\t');
            stringBuilder.append("NameNotChanged");
            listMultimap = this.fieldMappings;
        } else {
            stringBuilder.append("\t=>\t");
            stringBuilder.append(text3);
            listMultimap = this.fieldMappings;
        }

        listMultimap.addValue(context, stringBuilder.toString());
    }

    public void addWarning(String text) {
        String text2 = "WARNING: " + text;
        this.warnings.add(text2);
    }

    public void addPackageMapping(String text, String text2) {
        String text3 = ((java.lang.String) (this.packageMappings.put(text, text2)));
        if (text3 != null && !text3.equals(text2)) {
            this.addWarning("Old package name '" + text + "' is mapped to more than one new package name. : '" + text3 + "' and '" + text2 + "'");
        }
    }

    public void appendPackageMapping(String text, String text2, StringBuilder stringBuilder) {
        stringBuilder.append("Package: ");
        stringBuilder.append(text);
        if (text.equals(text2)) {
            stringBuilder.append('\t');
            stringBuilder.append("NameNotChanged");
        } else {
            stringBuilder.append("\t=>\t");
            stringBuilder.append(text2);
        }

        stringBuilder.append(HiddenOptionFlags.LINE_SEPARATOR);
    }

    public void appendMemberMappings(String text, String text2, List list1, StringBuilder stringBuilder) {
        if (list1 != null && list1.size() > 0) {
            stringBuilder.append(text2);
            stringBuilder.append(text);
            stringBuilder.append(HiddenOptionFlags.LINE_SEPARATOR);
            Iterator iterator = list1.iterator();

            while (iterator.hasNext()) {
                String text3 = (String) iterator.next();
                if (text3.indexOf("<init>") == -1 && text3.indexOf("<clinit>") == -1) {
                    stringBuilder.append('\t');
                    stringBuilder.append('\t');
                    stringBuilder.append(text3);
                    stringBuilder.append(HiddenOptionFlags.LINE_SEPARATOR);
                }
            }
        }
    }

    public String buildChangeLog() {
        StringBuilder stringBuilder = new StringBuilder(1000);
        stringBuilder.append("// Translated from '");
        stringBuilder.append(this.mappingFileName);
        stringBuilder.append("' by ");
        stringBuilder.append("Zelix KlassMaster");
        stringBuilder.append(' ');
        stringBuilder.append("version 27.0.2");
        stringBuilder.append(' ');
        stringBuilder.append(ZKMUtils.getTimestamp());
        stringBuilder.append(HiddenOptionFlags.LINE_SEPARATOR);
        stringBuilder.append(HiddenOptionFlags.LINE_SEPARATOR);
        if (this.warnings.size() > 0) {
            ArrayList arrayList = new ArrayList(this.warnings.size() + 2);
            arrayList.add(this.warnings.size() + " warnings reported during " + "ProGuard" + " mapping file translation.");
            arrayList.add("");
            arrayList.addAll(this.warnings);
            String[] strings = new String[arrayList.size()];
            arrayList.toArray(strings);
            stringBuilder.append(ZKMUtils.createCommentBox(false, strings));
            stringBuilder.append(HiddenOptionFlags.LINE_SEPARATOR);
        }

        if (this.packageMappings.size() > 0) {
            HashSet hashSet = ZKMUtils.createHashSet(ZKMUtils.getPrimeCapacity(this.packageMappings.size()));
            Iterator iterator1 = this.packageMappings.entrySet().iterator();

            while (iterator1.hasNext()) {
                Entry entry = (Entry) iterator1.next();
                String text = (String) entry.getKey();
                String text2 = (String) entry.getValue();
                StringBuilder stringBuilder1 = new StringBuilder();
                StringTokenizer stringTokenizer = new StringTokenizer(text, ".");
                int value = stringTokenizer.countTokens();

                for (int i = 1; i <= value - 1; i++) {
                    stringBuilder1.append(stringTokenizer.nextToken());
                    String text3 = stringBuilder1.toString();
                    if (!hashSet.contains(text3)) {
                        this.appendPackageMapping(text3, getPackagePrefix(text2, i), stringBuilder);
                        hashSet.add(text3);
                    }

                    if (i <= value - 2) {
                        stringBuilder1.append(".");
                    }
                }

                this.appendPackageMapping(text, text2, stringBuilder);
                hashSet.add(text);
            }

            stringBuilder.append(HiddenOptionFlags.LINE_SEPARATOR);
        }

        if (this.classMappings.size() > 0) {
            Iterator iterator = this.classMappings.entrySet().iterator();

            while (iterator.hasNext()) {
                Entry entry1 = (Entry) iterator.next();
                stringBuilder.append("Class: ");
                String text4 = (String) entry1.getKey();
                stringBuilder.append(text4);
                if (text4.equals(entry1.getValue())) {
                    stringBuilder.append('\t');
                    stringBuilder.append("NameNotChanged");
                } else {
                    stringBuilder.append("\t=>\t");
                    stringBuilder.append((String) entry1.getValue());
                }

                stringBuilder.append(HiddenOptionFlags.LINE_SEPARATOR);
                this.appendMemberMappings(text4, "\tFieldsOf: ", this.fieldMappings.getValues(text4), stringBuilder);
                this.appendMemberMappings(text4, "\tMethodsOf: ", this.methodMappings.getValues(text4), stringBuilder);
                stringBuilder.append(HiddenOptionFlags.LINE_SEPARATOR);
            }
        }

        return stringBuilder.toString();
    }

    public void addMethodMapping(Object context, String text, String text2, String text3, List list1) {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(text);
        stringBuilder.append(' ');
        stringBuilder.append(text2);
        stringBuilder.append('(');
        if (list1 != null) {
            int count = list1.size();

            for (int i = 0; i < count; i++) {
                stringBuilder.append((String) list1.get(i));
                if (i < count - 1) {
                    stringBuilder.append(',');
                }
            }
        }

        stringBuilder.append(')');
        ListMultimap listMultimap;
        if (text2.equals(text3)) {
            stringBuilder.append('\t');
            stringBuilder.append("NameNotChanged");
            listMultimap = this.methodMappings;
        } else {
            stringBuilder.append("\t=>\t");
            stringBuilder.append(text3);
            listMultimap = this.methodMappings;
        }

        listMultimap.addValue(context, stringBuilder.toString());
    }
}
