package com.zelix.klassmaster.xml;

import com.zelix.klassmaster.archive.ArchiveZipFile;
import com.zelix.klassmaster.archive.SourceArchive;
import com.zelix.klassmaster.archive.ZKMFileUtils;
import com.zelix.klassmaster.classfile.ProgramClass;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.log.MessageReporter;
import com.zelix.klassmaster.util.*;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.Map.Entry;
import java.util.zip.ZipEntry;

public class ResourceFileIndex {
    public final ThreeKeySetMultiMap defaultMethodClasses = new ThreeKeySetMultiMap();
    public ListMultimap archiveEntries = new ListMultimap();
    public Map standaloneFiles = ZKMUtils.createHashMap();
    public TwoKeyMap beanClassesByFile = new TwoKeyMap();
    public TwoKeyMap beanParentsByFile = new TwoKeyMap();
    public ListMultimap importersByFile = new ListMultimap();
    public ListMultimap importsByFile = new ListMultimap();

    public boolean matchesPathPattern(String text, String text2, String text3) {
        String text4 = text2.replace('/', ZKMFileUtils.FILE_SEPARATOR_CHAR);
        StringBuilder stringBuilder = new StringBuilder();
        if (text != null && text.length() != 0) {
            stringBuilder.append(text.replace('/', ZKMFileUtils.FILE_SEPARATOR_CHAR));
            if (stringBuilder.charAt(stringBuilder.length() - 1) != ZKMFileUtils.FILE_SEPARATOR_CHAR
                    && text4.charAt(text4.length() - 1) != ZKMFileUtils.FILE_SEPARATOR_CHAR) {
                stringBuilder.append(ZKMFileUtils.FILE_SEPARATOR_CHAR);
            }

            stringBuilder.append(text4);
        } else {
            stringBuilder.append(text4);
        }

        String text5 = "*" + text3.replace('/', ZKMFileUtils.FILE_SEPARATOR_CHAR);
        return ZKMStringUtils.matchesWildcard(stringBuilder.toString(), text5);
    }

    public void addFile(File file1) {
        this.standaloneFiles.put(file1.getAbsolutePath(), file1);
    }

    public List findMatchingPaths(String text, String text2) {
        ArrayList arrayList = new ArrayList();
        Enumeration enumeration = this.archiveEntries.keys();

        while (enumeration.hasMoreElements()) {
            String text3 = (String) enumeration.nextElement();
            if (this.matchesPathPattern(text2, text3, text)) {
                arrayList.add(text3);
            }
        }

        Iterator iterator = this.standaloneFiles.entrySet().iterator();

        while (iterator.hasNext()) {
            String text4 = (String) ((Entry) iterator.next()).getKey();
            if (this.matchesPathPattern(text2, text4, text)) {
                arrayList.add(text4);
            }
        }

        return arrayList;
    }

    public void addImport(String text, String text2) {
        this.importersByFile.addValue(text, text2);
        this.importsByFile.addValue(text2, text);
    }

    public void clear() {
        this.archiveEntries.clear();
        this.standaloneFiles.clear();
        this.defaultMethodClasses.clear();
        this.beanClassesByFile.clear();
        this.beanParentsByFile.clear();
        this.importersByFile.clear();
        this.importsByFile.clear();
    }

    public void addArchiveEntry(Object context, Object context2) {
        this.archiveEntries.addValue(context, context2);
    }

    public Map getBeanParents(Object context) {
        return this.beanParentsByFile.getInnerMap(context);
    }

