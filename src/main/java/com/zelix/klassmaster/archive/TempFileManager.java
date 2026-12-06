package com.zelix.klassmaster.archive;

import com.zelix.klassmaster.util.ZKMUtils;

import java.io.File;
import java.io.IOException;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;

public class TempFileManager {
    public static String tempDirPath;
    public static File tempDir;
    private static Map tempFileOriginalNames;

    static {
        try {
            staticInit();
        } catch (Exception exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    private TempFileManager() {}

    public static void deleteStaleTempFiles() {
        try {
            long value = System.currentTimeMillis();
            String[] strings = tempDir.list(new PrefixSuffixFilenameFilter());
            if (strings != null) {
                for (int i = 0; i < strings.length; i++) {
                    File file1 = new File(tempDir, strings[i]);
                    long bc = file1.lastModified();
                    if (value - bc > 172800000L) {
                        file1.delete();
                    }
                }
            }
        } catch (Throwable throwable) {
            throwable.printStackTrace();
        }
    }

    public static File createTempFile() throws IOException {
        return createTempFile((String) null);
    }

    public static String getOriginalName(Object context) {
        return (String) tempFileOriginalNames.get(context);
    }

    public static String findTempFilePath(Object context) {
        Iterator iterator = tempFileOriginalNames.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry entry = (Entry) iterator.next();
            if (((String) entry.getValue()).equals(context)) {
                return (String) entry.getKey();
            }
        }

        return null;
    }

    public static boolean isZkmTempFilePath(String text) {
        return isZkmTempFile(new File(text));
    }

    public static String replaceTempPaths(String text) {
        if (tempFileOriginalNames.size() != 0 && text.indexOf(".tmp") != -1) {
            Iterator iterator = tempFileOriginalNames.entrySet().iterator();

            while (iterator.hasNext()) {
                Entry entry = (Entry) iterator.next();
                String text2 = (String) entry.getKey();
                String text3 = (String) entry.getValue();
                int index = text.indexOf(text2);
                if (index > -1) {
                    StringBuilder stringBuilder = new StringBuilder();
                    stringBuilder.append(text.substring(0, index));
                    stringBuilder.append(text3);
                    stringBuilder.append(text.substring(index + text2.length()));
                    return stringBuilder.toString();
                }
            }

            return text;
        }
        return text;
    }

    public static boolean isZkmTempFile(File file1) {
        String name = file1.getName();
        String parent = file1.getParent();
        return name.startsWith("ZKM") && name.endsWith(".tmp") && parent != null && new File(parent).equals(new File(tempDirPath));
    }

    public static File createTempFile(String text) throws IOException {
        File file1 = File.createTempFile("ZKM", ".tmp", tempDir);
        file1.deleteOnExit();
        if (text != null) {
            tempFileOriginalNames.put(file1.getAbsolutePath(), text);
        }

        return file1;
    }

    private static void staticInit() {
        tempDirPath = System.getProperty("java.io.tmpdir", System.getProperty("user.dir"));
        tempDir = new File(tempDirPath);
        tempFileOriginalNames = ZKMUtils.createHashMap();
    }
}
