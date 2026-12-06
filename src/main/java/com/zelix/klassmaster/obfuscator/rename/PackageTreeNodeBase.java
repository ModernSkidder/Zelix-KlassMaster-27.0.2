package com.zelix.klassmaster.obfuscator.rename;

import java.util.*;

public abstract class PackageTreeNodeBase implements Comparable {
    public Set children = new LinkedHashSet();
    public boolean archiveOnly = true;

    public abstract boolean isRoot();

    public void collectPath(Object context) {}

    public void collectAllPaths(ArrayList arrayList) {
        this.collectPath(arrayList);
        Iterator iterator = this.children.iterator();

        while (iterator.hasNext()) {
            ((PackageTreeNode) iterator.next()).collectAllPaths(arrayList);
        }
    }

    public boolean isArchiveOnly() {
        return this.archiveOnly;
    }

    public void setArchiveOnly(boolean archiveOnly) {
        this.archiveOnly = archiveOnly;
    }

    public abstract String getPackagePath();

    public void indexAllNodes(Map map1) {
        this.indexInto(map1);
        Iterator iterator = this.children.iterator();

        while (iterator.hasNext()) {
            ((PackageTreeNode) iterator.next()).indexAllNodes(map1);
        }
    }

    public final int comparePathIgnoreCase(PackageTreeNodeBase packageTreeNodeBase1) {
        return this.getPackagePath().toLowerCase().compareTo(packageTreeNodeBase1.getPackagePath().toLowerCase());
    }

    @Override
    public int compareTo(Object packageTreeNodeBase) {
        return this.comparePathIgnoreCase((PackageTreeNodeBase) packageTreeNodeBase);
    }

    public abstract void indexInto(Object context);

    public final void addPackagePath(int value, String[] strings, Map map1) {
        int index = value;
        if (index < strings.length) {
            String text = strings[index];
            Iterator iterator = this.children.iterator();

            while (iterator.hasNext()) {
                PackageTreeNode packageTreeNode = (PackageTreeNode) iterator.next();
                if (text.equals(packageTreeNode.getSimpleName())) {
                    packageTreeNode.addPackagePath(++index, strings, map1);
                    return;
                }
            }

            String packagePath = this.getPackagePath();
            String text2 = (packagePath.length() > 0 ? packagePath + "/" : "") + text;
            boolean flag = false;
            if (map1 != null && map1.containsKey(text2)) {
                flag = (Boolean) map1.get(text2);
            }

            PackageTreeNode packageTreeNode1 = new PackageTreeNode(this, text, flag);
            this.children.add(packageTreeNode1);
            packageTreeNode1.addPackagePath(++index, strings, map1);
        }
    }
}
