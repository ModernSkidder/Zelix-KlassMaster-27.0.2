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
import com.zelix.klassmaster.util.SetMultiMap;

import java.io.DataOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.*;

public abstract class TypeAnnotationsAttribute extends AnnotationAttributeBase {
    public AnnotationInfo[] annotations;

    public TypeAnnotationsAttribute(ClassFileComponent classFileComponent, int value, String text,
            ClassFileInputStream classFileInputStream, ListMultimap listMultimap, ListMultimap listMultimap1,
            PrintWriter printWriter, String text2) throws IOException {
        super(classFileComponent, value, text, classFileInputStream, listMultimap);
        byte[] array = new byte[this.length];
        classFileInputStream.read(array);
        ClassFileInputStream classFileInputStream1 = ClassFileInputStream.fromBytes(array, false);

        try {
            if (this.length >= 2) {
                int bc = classFileInputStream1.readUnsignedShort();
                this.annotations = new AnnotationInfo[bc];

                for (int i = 0; i < bc; i++) {
                    this.annotations[i] = new AnnotationInfo(this, classFileInputStream1, listMultimap, listMultimap1);
                    if (!this.annotations[i].isValid()) {
                        super.valid = false;
                        super.rawBytes = array;
                        printWriter.println("ERROR: " + this.getLocationName() + " : " + text2 + " (E) " + this.annotations[i].getErrorMessage());
                    }
                }
            } else {
                super.valid = false;
                super.rawBytes = array;
                printWriter.println("ERROR: " + this.getLocationName() + " : " + text2 + " (F) : length=" + this.length);
            }
        } catch (IOException iOException) {
            super.valid = false;
            super.rawBytes = array;
            printWriter.println("ERROR: " + this.getLocationName() + " : " + text2 + " is possibly corrupt : " + iOException);
        } finally {
            classFileInputStream1.close();
        }
    }

    public boolean isEmpty() {
        return this.annotations.length == 0;
    }

    public void registerLabelTargets(SetMultiMap setMultiMap) {
        AnnotationInfo[] annotationInfos = this.annotations;
        int count = annotationInfos.length;

        for (int i = 0; i < count; i++) {
            annotationInfos[i].collectLabelReferences(setMultiMap);
        }
    }

    @Override
    public final void remapClassNames(Object context, Object context2, Object hashMap2,
            Object hashMap3) throws ZKMProcessingException {
        HashMap hashMap = (HashMap) hashMap2;
        HashMap hashMap1 = (HashMap) hashMap3;
        if (super.valid) {
            int index = 0;
            int index2 = index;

            for (AnnotationInfo[] annotationInfos = this.annotations; index2 < annotationInfos.length; annotationInfos = this.annotations) {
                this.annotations[index].updateAfterClassRename(hashMap, hashMap1);
                index2 = ++index;
            }
        }
    }

    @Override
    public void write(DataOutputStream dataOutputStream) throws IOException {
        super.write(dataOutputStream);
        if (super.valid) {
            dataOutputStream.writeShort(this.annotations.length);
            int index = 0;
            int index2 = 0;

            for (AnnotationInfo[] annotationInfos = this.annotations; index2 < annotationInfos.length; annotationInfos = this.annotations) {
                this.annotations[index].write(15571, dataOutputStream, 54846, 41447);
                index2 = ++index;
            }
        } else {
            dataOutputStream.write(super.rawBytes);
        }
    }

    @Override
    public void resolveReferences(ClassResolver classResolver1,
            IgnoreMissingReferencesSpec ignoreMissingReferencesSpec1,
            ScriptEnvironment scriptEnvironment1) throws ZKMException, IOException {
        if (super.valid) {
            int index = 0;
            int index2 = index;

            for (AnnotationInfo[] annotationInfos = this.annotations; index2 < annotationInfos.length; annotationInfos = this.annotations) {
                this.annotations[index].resolveReferences(classResolver1, ignoreMissingReferencesSpec1, scriptEnvironment1);
                index2 = ++index;
            }
        }
    }

    @Override
    public boolean trimAnnotations(Object trimProcessor, Object scriptEnvironment, Object printWriter) {
        TrimProcessor trimProcessor1 = (TrimProcessor) trimProcessor;
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        if (super.valid) {
            boolean flag = false;
            boolean flag2 = true;
            ArrayList arrayList = new ArrayList();
            int index = 0;
            int index2 = 0;

            for (AnnotationInfo[] annotationInfos1 = this.annotations; index2 < annotationInfos1.length; annotationInfos1 = this.annotations) {
                AnnotationInfo annotationInfo = this.annotations[index];
                ClassFileBase classFileBase = annotationInfo.getAnnotationClass();
                if (trimProcessor1.isAnnotationRetained(classFileBase)) {
                    arrayList.add(annotationInfo);
                    flag2 = false;
                    String message = "Retaining element in '"
                            + this.getAttributeName()
                            + "' attribute in "
                            + (this.isClassLevel() ? "" : "'" + this.getOwnerName() + "' in ")
                            + "class '"
                            + this.getDisplayLocationName()
                            + "' because of annotation attribute exclusion for class '"
                            + annotationInfo.getInputPath()
                            + "'.";
                    if (scriptEnvironment1.isVerbose()) {
                        scriptEnvironment1.getLogWriter().println("\t" + message);
                    }

                    ((PrintWriter) printWriter).println(message);
                } else {
                    flag = true;
                }

                if (flag) {
                    AnnotationInfo[] annotationInfos = new AnnotationInfo[arrayList.size()];
                    this.annotations = ((com.zelix.klassmaster.classfile.attribute.AnnotationInfo[]) (arrayList.toArray(annotationInfos)));
                }

                index2 = ++index;
            }

            return flag2;
        }
        return false;
    }

