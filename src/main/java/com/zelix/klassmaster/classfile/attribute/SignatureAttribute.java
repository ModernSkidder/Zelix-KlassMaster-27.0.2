package com.zelix.klassmaster.classfile.attribute;

import com.zelix.klassmaster.classfile.ClassFileBase;
import com.zelix.klassmaster.classfile.ClassFileComponent;
import com.zelix.klassmaster.classfile.ClassFileInputStream;
import com.zelix.klassmaster.classfile.ProgramClass;
import com.zelix.klassmaster.classfile.constpool.ConstantPoolEntry;
import com.zelix.klassmaster.classfile.constpool.ConstantUtf8;
import com.zelix.klassmaster.classfile.constpool.UsedConstantsCollector;
import com.zelix.klassmaster.classfile.constpool.Utf8ConstantReplaceable;
import com.zelix.klassmaster.classfile.hierarchy.ClassHierarchyNode;
import com.zelix.klassmaster.exceptions.AssertionFailedException;
import com.zelix.klassmaster.exceptions.ClassFileFormatException;
import com.zelix.klassmaster.exceptions.ZKMProcessingException;
import com.zelix.klassmaster.exceptions.ZKMRuntimeException;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.util.*;

import java.io.DataOutputStream;
import java.io.IOException;
import java.util.*;

public class SignatureAttribute extends Attribute implements Utf8ConstantReplaceable {
    public static char[] classTypeStartChars = new char[]{'L', 'T'};
    public static char[] typeStartChars = new char[]{'L', 'T', '.'};
    public static char[] identifierEndChars = new char[]{';', '<', ':', '.'};
    public ConstantUtf8 signatureConstant;

    public SignatureAttribute(ClassFileComponent classFileComponent, int value, String text,
            ClassFileInputStream classFileInputStream,
            ListMultimap listMultimap) throws ClassFileFormatException, IOException {
        super(classFileComponent, value, text, classFileInputStream, listMultimap);
        int value2 = classFileInputStream.readUnsignedShort();
        ConstantPoolEntry constantPoolEntry = this.getConstantPoolEntry(value2);
        this.setSignatureConstant(constantPoolEntry);
        listMultimap.addValue(this.signatureConstant, this);
    }

    public static void mergeInnerClassSegments(ArrayList arrayList, Iterator iterator, String className) {
        SignatureClassTypeSegment signatureClassTypeSegment = (SignatureClassTypeSegment) arrayList.get(0);
        SignatureClassTypeSegment signatureClassTypeSegment1 = (SignatureClassTypeSegment) arrayList.get(arrayList.size() - 1);

        for (int i = 0; i < arrayList.size() - 1; i++) {
            SignatureClassTypeSegment signatureClassTypeSegment2 = (SignatureClassTypeSegment) arrayList.get(i);
            iterator.remove();
            if (i < arrayList.size() - 2) {
                signatureClassTypeSegment2 = (SignatureClassTypeSegment) ((ObjectTreeNode) iterator.next()).getValue();
            }
        }

        signatureClassTypeSegment1.setPrefix(signatureClassTypeSegment.getPrefix());
        signatureClassTypeSegment1.setClassName(className);
        signatureClassTypeSegment1.setInnerClassSuffix();
    }

