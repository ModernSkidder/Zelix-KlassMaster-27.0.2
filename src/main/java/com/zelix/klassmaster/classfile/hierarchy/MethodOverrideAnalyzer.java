package com.zelix.klassmaster.classfile.hierarchy;

import com.zelix.klassmaster.classfile.*;
import com.zelix.klassmaster.config.HiddenOptionFlags;
import com.zelix.klassmaster.exceptions.ClassFileLoadException;
import com.zelix.klassmaster.exceptions.MissingClassException;
import com.zelix.klassmaster.exceptions.ZKMClassNotFoundException;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.obfuscator.parameters.ChangedMethodDescriptor;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.util.*;

import java.io.IOException;
import java.util.*;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;

public class MethodOverrideAnalyzer {
    public static final NameReservationMark VIRTUAL_RESERVATION = new NameReservationMark(1);
    public static final NameReservationMark STATIC_RESERVATION = new NameReservationMark(2);
    public static final NameReservationMark PRIVATE_RESERVATION = new NameReservationMark(3);
    public final SetMultiMap interfaceImplementors = new SetMultiMap();
    public final ClassResolver classResolver;
    public final boolean useFullDescriptor;
    public final boolean changesDescriptors;
    public IndexedValueRelation methodsByRoot;
    public TwoKeyMap interfaceMethodGroups = new TwoKeyMap();
    public Map groupRenameTargets = ZKMUtils.createHashMap();
    public Set reservedSignatures = ZKMUtils.createHashSet();
    public SetMultiMap relatedInterfaceNodes = new SetMultiMap();
    public TwoKeyMap nameReservations;
    public TwoKeyMap visibleMethodOwners;
    public TwoKeyMap overriddenMethodOwners;
    public TwoKeyMap determiningInterfaceMethods;
    private Map rootMethodByMethod;

    public MethodOverrideAnalyzer(ClassRepository classRepository1, ClassHierarchy classHierarchy1,
            ClassResolver classResolver1, ScriptEnvironment scriptEnvironment1, int value, boolean useFullDescriptor,
            boolean flag, boolean changesDescriptors) throws ZKMException, IOException {
        this.classResolver = classResolver1;
        this.useFullDescriptor = useFullDescriptor;
        this.changesDescriptors = changesDescriptors;
        this.nameReservations = new TwoKeyMap(value, 20);
        this.visibleMethodOwners = new TwoKeyMap(value, 50);
        this.overriddenMethodOwners = new TwoKeyMap(value, 50);
        this.determiningInterfaceMethods = new TwoKeyMap(101, 37);
        this.analyze(classRepository1, classHierarchy1, scriptEnvironment1, flag);
    }

    public final String getGroupNewName(Object context) {
        return (String) ((ObservableHolder) this.groupRenameTargets.get(context)).getValue();
    }

    public final boolean tryReserveGroupRename(ClassHierarchyNode classHierarchyNode, MethodSignature methodSignature1,
            MethodSignature methodSignature2, boolean flag,
            ObservableHolder observableHolder) throws ZKMException, IOException {
        MemberSignatureBase memberSignatureBase;
        MemberSignatureBase memberSignatureBase1;
        if (this.useFullDescriptor) {
            memberSignatureBase = methodSignature1;
            memberSignatureBase1 = methodSignature2;
        } else {
            memberSignatureBase = methodSignature1.getNameTypeSignature();
            memberSignatureBase1 = methodSignature2.getNameTypeSignature();
        }

        HashSet hashSet = ZKMUtils.createHashSet();
        HashSet hashSet1 = ZKMUtils.createHashSet();
        this.collectGroupNodes(classHierarchyNode, memberSignatureBase1, hashSet, hashSet1);
        HashSet hashSet2 = ZKMUtils.createHashSet(ZKMUtils.getPrimeCapacity(hashSet.size() + hashSet1.size()));
        LinkedHashSet linkedHashSet = new LinkedHashSet();
        Iterator iterator = hashSet.iterator();

        while (iterator.hasNext()) {
            ClassHierarchyNode classHierarchyNode1 = (ClassHierarchyNode) iterator.next();
            int value = this.reserveName(classHierarchyNode1, memberSignatureBase, memberSignatureBase1, observableHolder);
            switch (value) {
                case -1:
                    this.rollbackReservations(hashSet2, linkedHashSet, memberSignatureBase);
                    return false;
                case 0:
                    hashSet2.add(classHierarchyNode1);
                case 1:
                case 2:
                default:
                    if (!this.reserveInImplementors(classHierarchyNode1, memberSignatureBase, memberSignatureBase1, hashSet2, linkedHashSet, observableHolder)) {
                        return false;
                    }
            }
        }

        iterator = hashSet1.iterator();

        while (iterator.hasNext()) {
            ClassHierarchyNode classHierarchyNode2 = (ClassHierarchyNode) iterator.next();
            int value2;
            if (flag) {
                value2 = this.reserveVirtualStrict(classHierarchyNode2, memberSignatureBase, memberSignatureBase1, observableHolder);
            } else {
                value2 = this.reserveVirtual(classHierarchyNode2, memberSignatureBase, memberSignatureBase1, linkedHashSet, observableHolder);
            }

            switch (value2) {
                case -1:
                    this.rollbackReservations(hashSet2, linkedHashSet, memberSignatureBase);
                    return false;
                case 0:
                    hashSet2.add(classHierarchyNode2);
                case 1:
                case 2:
            }
        }

        return true;
    }

    public final void setGroupChangedDescriptor(Object context, Object value) throws ZKMException, IOException {
        ((ObservableHolder) this.groupRenameTargets.get(context)).setValue(value);
    }

