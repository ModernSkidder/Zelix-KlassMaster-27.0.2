package com.zelix.klassmaster.classfile.hierarchy;

import com.zelix.klassmaster.archive.*;
import com.zelix.klassmaster.config.HiddenOptionFlags;
import com.zelix.klassmaster.exceptions.AssertionFailedException;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.log.MessageReporter;
import com.zelix.klassmaster.util.ObjectPair;
import com.zelix.klassmaster.util.ObservableHolder;
import com.zelix.klassmaster.util.ZKMAssert;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.security.CodeSource;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.zip.ZipEntry;
import java.util.zip.ZipException;
import java.util.zip.ZipFile;

public class ClassPathResolver {
    public static final String FILE_SEPARATOR = System.getProperty("file.separator");
    public static final char FILE_SEPARATOR_CHAR = FILE_SEPARATOR.charAt(0);
    public static final String PATH_SEPARATOR = System.getProperty("path.separator");
    public static final String[] EMBEDDED_CLASS_DIRS = new String[]{"WEB-INF/classes/", "BOOT-INF/classes/"};
    public static final String MISSING_ENTRY_SUFFIX = String.valueOf('#');
    public static Object NOT_FOUND_MARKER = new Object();
    public List classpathEntries;
    public String classpathString;
    public Map lookupCache;
    public Set invalidEntries;
    public Set tempFiles = ZKMUtils.createHashSet();
    public Map resourceArchives = ZKMUtils.createHashMap();
    public boolean cacheMisses = false;

    public ClassPathResolver(String text) throws ZKMException, IOException {
        this(text, (MessageReporter) null);
    }

    private ClassPathResolver(String text, MessageReporter messageReporter1) throws ZKMException, IOException {
        this.setClasspath(text, messageReporter1);
    }

    public static void addManifestClassPath(ZipFile zipFile1, List list1, Set set1) {
        ZipEntry zipEntry1 = templateEntry(zipFile1, "META-INF/MANIFEST.MF");
        if (zipEntry1 != null) {
            ArchiveManifest archiveManifest;
            try {
                archiveManifest = new ArchiveManifest(zipFile1, zipEntry1);
            } catch (Exception exception) {
                return;
            }

            addManifestEntries(zipFile1, list1, set1, archiveManifest.getMainAttribute("Class-Path"));
            addManifestEntries(zipFile1, list1, set1, archiveManifest.getMainAttribute("Rsrc-Class-Path"));
        }
    }

    public static void extractNestedArchives(ZipFile zipFile1, List list1, Set set1, Set set2,
            MessageReporter messageReporter1) throws ZKMException, IOException {
        Enumeration<? extends ZipEntry> enumeration = zipFile1.entries();

        while (enumeration.hasMoreElements()) {
            ZipEntry zipEntry1 = (ZipEntry) enumeration.nextElement();
            String entryPath = ZKMFileUtils.getEntryPath(zipFile1, zipEntry1);
            if (!zipEntry1.isDirectory()) {
                boolean nestedArchiveEntry = false;

                try {
                    nestedArchiveEntry = ZKMFileUtils.isNestedArchiveEntry(zipFile1, zipEntry1);
                } catch (IOException iOException) {
                    set1.add(entryPath);
                }

                if (nestedArchiveEntry) {
                    File file1 = null;
                    boolean flag = false;

                    try {
                        file1 = ZKMFileUtils.extractEntryToTempFile(zipFile1, zipEntry1);
                        if (set2 != null) {
                            set2.add(file1.getAbsolutePath());
                        }
                    } catch (IOException iOException1) {
                        flag = true;
                        if (messageReporter1 != null) {
                            messageReporter1.reportFatalError(
                                    "FATAL ERROR:",
                                    "Could not create temporary file in '" + TempFileManager.tempDirPath + "' : '" + entryPath + "' : " + iOException1 + " (4)"
                            );
                        }
                    }

                    if (!flag && file1 != null) {
                        try {
                            ArchiveZipFile archiveZipFile = new ArchiveZipFile(file1);
                            list1.add(archiveZipFile);
                            extractNestedArchives(archiveZipFile, list1, set1, set2, messageReporter1);
                        } catch (IOException iOException2) {
                            if (messageReporter1 != null) {
                                messageReporter1.reportFatalError(
                                        "FATAL ERROR:",
                                        "Could not open ZipFile '"
                                                + file1.getAbsolutePath()
                                                + "' in '"
                                                + TempFileManager.tempDirPath
                                                + "' : '"
                                                + entryPath
                                                + "' : "
                                                + iOException2
                                );
                            }
                        }
                    }
                }
            }
        }
    }