    public static String remapSignature(String text, int value, int value2, HashMap hashMap,
            ClassFileComponent classFileComponent) throws ZKMProcessingException {
        if (value2 == 1) {
            return text;
        }

        GenericTree genericTree = parseSignatureTree(text, classFileComponent);
        if (genericTree == null) {
            return text;
        }

        Iterator iterator = genericTree.nodeIterator();

        while (iterator.hasNext()) {
            ObjectTreeNode objectTreeNode = (ObjectTreeNode) iterator.next();
            SignatureClassTypeSegment signatureClassTypeSegment = (SignatureClassTypeSegment) objectTreeNode.getValue();
            if (signatureClassTypeSegment.startsInnerClassChain()) {
                ArrayList arrayList = new ArrayList();
                arrayList.add(signatureClassTypeSegment);

                for (SignatureClassTypeSegment signatureClassTypeSegment2 = signatureClassTypeSegment.getInnerSegment();
                     signatureClassTypeSegment2 != null;
                     signatureClassTypeSegment2 = signatureClassTypeSegment2.getInnerSegment()
                ) {
                    arrayList.add(signatureClassTypeSegment2);
                }

                StringBuffer stringBuffer = new StringBuffer();

                for (int i = 0; i < arrayList.size(); i++) {
                    if (i > 0) {
                        stringBuffer.append("$");
                    }

                    stringBuffer.append(((SignatureClassTypeSegment) arrayList.get(i)).getClassName());
                }

                String text2 = stringBuffer.toString();
                String text3 = ClassFileBase.stripPackage(text2);
                String text4 = (String) ZKMUtils.mapOrSelf(text2, hashMap);
                ClassFileBase.getPackagePath(text4);
                String text5 = ClassFileBase.stripPackage(text4);
                boolean flag;
                if (value != 0 && (value != 2 || !text3.equals(text5))) {
                    flag = false;
                } else {
                    flag = true;
                }

                if (!text2.equals(text4) || !flag) {
                    StringTokenizer stringTokenizer = new StringTokenizer(text5, "$");
                    stringTokenizer.countTokens();
                    new StringTokenizer(text3, "$").countTokens();
                    if (stringTokenizer.countTokens() == 1) {
                        mergeInnerClassSegments(arrayList, iterator, text4);
                    } else if (flag) {
                        int bd = 0;
                        StringBuffer stringBuffer1 = null;
                        StringBuffer stringBuffer2 = null;

                        for (Iterator iterator1 = arrayList.iterator(); iterator1.hasNext(); bd++) {
                            SignatureClassTypeSegment signatureClassTypeSegment1 = (SignatureClassTypeSegment) iterator1.next();
                            String className = signatureClassTypeSegment1.getClassName();
                            if (bd == 0) {
                                String className2 = (String) ZKMUtils.mapOrSelf(className, hashMap);
                                if (!className.equals(className2)) {
                                    signatureClassTypeSegment1.setClassName(className2);
                                }

                                stringBuffer1 = new StringBuffer(className);
                                stringBuffer2 = new StringBuffer(className2);
                            } else {
                                String text6 = stringBuffer1.toString();
                                String text7 = stringBuffer2.toString();
                                stringBuffer1.append("$");
                                stringBuffer1.append(className);
                                String text8 = stringBuffer1.toString();
                                String className3 = ((String) ZKMUtils.mapOrSelf(text8, hashMap)).substring(text7.length() + 1);
                                text8.substring(text6.length() + 1);
                                stringBuffer2.append("$");
                                stringBuffer2.append(className3);
                                signatureClassTypeSegment1.setClassName(className3);
                            }
                        }
                    } else {
                        mergeInnerClassSegments(arrayList, iterator, text4);
                    }
                }
            } else if (!signatureClassTypeSegment.isInnerClassSuffix()) {
                String className4 = signatureClassTypeSegment.getClassName();
                if (className4 != null) {
                    String className5 = (String) ZKMUtils.mapOrSelf(className4, hashMap);
                    if (!className4.equals(className5)) {
                        signatureClassTypeSegment.setClassName(className5);
                    }
                }
            }
        }

        StringBuilder stringBuilder = new StringBuilder(text.length());
        Enumeration enumeration = genericTree.values();

        while (enumeration.hasMoreElements()) {
            stringBuilder.append(((SignatureClassTypeSegment) enumeration.nextElement()).getSignatureText());
        }

        return stringBuilder.toString();
    }

