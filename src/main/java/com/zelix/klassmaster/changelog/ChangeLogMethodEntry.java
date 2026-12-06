package com.zelix.klassmaster.changelog;

import com.zelix.ZKMChangeLog;

public class ChangeLogMethodEntry {
    public final ZKMChangeLog changeLog;
    public String returnType;
    public String methodName;
    public String[] argumentTypes;

    public ChangeLogMethodEntry(ZKMChangeLog zKMChangeLog, String text, String text2, String[] strings) {
        this.changeLog = zKMChangeLog;
        this.returnType = text;
        this.methodName = text2;
        this.argumentTypes = strings;
    }

    public String getSignatureString() {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(this.returnType);
        stringBuilder.append(' ');
        stringBuilder.append(this.methodName);
        stringBuilder.append('(');
        int index = 0;
        int index2 = 0;

        for (String[] strings = this.argumentTypes; index2 < strings.length; strings = this.argumentTypes) {
            stringBuilder.append(this.argumentTypes[index]);
            if (index < this.argumentTypes.length - 1) {
                stringBuilder.append(",");
            }

            index2 = ++index;
        }

        stringBuilder.append(')');
        return stringBuilder.toString();
    }
}