    public static List parseClasspath(String text, Set set1) throws ZKMException, IOException {
        Object messageReporter = null;
        return parseClasspath(text, set1, (File) null, (MessageReporter) messageReporter);
    }

    public static void addManifestEntries(ZipFile zipFile1, List list1, Set set1, String text) {
        if (text != null) {
            StringTokenizer stringTokenizer = new StringTokenizer(text, " ");
            File file1 = new File(zipFile1.getName()).getParentFile();

            while (stringTokenizer.hasMoreTokens()) {
                String text2 = ZKMFileUtils.normalizeSeparators(stringTokenizer.nextToken().trim());
                text2 = ZKMFileUtils.resolveDotRelativePath(text2, file1);
                File file2;
                if (ZKMFileUtils.isRelativePath(text2)) {
                    file2 = new File(file1, text2);
                } else {
                    file2 = new File(text2);
                }

                if (file2.exists()) {
                    list1.add(file2.getAbsolutePath());
                } else {
                    set1.add(file2.getAbsolutePath() + '#');
                }
            }
        }
    }

    public static boolean archiveContainsClass(String text) {
        File file1 = new File(text);

        ArchiveZipFile archiveZipFile;
        try {
            archiveZipFile = new ArchiveZipFile(file1);
        } catch (IOException iOException1) {
            return false;
        }

        String text2 = toClassFileName("java/lang/Object", false);
        ZipEntry zipEntry1 = templateEntry(archiveZipFile, text2);
        boolean flag;
        if (zipEntry1 != null && !zipEntry1.isDirectory()) {
            flag = true;
        } else {
            flag = false;
        }

        try {
            com.zelix.klassmaster.util.ZKMUtils.<java.io.IOException>mayThrow();
            archiveZipFile.close();
        } catch (IOException iOException) {}

        return flag;
    }

    public static List parseClasspath(String text, Set set1, File file1,
            MessageReporter messageReporter1) throws ZKMException, IOException {
        MessageReporter messageReporter2 = messageReporter1;
        File file2 = file1;
        return parseClasspath(text, set1, (Set) null, file2, messageReporter2);
    }

    public static boolean addUniquePath(String text, Set set1) {
        String text2 = text;
        if (!ZKMFileUtils.caseSensitiveFileSystem) {
            text2 = text2.toUpperCase();
        }

        return set1.add(text2);
    }

