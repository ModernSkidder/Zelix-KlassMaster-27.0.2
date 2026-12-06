package com.zelix.klassmaster.changelog;

public class NewNameMapping {
    static {
        try {
            staticInit();
        } catch (Exception exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    public final String newName;
    public final String newParameterTypes;
    public final String parameterChangeData;
    public final boolean signatureChanged;
    public final boolean parametersObfuscated;
    private final boolean manufactured;
    public String paramChangeNodeData;

    public NewNameMapping(String text, String text2, boolean parametersObfuscated, String text3, String text4,
            boolean signatureChanged, boolean manufactured) {
        this.newName = text;
        this.newParameterTypes = text2;
        this.parameterChangeData = text3;
        this.signatureChanged = signatureChanged;
        this.paramChangeNodeData = text4;
        this.parametersObfuscated = parametersObfuscated;
        this.manufactured = manufactured;
    }

    public NewNameMapping(String text) {
        this(text, "", false, null, null, false, false);
    }

    public NewNameMapping(String text, String text2) {
        this(text, text2, false, null, null, false, false);
    }

    private static void staticInit() {}

    public String getEffectiveParameterTypes() {
        return this.parametersObfuscated ? "java.lang.Object[]" : this.newParameterTypes;
    }

    public boolean hasParamChangeNodeData() {
        return this.paramChangeNodeData != null;
    }

    public boolean isSignatureChanged() {
        return this.signatureChanged;
    }

    public String getParamChangeNodeData() {
        return this.paramChangeNodeData;
    }

    public String getParameterChangeData() {
        return this.parameterChangeData;
    }

    @Override
    public boolean equals(Object newNameMapping) {
        if (newNameMapping == null) {
            return false;
        }

        boolean flag;
        if (newNameMapping instanceof NewNameMapping) {
            NewNameMapping newNameMapping1 = (NewNameMapping) newNameMapping;
            if (this.newName.equals(newNameMapping1.newName) && this.newParameterTypes.equals(newNameMapping1.newParameterTypes)) {
                if ((this.parameterChangeData == null || newNameMapping1.parameterChangeData != null)
                        && (this.parameterChangeData != null || newNameMapping1.parameterChangeData == null)
                        && (
                        this.parameterChangeData == null
                                || newNameMapping1.parameterChangeData == null
                                || this.parameterChangeData.equals(newNameMapping1.parameterChangeData)
                )) {
                    flag = this.parametersObfuscated == newNameMapping1.parametersObfuscated;
                } else {
                    flag = false;
                }
            } else {
                flag = false;
            }
        } else {
            flag = false;
        }

        return flag;
    }

    public boolean isParametersObfuscated() {
        return this.parametersObfuscated;
    }

    @Override
    public int hashCode() {
        int value = this.newName.hashCode() ^ this.newParameterTypes.hashCode();
        if (this.parameterChangeData != null) {
            value ^= this.parameterChangeData.hashCode();
        }

        if (this.parametersObfuscated) {
            value ^= "[Ljava/lang/Object;".hashCode();
        }

        return value;
    }

    public boolean hasParameterChangeData() {
        return this.parameterChangeData != null;
    }

    public final String getNameWithParameters() {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(this.newName);
        if (this.hasParameterChangeData() || this.newParameterTypes != null && this.newParameterTypes.length() > 0) {
            stringBuilder.append('(');
            stringBuilder.append(this.newParameterTypes);
            stringBuilder.append(")");
        }

        return stringBuilder.toString();
    }

    public String getNewParameterTypes() {
        return this.newParameterTypes;
    }

    public String getNewName() {
        return this.newName;
    }
}
