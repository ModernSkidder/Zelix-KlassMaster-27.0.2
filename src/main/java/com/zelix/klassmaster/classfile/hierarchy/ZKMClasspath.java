package com.zelix.klassmaster.classfile.hierarchy;

import com.zelix.klassmaster.archive.ArchiveZipFile;
import com.zelix.klassmaster.archive.TempFileManager;
import com.zelix.klassmaster.archive.ZKMFileUtils;
import com.zelix.klassmaster.classfile.ClassFileBase;
import com.zelix.klassmaster.config.HiddenOptionFlags;
import com.zelix.klassmaster.exceptions.ClassFileLoadException;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.log.MessageReporter;
import com.zelix.klassmaster.util.*;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.*;
import java.util.*;

public class ZKMClasspath extends ChangeObservable {
    public static final String JRT_FS_JAR_PATH = "lib" + SystemEnvironmentConstants.FILE_SEPARATOR + "jrt-fs.jar";
    public static String objectClassFilePath = "java/lang/Object".replace('/', SystemEnvironmentConstants.FILE_SEPARATOR_CHAR) + ".class";
    public boolean ownsJrtFileSystem;
    public boolean runtimeClassesFound;
    public FileSystem jrtFileSystem;
    public SetMultiMap moduleDirsByPackage;
    public ClasspathClassLoader classLoader;
    public boolean jrtAvailable;
    public String classpath;
    public Integer releaseVersion;

    public ZKMClasspath(String text) throws ZKMException, IOException {
        this(text, null, ZKMUtils.createHashSet());
    }

    public ZKMClasspath(String text, Set set1) throws ZKMException, IOException {
        this(text, null, set1);
    }

    public ZKMClasspath(String text, Integer integer) throws ZKMException, IOException {
        this(text, integer, ZKMUtils.createHashSet());
    }

    public ZKMClasspath(String text, Integer integer, Set set1) throws ZKMException, IOException {
        this.classpath = expandClasspath(text, set1);
        this.releaseVersion = integer;
    }

    public static FileSystem openJrtFileSystem(String text) {
        FileSystem fileSystem = null;

        try {
            if (JavaRuntimeVersion.isRuntimeAtLeastJava9()) {
                HashMap hashMap = ZKMUtils.createHashMap(13);
                hashMap.put("java.home", text);
                fileSystem = FileSystems.newFileSystem(URI.create("jrt:/"), hashMap);
            } else {
                URL uRL = Paths.get(text, "lib", "jrt-fs.jar").toUri().toURL();
                URLClassLoader uRLClassLoader = new URLClassLoader(new URL[]{uRL});
                fileSystem = FileSystems.newFileSystem(URI.create("jrt:/"), Collections.emptyMap(), uRLClassLoader);
            }
        } catch (IOException iOException) {}

        return fileSystem;
    }

    public static boolean containsRuntimeClasses(String text) {
        StringTokenizer stringTokenizer = new StringTokenizer(text, SystemEnvironmentConstants.PATH_SEPARATOR_String);

        while (stringTokenizer.hasMoreTokens()) {
            String text2 = stringTokenizer.nextToken();
            File file1 = new File(text2);
            if (file1.exists()) {
                if (file1.isDirectory()) {
                    String text3 = (text2.endsWith(SystemEnvironmentConstants.FILE_SEPARATOR) ? text2 : text2 + SystemEnvironmentConstants.FILE_SEPARATOR)
                            + objectClassFilePath;
                    if (new File(text3).exists()) {
                        return true;
                    }
                } else if (ZKMFileUtils.isKnownArchiveName(text2) && isRuntimeArchivePath(text2)) {
                    return true;
                }
            }
        }

        return false;
    }

