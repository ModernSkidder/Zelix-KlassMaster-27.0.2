package com.zelix.klassmaster.classfile.attribute;

import com.zelix.klassmaster.classfile.ClassFileBase;
import com.zelix.klassmaster.classfile.ClassFileComponent;
import com.zelix.klassmaster.classfile.ClassFileInputStream;
import com.zelix.klassmaster.classfile.constpool.UsedConstantsCollector;
import com.zelix.klassmaster.classfile.hierarchy.ClassResolver;
import com.zelix.klassmaster.config.IgnoreMissingReferencesSpec;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.exceptions.ZKMProcessingException;
import com.zelix.klassmaster.obfuscator.trim.TrimProcessor;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.util.ListMultimap;

import java.io.DataOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public abstract class AnnotationsAttribute extends AnnotationAttributeBase {
    public AnnotationEntry[] annotations;

    public AnnotationsAttribute(ClassFileComponent classFileComponent, int value, String text,
            ClassFileInputStream classFileInputStream, ListMultimap listMultimap, PrintWriter printWriter,
            String text2) throws IOException {
        super(classFileComponent, value, text, classFileInputStream, listMultimap);
        byte[] array = new byte[this.length];
        classFileInputStream.read(array);
        ClassFileInputStream classFileInputStream1 = ClassFileInputStream.fromBytes(array, false);

        try {
            if (this.length >= 2) {
                int bc = classFileInputStream1.readUnsignedShort();
                this.annotations = new AnnotationEntry[bc];

                for (int i = 0; i < bc; i++) {
                    this.annotations[i] = AnnotationEntry.read(this, classFileInputStream1, listMultimap);
                    if (!this.annotations[i].isValid()) {
                        super.valid = false;
                        super.rawBytes = array;
                        StringBuilder stringBuilder = new StringBuilder()
                                .append("ERROR: ")
                                .append(this.getLocationName())
                                .append(" : ")
                                .append(text2)
                                .append(" (C) ");
                        AnnotationEntry annotationEntry = this.annotations[i];
                        Integer integer1 = 9539;
                        Integer integer = 761259100;
                        printWriter.println(stringBuilder.append(annotationEntry.getErrorMessage(0, integer, integer1)).toString());
                    }
                }
            } else {
                super.valid = false;
                super.rawBytes = array;
                printWriter.println("ERROR: " + this.getLocationName() + " : " + text2 + " (D) : length=" + this.length);
            }
        } catch (IOException iOException) {
            super.valid = false;
            super.rawBytes = array;
            printWriter.println("ERROR: " + this.getLocationName() + " : " + text2 + " is possibly corrupt : " + iOException);
        } finally {
            classFileInputStream1.close();
        }
    }

    @Override
    public void collectReferencedMembers(Set set1, Set set2, Set set3, Set set4) {
        if (super.valid) {
            int index = 0;
            int index2 = index;

            for (AnnotationEntry[] annotationEntrys = this.annotations; index2 < annotationEntrys.length; annotationEntrys = this.annotations) {
                this.annotations[index].collectReferencedMembers(set1, set2, set3, set4);
                index2 = ++index;
            }
        }
    }

    @Override
    public void collectUsedConstants(char bc, int bd, UsedConstantsCollector usedConstantsCollector, char be) {
        usedConstantsCollector.markUsed(this.nameConstant, this, this.getParent());
        if (super.valid) {
            int index = 0;
            int index2 = index;

            for (AnnotationEntry[] annotationEntrys = this.annotations; index2 < annotationEntrys.length; annotationEntrys = this.annotations) {
                this.annotations[index].collectUsedConstants('\u0000', 1103830477, usedConstantsCollector, '鞍');
                index2 = ++index;
            }
        }
    }

    public String[] getAnnotationTypeNames() {
        if (!super.valid) {
            return new String[0];
        }

        String[] strings = new String[this.annotations.length];
        int index = 0;
        int index2 = 0;

        for (AnnotationEntry[] annotationEntrys = this.annotations; index2 < annotationEntrys.length; annotationEntrys = this.annotations) {
            strings[index] = this.annotations[index].getTypeName();
            index2 = ++index;
        }

        return strings;
    }

    @Override
    public void remapClassNames(Object context, Object context2, Object hashMap2,
            Object hashMap3) throws ZKMProcessingException {
        HashMap hashMap = (HashMap) hashMap3;
        HashMap hashMap1 = (HashMap) hashMap2;
        if (super.valid) {
            int index = 0;
            int index2 = index;

            for (AnnotationEntry[] annotationEntrys = this.annotations; index2 < annotationEntrys.length; annotationEntrys = this.annotations) {
                this.annotations[index].updateAfterClassRename(hashMap1, hashMap);
                index2 = ++index;
            }
        }
    }

    @Override
    public int getLength() {
        if (!super.valid) {
            return super.rawBytes.length;
        }

        int value = 2;

        for (AnnotationEntry annotationEntry : this.annotations) {
            value += annotationEntry.getByteLength();
        }

        this.length = value;
        return value;
    }

    @Override
    public void collectReferencedClasses(Set set1) {
        if (super.valid) {
            int index = 0;
            int index2 = index;

            for (AnnotationEntry[] annotationEntrys = this.annotations; index2 < annotationEntrys.length; annotationEntrys = this.annotations) {
                this.annotations[index].collectReferencedClasses(set1);
                index2 = ++index;
            }
        }
    }

    @Override
    public void resolveReferences(ClassResolver classResolver1,
            IgnoreMissingReferencesSpec ignoreMissingReferencesSpec1,
            ScriptEnvironment scriptEnvironment1) throws ZKMException, IOException {
        if (super.valid) {
            int index = 0;
            int index2 = index;

            for (AnnotationEntry[] annotationEntrys = this.annotations; index2 < annotationEntrys.length; annotationEntrys = this.annotations) {
                this.annotations[index].resolveReferences(classResolver1, ignoreMissingReferencesSpec1, scriptEnvironment1);
                index2 = ++index;
            }
        }
    }

    @Override
    public void writeRemapped(DataOutputStream dataOutputStream, Object map,
            Object scriptEnvironment) throws IOException {
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        Map map1 = (Map) map;
        ScriptEnvironment scriptEnvironment2 = scriptEnvironment1;
        Map map2 = map1;
        ScriptEnvironment scriptEnvironment3 = scriptEnvironment2;
        Map map3 = map2;
        DataOutputStream dataOutputStream1 = dataOutputStream;
        super.writeRemapped(dataOutputStream1, map3, scriptEnvironment3);
        if (super.valid) {
            dataOutputStream.writeShort(this.annotations.length);
            int index = 0;
            int index2 = 0;

            for (AnnotationEntry[] annotationEntrys = this.annotations; index2 < annotationEntrys.length; annotationEntrys = this.annotations) {
                this.annotations[index].writeRemapped(dataOutputStream, map1, scriptEnvironment1);
                index2 = ++index;
            }
        } else {
            dataOutputStream.write(super.rawBytes);
        }
    }

    @Override
    public void write(DataOutputStream dataOutputStream) throws IOException {
        super.write(dataOutputStream);
        if (super.valid) {
            dataOutputStream.writeShort(this.annotations.length);
            int index = 0;
            int index2 = 0;

            for (AnnotationEntry[] annotationEntrys = this.annotations; index2 < annotationEntrys.length; annotationEntrys = this.annotations) {
                this.annotations[index].write(15571, dataOutputStream, 54846, 41447);
                index2 = ++index;
            }
        } else {
            dataOutputStream.write(super.rawBytes);
        }
    }

    @Override
    public void applyMethodRenames() {
        if (super.valid) {
            int index = 0;
            int index2 = index;

            for (AnnotationEntry[] annotationEntrys = this.annotations; index2 < annotationEntrys.length; annotationEntrys = this.annotations) {
                this.annotations[index].updateAfterMethodRename();
                index2 = ++index;
            }
        }
    }

    public int getAnnotationCount() {
        return this.annotations.length;
    }

    @Override
    public void applyFieldRenames() {
        if (super.valid) {
            int index = 0;
            int index2 = index;

            for (AnnotationEntry[] annotationEntrys = this.annotations; index2 < annotationEntrys.length; annotationEntrys = this.annotations) {
                this.annotations[index].updateAfterFieldRename();
                index2 = ++index;
            }
        }
    }

    public AnnotationEntry findAnnotation(String text, boolean flag) {
        if (super.valid) {
            int index = 0;
            int index2 = index;

            for (AnnotationEntry[] annotationEntrys = this.annotations; index2 < annotationEntrys.length; annotationEntrys = this.annotations) {
                String resolvedTypeName;
                if (flag) {
                    resolvedTypeName = this.annotations[index].getResolvedTypeName();
                } else {
                    resolvedTypeName = this.annotations[index].getTypeName();
                }

                if (text.equals(resolvedTypeName)) {
                    return this.annotations[index];
                }

                index2 = ++index;
            }
        }

        return null;
    }

    @Override
    public boolean trimAnnotations(Object trimProcessor, Object scriptEnvironment, Object printWriter) {
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        TrimProcessor trimProcessor1 = (TrimProcessor) trimProcessor;
        if (super.valid) {
            boolean flag = false;
            boolean flag2 = true;
            ArrayList arrayList = new ArrayList();
            int index = 0;
            int index2 = 0;

            for (AnnotationEntry[] annotationEntrys1 = this.annotations; index2 < annotationEntrys1.length; annotationEntrys1 = this.annotations) {
                AnnotationEntry annotationEntry = this.annotations[index];
                ClassFileBase classFileBase = annotationEntry.getAnnotationClass();
                if (trimProcessor1.isAnnotationRetained(classFileBase)) {
                    arrayList.add(annotationEntry);
                    flag2 = false;
                    String message = "Retaining element in '"
                            + this.getAttributeName()
                            + "' attribute in "
                            + (this.isClassLevel() ? "" : "'" + this.getOwnerName() + "' in ")
                            + "class '"
                            + this.getDisplayLocationName()
                            + "' because of annotation attribute exclusion for class '"
                            + classFileBase.getInputPath()
                            + "'.";
                    if (scriptEnvironment1.isVerbose()) {
                        scriptEnvironment1.getLogWriter().println("\t" + message);
                    }

                    ((PrintWriter) printWriter).println(message);
                } else {
                    flag = true;
                }

                if (flag) {
                    AnnotationEntry[] annotationEntrys = new AnnotationEntry[arrayList.size()];
                    this.annotations = ((com.zelix.klassmaster.classfile.attribute.AnnotationEntry[]) (arrayList.toArray(annotationEntrys)));
                }

                index2 = ++index;
            }

            return flag2;
        }
        return false;
    }
}
