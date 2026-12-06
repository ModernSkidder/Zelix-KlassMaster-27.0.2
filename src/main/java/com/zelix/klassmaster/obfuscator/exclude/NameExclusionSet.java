package com.zelix.klassmaster.obfuscator.exclude;

import com.zelix.klassmaster.archive.ZKMFileUtils;
import com.zelix.klassmaster.changelog.ChangeLogMapping;
import com.zelix.klassmaster.classfile.*;
import com.zelix.klassmaster.classfile.hierarchy.ClassHierarchyNode;
import com.zelix.klassmaster.classfile.hierarchy.ClassRepository;
import com.zelix.klassmaster.classfile.hierarchy.MethodOverrideAnalyzer;
import com.zelix.klassmaster.config.HiddenOptionFlags;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.obfuscator.rename.RootPackageNode;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.ZKMScriptTokenMgrError;
import com.zelix.klassmaster.script.parser.ZKMScriptParseException;
import com.zelix.klassmaster.script.parser.ZKMScriptParser;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;
import com.zelix.klassmaster.script.parser.ast.ASTDefaultExcludeInput;
import com.zelix.klassmaster.script.parser.ast.ASTRenameFilterParameter;
import com.zelix.klassmaster.script.parser.ast.ParameterListStatement;
import com.zelix.klassmaster.util.*;

import java.io.*;
import java.util.*;
import java.util.Map.Entry;

public class NameExclusionSet extends ModuleExclusionTracker {
    public static final String PUBLIC_EXCLUDE_SCRIPT = "exclude  public *.^* and"
            + HiddenOptionFlags.LINE_SEPARATOR
            + "         *.* public * and"
            + HiddenOptionFlags.LINE_SEPARATOR
            + "         *.* public *(*);"
            + HiddenOptionFlags.LINE_SEPARATOR;
    public static final String PUBLIC_PROTECTED_EXCLUDE_SCRIPT = "exclude  public *.^* and"
            + HiddenOptionFlags.LINE_SEPARATOR
            + "         *.* public * and"
            + HiddenOptionFlags.LINE_SEPARATOR
            + "         *.* protected * and"
            + HiddenOptionFlags.LINE_SEPARATOR
            + "         *.* public *(*) and"
            + HiddenOptionFlags.LINE_SEPARATOR
            + "         *.* protected *(*);"
            + HiddenOptionFlags.LINE_SEPARATOR;
    public static final String MIDLET_EXCLUDE_SCRIPT = "exclude  *.* extends javax.microedition.midlet.MIDlet;" + HiddenOptionFlags.LINE_SEPARATOR;
    public static final String DEFAULT_EXCLUDE_SCRIPT = "exclude *.<link>_Skel implements java.rmi.server.Skeleton and //RMI "
            + HiddenOptionFlags.LINE_SEPARATOR
            + "      *.<link>_Stub extends java.rmi.server.RemoteStub and //RMI "
            + HiddenOptionFlags.LINE_SEPARATOR
            + "      *._<link>_Stub extends javax.rmi.CORBA.Stub and //RMI with iiop "
            + HiddenOptionFlags.LINE_SEPARATOR
            + "      *._<link>_Tie implements javax.rmi.CORBA.Tie and //RMI with iiop "
            + HiddenOptionFlags.LINE_SEPARATOR
            + "      interface *.* implements java.rmi.Remote *(*) throws java.rmi.RemoteException +signatureClasses and //RMI "
            + HiddenOptionFlags.LINE_SEPARATOR
            + "      *.<link>BeanInfo and   //JavaBeans "
            + HiddenOptionFlags.LINE_SEPARATOR
            + "      *.<link>Customizer and //JavaBeans "
            + HiddenOptionFlags.LINE_SEPARATOR
            + "      *.* private readObject(java.io.ObjectInputStream) and   //Serialization "
            + HiddenOptionFlags.LINE_SEPARATOR
            + "      *.* private writeObject(java.io.ObjectOutputStream) and //Serialization "
            + HiddenOptionFlags.LINE_SEPARATOR
            + "      *.* static final long serialVersionUID and              //Serialization "
            + HiddenOptionFlags.LINE_SEPARATOR
            + "      *.* writeReplace() and                                  //Serialization "
            + HiddenOptionFlags.LINE_SEPARATOR
            + "      *.* readResolve() and                                   //Serialization "
            + HiddenOptionFlags.LINE_SEPARATOR
            + "      *.* readObjectNoData() throws java.io.ObjectStreamException and //Serialization "
            + HiddenOptionFlags.LINE_SEPARATOR
            + "      *.* java.io.ObjectStreamField[] serialPersistentFields and  //Serialization "
            + HiddenOptionFlags.LINE_SEPARATOR
            + "      *.* extends java.lang.Enum public * and     //enum "
            + HiddenOptionFlags.LINE_SEPARATOR
            + "      *.* extends java.lang.Enum public values() and  //enum "
            + HiddenOptionFlags.LINE_SEPARATOR
            + "      *.* extends java.lang.Enum public valueOf(java.lang.String) and  //enum "
            + HiddenOptionFlags.LINE_SEPARATOR
            + "      *.* implements javax.ejb.EJBObject public *(*) and               //EJB Remote "
            + HiddenOptionFlags.LINE_SEPARATOR
            + "      *.* implements javax.ejb.EJBLocalObject public *(*) and          //EJB Local "
            + HiddenOptionFlags.LINE_SEPARATOR
            + "      *.* implements javax.ejb.EJBHome public create(*) and            //EJB Home "
            + HiddenOptionFlags.LINE_SEPARATOR
            + "      *.* implements javax.ejb.EJBHome public find*(*) and             //EJB Home "
            + HiddenOptionFlags.LINE_SEPARATOR
            + "      *.* implements javax.ejb.EJBLocalHome public create(*) and       //EJB Local Home "
            + HiddenOptionFlags.LINE_SEPARATOR
            + "      *.* implements javax.ejb.EJBLocalHome public find*(*) and        //EJB Local Home "
            + HiddenOptionFlags.LINE_SEPARATOR
            + "      *.* implements javax.ejb.EnterpriseBean public *(*) and          //EJB Bean "
            + HiddenOptionFlags.LINE_SEPARATOR
            + "      *.*Key implements java.io.Serializable public * and              //EJB Primary Key "
            + HiddenOptionFlags.LINE_SEPARATOR
            + "      @javax.ejb.Remote *.^*^ public *(*) and                       "
            + HiddenOptionFlags.LINE_SEPARATOR
            + "      @javax.ejb.RemoteHome *.^*^ public *(*) and                   "
            + HiddenOptionFlags.LINE_SEPARATOR
            + "      @javax.ejb.Stateless *.^*^ public *(*) and                    "
            + HiddenOptionFlags.LINE_SEPARATOR
            + "      @javax.ejb.Stateful *.^*^ public *(*) and                     "
            + HiddenOptionFlags.LINE_SEPARATOR
            + "      @javax.ejb.MessageDriven *.*^ public *(*) and                 "
            + HiddenOptionFlags.LINE_SEPARATOR
            + "      @javax.persistence.Entity *.^*^ public *(*) and               "
            + HiddenOptionFlags.LINE_SEPARATOR
            + "      @javax.persistence.Table *.^*^ public *(*) and                "
            + HiddenOptionFlags.LINE_SEPARATOR
            + "      @javax.persistence.Entity *.* @javax.persistence.Column * and "
            + HiddenOptionFlags.LINE_SEPARATOR
            + "      *.* @javax.persistence.Id * and                               "
            + HiddenOptionFlags.LINE_SEPARATOR
            + "      *.* @javax.persistence.Id *(*) and                            "
            + HiddenOptionFlags.LINE_SEPARATOR
            + "      @javax.persistence.IdClass(value=*.^*^) public *(*) and       "
            + HiddenOptionFlags.LINE_SEPARATOR
            + "      @javax.jws.WebService *.*^ @javax.jws.WebMethod *(*) and      "
            + HiddenOptionFlags.LINE_SEPARATOR
            + "      *.* implements java.lang.annotation.Annotation public value() and "
            + HiddenOptionFlags.LINE_SEPARATOR
            + "      *.* static createUI(javax.swing.JComponent) and          //GUI "
            + HiddenOptionFlags.LINE_SEPARATOR
            + "      *.^*^ native *(*) +signatureClasses and //Don't rename native methods or their packages or classes "
            + HiddenOptionFlags.LINE_SEPARATOR
            + "      @javax.xml.bind.annotation.XmlType *.* * and    //JAXB"
            + HiddenOptionFlags.LINE_SEPARATOR
            + "      @javax.xml.bind.annotation.XmlType *.* public get<link>() and"
            + HiddenOptionFlags.LINE_SEPARATOR
            + "      @javax.xml.bind.annotation.XmlType *.* public is<link>() and"
            + HiddenOptionFlags.LINE_SEPARATOR
            + "      @javax.xml.bind.annotation.XmlType *.* public set<link>(*) and"
            + HiddenOptionFlags.LINE_SEPARATOR
            + "      *.* @javax.xml.bind.annotation.XmlTransient public get<link>() and"
            + HiddenOptionFlags.LINE_SEPARATOR
            + "      *.* @javax.xml.bind.annotation.XmlTransient public is<link>() and"
            + HiddenOptionFlags.LINE_SEPARATOR
            + "      *.* @javax.xml.bind.annotation.XmlTransient public set<link>(*) and"
            + HiddenOptionFlags.LINE_SEPARATOR
            + "      @javax.xml.bind.annotation.XmlRootElement *.* private * and //JAXB"
            + HiddenOptionFlags.LINE_SEPARATOR
            + "      @javax.xml.bind.annotation.XmlRootElement *.* public get<link>() and"
            + HiddenOptionFlags.LINE_SEPARATOR
            + "      @javax.xml.bind.annotation.XmlRootElement *.* public is<link>() and"
            + HiddenOptionFlags.LINE_SEPARATOR
            + "      @javax.xml.bind.annotation.XmlRootElement *.* public set<link>(*) and"
            + HiddenOptionFlags.LINE_SEPARATOR
            + "      *.<link>MBean and      //JMX"
            + HiddenOptionFlags.LINE_SEPARATOR
            + "      *.<link>MXBean and      //JMX"
            + HiddenOptionFlags.LINE_SEPARATOR
            + "      *.* containing{@java.beans.ConstructorProperties *(*)} public get<link>() and //JMX"
            + HiddenOptionFlags.LINE_SEPARATOR
            + "      *.* @javafx.fxml.FXML initialize() and //FXML"
            + HiddenOptionFlags.LINE_SEPARATOR
            + "      com.javafx.main.Main and //FXML"
            + HiddenOptionFlags.LINE_SEPARATOR
            + "      *.* $deserializeLambda$(java.lang.invoke.SerializedLambda) and //Serialized lambda"
            + HiddenOptionFlags.LINE_SEPARATOR
            + "      *.* lambda$*(*) and //Serialized lambda"
            + HiddenOptionFlags.LINE_SEPARATOR
            + "      *.* extends java.lang.Record <link>() //Records"
            + HiddenOptionFlags.LINE_SEPARATOR
            + "      ;"
            + HiddenOptionFlags.LINE_SEPARATOR;
    public final Map classLinks = ZKMUtils.createHashMap();
    public final Map methodLinkPrefixes = ZKMUtils.createHashMap();
    public final SetMultiMap methodsByLinkKey = new SetMultiMap();
    public final TwoKeyMap methodFieldLinks = new TwoKeyMap();
    public final TwoKeyMap prefixOnlyLinkedMethods = new TwoKeyMap();
    public final EquivalenceGroups methodEquivalenceGroups = new EquivalenceGroups();
    public final TwoKeySetMultiMap groupMethodsByPrefix = new TwoKeySetMultiMap();
    public final SetMultiMap fieldsByMethodGroup = new SetMultiMap();
    public final Map includedPackages = ZKMUtils.createHashMap();
    public final Map excludedPackages = ZKMUtils.createHashMap();
    public String[] packageNames;
    public FieldInfo[] allFields;
    public ProgramClass[] allClasses;
    public MethodInfo[] allMethods;
    public SetMultiMap accessorMethodsByField = new SetMultiMap();
    public ClassFileBase[] inputClassFiles;

