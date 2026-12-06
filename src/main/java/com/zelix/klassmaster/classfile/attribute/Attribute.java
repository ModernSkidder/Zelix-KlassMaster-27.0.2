package com.zelix.klassmaster.classfile.attribute;

import com.zelix.klassmaster.classfile.ClassFileComponent;
import com.zelix.klassmaster.classfile.ClassFileInputStream;
import com.zelix.klassmaster.classfile.constpool.ConstantPoolEntry;
import com.zelix.klassmaster.classfile.constpool.ConstantUtf8;
import com.zelix.klassmaster.classfile.constpool.Utf8ConstantReplaceable;
import com.zelix.klassmaster.classfile.hierarchy.ClasspathClassFile;
import com.zelix.klassmaster.classfile.insn.LocalVariableList;
import com.zelix.klassmaster.exceptions.ClassFileFormatException;
import com.zelix.klassmaster.exceptions.ZKMProcessingException;
import com.zelix.klassmaster.util.EnumerableMap;
import com.zelix.klassmaster.util.ListMultimap;
import com.zelix.klassmaster.util.ThreeKeyMultiMap;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.DataOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.Map;

public abstract class Attribute extends ClassFileComponent implements Utf8ConstantReplaceable {
    public static final EnumerableMap ATTRIBUTE_NAME_FLAGS;

    static {
        HashMap hashMap = ZKMUtils.createHashMap();
        hashMap.put("ConstantValue", 1);
        hashMap.put("Code", 2);
        hashMap.put("Exceptions", 4);
        hashMap.put("SourceFile", 8);
        hashMap.put("LineNumberTable", 16);
        hashMap.put("SourceDebugExtension", 32);
        hashMap.put("LocalVariableTable", 64);
        hashMap.put("LocalVariableTypeTable", 128);
        hashMap.put("InnerClasses", 256);
        hashMap.put("Synthetic", 512);
        hashMap.put("Deprecated", 1024);
        hashMap.put("StackMap", 2048);
        hashMap.put("StackMapTable", 4096);
        hashMap.put("Signature", 8192);
        hashMap.put("Bridge", 16384);
        hashMap.put("EnclosingMethod", 32768);
        hashMap.put("RuntimeVisibleAnnotations", 65536);
        hashMap.put("RuntimeInvisibleAnnotations", 131072);
        hashMap.put("RuntimeVisibleParameterAnnotations", 262144);
        hashMap.put("RuntimeInvisibleParameterAnnotations", 524288);
        hashMap.put("AnnotationDefault", 1048576);
        hashMap.put("RuntimeVisibleTypeAnnotations", 2097152);
        hashMap.put("RuntimeInvisibleTypeAnnotations", 4194304);
        hashMap.put("BootstrapMethods", 8388608);
        hashMap.put("MethodParameters", 16777216);
        ATTRIBUTE_NAME_FLAGS = new EnumerableMap(hashMap);
    }

    public ConstantUtf8 nameConstant;
    public int length;
    private String attributeName;

    public Attribute(ClassFileComponent classFileComponent, int value, String text,
            ClassFileInputStream classFileInputStream, ListMultimap listMultimap) throws IOException {
        super(classFileComponent);
        this.nameConstant = (ConstantUtf8) this.getConstantPoolEntry(value);
        this.attributeName = text;
        this.length = classFileInputStream.readInt();
        listMultimap.addValue(this.nameConstant, this);
    }

    public Attribute(ClassFileComponent classFileComponent, ConstantUtf8 constantUtf8, int length) {
        super(classFileComponent);
        this.nameConstant = constantUtf8;
        this.attributeName = constantUtf8.getValue();
        this.length = length;
    }

    public static Attribute readAttribute(ClassFileComponent classFileComponent,
            ClassFileInputStream classFileInputStream, ListMultimap listMultimap, ListMultimap listMultimap1,
            ListMultimap listMultimap2, ListMultimap listMultimap3, ListMultimap listMultimap4,
            ListMultimap listMultimap5, ListMultimap listMultimap6, ListMultimap listMultimap7, PrintWriter printWriter,
            ListMultimap listMultimap8, ThreeKeyMultiMap threeKeyMultiMap) throws ZKMProcessingException, IOException {
        return readAttribute(
                classFileComponent,
                classFileInputStream,
                (LocalVariableList) null,
                listMultimap,
                listMultimap1,
                listMultimap2,
                listMultimap3,
                listMultimap4,
                listMultimap5,
                listMultimap6,
                listMultimap7,
                printWriter,
                listMultimap8,
                threeKeyMultiMap
        );
    }