    public static List parseClasspath(String text, Set set1, Set set2, File file1,
            MessageReporter messageReporter1) throws ZKMException, IOException {
        File file2 = file1;
        if (file2 == null) {
            file2 = ZKMFileUtils.USER_DIR_FILE;
        }

        Vector vector = new Vector();
        StringTokenizer stringTokenizer = new StringTokenizer(text, PATH_SEPARATOR);

        while (stringTokenizer.hasMoreTokens()) {
            String text2 = stringTokenizer.nextToken();
            if (text2.trim().length() > 0) {
                String text3 = ZKMFileUtils.normalizeSeparators(text2);
                text3 = ZKMFileUtils.resolveDotRelativePath(text3, file2);
                if (ZKMFileUtils.containsWildcard(text3)) {
                    ObservableHolder observableHolder = new ObservableHolder();
                    List list1 = ZKMFileUtils.expandFilePath(text3, file2, observableHolder);
                    if (observableHolder.isValueNull()) {
                        vector.addAll(list1);
                    } else {
                        set1.add(text3);
                    }
                } else {
                    vector.add(text3);
                }
            } else {
                set1.add(text2);
            }
        }

        ArrayList arrayList = new ArrayList(vector.size());
        HashSet hashSet = ZKMUtils.createHashSet();

        for (int i = 0; i < vector.size(); i++) {
            String text4 = (String) vector.get(i);
            if (addUniquePath(text4, hashSet)) {
                File file3;
                if (ZKMFileUtils.isRelativePath(text4)) {
                    file3 = new File(file2, text4);
                } else {
                    file3 = new File(text4);
                }

                if (file3.exists()) {
                    if (file3.isDirectory()) {
                        arrayList.add(file3);
                    } else {
                        try {
                            ArchiveZipFile archiveZipFile = new ArchiveZipFile(file3);
                            arrayList.add(archiveZipFile);
                            if (HiddenOptionFlags.FOLLOW_MANIFEST_CLASS_PATH) {
                                addManifestClassPath(archiveZipFile, vector, set1);
                            }

                            extractNestedArchives(archiveZipFile, arrayList, set1, set2, messageReporter1);
                        } catch (ZipException zipException) {
                            set1.add(file3.getAbsolutePath());
                        } catch (IOException iOException) {
                            set1.add(file3.getAbsolutePath());
                        }
                    }
                } else {
                    set1.add(file3.getAbsolutePath());
                }
            }
        }

        return arrayList;
    }

    public static String toClassFileName(String text, boolean flag) {
        return flag ? text.replace('/', FILE_SEPARATOR_CHAR) + ".class" : text + ".class";
    }

    private static ZipEntry templateEntry(ZipFile zipFile1, String text) {
        if (text != null && text.startsWith("com/zelix/")) {
            ZipEntry zipEntry1 = zipFile1.getEntry("zkm-templates/".concat(text));
            if (zipEntry1 != null) {
                return zipEntry1;
            }
        }

        return zipFile1.getEntry(text);
    }

    public void setClasspath(String text, MessageReporter messageReporter1) throws ZKMException, IOException {
        this.classpathString = text;
        this.invalidEntries = new LinkedHashSet();
        this.classpathEntries = parseClasspath(text, this.invalidEntries, this.tempFiles, (File) null, messageReporter1);
        if (HiddenOptionFlags.USE_PARALLEL) {
            this.lookupCache = new ConcurrentHashMap();
        } else {
            this.lookupCache = ZKMUtils.createHashMap();
        }
    }

    public Object[] getEntries() {
        return this.classpathEntries.toArray();
    }

    public boolean hasPackageDirectory(String text) {
        String text2 = text.replace('/', FILE_SEPARATOR_CHAR);
        int index = 0;
        int index2 = 0;

        for (List list1 = this.classpathEntries; index2 < list1.size(); list1 = this.classpathEntries) {
            Object file = this.classpathEntries.get(index);
            if (file instanceof File) {
                File file1 = (File) file;
                String text3 = file1.getAbsolutePath() + FILE_SEPARATOR + text2;
                File file2 = new File(text3);
                if (file2.exists() && file2.isDirectory()) {
                    return true;
                }
            } else if (file instanceof ZipFile) {
                ZipFile zipFile1 = (ZipFile) file;
                ZipEntry zipEntry1 = templateEntry(zipFile1, text);
                if (zipEntry1 != null && zipEntry1.isDirectory()) {
                    return true;
                }
            }

            index2 = ++index;
        }

        return false;
    }

    public InputFileLocation findInArchive(ZipFile zipFile1, String text) {
        String text2 = toClassFileName(text, false);
        ZipEntry zipEntry1 = templateEntry(zipFile1, text2);
        if (zipEntry1 == null) {
            for (String text3 : EMBEDDED_CLASS_DIRS) {
                String text4 = text3 + text2;
                zipEntry1 = templateEntry(zipFile1, text4);
                if (zipEntry1 != null) {
                    break;
                }
            }
        }

        if (zipEntry1 != null && !zipEntry1.isDirectory()) {
            File file1 = new File(zipFile1.getName());
            if (TempFileManager.isZkmTempFile(file1)) {
                String originalName = TempFileManager.getOriginalName(zipFile1.getName());
                if (originalName != null) {
                    SourceArchive sourceArchive1 = new SourceArchive(file1.getAbsolutePath(), file1.length(), originalName);
                    return new InputFileLocation(zipFile1, zipEntry1, sourceArchive1);
                }
            }

            return new InputFileLocation(zipFile1, zipEntry1);
        }
        return null;
    }

