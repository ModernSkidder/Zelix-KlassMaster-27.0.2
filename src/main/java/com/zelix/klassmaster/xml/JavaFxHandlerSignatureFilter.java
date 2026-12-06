package com.zelix.klassmaster.xml;

import com.zelix.klassmaster.classfile.constpool.ConstantPoolEntry;
import com.zelix.klassmaster.classfile.hierarchy.ClassMemberLookup;
import com.zelix.klassmaster.exceptions.ClassFileLoadException;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.log.MessageReporter;

import java.io.IOException;
import java.util.List;

public class JavaFxHandlerSignatureFilter implements DescriptorMatcher {
    public final ClassMemberLookup classMemberLookup;
    public final MessageReporter messageReporter;

    public JavaFxHandlerSignatureFilter(ClassMemberLookup classMemberLookup1, MessageReporter messageReporter1) {
        this.classMemberLookup = classMemberLookup1;
        this.messageReporter = messageReporter1;
    }

    @Override
    public boolean matchesDescriptor(String text) throws ZKMException, IOException {
        List list1 = ConstantPoolEntry.getParameterTypes(text);
        int count = list1.size();
        if (count == 0) {
            return true;
        }

        if (count == 1) {
            String text2 = (String) list1.get(0);
            if (text2.charAt(0) == '[') {
                return false;
            }

            if (text2.charAt(0) != 'L' || text2.charAt(text2.length() - 1) != ';') {
                return false;
            }

            String text3 = text2.substring(1, text2.length() - 1);

            try {
                if (!text3.equals("javafx/event/Event")
                        && !this.classMemberLookup.isSubclass(text3, "javafx/event/Event")
                        && !text3.equals("javafx/collections/ListChangeListener")
                        && !this.classMemberLookup.implementsInterface(text3, "javafx/collections/ListChangeListener")
                        && !text3.equals("javafx/collections/MapChangeListener")
                        && !this.classMemberLookup.implementsInterface(text3, "javafx/collections/MapChangeListener")
                        && !text3.equals("javafx/collections/SetChangeListener")
                        && !this.classMemberLookup.implementsInterface(text3, "javafx/collections/SetChangeListener")) {
                    return false;
                }

                return true;
            } catch (ClassFileLoadException classFileLoadException1) {
                this.messageReporter.reportFatalError("FATAL ERROR:", classFileLoadException1.getMessage());
            }
        } else if (count == 3) {
            String text4 = (String) list1.get(0);
            if (text4.charAt(0) == '[') {
                return false;
            }

            if (!((String) list1.get(1)).equals(list1.get(2))) {
                return false;
            }

            if (text4.charAt(0) != 'L' || text4.charAt(text4.length() - 1) != ';') {
                return false;
            }

            String text5 = text4.substring(1, text4.length() - 1);

            try {
                if (!text5.equals("javafx/beans/value/ObservableValue")
                        && !this.classMemberLookup.implementsInterface(text5, "javafx/beans/value/ObservableValue")) {
                    return false;
                }

                return true;
            } catch (ClassFileLoadException classFileLoadException) {
                this.messageReporter.reportFatalError("FATAL ERROR:", classFileLoadException.getMessage());
            }
        }

        return false;
    }
}