    public static Attribute readClasspathAttribute(ClassFileComponent classFileComponent,
            ClassFileInputStream classFileInputStream, ListMultimap listMultimap, ListMultimap listMultimap1,
            ListMultimap listMultimap2, PrintWriter printWriter,
            ThreeKeyMultiMap threeKeyMultiMap) throws ZKMProcessingException, IOException {
        int value = classFileInputStream.readUnsignedShort();
        ConstantPoolEntry constantPoolEntry = classFileComponent.getConstantPoolEntry(value);
        if (constantPoolEntry == null) {
            throw new ClassFileFormatException(
                    classFileComponent.getOwningClass().getLocationName() + " : Illegal constant pool index in attribute : " + value + " : File is probably corrupt (C)"
            );
        }

        if (!(constantPoolEntry instanceof ConstantUtf8)) {
            throw new ClassFileFormatException(
                    classFileComponent.getOwningClass().getLocationName()
                            + " : Invalid attribute : "
                            + value
                            + " : '"
                            + constantPoolEntry.getClass().getName()
                            + "' : File is probably corrupt (D)"
            );
        }

        String value2 = ((ConstantUtf8) constantPoolEntry).getValue();
        switch (value2) {
            case "InnerClasses":
                return new InnerClassesAttribute(classFileComponent, value, value2, classFileInputStream, listMultimap, listMultimap2, printWriter);
            case "EnclosingMethod":
                return new EnclosingMethodAttribute(classFileComponent, value, value2, classFileInputStream, listMultimap, listMultimap1, listMultimap2, printWriter);
            case "NestHost":
                return new NestHostAttribute(classFileComponent, value, value2, classFileInputStream, listMultimap, listMultimap2);
            case "NestMembers":
                return new NestMembersAttribute(classFileComponent, value, value2, classFileInputStream, listMultimap);
            case "Code":
                return new RawCodeAttribute(classFileComponent, value, value2, classFileInputStream, listMultimap);
            case "RuntimeVisibleAnnotations":
                if (classFileComponent instanceof ClasspathClassFile) {
                    return new RuntimeVisibleAnnotationsAttribute(classFileComponent, value, value2, classFileInputStream, listMultimap, printWriter);
                }

                return new IgnoredAttribute(classFileComponent, value, value2, classFileInputStream, listMultimap);
            case "RuntimeInvisibleAnnotations":
                if (classFileComponent instanceof ClasspathClassFile) {
                    return new RuntimeInvisibleAnnotationsAttribute(classFileComponent, value, value2, classFileInputStream, listMultimap, printWriter);
                }

                return new IgnoredAttribute(classFileComponent, value, value2, classFileInputStream, listMultimap);
            case "Record":
                return new RecordAttribute(classFileComponent, value, value2, classFileInputStream, listMultimap, listMultimap2, threeKeyMultiMap, printWriter);
            default:
                return new IgnoredAttribute(classFileComponent, value, value2, classFileInputStream, listMultimap);
        }
    }

