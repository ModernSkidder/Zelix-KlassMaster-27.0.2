package com.zelix.klassmaster.changelog;

public class MethodNameAndArgs implements Comparable {
    private static final String UNKNOWN_ARGS = "unknown";
    public String cachedDescription;
    public String methodName;
    public String[] argumentTypes;

    public MethodNameAndArgs(String text, String[] strings) {
        this.methodName = text;
        this.argumentTypes = strings;
    }

    public String getMethodName() {
        return this.methodName;
    }

    @Override
    public int compareTo(Object methodNameAndArgs) {
        return this.compareByDescription((MethodNameAndArgs) methodNameAndArgs);
    }

    public int compareByDescription(MethodNameAndArgs methodNameAndArgs1) {
        return this.getDescription().compareTo(methodNameAndArgs1.getDescription());
    }

    public String[] getArgumentTypes() {
        return this.argumentTypes;
    }

    public String getDescription() {
        if (this.cachedDescription == null) {
            StringBuffer stringBuffer = new StringBuffer();
            stringBuffer.append(this.methodName + "(");
            if (this.argumentTypes != null) {
                int index = 0;
                int index2 = 0;

                for (String[] strings = this.argumentTypes; index2 < strings.length; strings = this.argumentTypes) {
                    stringBuffer.append(this.argumentTypes[index]);
                    if (index < this.argumentTypes.length - 1) {
                        stringBuffer.append(",");
                    }

                    index2 = ++index;
                }
            } else {
                stringBuffer.append(UNKNOWN_ARGS);
            }

            stringBuffer.append(")");
            this.cachedDescription = stringBuffer.toString();
        }

        return this.cachedDescription;
    }
}
