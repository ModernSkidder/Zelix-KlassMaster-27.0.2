package com.zelix.klassmaster.archive;

import com.zelix.klassmaster.classfile.MethodInfo;
import com.zelix.klassmaster.classfile.MethodSignature;
import com.zelix.klassmaster.classfile.ProgramClass;
import com.zelix.klassmaster.classfile.hierarchy.ClassHierarchyNode;
import com.zelix.klassmaster.config.HiddenOptionFlags;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.log.MessageReporter;
import com.zelix.klassmaster.util.*;
import com.zelix.klassmaster.xml.ResourcePathTranslator;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Enumeration;
import java.util.Map;
import java.util.StringTokenizer;

public class ManifestHandler extends AbstractManifestProcessor {
    public static final MethodSignature PREMAIN_WITH_INSTRUMENTATION = new MethodSignature("premain(Ljava/lang/String;Ljava/lang/instrument/Instrumentation;)V");
    public static final MethodSignature PREMAIN = new MethodSignature("premain(Ljava/lang/String;)V");
    public static final MethodSignature AGENTMAIN_WITH_INSTRUMENTATION = new MethodSignature(
            "agentmain(Ljava/lang/String;Ljava/lang/instrument/Instrumentation;)V"
    );
    public static final MethodSignature AGENTMAIN = new MethodSignature("agentmain(Ljava/lang/String;)V");

    public ManifestHandler(BufferedReader bufferedReader) throws ZKMException, IOException {
        super(bufferedReader);
    }

    public static String translateMidletValue(String text, String text2, EnumerableMap enumerableMap,
            EnumerableMap enumerableMap1) {
        String text3 = text + ":" + " ";
        StringBuilder stringBuilder = new StringBuilder();
        StringTokenizer stringTokenizer = new StringTokenizer(text2, ",", true);
        int index = 0;

        while (stringTokenizer.hasMoreTokens()) {
            String text4 = stringTokenizer.nextToken();
            if (text4.equals(",")) {
                index++;
            } else {
                switch (index) {
                    case 0:
                        break;
                    case 1:
                        String text5 = ResourcePathTranslator.renameResourceParentPath(text4, enumerableMap);
                        if (!text4.trim().equals(text5)) {
                            stringBuilder.append(" " + text5);
                            continue;
                        }
                        break;
                    case 2:
                        String text6 = AbstractManifestProcessor.translateName(text4, enumerableMap1);
                        if (!text4.trim().equals(text6)) {
                            stringBuilder.append(" " + text6);
                            continue;
                        }
                        break;
                    default:
                        ZKMAssert.assertTrue(false, new String[]{"'" + text + "' has invalid value '" + text2 + "' : " + index});
                }
            }

            stringBuilder.append(text4);
        }

        return text3 + stringBuilder.toString();
    }

    public void addAgentEntryMethod(String text, String text2, MethodSignature methodSignature1,
            ProgramClass programClass1, Map map1, Map map2) {
        MethodInfo methodInfo1 = programClass1.findMethodBySignature(methodSignature1);
        if (methodInfo1 != null) {
            map1.put(methodInfo1, "MANIFEST.MF " + text + text2);
            map2.put(methodInfo1, "MANIFEST.MF " + text + text2);
        }
    }

    @Override
    public String normalizeHeaderName(String text) {
        if (text.equalsIgnoreCase("Manifest-Version")) {
            return "Manifest-Version";
        } else if (text.equalsIgnoreCase("Class-Path")) {
            return "Class-Path";
        } else if (text.equalsIgnoreCase("Rsrc-Class-Path")) {
            return "Rsrc-Class-Path";
        } else if (text.equalsIgnoreCase("Main-Class")) {
            return "Main-Class";
        } else if (text.equalsIgnoreCase("Rsrc-Main-Class")) {
            return "Rsrc-Main-Class";
        } else if (text.equalsIgnoreCase("Start-Class:")) {
            return "Start-Class:";
        } else if (text.equalsIgnoreCase("Premain-Class:")) {
            return "Premain-Class:";
        } else if (text.equalsIgnoreCase("Agent-Class:")) {
            return "Agent-Class:";
        } else if (text.equalsIgnoreCase("Launcher-Agent-Class:")) {
            return "Launcher-Agent-Class:";
        } else if (text.equalsIgnoreCase("Sealed")) {
            return "Sealed";
        } else if (text.equalsIgnoreCase("Signature-Version")) {
            return "Signature-Version";
        } else if (text.equalsIgnoreCase("MicroEdition-Profile")) {
            return "MicroEdition-Profile";
        } else if (text.equalsIgnoreCase("MicroEdition-Configuration")) {
            return "MicroEdition-Configuration";
        } else if (text.equalsIgnoreCase("JavaFX-Application-Class")) {
            return "JavaFX-Application-Class";
        } else if (text.equalsIgnoreCase("JavaFX-Preloader-Class")) {
            return "JavaFX-Preloader-Class";
        } else if (text.equalsIgnoreCase("JavaFX-Fallback-Class")) {
            return "JavaFX-Fallback-Class";
        } else {
            return text.equalsIgnoreCase("JavaFX-Class-Path") ? "JavaFX-Class-Path" : text;
        }
    }