    public static Attribute readAttribute(ClassFileComponent classFileComponent,
            ClassFileInputStream classFileInputStream, LocalVariableList localVariableList1, ListMultimap listMultimap,
            ListMultimap listMultimap1, ListMultimap listMultimap2, ListMultimap listMultimap3,
            ListMultimap listMultimap4, ListMultimap listMultimap5, ListMultimap listMultimap6,
            ListMultimap listMultimap7, PrintWriter printWriter, ListMultimap listMultimap8,
            ThreeKeyMultiMap threeKeyMultiMap) throws ZKMProcessingException, IOException {
        int value = classFileInputStream.readUnsignedShort();
        ConstantPoolEntry constantPoolEntry = classFileComponent.getConstantPoolEntry(value);
        if (constantPoolEntry == null) {
            throw new ClassFileFormatException(
                    classFileComponent.getOwningClass().getLocationName() + " : Illegal constant pool index in attribute : " + value + " : File is probably corrupt (A)"
            );
        }

        if (!(constantPoolEntry instanceof ConstantUtf8)) {
            throw new ClassFileFormatException(
                    classFileComponent.getOwningClass().getLocationName()
                            + " : Invalid attribute : "
                            + value
                            + " : '"
                            + constantPoolEntry.getClass().getName()
                            + "' : File is probably corrupt (B)"
            );
        }

        String value2 = ((ConstantUtf8) constantPoolEntry).getValue();
        switch (value2) {
            case "ConstantValue":
                return new ConstantValueAttribute(classFileComponent, value, value2, classFileInputStream, listMultimap, listMultimap2, listMultimap3, listMultimap4);
            case "Code":
                return new CodeAttributeBody(
                        classFileComponent,
                        value,
                        value2,
                        classFileInputStream,
                        listMultimap,
                        listMultimap1,
                        listMultimap2,
                        listMultimap3,
                        listMultimap4,
                        listMultimap5,
                        listMultimap6,
                        listMultimap7,
                        printWriter,
                        threeKeyMultiMap,
                        listMultimap8
                );
            case "Exceptions":
                return new ExceptionsAttribute(classFileComponent, value, value2, classFileInputStream, listMultimap, listMultimap5);
            case "SourceFile":
                return new SourceFileAttribute(classFileComponent, value, value2, classFileInputStream, listMultimap);
            case "Signature":
                return new SignatureAttribute(classFileComponent, value, value2, classFileInputStream, listMultimap);
            case "LineNumberTable":
                return new LineNumberTableAttribute(classFileComponent, value, value2, classFileInputStream, listMultimap, printWriter, listMultimap8);
            case "LocalVariableTable":
                return new LocalVariableTableAttribute(
                        classFileComponent, value, value2, classFileInputStream, localVariableList1, listMultimap, printWriter, listMultimap8
                );
            case "LocalVariableTypeTable":
                return new LocalVariableTypeTableAttribute(
                        classFileComponent, value, value2, classFileInputStream, localVariableList1, listMultimap, printWriter, listMultimap8
                );
            case "InnerClasses":
                return new InnerClassesAttribute(classFileComponent, value, value2, classFileInputStream, listMultimap, listMultimap5, printWriter);
            case "Synthetic":
                return new SyntheticAttribute(classFileComponent, value, value2, classFileInputStream, listMultimap);
            case "Deprecated":
                return new DeprecatedAttribute(classFileComponent, value, value2, classFileInputStream, listMultimap);
            case "Bridge":
                return new BridgeAttribute(classFileComponent, value, value2, classFileInputStream, listMultimap);
            case "RuntimeVisibleAnnotations":
                return new RuntimeVisibleAnnotationsAttribute(classFileComponent, value, value2, classFileInputStream, listMultimap, printWriter);
            case "RuntimeInvisibleAnnotations":
                return new RuntimeInvisibleAnnotationsAttribute(classFileComponent, value, value2, classFileInputStream, listMultimap, printWriter);
            case "RuntimeVisibleParameterAnnotations":
                return new RuntimeVisibleParameterAnnotationsAttribute(classFileComponent, value, value2, classFileInputStream, listMultimap, printWriter);
            case "RuntimeInvisibleParameterAnnotations":
                return new RuntimeInvisibleParameterAnnotationsAttribute(classFileComponent, value, value2, classFileInputStream, listMultimap, printWriter);
            case "RuntimeVisibleTypeAnnotations":
                return new RuntimeVisibleTypeAnnotationsAttribute(classFileComponent, value, value2, classFileInputStream, listMultimap, listMultimap8, printWriter);
            case "RuntimeInvisibleTypeAnnotations":
                return new RuntimeInvisibleTypeAnnotationsAttribute(classFileComponent, value, value2, classFileInputStream, listMultimap, listMultimap8, printWriter);
            case "AnnotationDefault":
                return new AnnotationDefaultAttribute(classFileComponent, value, value2, classFileInputStream, listMultimap);
            case "EnclosingMethod":
                return new EnclosingMethodAttribute(classFileComponent, value, value2, classFileInputStream, listMultimap, listMultimap1, listMultimap5, printWriter);
            case "StackMap":
                return new StackMapAttribute(classFileComponent, value, value2, classFileInputStream, listMultimap, listMultimap5, printWriter, listMultimap8);
            case "StackMapTable":
                return new StackMapTableAttribute(classFileComponent, value, value2, classFileInputStream, listMultimap, listMultimap5, printWriter, listMultimap8);
            case "BootstrapMethods":
                return new BootstrapMethodsAttribute(
                        classFileComponent, value, value2, classFileInputStream, listMultimap, listMultimap2, listMultimap3, listMultimap4, listMultimap5, printWriter
                );
            case "SourceDebugExtension":
                return new SourceDebugExtensionAttribute(classFileComponent, value, value2, classFileInputStream, listMultimap);
            case "MethodParameters":
                return new MethodParametersAttribute(classFileComponent, value, value2, classFileInputStream, listMultimap, printWriter);
            case "Module":
                return new ModuleAttribute(classFileComponent, value, value2, classFileInputStream, listMultimap, listMultimap5);
            case "ModulePackages":
                return new ModulePackagesAttribute(classFileComponent, value, value2, classFileInputStream, listMultimap);
            case "ModuleVersion":
                return new ModuleVersionAttribute(classFileComponent, value, value2, classFileInputStream, listMultimap);
            case "ModuleMainClass":
                return new ModuleMainClassAttribute(classFileComponent, value, value2, classFileInputStream, listMultimap, listMultimap5);
            case "ModuleTarget":
                return new ModuleTargetAttribute(classFileComponent, value, value2, classFileInputStream, listMultimap);
            case "ModuleHashes":
                return new ModuleHashesAttribute(classFileComponent, value, value2, classFileInputStream, listMultimap);
            case "ModuleResolution":
                return new ModuleResolutionAttribute(classFileComponent, value, value2, classFileInputStream, listMultimap);
            case "NestHost":
                return new NestHostAttribute(classFileComponent, value, value2, classFileInputStream, listMultimap, listMultimap5);
            case "NestMembers":
                return new NestMembersAttribute(classFileComponent, value, value2, classFileInputStream, listMultimap);
            case "Record":
                return new RecordAttribute(classFileComponent, value, value2, classFileInputStream, listMultimap, listMultimap5, threeKeyMultiMap, printWriter);
            case "PermittedSubclasses":
                return new PermittedSubclassesAttribute(classFileComponent, value, value2, classFileInputStream, listMultimap, listMultimap5, printWriter);
            default:
                return new UnknownAttribute(classFileComponent, value, value2, classFileInputStream, listMultimap, threeKeyMultiMap);
        }
    }

