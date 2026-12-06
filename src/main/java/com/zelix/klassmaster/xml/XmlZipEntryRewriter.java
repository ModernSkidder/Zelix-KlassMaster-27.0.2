package com.zelix.klassmaster.xml;

import com.zelix.klassmaster.archive.ZKMFileUtils;
import com.zelix.klassmaster.archive.ZipEntryWriter;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.util.MutableInt;

import java.io.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

public class XmlZipEntryRewriter {
    public XmlZipEntryRewriter(final File file, final MutableInt mutableInt, final MutableInt mutableInt2,
            final MutableInt mutableInt3, final String s, final File file2, final XmlContentHandler xmlContentHandler,
            final boolean b) throws ZKMException, IOException {
        final File parentFile = file2.getParentFile();
        if (parentFile != null && !parentFile.exists()) {
            parentFile.mkdirs();
        }
        InputStream inputStream = null;
        OutputStream outputStream = null;
        try {
            inputStream = new FileInputStream(file);
            outputStream = new FileOutputStream(file2);
            new XmlResourceProcessor(inputStream, outputStream, xmlContentHandler, s, mutableInt.getValue(), mutableInt2.getValue(), mutableInt3.getValue(), file.getAbsolutePath(), b);
            try {
                ((FileInputStream) inputStream).close();
            } catch (final IOException exception) {}
            try {
                ((FileOutputStream) outputStream).close();
            } catch (final IOException exception2) {}
        } finally {
            try {
                if (inputStream != null) {
                    ((FileInputStream) inputStream).close();
                }
            } catch (final IOException exception3) {}
            try {
                if (outputStream != null) {
                    ((FileOutputStream) outputStream).close();
                }
            } catch (final IOException exception4) {}
        }
    }

    public XmlZipEntryRewriter(ZipFile zipFile1, ZipEntry zipEntry1, Long long1, MutableInt mutableInt,
            MutableInt mutableInt1, MutableInt mutableInt2, String text, ZipOutputStream zipOutputStream1,
            ResourcePathTranslator resourcePathTranslator1, XmlContentHandler xmlContentHandler, boolean flag,
            boolean flag2) throws ZKMException, IOException {
        InputStream inputStream1 = null;

        try {
            inputStream1 = zipFile1.getInputStream(zipEntry1);
            String text2 = resourcePathTranslator1.translateResourcePath(zipEntry1.getName());
            ZipEntryWriter zipEntryWriter = new ZipEntryWriter(zipOutputStream1, text2, flag);
            new XmlResourceProcessor(
                    inputStream1,
                    zipEntryWriter.getOutputStream(),
                    xmlContentHandler,
                    text,
                    mutableInt.getValue(),
                    mutableInt1.getValue(),
                    mutableInt2.getValue(),
                    ZKMFileUtils.getEntryPath(zipFile1, zipEntry1),
                    flag2
            );
            zipEntryWriter.writeEntry(long1);
        } finally {
            try {
                if (inputStream1 != null) {
                    inputStream1.close();
                }
            } catch (IOException iOException) {}
        }
    }

    public XmlZipEntryRewriter(final File file, final MutableInt mutableInt, final MutableInt mutableInt2,
            final MutableInt mutableInt3, final String s, final ZipOutputStream zipOutputStream,
            final XmlContentHandler xmlContentHandler, final boolean b,
            final boolean flag) throws ZKMException, IOException {
        InputStream inputStream = null;
        try {
            inputStream = new FileInputStream(file);
            final ZipEntryWriter zipEntryWriter = new ZipEntryWriter(zipOutputStream, file.getName(), b);
            new XmlResourceProcessor(inputStream, zipEntryWriter.getOutputStream(), xmlContentHandler, s, mutableInt.getValue(), mutableInt2.getValue(), mutableInt3.getValue(), file.getName(), flag);
            zipEntryWriter.writeEntry();
            try {
                ((FileInputStream) inputStream).close();
            } catch (final IOException exception) {}
        } finally {
            try {
                if (inputStream != null) {
                    ((FileInputStream) inputStream).close();
                }
            } catch (final IOException exception2) {}
        }
    }
}
