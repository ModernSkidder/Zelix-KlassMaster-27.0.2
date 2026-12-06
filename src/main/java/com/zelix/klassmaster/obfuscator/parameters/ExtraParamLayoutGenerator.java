package com.zelix.klassmaster.obfuscator.parameters;

import com.zelix.klassmaster.config.HiddenOptionFlags;
import com.zelix.klassmaster.util.MutableInt;

import java.util.List;

public class ExtraParamLayoutGenerator {
    public static final char[][] PARAM_TYPE_LAYOUTS = new char[][]{
            {'J'},
            {'I', 'I'},
            {'B', 'J'},
            {'J', 'B'},
            {'S', 'J'},
            {'J', 'S'},
            {'C', 'J'},
            {'J', 'C'},
            {'I', 'J'},
            {'J', 'I'},
            {'I', 'I', 'B'},
            {'I', 'B', 'I'},
            {'B', 'I', 'I'},
            {'S', 'S', 'I'},
            {'S', 'I', 'S'},
            {'S', 'I', 'I'},
            {'S', 'I', 'C'},
            {'S', 'C', 'I'},
            {'I', 'S', 'S'},
            {'I', 'S', 'I'},
            {'I', 'S', 'C'},
            {'I', 'I', 'S'},
            {'I', 'I', 'I'},
            {'I', 'I', 'C'},
            {'I', 'C', 'S'},
            {'I', 'C', 'I'},
            {'I', 'C', 'C'},
            {'C', 'S', 'I'},
            {'C', 'I', 'S'},
            {'C', 'I', 'I'},
            {'C', 'I', 'C'},
            {'C', 'C', 'I'}
    };

    public static boolean isFullyShiftedLeft(ChangedMethodDescriptor changedMethodDescriptor) {
        if (changedMethodDescriptor != null) {
            int value = changedMethodDescriptor.getAddedParamCount() - 1;
            return changedMethodDescriptor.getLastParam().getIndex() == value;
        }
        return false;
    }

    public static ChangedMethodDescriptor nextLayoutShiftingLeft(List list1, String text,
            char[] changedMethodDescriptor2, ChangedMethodDescriptor changedMethodDescriptor, boolean flag,
            boolean flag2) {
        int count = list1.size();
        int bc = changedMethodDescriptor2.length;
        int[] bd = new int[bc];
        if (!flag2) {
            bd = changedMethodDescriptor.getParamIndices();

            for (int i = 0; i < bc; i++) {
                if (bd[i] != i) {
                    bd[i]--;

                    for (int j = i - 1; j >= 0; j += -1) {
                        bd[j] = bd[j + 1] - 1;
                    }
                    break;
                }
            }
        } else {
            for (int i = 0; i < bc; i++) {
                bd[i] = count + i - (flag ? 1 : 0);
            }
        }

        return new ChangedMethodDescriptor(list1, text, changedMethodDescriptor2, bd);
    }

    public static boolean isFullyShiftedRight(List list1, ChangedMethodDescriptor changedMethodDescriptor, boolean flag) {
        return changedMethodDescriptor != null ? changedMethodDescriptor.getFirstParam().getIndex() >= list1.size() - (flag ? 1 : 0) : false;
    }

    public static ChangedMethodDescriptor nextLayoutShiftingRight(List list1, String text,
            char[] changedMethodDescriptor2, ChangedMethodDescriptor changedMethodDescriptor, boolean flag,
            boolean flag2) {
        int count = list1.size();
        int bc = changedMethodDescriptor2.length;
        int[] bd = new int[bc];
        if (!flag2) {
            bd = changedMethodDescriptor.getParamIndices();
            int be = count + bc;

            for (int i = bc - 1; i >= 0; i += -1) {
                if (bd[i] < be - bc + i - (flag ? 1 : 0)) {
                    bd[i]++;

                    for (int j = i + 1; j < bc; j++) {
                        bd[j] = bd[j - 1] + 1;
                    }
                    break;
                }
            }
        } else {
            int bh = 0;

            while (bh < bc) {
                bd[bh] = bh++;
            }
        }

        return new ChangedMethodDescriptor(list1, text, changedMethodDescriptor2, bd);
    }

    public ChangedMethodDescriptor nextLayout(boolean flag, List list1, String text, char[] chars,
            ChangedMethodDescriptor changedMethodDescriptor, boolean flag2) {
        boolean flag3 = changedMethodDescriptor == null;
        boolean fullyShiftedLeft;
        if (!HiddenOptionFlags.ALWAYS_REGENERATE_PARAM_LAYOUT && !flag) {
            fullyShiftedLeft = isFullyShiftedLeft(changedMethodDescriptor);
        } else {
            fullyShiftedLeft = isFullyShiftedRight(list1, changedMethodDescriptor, flag2);
        }

        if (fullyShiftedLeft) {
            return null;
        }

        ChangedMethodDescriptor changedMethodDescriptor1;
        if (!HiddenOptionFlags.ALWAYS_REGENERATE_PARAM_LAYOUT && !flag) {
            changedMethodDescriptor1 = nextLayoutShiftingLeft(list1, text, chars, changedMethodDescriptor, flag2, flag3);
        } else {
            changedMethodDescriptor1 = nextLayoutShiftingRight(list1, text, chars, changedMethodDescriptor, flag2, flag3);
        }

        return changedMethodDescriptor1;
    }

    public ChangedMethodDescriptor nextLayoutWithTypes(boolean flag, List list1, String text, MutableInt mutableInt,
            ChangedMethodDescriptor changedMethodDescriptor, boolean flag2, char[][] charss) {
        char[] chars = charss[mutableInt.getValue()];
        boolean flag3 = changedMethodDescriptor == null;
        boolean fullyShiftedLeft;
        if (!HiddenOptionFlags.ALWAYS_REGENERATE_PARAM_LAYOUT && !flag) {
            fullyShiftedLeft = isFullyShiftedLeft(changedMethodDescriptor);
        } else {
            fullyShiftedLeft = isFullyShiftedRight(list1, changedMethodDescriptor, flag2);
        }

        boolean flag4;
        if (fullyShiftedLeft) {
            mutableInt.incrementAndGet();
            if (mutableInt.getValue() >= charss.length) {
                return null;
            }

            chars = charss[mutableInt.getValue()];
            flag3 = true;
            flag4 = HiddenOptionFlags.ALWAYS_REGENERATE_PARAM_LAYOUT;
        } else {
            flag4 = HiddenOptionFlags.ALWAYS_REGENERATE_PARAM_LAYOUT;
        }

        ChangedMethodDescriptor changedMethodDescriptor1;
        if (!flag4 && !flag) {
            changedMethodDescriptor1 = nextLayoutShiftingLeft(list1, text, chars, changedMethodDescriptor, flag2, flag3);
        } else {
            changedMethodDescriptor1 = nextLayoutShiftingRight(list1, text, chars, changedMethodDescriptor, flag2, flag3);
        }

        return changedMethodDescriptor1;
    }
}