    public List loadMatchingConfigFiles(String text, String text2, XmlConfigFileType xmlConfigFileType,
            MessageReporter messageReporter1) throws ZKMException, IOException {
        List list1 = this.findMatchingPaths(text, text2);
        if (list1.size() == 0 && text2 != null) {
            list1 = this.findMatchingPaths(text, (String) null);
        }

        ArrayList arrayList = new ArrayList();
        Iterator iterator = list1.iterator();

        while (iterator.hasNext()) {
            String text3 = (String) iterator.next();
            if (this.archiveEntries.containsKey(text3)) {
                List list2 = this.archiveEntries.getValues(text3);
                Iterator iterator1 = list2.iterator();

                while (iterator1.hasNext()) {
                    SourceArchive sourceArchive1 = (SourceArchive) iterator1.next();
                    String filePath = sourceArchive1.getFilePath();

                    ArchiveZipFile archiveZipFile;
                    try {
                        archiveZipFile = new ArchiveZipFile(filePath);
                    } catch (IOException iOException2) {
                        messageReporter1.reportError(
                                "ERROR:", "Could not open '" + filePath + "' as an archive file : " + sourceArchive1.getOriginalPath() + " : " + iOException2.getMessage()
                        );
                        continue;
                    }

                    ZipEntry zipEntry1 = archiveZipFile.getEntry(text3);
                    ObservableHolder observableHolder = new ObservableHolder();
                    MutableInt mutableInt = new MutableInt(0);
                    MutableInt mutableInt1 = new MutableInt(0);
                    MutableInt mutableInt2 = new MutableInt(Integer.MAX_VALUE);

                    String text4;
                    try {
                        text4 = XmlResourceProcessor.readZipEntryContent(archiveZipFile, zipEntry1, observableHolder, mutableInt, mutableInt1, mutableInt2);
                    } catch (IOException iOException1) {
                        messageReporter1.reportError(
                                "ERROR:",
                                "Could not get contents of  '"
                                        + zipEntry1.getName()
                                        + "' in '"
                                        + filePath
                                        + "' : "
                                        + sourceArchive1.getOriginalPath()
                                        + " : "
                                        + iOException1.getMessage()
                        );
                        continue;
                    }

                    XmlConfigFileType xmlConfigFileType1 = XmlConfigFileHandler.detectConfigFileType(text3, text4);
                    if (xmlConfigFileType1 == xmlConfigFileType) {
                        arrayList.add(
                                new TextResourceContent(
                                        observableHolder, mutableInt, mutableInt1, mutableInt2, ZKMFileUtils.describeEntryWithOriginal(archiveZipFile, zipEntry1), text4
                                )
                        );
                    }
                }
            }

            if (this.standaloneFiles.containsKey(text3)) {
                ObservableHolder observableHolder1 = new ObservableHolder();
                MutableInt mutableInt3 = new MutableInt(0);
                MutableInt mutableInt4 = new MutableInt(0);
                MutableInt mutableInt5 = new MutableInt(Integer.MAX_VALUE);

                try {
                    String text5 = XmlResourceProcessor.readFileContent(
                            (File) this.standaloneFiles.get(text3), observableHolder1, mutableInt3, mutableInt4, mutableInt5
                    );
                    XmlConfigFileType xmlConfigFileType2 = XmlConfigFileHandler.detectConfigFileType(text3, text5);
                    if (xmlConfigFileType2 == xmlConfigFileType) {
                        arrayList.add(new TextResourceContent(observableHolder1, mutableInt3, mutableInt4, mutableInt5, text3, text5));
                    }
                } catch (IOException iOException) {
                    messageReporter1.reportError("ERROR:", "Could not get read contents of  '" + text3 + "' : " + iOException.getMessage());
                }
            }
        }

        return arrayList;
    }

    public void addBeanParents(String text, Map map1) {
        Iterator iterator = map1.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry entry = (Entry) iterator.next();
            String text2 = (String) this.beanParentsByFile.putValue(text, entry.getKey(), entry.getValue());
        }
    }

    public void addBeanClasses(String text, Map map1) {
        Iterator iterator = map1.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry entry = (Entry) iterator.next();
            ProgramClass programClass1 = (ProgramClass) this.beanClassesByFile.putValue(text, entry.getKey(), entry.getValue());
        }
    }

    public Map getBeanClasses(Object context) {
        return this.beanClassesByFile.getInnerMap(context);
    }

    public List getImportedFiles(Object context) {
        return this.importsByFile.getValues(context);
    }

    public void addDefaultMethodClass(String text, String text2, ProgramClass programClass1) {
        this.defaultMethodClasses.addValue(text, "beans", text2, programClass1);
    }

    public List getImportingFiles(Object context) {
        return this.importersByFile.getValues(context);
    }

    public SetMultiMap getDefaultMethodClasses(String text) {
        return this.defaultMethodClasses.getSetMultiMap(text, "beans");
    }
}
