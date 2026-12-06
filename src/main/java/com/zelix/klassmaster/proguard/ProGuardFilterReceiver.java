package com.zelix.klassmaster.proguard;

public interface ProGuardFilterReceiver {
    boolean addArchiveFilter(Object context);

    boolean addFileFilter(Object context);
}