    public static String describeClasspath(String text) {
        StringBuilder stringBuilder = new StringBuilder();
        StringTokenizer stringTokenizer = new StringTokenizer(text, SystemEnvironmentConstants.PATH_SEPARATOR_String);

        while (stringTokenizer.hasMoreTokens()) {
            String text2 = stringTokenizer.nextToken();
            stringBuilder.append(text2);
            if (TempFileManager.isZkmTempFilePath(text2)) {
                stringBuilder.append('(');
                stringBuilder.append(TempFileManager.getOriginalName(text2));
                stringBuilder.append(')');
            }

            if (stringTokenizer.hasMoreTokens()) {
                stringBuilder.append(SystemEnvironmentConstants.PATH_SEPARATOR_CHAR);
            }
        }

        return stringBuilder.toString();
    }

    public static String findRuntimeLibrary() {
        String absolutePath = null;
        if (SystemEnvironmentConstants.BOOT_CLASS_PATH != null
                && SystemEnvironmentConstants.BOOT_CLASS_PATH.length() > 0
                && containsRuntimeClasses(SystemEnvironmentConstants.BOOT_CLASS_PATH)) {
            absolutePath = filterExistingPaths(SystemEnvironmentConstants.BOOT_CLASS_PATH);
        }

        if (absolutePath == null && SystemEnvironmentConstants.JAVA_HOME != null && SystemEnvironmentConstants.JAVA_HOME.length() > 0) {
            File file1 = new File(SystemEnvironmentConstants.JAVA_HOME);
            if (file1.exists() && file1.isDirectory()) {
                String text = file1.getAbsolutePath() + SystemEnvironmentConstants.FILE_SEPARATOR + "lib";
                File file2 = new File(text);
                if (file2.exists() && file2.isDirectory()) {
                    File file3 = new File(file2, "rt.jar");
                    if (isRuntimeArchive(file3)) {
                        absolutePath = file3.getAbsolutePath();
                    } else {
                        File file4 = new File(file2, "classes.zip");
                        if (isRuntimeArchive(file4)) {
                            absolutePath = file4.getAbsolutePath();
                        }
                    }
                }
            }
        }

        return absolutePath;
    }

    public static FileSystem getDefaultJrtFileSystem() {
        FileSystem fileSystem = null;

        try {
            fileSystem = FileSystems.getFileSystem(URI.create("jrt:/"));
        } catch (ProviderNotFoundException providerNotFoundException) {}

        return fileSystem;
    }

    public static String filterExistingPaths(String text) {
        StringBuffer stringBuffer = new StringBuffer();
        StringTokenizer stringTokenizer = new StringTokenizer(text, SystemEnvironmentConstants.PATH_SEPARATOR_String);

        while (stringTokenizer.hasMoreTokens()) {
            String text2 = stringTokenizer.nextToken();
            if (new File(text2).exists()) {
                if (stringBuffer.length() > 0) {
                    stringBuffer.append(SystemEnvironmentConstants.PATH_SEPARATOR_String);
                }

                stringBuffer.append(text2);
            }
        }

        return stringBuffer.toString();
    }

    public static boolean isRuntimeArchive(File file1) {
        return file1.exists() && ClassPathResolver.archiveContainsClass(file1.getAbsolutePath());
    }

    public static boolean hasManifestDerivedPath(Set set1) {
        if (set1.size() > 0) {
            Iterator iterator = set1.iterator();

            while (iterator.hasNext()) {
                if (((String) iterator.next()).endsWith(ClassPathResolver.MISSING_ENTRY_SUFFIX)) {
                    return true;
                }
            }
        }

        return false;
    }

