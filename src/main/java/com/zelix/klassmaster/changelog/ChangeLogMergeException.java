package com.zelix.klassmaster.changelog;

import com.zelix.klassmaster.exceptions.ZKMException;

public class ChangeLogMergeException extends ZKMException {
    public ChangeLogMergeException(String text) {
        super(text);
    }
}