    public final ClassFileBase findTopOverriddenOwner(ClassFileBase classFileBase, MethodSignature methodSignature1) {
        String className = classFileBase.getClassName();
        HashSet hashSet = null;
        ClassFileBase classFileBase1 = (ClassFileBase) this.overriddenMethodOwners.getValue(className, methodSignature1);
        ClassFileBase classFileBase2 = null;

        while (classFileBase1 != null) {
            classFileBase2 = classFileBase1;
            classFileBase1 = (ClassFileBase) this.overriddenMethodOwners.getValue(classFileBase1.getClassName(), methodSignature1);
            if (classFileBase1 != null) {
                if (hashSet == null) {
                    hashSet = ZKMUtils.createHashSet(13);
                }

                if (!hashSet.add(classFileBase1)) {
                    StringBuffer stringBuffer = new StringBuffer();
                    Iterator iterator = hashSet.iterator();

                    while (iterator.hasNext()) {
                        ClassFileBase classFileBase3 = (ClassFileBase) iterator.next();
                        stringBuffer.append("'" + classFileBase3.getClassName() + "'");
                        if (iterator.hasNext()) {
                            stringBuffer.append(", ");
                        }
                    }

                    ZKMAssert.assertTrue(false, new String[]{"LOOP detected..." + methodSignature1 + HiddenOptionFlags.LINE_SEPARATOR + stringBuffer});
                }
            }
        }

        return classFileBase2;
    }

    public final ObservableHolder getInterfaceMethodGroup(Object context, Object context2) {
        return (ObservableHolder) this.interfaceMethodGroups.getValue(context, context2);
    }

    public Map getVisibleMethodOwners(Object context) {
        return this.visibleMethodOwners.getInnerMap(context);
    }

    public int reserveVirtual(ClassHierarchyNode classHierarchyNode, MemberSignatureBase memberSignatureBase,
            Object context, Set set1, ObservableHolder observableHolder) throws ZKMException, IOException {
        if (classHierarchyNode.hasNoClassFile()) {
            return 2;
        }

        NameReservationMark nameReservationMark = (NameReservationMark) this.nameReservations
                .putValue(classHierarchyNode, memberSignatureBase, VIRTUAL_RESERVATION);
        if (nameReservationMark == null) {
            return 0;
        }

        if (nameReservationMark == PRIVATE_RESERVATION || nameReservationMark == STATIC_RESERVATION) {
            PendingHierarchyLookup pendingHierarchyLookup = new PendingHierarchyLookup(classHierarchyNode, nameReservationMark, VIRTUAL_RESERVATION);
            set1.add(pendingHierarchyLookup);
            return 0;
        }

        if (nameReservationMark == VIRTUAL_RESERVATION) {
            return 1;
        }

        TwoKeyMap twoKeyMap;
        if (nameReservationMark.reservedSignature != null) {
            if (nameReservationMark.reservedSignature.equals(context)) {
                this.nameReservations.putValue(classHierarchyNode, memberSignatureBase, nameReservationMark);
                return 1;
            }

            twoKeyMap = this.nameReservations;
        } else {
            twoKeyMap = this.nameReservations;
        }

        twoKeyMap.putValue(classHierarchyNode, memberSignatureBase, nameReservationMark);
        observableHolder.setValue(nameReservationMark.reservedSignature);
        return -1;
    }

    public final boolean tryRenameGroup(ObservableHolder observableHolder, MethodSignature methodSignature1,
            MethodSignature methodSignature2, ObservableHolder observableHolder1) throws ZKMException, IOException {
        return this.tryRenameGroup(observableHolder, methodSignature1, methodSignature2, observableHolder1, (ChangedMethodDescriptor) null);
    }

    public boolean tryReserveVirtual(ClassHierarchyNode classHierarchyNode, MemberSignatureBase memberSignatureBase,
            MemberSignatureBase memberSignatureBase1, Set set1, Set set2,
            ObservableHolder observableHolder) throws ZKMException, IOException {
        switch (this.reserveVirtual(classHierarchyNode, memberSignatureBase, memberSignatureBase1, set2, observableHolder)) {
            case -1:
                this.rollbackReservations(set1, set2, memberSignatureBase);
                return false;
            case 0:
                set1.add(classHierarchyNode);
            case 1:
            case 2:
            default:
                return true;
        }
    }

    public boolean tryReservePrivate(ClassHierarchyNode classHierarchyNode, MethodSignature methodSignature1,
            ObservableHolder observableHolder) throws ZKMException, IOException {
        MemberSignatureBase memberSignatureBase;
        if (this.useFullDescriptor) {
            memberSignatureBase = methodSignature1;
        } else {
            memberSignatureBase = methodSignature1.getNameTypeSignature();
        }

        return this.reservePrivate(classHierarchyNode, memberSignatureBase, observableHolder) != -1;
    }

    public Map getOverriddenMethodOwners(Object context) {
        return this.overriddenMethodOwners.getInnerMap(context);
    }

    public final AbstractMethodInfo getRootMethod(AbstractMethodInfo abstractMethodInfo) {
        AbstractMethodInfo abstractMethodInfo1 = (AbstractMethodInfo) this.rootMethodByMethod.get(abstractMethodInfo);
        return abstractMethodInfo1 != null ? abstractMethodInfo1 : abstractMethodInfo;
    }

    public boolean reserveInSuperclasses(ClassHierarchyNode classHierarchyNode, MemberSignatureBase memberSignatureBase,
            MemberSignatureBase memberSignatureBase1, Set set1, Set set2, Set set3,
            AbstractMethodInfo abstractMethodInfo, ObservableHolder observableHolder) throws ZKMException, IOException {
        ClassHierarchyNode classHierarchyNode1 = classHierarchyNode.getSuperclassNode();
        if (classHierarchyNode1 != null) {
            int value;
            if (abstractMethodInfo.isStrictlyPrivate()) {
                value = this.reservePrivate(classHierarchyNode1, memberSignatureBase, observableHolder);
            } else if (abstractMethodInfo.isStatic()) {
                value = this.reserveStatic(classHierarchyNode1, memberSignatureBase, observableHolder);
            } else {
                value = this.reserveVirtual(classHierarchyNode1, memberSignatureBase, memberSignatureBase1, set2, observableHolder);
            }

            switch (value) {
                case -1:
                    this.rollbackReservations(set1, set2, memberSignatureBase);
                    return false;
                case 0:
                    set1.add(classHierarchyNode1);
                default:
                    classHierarchyNode1.collectAllInterfaces(set3);
                    if (!this.reserveInSuperclasses(
                            classHierarchyNode1, memberSignatureBase, memberSignatureBase1, set1, set2, set3, abstractMethodInfo, observableHolder
                    )) {
                        return false;
                    }
                    break;
                case 1:
                case 2:
                    return true;
            }
        }

        return true;
    }