    public NameExclusionSet(ClassRepository classRepository1, List list1, List list2, ClassFileBase[] classFileBases,
            ScriptEnvironment scriptEnvironment1) throws ZKMException, IOException {
        super(classRepository1, list1, list2, scriptEnvironment1);
        this.inputClassFiles = classFileBases;
        if (!classRepository1.hasNoClassesOpened()) {
            this.collectModules();
            this.collectPackageNames(classRepository1.getRootPackageNode());
            this.initializeCandidateMaps(classRepository1.enumerateProgramClasses(), classRepository1.getClassCount());
            this.processExclusionParameters();
        }
    }

    public static ParameterListStatement parseInternalDefaultExcludes(ScriptEnvironment scriptEnvironment1,
            Throwable throwable) throws ZKMException, IOException {
        if (throwable != null) {
            String defaultExcludeFile = scriptEnvironment1.getDefaultExcludeFile();
            System.err.println("\"" + defaultExcludeFile + "\" had a parse error and will be ignored. See \"" + scriptEnvironment1.getLogFileName() + "\" for more detail.");
            scriptEnvironment1.logWarning(
                    "\""
                            + defaultExcludeFile
                            + "\" had a parse error :"
                            + HiddenOptionFlags.LINE_SEPARATOR
                            + throwable.getMessage()
                            + HiddenOptionFlags.LINE_SEPARATOR
                            + "Will use the internal default exclude statement and ignore \""
                            + defaultExcludeFile
                            + "\"."
            );
        }

        BufferedReader bufferedReader = new BufferedReader(new StringReader(DEFAULT_EXCLUDE_SCRIPT));

        try {
            return parseDefaultExcludeInput(scriptEnvironment1, bufferedReader);
        } catch (ZKMScriptParseException zkmScriptParseException) {
            return null;
        } catch (ZKMScriptTokenMgrError zkmScriptTokenMgrError) {
            return null;
        }
    }

    public static ParameterListStatement parsePublicExcludes(ScriptEnvironment scriptEnvironment1) throws ZKMException, IOException {
        return parseExcludeScript(PUBLIC_EXCLUDE_SCRIPT, scriptEnvironment1);
    }

    public static ParameterListStatement parseExcludeScript(String text,
            ScriptEnvironment scriptEnvironment1) throws ZKMException, IOException {
        BufferedReader bufferedReader = new BufferedReader(new StringReader(text));

        try {
            return parseDefaultExcludeInput(scriptEnvironment1, bufferedReader);
        } catch (ZKMScriptParseException zkmScriptParseException) {} catch (ZKMScriptTokenMgrError zkmScriptTokenMgrError) {}

        return null;
    }

    public static ParameterListStatement parseMidletExcludes(ScriptEnvironment scriptEnvironment1) throws ZKMException, IOException {
        return parseExcludeScript(MIDLET_EXCLUDE_SCRIPT, scriptEnvironment1);
    }

    public static ParameterListStatement loadDefaultExcludes(ScriptEnvironment scriptEnvironment1) throws ZKMException, IOException {
        String defaultExcludeFile = scriptEnvironment1.getDefaultExcludeFile();
        boolean flag = false;

        BufferedReader bufferedReader;
        try {
            File file1 = new File(defaultExcludeFile);
            bufferedReader = ZKMFileUtils.openReader(file1, HiddenOptionFlags.SCRIPT_ENCODING);
            scriptEnvironment1.logLine("Using '" + defaultExcludeFile + "' for default exclusions");
        } catch (FileNotFoundException fileNotFoundException) {
            bufferedReader = new BufferedReader(new StringReader(DEFAULT_EXCLUDE_SCRIPT));
            flag = true;
            scriptEnvironment1.logLine("Using internal default exclusions. File '" + defaultExcludeFile + "' not found");
        } catch (IOException iOException) {
            bufferedReader = new BufferedReader(new StringReader(DEFAULT_EXCLUDE_SCRIPT));
            flag = true;
            scriptEnvironment1.logLine("Using internal default exclusions. Error opening file '" + defaultExcludeFile + "' : " + iOException);
        }

        try {
            return parseDefaultExcludeInput(scriptEnvironment1, bufferedReader);
        } catch (ZKMScriptParseException zkmScriptParseException) {
            if (!flag) {
                return parseInternalDefaultExcludes(scriptEnvironment1, zkmScriptParseException);
            }
        } catch (ZKMScriptTokenMgrError zkmScriptTokenMgrError) {
            if (!flag) {
                return parseInternalDefaultExcludes(scriptEnvironment1, zkmScriptTokenMgrError);
            }
        }

        return null;
    }

    public static ParameterListStatement parsePublicProtectedExcludes(ScriptEnvironment scriptEnvironment1) throws ZKMException, IOException {
        return parseExcludeScript(PUBLIC_PROTECTED_EXCLUDE_SCRIPT, scriptEnvironment1);
    }

    public static ParameterListStatement parseDefaultExcludeInput(ScriptEnvironment scriptEnvironment1,
            BufferedReader bufferedReader) throws ZKMException, ZKMScriptParseException, IOException {
        ZKMScriptParser zkmScriptParser = new ZKMScriptParser(bufferedReader);

        ZKMScriptSimpleNode zkmScriptSimpleNode;
        try {
            zkmScriptSimpleNode = zkmScriptParser.DefaultExcludeInput();
            zkmScriptSimpleNode.execute(null, scriptEnvironment1);
        } finally {
            try {
                bufferedReader.close();
            } catch (IOException iOException) {}
        }

        return ((ASTDefaultExcludeInput) zkmScriptSimpleNode).getParameterListStatement();
    }

    public void excludeInconsistentLinkedMembers(MethodOverrideAnalyzer methodOverrideAnalyzer,
            HashMap hashMap) throws ZKMException, IOException {
        java.lang.StringBuilder stringBuilder = null;
        Iterator iterator = this.methodsByLinkKey.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry entry = (Entry) iterator.next();
            Set set1 = (Set) entry.getValue();
            Iterator iterator1 = set1.iterator();

            while (iterator1.hasNext()) {
                AbstractMethodInfo abstractMethodInfo = (AbstractMethodInfo) iterator1.next();
                Iterator iterator2 = set1.iterator();

                while (iterator2.hasNext()) {
                    AbstractMethodInfo abstractMethodInfo1 = (AbstractMethodInfo) iterator2.next();
                    this.methodEquivalenceGroups.makeEquivalent(abstractMethodInfo, abstractMethodInfo1);
                }
            }
        }

        iterator = this.accessorMethodsByField.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry entry2 = (Entry) iterator.next();
            Set set2 = (Set) entry2.getValue();
            Iterator iterator6 = set2.iterator();

