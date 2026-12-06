package com.zelix.klassmaster.proguard.config.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.proguard.ProGuardConfigTranslator;

import java.io.IOException;

public abstract class PartiallySupportedProGuardOption extends ProGuardConfigOptionBase {
    public PartiallySupportedProGuardOption(int value) {
        super(value);
    }

    @Override
    public final void translateOption(Object context) throws ZKMException, IOException {}

    @Override
    public final void translate(Object context, Object proGuardConfigTranslator) throws ZKMException, IOException {
        ((ProGuardConfigTranslator) proGuardConfigTranslator).logWarning("ProGuard '" + this.getOptionName() + "' command is not directly supported.");
    }
}