    public int reserveName(ClassHierarchyNode classHierarchyNode, MemberSignatureBase memberSignatureBase,
            MemberSignatureBase memberSignatureBase1,
            ObservableHolder observableHolder) throws ZKMException, IOException {
        if (classHierarchyNode.hasNoClassFile()) {
            return 2;
        }

        NameReservationMark nameReservationMark = new NameReservationMark(memberSignatureBase1);
        NameReservationMark nameReservationMark1 = (NameReservationMark) this.nameReservations
                .putValue(classHierarchyNode, memberSignatureBase, nameReservationMark);
        if (nameReservationMark1 == null) {
            return 0;
        }

        TwoKeyMap twoKeyMap;
        if (nameReservationMark1.reservedSignature != null) {
            if (nameReservationMark1.reservedSignature.equals(memberSignatureBase1)) {
                return 1;
            }

            twoKeyMap = this.nameReservations;
        } else {
            twoKeyMap = this.nameReservations;
        }

        twoKeyMap.putValue(classHierarchyNode, memberSignatureBase, nameReservationMark1);
        observableHolder.setValue(nameReservationMark1.reservedSignature);
        return -1;
    }

    public Set getOverrideGroup(AbstractMethodInfo abstractMethodInfo) {
        if (!abstractMethodInfo.isStatic() && !abstractMethodInfo.isStrictlyPrivate()) {
            if (this.methodsByRoot == null) {
                this.buildMethodsByRoot();
            }

            AbstractMethodInfo abstractMethodInfo1 = this.findRootMethod(abstractMethodInfo);
            IndexedValueRelation indexedValueRelation;
            if (abstractMethodInfo1 == null) {
                abstractMethodInfo1 = abstractMethodInfo;
                indexedValueRelation = this.methodsByRoot;
            } else {
                indexedValueRelation = this.methodsByRoot;
            }

            Set set1 = indexedValueRelation.getValues(abstractMethodInfo1);
            HashSet hashSet = null;
            if (set1 != null) {
                hashSet = ZKMUtils.createHashSetFrom(set1);
                hashSet.add(abstractMethodInfo1);
            }

            return hashSet;
        }
        return null;
    }

    public final Set getInterfaceImplementors(Object context) {
        return this.interfaceImplementors.getValues(context);
    }

    public final Map putVisibleMethodOwners(String text, Map map1) {
        return this.visibleMethodOwners.putInnerMap(text, map1);
    }

    public Map getMethodSignatureByGroup() {
        HashMap hashMap = ZKMUtils.createHashMap();
        Iterator iterator = this.interfaceMethodGroups.entrySet().iterator();

        while (iterator.hasNext()) {
            Iterator iterator1 = ((Map) ((Entry) iterator.next()).getValue()).entrySet().iterator();

            while (iterator1.hasNext()) {
                Entry entry = (Entry) iterator1.next();
                MethodSignature methodSignature1 = (MethodSignature) entry.getKey();
                ObservableHolder observableHolder = (ObservableHolder) entry.getValue();
                hashMap.put(observableHolder, methodSignature1);
            }
        }

        return hashMap;
    }

    public boolean reserveInSubclasses(ClassHierarchyNode classHierarchyNode, MemberSignatureBase memberSignatureBase,
            MemberSignatureBase memberSignatureBase1, Set set1, Set set2, Set set3,
            AbstractMethodInfo abstractMethodInfo, ObservableHolder observableHolder) throws ZKMException, IOException {
        int value;
        if (abstractMethodInfo.isStrictlyPrivate() || abstractMethodInfo.isConstructor()) {
            value = this.reservePrivate(classHierarchyNode, memberSignatureBase, observableHolder);
        } else if (abstractMethodInfo.isStatic()) {
            value = this.reserveStatic(classHierarchyNode, memberSignatureBase, observableHolder);
        } else {
            value = this.reserveName(classHierarchyNode, memberSignatureBase, memberSignatureBase1, observableHolder);
        }

        switch (value) {
            case -1:
                this.rollbackReservations(set1, set2, memberSignatureBase);
                return false;
            case 0:
                set1.add(classHierarchyNode);
            case 1:
            case 2:
        }

        classHierarchyNode.collectAllInterfaces(set3);
        if (!abstractMethodInfo.isStrictlyPrivate() && !abstractMethodInfo.isStatic() && !abstractMethodInfo.isStaticInitializer()) {
            Enumeration enumeration = classHierarchyNode.enumerateSubclasses();
            if (enumeration != null) {
                while (enumeration.hasMoreElements()) {
                    ClassHierarchyNode classHierarchyNode1 = (ClassHierarchyNode) enumeration.nextElement();
                    if (!this.reserveInSubclasses(
                            classHierarchyNode1, memberSignatureBase, memberSignatureBase1, set1, set2, set3, abstractMethodInfo, observableHolder
                    )) {
                        return false;
                    }
                }
            }
        }

        return true;
    }

    public final AbstractMethodInfo findRootMethod(Object context) {
        return (AbstractMethodInfo) this.rootMethodByMethod.get(context);
    }

    public void collectGroupNodes(ClassHierarchyNode classHierarchyNode, MemberSignatureBase memberSignatureBase,
            Set set1, Set set2) {
        ObservableHolder observableHolder = this.getInterfaceMethodGroup(classHierarchyNode, new MethodSignature(memberSignatureBase));
        if (observableHolder != null) {
            List list1 = (List) observableHolder.getValue();

            for (int i = 0; i < list1.size(); i++) {
                ClassHierarchyNode classHierarchyNode1 = (ClassHierarchyNode) list1.get(i);
                set1.add(classHierarchyNode1);
            }
        } else {
            set1.add(classHierarchyNode);
        }

        Iterator iterator = set1.iterator();

        while (iterator.hasNext()) {
            ClassHierarchyNode classHierarchyNode2 = (ClassHierarchyNode) iterator.next();
            this.addRelatedInterfaceNodes(classHierarchyNode2, set2);
        }
    }

