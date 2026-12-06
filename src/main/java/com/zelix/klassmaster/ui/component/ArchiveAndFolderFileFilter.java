package com.zelix.klassmaster.ui.component;

import com.zelix.klassmaster.archive.ZKMFileUtils;

import java.io.File;

public class ArchiveAndFolderFileFilter extends ZKMFileFilter {
    public static String description = "Folders and Java archive files";

    @Override
    public String getDescription() {
        return description;
    }

    @Override
    public boolean accept(File file1) {
        return file1.isDirectory() ? true : ZKMFileUtils.isKnownArchiveName(file1.getName());
    }
}