    public boolean isCldc10() throws ZKMException {
        String unwrappedHeaderValue = this.getUnwrappedHeaderValue("MicroEdition-Configuration");
        if (unwrappedHeaderValue == null) {
            return false;
        }
        int index = unwrappedHeaderValue.indexOf("-");
        if (index > -1 && index < unwrappedHeaderValue.length() - 1) {
            String text = unwrappedHeaderValue.substring(index + 1);
            return text.startsWith("1.0");
        }
        throw new ZKMException("Invalid MicroEdition-Configuration '" + unwrappedHeaderValue + "' in manifest");
    }

    public String translateMidletAttribute(String text, EnumerableMap enumerableMap, EnumerableMap enumerableMap1) {
        String unwrappedHeaderValue = this.getUnwrappedHeaderValue(text);
        return this.wrapManifestLine(translateMidletValue(text, unwrappedHeaderValue, enumerableMap, enumerableMap1));
    }

    public void collectEntryPointClasses(String text, Map map1, Map map2, Map map3) {
        String text2 = " in '" + text + "'";
        Enumeration enumeration = super.headers.keys();

        while (enumeration.hasMoreElements()) {
            String text3 = (String) enumeration.nextElement();
            if (text3.equals("Main-Class")
                    || text3.equals("Rsrc-Main-Class")
                    || text3.equals("Start-Class:")
                    || text3.equals("Premain-Class:")
                    || text3.equals("Agent-Class:")
                    || text3.equals("Launcher-Agent-Class:")
                    || text3.equals("JavaFX-Application-Class")
                    || text3.equals("JavaFX-Preloader-Class")
                    || text3.equals("JavaFX-Fallback-Class")) {
                String unwrappedHeaderValue = this.getUnwrappedHeaderValue(text3);
                String text4 = ZKMUtils.dotsToSlashes(unwrappedHeaderValue);
                ProgramClass programClass1 = ClassHierarchyNode.findProgramClass(text4);
                if (programClass1 != null) {
                    map1.put(programClass1, "MANIFEST.MF " + text3 + text2);
                    switch (text3) {
                        case "Main-Class":
                        case "Rsrc-Main-Class":
                        case "Start-Class:":
                            MethodInfo methodInfo1 = programClass1.findMethodBySignature(MethodSignature.MAIN_METHOD);
                            if (methodInfo1 != null) {
                                map2.put(methodInfo1, "MANIFEST.MF " + text3 + text2);
                                if (HiddenOptionFlags.FIX_MANIFEST_MAIN_METHODS) {
                                    map3.put(methodInfo1, "MANIFEST.MF " + text3 + text2);
                                }
                            }
                            break;
                        case "Premain-Class:":
                        case "Agent-Class:":
                        case "Launcher-Agent-Class:":
                            this.addAgentEntryMethod(text3, text2, PREMAIN_WITH_INSTRUMENTATION, programClass1, map2, map3);
                            this.addAgentEntryMethod(text3, text2, PREMAIN, programClass1, map2, map3);
                            this.addAgentEntryMethod(text3, text2, AGENTMAIN_WITH_INSTRUMENTATION, programClass1, map2, map3);
                            this.addAgentEntryMethod(text3, text2, AGENTMAIN, programClass1, map2, map3);
                        case "JavaFX-Application-Class":
                        case "JavaFX-Preloader-Class":
                        case "JavaFX-Fallback-Class":
                    }
                }
            } else if (text3.startsWith("MIDlet-") && NumericStringUtil.isInteger(text3.substring("MIDlet-".length()))) {
                String unwrappedHeaderValue2 = this.getUnwrappedHeaderValue(text3);
                StringTokenizer stringTokenizer1 = new StringTokenizer(unwrappedHeaderValue2, ",", true);
                int index = 0;

                while (stringTokenizer1.hasMoreTokens()) {
                    String text5 = stringTokenizer1.nextToken().trim();
                    if (text5.equals(",")) {
                        index++;
                    } else {
                        switch (index) {
                            case 0:
                            case 1:
                                break;
                            case 2:
                                String text6 = ZKMUtils.dotsToSlashes(text5);
                                ProgramClass programClass3 = ClassHierarchyNode.findProgramClass(text6);
                                if (programClass3 != null) {
                                    map1.put(programClass3, "MANIFEST.MF " + text3 + text2);
                                }
                                break;
                            default:
                                String[] strings = new String[]{"'" + text3 + "' has invalid value '" + unwrappedHeaderValue2 + "' : " + index};
                                ZKMAssert.assertTrue(false, strings);
                        }
                    }
                }
            } else if (!text3.equals("Signature-Version")) {
                String unwrappedHeaderValue3 = this.getUnwrappedHeaderValue(text3);
                StringTokenizer stringTokenizer = new StringTokenizer(unwrappedHeaderValue3, " ,;", true);

                while (stringTokenizer.hasMoreTokens()) {
                    String text7 = stringTokenizer.nextToken();
                    if (text7.length() >= 3 && text7.indexOf(".") > -1 && text7.indexOf("/") == -1) {
                        int index2 = text7.indexOf(".");
                        if (index2 > 0 && index2 < text7.length() - 1) {
                            String text8 = ".";
                            if (AbstractManifestProcessor.isDottedIdentifier(text7, text8)) {
                                String text9 = ZKMUtils.dotsToSlashes(text7);
                                if (!text9.endsWith(";")
                                        && text9.indexOf("[") == -1
                                        && text9.indexOf(".") == -1
                                        && text9.indexOf("<") == -1
                                        && text9.indexOf(">") == -1) {
                                    ProgramClass programClass2 = ClassHierarchyNode.findProgramClass(text9);
                                    if (programClass2 != null) {
                                        map1.put(programClass2, "MANIFEST.MF " + text3 + text2);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    @Override
    public void writeSection(PrintWriter printWriter, EnumerableMap enumerableMap, EnumerableMap enumerableMap1,
            Object context, String text, boolean flag, MessageReporter messageReporter1) throws IOException {
        Enumeration enumeration = super.headers.keys();

        while (enumeration.hasMoreElements()) {
            String text2 = (String) enumeration.nextElement();
            if (text2.equals("Main-Class")
                    || text2.equals("Rsrc-Main-Class")
                    || text2.equals("Start-Class:")
                    || text2.equals("JavaFX-Application-Class")
                    || text2.equals("JavaFX-Preloader-Class")
                    || text2.equals("JavaFX-Fallback-Class")
                    || text2.equals("Premain-Class:")
                    || text2.equals("Agent-Class:")
                    || text2.equals("Launcher-Agent-Class:")) {
                String unwrappedHeaderValue = this.getUnwrappedHeaderValue(text2);
                printWriter.println(this.wrapManifestLine(text2 + ":" + " " + AbstractManifestProcessor.translateName(unwrappedHeaderValue, enumerableMap1)));
            } else if (text2.equals("Manifest-Version") || text2.equals("Sealed")) {
                String rawHeaderValue = this.getRawHeaderValue(text2);
                printWriter.println(text2 + ":" + " " + rawHeaderValue);
            } else if (text2.equals("MIDlet-Icon")) {
                printWriter.println(
                        this.wrapManifestLine(
                                text2 + ":" + " " + ResourcePathTranslator.renameResourceParentPath(this.getUnwrappedHeaderValue(text2), enumerableMap)
                        )
                );
            } else if (text2.startsWith("MIDlet-") && NumericStringUtil.isInteger(text2.substring("MIDlet-".length()))) {
                printWriter.println(this.translateMidletAttribute(text2, enumerableMap, enumerableMap1));
            } else if (!text2.equals("Signature-Version")) {
                if (!text2.equals("Bundle-SymbolicName")
                        && !text2.equals("Require-Bundle")
                        && !text2.equals("Fragment-Host")
                        && !text2.equals("Class-Path")
                        && !text2.equals("Rsrc-Class-Path")
                        && !text2.equals("JavaFX-Class-Path")) {
                    BooleanFlag booleanFlag = new BooleanFlag();
                    String message = this.translateClassListAttribute(text2, enumerableMap, enumerableMap1, booleanFlag, text, flag, messageReporter1);
                    if (!booleanFlag.getValue() || HiddenOptionFlags.KEEP_UNCHANGED_MANIFEST_ENTRIES) {
                        printWriter.println(message);
                    }
                } else {
                    String message2 = this.wrapManifestLine(text2 + ":" + " " + this.getUnwrappedHeaderValue(text2));
                    printWriter.println(message2);
                }
            }
        }

        printWriter.println();
    }

    public boolean hasMicroEditionConfiguration() {
        return this.getUnwrappedHeaderValue("MicroEdition-Configuration") != null;
    }
}
