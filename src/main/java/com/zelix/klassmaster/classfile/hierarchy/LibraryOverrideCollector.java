package com.zelix.klassmaster.classfile.hierarchy;

import com.zelix.klassmaster.classfile.ClassFileBase;
import com.zelix.klassmaster.classfile.MethodInfo;
import com.zelix.klassmaster.classfile.MethodSignature;
import com.zelix.klassmaster.classfile.ProgramClass;
import com.zelix.klassmaster.exceptions.ClassFileLoadException;
import com.zelix.klassmaster.exceptions.ClassLoadFailureException;
import com.zelix.klassmaster.exceptions.ZKMClassNotFoundException;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.util.*;

import java.io.IOException;
import java.util.*;

public class LibraryOverrideCollector {
    public HashSet libraryOverridingMethods = ZKMUtils.createHashSet();
    public TwoKeyMap overriddenMethodsByMethod = new TwoKeyMap();
    public TwoKeyMap overridingMethodsByMethod = new TwoKeyMap();
    public ClassRepository classRepository;
    public ClasspathClassLoader classpathLoader;

    public LibraryOverrideCollector(ClassRepository classRepository1, ClassHierarchy classHierarchy1,
            ClasspathClassLoader classpathClassLoader1) throws ZKMException, IOException {
        this.classRepository = classRepository1;
        this.classpathLoader = classpathClassLoader1;
        ListMultimap listMultimap = new ListMultimap();
        List list1 = classHierarchy1.getTopProgramNodes();

        for (int i = 0; i < list1.size(); i++) {
            ClassHierarchyNode classHierarchyNode = (ClassHierarchyNode) list1.get(i);
            HashSet hashSet = ZKMUtils.createHashSet();
            HashSet hashSet1 = ZKMUtils.createHashSet();
            TwoKeyMap twoKeyMap = new TwoKeyMap();
            this.collectOverrides(classHierarchyNode, hashSet1, twoKeyMap, hashSet, listMultimap, false);
        }

        Enumeration enumeration = this.overriddenMethodsByMethod.keys();

        while (enumeration.hasMoreElements()) {
            MethodInfo methodInfo1 = (MethodInfo) enumeration.nextElement();
            Map map1 = this.overriddenMethodsByMethod.getInnerMap(methodInfo1);
            Iterator iterator = map1.keySet().iterator();

            while (iterator.hasNext()) {
                MethodInfo methodInfo2 = (MethodInfo) iterator.next();
                this.overridingMethodsByMethod.putValue(methodInfo2, methodInfo1, methodInfo1);
            }
        }
    }

    public Set getOverriddenMethods(Object context) {
        Map map1 = this.overriddenMethodsByMethod.getInnerMap(context);
        return map1 != null ? ZKMUtils.createHashSetFrom(map1.keySet()) : ZKMUtils.createHashSet();
    }

    public MethodInfo[] getLibraryOverridingMethods() {
        MethodInfo[] methodInfos = new MethodInfo[this.libraryOverridingMethods.size()];
        return ((com.zelix.klassmaster.classfile.MethodInfo[]) (this.libraryOverridingMethods.toArray(methodInfos)));
    }

