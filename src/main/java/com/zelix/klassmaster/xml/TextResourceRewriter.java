package com.zelix.klassmaster.xml;

import com.zelix.klassmaster.archive.ZKMFileUtils;
import com.zelix.klassmaster.archive.ZipEntryWriter;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.util.EnumerableMap;
import com.zelix.klassmaster.util.MutableInt;
import com.zelix.klassmaster.util.ObservableHolder;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.*;
import java.util.StringTokenizer;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

public class TextResourceRewriter {
    private static int predicateValue;
    private static long commentChar;

    static {
        try {
            staticInit();
        } catch (Exception exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    public TextResourceRewriter(ZipFile zipFile1, ZipEntry zipEntry1, Long long1, MutableInt mutableInt,
            MutableInt mutableInt1, MutableInt mutableInt2, String text, ZipOutputStream zipOutputStream1,
            ResourcePathTranslator resourcePathTranslator1, boolean flag,
            EnumerableMap enumerableMap) throws ZKMException, IOException {
        InputStream inputStream1 = null;

        try {
            inputStream1 = zipFile1.getInputStream(zipEntry1);
            String text2 = resourcePathTranslator1.translateResourcePath(zipEntry1.getName());
            ZipEntryWriter zipEntryWriter = new ZipEntryWriter(zipOutputStream1, text2, flag);
            OutputStream outputStream = zipEntryWriter.getOutputStream();
            int value = mutableInt.getValue();
            mutableInt1.getValue();
            int value2 = mutableInt2.getValue();
            zipEntry1.getName();
            ObservableHolder observableHolder = new ObservableHolder();
            EnumerableMap enumerableMap1 = enumerableMap;
            Integer integer = value2;
            this.rewriteClassNames(inputStream1, outputStream, text, value, integer, enumerableMap1, observableHolder);
            zipEntryWriter.writeEntry(long1);
        } finally {
            try {
                if (inputStream1 != null) {
                    inputStream1.close();
                }
            } catch (IOException iOException) {}
        }
    }

    public TextResourceRewriter(final File file, final MutableInt mutableInt, final MutableInt mutableInt2,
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
            final int value2 = mutableInt3.getValue();
            file.getAbsolutePath();
            this.rewriteClassNames(fileInputStream2, outputStream, s, value, value2, enumerableMap, observableHolder);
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

    public TextResourceRewriter(final File file, final MutableInt mutableInt, final MutableInt mutableInt2,
            final MutableInt mutableInt3, final String s, final File file2,
            final EnumerableMap enumerableMap) throws ZKMException, IOException {
        final File parentFile = file2.getParentFile();
        if (parentFile != null && !parentFile.exists()) {
            parentFile.mkdirs();
        }
        FileInputStream fileInputStream = null;
        FileOutputStream fileOutputStream = null;
        try {
            fileInputStream = new FileInputStream(file);
            fileOutputStream = new FileOutputStream(file2);
            final FileInputStream fileInputStream2 = fileInputStream;
            final FileOutputStream fileOutputStream2 = fileOutputStream;
            final int value = mutableInt.getValue();
            mutableInt2.getValue();
            final int value2 = mutableInt3.getValue();
            file.getAbsolutePath();
            this.rewriteClassNames(fileInputStream2, fileOutputStream2, s, value, value2, enumerableMap, new ObservableHolder());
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

    public static void setPredicateValue() {
        predicateValue = 42;
    }

    public static int getPredicateValue() {
        return predicateValue;
    }

    public static int alwaysZero() {
        return 0;
    }

    private static void staticInit() {
        setPredicateValue();
        commentChar = -8395585994711105501L;
    }

    public void rewriteClassNames(final InputStream in, final OutputStream outputStream, final String s, final int n,
            final int value, final EnumerableMap enumerableMap,
            final ObservableHolder observableHolder) throws ZKMException, IOException {
        String text = s;
        ZKMFileUtils.readBytes(in, n);
        BufferedReader bufferedReader = null;
        ByteArrayOutputStream out = null;
        PrintWriter printWriter = null;
        try {
            bufferedReader = new BufferedReader(new InputStreamReader(in, text));
            out = new ByteArrayOutputStream();
            if (text.equals("UTF-16") && value == 0) {
                text = "UTF-16LE";
            }
            printWriter = new PrintWriter(new BufferedWriter(new OutputStreamWriter(out, text)));
            String line;
            while ((line = bufferedReader.readLine()) != null) {
                final int index = line.indexOf((int) TextResourceRewriter.commentChar);
                String substring;
                String substring2;
                if (index > -1) {
                    substring = line.substring(0, index);
                    substring2 = line.substring(index);
                } else {
                    substring = line;
                    substring2 = null;
                }
                final StringTokenizer stringTokenizer = new StringTokenizer(substring, " []{},\t", true);
                while (stringTokenizer.hasMoreTokens()) {
                    final String nextToken = stringTokenizer.nextToken();
                    if (nextToken.length() > 1) {
                        final String dotsToSlashes = ZKMUtils.dotsToSlashes(nextToken);
                        final String anObject = (String) ZKMUtils.mapOrSelf(dotsToSlashes, enumerableMap);
                        if (!dotsToSlashes.equals(anObject)) {
                            printWriter.print(ZKMUtils.slashesToDots(anObject));
                        } else {
                            printWriter.print(nextToken);
                        }
                    } else {
                        printWriter.print(nextToken);
                    }
                }
                if (substring2 != null) {
                    printWriter.println(substring2);
                } else {
                    printWriter.println("");
                }
            }
            printWriter.close();
            printWriter = null;
            final byte[] byteArray = out.toByteArray();
            observableHolder.setValue(byteArray);
            outputStream.write(byteArray);
            outputStream.flush();
            try {
                bufferedReader.close();
            } catch (final IOException exception) {}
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
}