    public InputFileLocation findClassFile(String text, boolean flag) {
        Object file3 = this.lookupCache.get(text);
        if (file3 != null) {
            if (file3 == NOT_FOUND_MARKER) {
                return null;
            }

            if (file3 instanceof File) {
                return new InputFileLocation((File) file3);
            }

            if (file3 instanceof ObjectPair) {
                ObjectPair objectPair = (ObjectPair) file3;
                ZipFile zipFile1 = (ZipFile) objectPair.getFirst();
                ZipEntry zipEntry1 = (ZipEntry) objectPair.getSecond();
                return new InputFileLocation(zipFile1, zipEntry1);
            }
        }

        InputFileLocation inputFileLocation = null;
        int index = 0;
        int bc = 0;

        // IDEA and Gradle run configurations
        if (text != null && text.startsWith("com/zelix/")) {
            for (Object file4 : this.classpathEntries) {
                if (file4 instanceof File) {
                    inputFileLocation = this.findTemplateInDirectory((File) file4, text);
                    if (inputFileLocation != null) {
                        break;
                    }
                }
            }
        }

        for (List list1 = this.classpathEntries; inputFileLocation == null && bc < list1.size(); list1 = this.classpathEntries) {
            Object file5 = this.classpathEntries.get(index);
            if (file5 instanceof File) {
                inputFileLocation = this.findInDirectory((File) file5, text);
                if (inputFileLocation != null) {
                    break;
                }
            } else if (file5 instanceof ZipFile) {
                inputFileLocation = this.findInArchive((ZipFile) file5, text);
                if (inputFileLocation != null) {
                    break;
                }
            }

            bc = ++index;
        }

        if (flag && inputFileLocation == null) {
            URL uRL = this.getClass().getResource("/" + text.replace('.', '/') + ".class");
            if (uRL != null) {
                String protocol = uRL.getProtocol();
                String text2 = ZKMFileUtils.urlDecode(uRL.getPath());
                if (protocol.equalsIgnoreCase("jar")) {
                    File file1;
                    if (text2.substring(0, 5).equalsIgnoreCase("file:")) {
                        String text3 = text2.substring(5, text2.length());
                        int index2 = text3.indexOf(33);
                        boolean flag2 = index2 > 0;
                        String[] strings = new String[]{uRL.toString()};
                        ZKMAssert.assertTrue(flag2, strings);
                        flag2 = index2 == text3.lastIndexOf(33);
                        strings = new String[]{uRL.toString()};
                        ZKMAssert.assertTrue(flag2, strings);
                        String text4 = text3.substring(0, index2);
                        file1 = new File(text4);
                    } else {
                        file1 = new File(text2);
                    }

                    if (file1.exists() && !file1.isDirectory()) {
                        try {
                            String absolutePath = file1.getAbsolutePath();
                            ZipFile zipFile2;
                            if (this.resourceArchives.containsKey(absolutePath)) {
                                zipFile2 = (ZipFile) this.resourceArchives.get(absolutePath);
                            } else {
                                zipFile2 = new ArchiveZipFile(file1);
                                this.resourceArchives.put(absolutePath, zipFile2);
                            }

                            inputFileLocation = this.findInArchive(zipFile2, text);
                        } catch (IOException iOException) {}
                    }
                } else if (protocol.equalsIgnoreCase("file")) {
                    File file2 = new File(text2);
                    if (file2.exists() && !file2.isDirectory()) {
                        inputFileLocation = new InputFileLocation(file2);
                    }
                }
            }
        }

        if (this.cacheMisses && inputFileLocation == null) {
            this.lookupCache.put(text, NOT_FOUND_MARKER);
        }

        return inputFileLocation;
    }

