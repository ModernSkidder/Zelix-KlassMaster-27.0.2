package com.zelix.klassmaster.archive;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.log.MessageReporter;
import com.zelix.klassmaster.util.ObservableHolder;
import com.zelix.klassmaster.util.ZKMStringUtils;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipException;

public class ArchiveScanner {
    private ArchiveScanner() {}

    public static boolean isSkippedPath(String text, List list1, List list2, ObservableHolder observableHolder,
            ObservableHolder observableHolder1) throws ZKMException, IOException {
        observableHolder.setValue(null);
        String text2;
        char bd;
        if (ZKMFileUtils.caseSensitiveFileSystem) {
            String text3 = text;
            text2 = text3;
            bd = '\\';
        } else {
            String text4 = text.toUpperCase();
            text2 = text4;
            bd = '\\';
        }

        String text5 = text2.replace(bd, '/');
        int value = lastSeparatorIndex(text5);
        String text6 = text5.substring(value + 1);
        String text7 = text5.substring(0, value + 1);
        StringBuilder stringBuilder = new StringBuilder();

        for (int i = 0; i < list1.size(); i++) {
            String value2 = ((String) list1.get(i)).trim();
            if (value2.length() > 0) {
                stringBuilder.setLength(0);
                stringBuilder.append("*");
                stringBuilder.append(value2);
                String text8 = stringBuilder.toString();
                if (!ZKMFileUtils.caseSensitiveFileSystem) {
                    text8 = text8.toUpperCase();
                }

                int bc = lastSeparatorIndex(text8);
                String text9 = text8.substring(bc + 1);
                String text10 = text8.substring(0, bc + 1);
                if (ZKMStringUtils.matchesWildcard(text7, text10) && ZKMStringUtils.matchesWildcard(text6, text9)) {
                    observableHolder.setValue(value2);
                    if (list2 != null && isUnskippedPath(text7, text6, text10, text9, list2, observableHolder1)) {
                        return false;
                    }

                    return true;
                }
            }
        }

        return false;
    }

    public static boolean isUnskippedPath(String text, String text2, String text3, String text4, List list1,
            ObservableHolder observableHolder) throws ZKMException, IOException {
        observableHolder.setValue(null);
        int value = ZKMStringUtils.countChar(text3, '!');
        String extension = getExtension(text4);
        StringBuilder stringBuilder = new StringBuilder();

        for (int i = 0; i < list1.size(); i++) {
            String value2 = ((String) list1.get(i)).trim();
            if (value2.length() > 0 && ZKMStringUtils.countChar(value2, '!') == value) {
                stringBuilder.setLength(0);
                stringBuilder.append("*");
                stringBuilder.append(value2);
                String text5 = stringBuilder.toString();
                if (!ZKMFileUtils.caseSensitiveFileSystem) {
                    text5 = text5.toUpperCase();
                }

                int bc = lastSeparatorIndex(text5);
                String text6 = text5.substring(bc + 1);
                String text7 = text5.substring(0, bc + 1);
                String extension2 = getExtension(text6);
                if (!extension2.equals(extension)) {
                    String text8 = extension;
                    String text9 = extension2;
                    if (!ZKMStringUtils.matchesWildcard(text9, text8)) {
                        text8 = extension2;
                        text9 = extension;
                        if (!ZKMStringUtils.matchesWildcard(text9, text8)) {
                            continue;
                        }
                    }
                }

                String text10 = text7;
                String text11 = text;
                if (ZKMStringUtils.matchesWildcard(text11, text10)) {
                    text10 = text6;
                    text11 = text2;
                    if (ZKMStringUtils.matchesWildcard(text11, text10)) {
                        observableHolder.setValue(value2);
                        return true;
                    }
                }
            }
        }

        return false;
    }

    public static int lastSeparatorIndex(String text) {
        int value = text.lastIndexOf(47);
        int value2 = text.lastIndexOf("!");
        return Math.max(value, value2);
    }