    public static GenericTree parseSignatureTree(String text,
            ClassFileComponent classFileComponent) throws ZKMProcessingException {
        GenericTree genericTree;
        try {
            genericTree = new GenericTree(new SignatureClassTypeSegment(""));
            int index = ZKMStringUtils.indexOfAny(text, 0, classTypeStartChars);
            if (index == -1) {
                return null;
            }

            int index2 = 0;

            while (index > -1) {
                char bc = text.charAt(index);
                int bd = ZKMStringUtils.indexOfAny(text, index + 1, identifierEndChars);
                if (bd == -1) {
                    String text2 = "Parse error in " + (classFileComponent != null ? classFileComponent.getLocationName() : "") + " : '" + text + "' : " + index;
                    throw new ZKMProcessingException(text2);
                }

                char be = text.charAt(bd);
                if (be == ':') {
                    index = ZKMStringUtils.indexOfAny(text, bd + 1, typeStartChars);
                } else {
                    char bf = text.charAt(index2);
                    String text3;
                    SignatureClassTypeSegment signatureClassTypeSegment;
                    String text4;
                    char bj;
                    if (bc == 'T') {
                        text3 = text.substring(index2, bd);
                        signatureClassTypeSegment = new SignatureClassTypeSegment(text3);
                        text4 = text3;
                        bj = '<';
                    } else {
                        text3 = text.substring(index2, index + 1);
                        String text5 = text.substring(index + 1, bd);
                        boolean flag = bc == '.';
                        String text6 = text5;
                        String text7 = text3;
                        signatureClassTypeSegment = new SignatureClassTypeSegment(text7, text6, flag);
                        text4 = text3;
                        bj = '<';
                    }

                    int bg = ZKMStringUtils.countChar(text4, bj);
                    int bh = ZKMStringUtils.countChar(text3, '>') - bg;

                    for (int i = 0; i < bh; i++) {
                        genericTree.moveToParent();
                    }

                    if (!genericTree.isAtRoot() && (index2 <= 0 || bf != '<' || bh == 0)) {
                        genericTree.addSibling(signatureClassTypeSegment);
                    } else {
                        genericTree.addChild(signatureClassTypeSegment);
                    }

                    index2 = bd;
                    index = ZKMStringUtils.indexOfAny(text, index2, typeStartChars);
                    if (index == -1) {
                        text3 = text.substring(index2);
                        SignatureClassTypeSegment signatureClassTypeSegment3 = new SignatureClassTypeSegment(text3);
                        genericTree.addSibling(signatureClassTypeSegment3);
                    }
                }
            }
        } catch (AssertionFailedException assertionFailedException) {
            throw assertionFailedException;
        } catch (ZKMRuntimeException zkmRuntimeException) {
            throw new ZKMProcessingException(
                    "Tree error in " + classFileComponent.getLocationName() + " : '" + text + "' : '" + zkmRuntimeException.getMessage() + "'"
            );
        }

        Iterator iterator = genericTree.nodeIterator();

        while (iterator.hasNext()) {
            ObjectTreeNode objectTreeNode = (ObjectTreeNode) iterator.next();
            SignatureClassTypeSegment signatureClassTypeSegment1 = null;
            Enumeration enumeration = objectTreeNode.childNodes();

            while (enumeration.hasMoreElements()) {
                ObjectTreeNode objectTreeNode1 = (ObjectTreeNode) enumeration.nextElement();
                SignatureClassTypeSegment signatureClassTypeSegment2 = (SignatureClassTypeSegment) objectTreeNode1.getValue();
                signatureClassTypeSegment2.setTreeNode(objectTreeNode1);
                if (signatureClassTypeSegment2.isInnerClassSuffix()) {
                    signatureClassTypeSegment1.setInnerSegment(signatureClassTypeSegment2);
                }

                signatureClassTypeSegment1 = signatureClassTypeSegment2;
            }
        }

        return genericTree;
    }

    @Override
    public final void write(DataOutputStream dataOutputStream) throws IOException {
        super.write(dataOutputStream);
        dataOutputStream.writeShort(this.signatureConstant.getIndex());
    }