    public InputFileLocation findInOwnCodeSource(String text) {
        CodeSource codeSource = this.getClass().getProtectionDomain().getCodeSource();
        if (codeSource != null) {
            URL uRL = codeSource.getLocation();
            if (uRL != null) {
                String protocol = uRL.getProtocol();
                String text2 = ZKMFileUtils.urlDecode(uRL.getPath());
                if (protocol.equalsIgnoreCase("file")) {
                    File file1 = new File(text2);
                    if (file1.exists()) {
                        InputFileLocation inputFileLocation = null;
                        if (file1.isDirectory()) {
                            inputFileLocation = this.findInDirectory(file1, text);
                        } else {
                            try {
                                ArchiveZipFile archiveZipFile = new ArchiveZipFile(file1);
                                inputFileLocation = this.findInArchive(archiveZipFile, text);
                            } catch (IOException iOException) {}
                        }

                        return inputFileLocation;
                    }
                } else if (protocol.equalsIgnoreCase("jar")) {
                    File file2;
                    boolean flag;
                    if (text2.substring(0, 5).equalsIgnoreCase("file:")) {
                        String text3 = text2.substring(5, text2.length());
                        int index = text3.indexOf(33);
                        flag = index > 0;
                        String[] strings = new String[]{uRL.toString()};
                        ZKMAssert.assertTrue(flag, strings);
                        flag = index == text3.lastIndexOf(33);
                        strings = new String[]{uRL.toString()};
                        ZKMAssert.assertTrue(flag, strings);
                        String text4 = text3.substring(0, index);
                        file2 = new File(text4);
                        flag = file2.exists();
                    } else {
                        file2 = new File(text2);
                        flag = file2.exists();
                    }

                    if (flag) {
                        InputFileLocation inputFileLocation1 = null;

                        try {
                            ArchiveZipFile archiveZipFile1 = new ArchiveZipFile(file2);
                            inputFileLocation1 = this.findInArchive(archiveZipFile1, text);
                        } catch (IOException iOException1) {}

                        return inputFileLocation1;
                    }
                } else {
                    String[] strings1 = new String[]{protocol};
                    ZKMAssert.assertTrue(false, strings1);
                }
            }
        }

        return null;
    }

    public void close() {
        if (this.classpathEntries != null) {
            int index = 0;
            int index2 = 0;

            for (List list1 = this.classpathEntries; index2 < list1.size(); list1 = this.classpathEntries) {
                Object zipFile = this.classpathEntries.get(index);
                if (zipFile instanceof ZipFile) {
                    ZipFile zipFile1 = (ZipFile) zipFile;

                    try {
                        zipFile1.close();
                    } catch (IOException iOException1) {}
                }

                index2 = ++index;
            }
        }

        Iterator iterator = this.resourceArchives.values().iterator();

        while (iterator.hasNext()) {
            ZipFile zipFile2 = (ZipFile) iterator.next();

            try {
                zipFile2.close();
            } catch (IOException iOException) {}
        }

        if (this.tempFiles != null) {
            iterator = this.tempFiles.iterator();

            while (iterator.hasNext()) {
                String text = (String) iterator.next();

                try {
                    File file1 = new File(text);
                    file1.delete();
                } catch (AssertionFailedException assertionFailedException) {
                    throw assertionFailedException;
                } catch (Throwable throwable) {}
            }
        }
    }

    public InputFileLocation findInDirectory(File file1, String text) {
        String text2 = file1.getAbsolutePath() + FILE_SEPARATOR + toClassFileName(text, true);
        File file2 = new File(text2);
        return file2.exists() && !file2.isDirectory() ? new InputFileLocation(file2) : null;
    }

    private InputFileLocation findTemplateInDirectory(File file1, String text) {
        File file2 = new File(file1, "zkm-templates" + FILE_SEPARATOR + toClassFileName(text, true));
        return file2.exists() && !file2.isDirectory() ? new InputFileLocation(file2) : null;
    }
}
