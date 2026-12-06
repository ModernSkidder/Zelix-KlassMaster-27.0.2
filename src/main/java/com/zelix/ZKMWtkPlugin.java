package com.zelix;

import com.sun.kvem.environment.Obfuscator;
import com.zelix.klassmaster.engine.WtkPluginConstants;
import com.zelix.klassmaster.engine.ZKMApiBase;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.File;

public class ZKMWtkPlugin extends WtkPluginConstants implements Obfuscator {
    public File jadFile;

    public void run(File file1, String text, String text2, String text3, String text4, String text5, String text6) {
        try {
            ZKMApiBase.run(this.jadFile, text3, file1, text5, text4);
        } catch (Throwable throwable) {
            throw ZKMUtils.<RuntimeException>sneakyThrow(throwable);
        }
    }

    public void createScriptFile(File file1, File file2) {
        this.jadFile = file1;
        if (this.jadFile == null) {
            throw new IllegalArgumentException("ZKM: Null JAD file.");
        }

        if (!this.jadFile.exists()) {
            throw new IllegalArgumentException("ZKM: JAD file '" + this.jadFile.getAbsolutePath() + "' does not exist.");
        }
    }
}