    public static boolean validateClasspath(String text, File file1, ObservableHolder observableHolder,
            MessageReporter messageReporter1, ObservableHolder observableHolder1) throws ZKMException, IOException {
        HashSet hashSet = ZKMUtils.createHashSet();
        List list1 = ClassPathResolver.parseClasspath(text, hashSet, file1, messageReporter1);
        StringBuilder stringBuilder = new StringBuilder();

        for (int i = 0; i < list1.size(); i++) {
            Object context = list1.get(i);
            boolean flag = false;
            if (context instanceof File) {
                stringBuilder.append(((File) list1.get(i)).getAbsolutePath());
                flag = true;
            } else {
                ArchiveZipFile archiveZipFile = (ArchiveZipFile) list1.get(i);
                if (!TempFileManager.isZkmTempFilePath(archiveZipFile.getName())) {
                    stringBuilder.append(archiveZipFile.getName());
                    flag = true;
                }
            }

            if (i + 1 < list1.size() && flag) {
                stringBuilder.append(SystemEnvironmentConstants.PATH_SEPARATOR_String);
            }
        }

        for (int i = 0; i < list1.size(); i++) {
            Object context2 = list1.get(i);
            if (context2 instanceof ArchiveZipFile) {
                try {
                    com.zelix.klassmaster.util.ZKMUtils.<java.io.IOException>mayThrow();
                    ((ArchiveZipFile) list1.get(i)).close();
                } catch (IOException iOException) {}
            }
        }

        observableHolder.setValue(stringBuilder.toString());
        if (hashSet.size() > 0) {
            observableHolder1.setValue(describeInvalidPaths(hashSet));
            return false;
        }
        return true;
    }

    public static String describeInvalidPaths(Set set1) {
        StringBuilder stringBuilder = new StringBuilder();
        int count = set1.size();
        int index = 0;

        for (Iterator iterator = set1.iterator(); iterator.hasNext(); index++) {
            String text = (String) iterator.next();
            stringBuilder.append("\"");
            stringBuilder.append(text);
            stringBuilder.append("\"");
            if (index + 2 < count) {
                stringBuilder.append(", ");
            } else if (index + 1 < count) {
                stringBuilder.append(" and ");
            }
        }

        if (set1.size() > 1) {
            stringBuilder.append(" are not valid paths.");
        } else {
            stringBuilder.append(" is not a valid path.");
        }

        if (hasManifestDerivedPath(set1)) {
            stringBuilder.append(" Any path marked with '");
            stringBuilder.append(ClassPathResolver.MISSING_ENTRY_SUFFIX);
            stringBuilder.append("' was derived from the \"Class-Path\" attribute contained in the manifest of one or more JARs.");
        }

        return stringBuilder.toString();
    }

    public static boolean isRuntimeArchivePath(String text) {
        return isRuntimeArchive(new File(text));
    }

    public static String expandClasspath(String text, Set set1) throws ZKMException, IOException {
        List list1 = ClassPathResolver.parseClasspath(text, set1);
        StringBuilder stringBuilder = new StringBuilder();

        for (int i = 0; i < list1.size(); i++) {
            Object context = list1.get(i);
            boolean flag = false;
            if (context instanceof File) {
                stringBuilder.append(((File) list1.get(i)).getAbsolutePath());
                flag = true;
            } else {
                label43:
                {
                    ArchiveZipFile archiveZipFile = (ArchiveZipFile) list1.get(i);
                    StringBuilder stringBuilder1;
                    String name;
                    if (!HiddenOptionFlags.ALLOW_TEMP_FILES_IN_CLASSPATH) {
                        if (TempFileManager.isZkmTempFilePath(archiveZipFile.getName())) {
                            break label43;
                        }

                        stringBuilder1 = stringBuilder;
                        name = archiveZipFile.getName();
                    } else {
                        stringBuilder1 = stringBuilder;
                        name = archiveZipFile.getName();
                    }

                    stringBuilder1.append(name);
                    flag = true;
                }
            }

            if (i + 1 < list1.size() && flag) {
                stringBuilder.append(SystemEnvironmentConstants.PATH_SEPARATOR_CHAR);
            }
        }

        for (int i = 0; i < list1.size(); i++) {
            Object context2 = list1.get(i);
            if (context2 instanceof ArchiveZipFile) {
                try {
                    com.zelix.klassmaster.util.ZKMUtils.<java.io.IOException>mayThrow();
                    ((ArchiveZipFile) list1.get(i)).close();
                } catch (IOException iOException) {}
            }
        }

        return stringBuilder.toString();
    }