    @Override
    public void applyMethodRenames() {
        if (super.valid) {
            int index = 0;
            int index2 = index;

            for (AnnotationInfo[] annotationInfos = this.annotations; index2 < annotationInfos.length; annotationInfos = this.annotations) {
                this.annotations[index].updateAfterMethodRename();
                index2 = ++index;
            }
        }
    }

    @Override
    public void collectReferencedClasses(Set set1) {
        if (super.valid) {
            int index = 0;
            int index2 = index;

            for (AnnotationInfo[] annotationInfos = this.annotations; index2 < annotationInfos.length; annotationInfos = this.annotations) {
                this.annotations[index].collectReferencedClasses(set1);
                index2 = ++index;
            }
        }
    }

    public int removeThrowsAnnotations() {
        ArrayList arrayList = new ArrayList(this.annotations.length);

        for (AnnotationInfo annotationInfo : this.annotations) {
            if (!annotationInfo.isThrowsTarget()) {
                arrayList.add(annotationInfo);
            }
        }

        AnnotationInfo[] annotationInfos;
        if (arrayList.size() < this.annotations.length) {
            this.annotations = ((com.zelix.klassmaster.classfile.attribute.AnnotationInfo[]) (arrayList.toArray(new AnnotationInfo[arrayList.size()])));
            annotationInfos = this.annotations;
        } else {
            annotationInfos = this.annotations;
        }

        return annotationInfos.length;
    }

    @Override
    public void applyFieldRenames() {
        if (super.valid) {
            int index = 0;
            int index2 = index;

            for (AnnotationInfo[] annotationInfos = this.annotations; index2 < annotationInfos.length; annotationInfos = this.annotations) {
                this.annotations[index].updateAfterFieldRename();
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

            for (AnnotationInfo[] annotationInfos = this.annotations; index2 < annotationInfos.length; annotationInfos = this.annotations) {
                this.annotations[index].writeRemapped(dataOutputStream, map1, scriptEnvironment1);
                index2 = ++index;
            }
        } else {
            dataOutputStream.write(super.rawBytes);
        }
    }

    public boolean removeSignatureDependentAnnotations() {
        boolean flag = false;
        ArrayList arrayList = new ArrayList(this.annotations.length);

        for (AnnotationInfo annotationInfo : this.annotations) {
            if (!annotationInfo.referencesTypeArguments()) {
                arrayList.add(annotationInfo);
            } else {
                flag = true;
            }
        }

        if (arrayList.size() < this.annotations.length) {
            this.annotations = ((com.zelix.klassmaster.classfile.attribute.AnnotationInfo[]) (arrayList.toArray(new AnnotationInfo[arrayList.size()])));
        }

        return flag;
    }

    public void removeAnnotationsAtLabels(HashSet hashSet, SetMultiMap setMultiMap) {
        ArrayList arrayList = new ArrayList(this.annotations.length);

        for (AnnotationInfo annotationInfo : this.annotations) {
            if (!annotationInfo.removeDeadLabelTargets(hashSet, setMultiMap)) {
                arrayList.add(annotationInfo);
            }
        }

        if (arrayList.size() < this.annotations.length) {
            this.annotations = ((com.zelix.klassmaster.classfile.attribute.AnnotationInfo[]) (arrayList.toArray(new AnnotationInfo[arrayList.size()])));
        }
    }

    @Override
    public void collectReferencedMembers(Set set1, Set set2, Set set3, Set set4) {
        if (super.valid) {
            int index = 0;
            int index2 = index;

            for (AnnotationInfo[] annotationInfos = this.annotations; index2 < annotationInfos.length; annotationInfos = this.annotations) {
                this.annotations[index].collectReferencedMembers(set1, set2, set3, set4);
                index2 = ++index;
            }
        }
    }

    @Override
    public final void collectUsedConstants(char bc, int bd, UsedConstantsCollector usedConstantsCollector, char be) {
        usedConstantsCollector.markUsed(this.nameConstant, this, this.getParent());
        if (super.valid) {
            int index = 0;
            int index2 = index;

            for (AnnotationInfo[] annotationInfos = this.annotations; index2 < annotationInfos.length; annotationInfos = this.annotations) {
                this.annotations[index].collectUsedConstants('\u0000', 1103830477, usedConstantsCollector, '鞍');
                index2 = ++index;
            }
        }
    }

    @Override
    public int getLength() {
        int value = 2;

        for (AnnotationInfo annotationInfo : this.annotations) {
            value += annotationInfo.getByteLength();
        }

        this.length = value;
        return value;
    }
}
