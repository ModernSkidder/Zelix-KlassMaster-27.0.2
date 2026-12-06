package com.zelix.klassmaster.ui.component;

import com.zelix.klassmaster.archive.ZKMFileUtils;

import java.io.File;

public class JadXmlFileFilter extends ZKMFileFilter {
    public static String description = "Folders, archives, 'jad' & 'xml' files";

    @Override
    public boolean accept(File file1) {
        String text = file1.getName().toLowerCase();
        if (file1.isDirectory()) {
            return true;
        } else if (ZKMFileUtils.isKnownArchiveName(file1.getName())) {
            return true;
        } else {
            return text.endsWith(".jad") ? true : ZKMFileUtils.isXmlFileName(text);
        }
    }

    @Override
    public String getDescription() {
        return description;
    }
}
