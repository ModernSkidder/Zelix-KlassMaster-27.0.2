package com.zelix.klassmaster.ui.component;

import java.io.File;
import java.io.FileFilter;

public abstract class ZKMFileFilter implements FileFilter {
    private static boolean initFlag;

    static {
        if (!isInitialized()) {
            setInitFlag();
        }
    }

    public static boolean isInitialized() {
        return true;
    }

    public static boolean getInitFlag() {
        return initFlag;
    }

    public static void setInitFlag() {
        initFlag = true;
    }

    @Override
    public String toString() {
        return this.getDescription();
    }

    @Override
    public abstract boolean accept(File file1);

    public abstract String getDescription();
}
