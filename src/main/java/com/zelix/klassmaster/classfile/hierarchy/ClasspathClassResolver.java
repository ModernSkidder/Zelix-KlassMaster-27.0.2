package com.zelix.klassmaster.classfile.hierarchy;

import com.zelix.klassmaster.archive.InputFileLocation;
import com.zelix.klassmaster.changelog.TraceClassNotFoundException;
import com.zelix.klassmaster.classfile.ClassFileInputStream;
import com.zelix.klassmaster.classfile.ProgramClass;
import com.zelix.klassmaster.exceptions.ClassLookupException;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.exceptions.ZKMProcessingException;
import com.zelix.klassmaster.util.*;

import java.io.*;
import java.nio.file.Path;
import java.util.HashMap;

public class ClasspathClassResolver implements NodeVisitor {
    public static final Boolean CACHED_TRUE = Boolean.TRUE;
    public static final Boolean CACHED_FALSE = Boolean.FALSE;
    public final boolean caseSensitive;
    public ClassPathResolver classPathResolver;
    public HashMap classCache;
    public ListenerRegistry listenerRegistry = new ListenerRegistry();
    public ObservableHolder statusHolder = new ObservableHolder();
    public TwoKeyMap superclassCache = new TwoKeyMap();
    public TwoKeyMap interfaceCache = new TwoKeyMap();
    public ZKMClasspath classpath;

    public ClasspathClassResolver(ZKMClasspath zkmClasspath, boolean caseSensitive) throws ZKMException, IOException {
        this.classpath = zkmClasspath;
        this.caseSensitive = caseSensitive;
        this.classpath.addObserver(this);
        this.resetClassPathResolver();
    }

    public final boolean implementsInterface(String text, String text2) throws ZKMException, IOException {
        if (text.equals("java/lang/Object")) {
            return false;
        }

        Boolean boolean1 = (Boolean) this.interfaceCache.getValue(text2, text);
        if (boolean1 != null) {
            return boolean1;
        }

        ProgramClass programClass1 = this.loadProgramClass(text);
        ArrayEnumeration arrayEnumeration = new ArrayEnumeration(programClass1.getInterfaceNames());

        while (arrayEnumeration.hasMoreElements()) {
            String text3 = (String) arrayEnumeration.nextElement();
            if (text3.equals(text2)) {
                this.interfaceCache.putValue(text2, text, CACHED_TRUE);
                return true;
            }

            boolean flag = this.implementsInterface(text3, text2);
            if (flag) {
                this.interfaceCache.putValue(text2, text, CACHED_TRUE);
                return true;
            }
        }

        String superclassName = programClass1.getSuperclassName();
        boolean flag2 = this.implementsInterface(superclassName, text2);
        this.interfaceCache.putValue(text2, text, flag2 ? CACHED_TRUE : CACHED_FALSE);
        return flag2;
    }

    @Override
    public void handleObservedChange(ObservableModel observableModel1, Object context, Object context2,
            Object context3) throws ZKMException, IOException {
        this.resetClassPathResolver();
    }

    public final boolean isSubclassOf(String text, String text2) throws ZKMException, IOException {
        if (text.equals("java/lang/Object")) {
            return false;
        }
        Boolean boolean1 = (Boolean) this.superclassCache.getValue(text2, text);
        if (boolean1 != null) {
            return boolean1;
        }
        String superclassName = this.loadProgramClass(text).getSuperclassName();
        if (superclassName.equals(text2)) {
            this.superclassCache.putValue(text2, text, CACHED_TRUE);
            return true;
        } else if (superclassName.equals("java/lang/Object")) {
            this.superclassCache.putValue(text2, text, CACHED_FALSE);
            return false;
        } else {
            boolean subclassOf = this.isSubclassOf(superclassName, text2);
            this.superclassCache.putValue(text2, text, subclassOf ? CACHED_TRUE : CACHED_FALSE);
            return subclassOf;
        }
    }

    public void clearCaches() {
        if (this.classCache != null) {
            this.classCache.clear();
        }

        this.superclassCache.clear();
        this.interfaceCache.clear();
        this.listenerRegistry.removeAllObservers();
        if (this.classPathResolver != null) {
            this.classPathResolver.close();
        }

        if (this.classpath != null) {
            this.classpath.closeJrtFileSystem();
        }
    }