    public final void reserveSignature(MethodSignature methodSignature1) {
        MemberSignatureBase memberSignatureBase;
        Set set1;
        if (this.useFullDescriptor) {
            memberSignatureBase = methodSignature1;
            set1 = this.reservedSignatures;
        } else {
            memberSignatureBase = methodSignature1.getNameTypeSignature();
            set1 = this.reservedSignatures;
        }

        set1.add(memberSignatureBase);
    }

    public final void setGroupNewName(Object context, Object value) throws ZKMException, IOException {
        ((ObservableHolder) this.groupRenameTargets.get(context)).setValue(value);
    }

    public int reserveStatic(ClassHierarchyNode classHierarchyNode, MemberSignatureBase memberSignatureBase,
            ObservableHolder observableHolder) throws ZKMException, IOException {
        if (classHierarchyNode.hasNoClassFile()) {
            return 2;
        }
        NameReservationMark nameReservationMark = (NameReservationMark) this.nameReservations
                .putValue(classHierarchyNode, memberSignatureBase, STATIC_RESERVATION);
        if (nameReservationMark == null) {
            return 0;
        } else if (nameReservationMark == PRIVATE_RESERVATION) {
            this.nameReservations.putValue(classHierarchyNode, memberSignatureBase, nameReservationMark);
            return 1;
        } else if (nameReservationMark == STATIC_RESERVATION) {
            return 1;
        } else if (nameReservationMark == VIRTUAL_RESERVATION) {
            this.nameReservations.putValue(classHierarchyNode, memberSignatureBase, VIRTUAL_RESERVATION);
            return 1;
        } else {
            this.nameReservations.putValue(classHierarchyNode, memberSignatureBase, nameReservationMark);
            observableHolder.setValue(nameReservationMark.reservedSignature);
            return -1;
        }
    }

    public boolean hasRootMethod(Object context) {
        return this.rootMethodByMethod.containsKey(context);
    }

    public final void collectImplementors(ClassHierarchyNode classHierarchyNode, ClassHierarchyNode classHierarchyNode1,
            boolean flag, Set set1, TwoKeyMap twoKeyMap) {
        boolean flag2 = flag;
        if (flag2 && !classHierarchyNode1.isInterface()) {
            flag2 = false;
            ArrayList arrayList = new ArrayList(5);
            classHierarchyNode1.collectSuperclasses(arrayList);

            for (int i = 0; i < arrayList.size(); i++) {
                ClassHierarchyNode classHierarchyNode2 = (ClassHierarchyNode) arrayList.get(i);
                if (twoKeyMap.containsKeys(classHierarchyNode2, classHierarchyNode)) {
                    break;
                }

                twoKeyMap.putValue(classHierarchyNode2, classHierarchyNode, "d");
                set1.add(classHierarchyNode2);
            }
        }

        Enumeration enumeration = classHierarchyNode1.enumerateSubclasses();
        if (enumeration != null) {
            while (enumeration.hasMoreElements()) {
                ClassHierarchyNode classHierarchyNode3 = (ClassHierarchyNode) enumeration.nextElement();
                twoKeyMap.putValue(classHierarchyNode3, classHierarchyNode, "i");
                this.collectImplementors(classHierarchyNode, classHierarchyNode3, flag2, set1, twoKeyMap);
                set1.add(classHierarchyNode3);
            }
        }

        Enumeration enumeration1 = classHierarchyNode1.enumerateImplementors();
        if (enumeration1 != null) {
            while (enumeration1.hasMoreElements()) {
                ClassHierarchyNode classHierarchyNode4 = (ClassHierarchyNode) enumeration1.nextElement();
                twoKeyMap.putValue(classHierarchyNode4, classHierarchyNode, "i");
                this.collectImplementors(classHierarchyNode, classHierarchyNode4, flag2, set1, twoKeyMap);
                if (!classHierarchyNode4.isInterface()) {
                    set1.add(classHierarchyNode4);
                }
            }
        }
    }

    public final boolean isReserved(ClassHierarchyNode classHierarchyNode, MemberSignatureBase memberSignatureBase) {
        return this.nameReservations.containsKeys(classHierarchyNode, memberSignatureBase);
    }

