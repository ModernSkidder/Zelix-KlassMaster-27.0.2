package com.zelix.klassmaster.xml;

import com.zelix.klassmaster.archive.*;
import com.zelix.klassmaster.classfile.hierarchy.ClassMemberLookup;
import com.zelix.klassmaster.classfile.hierarchy.ClassResolver;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.log.MessageReporter;
import com.zelix.klassmaster.util.MutableInt;
import com.zelix.klassmaster.util.ObservableHolder;
import com.zelix.klassmaster.util.TwoKeyMap;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.*;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public class ResourceFileAnalyzer {
    public final ResourceFileIndex resourceFileIndex;
    public final ClassMemberLookup classMemberLookup;
    public final ClassResolver classResolver;
    public Map openZipFiles = ZKMUtils.createHashMap();
    public SourceArchive[] sourceArchives;
    public Set excludedArchives;
    public MessageReporter messageReporter;

    public ResourceFileAnalyzer(SourceArchive[] sourceArchives1, Set set1, TwoKeyMap twoKeyMap, TwoKeyMap twoKeyMap1,
            TwoKeyMap twoKeyMap2, Enumeration enumeration, Enumeration enumeration1,
            ResourceFileIndex resourceFileIndex1, Enumeration enumeration2, Enumeration enumeration3,
            ClassMemberLookup classMemberLookup1, ClassResolver classResolver1, MessageReporter messageReporter1,
            Map map1, Map map2, Map map3, TwoKeyMap twoKeyMap3, Map map4) throws ZKMException, IOException {
        this.sourceArchives = sourceArchives1;
        this.excludedArchives = set1;
        this.resourceFileIndex = resourceFileIndex1;
        this.classMemberLookup = classMemberLookup1;
        this.classResolver = classResolver1;
        this.messageReporter = messageReporter1;

        try {
            this.openArchives();
            this.analyzeJadFiles(enumeration, map1);
            this.analyzeXmlFiles(enumeration1, map1, map2, map3, twoKeyMap3);
            this.analyzeYamlFiles(enumeration2, map1);
            this.analyzePropertiesFiles(enumeration3, map1);
            this.analyzeArchiveEntries(map1, map2, map3, twoKeyMap3, map4, twoKeyMap, twoKeyMap1, twoKeyMap2);
        } finally {
            this.closeZipFiles();
        }
    }

    public void analyzeYamlFiles(Enumeration enumeration, Map map1) throws ZKMException, IOException {
        if (enumeration != null) {
            while (enumeration.hasMoreElements()) {
                InputFileLocation inputFileLocation = (InputFileLocation) enumeration.nextElement();
                String qualifiedName = inputFileLocation.getQualifiedName();

                try {
                    FileInputStream fileInputStream = new FileInputStream(inputFileLocation.getFile());
                    BufferedReader bufferedReader = ZKMFileUtils.createBomAwareReader(fileInputStream);
                    new ResourceClassRefScanner(bufferedReader, qualifiedName, map1);
                } catch (IOException iOException) {
                    this.messageReporter.reportError("FILE ERROR:", "Unexpected error analyzing YAML file '" + qualifiedName + "' (B) : " + iOException.getMessage());
                }
            }
        }
    }

    public void closeZipFiles() {
        Iterator iterator = this.openZipFiles.values().iterator();

        while (iterator.hasNext()) {
            ZipFile zipFile1 = (ZipFile) iterator.next();
            String name = zipFile1.getName();

            try {
                zipFile1.close();
            } catch (IOException iOException) {
                this.messageReporter.reportWarning("FILE ERROR (4)", "FILE ERROR (4) '" + name + "' : " + iOException.getMessage());
            }
        }
    }

    public void analyzePropertiesFiles(Enumeration enumeration, Map map1) throws ZKMException, IOException {
        if (enumeration != null) {
            while (enumeration.hasMoreElements()) {
                InputFileLocation inputFileLocation = (InputFileLocation) enumeration.nextElement();
                String qualifiedName = inputFileLocation.getQualifiedName();

                try {
                    FileInputStream fileInputStream = new FileInputStream(inputFileLocation.getFile());
                    BufferedReader bufferedReader = ZKMFileUtils.createBomAwareReader(fileInputStream);
                    new PropertiesClassRefScanner(bufferedReader, qualifiedName, map1);
                } catch (IOException iOException) {
                    this.messageReporter.reportError("FILE ERROR:", "Unexpected error analyzing PROPERTIES file '" + qualifiedName + "' (C) : " + iOException.getMessage());
                }
            }
        }
    }

    public void analyzeJadFiles(Enumeration enumeration, Map map1) {
        if (enumeration != null) {
            while (enumeration.hasMoreElements()) {
                JadFile jadFile1 = (JadFile) enumeration.nextElement();
                jadFile1.collectMidletClasses(jadFile1.getJadFilePath(), map1);
            }
        }
    }

    public void analyzeXmlFiles(Enumeration enumeration, Map map1, Map map2, Map map3,
            TwoKeyMap twoKeyMap) throws ZKMException, IOException {
        if (enumeration != null) {
            while (enumeration.hasMoreElements()) {
                InputFileLocation inputFileLocation = (InputFileLocation) enumeration.nextElement();
                String qualifiedName = inputFileLocation.getQualifiedName();

                try {
                    ObservableHolder observableHolder = new ObservableHolder();
                    MutableInt mutableInt = new MutableInt(0);
                    MutableInt mutableInt1 = new MutableInt(0);
                    MutableInt mutableInt2 = new MutableInt(Integer.MAX_VALUE);
                    String text = XmlResourceProcessor.readFileContent(inputFileLocation.getFile(), observableHolder, mutableInt, mutableInt1, mutableInt2);
                    XmlContentHandler xmlContentHandler = XmlConfigFileHandler.createAnalysisHandler(
                            qualifiedName, text, this.resourceFileIndex, this.classMemberLookup, this.classResolver, this.messageReporter
                    );
                    File file1 = inputFileLocation.getFile();
                    String text2 = (String) observableHolder.getValue();
                    XmlContentHandler xmlContentHandler1 = xmlContentHandler;
                    new XmlResourceReader(file1, mutableInt, mutableInt1, mutableInt2, text2, xmlContentHandler1, map1, map2, map3, twoKeyMap);
                } catch (ZKMException zkmException) {
                    this.messageReporter.reportError("FILE ERROR:", "Invalid XML file '" + qualifiedName + "' (A) : " + zkmException.getMessage());
                } catch (IOException iOException) {
                    this.messageReporter.reportError("FILE ERROR:", "Error reading or writing XML file '" + qualifiedName + "' (A) : " + iOException.getMessage());
                } catch (Exception exception) {
                    this.messageReporter.reportError("FILE ERROR:", "Unexpected error analyzing XML file '" + qualifiedName + "' (A) : " + exception.getMessage());
                }
            }
        }
    }

    public void openArchives() {
        int index = 0;
        int index2 = 0;

        for (SourceArchive[] sourceArchives1 = this.sourceArchives; index2 < sourceArchives1.length; sourceArchives1 = this.sourceArchives) {
            String filePath = this.sourceArchives[index].getFilePath();

            try {
                ArchiveZipFile archiveZipFile = new ArchiveZipFile(filePath);
                this.openZipFiles.put(this.sourceArchives[index], archiveZipFile);
            } catch (IOException iOException) {
                this.messageReporter.reportWarning("FILE ERROR (3)", "Couldn't open '" + filePath + "'. : " + iOException.getMessage());
            }

            index2 = ++index;
        }
    }

    public boolean isNestedArchiveEntry(ZipFile zipFile1, ZipEntry zipEntry1,
            MessageReporter messageReporter1) throws ZKMException, IOException {
        try {
            return ZKMFileUtils.isNestedArchiveEntry(zipFile1, zipEntry1);
        } catch (IOException iOException) {
            messageReporter1.reportError("FILE ERROR:", "File read error : " + iOException.getMessage());
            return false;
        }
    }

    public void analyzeArchiveEntries(Map map1, Map map2, Map map3, TwoKeyMap twoKeyMap, Map map4, TwoKeyMap twoKeyMap1,
            TwoKeyMap twoKeyMap2, TwoKeyMap twoKeyMap3) throws ZKMException, IOException {
        Iterator iterator = this.openZipFiles.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry entry = (Entry) iterator.next();
            SourceArchive sourceArchive1 = (SourceArchive) entry.getKey();
            String name = sourceArchive1.getName();
            ZipFile zipFile1 = (ZipFile) entry.getValue();
            Map map5 = null;
            if (twoKeyMap1 != null) {
                map5 = twoKeyMap1.getInnerMap(sourceArchive1);
            }

            Map map6 = null;
            if (twoKeyMap2 != null) {
                map6 = twoKeyMap2.getInnerMap(sourceArchive1);
            }

            Map map7 = null;
            Enumeration enumeration1;
            if (twoKeyMap3 != null) {
                map7 = twoKeyMap3.getInnerMap(sourceArchive1);
                enumeration1 = zipFile1.entries();
            } else {
                enumeration1 = zipFile1.entries();
            }

            Enumeration enumeration = enumeration1;

            while (enumeration.hasMoreElements()) {
                ZipEntry zipEntry1 = (ZipEntry) enumeration.nextElement();
                String name2 = zipEntry1.getName();
                if ((map7 == null || !map7.containsKey(name2))
                        && (this.excludedArchives == null || !this.excludedArchives.contains(sourceArchive1))
                        && (map5 == null || !map5.containsKey(name2))) {
                    String text;
                    String text2;
                    if (map6 != null) {
                        if (map6.containsKey(name2)) {
                            continue;
                        }

                        text = name2;
                        text2 = ".class";
                    } else {
                        text = name2;
                        text2 = ".class";
                    }

                    if (!text.endsWith(text2) && !this.isNestedArchiveEntry(zipFile1, zipEntry1, this.messageReporter)) {
                        String text3 = name2.toUpperCase();
                        if (!zipEntry1.isDirectory() && text3.equals("META-INF/MANIFEST.MF")) {
                            ArchiveManifest archiveManifest = sourceArchive1.getManifest();
                            if (archiveManifest != null) {
                                archiveManifest.collectEntryPointClasses(name, map1, map3, map4);
                            }
                        } else if (!zipEntry1.isDirectory()
                                && text3.startsWith("META-INF/services/".toUpperCase())
                                && name2.length() > ServiceProviderFile.SERVICES_PREFIX_LENGTH) {
                            try {
                                ServiceProviderFile serviceProviderFile = new ServiceProviderFile(zipFile1, zipEntry1);
                                serviceProviderFile.collectReferencedClasses(name, map1);
                            } catch (IOException iOException3) {
                                this.messageReporter.reportError("FILE ERROR:", "Error reading or writing service provider in '" + name + "' : " + iOException3);
                            }
                        } else if (!zipEntry1.isDirectory() && ZKMFileUtils.isXmlFileName(name2)) {
                            try {
                                ObservableHolder observableHolder = new ObservableHolder();
                                MutableInt mutableInt1 = new MutableInt(0);
                                MutableInt mutableInt2 = new MutableInt(0);
                                MutableInt mutableInt = new MutableInt(Integer.MAX_VALUE);
                                String text4 = XmlResourceProcessor.readZipEntryContent(zipFile1, zipEntry1, observableHolder, mutableInt1, mutableInt2, mutableInt);
                                XmlContentHandler xmlContentHandler = XmlConfigFileHandler.createAnalysisHandler(
                                        ZKMFileUtils.describeEntryWithOriginal(zipFile1, zipEntry1),
                                        text4,
                                        this.resourceFileIndex,
                                        this.classMemberLookup,
                                        this.classResolver,
                                        this.messageReporter
                                );
                                String text5 = (String) observableHolder.getValue();
                                XmlContentHandler xmlContentHandler1 = xmlContentHandler;
                                new XmlResourceReader(
                                        zipFile1, zipEntry1, mutableInt1, mutableInt2, mutableInt, text5, xmlContentHandler1, map1, map2, map3, twoKeyMap
                                );
                            } catch (ZKMException zkmException) {
                                this.messageReporter
                                        .reportError("FILE ERROR:", "Invalid XML file '" + name2 + "' in '" + name + "' : " + zkmException.getMessage());
                            } catch (IOException iOException2) {
                                this.messageReporter.reportError("FILE ERROR:", "Error reading or writing '" + name2 + "' in '" + name + "' : " + iOException2);
                            }
                        } else if (!zipEntry1.isDirectory() && ZKMFileUtils.isYamlFileName(name2)) {
                            String entryPath = ZKMFileUtils.getEntryPath(zipFile1, zipEntry1);

                            try {
                                InputStream inputStream2 = zipFile1.getInputStream(zipEntry1);
                                BufferedReader bufferedReader1 = ZKMFileUtils.createBomAwareReader(inputStream2);
                                new ResourceClassRefScanner(bufferedReader1, entryPath, map1);
                            } catch (IOException iOException1) {
                                this.messageReporter
                                        .reportError("FILE ERROR:", "Unexpected error analyzing YAML file '" + entryPath + "' (A) : " + iOException1.getMessage());
                            }
                        } else if (!zipEntry1.isDirectory() && ZKMFileUtils.isPropertiesFileName(name2)) {
                            String entryPath2 = ZKMFileUtils.getEntryPath(zipFile1, zipEntry1);

                            try {
                                InputStream inputStream1 = zipFile1.getInputStream(zipEntry1);
                                BufferedReader bufferedReader = ZKMFileUtils.createBomAwareReader(inputStream1);
                                new PropertiesClassRefScanner(bufferedReader, entryPath2, map1);
                            } catch (IOException iOException) {
                                this.messageReporter
                                        .reportError("FILE ERROR:", "Unexpected error analyzing PROPERTIES file '" + entryPath2 + "' (A) : " + iOException.getMessage());
                            }
                        } else if (!zipEntry1.isDirectory()) {}
                    }
                }
            }
        }
    }
}
