package com.zelix.klassmaster.xml;

import com.zelix.klassmaster.classfile.ProgramClass;
import com.zelix.klassmaster.classfile.hierarchy.ClassHierarchyNode;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.Map;
import java.util.StringTokenizer;

public class ResourceClassRefScanner {
    static {
        try {
            staticInit();
        } catch (Exception exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    public ResourceClassRefScanner(BufferedReader bufferedReader, String text, Map map1) throws IOException {
        String text2;
        while ((text2 = bufferedReader.readLine()) != null) {
            int index = text2.indexOf(35);
            if (index > -1) {
                text2 = text2.substring(0, index);
            }

            StringTokenizer stringTokenizer = new StringTokenizer(text2, " []{},");

            while (stringTokenizer.hasMoreTokens()) {
                ProgramClass programClass1 = ClassHierarchyNode.findProgramClass(ZKMUtils.dotsToSlashes(stringTokenizer.nextToken()));
                if (programClass1 != null) {
                    map1.put(programClass1, "Referenced in '" + text + "'");
                }
            }
        }
    }

    private static void staticInit() {}
}
