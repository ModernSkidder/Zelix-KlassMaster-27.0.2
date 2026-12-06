package com.zelix.klassmaster.classfile.attribute;

import com.zelix.klassmaster.util.ObjectTreeNode;

public class SignatureClassTypeSegment {
    public ObjectTreeNode treeNode;
    private SignatureClassTypeSegment innerSegment;
    private String prefix;
    private String className;
    private boolean innerClassSuffix;

    public SignatureClassTypeSegment(String text, String text2, boolean innerClassSuffix) {
        this.prefix = text;
        this.className = text2;
        this.innerClassSuffix = innerClassSuffix;
    }

    public SignatureClassTypeSegment(String text) {
        this.prefix = text;
        this.className = null;
    }

    public SignatureClassTypeSegment getInnerSegment() {
        return this.innerSegment;
    }

    public void setInnerSegment(SignatureClassTypeSegment signatureClassTypeSegment1) {
        this.innerSegment = signatureClassTypeSegment1;
    }

    public String getPrefix() {
        return this.prefix;
    }

    public void setPrefix(String text) {
        this.prefix = text;
    }

    public void setTreeNode(ObjectTreeNode objectTreeNode) {
        this.treeNode = objectTreeNode;
    }

    public String getClassName() {
        return this.className;
    }

    public void setClassName(String text) {
        this.className = text;
    }

    public String getSignatureText() {
        return (this.prefix == null ? "" : this.prefix) + (this.className == null ? "" : this.className);
    }

    public void setInnerClassSuffix() {
        this.innerClassSuffix = false;
    }

    public boolean isInnerClassSuffix() {
        return this.innerClassSuffix;
    }

    public boolean startsInnerClassChain() {
        return this.innerSegment != null && !this.innerClassSuffix;
    }
}
