package com.zelix.klassmaster.obfuscator.parameters;

public class AddedParameter {
    public static final AddedParameter[] EMPTY_ARRAY = new AddedParameter[0];
    public final char typeChar;
    private final int index;

    public AddedParameter(int index, char typeChar) {
        this.index = index;
        this.typeChar = typeChar;
    }

    public int getIndex() {
        return this.index;
    }

    @Override
    public boolean equals(Object addedParameter) {
        boolean predicateFlagClear = OpaquePredicateBase.isPredicateFlagClear();
        int value = ((addedParameter instanceof AddedParameter) ? 1 : 0);
        if (!predicateFlagClear) {
            if ((value != 0)) {
                AddedParameter addedParameter1 = (AddedParameter) addedParameter;
                value = this.index;
                AddedParameter addedParameter2 = addedParameter1;
                if (!predicateFlagClear) {
                    if (this.index != addedParameter1.index) {
                        return false;
                    }

                    value = this.typeChar;
                    if (predicateFlagClear) {
                        return this.typeChar != 0;
                    }

                    addedParameter2 = addedParameter1;
                }

                if (value == addedParameter2.typeChar) {
                    return true;
                }

                return false;
            }

            value = 0;
        }

        return value != 0;
    }

    @Override
    public int hashCode() {
        return this.index + this.typeChar;
    }

    public int getBitWidth() {
        switch (this.typeChar) {
            case 'B':
                return 8;
            case 'C':
            case 'S':
                return 16;
            case 'I':
                return 32;
            default:
                return 0;
        }
    }

    public char getTypeChar() {
        return this.typeChar;
    }
}
