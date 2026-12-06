package com.zelix.klassmaster.archive;

public enum ArchiveSkipMode {
    TOP_LEVEL(""),
    SKIP("-"),
    UNSKIP("+");

    public static final ArchiveSkipMode[] VALUES = new ArchiveSkipMode[]{TOP_LEVEL, SKIP, UNSKIP};
    public final String prefix;

    ArchiveSkipMode(String text) {
        this.prefix = text;
    }

    public String getPrefix() {
        return this.prefix;
    }
}