    @Override
    public void replaceUtf8Constant(ConstantUtf8 constantUtf8, ConstantUtf8 constantUtf81) {
        if (this.nameConstant == constantUtf8) {
            this.nameConstant = constantUtf81;
        }
    }

    public void remapClassNames(Object context, Object context2, Object context3,
            Object context4) throws ZKMProcessingException {}

    public String getAttributeName() {
        return this.attributeName;
    }

    public final int getTotalSize() {
        return 6 + this.getLength();
    }

    public void writeRemapped(DataOutputStream dataOutputStream, Object map, Object context) throws IOException {
        ConstantUtf8 constantUtf8 = (ConstantUtf8) ((Map) map).get(this.nameConstant);
        if (constantUtf8 != null) {
            dataOutputStream.writeShort(constantUtf8.getIndex());
        } else {
            dataOutputStream.writeShort(this.nameConstant.getIndex());
        }

        dataOutputStream.writeInt(this.getLength());
    }

    public void write(DataOutputStream dataOutputStream) throws IOException {
        dataOutputStream.writeShort(this.nameConstant.getIndex());
        dataOutputStream.writeInt(this.getLength());
    }

    public ConstantUtf8 getNameConstant() {
        return this.nameConstant;
    }

    public int replaceLength(int length) {
        int value = this.length;
        this.length = length;
        return value;
    }

    public int getLength() {
        return this.length;
    }
}
