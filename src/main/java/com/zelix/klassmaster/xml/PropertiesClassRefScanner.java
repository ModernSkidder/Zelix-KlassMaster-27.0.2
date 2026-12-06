package com.zelix.klassmaster.xml;

import com.zelix.klassmaster.classfile.ProgramClass;
import com.zelix.klassmaster.classfile.hierarchy.ClassHierarchyNode;
import com.zelix.klassmaster.util.ZKMStringUtils;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.Map;
import java.util.StringTokenizer;

public class PropertiesClassRefScanner {
    public PropertiesClassRefScanner(BufferedReader bufferedReader, String text, Map map1) throws IOException {
        String text2;
        while ((text2 = bufferedReader.readLine()) != null) {
            int index = ZKMStringUtils.skipWhitespace(text2, 0);
            String text3;
            if (index > 0) {
                text3 = text2.substring(index);
            } else {
                text3 = text2;
            }

            if (!text3.isEmpty() && text3.charAt(0) != '#' && text3.charAt(0) != '!') {
                boolean flag = false;
                StringTokenizer stringTokenizer = new StringTokenizer(text3, " \t=:\\!#", true);

                while (stringTokenizer.hasMoreTokens()) {
                    String text4 = stringTokenizer.nextToken();
                    if (text4.length() == 1) {
                        if (text4.equals(":") || text4.equals("=")) {
                            flag = true;
                        }
                    } else if (flag) {
                        String text5 = ZKMUtils.dotsToSlashes(text4);
                        if (!text5.endsWith(";")
                                && text5.indexOf("[") == -1
                                && text5.indexOf(".") == -1
                                && text5.indexOf("<") == -1
                                && text5.indexOf(">") == -1) {
                            ProgramClass programClass1 = ClassHierarchyNode.findProgramClass(text5);
                            if (programClass1 != null) {
                                map1.put(programClass1, "Referenced in '" + text + "'");
                            }
                        }
                    }
                }
            }
        }
    }
}
