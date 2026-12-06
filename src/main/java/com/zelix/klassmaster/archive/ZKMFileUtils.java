package com.zelix.klassmaster.archive;

import com.zelix.klassmaster.config.HiddenOptionFlags;
import com.zelix.klassmaster.exceptions.AssertionFailedException;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.util.MutableInt;
import com.zelix.klassmaster.util.ObservableHolder;
import com.zelix.klassmaster.util.StringKeyTransform;
import com.zelix.klassmaster.util.ZKMStringUtils;

import java.io.*;
import java.net.URLDecoder;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public class ZKMFileUtils {
    public static final String USER_DIR = System.getProperty("user.dir");
    public static final File USER_DIR_FILE = new File(USER_DIR);
    public static final String FILE_SEPARATOR = System.getProperty("file.separator");
    public static final char FILE_SEPARATOR_CHAR = FILE_SEPARATOR.charAt(0);
    public static final String PATH_SEPARATOR = System.getProperty("path.separator");
    public static final char PATH_SEPARATOR_CHAR = PATH_SEPARATOR.charAt(0);
    public static final String LINE_SEPARATOR = System.getProperty("line.separator", "\n");
    public static final String DEFAULT_ENCODING = System.getProperty("file.encoding", "UTF-8");
    public static final String OS_NAME = System.getProperty("os.name");
    public static boolean caseSensitiveFileSystem = true;
    public static List extraXmlFilePatterns;

    static {
        String text = "aAzZyY".toUpperCase();
        int index = 0;

        File file1;
        File file2;
        do {
            file1 = new File("aAzZyY" + index + ".txt");
            String text2 = text + index++ + ".txt";
            file2 = new File(text2);
        } while (file1.exists() || file2.exists());

        PrintWriter printWriter = null;

        label96:
        {
            label95:
            {
                try {
                    printWriter = new PrintWriter(new FileWriter(file1), true);
                    printWriter.println("aAzZyY");
                    printWriter.flush();
                    if (!file2.exists()) {
                        caseSensitiveFileSystem = true;
                    } else {
                        caseSensitiveFileSystem = false;
                    }
                    break label95;
                } catch (IOException iOException) {
                    if (!OS_NAME.startsWith("Windows") && !OS_NAME.startsWith("OS/2") && !OS_NAME.startsWith("Mac OS")) {
                        caseSensitiveFileSystem = true;
                    } else {
                        caseSensitiveFileSystem = false;
                    }
                } finally {
                    printWriter.close();
                }

                file1.delete();
                break label96;
            }

            file1.delete();
        }

        if (HiddenOptionFlags.EXTRA_XML_FILE_TYPES != null) {
            extraXmlFilePatterns = new ArrayList();
            StringTokenizer stringTokenizer = new StringTokenizer(HiddenOptionFlags.EXTRA_XML_FILE_TYPES, ";");

            while (stringTokenizer.hasMoreTokens()) {
                String text3 = stringTokenizer.nextToken();
                List list1;
                if (!caseSensitiveFileSystem) {
                    text3 = text3.toLowerCase();
                    list1 = extraXmlFilePatterns;
                } else {
                    list1 = extraXmlFilePatterns;
                }

                list1.add(text3);
            }
        }
    }

    private ZKMFileUtils() {}

    public static List listFilesInMatchingDirectories(String text, String text2, File file1,
            ObservableHolder observableHolder) throws ZKMException, IOException {
        int index = text.lastIndexOf(FILE_SEPARATOR);
        String text3;
        String text4;
        if (index > -1) {
            text3 = text.substring(0, index);
            text4 = text.substring(index + 1);
        } else {
            text3 = null;
            text4 = text;
        }

        File file2;
        if (text3 == null) {
            file2 = file1;
        } else if (isRelativePath(text3)) {
            file2 = new File(file1, text3);
        } else {
            file2 = new File(text3);
        }

        Vector vector = new Vector();
        if (!file2.exists()) {
            observableHolder.setValue("Directory '" + file2.getAbsolutePath() + "' does not exist.");
            return vector;
        }

        if (!file2.isDirectory()) {
            observableHolder.setValue("Path '" + file2.getAbsolutePath() + "' is not a directory.");
            return vector;
        }

        File[] files = file2.listFiles();
        if (files == null) {
            observableHolder.setValue("Unknown error reading '" + file2.getAbsolutePath() + "'.");
            return vector;
        }

        for (File file3 : files) {
            if (file3.isDirectory() && ZKMStringUtils.matchesWildcard(file3.getName(), text4)) {
                collectMatchingFiles(file3, text2, vector);
            }
        }

        return vector;
    }

    public static byte[] readBytes(InputStream inputStream1, int index) throws IOException {
        byte[] values = null;
        if (index > 0) {
            values = new byte[index];
            readFully(inputStream1, values);
        }

        return values;
    }

    public static File copyStreamToTempFile(BufferedInputStream bufferedInputStream, String text) throws IOException {
        File file1 = TempFileManager.createTempFile(text);
        BufferedOutputStream bufferedOutputStream = null;
        boolean flag = false;

        try {
            flag = true;
            bufferedOutputStream = new BufferedOutputStream(new FileOutputStream(file1));
            bufferedInputStream.available();
            byte[] array = new byte[2048];
            int bc = 0;
            int be = bufferedInputStream.read(array);

            while (true) {
                int value = be;
                if (be == -1) {
                    flag = false;
                    break;
                }

                bc += value;
                int bd = value;
                bufferedOutputStream.write(array, 0, bd);
                be = bufferedInputStream.read(array);
            }
        } finally {
            if (flag) {
                if (bufferedOutputStream != null) {
                    try {
                        bufferedOutputStream.close();
                    } catch (IOException iOException) {}
                }
            }
        }

        try {
            bufferedOutputStream.close();
        } catch (IOException iOException1) {}

        return file1;
    }

    public static boolean isRelativePath(String text) {
        String text2 = text;
        if (text2 != null && text2.trim().length() != 0) {
            text2 = text2.trim();
            return text2.charAt(0) == File.separatorChar ? false : text2.length() <= 1 || !Character.isLetter(text2.charAt(0)) || text2.charAt(1) != ':';
        }
        return false;
    }

    public static boolean isNestedArchiveEntry(ZipFile zipFile1, ZipEntry zipEntry1) throws IOException {
        return looksLikeArchiveName(zipEntry1.getName()) && entryHasZipSignature(zipFile1, zipEntry1);
    }

    public static String readFileAsString(File file1) throws IOException {
        return readFileAsString(file1, DEFAULT_ENCODING);
    }

    public static BufferedReader openReader(File file1, String text) throws ZKMException, IOException {
        return createBomAwareReader(new FileInputStream(file1), text, (ObservableHolder) null);
    }

    public static byte[] peekBytes(PushbackInputStream pushbackInputStream) {
        try {
            byte[] array = new byte[4];
            int value = readFully(pushbackInputStream, array);
            if (value == -1) {
                pushbackInputStream.unread(array, 0, 0);
            } else {
                int bc = value;
                pushbackInputStream.unread(array, 0, bc);
            }

            return array;
        } catch (IOException iOException) {
            return null;
        }
    }

    public static void copyFile(String text, String text2) throws IOException {
        copyFile(text, text2, (Integer) null, (Integer) null);
    }

    public static String computeRelativePath(String text, String text2) {
        if (text.equals(text2)) {
            return ".";
        }

        char value = '/';
        int index;
        if (((index = text.lastIndexOf(FILE_SEPARATOR)) > -1 || (index = text.lastIndexOf("\\")) > -1 || (index = text.lastIndexOf("/")) > -1) && index > -1) {
            value = text.charAt(index);
        }

        if (value == 0
                && ((index = text2.lastIndexOf(FILE_SEPARATOR)) > -1 || (index = text2.lastIndexOf("\\")) > -1 || (index = text2.lastIndexOf("/")) > -1)
                && index > -1) {
            value = text2.charAt(index);
        }

        if (text.trim().length() == 0) {
            return text2.charAt(0) == value ? text2.substring(1) : text2;
        }

        String text3 = String.valueOf(value);
        StringTokenizer stringTokenizer = new StringTokenizer(text, text3, true);
        StringTokenizer stringTokenizer1 = new StringTokenizer(text2, text3, true);
        int bc = stringTokenizer.countTokens();
        int bd = stringTokenizer1.countTokens();
        StringBuilder stringBuilder = new StringBuilder();

        for (int i = 0; i < bc && i < bd; i++) {
            String text4 = stringTokenizer.nextToken();
            String text5 = stringTokenizer1.nextToken();
            if (!text4.equals(text5)) {
                break;
            }

            stringBuilder.append(text4);
        }

        String text6 = stringBuilder.toString();
        if (text6.length() == 0) {
            StringTokenizer stringTokenizer3 = new StringTokenizer(text, text3);
            int bi = stringTokenizer3.countTokens();
            StringBuilder stringBuilder2 = new StringBuilder();

            for (int i = 0; i < bi; i++) {
                stringBuilder2.append("..");
                if (i < bi - 1) {
                    stringBuilder2.append(text3);
                }
            }

            if (!text2.startsWith(text3)) {
                stringBuilder2.append(text3);
            }

            stringBuilder2.append(text2);
            return stringBuilder2.toString();
        }
        StringTokenizer stringTokenizer2 = new StringTokenizer(text6, text3, true);
        int bh = stringTokenizer2.countTokens();
        String text7 = text2.substring(text6.length());
        StringBuilder stringBuilder1 = new StringBuilder();
        if (bc == bh) {
            stringBuilder1.append(".");
        } else {
            int bf = bc - bh;
            stringBuilder1.append("..");
            bf += -1;

            for (int i = 0; i < bf / 2; i++) {
                stringBuilder1.append(text3);
                stringBuilder1.append("..");
            }
        }
        if (text7.length() > 0) {
            if (stringBuilder1.length() == 1 && stringBuilder1.toString().equals(".")) {
                stringBuilder1.setLength(0);
                if (text7.charAt(0) == value) {
                    text7 = text7.substring(1);
                }
            } else if (stringBuilder1.charAt(stringBuilder1.length() - 1) == value) {
                if (text7.charAt(0) == value) {
                    stringBuilder1.setLength(stringBuilder1.length() - 1);
                }
            } else if (text7.charAt(0) != value) {
                stringBuilder1.append(text3);
            }

            stringBuilder1.append(text7);
        }
        return stringBuilder1.toString();
    }

    public static File extractEntryToTempFile(ZipFile zipFile1, ZipEntry zipEntry1) throws IOException {
        BufferedInputStream bufferedInputStream = null;
        boolean flag = false;

        File file1;
        try {
            flag = true;
            bufferedInputStream = new BufferedInputStream(zipFile1.getInputStream(zipEntry1));
            file1 = copyStreamToTempFile(bufferedInputStream, zipFile1.getName() + "!" + zipEntry1.getName());
            flag = false;
        } finally {
            if (flag) {
                if (bufferedInputStream != null) {
                    try {
                        bufferedInputStream.close();
                    } catch (IOException iOException) {}
                }
            }
        }

        try {
            bufferedInputStream.close();
        } catch (IOException iOException1) {}

        return file1;
    }

    public static boolean isXmlFileName(String text) {
        int index = text.lastIndexOf(46);
        if (index > -1) {
            String text2 = text.substring(index, text.length());
            if (text2.equalsIgnoreCase(".xml") || text2.equalsIgnoreCase(".tld") || text2.equalsIgnoreCase(".fxml") || text2.equalsIgnoreCase(".e4xmi")) {
                return true;
            }
        }

        if (extraXmlFilePatterns != null) {
            Iterator iterator = extraXmlFilePatterns.iterator();

            while (iterator.hasNext()) {
                String text3 = (String) iterator.next();
                if (text3.indexOf("*") > -1 && ZKMStringUtils.matchesWildcard(text, text3)) {
                    return true;
                }
            }
        }

        return false;
    }

    public static String detectBomEncoding(byte[] values) {
        return detectBomEncoding(values, new MutableInt(), new MutableInt(), new MutableInt());
    }

    public static BufferedReader openReaderDetectingCharset(File file1,
            ObservableHolder observableHolder) throws ZKMException, IOException {
        return createBomAwareReader(new FileInputStream(file1), (String) null, observableHolder);
    }

    public static String detectBomEncoding(byte[] values, MutableInt mutableInt, MutableInt mutableInt1,
            MutableInt mutableInt2) {
        if (values == null) {
            return null;
        } else if (values.length != 4) {
            throw new IllegalArgumentException("Byte Order Mark byte array length not4 : " + values.length);
        } else {
            int value = values[0] & 255;
            int bc = values[1] & 255;
            int bd = values[2] & 255;
            if (value == 239 && bc == 187 && bd == 191) {
                mutableInt.setValue(3);
                mutableInt1.setValue(3);
                return "UTF-8";
            } else if (value == 255 && bc == 254) {
                mutableInt1.setValue(2);
                mutableInt2.setValue(0);
                return "UTF-16";
            } else if (value == 254 && bc == 255) {
                mutableInt1.setValue(2);
                mutableInt2.setValue(1);
                return "UTF-16";
            } else {
                return null;
            }
        }
    }

    public static File writeStringToFile(String message, File file1,
            ObservableHolder observableHolder) throws ZKMException, IOException {
        PrintWriter printWriter = null;
        boolean flag = false;

        label52:
        {
            Object file;
            try {
                flag = true;
                printWriter = new PrintWriter(new BufferedWriter(new FileWriter(file1)));
                printWriter.println(message);
                printWriter.flush();
                flag = false;
                break label52;
            } catch (IOException iOException) {
                observableHolder.setValue(iOException.getMessage());
                file = null;
                flag = false;
            } finally {
                if (flag) {
                    if (printWriter != null) {
                        printWriter.close();
                    }
                }
            }

            if (printWriter != null) {
                printWriter.close();
            }

            return (File) file;
        }

        printWriter.close();
        return file1;
    }

    public static String resolveDotRelativePath(String text, File file1) {
        File file2 = file1;
        String text2 = text;
        if (text2 == null) {
            return null;
        }

        String absolutePath;
        if (file2 == null) {
            absolutePath = USER_DIR;
            file2 = USER_DIR_FILE;
        } else {
            absolutePath = file2.getAbsolutePath();
        }

        text2 = text2.trim();
        StringBuilder stringBuilder = new StringBuilder();
        if (text2.startsWith(".." + FILE_SEPARATOR_CHAR)) {
            File file3 = file2.getParentFile();
            if (file3 == null) {
                stringBuilder.append(absolutePath);
            } else {
                stringBuilder.append(file3.getAbsolutePath());
            }

            if (text2.length() > 2) {
                if (stringBuilder.charAt(stringBuilder.length() - 1) == FILE_SEPARATOR_CHAR && text2.charAt(2) == FILE_SEPARATOR_CHAR) {
                    stringBuilder.deleteCharAt(stringBuilder.length() - 1);
                }

                stringBuilder.append(text2.substring(2));
            }
        } else {
            if (!text2.startsWith("." + FILE_SEPARATOR_CHAR)) {
                return text2;
            }

            stringBuilder.append(absolutePath);
            if (text2.length() > 1) {
                if (stringBuilder.charAt(stringBuilder.length() - 1) == FILE_SEPARATOR_CHAR && text2.charAt(1) == FILE_SEPARATOR_CHAR) {
                    stringBuilder.deleteCharAt(stringBuilder.length() - 1);
                }

                stringBuilder.append(text2.substring(1));
            }
        }

        return stringBuilder.toString();
    }

    public static BufferedReader openReaderForPath(String text, String text2) throws ZKMException, IOException {
        return createBomAwareReader(new FileInputStream(text.trim()), text2, (ObservableHolder) null);
    }

    public static boolean isPropertiesFileName(String text) {
        if (!HiddenOptionFlags.PROCESS_PROPERTIES) {
            return false;
        }

        int index = text.lastIndexOf(46);
        return index > -1 && text.substring(index, text.length()).equalsIgnoreCase(".properties");
    }

    public static boolean fileHasZipSignature(File file1) throws IOException {
        FileInputStream fileInputStream = null;
        boolean flag = false;

        boolean flag2;
        try {
            flag = true;
            fileInputStream = new FileInputStream(file1);
            flag2 = streamHasZipSignature(fileInputStream);
            flag = false;
        } finally {
            if (flag) {
                try {
                    if (fileInputStream != null) {
                        fileInputStream.close();
                    }
                } catch (AssertionFailedException assertionFailedException) {
                    throw assertionFailedException;
                } catch (Exception exception) {}
            }
        }

        try {
            fileInputStream.close();
        } catch (AssertionFailedException assertionFailedException1) {
            throw assertionFailedException1;
        } catch (Exception exception1) {}

        return flag2;
    }

    public static boolean entryHasZipSignature(ZipFile zipFile1, ZipEntry zipEntry1) throws IOException {
        InputStream inputStream1 = null;

        try {
            inputStream1 = zipFile1.getInputStream(zipEntry1);
            return streamHasZipSignature(inputStream1);
        } finally {
            try {
                if (inputStream1 != null) {
                    inputStream1.close();
                }
            } catch (AssertionFailedException assertionFailedException) {
                throw assertionFailedException;
            } catch (Exception exception) {}
        }
    }

    public static File copyFileToTemp(File file1) throws IOException {
        BufferedInputStream bufferedInputStream = null;
        boolean flag = false;

        File file2;
        try {
            flag = true;
            bufferedInputStream = new BufferedInputStream(new FileInputStream(file1));
            file2 = copyStreamToTempFile(bufferedInputStream, file1.getAbsolutePath());
            flag = false;
        } finally {
            if (flag) {
                if (bufferedInputStream != null) {
                    try {
                        bufferedInputStream.close();
                    } catch (IOException iOException) {}
                }
            }
        }

        try {
            bufferedInputStream.close();
        } catch (IOException iOException1) {}

        return file2;
    }

    public static boolean isYamlFileName(String text) {
        if (!HiddenOptionFlags.PROCESS_YAML) {
            return false;
        }

        int index = text.lastIndexOf(46);
        if (index > -1) {
            String text2 = text.substring(index, text.length());
            if (text2.equalsIgnoreCase(".yaml") || text2.equalsIgnoreCase(".yml")) {
                return true;
            }
        }

        return false;
    }

    public static BufferedReader openReaderForPath(String text) throws ZKMException, IOException {
        return createBomAwareReader(new FileInputStream(text.trim()), (String) null, (ObservableHolder) null);
    }

    public static String readEntryAsString(ZipFile zipFile1, ZipEntry zipEntry1, String text) throws IOException {
        return readStreamAsString(zipFile1.getInputStream(zipEntry1), text, zipEntry1.getSize(), (StringKeyTransform) null);
    }

    public static boolean looksLikeArchiveName(String text) {
        int count = text.length();
        int index = text.lastIndexOf(46);
        if (index > 0 && (index == count - 4 || index == count - 5)) {
            String text2 = text.substring(index).toLowerCase();
            if (text2.equals(".zip") || text2.equals(".jmod") || text2.endsWith("ar")) {
                return true;
            }
        }

        return false;
    }

    public static String splitPath(String value, ObservableHolder observableHolder,
            ObservableHolder observableHolder1) throws ZKMException, IOException {
        int value2;
        if ((value2 = value.lastIndexOf(FILE_SEPARATOR)) <= -1 && (value2 = value.lastIndexOf("\\")) <= -1 && (value2 = value.lastIndexOf("/")) <= -1) {
            observableHolder.setValue("");
            observableHolder1.setValue(value);
            return "";
        }
        observableHolder.setValue(value.substring(0, value2));
        observableHolder1.setValue(value.substring(value2 + 1));
        return value.substring(value2, value2 + 1);
    }

    public static boolean canWriteAndReadFile(String text,
            ObservableHolder observableHolder) throws ZKMException, IOException {
        PrintWriter printWriter = null;
        boolean flag = false;

        label185:
        {
            try {
                flag = true;
                printWriter = new PrintWriter(new FileWriter(text));
                printWriter.println("xXyYzZ");
                flag = false;
                break label185;
            } catch (IOException iOException4) {
                if (observableHolder != null) {
                    observableHolder.setValue(iOException4.toString());
                    flag = false;
                } else {
                    flag = false;
                }
            } finally {
                if (flag) {
                    if (printWriter != null) {
                        printWriter.close();
                    }
                }
            }

            if (printWriter != null) {
                printWriter.close();
            }

            return false;
        }

        printWriter.close();
        BufferedReader bufferedReader = null;
        boolean flag2 = false;

        String text2;
        label186:
        {
            try {
                flag2 = true;
                bufferedReader = new BufferedReader(new FileReader(text));
                text2 = bufferedReader.readLine();
                flag2 = false;
                break label186;
            } catch (IOException iOException3) {
                if (observableHolder != null) {
                    observableHolder.setValue(iOException3.toString());
                    flag2 = false;
                } else {
                    flag2 = false;
                }
            } finally {
                if (flag2) {
                    if (bufferedReader != null) {
                        try {
                            bufferedReader.close();
                        } catch (IOException iOException) {}
                    }
                }
            }

            if (bufferedReader != null) {
                try {
                    bufferedReader.close();
                } catch (IOException iOException1) {}
            }

            return false;
        }

        try {
            bufferedReader.close();
        } catch (IOException iOException2) {}

        return text2 != null && "xXyYzZ".equals(text2);
    }

    public static int readFully(InputStream inputStream1, byte[] values) throws IOException {
        int index = 0;

        do {
            int bc = inputStream1.read(values, index, values.length - index);
            if (bc == -1) {
                if (index == 0) {
                    index = -1;
                }
                break;
            }

            index += bc;
        } while (index < values.length);

        return index;
    }

    public static String getParentPath(String text) {
        String text2 = text;
        String text3;
        String text4;
        if (text2.length() > 1) {
            char character = text2.charAt(text2.length() - 1);
            if (character != FILE_SEPARATOR.charAt(0) && character != "/".charAt(0) && character != "\\".charAt(0)) {
                text3 = text2;
                text4 = FILE_SEPARATOR;
            } else {
                text2 = text2.substring(0, text2.length() - 1);
                text3 = text2;
                text4 = FILE_SEPARATOR;
            }
        } else {
            text3 = text2;
            text4 = FILE_SEPARATOR;
        }

        int value;
        if ((value = text3.lastIndexOf(text4)) <= -1 && (value = text2.lastIndexOf("/")) <= -1 && (value = text2.lastIndexOf("\\")) <= -1) {
            return text2.length() > 0 ? "" : null;
        } else if (value == 0) {
            return text2.length() == 1 ? null : text2.substring(0, value + 1);
        } else {
            return text2.substring(0, value);
        }
    }

    public static BufferedReader createBomAwareReader(InputStream inputStream1, String text,
            ObservableHolder observableHolder) throws ZKMException, IOException {
        PushbackInputStream pushbackInputStream = new PushbackInputStream(inputStream1, 4);
        String value = null;
        if (text != null && text.trim().length() > 0) {
            value = text.trim();
        }

        boolean flag = false;
        if (value == null || value.length() == 0 || value.equals("UTF-8")) {
            String text2 = detectBomEncoding(peekBytes(pushbackInputStream));
            flag = text2 != null && text2.equals("UTF-8");
            if (text2 != null && text2.length() > 0 && (value == null || value.length() == 0)) {
                value = text2;
            }
        }

        BufferedReader bufferedReader;
        if (value != null && value.length() != 0) {
            if (flag) {
                readBytes(pushbackInputStream, 3);
            }

            bufferedReader = new BufferedReader(new InputStreamReader(pushbackInputStream, value));
        } else {
            bufferedReader = new BufferedReader(new InputStreamReader(pushbackInputStream));
        }

        if (observableHolder != null) {
            observableHolder.setValue(value);
        }

        return bufferedReader;
    }

    public static BufferedReader openReader(File file1) throws ZKMException, IOException {
        return createBomAwareReader(new FileInputStream(file1), (String) null, (ObservableHolder) null);
    }

    public static String describeEntryWithOriginal(ZipFile zipFile1, ZipEntry zipEntry1) {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(zipFile1.getName());
        File file1 = new File(zipFile1.getName());
        if (TempFileManager.isZkmTempFile(file1)) {
            String originalName = TempFileManager.getOriginalName(file1.getAbsolutePath());
            if (originalName != null) {
                stringBuilder.append('(');
                stringBuilder.append(originalName);
                stringBuilder.append(')');
            }
        }

        stringBuilder.append("!");
        stringBuilder.append(zipEntry1.getName());
        return stringBuilder.toString();
    }

    public static String getEntryPath(ZipFile zipFile1, ZipEntry zipEntry1) {
        return zipFile1.getName() + "!" + zipEntry1.getName();
    }

    public static boolean isKnownArchiveName(String text) {
        int count = text.length();
        if (count > 4) {
            String text2 = text.substring(count - 4);
            if (text2.equalsIgnoreCase(".zip")
                    || text2.equalsIgnoreCase(".jar")
                    || text2.equalsIgnoreCase(".ear")
                    || text2.equalsIgnoreCase(".war")
                    || text2.equalsIgnoreCase(".rar")
                    || text2.equalsIgnoreCase(".sar")
                    || text2.equalsIgnoreCase(".par")
                    || text2.equalsIgnoreCase(".aar")) {
                return true;
            }

            if (count > 5 && text.substring(count - 5).equalsIgnoreCase(".jmod")) {
                return true;
            }
        }

        return false;
    }

    public static boolean isArchiveFile(File file1) throws IOException {
        String name = file1.getName();
        return isKnownArchiveName(name) || looksLikeArchiveName(name) && fileHasZipSignature(file1);
    }

    public static String readFileTransformed(File file1, String text,
            StringKeyTransform stringKeyTransform) throws IOException {
        FileInputStream fileInputStream = new FileInputStream(file1);
        return readStreamAsString(fileInputStream, text, fileInputStream.available() + 10, stringKeyTransform);
    }

    public static File writeStringToTempFile(String text,
            ObservableHolder observableHolder) throws ZKMException, IOException {
        try {
            return writeStringToFile(text, TempFileManager.createTempFile(), observableHolder);
        } catch (IOException iOException) {
            observableHolder.setValue(iOException.getMessage());
            return null;
        }
    }

    public static void collectMatchingFiles(File file1, String text, List list1) {
        for (File file2 : file1.listFiles()) {
            if (file2.isDirectory()) {
                collectMatchingFiles(file2, text, list1);
            } else {
                String name = file2.getName();
                if (!caseSensitiveFileSystem) {
                    name = name.toUpperCase();
                }

                if (ZKMStringUtils.matchesWildcard(name, text)) {
                    list1.add(file2.getAbsolutePath());
                }
            }
        }
    }

    public static String normalizeSeparators(String text) {
        String text2 = text;
        text2 = text2.trim();
        String text3;
        char character;
        if (text2.length() > 1) {
            if (Character.isLetter(text2.charAt(0))) {
                if (text2.charAt(1) == ':') {
                    if (File.separatorChar == '\\') {
                        return text2.replace('/', File.separatorChar);
                    }

                    return text2;
                }

                text3 = text2;
                character = '\\';
            } else {
                text3 = text2;
                character = '\\';
            }
        } else {
            text3 = text2;
            character = '\\';
        }

        text2 = text3.replace(character, File.separatorChar);
        return text2.replace('/', File.separatorChar);
    }

    public static String readFileAsString(File file1, String text) throws IOException {
        FileInputStream fileInputStream = new FileInputStream(file1);
        return readStreamAsString(fileInputStream, text, fileInputStream.available() + 10, (StringKeyTransform) null);
    }

    public static String urlDecode(String text) {
        String text2 = null;

        try {
            text2 = URLDecoder.decode(text, DEFAULT_ENCODING);
        } catch (UnsupportedEncodingException unsupportedEncodingException1) {
            try {
                text2 = URLDecoder.decode(text, "UTF-8");
            } catch (UnsupportedEncodingException unsupportedEncodingException) {}
        }

        return text2 != null ? text2 : text;
    }

    public static String readStreamAsString(InputStream inputStream1, String text, long index,
            StringKeyTransform stringKeyTransform) throws IOException {
        BufferedReader bufferedReader = null;
        StringWriter stringWriter;
        if (index > -1L && index < 2147483647L) {
            stringWriter = new StringWriter((int) index + 10);
        } else {
            stringWriter = new StringWriter();
        }

        boolean flag = false;

        try {
            flag = true;
            bufferedReader = new BufferedReader(new InputStreamReader(inputStream1, text));
            boolean flag2 = true;

            String text2;
            while ((text2 = bufferedReader.readLine()) != null) {
                if (stringKeyTransform != null) {
                    text2 = stringKeyTransform.transformLine(text2);
                }

                if (flag2) {
                    flag2 = false;
                    stringWriter.write(text2);
                } else {
                    stringWriter.append(LINE_SEPARATOR);
                    stringWriter.write(text2);
                }
            }

            flag = false;
        } finally {
            if (flag) {
                if (bufferedReader != null) {
                    try {
                        bufferedReader.close();
                    } catch (IOException iOException) {}
                } else {
                    try {
                        inputStream1.close();
                    } catch (Exception exception) {}
                }
            }
        }

        try {
            bufferedReader.close();
        } catch (IOException iOException1) {
            return stringWriter.toString();
        }

        return stringWriter.toString();
    }

    public static boolean containsWildcard(String text) {
        return text.indexOf("*") > -1;
    }

    public static boolean streamHasZipSignature(InputStream inputStream1) throws IOException {
        if (inputStream1.available() >= 4) {
            byte[] values = readBytes(inputStream1, 4);
            return (values[0] & 255) == 80 && (values[1] & 255) == 75 && (values[2] & 255) == 3 && (values[3] & 255) == 4;
        }
        return false;
    }

    public static String getLastPathComponent(String text) {
        if (text == null) {
            return null;
        }

        String text2 = text.trim();
        if (FILE_SEPARATOR_CHAR == '\\') {
            text2 = text2.replace('/', FILE_SEPARATOR_CHAR);
        } else if (FILE_SEPARATOR_CHAR == '/') {
            text2 = text2.replace('\\', FILE_SEPARATOR_CHAR);
        }

        while (text2.endsWith(FILE_SEPARATOR)) {
            text2 = text2.substring(0, text2.length() - FILE_SEPARATOR.length());
        }

        int index = text2.lastIndexOf(FILE_SEPARATOR_CHAR);
        if (index > -1) {
            return index == text2.length() - 1 ? text2.substring(0, text2.length() - 1) : text2.substring(index + 1);
        }
        return text2;
    }

    public static List expandFilePath(String text, File file1,
            ObservableHolder observableHolder) throws ZKMException, IOException {
        observableHolder.clearValue();
        Vector vector = new Vector();
        ObservableHolder observableHolder1;
        String value;
        if (text != null) {
            if (text.trim().length() != 0) {
                String text2 = text.trim();
                text2 = normalizeSeparators(text2);
                text2 = resolveDotRelativePath(text2, file1);
                if (containsWildcard(text2)) {
                    int index = text2.lastIndexOf(FILE_SEPARATOR);
                    File file2;
                    String text3;
                    if (index > 0) {
                        text3 = text2.substring(index + 1, text2.length());
                        String text4 = text2.substring(0, index);
                        if (containsWildcard(text4)) {
                            int index2 = text4.indexOf("*");
                            int bc = text4.lastIndexOf(FILE_SEPARATOR);
                            if (index2 < bc) {
                                observableHolder.setValue("Wildcard not in final directory qualifier : '" + text4 + "'");
                                return vector;
                            }

                            if (!caseSensitiveFileSystem) {
                                text3 = text3.toUpperCase();
                            }

                            return listFilesInMatchingDirectories(text4, text3, file1, observableHolder);
                        }

                        if (isRelativePath(text4)) {
                            file2 = new File(file1, text4);
                        } else {
                            file2 = new File(text4);
                        }
                    } else {
                        file2 = file1;
                        text3 = text2;
                    }

                    if (!caseSensitiveFileSystem) {
                        text3 = text3.toUpperCase();
                    }

                    if (file2.isDirectory() && file2.exists()) {
                        File[] files = file2.listFiles();
                        if (files != null) {
                            for (int i = 0; i < files.length; i++) {
                                String name = files[i].getName();
                                if (!caseSensitiveFileSystem) {
                                    name = name.toUpperCase();
                                }

                                if (ZKMStringUtils.matchesWildcard(name, text3)) {
                                    vector.add(files[i].getAbsolutePath());
                                }
                            }
                        } else {
                            observableHolder.setValue("' File error trying to access " + file2.getAbsolutePath() + "' : '" + text2 + "'");
                        }
                    } else {
                        observableHolder.setValue("'" + file2.getAbsolutePath() + "' is not a directory or does not exist : '" + text2 + "'");
                    }
                } else {
                    File file3 = new File(text2);
                    vector.add(file3.getAbsolutePath());
                }

                return vector;
            }

            observableHolder1 = observableHolder;
            value = "No file path specified";
        } else {
            observableHolder1 = observableHolder;
            value = "No file path specified";
        }

        observableHolder1.setValue(value);
        return vector;
    }

    public static List getExtraXmlFilePatterns() {
        return extraXmlFilePatterns;
    }

    public static String resolveAgainstBase(String text, String text2) {
        String text3 = text;
        if (text3 == null) {
            return null;
        }

        if (text2 == null) {
            throw new IllegalArgumentException("Must specify a base directory. Cannot translate '" + text3 + "'.");
        }

        text3 = text3.trim();
        StringBuilder stringBuilder = new StringBuilder();
        if (text3.startsWith("..")) {
            String text4 = text3;
            String text5 = text2;
            String text6 = text4;

            for (String text7 = ".."; text6.startsWith(text7); text7 = "..") {
                String parentPath = getParentPath(text5);
                if (parentPath == null) {
                    throw new IllegalArgumentException("Base directory '" + text2 + "' has inadequate parent. Cannot translate '" + text3 + "'.");
                }

                text5 = parentPath;
                if (text4.length() > 2) {
                    text4 = text4.substring(3);
                } else {
                    text4 = "";
                }

                text6 = text4;
            }

            stringBuilder.append(text5);
            if (stringBuilder.length() > 0 && stringBuilder.charAt(stringBuilder.length() - 1) != '/' && text4.length() > 0) {
                stringBuilder.append('/');
            }

            stringBuilder.append(text4);
        } else if (text3.startsWith(".")) {
            if (text2.length() > 0) {
                stringBuilder.append(text2);
                if (text3.length() > 1) {
                    if (stringBuilder.charAt(stringBuilder.length() - 1) == '/' && text3.charAt(1) == '/') {
                        stringBuilder.deleteCharAt(stringBuilder.length() - 1);
                    }

                    stringBuilder.append(text3.substring(1));
                }
            } else {
                String text8 = text3.substring(1);
                if (text8.length() > 0 && text8.charAt(0) == '/') {
                    text8 = text8.substring(1);
                    stringBuilder.append(text8);
                }
            }
        } else {
            if (text3.charAt(0) == '/') {
                return text3;
            }

            if (text2.length() > 0) {
                stringBuilder.append(text2);
                if (stringBuilder.charAt(stringBuilder.length() - 1) != '/') {
                    stringBuilder.append('/');
                }
            }

            stringBuilder.append(text3);
        }

        return stringBuilder.toString();
    }

    public static BufferedReader createBomAwareReader(InputStream inputStream1) throws ZKMException, IOException {
        return createBomAwareReader(inputStream1, (String) null, (ObservableHolder) null);
    }

    public static void copyFile(String text, String text2, Integer integer, Integer integer1) throws IOException {
        if (new File(text).getAbsolutePath().equals(new File(text2).getAbsolutePath())) {
            throw new IllegalArgumentException("Source and destination files are the same : '" + new File(text).getAbsolutePath() + "'");
        }

        BufferedOutputStream bufferedOutputStream = null;
        BufferedInputStream bufferedInputStream = null;
        boolean flag = false;

        try {
            flag = true;
            if (integer != null) {
                bufferedInputStream = new BufferedInputStream(new FileInputStream(text), integer);
            } else {
                bufferedInputStream = new BufferedInputStream(new FileInputStream(text));
            }

            int bf;
            if (integer1 != null) {
                bufferedOutputStream = new BufferedOutputStream(new FileOutputStream(text2), integer1);
                bf = bufferedInputStream.available();
            } else {
                bufferedOutputStream = new BufferedOutputStream(new FileOutputStream(text2));
                bf = bufferedInputStream.available();
            }

            int count = bf;
            byte[] array = new byte[count];
            int bc = 0;

            while (bc < count) {
                int be = count - bc;
                int bd;
                if ((bd = bufferedInputStream.read(array, bc, Math.min(8192, be))) == -1) {
                    break;
                }

                bc += bd;
            }

            bufferedOutputStream.write(array);
            flag = false;
        } finally {
            if (flag) {
                if (bufferedOutputStream != null) {
                    try {
                        bufferedOutputStream.close();
                    } catch (IOException iOException1) {}
                }

                if (bufferedInputStream != null) {
                    try {
                        bufferedInputStream.close();
                    } catch (IOException iOException) {}
                }
            }
        }

        try {
            bufferedOutputStream.close();
        } catch (IOException iOException3) {}

        try {
            bufferedInputStream.close();
        } catch (IOException iOException2) {}
    }
}