    public static void scanArchive(File file1, Set set1, Map map1, OpenPathEntry openPathEntry, boolean flag,
            List list1, List list2, Set set2, Set set3, Set set4, Set set5, Set set6, Set set7, Set set8, Set set9,
            String text, SourceArchive sourceArchive1, ZipOutputTarget zipOutputTarget, Set set10,
            MessageReporter messageReporter1) throws ZKMException, IOException {
        String nestedEntryPath;
        if (sourceArchive1 != null) {
            nestedEntryPath = sourceArchive1.getNestedEntryPath(text);
        } else {
            nestedEntryPath = file1.getAbsolutePath();
        }

        Vector vector = new Vector();

        try {
            SourceArchive sourceArchive2 = (SourceArchive) map1.get(nestedEntryPath);
            if (sourceArchive2 == null) {
                if (sourceArchive1 != null) {
                    sourceArchive2 = new SourceArchive(file1.getAbsolutePath(), file1.length(), text, sourceArchive1);
                } else {
                    sourceArchive2 = new SourceArchive(
                            file1.getAbsolutePath(), file1.length(), text, openPathEntry.getExpectedInitialSha256(), openPathEntry.getExpectedFinalSha256()
                    );
                }

                map1.put(nestedEntryPath, sourceArchive2);
            }

            ArchivePathFilter archivePathFilter;
            if (openPathEntry != null) {
                archivePathFilter = openPathEntry.getFilter();
            } else {
                archivePathFilter = ArchivePathFilter.ACCEPT_ALL;
            }

            if (!list1.isEmpty() && sourceArchive1 != null) {
                if (!matchesFilter(nestedEntryPath, archivePathFilter)) {
                    messageReporter1.reportInfo(
                            "INFO:",
                            "Filtering out nested archive '"
                                    + nestedEntryPath
                                    + "' because it does not match specified filter '"
                                    + archivePathFilter.toFilterExpression()
                                    + "' (C)"
                    );
                    return;
                }

                ObservableHolder observableHolder = new ObservableHolder();
                ObservableHolder observableHolder3 = new ObservableHolder();
                boolean skippedPath = isSkippedPath(nestedEntryPath, list1, list2, observableHolder, observableHolder3);
                if (!observableHolder.isValueNull()) {
                    String text2 = (String) observableHolder.getValue();
                    messageReporter1.reportInfo("INFO:", "Skipping nested archive '" + nestedEntryPath + "' because of parameter -\"" + text2 + "\"");
                    set2.add(text2);
                }

                if (!observableHolder3.isValueNull()) {
                    String text3 = (String) observableHolder3.getValue();
                    messageReporter1.reportInfo("INFO:", "Unskipping nested archive '" + nestedEntryPath + "' because of parameter +\"" + text3 + "\"");
                    set3.add(text3);
                }

                if (skippedPath) {
                    set4.add(sourceArchive2);
                    return;
                }
            }

            boolean flag2 = false;
            ZipEntry zipEntry2 = null;
            ArchiveZipFile archiveZipFile = new ArchiveZipFile(file1);
            Enumeration<? extends ZipEntry> enumeration = archiveZipFile.entries();

            while (enumeration.hasMoreElements()) {
                ZipEntry zipEntry1 = (ZipEntry) enumeration.nextElement();
                if (!zipEntry1.isDirectory()) {
                    String name = zipEntry1.getName();
                    String text4 = (sourceArchive1 != null ? nestedEntryPath : text) + "!" + name;
                    if (matchesFilter(text4, archivePathFilter)) {
                        if (name.endsWith(".class")) {
                            ObservableHolder observableHolder5 = new ObservableHolder();
                            ObservableHolder observableHolder7 = new ObservableHolder();
                            boolean flag3 = !list1.isEmpty() && isSkippedPath(text4, list1, list2, observableHolder5, observableHolder7);
                            if (!observableHolder5.isValueNull()) {
                                String text5 = (String) observableHolder5.getValue();
                                set2.add(text5);
                                messageReporter1.reportInfo("INFO:", "Skipping class file '" + text4 + "' because of parameter -\"" + text5 + "\"");
                            }

                            if (!observableHolder7.isValueNull()) {
                                String text6 = (String) observableHolder7.getValue();
                                messageReporter1.reportInfo("INFO:", "Unskipping class file '" + text4 + "' because of parameter +\"" + text6 + "\"");
                                set3.add(text6);
                            }

                            if (flag3) {
                                set5.add(new InputFileLocation(archiveZipFile, zipEntry1, sourceArchive2));
                                if (set10.add(zipEntry1.getName())) {
                                    try {
                                        ZipEntryWriter zipEntryWriter = new ZipEntryWriter(
                                                zipOutputTarget.getOrCreateZipOutputStream(),
                                                zipEntry1.getName(),
                                                false,
                                                archiveZipFile.getInputStream(zipEntry1),
                                                (int) zipEntry1.getSize()
                                        );
                                        zipEntryWriter.writeEntry();
                                    } catch (IOException iOException2) {
                                        StringBuffer stringBuffer1 = new StringBuffer();
                                        stringBuffer1.append("Could not write to \"" + zipOutputTarget.getTempFilePath() + "\" : ");
                                        stringBuffer1.append(iOException2.getMessage());
                                        stringBuffer1.append(" (1)");
                                        messageReporter1.reportFatalError("FILE ERROR:", stringBuffer1.toString());
                                    }
                                } else {
                                    messageReporter1.reportWarning(
                                            "WARNING:",
                                            "Skipped class file '"
                                                    + zipEntry1.getName()
                                                    + "' skipped in more than one archive. Class '"
                                                    + text4
                                                    + "' will not be automatically added to the effective classpath."
                                    );
                                }
                            } else {
                                InputFileLocation inputFileLocation = new InputFileLocation(archiveZipFile, zipEntry1, sourceArchive2);
                                set1.add(inputFileLocation);
                                flag2 = true;
                            }
                        } else if (ZKMFileUtils.isXmlFileName(name)) {
                            ObservableHolder observableHolder4 = new ObservableHolder();
                            ObservableHolder observableHolder6 = new ObservableHolder();
                            boolean flag4 = !list1.isEmpty() && isSkippedPath(text4, list1, list2, observableHolder4, observableHolder6);
                            if (!observableHolder4.isValueNull()) {
                                String text7 = (String) observableHolder4.getValue();
                                MessageReporter messageReporter3;
                                String text8;
                                if (set2 != null) {
                                    set2.add(text7);
                                    messageReporter3 = messageReporter1;
                                    text8 = "INFO:";
                                } else {
                                    messageReporter3 = messageReporter1;
                                    text8 = "INFO:";
                                }

                                messageReporter3.reportInfo(text8, "Skipping file '" + text4 + "' because of parameter -\"" + text7 + "\"");
                            }

                            if (!observableHolder6.isValueNull()) {
                                String text9 = (String) observableHolder6.getValue();
                                messageReporter1.reportInfo("INFO:", "Unskipping file '" + text4 + "' because of parameter +\"" + text9 + "\"");
                                set3.add(text9);
                            }

                            if (flag4) {
                                set6.add(new InputFileLocation(archiveZipFile, zipEntry1, sourceArchive2));
                            }
                        } else if (!ZKMFileUtils.isYamlFileName(name) && !ZKMFileUtils.isPropertiesFileName(name)) {
                            boolean nestedArchiveEntry = false;

                            try {
                                nestedArchiveEntry = ZKMFileUtils.isNestedArchiveEntry(archiveZipFile, zipEntry1);
                            } catch (IOException iOException1) {
                                messageReporter1.reportError("FILE ERROR:", "File Error : " + iOException1);
                            }

                            if (nestedArchiveEntry) {
                                File file2 = ZKMFileUtils.extractEntryToTempFile(archiveZipFile, zipEntry1);
                                if (flag) {
                                    vector.addElement(new PendingNestedArchive(sourceArchive2, name, file2));
                                } else {
                                    SourceArchive sourceArchive3 = new SourceArchive(file2.getAbsolutePath(), file2.length(), name, sourceArchive2);
                                    map1.put(sourceArchive2.getNestedEntryPath(name), sourceArchive3);
                                    set4.add(sourceArchive3);
                                }
                            } else if (name.equalsIgnoreCase("META-INF/MANIFEST.MF")) {
                                if (zipEntry2 == null) {
                                    zipEntry2 = zipEntry1;
                                } else {
                                    messageReporter1.reportError(
                                            "FILE ERROR:", "More than one MANIFEST in '" + text + "' : '" + zipEntry2.getName() + "' '" + zipEntry1.getName() + "'"
                                    );
                                }
                            }
                        } else {
                            ObservableHolder observableHolder1 = new ObservableHolder();
                            ObservableHolder observableHolder2 = new ObservableHolder();
                            boolean flag5 = !list1.isEmpty() && isSkippedPath(text4, list1, list2, observableHolder1, observableHolder2);
                            if (!observableHolder1.isValueNull()) {
                                String text10 = (String) observableHolder1.getValue();
                                MessageReporter messageReporter2;
                                String text11;
                                if (set2 != null) {
                                    set2.add(text10);
                                    messageReporter2 = messageReporter1;
                                    text11 = "INFO:";
                                } else {
                                    messageReporter2 = messageReporter1;
                                    text11 = "INFO:";
                                }

                                messageReporter2.reportInfo(text11, "Skipping file '" + text4 + "' because of parameter -\"" + text10 + "\"");
                            }

                            if (!observableHolder2.isValueNull()) {
                                String text12 = (String) observableHolder2.getValue();
                                messageReporter1.reportInfo("INFO:", "Unskipping file '" + text4 + "' because of parameter +\"" + text12 + "\"");
                                set3.add(text12);
                            }

                            if (flag5) {
                                if (ZKMFileUtils.isYamlFileName(name)) {
                                    set7.add(new InputFileLocation(archiveZipFile, zipEntry1, sourceArchive2));
                                } else {
                                    set8.add(new InputFileLocation(archiveZipFile, zipEntry1, sourceArchive2));
                                }
                            }
                        }
                    } else {
                        set9.add(new InputFileLocation(archiveZipFile, zipEntry1, sourceArchive2));
                        messageReporter1.reportInfo(
                                "INFO:",
                                "Filtering out path '" + text4 + "' because it does not match specified filter '" + archivePathFilter.toFilterExpression() + "' (D)"
                        );
                    }
                }
            }

            if (zipEntry2 != null) {
                try {
                    ArchiveManifest archiveManifest = new ArchiveManifest(archiveZipFile, zipEntry2);
                    sourceArchive2.setManifest(archiveManifest);
                } catch (ZKMException zkmException) {
                    messageReporter1.reportFatalError("FILE ERROR:", "Invalid MANIFEST in '" + text + "' : " + zkmException.getMessage());
                } catch (IOException iOException) {
                    messageReporter1.reportFatalError("FILE ERROR:", "Error reading MANIFEST in '" + text + "' : " + iOException);
                }
            }

            if (!flag2) {
                archiveZipFile.close();
            }
        } catch (ZipException zipException) {
            map1.remove(nestedEntryPath);
            StringBuffer stringBuffer2 = new StringBuffer();
            stringBuffer2.append("\"" + nestedEntryPath + "\" couldn't be written or opened as an archive file : ");
            if (!nestedEntryPath.equals(text)) {
                stringBuffer2.append(" \"" + text + "\" : ");
            }

            stringBuffer2.append(zipException.getMessage());
            messageReporter1.reportWarning("ARCHIVE FILE ERROR:", stringBuffer2.toString());
        } catch (IOException iOException3) {
            map1.remove(nestedEntryPath);
            StringBuffer stringBuffer = new StringBuffer();
            stringBuffer.append("\"" + nestedEntryPath + "\" couldn't be opened or written : ");
            StringBuffer stringBuffer3;
            String message;
            if (!nestedEntryPath.equals(text)) {
                stringBuffer.append("\"" + text + "\" : ");
                stringBuffer3 = stringBuffer;
                message = iOException3.getMessage();
            } else {
                stringBuffer3 = stringBuffer;
                message = iOException3.getMessage();
            }

            stringBuffer3.append(message);
            messageReporter1.reportFatalError("FILE ERROR:", stringBuffer.toString());
        }

        for (int i = 0; i < vector.size(); i++) {
            PendingNestedArchive pendingNestedArchive = (PendingNestedArchive) vector.elementAt(i);
            scanArchive(
                    pendingNestedArchive.extractedFile,
                    set1,
                    map1,
                    openPathEntry,
                    flag,
                    list1,
                    list2,
                    set2,
                    set3,
                    set4,
                    set5,
                    set6,
                    set7,
                    set8,
                    set9,
                    pendingNestedArchive.entryName,
                    pendingNestedArchive.parentArchive,
                    zipOutputTarget,
                    set10,
                    messageReporter1
            );
        }
    }

    public static String getExtension(String text) {
        int index = text.lastIndexOf(46);
        if (index > -1 && index < text.length()) {
            return text.substring(index + 1);
        }
        return text.equals("*") ? "*" : "";
    }

    public static boolean matchesFilter(String text, ArchivePathFilter archivePathFilter) {
        return archivePathFilter == ArchivePathFilter.ACCEPT_ALL ? true : archivePathFilter.acceptsPath(text);
    }
}