    public void analyze(ClassMemberLookup classMemberLookup1, ClassHierarchy classHierarchy1,
            ScriptEnvironment scriptEnvironment1, boolean flag) throws ZKMException, IOException {
        List list1 = classHierarchy1.getTopLoadedNodes();
        int count = list1.size();
        if (!flag) {
            this.rootMethodByMethod = ZKMUtils.createHashMap();
        } else {
            Random random1 = ZKMUtils.createRandom(2049);
            ObservableHolder observableHolder = new ObservableHolder();

            for (int i = 0; i < count; i++) {
                ClassHierarchyNode classHierarchyNode = (ClassHierarchyNode) list1.get(i);
                ClassFileBase classFileBase = classHierarchyNode.getClassFile();
                String className = classFileBase.getClassName();
                String text = "looking for superclass of '" + classFileBase.getLocationName() + "'";
                this.getOrBuildVisibleMethodOwners(className, observableHolder, scriptEnvironment1, random1, text);
                classHierarchyNode.analyzeSubclassOverrides(this, this.classResolver, observableHolder, scriptEnvironment1, random1);
            }

            NestedMultiMap nestedMultiMap = new NestedMultiMap();
            TwoKeyMap twoKeyMap = new TwoKeyMap();
            TwoKeyMap twoKeyMap1 = new TwoKeyMap();

            for (int i = 0; i < count; i++) {
                ClassHierarchyNode classHierarchyNode4 = (ClassHierarchyNode) list1.get(i);
                ClassFileBase classFileBase1 = classHierarchyNode4.getClassFile();
                if (classFileBase1.isInterface()) {
                    String className2 = classFileBase1.getClassName();
                    Map map1 = this.getOverriddenMethodOwners(className2);
                    Iterator iterator = map1.entrySet().iterator();

                    while (iterator.hasNext()) {
                        Entry entry = (Entry) iterator.next();
                        MethodSignature methodSignature1 = (MethodSignature) entry.getKey();
                        ClassFileBase classFileBase2 = (ClassFileBase) entry.getValue();
                        ClassHierarchyNode classHierarchyNode1 = ClassHierarchyNode.findNode(classFileBase2.getClassName());
                        if (classHierarchyNode1 != null && !classHierarchyNode1.hasNoClassFile()) {
                            nestedMultiMap.addValue(methodSignature1, classHierarchyNode1, classHierarchyNode4);
                        } else {
                            twoKeyMap1.putValue(classHierarchyNode4, methodSignature1, classFileBase2);
                        }
                    }

                    HashSet hashSet = ZKMUtils.createHashSet();
                    this.interfaceImplementors.putValueSet(classHierarchyNode4, hashSet);
                    this.collectImplementors(classHierarchyNode4, classHierarchyNode4, true, hashSet, twoKeyMap);
                    twoKeyMap.putValue(classHierarchyNode4, classHierarchyNode4, "s");
                }
            }

            Enumeration enumeration = nestedMultiMap.keys();

            while (enumeration.hasMoreElements()) {
                MethodSignature methodSignature2 = (MethodSignature) enumeration.nextElement();
                ListMultimap listMultimap = nestedMultiMap.getMultimap(methodSignature2);
                ArrayList arrayList = new ArrayList();
                Enumeration enumeration1 = listMultimap.keys();

                while (enumeration1.hasMoreElements()) {
                    ClassHierarchyNode classHierarchyNode6 = (ClassHierarchyNode) enumeration1.nextElement();
                    EnumerableHashSet enumerableHashSet = new EnumerableHashSet();
                    this.collectConnectedNodes(enumerableHashSet, classHierarchyNode6, listMultimap);
                    arrayList.add(enumerableHashSet);
                }

                enumeration1 = listMultimap.keys();

                while (enumeration1.hasMoreElements()) {
                    ClassHierarchyNode classHierarchyNode7 = (ClassHierarchyNode) enumeration1.nextElement();
                    EnumerableHashSet enumerableHashSet1 = null;
                    Iterator iterator4 = arrayList.iterator();

                    while (iterator4.hasNext()) {
                        EnumerableHashSet enumerableHashSet3 = (EnumerableHashSet) iterator4.next();
                        if (enumerableHashSet3.contains(classHierarchyNode7)) {
                            if (enumerableHashSet1 == null) {
                                enumerableHashSet1 = enumerableHashSet3;
                            } else {
                                Enumeration enumeration2 = enumerableHashSet3.elements();

                                while (enumeration2.hasMoreElements()) {
                                    ClassHierarchyNode classHierarchyNode2 = (ClassHierarchyNode) enumeration2.nextElement();
                                    enumerableHashSet1.add(classHierarchyNode2);
                                }

                                iterator4.remove();
                            }
                        }
                    }
                }

                for (int i = 0; i < arrayList.size(); i++) {
                    EnumerableHashSet enumerableHashSet2 = (EnumerableHashSet) arrayList.get(i);
                    Vector vector = new Vector(enumerableHashSet2.size());
                    ObservableHolder observableHolder1 = new ObservableHolder(vector);
                    this.groupRenameTargets.put(observableHolder1, new ObservableHolder());
                    Iterator iterator5 = enumerableHashSet2.iterator();

                    while (iterator5.hasNext()) {
                        ClassHierarchyNode classHierarchyNode9 = (ClassHierarchyNode) iterator5.next();
                        vector.addElement(classHierarchyNode9);
                        this.interfaceMethodGroups.putValue(classHierarchyNode9, methodSignature2, observableHolder1);
                    }

                    ClassFileBase classFileBase5 = null;

                    for (int j = 0; j < vector.size(); j++) {
                        ClassHierarchyNode classHierarchyNode3 = (ClassHierarchyNode) vector.elementAt(j);
                        ClassFileBase classFileBase3 = (ClassFileBase) twoKeyMap1.getValue(classHierarchyNode3, methodSignature2);
                        if (classFileBase3 != null) {
                            classFileBase5 = classFileBase3;
                            break;
                        }
                    }

                    if (classFileBase5 == null) {
                        ClassFileBase classFileBase7 = null;

                        for (int j = 0; j < vector.size(); j++) {
                            ClassFileBase classFileBase4 = ((ClassHierarchyNode) vector.elementAt(j)).getClassFile();
                            ClassFileBase classFileBase6 = this.findTopOverriddenOwner(classFileBase4, methodSignature2);
                            if (classFileBase4.isProgramClass() && classMemberLookup1.declaresMethod(methodSignature2, (ProgramClass) classFileBase4)
                                    || !classFileBase4.isProgramClass() && classFileBase4.findMethod(methodSignature2) != null) {
                                if (classFileBase6 == null) {
                                    classFileBase5 = classFileBase4;
                                    break;
                                }

                                classFileBase7 = classFileBase6;
                            }
                        }

                        if (classFileBase5 == null) {
                            classFileBase5 = classFileBase7;
                        }
                    }

                    AbstractMethodInfo abstractMethodInfo = classFileBase5.findMethod(methodSignature2);
                    ZKMAssert.assertNotNull(classFileBase5, "Failed to find deemed determining interface " + methodSignature2 + " " + vector);

                    for (int j = 0; j < vector.size(); j++) {
                        ClassHierarchyNode classHierarchyNode10 = (ClassHierarchyNode) vector.elementAt(j);
                        this.determiningInterfaceMethods
                                .putValue(classHierarchyNode10.getClassName(), methodSignature2, new ObjectPair(classFileBase5, abstractMethodInfo));
                    }
                }
            }

            enumeration = twoKeyMap.innerMaps();

            while (enumeration.hasMoreElements()) {
                Map map2 = (Map) enumeration.nextElement();
                if (map2.size() > 1) {
                    Iterator iterator2 = map2.entrySet().iterator();

                    while (iterator2.hasNext()) {
                        Entry entry2 = (Entry) iterator2.next();
                        ClassHierarchyNode classHierarchyNode5 = (ClassHierarchyNode) entry2.getKey();
                        String text2 = (String) entry2.getValue();
                        if (text2 != "d") {
                            Iterator iterator3 = map2.keySet().iterator();

                            while (iterator3.hasNext()) {
                                ClassHierarchyNode classHierarchyNode8 = (ClassHierarchyNode) iterator3.next();
                                if (classHierarchyNode5 != classHierarchyNode8) {
                                    this.relatedInterfaceNodes.addValue(classHierarchyNode5, classHierarchyNode8);
                                }
                            }
                        }
                    }
                }
            }

            this.rootMethodByMethod = HiddenOptionFlags.USE_PARALLEL ? new ConcurrentHashMap() : ZKMUtils.createHashMap();
            if (HiddenOptionFlags.USE_PARALLEL && HiddenOptionFlags.PROCESSOR_COUNT >= 2) {
                this.overriddenMethodOwners.entrySet().parallelStream().forEach(entryx -> this.resolveRootMethods(((java.util.Map.Entry) entryx)));
            } else {
                Iterator iterator1 = this.overriddenMethodOwners.entrySet().iterator();

                while (iterator1.hasNext()) {
                    Entry entry1 = (Entry) iterator1.next();
                    this.resolveRootMethods(entry1);
                }
            }
        }
    }