    public void collectLibrarySupertypeMethods(ClassFileBase classFileBase, HashSet hashSet, HashSet hashSet1,
            ListMultimap listMultimap) throws ZKMException, IOException {
        if (!classFileBase.getClassName().equals("java/lang/Object")) {
            String superclassName = classFileBase.getSuperclassName();
            ClassHierarchyNode classHierarchyNode = ClassHierarchyNode.findNode(superclassName);
            if ((classHierarchyNode == null || !classHierarchyNode.isProgramClass()) && !hashSet1.contains(superclassName)) {
                hashSet1.add(superclassName);
                String text = "looking for superclass of '" + classFileBase.getDottedClassName() + "' : '" + classFileBase.getLocationName() + "'";
                ClasspathClassFile classpathClassFile = this.loadLibraryClass(superclassName, text);
                this.addLibraryMethodSignatures(classpathClassFile, hashSet, listMultimap);
                this.collectLibrarySupertypeMethods(classpathClassFile, hashSet, hashSet1, listMultimap);
            }

            String[] strings = classFileBase.getInterfaceNames();

            for (int i = 0; i < strings.length; i++) {
                String text2 = strings[i];
                ClassHierarchyNode classHierarchyNode1 = ClassHierarchyNode.findNode(text2);
                if ((classHierarchyNode1 == null || !classHierarchyNode1.isProgramClass()) && !hashSet1.contains(text2)) {
                    hashSet1.add(text2);
                    String text3 = "looking for interfaces implemented by '"
                            + classFileBase.getDottedClassName()
                            + "' : '"
                            + classFileBase.getLocationName()
                            + "'";
                    ClasspathClassFile classpathClassFile1 = this.loadLibraryClass(text2, text3);
                    HashSet hashSet2;
                    if (classFileBase.isProgramClass()) {
                        hashSet2 = ZKMUtils.createHashSet();
                    } else {
                        hashSet2 = hashSet;
                    }

                    this.addLibraryMethodSignatures(classpathClassFile1, hashSet2, listMultimap);
                    this.collectLibrarySupertypeMethods(classpathClassFile1, hashSet2, hashSet1, listMultimap);
                    if (classFileBase.isProgramClass()) {
                        hashSet.addAll(hashSet2);
                        this.addInheritedLibraryImplementations((ProgramClass) classFileBase, hashSet2.iterator());
                    }
                }
            }
        }
    }

    public Enumeration enumerateOverridingMethods(Object context) {
        Map map1 = this.overridingMethodsByMethod.getInnerMap(context);
        return map1 != null ? Collections.enumeration(map1.keySet()) : new EmptyEnumeration();
    }

    public void addInheritedLibraryImplementations(ProgramClass programClass1, Iterator iterator) {
        while (iterator.hasNext()) {
            MethodSignature methodSignature1 = (MethodSignature) iterator.next();
            if (!this.classRepository.declaresMethod(methodSignature1, programClass1)) {
                for (ClassHierarchyNode classHierarchyNode = ClassHierarchyNode.findNode(programClass1.getClassName()).getSuperclassNode();
                     classHierarchyNode.isProgramClass();
                     classHierarchyNode = classHierarchyNode.getSuperclassNode()
                ) {
                    ProgramClass programClass2 = classHierarchyNode.getProgramClass();
                    if (this.classRepository.declaresMethod(methodSignature1, programClass2)) {
                        MethodInfo methodInfo1 = this.classRepository.findDeclaredMethod(programClass2, methodSignature1);
                        if (!methodInfo1.isAbstract()) {
                            this.libraryOverridingMethods.add(methodInfo1);
                        }
                        break;
                    }
                }
            }
        }
    }

