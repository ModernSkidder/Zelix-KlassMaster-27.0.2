package com.zelix.klassmaster.config;

import com.zelix.klassmaster.classfile.MethodSignature;
import com.zelix.klassmaster.classfile.ProgramClass;
import com.zelix.klassmaster.classfile.hierarchy.ClassHierarchyQuery;
import com.zelix.klassmaster.classfile.hierarchy.ClassRepository;
import com.zelix.klassmaster.classfile.hierarchy.ClassResolver;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.parser.ast.ASTComplexAnnotationSpecifier;
import com.zelix.klassmaster.script.parser.ast.ASTGroupingsStatement;
import com.zelix.klassmaster.script.parser.ast.ASTRenameFilterParameter;
import com.zelix.klassmaster.util.ReadOnlyMultiMap;
import com.zelix.klassmaster.util.TwoKeyMap;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.*;

public class GroupingsSpec implements ClassHierarchyQuery {
    public TwoKeyMap parametersByGroup = new TwoKeyMap();
    public TwoKeyMap classesByGroup = new TwoKeyMap();
    public ClassRepository classRepository;
    public List groupingsStatements;
    public ScriptEnvironment scriptEnvironment;

    public GroupingsSpec(ClassRepository classRepository1, List list1,
            ScriptEnvironment scriptEnvironment1) throws ZKMException, IOException {
        this.classRepository = classRepository1;
        this.groupingsStatements = list1;
        this.scriptEnvironment = scriptEnvironment1;
        if (classRepository1.hasProgramClasses()) {
            this.collectGroupingParameters();
            this.resolveGroupClasses();
        }
    }

    public final void resolveGroupClasses() throws ZKMException, IOException {
        ArrayList arrayList = new ArrayList();
        Enumeration enumeration = this.parametersByGroup.keys();

        while (enumeration.hasMoreElements()) {
            String text = (String) enumeration.nextElement();
            arrayList.add(text);
        }

        Collections.sort(arrayList);

        for (int i = 0; i < arrayList.size(); i++) {
            String text2 = (String) arrayList.get(i);
            Iterator iterator = this.parametersByGroup.getInnerMap(text2).keySet().iterator();

            while (iterator.hasNext()) {
                ASTRenameFilterParameter renameFilterParameter = (ASTRenameFilterParameter) iterator.next();
                if (!renameFilterParameter.isClassSpecifier()) {
                    this.scriptEnvironment
                            .logWarning(
                                    "Parameter '" + renameFilterParameter + "' in 'groupings' statement is not a class exclusion parameter. It will be ignored.", true
                            );
                } else if (renameFilterParameter.hasLinkClassName()) {
                    this.scriptEnvironment
                            .logWarning("Parameter '" + renameFilterParameter + "' in 'groupings' statement cannot use the '<link>' syntax. It will be ignored.", true);
                } else {
                    if (renameFilterParameter.isClassPlusSpec()) {
                        this.scriptEnvironment
                                .logWarning(
                                        "Parameter '" + renameFilterParameter + "' in 'groupings' statement cannot use the '" + "+" + "' tag. The tag will be ignored.",
                                        true
                                );
                    }

                    HashSet hashSet = ZKMUtils.createHashSet();
                    renameFilterParameter.collectGroupingClasses(this, hashSet);
                    if (hashSet.size() > 0) {
                        Iterator iterator1 = hashSet.iterator();

                        while (iterator1.hasNext()) {
                            ProgramClass programClass1 = (ProgramClass) iterator1.next();
                            this.classesByGroup.putValue(text2, programClass1, programClass1);
                        }
                    }
                }
            }
        }
    }

    @Override
    public final boolean implementsAnnotatedInterface(String text, String text2,
            ASTComplexAnnotationSpecifier complexAnnotationSpecifier) throws ZKMException, IOException {
        return this.classRepository.implementsAnnotatedInterface(text, text2, complexAnnotationSpecifier);
    }

    @Override
    public final boolean isHierarchyMarked() {
        return this.classRepository.isHierarchyMarked();
    }

    @Override
    public final boolean extendsAnnotatedClassByOriginalName(String text, String text2,
            ASTComplexAnnotationSpecifier complexAnnotationSpecifier) throws ZKMException, IOException {
        return this.classRepository.extendsAnnotatedClassByOriginalName(text, text2, complexAnnotationSpecifier);
    }

    @Override
    public String getOriginalClassName(Object context) {
        String text = (String) context;
        return this.classRepository.getOriginalClassName(text);
    }

