package com.zelix.klassmaster.config;

import java.io.Reader;
import java.io.Serializable;

public class ChangeLogInputFile implements Serializable {
    public final String a;
    public transient Reader b;

    public ChangeLogInputFile(String text) {
        this.a = text;
    }

    public Reader getReader() {
        return this.b;
    }

    public void setReader(Reader reader1) {
        this.b = reader1;
    }

    public String getFileName() {
        return this.a;
    }
}
