package com.zelix.klassmaster.proguard;

public interface ProGuardMemberChangeApplier {
    void applyMemberChange(String text, ProGuardMappingTranslator proGuardMappingTranslator);
}
