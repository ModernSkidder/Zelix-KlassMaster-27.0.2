package com.zelix.klassmaster.changelog;

import com.zelix.klassmaster.classfile.constpool.ConstantPoolEntry;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.util.ObservableHolder;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.IOException;

public class ChangeLogMemberEntry implements Comparable {
    static {
        try {
            staticInit();
        } catch (Exception exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    public final String className;
    public String fieldName;
    public String fieldDescriptor;
    public String setterMethodName;
    public String getterMethodName;
    public String altGetterMethodName;
    public boolean alternateVariant;
    public String packageName;
    public String fieldTypeName;
    public String newClassName;
    public String newFieldName;
    public String newSetterMethodName;
    public String newGetterMethodName;
    public String newAltGetterMethodName;

    public ChangeLogMemberEntry(String text, String text2, String text3, String text4, String text5, String text6,
            boolean alternateVariant, String text7, ChangeLogMapping changeLogMapping1, String text8,
            ObservableHolder observableHolder) throws ZKMException, IOException {
        observableHolder.clearValue();
        this.className = text;
        this.fieldName = text2;
        this.fieldDescriptor = text3;
        this.setterMethodName = text4;
        this.getterMethodName = text5;
        this.altGetterMethodName = text6;
        this.alternateVariant = alternateVariant;
        this.packageName = text7;
        if (text3 != null) {
            this.fieldTypeName = ConstantPoolEntry.descriptorToJavaType(text3);
        }

        if (changeLogMapping1.hasClassMapping(text)) {
            this.newClassName = changeLogMapping1.getNewClassName(text);
            if (this.newClassName == null) {
                this.newClassName = text;
            }
        } else {
            observableHolder.setValue("Class '" + text + "' appears in a '" + text8 + "' line but it is not present in the main body of the change log.");
        }

        if (text2 != null) {
            if (changeLogMapping1.containsFieldMapping(text, text2, this.fieldTypeName)) {
                this.newFieldName = changeLogMapping1.getNewFieldName(text, text2, this.fieldTypeName);
                if (this.newFieldName == null) {
                    this.newFieldName = text2;
                }
            }

            if (text4 != null) {
                String[] strings = new String[]{this.fieldTypeName};
                if (changeLogMapping1.containsMethodMapping(text, text4, strings, "void")) {
                    this.newSetterMethodName = changeLogMapping1.getNewMethodName(text, text4, strings, "void");
                    if (this.newSetterMethodName == null) {
                        this.newSetterMethodName = text4;
                    }
                } else {
                    observableHolder.setValue(
                            "Method 'void "
                                    + text4
                                    + '('
                                    + this.fieldTypeName
                                    + ")' in class '"
                                    + text
                                    + "' appears in a '"
                                    + text8
                                    + "' line but it is not present in the main body of the change log. (1)"
                    );
                }
            }

            String[] strings1 = new String[0];
            if (text5 != null) {
                if (changeLogMapping1.containsMethodMapping(text, text5, strings1, this.fieldTypeName)) {
                    this.newGetterMethodName = changeLogMapping1.getNewMethodName(text, text5, strings1, this.fieldTypeName);
                    if (this.newGetterMethodName == null) {
                        this.newGetterMethodName = text5;
                    }
                } else {
                    observableHolder.setValue(
                            "Method '"
                                    + this.fieldTypeName
                                    + " "
                                    + text5
                                    + "()' in class '"
                                    + text
                                    + "' appears in a '"
                                    + text8
                                    + "' line but it is not present in the main body of the change log. (2)"
                    );
                }
            }

            if (text6 != null) {
                if (changeLogMapping1.containsMethodMapping(text, text6, strings1, this.fieldTypeName)) {
                    this.newAltGetterMethodName = changeLogMapping1.getNewMethodName(text, text6, strings1, this.fieldTypeName);
                    if (this.newAltGetterMethodName == null) {
                        this.newAltGetterMethodName = text6;
                    }
                } else {
                    observableHolder.setValue(
                            "Method '"
                                    + this.fieldTypeName
                                    + " "
                                    + text6
                                    + "()' in class '"
                                    + text
                                    + "' appears in a '"
                                    + text8
                                    + "' line but it is not present in the main body of the change log. (3)"
                    );
                }
            }
        }
    }

    private static void staticInit() {}

    public boolean hasIncompleteMapping() {
        return this.newFieldName != null && this.setterMethodName == null
                || this.newSetterMethodName != null && this.getterMethodName == null
                || this.newGetterMethodName != null && this.altGetterMethodName == null
                || this.newAltGetterMethodName != null;
    }

    @Override
    public boolean equals(Object changeLogMemberEntry) {
        if (!(changeLogMemberEntry instanceof ChangeLogMemberEntry)) {
            return false;
        }

        ChangeLogMemberEntry changeLogMemberEntry1 = (ChangeLogMemberEntry) changeLogMemberEntry;
        return this.className.equals(changeLogMemberEntry1.className)
                && (
                this.fieldName == null && changeLogMemberEntry1.fieldName == null && this == changeLogMemberEntry
                        || this.fieldName != null && changeLogMemberEntry1.fieldName != null && this.fieldName.equals(changeLogMemberEntry1.fieldName)
        );
    }

    public String getInternalClassName() {
        return ZKMUtils.dotsToSlashes(this.className);
    }

    public String getNewFieldName() {
        return this.newFieldName;
    }

    public String getFieldTypeName() {
        return this.fieldTypeName;
    }

    public String getNewAltGetterMethodName() {
        return this.newAltGetterMethodName;
    }

    public void setNewAltGetterMethodName(String text) {
        this.newAltGetterMethodName = text;
    }

    public String getClassName() {
        return this.className;
    }

    public int compareEntries(ChangeLogMemberEntry changeLogMemberEntry1) {
        if (this.className.equals(changeLogMemberEntry1.className)) {
            if (this.fieldName != null) {
                return changeLogMemberEntry1.fieldName != null ? this.fieldName.compareTo(changeLogMemberEntry1.fieldName) : -1;
            }
            return changeLogMemberEntry1.fieldName != null ? 1 : 0;
        }
        return this.className.compareTo(changeLogMemberEntry1.className);
    }

    public String getFieldName() {
        return this.fieldName;
    }

    public String getSetterMethodName() {
        return this.setterMethodName;
    }

    public void setSetterMethodName(String text) {
        this.setterMethodName = text;
    }

    public boolean isTraceBackEntry() {
        return this.packageName == null;
    }

    public boolean isAlternateVariant() {
        return this.alternateVariant;
    }

    public void setAlternateVariant(boolean alternateVariant) {
        this.alternateVariant = alternateVariant;
    }

    public String getAltGetterMethodName() {
        return this.altGetterMethodName;
    }

    public void setAltGetterMethodName(String text) {
        this.altGetterMethodName = text;
    }

    public String getNewSetterMethodName() {
        return this.newSetterMethodName;
    }

    public void setNewSetterMethodName(String text) {
        this.newSetterMethodName = text;
    }

    public String getNewGetterMethodName() {
        return this.newGetterMethodName;
    }

    public void setNewGetterMethodName(String text) {
        this.newGetterMethodName = text;
    }

    public boolean hasNoField() {
        return this.fieldName == null;
    }

    public String getArrayElementClassName() {
        return this.fieldDescriptor.substring(2, this.fieldDescriptor.length() - 1);
    }

    public String getNewClassName() {
        return this.newClassName;
    }

    @Override
    public int hashCode() {
        return this.fieldName != null ? this.className.hashCode() ^ this.fieldName.hashCode() : System.identityHashCode(this);
    }

    @Override
    public int compareTo(Object changeLogMemberEntry) {
        return this.compareEntries((ChangeLogMemberEntry) changeLogMemberEntry);
    }

    public boolean hasCustomReferenceType() {
        return this.fieldDescriptor != null && this.fieldDescriptor.endsWith(";") && !this.fieldDescriptor.endsWith("Ljava/lang/String;");
    }

    public boolean hasSetterMethod() {
        return this.setterMethodName != null;
    }

    public String getGetterMethodName() {
        return this.getterMethodName;
    }

    public void setGetterMethodName(String text) {
        this.getterMethodName = text;
    }

    public String getFieldDescriptor() {
        return this.fieldDescriptor;
    }
}
