package com.zelix.klassmaster.util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;

public class ObjectTreeNode {
    public final GenericTree tree;
    private ArrayList children;
    private Object value;
    private ObjectTreeNode parent;

    public ObjectTreeNode(GenericTree genericTree, Object context) {
        this(genericTree, context, null);
    }

    private ObjectTreeNode(GenericTree genericTree, Object context, ObjectTreeNode objectTreeNode1) {
        this.tree = genericTree;
        this.children = new ArrayList();
        this.value = context;
        this.parent = objectTreeNode1;
    }

    public static ObjectTreeNode accessParent(ObjectTreeNode objectTreeNode) {
        return objectTreeNode.parent;
    }

    public static boolean removeChildOf(ObjectTreeNode objectTreeNode, ObjectTreeNode objectTreeNode1) {
        return objectTreeNode.removeChild(objectTreeNode1);
    }

    public static ObjectTreeNode addChildTo(ObjectTreeNode objectTreeNode, Object context) {
        return objectTreeNode.addChild(context);
    }

    public static ObjectTreeNode getParentOf(ObjectTreeNode objectTreeNode) {
        return objectTreeNode.getParent();
    }

    public static ArrayList getChildrenOf(ObjectTreeNode objectTreeNode) {
        return objectTreeNode.children;
    }

    private ObjectTreeNode addChild(Object objectTreeNode) {
        ObjectTreeNode objectTreeNode1 = new ObjectTreeNode(this.tree, objectTreeNode, this);
        this.children.add(objectTreeNode1);
        return objectTreeNode1;
    }

    public Enumeration childNodes() {
        return Collections.enumeration(this.children);
    }

    public boolean removeChild(Object context) {
        return this.children.remove(context);
    }

    public ObjectTreeNode getParent() {
        return this.parent;
    }

    public Object getValue() {
        return this.value;
    }
}