    public final ClassFileBase putVisibleMethodOwner(Object context, Object context2, Object context3) {
        return (ClassFileBase) this.visibleMethodOwners.putValue(context, context2, context3);
    }

    public void resolveRootMethods(Entry entry) {
        ClassHierarchyNode classHierarchyNode = ClassHierarchyNode.findNode((String) entry.getKey());
        if (classHierarchyNode != null && !classHierarchyNode.hasNoClassFile()) {
            ClassFileBase classFileBase = classHierarchyNode.getClassFile();
            Map map1 = (Map) entry.getValue();
            if (map1 != null) {
                Iterator iterator = map1.entrySet().iterator();

                while (iterator.hasNext()) {
                    Entry entry1 = (Entry) iterator.next();
                    MethodSignature methodSignature1 = (MethodSignature) entry1.getKey();
                    ClassFileBase classFileBase1 = (ClassFileBase) entry1.getValue();
                    AbstractMethodInfo abstractMethodInfo = classFileBase.findMethod(methodSignature1);
                    if (abstractMethodInfo != null && !abstractMethodInfo.isStatic() && !abstractMethodInfo.isStrictlyPrivate()) {
                        AbstractMethodInfo abstractMethodInfo1 = classFileBase1.findMethod(methodSignature1);
                        boolean flag;
                        ObjectPair objectPair;
                        if (classFileBase1.isInterface()
                                && (objectPair = (ObjectPair) this.determiningInterfaceMethods.getValue(classFileBase1.getClassName(), methodSignature1)) != null) {
                            ClassFileBase classFileBase3 = (ClassFileBase) objectPair.getFirst();
                            abstractMethodInfo1 = (AbstractMethodInfo) objectPair.getSecond();
                        } else {
                            do {
                                flag = false;
                                ClassFileBase classFileBase2 = (ClassFileBase) this.overriddenMethodOwners.getValue(classFileBase1.getClassName(), methodSignature1);
                                if (classFileBase2 != null) {
                                    classFileBase1 = classFileBase2;
                                    abstractMethodInfo1 = classFileBase1.findMethod(methodSignature1);
                                    flag = true;
                                }
                            } while (flag);
                        }

                        this.rootMethodByMethod.put(abstractMethodInfo, abstractMethodInfo1);
                    }
                }
            }
        }
    }

    public boolean hasOverridingMethods(Object context) {
        if (this.methodsByRoot == null) {
            this.buildMethodsByRoot();
        }

        return this.methodsByRoot.containsKey(context);
    }

    public int reservePrivate(ClassHierarchyNode classHierarchyNode, MemberSignatureBase memberSignatureBase,
            ObservableHolder observableHolder) throws ZKMException, IOException {
        if (classHierarchyNode.hasNoClassFile()) {
            return 2;
        }
        NameReservationMark nameReservationMark = (NameReservationMark) this.nameReservations
                .putValue(classHierarchyNode, memberSignatureBase, PRIVATE_RESERVATION);
        if (nameReservationMark == null) {
            return 0;
        } else if (nameReservationMark == PRIVATE_RESERVATION) {
            return 1;
        } else if (nameReservationMark == STATIC_RESERVATION) {
            this.nameReservations.putValue(classHierarchyNode, memberSignatureBase, nameReservationMark);
            return 1;
        } else if (nameReservationMark == VIRTUAL_RESERVATION) {
            this.nameReservations.putValue(classHierarchyNode, memberSignatureBase, VIRTUAL_RESERVATION);
            return 1;
        } else {
            this.nameReservations.putValue(classHierarchyNode, memberSignatureBase, nameReservationMark);
            observableHolder.setValue(nameReservationMark.reservedSignature);
            return -1;
        }
    }

