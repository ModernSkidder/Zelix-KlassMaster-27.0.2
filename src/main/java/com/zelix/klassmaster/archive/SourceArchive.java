package com.zelix.klassmaster.archive;

import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.File;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.Vector;
import java.util.zip.ZipException;

public class SourceArchive implements Comparable {
    public String moduleName;
    public ArchiveManifest manifest;
    public SourceArchive parentArchive;
    public Vector nestedArchives = new Vector();
    public String filePath;
    public String name;
    public long fileSize;
    public String expectedInitialSha256;
    public String expectedFinalSha256;
    private String qualifiedPath;

    public SourceArchive(String text, long value, String text2) {
        this(text, value, text2, null, null);
    }

    public SourceArchive(String text, long fileSize, String text2, String text3, String text4) {
        this.filePath = text;
        this.name = text2;
        this.fileSize = fileSize;
        this.qualifiedPath = text2;
        this.expectedInitialSha256 = text3;
        this.expectedFinalSha256 = text4;
    }

    public SourceArchive(String text, long fileSize, String text2, SourceArchive sourceArchive2) throws ZipException {
        this.filePath = text;
        this.name = text2;
        this.parentArchive = sourceArchive2;
        if (sourceArchive2 != null) {
            this.qualifiedPath = sourceArchive2.getQualifiedPath() + "!" + text2;
            sourceArchive2.addNestedArchive(this);
        } else {
            this.qualifiedPath = text2;
        }

        this.fileSize = fileSize;
    }

    public boolean isTopLevel() {
        return this.parentArchive == null;
    }

    public SourceArchive getRootArchive() {
        if (this.parentArchive != null && this.parentArchive.getParentArchive() != null) {
            return this.parentArchive.getRootArchive();
        }
        return this.parentArchive != null ? this.parentArchive : null;
    }

    public String getDisplayPath() {
        int value = this.qualifiedPath.indexOf("!");
        return value == -1 ? this.getFileName() : new File(this.qualifiedPath.substring(0, value)).getName() + this.qualifiedPath.substring(value);
    }

    public String getOriginalPath() {
        return this.isTopLevel() ? this.qualifiedPath : this.name;
    }

    public String getFileName() {
        return new File(this.name).getName();
    }

    public Enumeration getNestedArchives() {
        return this.nestedArchives.elements();
    }

    public String getQualifiedPath() {
        return this.qualifiedPath;
    }

    public void addNestedArchive(Object context) {
        this.nestedArchives.addElement(context);
    }

    public long getFileSize() {
        return this.fileSize;
    }

    public SourceArchive getParentArchive() {
        return this.parentArchive;
    }

    public String getNestedEntryPath(String text) {
        return this.qualifiedPath + "!" + text;
    }

    public boolean hasModuleName() {
        return this.moduleName != null;
    }

    public String getModuleName() {
        return this.moduleName;
    }

    public void setModuleName(String text) {
        this.moduleName = text;
    }

    public String getName() {
        return this.name;
    }

    public boolean hasMicroEditionConfiguration() {
        return this.manifest != null ? this.manifest.hasMicroEditionConfiguration() : false;
    }

    public boolean isCldc10() throws ZKMException {
        return this.manifest != null ? this.manifest.isCldc10() : false;
    }

    @Override
    public int compareTo(Object sourceArchive) {
        return this.compareByQualifiedPath((SourceArchive) sourceArchive);
    }

    public String getExpectedFinalSha256() {
        return this.expectedFinalSha256;
    }

    public ArchiveManifest getManifest() {
        return this.manifest;
    }

    public void setManifest(ArchiveManifest archiveManifest) {
        this.manifest = archiveManifest;
    }

    public SourceArchive findNestedArchive(Object context) {
        if (this.nestedArchives != null) {
            Iterator iterator = this.nestedArchives.iterator();

            while (iterator.hasNext()) {
                SourceArchive sourceArchive2 = (SourceArchive) iterator.next();
                if (sourceArchive2.getName().equals(context)) {
                    return sourceArchive2;
                }
            }
        }

        return null;
    }

    public int compareByQualifiedPath(SourceArchive sourceArchive2) {
        return this.getQualifiedPath().compareToIgnoreCase(sourceArchive2.getQualifiedPath());
    }

    public String getFilePath() {
        return this.filePath == null ? this.name : this.filePath;
    }
}
