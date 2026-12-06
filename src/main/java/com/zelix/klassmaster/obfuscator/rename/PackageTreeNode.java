package com.zelix.klassmaster.obfuscator.rename;

import com.zelix.klassmaster.changelog.ChangeLogMapping;
import com.zelix.klassmaster.classfile.ProgramClass;
import com.zelix.klassmaster.config.HiddenOptionFlags;
import com.zelix.klassmaster.obfuscator.exclude.NameExclusionSet;
import com.zelix.klassmaster.util.ListMultimap;
import com.zelix.klassmaster.util.TwoKeyMap;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.IOException;
import java.util.*;

public class PackageTreeNode extends PackageTreeNodeBase {
    static {
        try {
            staticInit();
        } catch (Exception exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    public final PackageTreeNodeBase parent;
    public final String simpleName;
    public boolean requireLowerCaseStart;

    public PackageTreeNode(PackageTreeNodeBase packageTreeNodeBase, String text, boolean flag) {
        this.parent = packageTreeNodeBase;
        this.simpleName = text;
        if (!flag) {
            this.setArchiveOnly(false);
        }
    }

    private static void staticInit() {}

    public void collectRetainedPackageNames(Map map1, NameExclusionSet nameExclusionSet,
            ChangeLogMapping changeLogMapping1, String text) throws IOException {
        Iterator iterator = super.children.iterator();

        while (iterator.hasNext()) {
            String text2 = text;
            PackageTreeNode packageTreeNode1 = (PackageTreeNode) iterator.next();
            String packagePath = packageTreeNode1.getPackagePath();
            if (changeLogMapping1 != null && changeLogMapping1.hasPackageMapping(packagePath)) {
                String newPackageName = changeLogMapping1.getNewPackageName(packagePath);
                if (newPackageName != null) {
                    text2 = newPackageName;
                } else {
                    text2 = packagePath;
                }
            } else if (nameExclusionSet.isPackageExcluded(packagePath)) {
                text2 = packagePath;
            }

            map1.put(packagePath, text2);
            packageTreeNode1.collectRetainedPackageNames(map1, nameExclusionSet, changeLogMapping1, text2);
        }
    }

    @Override
    public boolean isRoot() {
        return false;
    }

    @Override
    public void indexInto(Object map) {
        String packagePath = this.getPackagePath();
        ((Map) map).put(packagePath, this);
    }

    public PackageTreeNode getTopLevelAncestor() {
        return this.parent.isRoot() ? this : ((PackageTreeNode) this.parent).getTopLevelAncestor();
    }

    public void setRequireLowerCaseStart() {
        this.requireLowerCaseStart = true;
    }

    public void assignNewNamesRecursively(NameExclusionSet nameExclusionSet, ChangeLogMapping changeLogMapping1,
            PackageNameGeneratorBase packageNameGeneratorBase, Map map1, ListMultimap listMultimap, TwoKeyMap twoKeyMap,
            ListMultimap listMultimap1, boolean flag) throws IOException {
        HashSet hashSet = ZKMUtils.createHashSet();
        List list1 = listMultimap1.getValues(this.parent.getPackagePath());
        if (list1 != null) {
            for (int i = 0; i < list1.size(); i++) {
                ProgramClass programClass1 = (ProgramClass) list1.get(i);
                if (nameExclusionSet.isClassExcluded(programClass1)) {
                    hashSet.add(programClass1.getSimpleName());
                }
            }
        }

        PackageTreeNode[] packageTreeNodes;
        label32:
        {
            this.assignNewName(nameExclusionSet, changeLogMapping1, packageNameGeneratorBase, map1, listMultimap, twoKeyMap, hashSet);
            packageTreeNodes = ((com.zelix.klassmaster.obfuscator.rename.PackageTreeNode[]) (super.children.toArray(new PackageTreeNode[super.children.size()])));
            List list2;
            if (!flag) {
                if (!HiddenOptionFlags.RANDOMIZE_OBFUSCATION) {
                    Arrays.sort(packageTreeNodes);
                    break label32;
                }

                list2 = Arrays.asList(packageTreeNodes);
            } else {
                list2 = Arrays.asList(packageTreeNodes);
            }

            ZKMUtils.shuffleList(list2, ZKMUtils.createRandom(16));
        }

        for (int i = 0; i < packageTreeNodes.length; i++) {
            packageTreeNodes[i]
                    .assignNewNamesRecursively(nameExclusionSet, changeLogMapping1, packageNameGeneratorBase, map1, listMultimap, twoKeyMap, listMultimap1, flag);
        }
    }

    @Override
    public void collectPath(Object arrayList) {
        String packagePath = this.getPackagePath();
        ((ArrayList) arrayList).add(packagePath);
    }

    public void assignNewName(NameExclusionSet nameExclusionSet, ChangeLogMapping changeLogMapping1,
            PackageNameGeneratorBase packageNameGeneratorBase, Map map1, ListMultimap listMultimap, TwoKeyMap twoKeyMap,
            Set set1) throws IOException {
        String packagePath = this.getPackagePath();
        boolean flag = this.isTopLevel() && this.requireLowerCaseStart;
        if (!map1.containsKey(packagePath)) {
            String packagePath2 = (String) map1.get(this.parent.getPackagePath());
            if (packagePath2 == null) {
                packagePath2 = this.parent.getPackagePath();
            }

            String text = packageNameGeneratorBase.generatePackageName(
                    packagePath2, this.isArchiveOnly(), flag, listMultimap, twoKeyMap, set1, changeLogMapping1, nameExclusionSet
            );
            String text2 = (packagePath2.length() > 0 ? packagePath2 + "/" : "") + text;
            map1.put(packagePath, text2);
            listMultimap.addValue(text2, packagePath);
        }
    }

    public boolean isTopLevel() {
        return this.parent.isRoot();
    }

    public String getSimpleName() {
        return this.simpleName;
    }

    @Override
    public String getPackagePath() {
        String text = this.parent == null ? null : this.parent.getPackagePath();
        String text2;
        if (text != null) {
            if (text.length() > 0) {
                return text + "/" + this.simpleName;
            }

            text2 = this.simpleName;
        } else {
            text2 = this.simpleName;
        }

        return text2;
    }
}
