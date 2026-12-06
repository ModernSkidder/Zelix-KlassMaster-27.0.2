package com.zelix.klassmaster.archive;

public class OpenPathEntry {
    public final String path;
    public final ArchivePathFilter filter;
    public final String expectedInitialSha256;
    public final String expectedFinalSha256;

    public OpenPathEntry(String text, ArchivePathFilter archivePathFilter, String text2, String text3) {
        this.path = text;
        this.filter = archivePathFilter;
        this.expectedInitialSha256 = text2 != null ? text2.toLowerCase() : null;
        this.expectedFinalSha256 = text3 != null ? text3.toLowerCase() : null;
    }

    public String getExpectedInitialSha256() {
        return this.expectedInitialSha256;
    }

    public ArchivePathFilter getFilter() {
        return this.filter;
    }

    public String getPath() {
        return this.path;
    }

    public String getExpectedFinalSha256() {
        return this.expectedFinalSha256;
    }
}
