package com.zelix.klassmaster.proguard.config.parser;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.proguard.ProGuardConfigTranslator;

import java.io.IOException;

public class ProGuardConfigSimpleNode implements ProGuardConfigNode {
    private static int initMarker;

    static {
        if (getMarkerSeed() == 0) {
            setInitMarker();
        }
    }

    public ProGuardConfigNode parent;
    public ProGuardConfigNode[] children;
    public int id;

    public ProGuardConfigSimpleNode(int id) {
        this.id = id;
    }

    public static int getMarkerSeed() {
        return 53;
    }

    public static void setInitMarker() {
        initMarker = 125;
    }

    public static int getInitMarker() {
        return initMarker;
    }

    @Override
    public void jjtAddChild(ProGuardConfigNode proGuardConfigNode, int index) {
        ProGuardConfigNode[] proGuardConfigNodes1;
        if (this.children == null) {
            this.children = new ProGuardConfigNode[index + 1];
            proGuardConfigNodes1 = this.children;
        } else if (index >= this.children.length) {
            ProGuardConfigNode[] proGuardConfigNodes = new ProGuardConfigNode[index + 1];
            System.arraycopy(this.children, 0, proGuardConfigNodes, 0, this.children.length);
            this.children = proGuardConfigNodes;
            proGuardConfigNodes1 = this.children;
        } else {
            proGuardConfigNodes1 = this.children;
        }

        proGuardConfigNodes1[index] = proGuardConfigNode;
    }

    @Override
    public void jjtOpen() {}

    @Override
    public void jjtSetParent(ProGuardConfigNode proGuardConfigNode) {
        this.parent = proGuardConfigNode;
    }

    @Override
    public ProGuardConfigNode jjtGetChild(int index) {
        return this.children[index];
    }

    @Override
    public int jjtGetNumChildren() {
        return this.children == null ? 0 : this.children.length;
    }

    @Override
    public void jjtClose() {}

    @Override
    public void translate(Object context, Object proGuardConfigTranslator2) throws ZKMException, IOException {
        ProGuardConfigTranslator proGuardConfigTranslator = (ProGuardConfigTranslator) proGuardConfigTranslator2;
        int count = this.jjtGetNumChildren();

        for (int i = 0; i < count; i++) {
            this.jjtGetChild(i).translate(this, proGuardConfigTranslator);
        }
    }

    @Override
    public ProGuardConfigNode jjtGetParent() {
        return this.parent;
    }
}
