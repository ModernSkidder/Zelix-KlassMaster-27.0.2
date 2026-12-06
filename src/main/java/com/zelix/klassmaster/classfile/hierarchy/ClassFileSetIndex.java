package com.zelix.klassmaster.classfile.hierarchy;

import com.zelix.klassmaster.archive.ArchiveZipFile;
import com.zelix.klassmaster.archive.ClassFileNameFilter;
import com.zelix.klassmaster.archive.InputFileLocation;
import com.zelix.klassmaster.classfile.ClassFileBase;
import com.zelix.klassmaster.exceptions.ZKMProcessingException;
import com.zelix.klassmaster.obfuscator.rename.RootPackageNode;
import com.zelix.klassmaster.util.ListMultimap;
import com.zelix.klassmaster.util.SystemEnvironmentConstants;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;

public class ClassFileSetIndex {
    static {
        try {
            staticInit();
        } catch (Exception exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    public ClasspathClassFile[] classFiles;
    public Map classesByName;
    public ListMultimap classesByMethodKey;

    public ClassFileSetIndex(File[] files) throws ZKMProcessingException {
        ArrayList arrayList = new ArrayList(Math.max(files.length * 5, 10));

        for (int i = 0; i < files.length; i++) {
            if (files[i].exists() && files[i].isDirectory()) {
                String absolutePath = files[i].getAbsolutePath();
                String[] strings = files[i].list(new ClassFileNameFilter());
                if (strings != null) {
                    for (int j = 0; j < strings.length; j++) {
                        String text = absolutePath
                                + (absolutePath.endsWith(SystemEnvironmentConstants.FILE_SEPARATOR) ? "" : SystemEnvironmentConstants.FILE_SEPARATOR)
                                + strings[j];
                        arrayList.add(new InputFileLocation(text));
                    }
                }
            } else {
                try {
                    ArchiveZipFile archiveZipFile = new ArchiveZipFile(files[i]);
                    Enumeration<? extends ZipEntry> enumeration = archiveZipFile.entries();

                    while (enumeration.hasMoreElements()) {
                        ZipEntry zipEntry1 = (ZipEntry) enumeration.nextElement();
                        if (!zipEntry1.isDirectory() && zipEntry1.getName().endsWith(".class")) {
                            arrayList.add(new InputFileLocation(archiveZipFile, zipEntry1));
                        }
                    }
                } catch (IOException iOException) {
                    throw new ZKMProcessingException(iOException.toString() + " while reading " + files[i]);
                }
            }
        }

        this.classFiles = new ClasspathClassFile[arrayList.size()];
        this.classesByName = ZKMUtils.createHashMap(ZKMUtils.getPrimeCapacity(arrayList.size()));
        this.classesByMethodKey = new ListMultimap();

        for (int i = 0; i < arrayList.size(); i++) {
            InputFileLocation inputFileLocation = (InputFileLocation) arrayList.get(i);
            ClasspathClassFile classpathClassFile = ClasspathClassLoader.readClassFile(inputFileLocation);
            this.classFiles[i] = classpathClassFile;
            this.classesByName.put(classpathClassFile.getClassName(), classpathClassFile);
            LibraryMethod[] libraryMethods = classpathClassFile.getMethods();

            for (int j = 0; j < libraryMethods.length; j++) {
                this.classesByMethodKey.addValue(libraryMethods[j].getSourceNameAndDescriptor(), classpathClassFile);
            }
        }

        for (int i = 0; i < arrayList.size(); i++) {
            InputFileLocation inputFileLocation1 = (InputFileLocation) arrayList.get(i);
            inputFileLocation1.releaseResources();
        }
    }

    private static void staticInit() {}

    public synchronized List findSubclasses(Object context) {
        ArrayList arrayList = null;
        int index = 0;
        int index2 = 0;

        for (ClasspathClassFile[] classpathClassFiles = this.classFiles; index2 < classpathClassFiles.length; classpathClassFiles = this.classFiles) {
            ClassFileBase classFileBase = this.classFiles[index];

            do {
                String superclassName = classFileBase.getSuperclassName();
                if (superclassName.equals(context)) {
                    if (arrayList == null) {
                        arrayList = new ArrayList();
                    }

                    arrayList.add(this.classFiles[index]);
                    break;
                }

                if (superclassName.equals("java/lang/Object")) {
                    break;
                }

                classFileBase = (ClassFileBase) this.classesByName.get(superclassName);
            } while (classFileBase != null);

            index2 = ++index;
        }

        return arrayList;
    }

    public List getClassesDeclaringMethod(Object context) {
        List list1 = this.classesByMethodKey.getValues(context);
        return list1 == null ? null : new ArrayList(list1);
    }

    public RootPackageNode buildPackageTree() {
        RootPackageNode rootPackageNode1 = new RootPackageNode();
        rootPackageNode1.buildFromClasses(this.classFiles);
        return rootPackageNode1;
    }
}