            while (iterator6.hasNext()) {
                AbstractMethodInfo abstractMethodInfo7 = (AbstractMethodInfo) iterator6.next();
                Iterator iterator10 = set2.iterator();

                while (iterator10.hasNext()) {
                    AbstractMethodInfo abstractMethodInfo12 = (AbstractMethodInfo) iterator10.next();
                    this.methodEquivalenceGroups.makeEquivalent(abstractMethodInfo7, abstractMethodInfo12);
                }
            }
        }

        iterator = ZKMUtils.createHashSetFrom(this.methodEquivalenceGroups.getElements()).iterator();

        while (iterator.hasNext()) {
            AbstractMethodInfo abstractMethodInfo5 = (AbstractMethodInfo) iterator.next();
            if (!abstractMethodInfo5.isStrictlyPrivate() && !abstractMethodInfo5.isStatic()) {
                Set set3 = methodOverrideAnalyzer.getOverrideGroup(abstractMethodInfo5);
                if (set3 != null) {
                    Iterator iterator7 = set3.iterator();

                    while (iterator7.hasNext()) {
                        AbstractMethodInfo abstractMethodInfo8 = (AbstractMethodInfo) iterator7.next();
                        this.methodEquivalenceGroups.makeEquivalent(abstractMethodInfo5, abstractMethodInfo8);
                        this.methodLinkPrefixes.put(abstractMethodInfo8, this.methodLinkPrefixes.get(abstractMethodInfo5));
                    }
                }
            }
        }

        iterator = this.accessorMethodsByField.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry entry3 = (Entry) iterator.next();
            FieldInfo fieldInfo = (FieldInfo) entry3.getKey();
            Set set4 = (Set) entry3.getValue();
            Iterator iterator8 = set4.iterator();

            while (iterator8.hasNext()) {
                AbstractMethodInfo abstractMethodInfo9 = (AbstractMethodInfo) iterator8.next();
                EquivalenceGroup equivalenceGroup1 = this.methodEquivalenceGroups.getGroup(abstractMethodInfo9);
                this.fieldsByMethodGroup.addValue(equivalenceGroup1, fieldInfo);
            }
        }

        iterator = ZKMUtils.createHashSetFrom(this.accessorMethodsByField.entrySet()).iterator();

        while (iterator.hasNext()) {
            Entry entry4 = (Entry) iterator.next();
            FieldInfo fieldInfo4 = (FieldInfo) entry4.getKey();
            Set set5 = (Set) entry4.getValue();
            Iterator iterator9 = ZKMUtils.createHashSetFrom(set5).iterator();

            while (iterator9.hasNext()) {
                AbstractMethodInfo abstractMethodInfo10 = (AbstractMethodInfo) iterator9.next();
                EquivalenceGroup equivalenceGroup2 = this.methodEquivalenceGroups.getGroup(abstractMethodInfo10);
                Iterator iterator3 = equivalenceGroup2.iterator();

                while (iterator3.hasNext()) {
                    set5.add(iterator3.next());
                }
            }
        }

        iterator = this.methodEquivalenceGroups.getEntries().iterator();

        while (iterator.hasNext()) {
            Entry entry5 = (Entry) iterator.next();
            AbstractMethodInfo abstractMethodInfo6 = (AbstractMethodInfo) entry5.getKey();
            String text = (String) this.methodLinkPrefixes.get(abstractMethodInfo6);
            this.groupMethodsByPrefix.addValue(entry5.getValue(), text, abstractMethodInfo6);
        }

        iterator = this.groupMethodsByPrefix.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry entry6 = (Entry) iterator.next();
            EquivalenceGroup equivalenceGroup = (EquivalenceGroup) entry6.getKey();
            Set set6 = this.fieldsByMethodGroup.getValues(equivalenceGroup);
            FieldInfo fieldInfo1 = null;
            if (set6 != null) {
                Iterator iterator11 = set6.iterator();

                while (iterator11.hasNext()) {
                    FieldInfo fieldInfo2 = (FieldInfo) iterator11.next();
                    if (this.isFieldExcluded(fieldInfo2)) {
                        fieldInfo1 = fieldInfo2;
                        break;
                    }
                }
            }

            AbstractMethodInfo abstractMethodInfo11 = null;
            AbstractMethodInfo abstractMethodInfo13 = null;
            Iterator iterator12 = ((SetMultiMap) entry6.getValue()).entrySet().iterator();

            while (iterator12.hasNext()) {
                Entry entry1 = (Entry) iterator12.next();
                HashSet hashSet = ZKMUtils.createHashSet();
                HashSet hashSet1 = ZKMUtils.createHashSet();
                Iterator iterator4 = ((Set) entry1.getValue()).iterator();

                while (iterator4.hasNext()) {
                    AbstractMethodInfo abstractMethodInfo2 = (AbstractMethodInfo) iterator4.next();
                    if (!abstractMethodInfo2.isProgramMember()) {
                        abstractMethodInfo11 = abstractMethodInfo2;
                    } else if (this.isMethodExcluded((MethodInfo) abstractMethodInfo2)) {
                        abstractMethodInfo13 = abstractMethodInfo2;
                    }

                    AbstractMethodInfo abstractMethodInfo3 = null;
                    if (!abstractMethodInfo2.isStrictlyPrivate() && !abstractMethodInfo2.isStatic()) {
                        abstractMethodInfo3 = methodOverrideAnalyzer.findRootMethod(abstractMethodInfo2);
                    }

                    if (abstractMethodInfo3 == null) {
                        hashSet1.add(abstractMethodInfo2);
                    } else {
                        hashSet.add(abstractMethodInfo3);
                    }
                }

                label164:
                {
                    hashSet1.removeAll(hashSet);
                    stringBuilder = new StringBuilder();
                    StringBuilder stringBuilder1;
                    String text2;
                    if (hashSet.size() <= 1) {
                        if (set6 == null || set6.size() <= 1) {
                            break label164;
                        }

                        stringBuilder1 = stringBuilder;
                        text2 = "Complex property inter-relationships";
                    } else {
                        stringBuilder1 = stringBuilder;
                        text2 = "Complex property inter-relationships";
                    }

                    stringBuilder1.append(text2);
                }

                if (fieldInfo1 != null) {
                    StringBuilder stringBuilder2;
                    String text3;
                    if (stringBuilder.length() > 0) {
                        stringBuilder.append(" and ");
                        stringBuilder2 = stringBuilder;
                        text3 = "Field '";
                    } else {
                        stringBuilder2 = stringBuilder;
                        text3 = "Field '";
                    }

                    stringBuilder2.append(text3);
                    stringBuilder.append(AbstractExclusionSpec.formatFieldWithModifiers(fieldInfo1, this));
                    stringBuilder.append("' is excluded");
                }

                if (abstractMethodInfo13 != null) {
                    StringBuilder stringBuilder3;
                    String text4;
                    if (stringBuilder.length() > 0) {
                        stringBuilder.append(" and ");
                        stringBuilder3 = stringBuilder;
                        text4 = "Method '";
                    } else {
                        stringBuilder3 = stringBuilder;
                        text4 = "Method '";
                    }

                    stringBuilder3.append(text4);
                    stringBuilder.append(AbstractExclusionSpec.formatMethodWithModifiers(abstractMethodInfo13, this));
                    stringBuilder.append("' is excluded");
                }

                if (abstractMethodInfo11 != null) {
                    StringBuilder stringBuilder4;
                    String text5;
                    if (stringBuilder.length() > 0) {
                        stringBuilder.append(" and ");
                        stringBuilder4 = stringBuilder;
                        text5 = "Method '";
                    } else {
                        stringBuilder4 = stringBuilder;
                        text5 = "Method '";
                    }

                    stringBuilder4.append(text5);
                    stringBuilder.append(AbstractExclusionSpec.formatMethodWithModifiers(abstractMethodInfo11, this));
                    stringBuilder.append("' is not opened for obfuscation");
                }

                if (stringBuilder.length() > 0) {
                    String text6 = stringBuilder.toString();
                    String text7 = this.formatMemberList(ZKMUtils.createHashSetFrom(equivalenceGroup), hashMap);
                    String text8;
                    if (set6 != null) {
                        text8 = this.formatMemberList(ZKMUtils.createHashSetFrom(set6), hashMap);
                    } else {
                        text8 = "";
                    }

                    super.scriptEnvironment
                            .logWarning(
                                    "Excluding method"
                                            + (equivalenceGroup.size() == 1 ? "" : "s")
                                            + " ["
                                            + text7
                                            + "] and field"
                                            + (set6 != null && set6.size() == 1 ? "" : "s")
                                            + "["
                                            + text8
                                            + "] from name obfuscation due to \""
                                            + text6
                                            + "\""
                            );
                    Iterator iterator5 = equivalenceGroup.iterator();

                    while (iterator5.hasNext()) {
                        AbstractMethodInfo abstractMethodInfo4 = (AbstractMethodInfo) iterator5.next();
                        if (abstractMethodInfo4.isProgramMember()) {
                            this.excludeMethod((MethodInfo) abstractMethodInfo4, text6);
                        }
                    }

                    if (set6 != null) {
                        iterator5 = set6.iterator();

                        while (iterator5.hasNext()) {
                            FieldInfo fieldInfo3 = (FieldInfo) iterator5.next();
                            if (fieldInfo3.isProgramMember()) {
                                this.excludeField(fieldInfo3, text6);
                            }
                        }
                    }
                }
            }
        }
    }

    public final void initializeCandidateMaps(Enumeration enumeration, int value) {
        this.allClasses = new ProgramClass[value];
        super.includedClasses = ZKMUtils.createHashMap(ZKMUtils.getPrimeCapacity(value));
        super.excludedClasses = ZKMUtils.createHashMap(ZKMUtils.getPrimeCapacity(value));
        super.includedFields = ZKMUtils.createHashMap(ZKMUtils.getPrimeCapacity(value * 5));
        super.excludedFields = ZKMUtils.createHashMap(ZKMUtils.getPrimeCapacity(value * 5));
        this.includedMethods = ZKMUtils.createHashMap(ZKMUtils.getPrimeCapacity(value * 5));
        this.excludedMethods = ZKMUtils.createHashMap(ZKMUtils.getPrimeCapacity(value * 5));
        int index = 0;

        while (enumeration.hasMoreElements()) {
            ProgramClass programClass1 = (ProgramClass) enumeration.nextElement();
            super.includedClasses.put(programClass1, programClass1);
            this.allClasses[index++] = programClass1;
            ArrayEnumeration arrayEnumeration = programClass1.enumerateFields();

            while (arrayEnumeration.hasMoreElements()) {
                FieldInfo fieldInfo = (FieldInfo) arrayEnumeration.nextElement();
                super.includedFields.put(fieldInfo, fieldInfo.getProgramClass());
            }

            ArrayEnumeration arrayEnumeration1 = programClass1.enumerateMethods();

            while (arrayEnumeration1.hasMoreElements()) {
                MethodInfo methodInfo1 = (MethodInfo) arrayEnumeration1.nextElement();
                this.includedMethods.put(methodInfo1, methodInfo1.getOwnerProgramClass());
            }
        }

        this.allFields = new FieldInfo[super.includedFields.size()];
        int bc = 0;
        Enumeration enumeration1 = this.getIncludedFields();

        while (enumeration1.hasMoreElements()) {
            this.allFields[bc++] = (FieldInfo) enumeration1.nextElement();
        }

        this.allMethods = new MethodInfo[this.includedMethods.size()];
        int bd = 0;
        Enumeration enumeration2 = this.getIncludedMethods();

        while (enumeration2.hasMoreElements()) {
            this.allMethods[bd++] = (MethodInfo) enumeration2.nextElement();
        }
    }

    public final void excludeField(FieldInfo fieldInfo, String text) throws ZKMException, IOException {
        ProgramClass programClass1 = (ProgramClass) super.includedFields.remove(fieldInfo);
        if (programClass1 != null) {
            super.excludedFields.put(fieldInfo, programClass1);
            if (super.scriptEnvironment.isVerbose() && super.logWriter != null) {
                super.logWriter
                        .println(
                                "\tExcluding field \""
                                        + AbstractExclusionSpec.formatFieldWithModifiers(fieldInfo, this)
                                        + "\" in class \""
                                        + this.describeClass(fieldInfo.getProgramClass())
                                        + "\" from name obfuscation because of \""
                                        + text
                                        + "\""
                        );
            }
        }
    }

    public final String getLinkPrefix(AbstractMethodInfo abstractMethodInfo) {
        return abstractMethodInfo != null ? (String) this.methodLinkPrefixes.get(abstractMethodInfo) : null;
    }

    @Override
    public final boolean excludeClass(ProgramClass programClass1, String text) throws ZKMException, IOException {
        return this.excludeClassInternal(programClass1, text, false);
    }

    public final void forceUnexcludeMethod(MethodInfo methodInfo1, String text) throws ZKMException, IOException {
        if (!methodInfo1.isConstructor() && !methodInfo1.isStaticInitializer()) {
            ProgramClass programClass1 = (ProgramClass) this.excludedMethods.remove(methodInfo1);
            if (programClass1 != null) {
                this.includedMethods.put(methodInfo1, programClass1);
                super.scriptEnvironment
                        .logWarning(
                                "UNEXCLUDING method \""
                                        + AbstractExclusionSpec.formatMethodWithModifiers(methodInfo1, this)
                                        + "\" in class \""
                                        + this.describeClass(methodInfo1.getOwnerProgramClass())
                                        + "\" for name obfuscation because \""
                                        + text
                                        + "\""
                        );
            }
        }
    }

    public void unexcludeRenamedPackages(ChangeLogMapping changeLogMapping1,
            FixedClassesExclusionSet fixedClassesExclusionSet1) throws IOException {
        if (changeLogMapping1 != null) {
            ArrayList arrayList = new ArrayList();
            ArrayList arrayList1 = new ArrayList();
            Iterator iterator = this.excludedPackages.keySet().iterator();

            while (iterator.hasNext()) {
                String text = (String) iterator.next();
                if (changeLogMapping1.hasPackageMapping(text)) {
                    if (changeLogMapping1.hasNewPackageName(text)) {
                        arrayList.add(text);
                    }
                } else {
                    arrayList1.add(text);
                }
            }

            Collections.sort(arrayList);
            Collections.sort(arrayList1, Collections.reverseOrder());

            for (int i = 0; i < arrayList.size(); i++) {
                String text2 = (String) arrayList.get(i);
                this.forceUnexcludePackage(
                        text2,
                        changeLogMapping1,
                        fixedClassesExclusionSet1,
                        "Input ChangeLog specifies a new name for package '" + ZKMUtils.slashesToDots(text2) + "'",
                        arrayList1
                );
            }
        }
    }

    public final void forceUnexcludeField(FieldInfo fieldInfo, String text,
            HashMap hashMap) throws ZKMException, IOException {
        ProgramClass programClass1 = (ProgramClass) super.excludedFields.remove(fieldInfo);
        if (programClass1 != null) {
            super.includedFields.put(fieldInfo, programClass1);
            String text2;
            ScriptEnvironment scriptEnvironment1;
            if (hashMap != null && (text2 = (String) hashMap.get(fieldInfo.getClassName())) != null) {
                ZKMUtils.slashesToDots(text2);
                scriptEnvironment1 = super.scriptEnvironment;
            } else {
                fieldInfo.getDottedClassName();
                scriptEnvironment1 = super.scriptEnvironment;
            }

            scriptEnvironment1.logWarning(
                    "UNEXCLUDING field \""
                            + AbstractExclusionSpec.formatFieldWithModifiers(fieldInfo, this)
                            + "\" in class \""
                            + AbstractExclusionSpec.formatClassWithModifiers(fieldInfo.getProgramClass(), this.classRepository)
                            + "\" for name obfuscation because \""
                            + text
                            + "\""
            );
        }
    }

    public final void processExclusionParameters() throws ZKMException, IOException {
        HashMap hashMap = ZKMUtils.createHashMap();
        ArrayList arrayList = new ArrayList();
        int index = 0;
        int bi = 0;

        for (List list2 = super.exclusionStatements; bi < list2.size(); list2 = super.exclusionStatements) {
            ParameterListStatement parameterListStatement = (ParameterListStatement) super.exclusionStatements.get(index);
            Enumeration enumeration = parameterListStatement.getRenameFilterParameters();

            while (enumeration.hasMoreElements()) {
                ASTRenameFilterParameter renameFilterParameter = (ASTRenameFilterParameter) enumeration.nextElement();
                if (!hashMap.containsKey(renameFilterParameter)) {
                    hashMap.put(renameFilterParameter, renameFilterParameter);
                    arrayList.add(renameFilterParameter);
                }
            }

            bi = ++index;
        }

        Collections.sort(arrayList);
        if (super.scriptEnvironment.isVerbose() && arrayList.size() > 0) {
            super.logWriter.println("\tExclusion parameters:");

            for (int i = arrayList.size() - 1; i >= 0; i += -1) {
                super.logWriter.println("\t\t" + arrayList.get(i));
            }
        }

        for (int i = arrayList.size() - 1; i >= 0; i += -1) {
            ((ASTRenameFilterParameter) arrayList.get(i)).applyNameExclusion(this);
        }

        if (super.unexclusionStatements != null) {
            HashMap hashMap1 = ZKMUtils.createHashMap();
            Vector vector = new Vector();
            int bd = 0;
            bi = 0;

            for (List list1 = super.unexclusionStatements; bi < list1.size(); list1 = super.unexclusionStatements) {
                ParameterListStatement parameterListStatement2 = (ParameterListStatement) super.unexclusionStatements.get(bd);
                Enumeration enumeration1 = parameterListStatement2.getRenameFilterParameters();

                while (enumeration1.hasMoreElements()) {
                    ASTRenameFilterParameter renameFilterParameter1 = (ASTRenameFilterParameter) enumeration1.nextElement();
                    if (!hashMap1.containsKey(renameFilterParameter1)) {
                        hashMap1.put(renameFilterParameter1, renameFilterParameter1);
                        vector.addElement(renameFilterParameter1);
                    }
                }

                bi = ++bd;
            }

            if (vector.size() > 0 && arrayList.size() == 0) {
                super.scriptEnvironment
                        .logWarning(
                                "An 'unexclude' statement can only operate on the results of an 'exclude' statement. No 'exclude' statement is in effect so the 'unexclude' statement will be ignored.",
                                true
                        );
            } else {
                Collections.sort(vector);
                if (super.scriptEnvironment.isVerbose() && vector.size() > 0) {
                    super.logWriter.println("\tUnexclusion parameters:");

                    for (int i = vector.size() - 1; i >= 0; i += -1) {
                        super.logWriter.println("\t\t\"" + vector.elementAt(i) + "\"");
                    }
                }

                for (int i = vector.size() - 1; i >= 0; i += -1) {
                    ASTRenameFilterParameter renameFilterParameter2 = (ASTRenameFilterParameter) vector.elementAt(i);
                    if (renameFilterParameter2.isClassSpecifier() && renameFilterParameter2.hasLinkClassName()) {
                        super.scriptEnvironment
                                .logWarning(
                                        "Parameter '" + renameFilterParameter2 + "' in 'unexclude' statement cannot use the '<link>' syntax. It will be ignored.", true
                                );
                    } else if (renameFilterParameter2.isMethodSpecifier() && renameFilterParameter2.hasLinkMethodSignature()) {
                        super.scriptEnvironment
                                .logWarning(
                                        "Parameter '" + renameFilterParameter2 + "' in 'unexclude' statement cannot use the '<link>' syntax. It will be ignored.", true
                                );
                    } else {
                        renameFilterParameter2.applyNameUnexclusion(this);
                    }
                }
            }
        }

        ParameterListStatement parameterListStatement1 = loadDefaultExcludes(super.scriptEnvironment);
        boolean flag;
        if (parameterListStatement1 != null) {
            HashMap hashMap2 = ZKMUtils.createHashMap();
            Vector vector1 = new Vector();
            Enumeration enumeration2 = parameterListStatement1.getRenameFilterParameters();

            while (enumeration2.hasMoreElements()) {
                ASTRenameFilterParameter renameFilterParameter3 = (ASTRenameFilterParameter) enumeration2.nextElement();
                if (!hashMap2.containsKey(renameFilterParameter3)) {
                    hashMap2.put(renameFilterParameter3, renameFilterParameter3);
                    vector1.addElement(renameFilterParameter3);
                }
            }

            Collections.sort(vector1);
            if (super.scriptEnvironment.isVerbose() && vector1.size() > 0) {
                super.logWriter.println("\tDefault exclusion parameters:");

                for (int i = vector1.size() - 1; i >= 0; i += -1) {
                    super.logWriter.println("\t\t\"" + vector1.elementAt(i) + "\"");
                }
            }

            for (int i = vector1.size() - 1; i >= 0; i += -1) {
                ASTRenameFilterParameter renameFilterParameter4 = (ASTRenameFilterParameter) vector1.elementAt(i);
                renameFilterParameter4.applyNameExclusion(this);
            }

            flag = HiddenOptionFlags.APPLY_CHANGE_LOG_EXCLUSIONS;
        } else {
            flag = HiddenOptionFlags.APPLY_CHANGE_LOG_EXCLUSIONS;
        }

        if (flag) {
            TwoKeyMap twoKeyMap = this.classRepository.getXmlReferencedMethods();
            if (twoKeyMap != null && !twoKeyMap.isEmpty()) {
                Map map1 = this.classRepository.getResourceReferencedMethods();
                Iterator iterator1 = twoKeyMap.entrySet().iterator();

                while (iterator1.hasNext()) {
                    Entry entry1 = (Entry) iterator1.next();
                    MethodInfo methodInfo1 = (MethodInfo) entry1.getKey();
                    Iterator iterator = ((Map) entry1.getValue()).entrySet().iterator();

                    while (iterator.hasNext()) {
                        Entry entry = (Entry) iterator.next();
                        String text = (String) entry.getKey();
                        String text2 = (String) map1.get(methodInfo1);
                        this.addMethodLink(methodInfo1, text, entry.getValue(), text2);
                    }
                }
            }
        }
    }

    public final void unexcludeClassInternal(ProgramClass programClass1, String text,
            boolean flag) throws ZKMException, IOException {
        if (super.excludedClasses.remove(programClass1) != null) {
            super.includedClasses.put(programClass1, programClass1);
            if (flag) {
                super.scriptEnvironment
                        .logWarning("UNEXCLUDING class \"" + this.describeClass(programClass1) + "\" for name obfuscation because \"" + text + "\"");
            } else if (super.scriptEnvironment.isVerbose()) {
                super.logWriter.println("\tUnexcluding class \"" + this.describeClass(programClass1) + "\" for name obfuscation because of \"" + text + "\"");
            }
        }
    }

    public final void collectPackageNames(RootPackageNode rootPackageNode1) {
        List list1 = rootPackageNode1.getAllPackagePaths();
        int count = list1.size();
        this.packageNames = new String[count];

        for (int i = 0; i < count; i++) {
            String text = (String) list1.get(i);
            this.includedPackages.put(text, text);
            this.packageNames[i] = text;
        }
    }

    public final void unexcludeField(FieldInfo fieldInfo, String text) throws ZKMException, IOException {
        ProgramClass programClass1 = (ProgramClass) super.excludedFields.remove(fieldInfo);
        if (programClass1 != null) {
            super.includedFields.put(fieldInfo, programClass1);
            if (super.scriptEnvironment.isVerbose()) {
                super.logWriter
                        .println(
                                "\tUnexcluding field \""
                                        + AbstractExclusionSpec.formatFieldWithModifiers(fieldInfo, this)
                                        + "\" in class \""
                                        + AbstractExclusionSpec.formatClassWithModifiers(fieldInfo.getProgramClass(), this.classRepository)
                                        + "\" for name obfuscation because of \""
                                        + text
                                        + "\""
                        );
            }
        }
    }

    public final void excludeMethodFor(MethodInfo methodInfo1, MethodInfo methodInfo2) throws ZKMException, IOException {
        if (!methodInfo1.isConstructor() && !methodInfo1.isStaticInitializer()) {
            ProgramClass programClass1 = (ProgramClass) this.includedMethods.remove(methodInfo1);
            if (programClass1 != null) {
                this.excludedMethods.put(methodInfo1, programClass1);
                methodInfo1.getOwnerProgramClass().getOriginalDottedName();
                methodInfo2.getOwnerProgramClass().getOriginalDottedName();
                if (super.scriptEnvironment.isVerbose() && super.logWriter != null) {
                    super.logWriter
                            .println(
                                    "\tExcluding method \""
                                            + AbstractExclusionSpec.formatMethodWithModifiers(methodInfo1, this)
                                            + "\" in class \""
                                            + AbstractExclusionSpec.formatClassWithModifiers(methodInfo1.getOwnerProgramClass(), this.classRepository)
                                            + "\" from name obfuscation because method \""
                                            + AbstractExclusionSpec.formatMethodWithModifiers(methodInfo2, this)
                                            + "\" in class \""
                                            + AbstractExclusionSpec.formatClassWithModifiers(methodInfo2.getOwnerProgramClass(), this.classRepository)
                                            + "\" has been excluded (A)"
                            );
                }
            }
        }
    }

    public Set getLinkedFields() {
        return ZKMUtils.createHashSetFrom(this.accessorMethodsByField.keySet());
    }

    public final Enumeration getExcludedPackages() {
        String[] strings = new String[this.excludedPackages.size()];
        Iterator iterator = this.excludedPackages.keySet().iterator();
        int index = 0;

        while (iterator.hasNext()) {
            strings[index++] = (String) iterator.next();
        }

        return new ArrayEnumeration(strings);
    }

    public void unexcludeRenamedMethods(ChangeLogMapping changeLogMapping1,
            MethodOverrideAnalyzer methodOverrideAnalyzer, HashMap hashMap,
            FixedClassesExclusionSet fixedClassesExclusionSet1) throws ZKMException, IOException {
        if (changeLogMapping1 != null) {
            ArrayList arrayList = new ArrayList();
            HashMap hashMap1 = ZKMUtils.createHashMap();
            SetMultiMap setMultiMap = changeLogMapping1.getRenamedMethodSignatures();
            Iterator iterator = this.excludedMethods.keySet().iterator();

            while (iterator.hasNext()) {
                MethodInfo methodInfo1 = (MethodInfo) iterator.next();
                AbstractMethodInfo abstractMethodInfo = null;
                if (!methodInfo1.isStrictlyPrivate() && !methodInfo1.isStatic()) {
                    abstractMethodInfo = methodOverrideAnalyzer.findRootMethod(methodInfo1);
                }

                MethodSignature methodSignature1 = methodInfo1.getSignature();
                String className = methodInfo1.getClassName();
                ProgramClass programClass1 = methodInfo1.getOwnerProgramClass();
                ClassHierarchyNode classHierarchyNode = ClassHierarchyNode.findNode(className);
                if (changeLogMapping1.isMethodRenamed(className, methodSignature1)
                        || abstractMethodInfo != null && changeLogMapping1.isMethodRenamed(abstractMethodInfo.getClassName(), methodSignature1)
                        || setMultiMap.containsValue(className, methodSignature1)) {
                    Boolean boolean1;
                    label223:
                    {
                        Boolean boolean4;
                        label197:
                        if (!changeLogMapping1.isMethodRenamed(className, methodSignature1)) {
                            if (abstractMethodInfo != null) {
                                if (changeLogMapping1.isMethodRenamed(abstractMethodInfo.getClassName(), methodSignature1)) {
                                    boolean4 = Boolean.TRUE;
                                    break label197;
                                }

                                boolean4 = Boolean.FALSE;
                            } else {
                                boolean4 = Boolean.FALSE;
                            }

                            boolean1 = boolean4;
                            break label223;
                        }
                        boolean4 = Boolean.TRUE;

                        boolean1 = boolean4;
                    }

                    arrayList.add(new ObjectPair(methodInfo1, boolean1));
                    if (programClass1.isInterface()) {
                        ObservableHolder observableHolder = methodOverrideAnalyzer.getInterfaceMethodGroup(classHierarchyNode, methodSignature1);
                        if (observableHolder != null) {
                            List list1 = (List) observableHolder.getValue();

                            for (int i = 0; i < list1.size(); i++) {
                                ClassHierarchyNode classHierarchyNode1 = (ClassHierarchyNode) list1.get(i);
                                if (classHierarchyNode1.isProgramClass() && classHierarchyNode1 != classHierarchyNode) {
                                    MethodInfo methodInfo2 = this.classRepository.findDeclaredMethod(classHierarchyNode1.getProgramClass(), methodSignature1);
                                    if (methodInfo2 != null) {
                                        hashMap1.put(methodInfo2, new ObjectPair(methodInfo1, boolean1));
                                    }
                                }
                            }
                        }
                    }
                }
            }

            for (int i = 0; i < arrayList.size(); i++) {
                ObjectPair objectPair = (ObjectPair) arrayList.get(i);
                MethodInfo methodInfo3 = (MethodInfo) objectPair.getFirst();
                Boolean boolean2 = (Boolean) objectPair.getSecond();
                if (boolean2) {
                    this.forceUnexcludeMethod(methodInfo3, "Input ChangeLog specifies a new name");
                } else {
                    this.forceUnexcludeMethod(methodInfo3, "Input ChangeLog specifies name unchanged");
                }

                hashMap1.remove(methodInfo3);
                if (fixedClassesExclusionSet1 != null) {
                    fixedClassesExclusionSet1.reportMethodChanged(methodInfo3, changeLogMapping1.getChangeLogName(), true);
                }
            }

            iterator = hashMap1.entrySet().iterator();

            while (iterator.hasNext()) {
                Entry entry = (Entry) iterator.next();
                MethodInfo methodInfo4 = (MethodInfo) entry.getKey();
                ObjectPair objectPair1 = (ObjectPair) entry.getValue();
                MethodInfo methodInfo5 = (MethodInfo) objectPair1.getFirst();
                Boolean boolean3 = (Boolean) objectPair1.getSecond();
                String text = AbstractExclusionSpec.formatClassWithModifiers(methodInfo5.getOwnerProgramClass(), this.classRepository);
                if (boolean3) {
                    this.forceUnexcludeMethod(methodInfo4, "Input ChangeLog specifies a new name for a linked method in class '" + text + "'");
                } else {
                    this.forceUnexcludeMethod(methodInfo4, "Input ChangeLog specifies name unchanged for linked method in class '" + text + "'");
                }

                if (fixedClassesExclusionSet1 != null) {
                    fixedClassesExclusionSet1.reportMethodChanged(methodInfo4, changeLogMapping1.getChangeLogName(), true);
                }
            }

            iterator = this.accessorMethodsByField.entrySet().iterator();

            while (iterator.hasNext()) {
                Entry entry1 = (Entry) iterator.next();
                AbstractMethodInfo abstractMethodInfo1 = null;
                Iterator iterator2 = ((Set) entry1.getValue()).iterator();

                while (iterator2.hasNext()) {
                    AbstractMethodInfo abstractMethodInfo4 = (AbstractMethodInfo) iterator2.next();
                    String className2 = abstractMethodInfo4.getClassName();
                    MethodSignature methodSignature3 = abstractMethodInfo4.getSignature();
                    String text2 = changeLogMapping1.lookupNewMethodName(className2, methodSignature3);
                    if (text2 != null) {
                        abstractMethodInfo1 = abstractMethodInfo4;
                        break;
                    }
                }

                if (abstractMethodInfo1 != null) {
                    String text3 = AbstractExclusionSpec.formatClassWithModifiers(abstractMethodInfo1.getOwningClass(), this.classRepository);
                    Iterator iterator3 = ((Set) entry1.getValue()).iterator();

                    while (iterator3.hasNext()) {
                        AbstractMethodInfo abstractMethodInfo5 = (AbstractMethodInfo) iterator3.next();
                        if (abstractMethodInfo5.isProgramMember() && this.isMethodExcluded((MethodInfo) abstractMethodInfo5)) {
                            this.forceUnexcludeMethod(
                                    (MethodInfo) abstractMethodInfo5, "Input ChangeLog specifies a new name for a linked method in class '" + text3 + "'"
                            );
                        }
                    }
                }
            }

            HashSet hashSet = ZKMUtils.createHashSet();
            Iterator iterator1 = this.methodEquivalenceGroups.getGroups().iterator();

            while (iterator1.hasNext()) {
                EquivalenceGroup equivalenceGroup = (EquivalenceGroup) iterator1.next();
                if (hashSet.add(equivalenceGroup)) {
                    AbstractMethodInfo abstractMethodInfo2 = null;
                    Iterator iterator4 = equivalenceGroup.iterator();

                    while (iterator4.hasNext()) {
                        AbstractMethodInfo abstractMethodInfo6 = (AbstractMethodInfo) iterator4.next();
                        String className3 = abstractMethodInfo6.getClassName();
                        MethodSignature methodSignature4 = abstractMethodInfo6.getSignature();
                        String text4 = changeLogMapping1.lookupNewMethodName(className3, methodSignature4);
                        if (text4 != null) {
                            abstractMethodInfo2 = abstractMethodInfo6;
                            break;
                        }
                    }

                    if (abstractMethodInfo2 != null) {
                        String text5 = AbstractExclusionSpec.formatClassWithModifiers(abstractMethodInfo2.getOwningClass(), this.classRepository);
                        Iterator iterator5 = equivalenceGroup.iterator();

                        while (iterator5.hasNext()) {
                            AbstractMethodInfo abstractMethodInfo7 = (AbstractMethodInfo) iterator5.next();
                            if (abstractMethodInfo7.isProgramMember() && this.isMethodExcluded((MethodInfo) abstractMethodInfo7)) {
                                this.forceUnexcludeMethod(
                                        (MethodInfo) abstractMethodInfo7, "Input ChangeLog specifies a new name for a linked method in class '" + text5 + "'"
                                );
                                this.prefixOnlyLinkedMethods.removeInnerMap(abstractMethodInfo7);
                            }
                        }
                    }
                }
            }

            iterator1 = this.prefixOnlyLinkedMethods.entrySet().iterator();

            while (iterator1.hasNext()) {
                Entry entry2 = (Entry) iterator1.next();
                AbstractMethodInfo abstractMethodInfo3 = (AbstractMethodInfo) entry2.getKey();
                String className4 = abstractMethodInfo3.getClassName();
                MethodSignature methodSignature2 = abstractMethodInfo3.getSignature();
                if (changeLogMapping1.hasMethodMapping(className4, methodSignature2)) {
                    String dottedClassName;
                    String text6;
                    ScriptEnvironment scriptEnvironment1;
                    if (hashMap != null && (text6 = (String) hashMap.get(abstractMethodInfo3.getClassName())) != null) {
                        dottedClassName = ZKMUtils.slashesToDots(text6);
                        scriptEnvironment1 = super.scriptEnvironment;
                    } else {
                        dottedClassName = abstractMethodInfo3.getDottedClassName();
                        scriptEnvironment1 = super.scriptEnvironment;
                    }

                    scriptEnvironment1.logWarning(
                            "Prefix exclusion of method \""
                                    + AbstractExclusionSpec.formatMethodWithModifiers(abstractMethodInfo3, this)
                                    + "\" in class \""
                                    + dottedClassName
                                    + "\" may not be effective because method appears in input change log \""
                                    + changeLogMapping1.getChangeLogName()
                                    + "\" (2)"
                    );
                }
            }
        }
    }

    public final void excludePackage(String text, String text2) throws IOException {
        if (text.length() != 0) {
            if (this.includedPackages.remove(text) != null) {
                this.excludedPackages.put(text, text);
                String text3 = ZKMUtils.slashesToDots(text);
                if (super.scriptEnvironment.isVerbose()) {
                    super.logWriter.println("\tExcluding package \"" + text3 + "\" from name obfuscation because of \"" + text2 + "\"");
                }

                int index = text.lastIndexOf("/");

                while (index > -1) {
                    String text4 = text.substring(0, index);
                    if (this.includedPackages.remove(text4) != null) {
                        this.excludedPackages.put(text4, text4);
                        if (super.scriptEnvironment.isVerbose()) {
                            super.logWriter
                                    .println(
                                            "\tExcluding package \""
                                                    + ZKMUtils.slashesToDots(text4)
                                                    + "\" from name obfuscation because \""
                                                    + text3
                                                    + "\" has been excluded"
                                    );
                        }
                    }

                    index = text4.lastIndexOf("/");
                }
            }
        }
    }

    @Override
    public final Enumeration getCandidateClasses() {
        return new ArrayEnumeration(this.allClasses);
    }

    @Override
    public final Enumeration getCandidateMethods() {
        return new ArrayEnumeration(this.allMethods);
    }

    public final Triple getClassLink(Object context) {
        return (Triple) this.classLinks.get(context);
    }

    public Set getLinkedMethodsOfField(Object context) {
        Set set1 = this.accessorMethodsByField.getValues(context);
        if (set1 != null && set1.size() > 0) {
            EquivalenceGroup equivalenceGroup = this.methodEquivalenceGroups.getGroup(set1.iterator().next());
            HashSet hashSet = ZKMUtils.createHashSet();
            Iterator iterator = equivalenceGroup.iterator();

            while (iterator.hasNext()) {
                AbstractMethodInfo abstractMethodInfo = (AbstractMethodInfo) iterator.next();
                if (abstractMethodInfo.isProgramMember()) {
                    hashSet.add((MethodInfo) abstractMethodInfo);
                }
            }

            return hashSet;
        }
        return null;
    }

    public void unexcludeRenamedFields(ChangeLogMapping changeLogMapping1, HashMap hashMap,
            FixedClassesExclusionSet fixedClassesExclusionSet1) throws ZKMException, IOException {
        if (changeLogMapping1 != null) {
            ArrayList arrayList = new ArrayList();
            Iterator iterator = super.excludedFields.keySet().iterator();

            while (iterator.hasNext()) {
                FieldInfo fieldInfo = (FieldInfo) iterator.next();
                if (changeLogMapping1.isFieldRenamed(fieldInfo.getClassName(), fieldInfo.getSignature())) {
                    arrayList.add(fieldInfo);
                }
            }

            for (int i = 0; i < arrayList.size(); i++) {
                FieldInfo fieldInfo1 = (FieldInfo) arrayList.get(i);
                this.forceUnexcludeField(
                        fieldInfo1,
                        "Input ChangeLog specifies a new name '" + changeLogMapping1.getResolvedNewFieldName(fieldInfo1.getClassName(), fieldInfo1.getSignature()) + "'",
                        hashMap
                );
                if (fixedClassesExclusionSet1 != null) {
                    fixedClassesExclusionSet1.reportFieldRenamed(fieldInfo1, changeLogMapping1.getChangeLogName());
                }
            }
        }
    }

    public final boolean hasNoIncludedPackages() {
        return this.includedPackages.size() == 0;
    }

    public String formatMemberList(Set set1, HashMap hashMap) {
        StringBuilder stringBuilder = new StringBuilder();
        Iterator iterator = set1.iterator();

        while (iterator.hasNext()) {
            MemberInfo memberInfo1 = (MemberInfo) iterator.next();
            if (memberInfo1.isProgramMember()) {
                if (stringBuilder.length() > 0) {
                    stringBuilder.append(", ");
                }

                stringBuilder.append("\"");
                stringBuilder.append(((String) ZKMUtils.mapOrSelf(memberInfo1.getClassName(), hashMap)).replace('/', '.'));
                stringBuilder.append(' ');
                stringBuilder.append(memberInfo1.toDisplayString());
                stringBuilder.append("\"");
            }
        }

        return stringBuilder.toString();
    }

    public Set getEquivalentMethods(AbstractMethodInfo abstractMethodInfo) {
        EquivalenceGroup equivalenceGroup = this.methodEquivalenceGroups.getGroup(abstractMethodInfo);
        return equivalenceGroup != null ? ZKMUtils.createHashSetFrom(equivalenceGroup) : null;
    }

    public final boolean excludeClassInternal(ProgramClass programClass1, String text,
            boolean flag) throws ZKMException, IOException {
        if (this.classLinks.containsKey(programClass1)) {
            Triple triple = this.getClassLink(programClass1);
            ProgramClass programClass2 = (ProgramClass) triple.getFirst();
            if (programClass2 != null) {
                super.scriptEnvironment
                        .logWarning(
                                "Class \""
                                        + this.describeClass(programClass1)
                                        + "\" already linked by a <link> exclusion to \""
                                        + this.describeClass(programClass2)
                                        + "\" so \""
                                        + text
                                        + "\" will have no impact on this class name."
                        );
                return false;
            }
        }

        Object context = super.includedClasses.remove(programClass1);
        if (context != null) {
            super.excludedClasses.put(programClass1, programClass1);
            String text2 = "Excluding class \"" + this.describeClass(programClass1) + "\" from name obfuscation because of \"" + text + "\"";
            if (flag) {
                super.scriptEnvironment.logWarning(text2);
            } else if (super.scriptEnvironment.isVerbose() && super.logWriter != null) {
                super.logWriter.println("\t" + text2);
            }
        }

        return context != null;
    }

    public final Enumeration getInputClassFiles() {
        return new ArrayEnumeration(this.inputClassFiles);
    }

    public final void addClassLink(ProgramClass programClass1, String text, String text2, List list1,
            String text3) throws ZKMException, IOException {
        if (super.excludedClasses.containsKey(programClass1)) {
            super.scriptEnvironment
                    .logWarning(
                            "Class \""
                                    + AbstractExclusionSpec.formatClassWithModifiers(programClass1, this.classRepository)
                                    + "\" already subject to an exclusion so \""
                                    + text3
                                    + "\" will have no impact on this class."
                    );
        } else {
            int count = text.length();
            int count2 = text2.length();
            String simpleName = programClass1.getSimpleName();
            String packagePath = programClass1.getPackagePath();
            if (packagePath.length() > 0) {
                packagePath = packagePath + "/";
            }

            String text4 = packagePath + simpleName.substring(count, simpleName.length() - count2);
            ProgramClass programClass2 = ClassHierarchyNode.findProgramClass(text4);
            if (programClass2 == null && list1.size() > 0) {
                String text5 = simpleName.substring(count, simpleName.length() - count2);

                label85:
                for (int i = 0; i < list1.size(); i++) {
                    String text6 = (String) list1.get(i);
                    if (text6.indexOf(42) == -1) {
                        text4 = text6 + "/" + text5;
                        programClass2 = ClassHierarchyNode.findProgramClass(text4);
                        if (programClass2 != null) {
                            break;
                        }
                    } else {
                        int bd = 0;
                        int be = bd;

                        for (String[] strings = this.packageNames; be < strings.length; strings = this.packageNames) {
                            String text7 = this.packageNames[bd];
                            if (ZKMStringUtils.matchesWildcard(text7, text6)) {
                                text4 = text7 + "/" + text5;
                                programClass2 = ClassHierarchyNode.findProgramClass(text4);
                                if (programClass2 != null) {
                                    break label85;
                                }
                            }

                            be = ++bd;
                        }
                    }
                }
            }

            String text8 = ZKMUtils.slashesToDots(text4);
            boolean flag = false;
            Triple triple = ((com.zelix.klassmaster.util.Triple) (this.classLinks.put(programClass1, new Triple(programClass2, text, text2))));
            if (triple != null) {
                ProgramClass programClass3 = (ProgramClass) triple.getFirst();
                if (programClass3 != null) {
                    if (programClass2 == null) {
                        this.classLinks.put(programClass1, triple);
                        flag = true;
                    } else if (programClass3 != programClass2) {
                        super.scriptEnvironment
                                .logFatalError(
                                        "Class \""
                                                + AbstractExclusionSpec.formatClassWithModifiers(programClass1, this.classRepository)
                                                + "\" matches \""
                                                + text3
                                                + "\" but it is also matched by another <link> exclusion parameter with"
                                                + (((String) triple.getSecond()).length() > 0 ? " prefix \"" + (String) triple.getSecond() + "\" and" : "")
                                                + " suffix \""
                                                + text2
                                                + "\". Cannot satisfy both matches."
                                );
                    }
                }
            }

            if (programClass2 == null) {
                super.scriptEnvironment
                        .logWarning(
                                "Class \""
                                        + AbstractExclusionSpec.formatClassWithModifiers(programClass1, this.classRepository)
                                        + "\" matches \""
                                        + text3
                                        + "\" but no class matching \""
                                        + simpleName.substring(count, simpleName.length() - count2)
                                        + "\" found in the same package"
                                        + (list1.size() == 0 ? "." : " or in the search path.")
                        );
            }

            if (super.scriptEnvironment.isVerbose()) {
                if (programClass2 == null) {
                    if (!flag) {
                        super.logWriter
                                .println(
                                        "\tExcluding"
                                                + (count > 0 ? " prefix \"" + text + "\" and" : "")
                                                + " suffix \""
                                                + text2
                                                + "\" from renaming of class \""
                                                + this.describeClass(programClass1)
                                                + "\" from name obfuscation because of \""
                                                + text3
                                                + "\"."
                                );
                    }
                } else {
                    super.logWriter
                            .println(
                                    "\tClass \""
                                            + this.describeClass(programClass1)
                                            + "\" will be renamed to match \""
                                            + text8
                                            + "\" with the"
                                            + (count > 0 ? " prefix \"" + text + "\" and the" : "")
                                            + " suffix \""
                                            + text2
                                            + "\" retained because of \""
                                            + text3
                                            + "\""
                            );
                }
            }
        }
    }

    public final void forceUnexcludePackage(String text, ChangeLogMapping changeLogMapping1,
            FixedClassesExclusionSet fixedClassesExclusionSet1, String text2, ArrayList arrayList) throws IOException {
        if (text.length() != 0) {
            if (this.excludedPackages.remove(text) != null) {
                this.includedPackages.put(text, text);
                String text3 = ZKMUtils.slashesToDots(text);
                super.scriptEnvironment.logWarning("UNEXCLUDING package \"" + text3 + "\" for name obfuscation because \"" + text2 + "\"");
                if (fixedClassesExclusionSet1 != null) {
                    fixedClassesExclusionSet1.reportPackageRenamed(text, changeLogMapping1.getChangeLogName());
                }

                int count = arrayList.size();

                for (int i = 0; i < count; i++) {
                    String text4 = (String) arrayList.get(i);
                    if (text4.compareTo(text) <= 0) {
                        break;
                    }

                    if (text4.startsWith(text) && text4.charAt(text.length()) == '/' && this.excludedPackages.remove(text4) != null) {
                        this.includedPackages.put(text4, text4);
                        super.scriptEnvironment
                                .logWarning(
                                        "UNEXCLUDING package \"" + ZKMUtils.slashesToDots(text4) + "\" for name obfuscation because \"" + text3 + "\" has been unexcluded"
                                );
                        if (fixedClassesExclusionSet1 != null) {
                            fixedClassesExclusionSet1.reportPackageRenamed(text, changeLogMapping1.getChangeLogName());
                        }
                    }
                }
            }
        }
    }

    public final void unexcludeMethodSilently(MethodInfo methodInfo1) {
        ProgramClass programClass1 = (ProgramClass) this.excludedMethods.remove(methodInfo1);
        if (programClass1 != null) {
            this.includedMethods.put(methodInfo1, programClass1);
        }
    }

    public final void excludeMethod(MethodInfo methodInfo1, String text) throws ZKMException, IOException {
        if (!methodInfo1.isConstructor() && !methodInfo1.isStaticInitializer()) {
            ProgramClass programClass1 = (ProgramClass) this.includedMethods.remove(methodInfo1);
            if (programClass1 != null) {
                this.excludedMethods.put(methodInfo1, programClass1);
                if (super.scriptEnvironment.isVerbose() && super.logWriter != null) {
                    super.logWriter
                            .println(
                                    "\tExcluding method \""
                                            + AbstractExclusionSpec.formatMethodWithModifiers(methodInfo1, this)
                                            + "\" in class \""
                                            + this.describeClass(methodInfo1.getOwnerProgramClass())
                                            + "\" from name obfuscation because of \""
                                            + text
                                            + "\" (B)"
                            );
                }
            }
        }
    }

    public final void unexcludePackage(String text, String text2) throws IOException {
        if (text.length() != 0) {
            if (this.excludedPackages.remove(text) != null) {
                this.includedPackages.put(text, text);
                String text3 = ZKMUtils.slashesToDots(text);
                if (super.scriptEnvironment.isVerbose()) {
                    super.logWriter.println("\tUnexcluding package \"" + text3 + "\" for name obfuscation because of \"" + text2 + "\"");
                }

                String text4 = text + "/";
                Iterator iterator = this.excludedPackages.keySet().iterator();

                while (iterator.hasNext()) {
                    String text5 = (String) iterator.next();
                    if (text5.startsWith(text4)) {
                        iterator.remove();
                        this.includedPackages.put(text5, text5);
                        if (super.scriptEnvironment.isVerbose()) {
                            super.logWriter
                                    .println(
                                            "\tUnexcluding package \""
                                                    + ZKMUtils.slashesToDots(text5)
                                                    + "\" for name obfuscation because \""
                                                    + text3
                                                    + "\" has been unexcluded"
                                    );
                        }
                    }
                }
            }
        }
    }

    public AbstractFieldInfo[] findFieldsByName(ClassFileBase classFileBase, String text, String text2) {
        AbstractFieldInfo[] abstractFieldInfos = null;
        if (text2 == null) {
            abstractFieldInfos = classFileBase.findFieldsByName(text);
        } else {
            AbstractFieldInfo abstractFieldInfo = classFileBase.findField(text, text2);
            if (abstractFieldInfo != null) {
                abstractFieldInfos = new AbstractFieldInfo[]{abstractFieldInfo};
            }
        }

        return abstractFieldInfos;
    }

    public final Enumeration getIncludedPackages() {
        String[] strings = new String[this.includedPackages.size()];
        Iterator iterator = this.includedPackages.keySet().iterator();
        int index = 0;

        while (iterator.hasNext()) {
            strings[index++] = (String) iterator.next();
        }

        return new ArrayEnumeration(strings);
    }

    public final void addMethodLink(MethodInfo methodInfo1, String text, Object context,
            String text2) throws ZKMException, IOException {
        String text3 = ((java.lang.String) (this.methodLinkPrefixes.put(methodInfo1, text)));
        if (text3 != null && !text3.equals(text)) {
            this.methodLinkPrefixes.put(methodInfo1, text3);
            super.scriptEnvironment
                    .logWarning(
                            "Method \""
                                    + AbstractExclusionSpec.formatMethodWithModifiers(methodInfo1, this)
                                    + "\" in class \""
                                    + AbstractExclusionSpec.formatClassWithModifiers(methodInfo1.getOwnerProgramClass(), this.classRepository)
                                    + "\" matched to more than one prefix : \""
                                    + text
                                    + "\", \""
                                    + text3
                                    + "\". Prefix \""
                                    + text
                                    + "\" will be ignored."
                    );
        }

        ProgramClass programClass1 = methodInfo1.getOwnerProgramClass();
        int count = text.length();
        String jvmName = methodInfo1.getJvmName();
        String text4 = null;
        String text5;
        if (count > 0) {
            text5 = MethodSignature.toPropertyName(jvmName, text);
        } else {
            text5 = jvmName;
        }

        String returnDescriptor = methodInfo1.getReturnDescriptor();
        int parameterCount = methodInfo1.getParameterCount();
        if (parameterCount == 0 && !returnDescriptor.equals("V")) {
            text4 = returnDescriptor;
        } else if (parameterCount == 1 && returnDescriptor.equals("V")) {
            String parameterDescriptor = methodInfo1.getParameterDescriptor();
            String text6 = parameterDescriptor.substring(1, parameterDescriptor.length() - 1);
            text4 = text6;
        }

        ClassHierarchyNode classHierarchyNode = ClassHierarchyNode.findNode(programClass1.getClassName());
        AbstractFieldInfo[] abstractFieldInfos = this.findFieldsByName(programClass1, text5, text4);
        if (abstractFieldInfos == null || abstractFieldInfos.length == 0) {
            do {
                ProgramClass programClass2 = classHierarchyNode.getSuperProgramClass();
                if (programClass2 != null) {
                    abstractFieldInfos = this.findFieldsByName(programClass2, text5, text4);
                    classHierarchyNode = ClassHierarchyNode.findNode(programClass2.getClassName());
                } else {
                    classHierarchyNode = null;
                }
            } while (classHierarchyNode != null && (abstractFieldInfos == null || abstractFieldInfos.length == 0));
        }

        if (abstractFieldInfos != null && abstractFieldInfos.length != 0) {
            if (abstractFieldInfos.length == 1) {
                FieldInfo fieldInfo = (FieldInfo) abstractFieldInfos[0];
                this.methodsByLinkKey.addValue(fieldInfo, methodInfo1);
                this.accessorMethodsByField.addValue(fieldInfo, methodInfo1);
                String text7 = (String) this.methodFieldLinks.putValue(methodInfo1, fieldInfo, text);
                if (super.scriptEnvironment.isVerbose()) {
                    super.logWriter
                            .println(
                                    "\tMethod \""
                                            + AbstractExclusionSpec.formatMethodWithModifiers(methodInfo1, this)
                                            + "\" in class \""
                                            + AbstractExclusionSpec.formatClassWithModifiers(programClass1, this.classRepository)
                                            + "\" will be renamed to match field \""
                                            + AbstractExclusionSpec.formatFieldWithModifiers(fieldInfo, this)
                                            + "\""
                                            + (text.length() > 0 ? " with the prefix \"" + text + "\" retained" : "")
                                            + " because of \""
                                            + text2
                                            + "\""
                            );
                }
            } else {
                Arrays.sort(abstractFieldInfos);
                TwoKeyMap twoKeyMap;
                if (context != null) {
                    this.methodsByLinkKey.addValue(context, methodInfo1);
                    twoKeyMap = this.methodFieldLinks;
                } else {
                    this.methodsByLinkKey.addValue(abstractFieldInfos[0], methodInfo1);
                    twoKeyMap = this.methodFieldLinks;
                }

                twoKeyMap.putValue(methodInfo1, (FieldInfo) abstractFieldInfos[0], text);
                StringBuilder stringBuilder = new StringBuilder();

                for (int i = 0; i < abstractFieldInfos.length; i++) {
                    this.accessorMethodsByField.addValue((FieldInfo) abstractFieldInfos[i], methodInfo1);
                    stringBuilder.append("\"");
                    stringBuilder.append(abstractFieldInfos[i].toDisplayString());
                    stringBuilder.append("\"");
                    if (i < abstractFieldInfos.length - 1) {
                        stringBuilder.append(", ");
                    }
                }

                super.scriptEnvironment
                        .logWarning(
                                "More than one field found in class \""
                                        + AbstractExclusionSpec.formatClassWithModifiers(programClass1, this.classRepository)
                                        + "\" to match method \""
                                        + AbstractExclusionSpec.formatMethodWithModifiers(methodInfo1, this)
                                        + "\" due to '"
                                        + text2
                                        + "' : "
                                        + stringBuilder
                        );
            }
        } else if (count > 0) {
            if (context != null) {
                this.methodsByLinkKey.addValue(context, methodInfo1);
            } else {
                this.methodsByLinkKey.addValue(methodInfo1.getClassName() + '~' + text5, methodInfo1);
            }

            this.prefixOnlyLinkedMethods.putValue(methodInfo1, text, context);
            if (super.scriptEnvironment.isVerbose()) {
                super.logWriter
                        .println(
                                "\tMethod \""
                                        + AbstractExclusionSpec.formatMethodWithModifiers(methodInfo1, this)
                                        + "\" in class \""
                                        + AbstractExclusionSpec.formatClassWithModifiers(programClass1, this.classRepository)
                                        + "\" will be renamed with the prefix \""
                                        + text
                                        + "\" retained because of \""
                                        + text2
                                        + "\""
                        );
            }
        } else if (context != null) {
            this.methodsByLinkKey.addValue(context, methodInfo1);
        }
    }

    @Override
    public final void unexcludeClass(ProgramClass programClass1, String text) throws ZKMException, IOException {
        this.unexcludeClassInternal(programClass1, text, false);
    }

    public final void unexcludeMethod(MethodInfo methodInfo1, String text) throws ZKMException, IOException {
        if (!methodInfo1.isConstructor() && !methodInfo1.isStaticInitializer()) {
            ProgramClass programClass1 = (ProgramClass) this.excludedMethods.remove(methodInfo1);
            if (programClass1 != null) {
                this.includedMethods.put(methodInfo1, programClass1);
                if (super.scriptEnvironment.isVerbose()) {
                    super.logWriter
                            .println(
                                    "\tUnexcluding method \""
                                            + AbstractExclusionSpec.formatMethodWithModifiers(methodInfo1, this)
                                            + "\" in class \""
                                            + this.describeClass(methodInfo1.getOwnerProgramClass())
                                            + "\" for name obfuscation because of \""
                                            + text
                                            + "\""
                            );
                }
            }
        }
    }

    @Override
    public boolean hasNoIncludedMethods() {
        if (this.includedMethods.size() == 0) {
            return true;
        }

        Iterator iterator = this.includedMethods.keySet().iterator();

        while (iterator.hasNext()) {
            MethodInfo methodInfo1 = (MethodInfo) iterator.next();
            if (!methodInfo1.isConstructor() && !methodInfo1.isStaticInitializer()) {
                return false;
            }
        }

        return true;
    }

    public boolean isInLinkedGroup(AbstractMethodInfo abstractMethodInfo) {
        return this.methodEquivalenceGroups.containsElement(abstractMethodInfo);
    }

    public Set getPrefixOnlyLinkedMethods() {
        return ZKMUtils.createHashSetFrom(this.prefixOnlyLinkedMethods.keySet());
    }

    public Set getSamePrefixGroupMethods(AbstractMethodInfo abstractMethodInfo) {
        EquivalenceGroup equivalenceGroup = this.methodEquivalenceGroups.getGroup(abstractMethodInfo);
        return equivalenceGroup != null
                ? ZKMUtils.createHashSetFrom(this.groupMethodsByPrefix.getValues(equivalenceGroup, this.methodLinkPrefixes.get(abstractMethodInfo)))
                : null;
    }

    public void unexcludeRenamedClasses(ChangeLogMapping changeLogMapping1,
            FixedClassesExclusionSet fixedClassesExclusionSet1) throws ZKMException, IOException {
        if (changeLogMapping1 != null) {
            ArrayList arrayList = new ArrayList();
            Iterator iterator = super.excludedClasses.keySet().iterator();

            while (iterator.hasNext()) {
                ProgramClass programClass1 = (ProgramClass) iterator.next();
                if (changeLogMapping1.isSimpleNameChanged(programClass1.getClassName())) {
                    arrayList.add(programClass1);
                }
            }

            for (int i = 0; i < arrayList.size(); i++) {
                ProgramClass programClass2 = (ProgramClass) arrayList.get(i);
                this.unexcludeClassInternal(programClass2, "Input ChangeLog specifies a new name", true);
                if (fixedClassesExclusionSet1 != null) {
                    fixedClassesExclusionSet1.reportClassRenamed(programClass2, changeLogMapping1.getChangeLogName());
                }
            }
        }
    }

    @Override
    public final Enumeration getCandidateFields() {
        return new ArrayEnumeration(this.allFields);
    }

    public final boolean isPackageExcluded(Object context) {
        return this.excludedPackages.containsKey(context);
    }
}
