package com.zelix.klassmaster.util;

import com.zelix.klassmaster.exceptions.ZKMRuntimeException;

import java.util.*;

public class GenericTree {
    private Map nodeByValue = ZKMUtils.createHashMap();
    private ObjectTreeNode root;
    private ObjectTreeNode currentNode;

    public GenericTree(Object objectTreeNode) {
        this.root = new ObjectTreeNode(this, objectTreeNode);
        this.currentNode = this.root;
        this.nodeByValue.put(objectTreeNode, this.currentNode);
    }

    public static ObjectTreeNode getRootOf(GenericTree genericTree) {
        return genericTree.root;
    }

    public static void removeNodeFrom(GenericTree genericTree, ObjectTreeNode objectTreeNode) {
        genericTree.removeNode(objectTreeNode);
    }

    public void addChild(Object context) {
        this.currentNode = ObjectTreeNode.addChildTo(this.currentNode, context);
        this.nodeByValue.put(context, this.currentNode);
    }

    public Iterator nodeIterator() {
        return new ObjectTreeIterator(this, this);
    }

    public boolean isAtRoot() {
        return this.currentNode == this.root;
    }

    public void removeNode(ObjectTreeNode objectTreeNode) {
        if (objectTreeNode == null) {
            throw new IllegalArgumentException("Null node");
        }

        if (objectTreeNode == this.root) {
            throw new ZKMRuntimeException("Cannot remove root");
        }

        ObjectTreeNode objectTreeNode1 = objectTreeNode;

        while (objectTreeNode1 != null && objectTreeNode1 != this.root) {
            objectTreeNode1 = ObjectTreeNode.getParentOf(objectTreeNode1);
        }

        if (objectTreeNode1 != this.root) {
            throw new ZKMRuntimeException("Node not a member of Tree");
        }

        ObjectTreeNode.removeChildOf(ObjectTreeNode.getParentOf(objectTreeNode), objectTreeNode);
    }

    public void resetToRoot() {
        this.currentNode = this.root;
    }

    public void addSibling(Object context) {
        if (this.currentNode != this.root) {
            this.currentNode = ObjectTreeNode.addChildTo(ObjectTreeNode.getParentOf(this.currentNode), context);
            this.nodeByValue.put(context, this.currentNode);
        } else {
            throw new ZKMRuntimeException("Cannot add sibling to root");
        }
    }

    public void moveToParent() {
        ObjectTreeNode objectTreeNode = ObjectTreeNode.getParentOf(this.currentNode);
        if (objectTreeNode != null) {
            this.currentNode = objectTreeNode;
        } else {
            throw new ZKMRuntimeException("Root node has no parent");
        }
    }

    public boolean moveToValue(Object context) {
        ObjectTreeNode objectTreeNode = (ObjectTreeNode) this.nodeByValue.get(context);
        if (objectTreeNode != null) {
            this.currentNode = objectTreeNode;
            return true;
        }
        return false;
    }

    public Enumeration values() {
        ArrayList arrayList = new ArrayList();
        Iterator iterator = this.nodeIterator();

        while (iterator.hasNext()) {
            arrayList.add(((ObjectTreeNode) iterator.next()).getValue());
        }

        return Collections.enumeration(arrayList);
    }
}