    public final boolean tryReserveMethodRename(ClassHierarchyNode classHierarchyNode, MethodSignature methodSignature1,
            MethodSignature methodSignature2, AbstractMethodInfo abstractMethodInfo,
            ObservableHolder observableHolder) throws ZKMException, IOException {
        MemberSignatureBase memberSignatureBase;
        MemberSignatureBase memberSignatureBase1;
        byte bc;
        if (this.useFullDescriptor) {
            memberSignatureBase = methodSignature1;
            memberSignatureBase1 = methodSignature2;
            bc = 17;
        } else {
            memberSignatureBase = methodSignature1.getNameTypeSignature();
            memberSignatureBase1 = methodSignature2.getNameTypeSignature();
            bc = 17;
        }

        Integer integer = Integer.valueOf(bc);
        HashSet hashSet = ZKMUtils.createHashSet(integer);
        HashSet hashSet1 = ZKMUtils.createHashSet();
        LinkedHashSet linkedHashSet = new LinkedHashSet();
        boolean flag = this.reserveInSubclasses(
                classHierarchyNode, memberSignatureBase, memberSignatureBase1, hashSet1, linkedHashSet, hashSet, abstractMethodInfo, observableHolder
        );
        if (flag) {
            if (abstractMethodInfo.isConstructor()) {
                return true;
            }

            flag = this.reserveInSuperclasses(
                    classHierarchyNode, memberSignatureBase, memberSignatureBase1, hashSet1, linkedHashSet, hashSet, abstractMethodInfo, observableHolder
            );
            if (flag) {
                Iterator iterator = hashSet.iterator();

                while (iterator.hasNext()) {
                    ClassHierarchyNode classHierarchyNode1 = (ClassHierarchyNode) iterator.next();
                    if (!this.tryReserveVirtual(classHierarchyNode1, memberSignatureBase, memberSignatureBase1, hashSet1, linkedHashSet, observableHolder)) {
                        return false;
                    }
                }

                return true;
            }
            return false;
        }
        return false;
    }

    public void addRelatedInterfaceNodes(Object context, Set set1) {
        Set set2 = this.relatedInterfaceNodes.getValues(context);
        if (set2 != null) {
            Iterator iterator = set2.iterator();

            while (iterator.hasNext()) {
                ClassHierarchyNode classHierarchyNode = (ClassHierarchyNode) iterator.next();
                set1.add(classHierarchyNode);
            }
        }
    }

    public final boolean tryRenameGroup(ObservableHolder observableHolder, MethodSignature methodSignature1,
            MethodSignature methodSignature2, ObservableHolder observableHolder1,
            ChangedMethodDescriptor changedMethodDescriptor) throws ZKMException, IOException {
        List list1 = (List) observableHolder.getValue();
        MemberSignatureBase memberSignatureBase;
        MemberSignatureBase memberSignatureBase1;
        if (this.useFullDescriptor) {
            memberSignatureBase = methodSignature1;
            memberSignatureBase1 = methodSignature2;
        } else {
            memberSignatureBase = methodSignature1.getNameTypeSignature();
            memberSignatureBase1 = methodSignature2.getNameTypeSignature();
        }

        HashSet hashSet = ZKMUtils.createHashSet();
        LinkedHashSet linkedHashSet = new LinkedHashSet();

        for (int i = 0; i < list1.size(); i++) {
            ClassHierarchyNode classHierarchyNode = (ClassHierarchyNode) list1.get(i);
            switch (this.reserveName(classHierarchyNode, memberSignatureBase, memberSignatureBase1, observableHolder1)) {
                case -1:
                    this.rollbackReservations(hashSet, linkedHashSet, memberSignatureBase);
                    return false;
                case 0:
                    hashSet.add(classHierarchyNode);
                    break;
                case 1:
                case 2:
            }
        }

        if (!this.changesDescriptors) {
            this.setGroupNewName(observableHolder, memberSignatureBase.getName());
        } else {
            this.setGroupChangedDescriptor(observableHolder, changedMethodDescriptor);
        }

        return true;
    }

    public boolean reserveInImplementors(ClassHierarchyNode classHierarchyNode, MemberSignatureBase memberSignatureBase,
            MemberSignatureBase memberSignatureBase1, Set set1, Set set2,
            ObservableHolder observableHolder) throws ZKMException, IOException {
        Set set3 = this.getInterfaceImplementors(classHierarchyNode);
        if (set3 != null) {
            Iterator iterator = set3.iterator();

            while (iterator.hasNext()) {
                ClassHierarchyNode classHierarchyNode1 = (ClassHierarchyNode) iterator.next();
                int value;
                if (this.hasOverriddenMethod(classHierarchyNode1.getClassName(), new MethodSignature(memberSignatureBase1))) {
                    value = this.reserveName(classHierarchyNode1, memberSignatureBase, memberSignatureBase1, observableHolder);
                } else {
                    value = this.reserveVirtual(classHierarchyNode1, memberSignatureBase, memberSignatureBase1, set2, observableHolder);
                }

                switch (value) {
                    case -1:
                        this.rollbackReservations(set1, set2, memberSignatureBase);
                        return false;
                    case 0:
                        set1.add(classHierarchyNode);
                    case 1:
                    case 2:
                }
            }
        }

        return true;
    }

    public final Map getOrBuildVisibleMethodOwners(String text, ObservableHolder observableHolder,
            ScriptEnvironment scriptEnvironment1, Random random1, String text2) throws ZKMException, IOException {
        Map map1 = this.getVisibleMethodOwners(text);
        if (map1 == null) {
            ClassFileBase classFileBase;
            try {
                classFileBase = this.classResolver.getClassFile(text, text2);
            } catch (ZKMClassNotFoundException zkmClassNotFoundException) {
                throw new MissingClassException(
                        "Class '" + ZKMUtils.slashesToDots(zkmClassNotFoundException.getClassName()) + "' not found while " + text2 + ". (1)"
                );
            } catch (ClassFileLoadException classFileLoadException) {
                throw new MissingClassException(classFileLoadException.getMessage());
            }

            map1 = classFileBase.computeInheritedMethods(this, observableHolder, scriptEnvironment1, random1);
        }

        return map1;
    }

    public final ClassFileBase getRootMethodClass(Object context) {
        AbstractMethodInfo abstractMethodInfo = (AbstractMethodInfo) this.rootMethodByMethod.get(context);
        return abstractMethodInfo != null ? abstractMethodInfo.getOwningClass() : null;
    }

    public final Map putOverriddenMethodOwners(String text, Map map1) {
        return this.overriddenMethodOwners.putInnerMap(text, map1);
    }

    public boolean isFullDescriptorMode() {
        return this.useFullDescriptor;
    }

    public final ClassFileBase putOverriddenMethodOwner(Object context, Object context2, Object context3) {
        return (ClassFileBase) this.overriddenMethodOwners.putValue(context, context2, context3);
    }

