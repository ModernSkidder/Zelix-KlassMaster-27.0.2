package com.zelix.klassmaster.changelog;

import com.zelix.klassmaster.exceptions.ClassLookupException;

public class TraceClassNotFoundException extends ClassLookupException {
    public String className;

    public TraceClassNotFoundException(String text, String text2) {
        super(text2);
        this.className = text.replace('/', '.');
    }

    public String getClassName() {
        return this.className;
    }
}
