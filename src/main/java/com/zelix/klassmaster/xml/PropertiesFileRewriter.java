package com.zelix.klassmaster.xml;

import com.zelix.klassmaster.archive.ZKMFileUtils;
import com.zelix.klassmaster.archive.ZipEntryWriter;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.util.*;

import java.io.*;
import java.util.StringTokenizer;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

public class PropertiesFileRewriter {
    private static final String TOKEN_DELIMITERS;
    private static String markerString;

    static {
        if (getMarkerString() == null) {
            setMarkerString();
        }

        TOKEN_DELIMITERS = " \t=:\\!#";
    }

    public PropertiesFileRewriter(ZipFile zipFile1, ZipEntry zipEntry1, Long long1, MutableInt mutableInt,
            MutableInt mutableInt1, MutableInt mutableInt2, String text, ZipOutputStream zipOutputStream1,
            ResourcePathTranslator resourcePathTranslator1, boolean flag, EnumerableMap enumerableMap,
            ObservableHolder observableHolder) throws ZKMException, IOException {
        InputStream inputStream1 = null;

        try {
            inputStream1 = zipFile1.getInputStream(zipEntry1);
            String text2 = resourcePathTranslator1.translateResourcePath(zipEntry1.getName());
            ZipEntryWriter zipEntryWriter = new ZipEntryWriter(zipOutputStream1, text2, flag);
            OutputStream outputStream = zipEntryWriter.getOutputStream();
            int value = mutableInt.getValue();
            mutableInt1.getValue();
            mutableInt2.getValue();
            zipEntry1.getName();
            EnumerableMap enumerableMap1 = enumerableMap;
            rewriteClassNames(inputStream1, outputStream, text, value, enumerableMap1, observableHolder);
            zipEntryWriter.writeEntry(long1);
        } finally {
            try {
                if (inputStream1 != null) {
                    inputStream1.close();
                }
            } catch (IOException iOException) {}
        }
    }

    public PropertiesFileRewriter(final File file, final MutableInt mutableInt, final MutableInt mutableInt2,
            final MutableInt mutableInt3, final String s, final ZipOutputStream zipOutputStream, final boolean b,
            final EnumerableMap enumerableMap, final ObservableHolder observableHolder) throws ZKMException, IOException {
        FileInputStream fileInputStream = null;
        try {
            fileInputStream = new FileInputStream(file);
            final ZipEntryWriter zipEntryWriter = new ZipEntryWriter(zipOutputStream, file.getName(), b);
            final FileInputStream fileInputStream2 = fileInputStream;
            final OutputStream outputStream = zipEntryWriter.getOutputStream();
            final int value = mutableInt.getValue();
            mutableInt2.getValue();
            mutableInt3.getValue();
            file.getAbsolutePath();
            rewriteClassNames(fileInputStream2, outputStream, s, value, enumerableMap, observableHolder);
            zipEntryWriter.writeEntry();
            try {
                fileInputStream.close();
            } catch (final IOException exception) {}
        } finally {
            try {
                if (fileInputStream != null) {
                    fileInputStream.close();
                }
            } catch (final IOException exception2) {}
        }
    }

    public PropertiesFileRewriter(final File file, final MutableInt mutableInt, final MutableInt mutableInt2,
            final MutableInt mutableInt3, final String s, final File file2,
            final EnumerableMap enumerableMap) throws ZKMException, IOException {
        FileInputStream fileInputStream = null;
        FileOutputStream fileOutputStream = null;
        try {
            final File parentFile = file2.getParentFile();
            if (parentFile != null && !parentFile.exists()) {
                parentFile.mkdirs();
            }
            fileInputStream = new FileInputStream(file);
            fileOutputStream = new FileOutputStream(file2);
            final FileInputStream fileInputStream2 = fileInputStream;
            final FileOutputStream fileOutputStream2 = fileOutputStream;
            final int value = mutableInt.getValue();
            mutableInt2.getValue();
            mutableInt3.getValue();
            file.getAbsolutePath();
            rewriteClassNames(fileInputStream2, fileOutputStream2, s, value, enumerableMap, new ObservableHolder());
            try {
                fileInputStream.close();
            } catch (final IOException exception) {}
            try {
                fileOutputStream.close();
            } catch (final IOException exception2) {}
        } finally {
            try {
                if (fileInputStream != null) {
                    fileInputStream.close();
                }
            } catch (final IOException exception3) {}
            try {
                if (fileOutputStream != null) {
                    fileOutputStream.close();
                }
            } catch (final IOException exception4) {}
        }
    }

    public static void rewriteClassNames(final InputStream in, final OutputStream outputStream, final String s,
            final int n, final EnumerableMap enumerableMap,
            final ObservableHolder observableHolder) throws ZKMException, IOException {
        ZKMFileUtils.readBytes(in, n);
        BufferedReader bufferedReader = null;
        ByteArrayOutputStream out = null;
        PrintWriter printWriter = null;
        try {
            bufferedReader = new BufferedReader(new InputStreamReader(in, s));
            out = new ByteArrayOutputStream();
            printWriter = new PrintWriter(new BufferedWriter(new OutputStreamWriter(out, s)));
            String line;
            while ((line = bufferedReader.readLine()) != null) {
                final int skipWhitespace = ZKMStringUtils.skipWhitespace(line, 0);
                final StringBuilder sb = new StringBuilder(line.length());
                String substring;
                if (skipWhitespace > 0) {
                    sb.append(line.substring(0, skipWhitespace));
                    substring = line.substring(skipWhitespace);
                } else {
                    substring = line;
                }
                if (substring.isEmpty()) {
                    continue;
                }
                if (substring.charAt(0) == '#' || substring.charAt(0) == '!') {
                    sb.append(substring);
                } else {
                    boolean b = false;
                    final StringTokenizer stringTokenizer = new StringTokenizer(substring, PropertiesFileRewriter.TOKEN_DELIMITERS, true);
                    while (stringTokenizer.hasMoreTokens()) {
                        final String nextToken = stringTokenizer.nextToken();
                        if (nextToken.length() == 1) {
                            if (nextToken.equals(":") || nextToken.equals("=")) {
                                b = true;
                            }
                            sb.append(nextToken);
                        } else if (b) {
                            final String dotsToSlashes = ZKMUtils.dotsToSlashes(nextToken);
                            final String anObject = (String) ZKMUtils.mapOrSelf(dotsToSlashes, enumerableMap);
                            if (!dotsToSlashes.equals(anObject)) {
                                sb.append(ZKMUtils.slashesToDots(anObject));
                            } else {
                                sb.append(nextToken);
                            }
                        } else {
                            sb.append(nextToken);
                        }
                    }
                }
                printWriter.println(sb.toString());
            }
            final byte[] byteArray = out.toByteArray();
            observableHolder.setValue(byteArray);
            outputStream.write(byteArray);
            outputStream.flush();
            try {
                bufferedReader.close();
            } catch (final IOException exception) {}
            printWriter.close();
            try {
                out.close();
            } catch (final IOException exception2) {}
        } finally {
            if (bufferedReader != null) {
                try {
                    bufferedReader.close();
                } catch (final IOException exception3) {}
            }
            if (printWriter != null) {
                printWriter.close();
            }
            try {
                if (out != null) {
                    out.close();
                }
            } catch (final IOException exception4) {}
        }
    }

    public static String getMarkerString() {
        return markerString;
    }

    public static void setMarkerString() {
        markerString = "MBppWc";
    }
}