    public static String expandClasspath(String text) throws ZKMException, IOException {
        return expandClasspath(text, ZKMUtils.createHashSet());
    }

    public String getClasspath() {
        return this.classpath;
    }

    public byte[] readJrtClassBytes(String text, ObservableHolder observableHolder) throws ZKMException, IOException {
        observableHolder.clearValue();
        if (!this.jrtAvailable) {
            return null;
        }

        String packagePath = ClassFileBase.getPackagePath(text);
        if (packagePath != null && packagePath.length() > 0) {
            Set set1 = this.moduleDirsByPackage.getValues(packagePath);
            if (set1 == null) {
                return null;
            }

            StringBuilder stringBuilder = new StringBuilder();
            Path path1 = null;
            Iterator iterator = set1.iterator();

            while (iterator.hasNext()) {
                String text2 = (String) iterator.next();
                stringBuilder.setLength(0);
                stringBuilder.append(text);
                stringBuilder.append(".class");
                Path path2 = this.jrtFileSystem.getPath(text2, stringBuilder.toString());
                if (Files.exists(path2)) {
                    path1 = path2;
                    break;
                }
            }

            if (path1 != null) {
                observableHolder.setValue(path1);
                return Files.readAllBytes(path1);
            }
            return null;
        }
        return null;
    }

    public List getUserClasspathEntries() {
        ArrayList arrayList = new ArrayList();
        StringTokenizer stringTokenizer = new StringTokenizer(this.classpath, SystemEnvironmentConstants.PATH_SEPARATOR_String);

        while (stringTokenizer.hasMoreTokens()) {
            String text = stringTokenizer.nextToken();
            if (!TempFileManager.isZkmTempFilePath(text)) {
                arrayList.add(text);
            }
        }

        return arrayList;
    }

    public void closeJrtFileSystem() {
        if (this.jrtFileSystem != null) {
            label19:
            if (this.ownsJrtFileSystem) {
                try {
                    this.jrtFileSystem.close();
                } catch (IOException iOException) {
                    this.jrtFileSystem = null;
                    break label19;
                }

                this.jrtFileSystem = null;
            } else {
                this.jrtFileSystem = null;
            }

            this.moduleDirsByPackage = null;
            this.jrtAvailable = false;
            this.ownsJrtFileSystem = false;
            this.runtimeClassesFound = false;
        }
    }

    public String prependClasspath(String text) throws ZKMException, IOException {
        String text2 = this.classpath;
        StringBuilder stringBuilder = new StringBuilder(expandClasspath(text));
        if (stringBuilder.length() > 0 && stringBuilder.charAt(stringBuilder.length() - 1) != SystemEnvironmentConstants.PATH_SEPARATOR_CHAR) {
            stringBuilder.append(SystemEnvironmentConstants.PATH_SEPARATOR_CHAR);
        }

        stringBuilder.append(this.classpath);
        this.classpath = stringBuilder.toString();
        this.setChanged();
        this.notifyObservers(this.classpath, null, null);
        return text2;
    }

    public boolean indexJrtPackages() {
        Path path = this.jrtFileSystem.getPath("packages", new String[0]);
        this.moduleDirsByPackage = new SetMultiMap();
        try (DirectoryStream<Path> directoryStream = Files.newDirectoryStream(path)) {
            for (Path path2 : directoryStream) {
                for (Path path3 : Files.newDirectoryStream(path2)) {
                    String text = path2.getFileName().toString().replace('.', '/');
                    String text2 = "/modules/" + path3.getFileName().toString();
                    this.moduleDirsByPackage.addValue(text, text2);
                }
            }
        } catch (IOException | DirectoryIteratorException exception) {
            return false;
        }
        return true;
    }

    public boolean isRuntimeClassesFound() {
        return this.runtimeClassesFound;
    }

