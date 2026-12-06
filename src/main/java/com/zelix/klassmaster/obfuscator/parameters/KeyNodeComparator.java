package com.zelix.klassmaster.obfuscator.parameters;

import java.util.Comparator;

public class KeyNodeComparator implements Comparator {
    public final ParameterKeyGenerator keyGenerator;

    public KeyNodeComparator(ParameterKeyGenerator parameterKeyGenerator) {
        this.keyGenerator = parameterKeyGenerator;
    }

    @Override
    public int compare(Object longKeyNode, Object longKeyNode2) {
        return this.compareNodes((LongKeyNode) longKeyNode, (LongKeyNode) longKeyNode2);
    }

    public int compareNodes(LongKeyNode longKeyNode, LongKeyNode longKeyNode1) {
        return longKeyNode.getIndex() - longKeyNode1.getIndex();
    }
}
