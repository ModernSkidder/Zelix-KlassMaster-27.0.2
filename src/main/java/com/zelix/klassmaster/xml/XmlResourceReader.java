package com.zelix.klassmaster.xml;

import com.zelix.klassmaster.archive.ZKMFileUtils;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.util.MutableInt;
import com.zelix.klassmaster.util.TwoKeyMap;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.*;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public class XmlResourceReader {
    static {
        try {
            staticInit();
        } catch (Exception exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    public XmlResourceReader(ZipFile zipFile1, ZipEntry zipEntry1, MutableInt mutableInt, MutableInt mutableInt1,
            MutableInt mutableInt2, String text, XmlContentHandler xmlContentHandler, Map map1, Map map2, Map map3,
            TwoKeyMap twoKeyMap) throws ZKMException, IOException {
        InputStream inputStream1 = null;

        try {
            inputStream1 = zipFile1.getInputStream(zipEntry1);
            int value = mutableInt.getValue();
            mutableInt1.getValue();
            mutableInt2.getValue();
            String text2 = ZKMFileUtils.describeEntryWithOriginal(zipFile1, zipEntry1);
            TwoKeyMap twoKeyMap1 = twoKeyMap;
            Map map4 = map3;
            Map map5 = map2;
            Map map6 = map1;
            new XmlResourceProcessor(inputStream1, xmlContentHandler, text, value, map6, map5, map4, twoKeyMap1, text2);
            xmlContentHandler.finishAnalysis(map3, twoKeyMap);
        } finally {
            try {
                if (inputStream1 != null) {
                    inputStream1.close();
                }
            } catch (IOException iOException) {}
        }
    }

    public XmlResourceReader(final String s, final String text, final MutableInt mutableInt,
            final MutableInt mutableInt2, final MutableInt mutableInt3, final String text2,
            final XmlContentHandler xmlContentHandler) throws ZKMException, IOException {
        final HashMap hashMap = ZKMUtils.createHashMap(13);
        final Map map = null;
        final Map map2 = null;
        final TwoKeyMap twoKeyMap = null;
        InputStream inputStream = null;
        try {
            final ByteArrayInputStream byteArrayInputStream;
            inputStream = (byteArrayInputStream = new ByteArrayInputStream(text.getBytes()));
            final int value = mutableInt.getValue();
            mutableInt2.getValue();
            mutableInt3.getValue();
            final XmlResourceProcessor xmlResourceProcessor = new XmlResourceProcessor(byteArrayInputStream, xmlContentHandler, text2, value, hashMap, map, map2, twoKeyMap, s);
            try {
                inputStream.close();
            } catch (final IOException exception) {}
        } finally {
            try {
                if (inputStream != null) {
                    inputStream.close();
                }
            } catch (final IOException exception2) {}
        }
    }

    public XmlResourceReader(final File file, final MutableInt mutableInt, final MutableInt mutableInt2,
            final MutableInt mutableInt3, final String s, final XmlContentHandler xmlContentHandler, final Map map,
            final Map map2, final Map map3, final TwoKeyMap twoKeyMap) throws ZKMException, IOException {
        InputStream inputStream = null;
        try {
            final FileInputStream fileInputStream;
            inputStream = (fileInputStream = new FileInputStream(file));
            final int value = mutableInt.getValue();
            mutableInt2.getValue();
            mutableInt3.getValue();
            final XmlResourceProcessor xmlResourceProcessor = new XmlResourceProcessor(fileInputStream, xmlContentHandler, s, value, map, map2, map3, twoKeyMap, file.getAbsolutePath());
            xmlContentHandler.finishAnalysis(map3, twoKeyMap);
            try {
                inputStream.close();
            } catch (final IOException exception) {}
        } finally {
            try {
                if (inputStream != null) {
                    inputStream.close();
                }
            } catch (final IOException exception2) {}
        }
    }

    private static void staticInit() {}
}