    public Enumeration enumerateClasses() {
        return this.classRepository.enumerateProgramClasses();
    }

    @Override
    public final boolean extendsAnnotatedClass(String text, String text2,
            ASTComplexAnnotationSpecifier complexAnnotationSpecifier) throws ZKMException, IOException {
        return this.classRepository.extendsAnnotatedClass(text, text2, complexAnnotationSpecifier);
    }

    @Override
    public final boolean isHierarchySealed() {
        return this.classRepository.isHierarchySealed();
    }

    @Override
    public final boolean isObjectMethodSignature(Object methodSignature) {
        MethodSignature methodSignature1 = (MethodSignature) methodSignature;
        return this.classRepository.isObjectMethodSignature(methodSignature1);
    }

    @Override
    public Set getClassAnnotations(String text, Integer integer, boolean flag) throws ZKMException, IOException {
        Boolean boolean1 = flag;
        Integer integer1 = integer;
        String text2 = text;
        return this.getClassAnnotations(true, text2, integer1, boolean1);
    }

    @Override
    public Set getClassAnnotations(Object context, String text, Integer integer,
            boolean flag) throws ZKMException, IOException {
        return this.classRepository.getClassAnnotations(text, integer, flag);
    }

    @Override
    public final boolean implementsAnnotatedInterfaceByOriginalName(String text, String text2,
            ASTComplexAnnotationSpecifier complexAnnotationSpecifier) throws ZKMException, IOException {
        return this.classRepository.implementsAnnotatedInterfaceByOriginalName(text, text2, complexAnnotationSpecifier);
    }

    @Override
    public final boolean implementsInterfaceByOriginalName(String text, String text2) throws ZKMException, IOException {
        return this.classRepository.implementsInterfaceByOriginalName(text, text2);
    }

    @Override
    public final boolean isSubclassByOriginalName(String text, String text2) throws ZKMException, IOException {
        return this.classRepository.isSubclassByOriginalName(text, text2);
    }

    public ReadOnlyMultiMap getGroupedClasses() {
        return new ReadOnlyMultiMap(this.classesByGroup);
    }

    @Override
    public final boolean hasOriginalNameCaches() {
        return this.classRepository.hasOriginalNameCaches();
    }

    @Override
    public ClassResolver getClassResolver() {
        return this.classRepository.getClassResolver();
    }

    public boolean isLoggingEnabled() {
        return this.scriptEnvironment.isVerbose();
    }

    public void printGroupingParameters() {
        PrintWriter printWriter = this.scriptEnvironment.getLogWriter();
        ArrayList arrayList = new ArrayList();
        Enumeration enumeration = this.parametersByGroup.keys();

        while (enumeration.hasMoreElements()) {
            String text = (String) enumeration.nextElement();
            arrayList.add(text);
        }

        Collections.sort(arrayList);
        printWriter.println("\tGroupings parameters:");

        for (int i = 0; i < arrayList.size(); i++) {
            String text2 = (String) arrayList.get(i);
            printWriter.println("\t\t\"" + text2 + "\"");
            Iterator iterator = this.parametersByGroup.getInnerMap(text2).keySet().iterator();

            while (iterator.hasNext()) {
                printWriter.println("\t\t\t\"" + ((ASTRenameFilterParameter) iterator.next()).toScriptText() + "\"");
            }
        }
    }

    @Override
    public final boolean implementsInterface(String text, String text2) throws ZKMException, IOException {
        return this.classRepository.implementsInterface(text, text2);
    }

    public PrintWriter getLogWriter() {
        return this.scriptEnvironment.getLogWriter();
    }

    public final void collectGroupingParameters() {
        int index = 0;
        int count = this.groupingsStatements.size();

        for (int i = 0; i < count; i++) {
            ArrayList arrayList = ((ASTGroupingsStatement) this.groupingsStatements.get(i)).getGroupings();

            for (int j = 0; j < arrayList.size(); j++) {
                String text = "GROUPING_" + index++;
                ArrayList arrayList1 = (ArrayList) arrayList.get(j);

                for (int k = 0; k < arrayList1.size(); k++) {
                    ASTRenameFilterParameter renameFilterParameter = (ASTRenameFilterParameter) arrayList1.get(k);
                    this.parametersByGroup.putValue(text, renameFilterParameter, renameFilterParameter);
                }
            }
        }
    }

    @Override
    public final boolean isSubclass(String text, String text2) throws ZKMException, IOException {
        return this.classRepository.isSubclass(text, text2);
    }
}
