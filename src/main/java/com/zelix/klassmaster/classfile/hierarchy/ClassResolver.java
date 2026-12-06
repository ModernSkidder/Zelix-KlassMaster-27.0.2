package com.zelix.klassmaster.classfile.hierarchy;

import com.zelix.klassmaster.classfile.ClassFileBase;
import com.zelix.klassmaster.config.IgnoreMissingReferencesSpec;
import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.IOException;

public class ClassResolver {
    public ClasspathClassLoader classLoader;

    public ClassResolver(ClasspathClassLoader classpathClassLoader1) {
        this.classLoader = classpathClassLoader1;
    }

    public ClassFileBase getVersionedClass(String text, Integer integer, String text2) throws ZKMException, IOException {
        return this.findVersionedClass(text, integer, text2);
    }

    public ClassFileBase getClassFile(String text) throws ZKMException, IOException {
        return this.findClassFile(text, true, (String) null);
    }

    public ClassFileBase getVersionedClass(String text, Integer integer, String text2,
            IgnoreMissingReferencesSpec ignoreMissingReferencesSpec1) throws ZKMException, IOException {
        return this.resolveClass(text, integer, true, text2, ignoreMissingReferencesSpec1);
    }

    public ClassFileBase getClassFile(String text, String text2,
            IgnoreMissingReferencesSpec ignoreMissingReferencesSpec1) throws ZKMException, IOException {
        return this.resolveClass(text, null, true, text2, ignoreMissingReferencesSpec1);
    }

    public ClassFileBase findClassFile(String text) throws ZKMException, IOException {
        return this.findClassFile(text, false, (String) null);
    }

    public void releaseLoader() {
        if (this.classLoader != null) {
            this.classLoader.releaseReaders();
        }
    }

    public ClassFileBase findClassFile(String text, boolean flag, String text2) throws ZKMException, IOException {
        return this.resolveClass(text, null, flag, text2, null);
    }

    public ClassFileBase resolveClass(String text, Integer integer, boolean flag, String text2,
            IgnoreMissingReferencesSpec ignoreMissingReferencesSpec1) throws ZKMException, IOException {
        ClassFileBase classFileBase = ClassHierarchyNode.findClassFile(text);
        if (classFileBase != null) {
            return integer != null && classFileBase.hasVersionedVariants() ? classFileBase.selectVersionForRelease(integer) : classFileBase;
        }
        return this.classLoader.loadClassFile(text, integer, flag, text2, ignoreMissingReferencesSpec1);
    }

    public ClassFileBase findVersionedClass(String text, Integer integer, String text2) throws ZKMException, IOException {
        return this.resolveClass(text, integer, true, text2, null);
    }

    public ClassFileBase getClassFile(String text, String text2) throws ZKMException, IOException {
        return this.findClassFile(text, true, text2);
    }

    public ClassFileBase getVersionedClass(String text, Integer integer) throws ZKMException, IOException {
        return this.findVersionedClass(text, integer, (String) null);
    }
}