    public Integer getReleaseVersion() {
        return this.releaseVersion;
    }

    public String setClasspath(String text) throws ZKMException, IOException {
        String text2 = this.classpath;
        this.classpath = expandClasspath(text);
        this.setChanged();
        this.notifyObservers(this.classpath, null, null);
        return text2;
    }

    public String getClasspathDescription() {
        return describeClasspath(this.classpath);
    }

    public ClasspathClassLoader getClassLoader() {
        return this.classLoader;
    }

    public void setClassLoader(ClasspathClassLoader classpathClassLoader1) {
        this.classLoader = classpathClassLoader1;
    }

    public boolean isJrtAvailable() {
        return this.jrtAvailable;
    }

    public boolean locateRuntimeClasses(ObservableHolder observableHolder,
            ObservableHolder observableHolder1) throws ZKMException, IOException {
        this.runtimeClassesFound = false;
        this.jrtAvailable = false;
        boolean flag = false;

        try {
            ClasspathClassLoader classpathClassLoader1 = this.classLoader;
            Integer integer = this.releaseVersion;
            Boolean boolean1 = false;
            classpathClassLoader1.loadVersionedClassFile(integer, (String) null, boolean1);
            flag = true;
        } catch (ClassFileLoadException classFileLoadException) {}

        if (!flag && JavaRuntimeVersion.isRuntimeAtLeastJava8()) {
            String text = this.findJavaHome();
            if (text != null) {
                this.jrtFileSystem = openJrtFileSystem(text);
                if (this.jrtFileSystem != null) {
                    flag = this.indexJrtPackages();
                    this.jrtAvailable = flag;
                    this.ownsJrtFileSystem = true;
                    if (this.jrtAvailable) {
                        observableHolder.setValue(text + SystemEnvironmentConstants.FILE_SEPARATOR + JRT_FS_JAR_PATH);
                    }
                }
            }
        }

        if (!flag) {
            String value = findRuntimeLibrary();
            if (value != null) {
                this.appendClasspath(value);
                observableHolder1.setValue(value);
                flag = true;
            }
        }

        if (!flag && JavaRuntimeVersion.isRuntimeAtLeastJava9()) {
            this.jrtFileSystem = getDefaultJrtFileSystem();
            if (this.jrtFileSystem != null) {
                flag = this.indexJrtPackages();
                this.jrtAvailable = flag;
                this.ownsJrtFileSystem = false;
                if (this.jrtAvailable) {
                    observableHolder1.setValue("jrt:/");
                }
            }
        }

        this.runtimeClassesFound = flag;
        return flag;
    }

    public String findJavaHome() {
        String absolutePath = null;
        String text = JRT_FS_JAR_PATH;

        for (String text2 : this.classpath.split(SystemEnvironmentConstants.PATH_SEPARATOR_String)) {
            if (ZKMFileUtils.caseSensitiveFileSystem ? text2.endsWith(text) : text2.toLowerCase().endsWith(text)) {
                File file1 = new File(text2);
                if (file1.exists() && !file1.isDirectory()) {
                    File file2 = file1.getParentFile().getParentFile();
                    if (file2 != null) {
                        absolutePath = file2.getAbsolutePath();
                        break;
                    }
                }
            }
        }

        return absolutePath;
    }

    public String appendClasspath(String text) throws ZKMException, IOException {
        String text2 = this.classpath;
        StringBuilder stringBuilder = new StringBuilder(this.classpath);
        if (stringBuilder.length() > 0 && stringBuilder.charAt(stringBuilder.length() - 1) != SystemEnvironmentConstants.PATH_SEPARATOR_CHAR) {
            stringBuilder.append(SystemEnvironmentConstants.PATH_SEPARATOR_CHAR);
        }

        stringBuilder.append(expandClasspath(text));
        this.classpath = stringBuilder.toString();
        this.setChanged();
        this.notifyObservers(this.classpath, null, null);
        return text2;
    }
}
