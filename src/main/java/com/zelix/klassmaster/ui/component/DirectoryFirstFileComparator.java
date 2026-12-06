package com.zelix.klassmaster.ui.component;

import java.io.File;
import java.util.Comparator;

public class DirectoryFirstFileComparator implements Comparator {
    public static final DirectoryFirstFileComparator INSTANCE = new DirectoryFirstFileComparator();

    private DirectoryFirstFileComparator() {}

    public static DirectoryFirstFileComparator getInstance() {
        return INSTANCE;
    }

    public int compareFiles(File file1, File file2) {
        String text = file1.getName().toLowerCase();
        String text2 = file2.getName().toLowerCase();
        if (file1.isDirectory()) {
            return !file2.isDirectory() ? -1 : text.compareTo(text2);
        }
        return file2.isDirectory() ? 1 : text.compareTo(text2);
    }

    @Override
    public int compare(Object file, Object file2) {
        return this.compareFiles((File) file, (File) file2);
    }
}