    public void collectReferencedClasses(Set set1) throws ZKMProcessingException {
        GenericTree genericTree = this.getSignatureTree();
        if (genericTree != null) {
            Enumeration enumeration = genericTree.values();

            while (enumeration.hasMoreElements()) {
                String className = null;
                SignatureClassTypeSegment signatureClassTypeSegment = (SignatureClassTypeSegment) enumeration.nextElement();
                if (!signatureClassTypeSegment.startsInnerClassChain()) {
                    if (!signatureClassTypeSegment.isInnerClassSuffix()) {
                        className = signatureClassTypeSegment.getClassName();
                    }
                } else {
                    StringBuffer stringBuffer = new StringBuffer();
                    stringBuffer.append(signatureClassTypeSegment.getClassName());

                    for (SignatureClassTypeSegment signatureClassTypeSegment1 = signatureClassTypeSegment.getInnerSegment();
                         signatureClassTypeSegment1 != null;
                         signatureClassTypeSegment1 = signatureClassTypeSegment1.getInnerSegment()
                    ) {
                        stringBuffer.append("$");
                        stringBuffer.append(signatureClassTypeSegment1.getClassName());
                    }

                    className = stringBuffer.toString();
                }

                if (className != null) {
                    ProgramClass programClass1 = ClassHierarchyNode.findProgramClass(className);
                    if (programClass1 != null) {
                        set1.add(programClass1);
                    }
                }
            }
        }
    }

    @Override
    public final void writeRemapped(DataOutputStream dataOutputStream, Object map,
            Object scriptEnvironment) throws IOException {
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        Map map1 = (Map) map;
        ScriptEnvironment scriptEnvironment2 = scriptEnvironment1;
        Map map2 = map1;
        ScriptEnvironment scriptEnvironment3 = scriptEnvironment2;
        Map map3 = map2;
        DataOutputStream dataOutputStream1 = dataOutputStream;
        super.writeRemapped(dataOutputStream1, map3, scriptEnvironment3);
        ConstantUtf8 constantUtf8 = (ConstantUtf8) map1.get(this.signatureConstant);
        if (constantUtf8 != null) {
            dataOutputStream.writeShort(constantUtf8.getIndex());
        } else {
            dataOutputStream.writeShort(this.signatureConstant.getIndex());
        }
    }

    @Override
    public void collectUsedConstants(char character, int value, UsedConstantsCollector usedConstantsCollector, char bc) {
        usedConstantsCollector.markUsed(this.nameConstant, this, this.getParent());
        this.signatureConstant.registerUsage(usedConstantsCollector, this, this.getParent());
    }

    public void setSignatureConstant(ConstantPoolEntry constantPoolEntry) throws ClassFileFormatException {
        if (!(constantPoolEntry instanceof ConstantUtf8)) {
            throw new ClassFileFormatException(this.getClassName() + " : " + "Invalid Signature Attribute");
        }

        this.signatureConstant = (ConstantUtf8) constantPoolEntry;
    }

    @Override
    public void replaceUtf8Constant(ConstantUtf8 constantUtf8, ConstantUtf8 constantUtf81) {
        if (this.signatureConstant == constantUtf8) {
            this.signatureConstant = constantUtf81;
        } else {
            super.replaceUtf8Constant(constantUtf8, constantUtf81);
        }
    }

    @Override
    public void remapClassNames(Object integer, Object integer2, Object context,
            Object hashMap2) throws ZKMProcessingException {
        int value = (Integer) integer;
        HashMap hashMap = (HashMap) hashMap2;
        int value2 = (Integer) integer2;
        String value3 = this.signatureConstant.getValue();
        String value4 = remapSignature(value3, value, value2, hashMap, this);
        if (!value3.equals(value4)) {
            this.signatureConstant.setValue(value4);
        }
    }

    public GenericTree getSignatureTree() throws ZKMProcessingException {
        return parseSignatureTree(this.signatureConstant.getValue(), this);
    }
}
