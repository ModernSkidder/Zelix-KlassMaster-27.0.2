package com.zelix.klassmaster.classfile.hierarchy;

import com.zelix.klassmaster.archive.InputFileLocation;
import com.zelix.klassmaster.classfile.ClassFileInputStream;
import com.zelix.klassmaster.config.IgnoreMissingReferencesSpec;
import com.zelix.klassmaster.exceptions.ClassFileLoadException;
import com.zelix.klassmaster.exceptions.ZKMClassNotFoundException;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.exceptions.ZKMProcessingException;
import com.zelix.klassmaster.util.MutableInt;
import com.zelix.klassmaster.util.ObservableHolder;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class ClasspathClassLoader {
    public final boolean caseSensitive;
    private final ClassPathReaderCache readerCache;
    public List versionedReaderCaches;

    public ClasspathClassLoader(ZKMClasspath zkmClasspath, boolean caseSensitive) throws ZKMException, IOException {
        this.readerCache = new ClassPathReaderCache(zkmClasspath, caseSensitive);
        zkmClasspath.setClassLoader(this);
        this.caseSensitive = caseSensitive;
    }

    public static ClasspathClassFile readClassFile(InputFileLocation inputFileLocation) throws ClassFileLoadException {
        String name = inputFileLocation.getName();
        int value = name.lastIndexOf(".class");
        if (value == -1) {
            throw new ClassFileLoadException("\"" + name + "\" doesn't end with \".class\"");
        }

        String text = name.substring(0, value);

        try {
            MutableInt mutableInt = new MutableInt(0);
            InputStream inputStream1 = inputFileLocation.openInputStream(mutableInt);
            if (inputStream1 != null) {
                ClassFileInputStream classFileInputStream = ClassFileInputStream.fromStream(inputStream1, mutableInt.getValue());
                return new ClasspathClassFile(classFileInputStream, inputFileLocation);
            }
            throw new ZKMClassNotFoundException(
                    text, "Class '" + ZKMUtils.slashesToDots(text) + "' not found. Check the classpath option and reopen classes. (3a)"
            );
        } catch (IOException iOException) {
            throw new ClassFileLoadException(text, "'" + text + "' : File error (D) : '" + iOException + "'");
        } catch (ZKMClassNotFoundException zkmClassNotFoundException) {
            throw zkmClassNotFoundException;
        } catch (ZKMProcessingException zkmProcessingException) {
            throw new ClassFileLoadException(zkmProcessingException.getMessage());
        }
    }

    public void resetReaderCaches() throws ZKMException, IOException {
        ClassPathReaderCache.resetCache(this.readerCache);
        if (this.versionedReaderCaches != null) {
            Iterator iterator = this.versionedReaderCaches.iterator();

            while (iterator.hasNext()) {
                ClassPathReaderCache.resetCache((ClassPathReaderCache) iterator.next());
            }
        }
    }

    public ClasspathClassFile loadClassFile(String text, Integer integer, boolean flag, String text2,
            IgnoreMissingReferencesSpec ignoreMissingReferencesSpec1) throws ZKMException, IOException {
        return this.loadClassFile(text, integer, flag, text2, false, ignoreMissingReferencesSpec1);
    }

    public ClasspathClassFile tryLoadClassFile(String text, boolean flag) throws ZKMException, IOException {
        try {
            Boolean boolean1 = flag;
            return this.loadClassFile(text, false, (String) null, boolean1);
        } catch (ClassFileLoadException classFileLoadException) {
            return null;
        }
    }

    public ClasspathClassFile loadClassFile(String text, boolean flag, String text2,
            boolean flag2) throws ZKMException, IOException {
        return this.loadClassFile(text, null, flag, text2, flag2, null);
    }

    public ClasspathClassFile loadClassFile(String text, Integer integer, boolean flag, String text2, boolean flag2,
            IgnoreMissingReferencesSpec ignoreMissingReferencesSpec1) throws ZKMException, IOException {
        if (text.startsWith("[")) {
            text = "java/lang/Object";
        }

        ClassPathReaderCache classPathReaderCache = this.readerCache;
        if (integer != null && this.versionedReaderCaches != null) {
            Iterator iterator = this.versionedReaderCaches.iterator();

            while (iterator.hasNext()) {
                ClassPathReaderCache classPathReaderCache1 = (ClassPathReaderCache) iterator.next();
                if (classPathReaderCache1.getClasspathRelease() <= integer) {
                    classPathReaderCache = classPathReaderCache1;
                }
            }
        }

        ClasspathClassFile classpathClassFile1 = (ClasspathClassFile) ClassPathReaderCache.getClassCache(classPathReaderCache).get(text);
        if (classpathClassFile1 != null) {
            return classpathClassFile1;
        }

        StringBuilder stringBuilder = new StringBuilder();
        if (text2 != null) {
            stringBuilder.append(" while ");
            stringBuilder.append(text2);
            if (integer != null) {
                stringBuilder.append(" (multi-release version ");
                stringBuilder.append(integer);
                stringBuilder.append(")");
            }
        }

        InputFileLocation inputFileLocation = ClassPathReaderCache.getResolver(classPathReaderCache).findClassFile(text, flag2);
        InputStream inputStream1 = null;
        int value = 0;
        if (inputFileLocation == null) {
            if (ClassPathReaderCache.getClasspath(classPathReaderCache).isJrtAvailable()) {
                try {
                    ObservableHolder observableHolder = new ObservableHolder();
                    byte[] byteArrayInputStream = ClassPathReaderCache.getClasspath(classPathReaderCache).readJrtClassBytes(text, observableHolder);
                    if (byteArrayInputStream != null) {
                        inputFileLocation = new InputFileLocation((Path) observableHolder.getValue(), ClassPathReaderCache.getClasspath(classPathReaderCache));
                        inputStream1 = new ByteArrayInputStream(byteArrayInputStream);
                        value = byteArrayInputStream.length;
                    }
                } catch (IOException iOException2) {
                    throw new ClassFileLoadException(text, "'" + text + "' : File error (A) : '" + iOException2 + "'");
                }
            }
        } else {
            MutableInt mutableInt = new MutableInt(0);

            try {
                inputStream1 = inputFileLocation.openInputStream(mutableInt);
                value = mutableInt.getValue();
            } catch (IOException iOException1) {
                throw new ClassFileLoadException(text, "'" + text + "' : File error (B) : '" + iOException1 + "'");
            }
        }

        if (inputStream1 == null) {
            ObservableHolder observableHolder1 = new ObservableHolder();
            if (ignoreMissingReferencesSpec1 != null && ignoreMissingReferencesSpec1.isMissingClassIgnored(text, observableHolder1)) {
                ignoreMissingReferencesSpec1.getScriptEnvironment()
                        .logMessage(
                                "Class '"
                                        + ZKMUtils.slashesToDots(text)
                                        + "' could not be found but it has been specified as able to be ignored. : '"
                                        + (String) observableHolder1.getValue()
                                        + "'",
                                true
                        );
                return null;
            } else if (flag) {
                throw new ZKMClassNotFoundException(
                        text, "Class '" + ZKMUtils.slashesToDots(text) + "' not found" + stringBuilder + ". Check the classpath option and reopen classes. (1a)"
                );
            } else {
                return null;
            }
        } else {
            ClassFileInputStream classFileInputStream;
            try {
                classFileInputStream = ClassFileInputStream.fromStream(inputStream1, value);
            } catch (IOException iOException) {
                throw new ClassFileLoadException(text, "'" + text + "' : File error (C) : " + iOException + "'");
            }

            synchronized (ClassPathReaderCache.getClassCache(classPathReaderCache)) {
                classpathClassFile1 = (ClasspathClassFile) ClassPathReaderCache.getClassCache(classPathReaderCache).get(text);
                if (classpathClassFile1 != null) {
                    return classpathClassFile1;
                }

                ClasspathClassFile classpathClassFile;
                try {
                    classpathClassFile = new ClasspathClassFile(classFileInputStream, inputFileLocation);
                    if (integer != null) {
                        classpathClassFile.setReleaseVersion(integer);
                    }
                } catch (ZKMProcessingException zkmProcessingException) {
                    throw new ClassFileLoadException(text, zkmProcessingException.getMessage());
                }

                if (!text.equals(classpathClassFile.getClassName())) {
                    String name = inputFileLocation.getName();
                    String archivePath = inputFileLocation.getArchivePath();
                    if (archivePath != null) {
                        throw new ClassFileLoadException(
                                text,
                                "File '"
                                        + name
                                        + "' in '"
                                        + archivePath
                                        + "' contains the class '"
                                        + classpathClassFile.getDottedClassName()
                                        + "' rather than '"
                                        + ZKMUtils.slashesToDots(text)
                                        + "' as expected."
                        );
                    }
                    throw new ClassFileLoadException(
                            text,
                            "File '"
                                    + name
                                    + "' contains the class '"
                                    + classpathClassFile.getDottedClassName()
                                    + "' rather than '"
                                    + ZKMUtils.slashesToDots(text)
                                    + "' as expected."
                    );
                }
                ClassPathReaderCache.getClassCache(classPathReaderCache).put(text, classpathClassFile);
                return classpathClassFile;
            }
        }
    }

    public ClasspathClassFile readUncachedClassFile(String text) {
        InputFileLocation inputFileLocation = ClassPathReaderCache.getResolver(this.readerCache).findInOwnCodeSource(text);
        if (inputFileLocation != null) {
            try {
                return readClassFile(inputFileLocation);
            } catch (ClassFileLoadException classFileLoadException) {}
        }

        return null;
    }

    public ClasspathClassFile loadVersionedClassFile(Integer integer, String text,
            boolean flag) throws ZKMException, IOException {
        return this.loadClassFile("java/lang/Object", integer, true, text, flag, null);
    }

    public void addVersionedClasspath(ZKMClasspath zkmClasspath) throws ZKMException, IOException {
        if (this.versionedReaderCaches == null) {
            this.versionedReaderCaches = new ArrayList();
        }

        zkmClasspath.setClassLoader(this);
        ClassPathReaderCache classPathReaderCache = new ClassPathReaderCache(zkmClasspath, this.caseSensitive);
        this.versionedReaderCaches.add(classPathReaderCache);
    }

    public ClasspathClassFile findClassFile(String text) throws ZKMException, IOException {
        return this.findClassFile(text, false, (String) null);
    }

    public void putCachedClass(String text, ClasspathClassFile classpathClassFile) {
        ClassPathReaderCache.getClassCache(this.readerCache).put(text, classpathClassFile);
        if (this.versionedReaderCaches != null) {
            Iterator iterator = this.versionedReaderCaches.iterator();

            while (iterator.hasNext()) {
                ClassPathReaderCache.getClassCache((ClassPathReaderCache) iterator.next()).put(text, classpathClassFile);
            }
        }
    }

    public ClassPathResolver getClassPathResolver() {
        ClassPathReaderCache.setResolverRetained(this.readerCache);
        return ClassPathReaderCache.getResolver(this.readerCache);
    }

    public ClasspathClassFile getClassFile(String text) throws ZKMException, IOException {
        return this.findClassFile(text, true, (String) null);
    }

    public void releaseReaders() {
        this.readerCache.close();
        if (this.versionedReaderCaches != null) {
            Iterator iterator = this.versionedReaderCaches.iterator();

            while (iterator.hasNext()) {
                ((ClassPathReaderCache) iterator.next()).close();
            }
        }
    }

    public ClasspathClassFile findClassFile(String text, boolean flag, String text2) throws ZKMException, IOException {
        return this.loadClassFile(text, flag, text2, false);
    }

    public ClasspathClassFile findClassFileQuietly(String text) throws ZKMException, IOException {
        try {
            return this.findClassFile(text, false, (String) null);
        } catch (ClassFileLoadException classFileLoadException) {
            return null;
        }
    }

    public void removeCachedClass(String text) {
        ClassPathReaderCache.getClassCache(this.readerCache).remove(text);
        if (this.versionedReaderCaches != null) {
            Iterator iterator = this.versionedReaderCaches.iterator();

            while (iterator.hasNext()) {
                ClassPathReaderCache.getClassCache((ClassPathReaderCache) iterator.next()).remove(text);
            }
        }
    }
}
