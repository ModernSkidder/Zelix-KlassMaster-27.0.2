package com.zelix.klassmaster.archive;

import com.zelix.klassmaster.util.ZKMUtils;

import java.io.File;
import java.io.IOException;
import java.util.zip.ZipFile;

public class ArchiveZipFile extends ZipFile {
    public ArchiveZipFile(File file1) throws IOException {
        super(file1);
    }

    public ArchiveZipFile(String text) throws IOException {
        super(text);
    }

    @Override
    public void close() {
        try {
            super.close();
        } catch (Throwable throwable) {
            throw ZKMUtils.<RuntimeException>sneakyThrow(throwable);
        }
    }
}