    public void resetClassPathResolver() throws ZKMException, IOException {
        if (this.classPathResolver != null) {
            this.classPathResolver.close();
        }

        this.classPathResolver = new ClassPathResolver(this.classpath.getClasspath());
        this.classCache = ZKMUtils.createHashMap();
    }

    public ProgramClass loadProgramClass(String text) throws ZKMException, IOException {
        String text2 = text;
        HashMap hashMap;
        if (text2.startsWith("[")) {
            text2 = "java/lang/Object";
            hashMap = this.classCache;
        } else {
            hashMap = this.classCache;
        }

        ProgramClass programClass1 = (ProgramClass) hashMap.get(text2);
        if (programClass1 != null) {
            return programClass1;
        }

        InputFileLocation inputFileLocation = this.classPathResolver.findClassFile(text2, false);
        int value;
        InputStream inputStream1;
        if (inputFileLocation == null) {
            if (!this.classpath.isJrtAvailable()) {
                throw new TraceClassNotFoundException(
                        text2, "Class '" + ZKMUtils.slashesToDots(text2) + "' not found. Check the classpath option and reopen classes. (4)"
                );
            }

            try {
                ObservableHolder observableHolder = new ObservableHolder();
                byte[] byteArrayInputStream = this.classpath.readJrtClassBytes(text2, observableHolder);
                if (byteArrayInputStream == null) {
                    throw new TraceClassNotFoundException(
                            text2, "Class '" + ZKMUtils.slashesToDots(text2) + "' not found. Check the classpath option and reopen classes. (3)"
                    );
                }

                inputFileLocation = new InputFileLocation((Path) observableHolder.getValue(), this.classpath);
                inputStream1 = new ByteArrayInputStream(byteArrayInputStream);
                value = byteArrayInputStream.length;
            } catch (IOException iOException2) {
                throw new TraceClassNotFoundException(
                        text2, "Class '" + ZKMUtils.slashesToDots(text2) + "' not found. Check the classpath option and reopen classes. (1)"
                );
            }
        } else {
            MutableInt mutableInt = new MutableInt(0);

            try {
                inputStream1 = inputFileLocation.openInputStream(mutableInt);
                value = mutableInt.getValue();
            } catch (IOException iOException1) {
                throw new TraceClassNotFoundException(text2, "'" + text2 + "' : File error (E) : '" + iOException1 + "'");
            }
        }

        try {
            if (inputStream1 != null) {
                ClassFileInputStream classFileInputStream = ClassFileInputStream.fromStream(inputStream1, value);
                StringWriter stringWriter1 = new StringWriter();
                PrintWriter printWriter = new PrintWriter(stringWriter1);
                StringWriter stringWriter = new StringWriter();
                new PrintWriter(stringWriter);
                ThreeKeyMultiMap threeKeyMultiMap = new ThreeKeyMultiMap(4, 3, 5, false);

                try {
                    programClass1 = new ProgramClass(
                            classFileInputStream, inputFileLocation, this.statusHolder, this.listenerRegistry, printWriter, threeKeyMultiMap
                    );
                } catch (ZKMProcessingException zkmProcessingException) {
                    throw new ClassLookupException(zkmProcessingException.getMessage());
                }

                if (!text2.equals(programClass1.getClassName())) {
                    String name = inputFileLocation.getName();
                    String archivePath = inputFileLocation.getArchivePath();
                    if (archivePath != null) {
                        throw new ClassLookupException(
                                "File '"
                                        + name
                                        + "' in '"
                                        + archivePath
                                        + "' contains the class '"
                                        + programClass1.getDottedClassName()
                                        + "' rather than '"
                                        + ZKMUtils.slashesToDots(text2)
                                        + "' as expected."
                        );
                    }
                    throw new ClassLookupException(
                            "File '"
                                    + name
                                    + "' contains the class '"
                                    + programClass1.getDottedClassName()
                                    + "' rather than '"
                                    + ZKMUtils.slashesToDots(text2)
                                    + "' as expected."
                    );
                }
                this.classCache.put(text2, programClass1);
                return programClass1;
            }
            throw new ClassLookupException("Class '" + ZKMUtils.slashesToDots(text2) + "' not found. Check the classpath option and reopen classes. (2)");
        } catch (IOException iOException) {
            throw new ClassLookupException("'" + ZKMUtils.slashesToDots(text2) + "' : File error (F) : " + iOException);
        }
    }
}
