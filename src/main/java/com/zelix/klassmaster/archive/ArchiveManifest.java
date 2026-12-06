package com.zelix.klassmaster.archive;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.log.MessageReporter;
import com.zelix.klassmaster.util.EnumerableMap;
import com.zelix.klassmaster.util.MutableInt;
import com.zelix.klassmaster.util.ObservableHolder;
import com.zelix.klassmaster.util.ZKMUtils;
import com.zelix.klassmaster.xml.ResourcePathTranslator;

import java.io.*;
import java.util.*;
import java.util.Map.Entry;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

public class ArchiveManifest {
    public List entrySections = new ArrayList();
    public String archiveName;
    public boolean compressed;
    public ManifestHandler mainSection;

    public ArchiveManifest(ZipFile zipFile1, ZipEntry zipEntry1) throws ZKMException, IOException {
        InputStream inputStream1 = null;
        BufferedReader bufferedReader = null;
        this.archiveName = zipFile1.getName();
        if (zipEntry1.getMethod() == 8) {
            this.compressed = true;
        } else {
            this.compressed = false;
        }

        try {
            inputStream1 = zipFile1.getInputStream(zipEntry1);
            bufferedReader = ZKMFileUtils.createBomAwareReader(inputStream1, "UTF-8", (ObservableHolder) null);
            this.mainSection = new ManifestHandler(bufferedReader);
            boolean endOfStream = this.mainSection.isEndOfStream();

            while (!endOfStream) {
                ManifestEntrySection manifestEntrySection = new ManifestEntrySection(bufferedReader);
                if (!manifestEntrySection.hasNoHeaders()) {
                    this.entrySections.add(manifestEntrySection);
                }

                endOfStream = manifestEntrySection.isEndOfStream();
            }
        } finally {
            if (bufferedReader != null) {
                try {
                    bufferedReader.close();
                } catch (IOException iOException1) {}
            } else if (inputStream1 != null) {
                try {
                    inputStream1.close();
                } catch (IOException iOException) {}
            }
        }
    }

    public static boolean isVersionedEntryPath(String text, MutableInt mutableInt) {
        mutableInt.setValue(-1);
        if (text.startsWith("META-INF/versions/") && text.length() > "META-INF/versions/".length()) {
            String text2 = text.substring("META-INF/versions/".length());
            int index = text2.indexOf(47);
            if (index > 0) {
                String number = text2.substring(0, index);

                try {
                    int value = Integer.parseInt(number);
                    mutableInt.setValue(value);
                    return true;
                } catch (NumberFormatException numberFormatException) {
                    return false;
                }
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    public static boolean hasDuplicateValues(EnumerableMap enumerableMap) {
        boolean flag = false;
        HashSet hashSet = ZKMUtils.createHashSet(ZKMUtils.getPrimeCapacity(enumerableMap.size()));
        Iterator iterator = enumerableMap.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry entry = (Entry) iterator.next();
            if (!hashSet.add(entry.getValue())) {
                flag = true;
                break;
            }
        }

        return flag;
    }

    public boolean isCldc10() throws ZKMException {
        return this.mainSection.isCldc10();
    }

    public boolean isCompressed() {
        return this.compressed;
    }

    public void writeManifest(ZipOutputStream zipOutputStream1, Long long1, EnumerableMap enumerableMap,
            EnumerableMap enumerableMap1, ResourcePathTranslator resourcePathTranslator1, boolean flag,
            MessageReporter messageReporter1) throws IOException {
        ZipEntryWriter zipEntryWriter = new ZipEntryWriter(zipOutputStream1, "META-INF/MANIFEST.MF", flag);
        PrintWriter printWriter = new PrintWriter(new OutputStreamWriter(zipEntryWriter.getOutputStream(), "UTF-8"));
        boolean duplicateValues = hasDuplicateValues(enumerableMap);
        MessageReporter messageReporter2 = messageReporter1;
        boolean flag2 = duplicateValues;
        String text = this.archiveName;
        ResourcePathTranslator resourcePathTranslator2 = resourcePathTranslator1;
        EnumerableMap enumerableMap2 = enumerableMap1;
        EnumerableMap enumerableMap3 = enumerableMap;
        PrintWriter printWriter1 = printWriter;
        this.mainSection.writeSection(printWriter1, enumerableMap3, enumerableMap2, resourcePathTranslator2, text, flag2, messageReporter2);
        int index = 0;
        int index2 = 0;

        for (List list1 = this.entrySections; index2 < list1.size(); list1 = this.entrySections) {
            ManifestEntrySection manifestEntrySection = (ManifestEntrySection) this.entrySections.get(index);
            MessageReporter messageReporter3 = messageReporter1;
            boolean flag3 = duplicateValues;
            String text2 = this.archiveName;
            ResourcePathTranslator resourcePathTranslator3 = resourcePathTranslator1;
            EnumerableMap enumerableMap4 = enumerableMap1;
            EnumerableMap enumerableMap5 = enumerableMap;
            PrintWriter printWriter2 = printWriter;
            manifestEntrySection.writeSection(printWriter2, enumerableMap5, enumerableMap4, resourcePathTranslator3, text2, flag3, messageReporter3);
            index2 = ++index;
        }

        printWriter.flush();
        zipEntryWriter.writeEntry(long1);
    }

    public void collectEntryPointClasses(String text, Map map1, Map map2, Map map3) {
        this.mainSection.collectEntryPointClasses(text, map1, map2, map3);
        int index = 0;
        int index2 = 0;

        for (List list1 = this.entrySections; index2 < list1.size(); list1 = this.entrySections) {
            ((ManifestEntrySection) this.entrySections.get(index)).collectEntryPointClasses();
            index2 = ++index;
        }
    }

    public boolean hasMicroEditionConfiguration() {
        return this.mainSection.hasMicroEditionConfiguration();
    }

    public String getMainAttribute(String text) {
        return this.mainSection.getUnwrappedHeaderValue(text);
    }
}