    public final boolean tryReserveRename(ClassHierarchyNode classHierarchyNode, MethodSignature methodSignature1,
            MethodSignature methodSignature2, ObservableHolder observableHolder) throws ZKMException, IOException {
        return this.tryReserveGroupRename(classHierarchyNode, methodSignature1, methodSignature2, false, observableHolder);
    }

    public final boolean isSignatureReserved(MethodSignature methodSignature1) {
        MemberSignatureBase memberSignatureBase;
        Set set1;
        if (this.useFullDescriptor) {
            memberSignatureBase = methodSignature1;
            set1 = this.reservedSignatures;
        } else {
            memberSignatureBase = methodSignature1.getNameTypeSignature();
            set1 = this.reservedSignatures;
        }

        return set1.contains(memberSignatureBase);
    }

    public boolean hasOverriddenMethod(String text, MethodSignature methodSignature1) {
        return this.overriddenMethodOwners.containsKeys(text, methodSignature1);
    }

    public final boolean isReservedForOther(Object context, MethodSignature methodSignature1,
            MethodSignature methodSignature2) {
        MemberSignatureBase memberSignatureBase;
        MemberSignatureBase memberSignatureBase1;
        TwoKeyMap twoKeyMap;
        if (this.useFullDescriptor) {
            memberSignatureBase = methodSignature2;
            memberSignatureBase1 = methodSignature1;
            twoKeyMap = this.nameReservations;
        } else {
            memberSignatureBase = methodSignature2.getNameTypeSignature();
            memberSignatureBase1 = methodSignature1.getNameTypeSignature();
            twoKeyMap = this.nameReservations;
        }

        NameReservationMark nameReservationMark = (NameReservationMark) twoKeyMap.getValue(context, memberSignatureBase1);
        return nameReservationMark == null
                ? false
                : nameReservationMark.reservedSignature == null || !nameReservationMark.reservedSignature.equals(memberSignatureBase);
    }

    public final ChangedMethodDescriptor getGroupChangedDescriptor(Object context) {
        return (ChangedMethodDescriptor) ((ObservableHolder) this.groupRenameTargets.get(context)).getValue();
    }

    public int reserveVirtualStrict(ClassHierarchyNode classHierarchyNode, MemberSignatureBase memberSignatureBase,
            Object context, ObservableHolder observableHolder) throws ZKMException, IOException {
        if (classHierarchyNode.hasNoClassFile()) {
            return 2;
        }

        NameReservationMark nameReservationMark = (NameReservationMark) this.nameReservations
                .putValue(classHierarchyNode, memberSignatureBase, VIRTUAL_RESERVATION);
        if (nameReservationMark == null) {
            return 0;
        }

        TwoKeyMap twoKeyMap;
        if (nameReservationMark != PRIVATE_RESERVATION) {
            if (nameReservationMark != STATIC_RESERVATION) {
                if (nameReservationMark == VIRTUAL_RESERVATION) {
                    this.nameReservations.putValue(classHierarchyNode, memberSignatureBase, nameReservationMark);
                    observableHolder.setValue(nameReservationMark.reservedSignature);
                    return -1;
                }

                if (nameReservationMark.reservedSignature != null) {
                    if (nameReservationMark.reservedSignature.equals(context)) {
                        this.nameReservations.putValue(classHierarchyNode, memberSignatureBase, nameReservationMark);
                        return 1;
                    }

                    twoKeyMap = this.nameReservations;
                } else {
                    twoKeyMap = this.nameReservations;
                }

                twoKeyMap.putValue(classHierarchyNode, memberSignatureBase, nameReservationMark);
                observableHolder.setValue(nameReservationMark.reservedSignature);
                return -1;
            }

            twoKeyMap = this.nameReservations;
        } else {
            twoKeyMap = this.nameReservations;
        }

        twoKeyMap.putValue(classHierarchyNode, memberSignatureBase, nameReservationMark);
        observableHolder.setValue(nameReservationMark.reservedSignature);
        return -1;
    }

    public Map getRootMethodMap() {
        return new EnumerableMap(this.rootMethodByMethod);
    }

    public void collectConnectedNodes(EnumerableHashSet enumerableHashSet, ClassHierarchyNode classHierarchyNode,
            ListMultimap listMultimap) {
        if (enumerableHashSet.add(classHierarchyNode)) {
            List list1 = listMultimap.getValues(classHierarchyNode);
            if (list1 != null) {
                for (int i = 0; i < list1.size(); i++) {
                    ClassHierarchyNode classHierarchyNode1 = (ClassHierarchyNode) list1.get(i);
                    this.collectConnectedNodes(enumerableHashSet, classHierarchyNode1, listMultimap);
                }
            }
        }
    }

    public void rollbackReservations(Set set1, Set set2, MemberSignatureBase memberSignatureBase) {
        Iterator iterator = set1.iterator();

        while (iterator.hasNext()) {
            ClassHierarchyNode classHierarchyNode = (ClassHierarchyNode) iterator.next();
            this.nameReservations.removeValue(classHierarchyNode, memberSignatureBase);
        }

        ArrayList arrayList = new ArrayList(set2);
        Collections.reverse(arrayList);
        Iterator iterator1 = arrayList.iterator();

        while (iterator1.hasNext()) {
            PendingHierarchyLookup pendingHierarchyLookup = (PendingHierarchyLookup) iterator1.next();
            NameReservationMark nameReservationMark = (NameReservationMark) this.nameReservations
                    .putValue(pendingHierarchyLookup.node, memberSignatureBase, pendingHierarchyLookup.previousMark);
        }

        set1.clear();
        arrayList.clear();
    }

    public void buildMethodsByRoot() {
        AbstractMethodInfo[] abstractMethodInfos = new AbstractMethodInfo[this.rootMethodByMethod.size()];
        this.rootMethodByMethod.keySet().toArray(abstractMethodInfos);
        this.methodsByRoot = new IndexedValueRelation(abstractMethodInfos, this.rootMethodByMethod.values().size());
        Iterator iterator = this.rootMethodByMethod.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry entry = (Entry) iterator.next();
            this.methodsByRoot.addValue(entry.getValue(), entry.getKey());
        }
    }
}
