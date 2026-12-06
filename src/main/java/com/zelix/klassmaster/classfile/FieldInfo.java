package com.zelix.klassmaster.classfile;

import com.zelix.klassmaster.classfile.attribute.Attribute;
import com.zelix.klassmaster.classfile.attribute.ConstantValueAttribute;
import com.zelix.klassmaster.classfile.attribute.SignatureAttribute;
import com.zelix.klassmaster.classfile.attribute.TypeAnnotationsAttribute;
import com.zelix.klassmaster.classfile.constpool.ConstantPoolEntry;
import com.zelix.klassmaster.classfile.constpool.ConstantUtf8;
import com.zelix.klassmaster.classfile.hierarchy.ClassHierarchyNode;
import com.zelix.klassmaster.classfile.hierarchy.ClassRepository;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.exceptions.ZKMProcessingException;
import com.zelix.klassmaster.obfuscator.exclude.NameExclusionSet;
import com.zelix.klassmaster.obfuscator.rename.FieldNameAssigner;
import com.zelix.klassmaster.util.*;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class FieldInfo extends AbstractFieldInfo {
    public FieldInfo(ClassFileComponent classFileComponent, ClassFileInputStream classFileInputStream,
            ListMultimap listMultimap, ListMultimap listMultimap1, ListMultimap listMultimap2,
            ListMultimap listMultimap3, ListMultimap listMultimap4, ListMultimap listMultimap5,
            ListMultimap listMultimap6, PrintWriter printWriter,
            ThreeKeyMultiMap threeKeyMultiMap) throws ZKMProcessingException, IOException {
        super(classFileComponent, classFileInputStream, listMultimap, printWriter);
        this.attributes = new Attribute[this.attributeCount];

        for (int i = 0; i < this.attributes.length; i++) {
            Object listMultimap7 = null;
            PrintWriter printWriter1 = printWriter;
            this.attributes[i] = Attribute.readAttribute(
                    this,
                    classFileInputStream,
                    listMultimap,
                    listMultimap1,
                    listMultimap2,
                    listMultimap3,
                    listMultimap4,
                    listMultimap5,
                    listMultimap6,
                    (ListMultimap) null,
                    printWriter1,
                    (ListMultimap) listMultimap7,
                    threeKeyMultiMap
            );
        }

        if (ConstantPoolEntry.descriptorToJavaType(this.getDescriptor(), true) == null) {
            printWriter.println("ERROR: " + this.getLocationName() + " : " + "Invalid Field Descriptor");
            this.setValid(false);
        } else {
            this.setValid(true);
        }
    }

    public FieldInfo(ClassFileBase classFileBase, ConstantUtf8 constantUtf8, ConstantUtf8 constantUtf81,
            Attribute[] attributes1, int value) {
        super(classFileBase, constantUtf8, constantUtf81, attributes1, value);

        for (int i = 0; i < attributes1.length; i++) {
            attributes1[i].setParent(this);
        }
    }

    public static String toIndefiniteArticleName(String text) {
        int value;
        String text2;
        String text3;
        if ((value = text.lastIndexOf("/")) != -1) {
            String text4 = text.substring(value + 1);
            text2 = text4;
            text3 = "[]";
        } else {
            String text5 = text;
            text2 = text5;
            text3 = "[]";
        }

        char character;
        String text6;
        StringBuilder stringBuilder;
        label31:
        {
            String text7 = text3;
            String text8 = text2;
            text6 = ZKMStringUtils.replaceAll(text8, text7, "Array");
            stringBuilder = new StringBuilder();
            character = Character.toUpperCase(text6.charAt(0));
            StringBuilder stringBuilder1;
            if (character != 'A') {
                if (character != 'E') {
                    if (character != 'I') {
                        if (character != 'O') {
                            if (character != 'U') {
                                stringBuilder = stringBuilder.append("a");
                                break label31;
                            }

                            stringBuilder1 = stringBuilder;
                            text2 = "an";
                        } else {
                            stringBuilder1 = stringBuilder;
                            text2 = "an";
                        }
                    } else {
                        stringBuilder1 = stringBuilder;
                        text2 = "an";
                    }
                } else {
                    stringBuilder1 = stringBuilder;
                    text2 = "an";
                }
            } else {
                stringBuilder1 = stringBuilder;
                text2 = "an";
            }

            stringBuilder = stringBuilder1.append(text2);
        }

        stringBuilder.append(character + text6.substring(1));
        return stringBuilder.toString();
    }

    public boolean isIntCompatibleType() {
        String value = this.descriptorConstant.getValue();
        if (value.length() == 1) {
            switch (value.charAt(0)) {
                case 'B':
                case 'C':
                case 'I':
                case 'S':
                    return true;
                default:
                    return false;
            }
        } else {
            return false;
        }
    }

    @Override
    public boolean isStringType() {
        return this.descriptorConstant.getValue().equals("Ljava/lang/String;");
    }

    public boolean isLongType() {
        return this.descriptorConstant.getValue().equals("J");
    }

    public void stripGenericInfo(int value) {
        if (value == 1) {
            ArrayList arrayList = new ArrayList(this.attributes.length);

            for (int i = 0; i < this.attributes.length; i++) {
                if (!(this.attributes[i] instanceof SignatureAttribute)) {
                    if (this.attributes[i] instanceof TypeAnnotationsAttribute) {
                        TypeAnnotationsAttribute typeAnnotationsAttribute = (TypeAnnotationsAttribute) this.attributes[i];
                        typeAnnotationsAttribute.removeSignatureDependentAnnotations();
                        if (!typeAnnotationsAttribute.isEmpty()) {
                            arrayList.add(this.attributes[i]);
                        }
                    } else {
                        arrayList.add(this.attributes[i]);
                    }
                }
            }

            if (arrayList.size() < this.attributes.length) {
                Attribute[] attributes1 = new Attribute[arrayList.size()];
                this.attributes = ((com.zelix.klassmaster.classfile.attribute.Attribute[]) (arrayList.toArray(attributes1)));
                this.attributeCount = this.attributes.length;
            }

            if (this.isEnum()) {
                this.setEnum();
            }
        }
    }

    public void assignNewName(ClassHierarchyNode classHierarchyNode, FieldNameAssigner fieldNameAssigner,
            TwoKeyMap twoKeyMap, TwoKeyMap twoKeyMap1, Map map1, ListMultimap listMultimap, ListMultimap listMultimap1,
            Map map2, Map map3, String text, NameExclusionSet nameExclusionSet, Map map4, HashMap hashMap,
            HashMap hashMap1, SetMultiMap setMultiMap, TwoKeyMap twoKeyMap2, Map map5) throws ZKMException, IOException {
        String sourceName = this.getSourceName();
        this.getTypeName();
        String name2;
        if (nameExclusionSet.isFieldExcluded(this)) {
            name2 = sourceName;
        } else if (map3 != null && map3.containsKey(this)) {
            name2 = (String) map3.get(this);
        } else if (map5.containsKey(this)) {
            name2 = (String) map5.get(this);
            map1.put(name2, this);
            map2.put(name2, this);
            listMultimap1.addValue(this.getDescriptorKey(), name2);
        } else {
            String descriptorKey = this.getDescriptorKey();
            name2 = fieldNameAssigner.assignFieldName(
                    classHierarchyNode, this, sourceName, descriptorKey, map1, listMultimap, listMultimap1, map2, this.isSynthetic(), map4, hashMap, setMultiMap, twoKeyMap2
            );
        }

        if (name2 == null) {
            name2 = sourceName;
        }

        FieldSignature fieldSignature2 = new FieldSignature(sourceName, this.getDescriptor());
        FieldSignature fieldSignature = new FieldSignature(name2, this.getDescriptor());
        FieldSignature fieldSignature3 = (FieldSignature) twoKeyMap.putValue(text, fieldSignature2, fieldSignature);
        FieldSignature fieldSignature1 = (FieldSignature) twoKeyMap1.putValue(text, fieldSignature, fieldSignature2);
        if (fieldSignature1 != null) {
            ZKMAssert.assertTrue(
                    false,
                    new String[]{
                            "Duplicate field name in class "
                                    + ZKMUtils.slashesToDots((String) ZKMUtils.mapOrSelf(text, hashMap1))
                                    + ". Both "
                                    + fieldSignature2.getName()
                                    + " and "
                                    + fieldSignature1.getName()
                                    + " renamed to '"
                                    + fieldSignature.getName()
                                    + "'."
                    }
            );
        }

        hashMap.put(this, name2);
        if (!name2.equals(sourceName)) {
            this.setName(name2);
        }
    }

    public void replaceNamePrefix(String text, String text2, TwoKeyMap twoKeyMap, ProgramClass programClass1,
            ClassRepository classRepository1) throws ZKMException, IOException {
        String className = this.getClassName();
        String sourceName = this.getSourceName();
        String text3 = sourceName.substring(text.length());
        String name = text2 + text3;
        if (classRepository1.hasFieldNamed(className, name)) {
            StringBuffer stringBuffer = new StringBuffer();
            if (text3.length() > 0) {
                for (int i = text3.length() - 1; i >= 0; i += -1) {
                    char character = text3.charAt(i);
                    if (Character.isDigit(character)) {
                        char bc = character;
                        stringBuffer.insert(0, bc);
                    }
                }
            }

            String text4 = name.substring(0, name.length() - stringBuffer.length());
            int bd = -1;
            if (stringBuffer.length() > 0) {
                try {
                    bd = Integer.parseInt(stringBuffer.toString());
                } catch (NumberFormatException numberFormatException) {}
            }

            do {
                name = text4 + ++bd;
            } while (classRepository1.hasFieldNamed(className, name));
        }

        this.setName(name);
        classRepository1.reindexRenamedField(programClass1, this, sourceName);
        twoKeyMap.putValue(className, sourceName, name);
    }

    @Override
    public ClassFileBase getOwningClass() {
        return this.getProgramClass();
    }

    public ProgramClass getProgramClass() {
        return (ProgramClass) this.getParent();
    }

    public ProgramClass getTypeProgramClass() {
        String text = ClassFileBase.extractClassName(this.getDescriptor());
        return text != null ? ClassHierarchyNode.findProgramClass(text) : null;
    }

    @Override
    public boolean isProgramMember() {
        return true;
    }

    public boolean removeConstantValueAttribute() {
        ConstantValueAttribute constantValueAttribute = null;
        Attribute[] attributes1 = new Attribute[this.attributes.length - 1];
        int index = 0;

        for (int i = 0; i < this.attributes.length; i++) {
            if (this.attributes[i] instanceof ConstantValueAttribute) {
                constantValueAttribute = (ConstantValueAttribute) this.attributes[i];
            } else if (index < attributes1.length) {
                attributes1[index++] = this.attributes[i];
            }
        }

        if (constantValueAttribute != null) {
            this.attributes = attributes1;
            this.attributeCount = this.attributes.length;
            return true;
        }
        return false;
    }

    @Override
    public ConstantValueAttribute getConstantValueAttribute() {
        for (int i = 0; i < this.attributes.length; i++) {
            if (this.attributes[i] instanceof ConstantValueAttribute) {
                return (ConstantValueAttribute) this.attributes[i];
            }
        }

        return null;
    }
}
