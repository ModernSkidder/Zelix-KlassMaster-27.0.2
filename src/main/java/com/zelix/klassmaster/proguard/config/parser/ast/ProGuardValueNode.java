package com.zelix.klassmaster.proguard.config.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.proguard.ProGuardConfigTranslator;
import com.zelix.klassmaster.proguard.config.parser.ProGuardConfigNode;
import com.zelix.klassmaster.proguard.config.parser.ProGuardConfigSimpleNode;

import java.io.IOException;

public abstract class ProGuardValueNode extends ProGuardConfigSimpleNode {
    public String value;

    public ProGuardValueNode(int value2) {
        super(value2);
    }

    public final String getValue() {
        return this.value;
    }

    public final void setValue(String text) {
        this.value = text.trim();
    }

    @Override
    public void translate(Object proGuardConfigNode2, Object proGuardConfigTranslator2) throws ZKMException, IOException {
        ProGuardConfigNode proGuardConfigNode = (ProGuardConfigNode) proGuardConfigNode2;
        ProGuardConfigTranslator proGuardConfigTranslator = (ProGuardConfigTranslator) proGuardConfigTranslator2;
        super.translate(proGuardConfigNode, proGuardConfigTranslator);
    }
}
