package com.zelix.klassmaster.obfuscator.parameters;

public interface EncryptionKeyChain {
    long getCurrentKey();

    boolean isKeyed();

    void appendToChain(Object context);

    long pushKey(long value);

    long getMixedKey();

    boolean isOrderedBefore(EncryptionKeyChain encryptionKeyChain);
}
