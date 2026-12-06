package com.zelix.klassmaster.archive;

import com.zelix.klassmaster.ui.component.DirectoryFilenameFilter;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class DirectoryFileLister {
    private static final String CREATE_DIR_ERROR_PREFIX = "Couldn't create directory '";
    public File rootDirectory;

    public DirectoryFileLister(File file1) {
        this.rootDirectory = file1;
    }

    public static void ensureDirectoryExists(String text) throws IOException {
        if (text != null) {
            File file1 = new File(text);
            if (!file1.exists() && !file1.mkdirs()) {
                throw new IOException(CREATE_DIR_ERROR_PREFIX + text + "'");
            }
        }
    }

    public List listSubdirectories() {
        ArrayList arrayList = new ArrayList();
        this.collectSubdirectories(this.rootDirectory, arrayList);
        return arrayList;
    }

    public void collectSubdirectories(File file1, List list1) {
        String[] strings = file1.list(new DirectoryFilenameFilter());
        int count = strings != null ? strings.length : 0;

        for (int i = 0; i < count; i++) {
            File file2 = new File(file1, strings[i]);
            list1.add(file2.getAbsolutePath());
            this.collectSubdirectories(file2, list1);
        }
    }
}