    public void collectOverrides(ClassHierarchyNode classHierarchyNode, HashSet hashSet, TwoKeyMap twoKeyMap,
            HashSet hashSet1, ListMultimap listMultimap, boolean flag) throws ZKMException, IOException {
        ProgramClass programClass1 = classHierarchyNode.getProgramClass();
        this.collectLibrarySupertypeMethods(programClass1, hashSet, hashSet1, listMultimap);
        if (flag) {
            Enumeration enumeration = twoKeyMap.keys();

            while (enumeration.hasMoreElements()) {
                MethodSignature methodSignature1 = (MethodSignature) enumeration.nextElement();
                if (!this.classRepository.declaresMethod(methodSignature1, programClass1)) {
                    for (ClassHierarchyNode classHierarchyNode1 = classHierarchyNode.getSuperclassNode();
                         classHierarchyNode1.isProgramClass();
                         classHierarchyNode1 = classHierarchyNode1.getSuperclassNode()
                    ) {
                        ProgramClass programClass2 = classHierarchyNode1.getProgramClass();
                        if (this.classRepository.declaresMethod(methodSignature1, programClass2)) {
                            MethodInfo methodInfo1 = this.classRepository.findDeclaredMethod(programClass2, methodSignature1);
                            if (!methodInfo1.isAbstract()) {
                                Map map1 = twoKeyMap.getInnerMap(methodSignature1);
                                Iterator iterator = map1.keySet().iterator();

                                while (iterator.hasNext()) {
                                    MethodInfo methodInfo2 = (MethodInfo) iterator.next();
                                    this.overriddenMethodsByMethod.putValue(methodInfo1, methodInfo2, methodInfo2);
                                }
                            }
                            break;
                        }
                    }
                }
            }

            this.addInheritedLibraryImplementations(programClass1, hashSet.iterator());
        }

        MethodInfo[] methodInfos = programClass1.getMethodInfos();

        for (int i = 0; i < methodInfos.length; i++) {
            MethodInfo methodInfo3 = methodInfos[i];
            if (!methodInfo3.isStatic() && !methodInfo3.isStrictlyPrivate() && !methodInfo3.isConstructor()) {
                MethodSignature methodSignature2 = methodInfo3.getSignature();
                if (hashSet.contains(methodSignature2)) {
                    this.libraryOverridingMethods.add(methodInfo3);
                }

                if (twoKeyMap.containsKey(methodSignature2)) {
                    Map map2 = twoKeyMap.getInnerMap(methodSignature2);
                    Iterator iterator1 = map2.keySet().iterator();

                    while (iterator1.hasNext()) {
                        MethodInfo methodInfo4 = (MethodInfo) iterator1.next();
                        this.overriddenMethodsByMethod.putValue(methodInfo3, methodInfo4, methodInfo4);
                    }
                }

                twoKeyMap.putValue(methodSignature2, methodInfo3, methodInfo3);
            }
        }

        Enumeration enumeration1 = classHierarchyNode.enumerateSubclasses();
        if (enumeration1 != null) {
            while (enumeration1.hasMoreElements()) {
                ClassHierarchyNode classHierarchyNode2 = (ClassHierarchyNode) enumeration1.nextElement();
                this.collectOverrides(
                        classHierarchyNode2, ZKMUtils.copyHashSet(hashSet), ZKMUtils.copyTwoKeyMap(twoKeyMap), ZKMUtils.copyHashSet(hashSet1), listMultimap, false
                );
            }
        }

        Enumeration enumeration2 = classHierarchyNode.enumerateImplementors();
        if (enumeration2 != null) {
            while (enumeration2.hasMoreElements()) {
                ClassHierarchyNode classHierarchyNode3 = (ClassHierarchyNode) enumeration2.nextElement();
                String[] strings = new String[]{"(1) " + classHierarchyNode.getClassName() + " " + classHierarchyNode3.getClassName()};
                ZKMAssert.assertTrue(classHierarchyNode.isProgramClass(), strings);
                strings = new String[]{"(2) " + classHierarchyNode.getClassName() + " " + classHierarchyNode3.getClassName()};
                ZKMAssert.assertTrue(classHierarchyNode3.isProgramClass(), strings);
                boolean flag2 = classHierarchyNode.isInterface() && !classHierarchyNode3.isInterface();
                this.collectOverrides(
                        classHierarchyNode3, ZKMUtils.copyHashSet(hashSet), ZKMUtils.copyTwoKeyMap(twoKeyMap), ZKMUtils.copyHashSet(hashSet1), listMultimap, flag2
                );
            }
        }
    }

    public void addLibraryMethodSignatures(ClasspathClassFile classpathClassFile, HashSet hashSet,
            ListMultimap listMultimap) {
        List list1 = listMultimap.getValues(classpathClassFile);
        if (list1 == null) {
            list1 = listMultimap.createDefaultList();
            LibraryMethod[] libraryMethods = classpathClassFile.getMethods();

            for (int i = 0; i < libraryMethods.length; i++) {
                LibraryMethod libraryMethod = libraryMethods[i];
                if (!libraryMethod.isStatic() && !libraryMethod.isStrictlyPrivate() && !libraryMethod.isConstructor()) {
                    list1.add(libraryMethod.getSignature());
                }
            }

            listMultimap.putValues(classpathClassFile, list1);
        }

        hashSet.addAll(list1);
    }

    public ClasspathClassFile loadLibraryClass(String text, String text2) throws ZKMException, IOException {
        try {
            return this.classpathLoader.findClassFile(text, true, text2);
        } catch (ZKMClassNotFoundException zkmClassNotFoundException) {
            throw new ClassLoadFailureException(
                    "Class '" + ZKMUtils.slashesToDots(zkmClassNotFoundException.getClassName()) + "' not found while " + text2 + ". (2)"
            );
        } catch (ClassFileLoadException classFileLoadException) {
            throw new ClassLoadFailureException(classFileLoadException.getMessage());
        }
    }
}
