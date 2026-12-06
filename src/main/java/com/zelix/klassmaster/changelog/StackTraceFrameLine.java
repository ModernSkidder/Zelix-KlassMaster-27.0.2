package com.zelix.klassmaster.changelog;

import com.zelix.klassmaster.classfile.constpool.ConstantPoolEntry;
import com.zelix.klassmaster.util.MutableInt;
import com.zelix.klassmaster.util.ZKMAssert;

import java.util.StringTokenizer;

public class StackTraceFrameLine implements StackTraceLineInfo {
    public String methodName;
    public MutableInt lineNumber;
    public String className;
    public String methodDescriptor;
    public String errorMessage;
    public String modulePrefix;
    public String leadingText = "";
    public boolean parsed = true;
    public String locationPrefix = "";
    public String locationSuffix = "";
    public String lineText;

    public StackTraceFrameLine(String text) {
        this.lineText = text.trim();
        int index = this.findAtIndex();
        if (index > -1) {
            this.leadingText = this.lineText.substring(0, index);
            String text2 = this.lineText.substring(index + "at ".length()).trim();
            int index2 = text2.indexOf("(");
            if (index2 > -1) {
                if (this.parseQualifiedMethodName(text2.substring(0, index2).trim())) {
                    this.parseLocation(text2.substring(index2));
                } else {
                    this.parsed = false;
                }
            } else {
                this.parsed = this.parseQualifiedMethodName(text2.trim());
            }
        } else {
            this.parsed = false;
        }
    }

    public String getMethodName() {
        return this.methodName;
    }

    public boolean parseQualifiedMethodName(String text) {
        String text2 = text;
        int index = text2.indexOf("/");
        if (index > -1) {
            ZKMAssert.assertTrue(index > 0 && index < text2.length() - 2, new String[]{"Invalid stack trace line '" + text2 + "' : " + index + " : '" + text2 + "'"});
            this.modulePrefix = text2.substring(index);
            text2 = text2.substring(index + 1);
        }

        StringTokenizer stringTokenizer = new StringTokenizer(text2, ".");
        int index2 = stringTokenizer.countTokens();
        if (index2 > 1) {
            int bc = 0;
            StringBuilder stringBuilder = new StringBuilder();

            while (stringTokenizer.hasMoreTokens()) {
                String text3 = stringTokenizer.nextToken();
                if (bc == 0) {
                    stringBuilder.append(text3);
                } else if (bc == index2 - 1) {
                    this.methodName = text3.trim();
                    int bd = this.methodName.indexOf(" ");
                    if (bd > -1) {
                        this.methodName = this.methodName.substring(0, bd);
                    }
                } else {
                    stringBuilder.append("." + text3);
                }

                bc++;
            }

            this.className = stringBuilder.toString();
            this.className = this.className.replace('/', '.');
            return true;
        }
        return false;
    }

    @Override
    public String getClassName() {
        return this.className != null ? this.className.replace('/', '.') : null;
    }

    @Override
    public boolean hasLineNumber() {
        return this.lineNumber != null;
    }

    @Override
    public String getLineText() {
        return this.lineText;
    }

    public boolean hasError() {
        return this.errorMessage != null;
    }

    public void parseLocation(String text) {
        if (text.length() >= 2) {
            String text2 = text;
            int index = text2.indexOf("(", 1);
            int count = text2.indexOf(")");
            if (index > count) {
                String text3 = text2.substring(0, index).trim();
                if (ConstantPoolEntry.isValidMethodDescriptor(text3)) {
                    this.methodDescriptor = text3;
                    text2 = text2.substring(index);
                }
            }

            int be = text2.indexOf(":");
            int bc = text2.lastIndexOf(")");
            if (be > -1) {
                if (bc > -1) {
                    if (bc > be) {
                        String number = text2.substring(be + 1, bc).trim();

                        try {
                            int bd = Integer.parseInt(number);
                            this.lineNumber = new MutableInt(bd);
                            this.locationPrefix = text2.substring(0, be + 1);
                            this.locationSuffix = text2.substring(bc);
                        } catch (NumberFormatException numberFormatException) {
                            this.locationPrefix = text2;
                        }
                    } else {
                        this.locationPrefix = text2;
                    }
                } else {
                    this.locationPrefix = text2;
                }
            } else {
                this.locationPrefix = text2;
            }
        }
    }

    public String getErrorMessage() {
        return this.errorMessage;
    }

    public void setErrorMessage(String text) {
        this.errorMessage = text;
    }

    public int findAtIndex() {
        boolean flag = false;
        int value = -1;
        int index = -1;

        while (!flag && (index = this.lineText.indexOf("at ", index + 1)) > -1) {
            if (index <= 0) {
                value = 0;
                break;
            }

            switch (this.lineText.charAt(index - 1)) {
                case '\t':
                case ' ':
                    flag = true;
                    value = index;
            }
        }

        return value;
    }

    @Override
    public boolean isValidFrame() {
        return this.parsed && this.errorMessage == null;
    }

    public String getMethodDescriptor() {
        return this.methodDescriptor;
    }

    @Override
    public int getLineNumber(Object context, Object context2) {
        return this.lineNumber != null ? this.lineNumber.getValue() : -1;
    }
}
