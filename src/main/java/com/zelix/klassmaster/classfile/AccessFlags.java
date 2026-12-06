package com.zelix.klassmaster.classfile;

import com.zelix.klassmaster.classfile.constpool.UsedConstantsCollector;
import com.zelix.klassmaster.util.MutableInt;

import java.io.IOException;

public class AccessFlags extends ClassFileComponent {
    static {
        new MutableInt(1);
        new MutableInt(2);
        new MutableInt(3);
        new MutableInt(4);
    }

    private int flags;

    public AccessFlags(ClassFileComponent classFileComponent,
            ClassFileInputStream classFileInputStream) throws IOException {
        super(classFileComponent);
        this.flags = classFileInputStream.readUnsignedShort();
    }

    public AccessFlags(ClassFileComponent classFileComponent, int flags) {
        super(classFileComponent);
        this.flags = flags;
    }

    public AccessFlags(ClassFileComponent classFileComponent) {
        super(classFileComponent);
        this.flags = 0;
    }

    public static int makePrivate(int value) {
        int value2 = value;
        value2 &= -8;
        return value2 | 2;
    }

    public static boolean isEnum(int value) {
        int value2 = value;
        value2 = (value & 16384) != 0 ? 1 : 0;

        return value2 != 0;
    }

    public static boolean isInterface(int value) {
        int value2 = value;
        value2 = (value & 512) != 0 ? 1 : 0;

        return value2 != 0;
    }

    public static int setVolatileFlag(int value, boolean flag) {
        int value2 = value;
        if (flag) {
            value2 |= 64;
        } else {
            value2 &= -65;
        }

        return value2;
    }

    public static int addStatic(int value) {
        return setStaticFlag(value, true);
    }

    public static int addPublic(int value) {
        int value2 = value;
        return value2 | 1;
    }

    public static boolean isAnnotation(int value) {
        int value2 = value;
        value2 = (value & 8192) != 0 ? 1 : 0;

        return value2 != 0;
    }

    public static int addEnum(int value) {
        return setEnumFlag(value, true);
    }

    public static int setVarargsFlag(int value, boolean flag) {
        int value2 = value;
        if (flag) {
            value2 |= 128;
        } else {
            value2 &= -129;
        }

        return value2;
    }

    public static int addTransient(int value) {
        return setTransientFlag(value, true);
    }

    public static boolean isVarargs(int value) {
        int value2 = value;
        value2 = (value & 128) != 0 ? 1 : 0;

        return value2 != 0;
    }

    public static int addSynthetic(int value) {
        return setSyntheticFlag(value, true);
    }

    public static int makePackagePrivate(int value) {
        int value2 = value;
        return value2 & -8;
    }

    public static int addAnnotation(int value) {
        return setAnnotationFlag(value, true);
    }

    public static int setTransientFlag(int value, boolean flag) {
        int value2 = value;
        if (flag) {
            value2 |= 128;
        } else {
            value2 &= -129;
        }

        return value2;
    }

    public static int setAbstractFlag(int value, boolean flag) {
        int value2 = value;
        if (flag) {
            value2 |= 1024;
        } else {
            value2 &= -1025;
        }

        return value2;
    }

    public static boolean isAbstract(int value) {
        int value2 = value;
        value2 = (value & 1024) != 0 ? 1 : 0;

        return value2 != 0;
    }

    public static String formatModifiers(int value, int value2, boolean bc, boolean bd) {
        StringBuilder stringBuilder;
        int bg;
        stringBuilder = new StringBuilder();
        if (isPublic(value)) {
            StringBuilder stringBuilder1;
            String text;
            if (bd) {
                stringBuilder.append("!");
                stringBuilder1 = stringBuilder;
                text = "public";
            } else {
                stringBuilder1 = stringBuilder;
                text = "public";
            }

            stringBuilder1.append(text);
            stringBuilder.append(" ");
        }

        bg = ((isProtected(value)) ? 1 : 0);

        if (bg != 0) {
            StringBuilder stringBuilder2;
            String text2;
            if (bd) {
                stringBuilder.append("!");
                stringBuilder2 = stringBuilder;
                text2 = "protected";
            } else {
                stringBuilder2 = stringBuilder;
                text2 = "protected";
            }

            stringBuilder2.append(text2);
            stringBuilder.append(" ");
        }

        bg = ((isPrivate(value)) ? 1 : 0);

        if (bg != 0) {
            StringBuilder stringBuilder3;
            String text3;
            if (bd) {
                stringBuilder.append("!");
                stringBuilder3 = stringBuilder;
                text3 = "private";
            } else {
                stringBuilder3 = stringBuilder;
                text3 = "private";
            }

            stringBuilder3.append(text3);
            stringBuilder.append(" ");
        }

        bg = value2;

        label382:
        {
            if (bg != 1) {
                bg = value2;

                if (value2 != 3) {
                    break label382;
                }
            }

            bg = ((isAbstract(value)) ? 1 : 0);

            if (bg != 0) {
                StringBuilder stringBuilder4;
                String text4;
                if (bd) {
                    stringBuilder.append("!");
                    stringBuilder4 = stringBuilder;
                    text4 = "abstract";
                } else {
                    stringBuilder4 = stringBuilder;
                    text4 = "abstract";
                }

                stringBuilder4.append(text4);
                stringBuilder.append(" ");
            }
        }

        bg = value2;

        label368:
        {
            if (bg != 2) {
                bg = value2;

                if (value2 != 3) {
                    break label368;
                }
            }

            bg = ((isStatic(value)) ? 1 : 0);

            if (bg != 0) {
                StringBuilder stringBuilder5;
                String text5;
                if (bd) {
                    stringBuilder.append("!");
                    stringBuilder5 = stringBuilder;
                    text5 = "static";
                } else {
                    stringBuilder5 = stringBuilder;
                    text5 = "static";
                }

                stringBuilder5.append(text5);
                stringBuilder.append(" ");
            }
        }

        bg = ((isFinal(value)) ? 1 : 0);

        if (bg != 0) {
            StringBuilder stringBuilder6;
            String text6;
            if (bd) {
                stringBuilder.append("!");
                stringBuilder6 = stringBuilder;
                text6 = "final";
            } else {
                stringBuilder6 = stringBuilder;
                text6 = "final";
            }

            stringBuilder6.append(text6);
            stringBuilder.append(" ");
        }

        bg = value2;

        label405:
        {
            if (bg == 3) {
                bg = value;

                if (!isSynchronized(value)) {
                    break label405;
                }

                if (bd) {
                    stringBuilder.append("!");
                }

                stringBuilder.append("synchronized");
                stringBuilder.append(" ");
                break label405;
            }

            bg = value2;

            if (bg == 1) {
                bg = (bc ? 1 : 0);

                if (bc) {
                    bg = value;

                    if (isSuper(value)) {
                        StringBuilder stringBuilder7;
                        String text7;
                        if (bd) {
                            stringBuilder.append("!");
                            stringBuilder7 = stringBuilder;
                            text7 = "super";
                        } else {
                            stringBuilder7 = stringBuilder;
                            text7 = "super";
                        }

                        stringBuilder7.append(text7);
                        stringBuilder.append(" ");
                    }
                }
            }
        }

        bg = value2;

        label407:
        {
            if (bg == 3) {
                bg = value;

                int be = value;
                if (!isNative(be)) {
                    break label407;
                }

                if (bd) {
                    stringBuilder.append("!");
                }

                stringBuilder.append("native");
                stringBuilder.append(" ");
                break label407;
            }

            bg = value2;

            if (bg != 1) {
                bg = value2;

                if (value2 != 2) {
                    break label407;
                }
            }

            bg = ((isEnum(value)) ? 1 : 0);

            if (bg != 0) {
                StringBuilder stringBuilder8;
                String text8;
                if (bd) {
                    stringBuilder.append("!");
                    stringBuilder8 = stringBuilder;
                    text8 = "enum";
                } else {
                    stringBuilder8 = stringBuilder;
                    text8 = "enum";
                }

                stringBuilder8.append(text8);
                stringBuilder.append(" ");
            }
        }

        bg = value2;

        if (bg == 1) {
            bg = value;

            if (isModule(value)) {
                StringBuilder stringBuilder9;
                String text9;
                if (bd) {
                    stringBuilder.append("!");
                    stringBuilder9 = stringBuilder;
                    text9 = "module";
                } else {
                    stringBuilder9 = stringBuilder;
                    text9 = "module";
                }

                stringBuilder9.append(text9);
                stringBuilder.append(" ");
            }
        }

        bg = value2;

        label410:
        {
            if (bg == 2) {
                bg = value;

                if (!isVolatile(value)) {
                    break label410;
                }

                if (bd) {
                    stringBuilder.append("!");
                }

                stringBuilder.append("volatile");
                stringBuilder.append(" ");
                break label410;
            }

            bg = value2;

            if (bg == 3) {
                bg = value;

                if (isBridge(value)) {
                    StringBuilder stringBuilder10;
                    String text10;
                    if (bd) {
                        stringBuilder.append("!");
                        stringBuilder10 = stringBuilder;
                        text10 = "bridge";
                    } else {
                        stringBuilder10 = stringBuilder;
                        text10 = "bridge";
                    }

                    stringBuilder10.append(text10);
                    stringBuilder.append(" ");
                }
            }
        }

        bg = value2;

        label412:
        {
            if (bg == 2) {
                bg = value;

                if (!isTransient(value)) {
                    break label412;
                }

                if (bd) {
                    stringBuilder.append("!");
                }

                stringBuilder.append("transient");
                stringBuilder.append(" ");
                break label412;
            }

            bg = value2;

            if (bg == 3) {
                bg = (bc ? 1 : 0);

                if (bc) {
                    bg = value;

                    if (isVarargs(value)) {
                        StringBuilder stringBuilder11;
                        String text11;
                        if (bd) {
                            stringBuilder.append("!");
                            stringBuilder11 = stringBuilder;
                            text11 = "varargs";
                        } else {
                            stringBuilder11 = stringBuilder;
                            text11 = "varargs";
                        }

                        stringBuilder11.append(text11);
                        stringBuilder.append(" ");
                    }
                }
            }
        }

        bg = (bc ? 1 : 0);

        if (bg != 0) {
            bg = value;

            int bf = value;
            if (isInterface(bf)) {
                StringBuilder stringBuilder12;
                String text12;
                if (bd) {
                    stringBuilder.append("!");
                    stringBuilder12 = stringBuilder;
                    text12 = "interface";
                } else {
                    stringBuilder12 = stringBuilder;
                    text12 = "interface";
                }

                stringBuilder12.append(text12);
                stringBuilder.append(" ");
            }
        }

        bg = value2;

        label417:
        {
            if (bg == 1) {
                bg = value;

                if (!isAnnotation(value)) {
                    break label417;
                }

                if (bd) {
                    stringBuilder.append("!");
                }

                stringBuilder.append("annotation");
                stringBuilder.append(" ");
                break label417;
            }

            bg = value2;

            if (bg == 3) {
                bg = (bc ? 1 : 0);

                if (bc) {
                    bg = value;

                    if (isStrict(value)) {
                        StringBuilder stringBuilder13;
                        String text13;
                        if (bd) {
                            stringBuilder.append("!");
                            stringBuilder13 = stringBuilder;
                            text13 = "strict";
                        } else {
                            stringBuilder13 = stringBuilder;
                            text13 = "strict";
                        }

                        stringBuilder13.append(text13);
                        stringBuilder.append(" ");
                    }
                }
            }
        }

        bg = ((isSynthetic(value)) ? 1 : 0);

        if (bg == 0) {
            return stringBuilder.toString();
        }

        bg = (bd ? 1 : 0);

        StringBuilder stringBuilder14;
        String text14;
        if (bg != 0) {
            stringBuilder.append("!");
            stringBuilder14 = stringBuilder;
            text14 = "synthetic";
        } else {
            stringBuilder14 = stringBuilder;
            text14 = "synthetic";
        }

        stringBuilder14.append(text14);
        stringBuilder.append(" ");
        return stringBuilder.toString();
    }

    public static String formatModifiers(int value, int value2, boolean flag) {
        return formatModifiers(value, value2, flag, false);
    }

    public static boolean isModule(int value) {
        int value2 = value;
        value2 = (value & 32768) != 0 ? 1 : 0;

        return value2 != 0;
    }

    public static boolean isTransient(int value) {
        int value2 = value;
        value2 = (value & 128) != 0 ? 1 : 0;

        return value2 != 0;
    }

    public static int setFinalFlag(int value, boolean flag) {
        int value2 = value;
        if (flag) {
            value2 |= 16;
        } else {
            value2 &= -17;
        }

        return value2;
    }

    public static int makeProtected(int value) {
        int value2 = value;
        value2 &= -8;
        return value2 | 4;
    }

    public static int setSynchronizedFlag(int value, boolean flag) {
        int value2 = value;
        if (flag) {
            value2 |= 32;
        } else {
            value2 &= -33;
        }

        return value2;
    }

    public static boolean isVolatile(int value) {
        int value2 = value;
        value2 = (value & 64) != 0 ? 1 : 0;

        return value2 != 0;
    }

    public static int setNativeFlag(int value, boolean flag) {
        int value2 = value;
        if (flag) {
            value2 |= 256;
        } else {
            value2 &= -257;
        }

        return value2;
    }

    public static int addBridge(int value) {
        return setBridgeFlag(value, true);
    }

    public static boolean isSynthetic(int value) {
        int value2 = value;
        value2 = (value & 4096) != 0 ? 1 : 0;

        return value2 != 0;
    }

    public static int addVolatile(int value) {
        return setVolatileFlag(value, true);
    }

    public static boolean isProtected(int value) {
        int value2 = value;
        value2 = (value & 4) != 0 ? 1 : 0;

        return value2 != 0;
    }

    public static boolean isNative(int value) {
        int value2 = value;
        value2 = (value & 256) != 0 ? 1 : 0;

        return value2 != 0;
    }

    public static boolean isFinal(int value) {
        int value2 = value;
        value2 = (value & 16) != 0 ? 1 : 0;

        return value2 != 0;
    }

    public static boolean isSynchronized(int value) {
        int value2 = value;
        value2 = (value & 32) != 0 ? 1 : 0;

        return value2 != 0;
    }

    public static int addNative(int value) {
        return setNativeFlag(value, true);
    }

    public static int addAbstract(int value) {
        return setAbstractFlag(value, true);
    }

    public static boolean isPublic(int value) {
        int value2 = value;
        value2 = (value & 1) != 0 ? 1 : 0;

        return value2 != 0;
    }

    public static int setBridgeFlag(int value, boolean flag) {
        int value2 = value;
        if (flag) {
            value2 |= 64;
        } else {
            value2 &= -65;
        }

        return value2;
    }

    public static int addFinal(int value) {
        return setFinalFlag(value, true);
    }

    public static boolean isStrict(int value) {
        int value2 = value;
        value2 = (value & 2048) != 0 ? 1 : 0;

        return value2 != 0;
    }

    public static boolean isSuper(int value) {
        int value2 = value;
        value2 = (value & 32) != 0 ? 1 : 0;

        return value2 != 0;
    }

    public static int setInterfaceFlag(int value, boolean flag) {
        int value2 = value;
        if (flag) {
            value2 |= 512;
        } else {
            value2 &= -513;
        }

        return value2;
    }

    public static int setSyntheticFlag(int value, boolean flag) {
        int value2 = value;
        if (flag) {
            value2 |= 4096;
        } else {
            value2 &= -4097;
        }

        return value2;
    }

    public static int setStaticFlag(int value, boolean flag) {
        int value2 = value;
        if (flag) {
            value2 |= 8;
        } else {
            value2 &= -9;
        }

        return value2;
    }

    public static int addInterface(int value) {
        return setInterfaceFlag(value, true);
    }

    public static int makePublic(int value) {
        int value2 = value;
        value2 &= -8;
        return value2 | 1;
    }

    public static int setAnnotationFlag(int value, boolean flag) {
        int value2 = value;
        if (flag) {
            value2 |= 8192;
        } else {
            value2 &= -8193;
        }

        return value2;
    }

    public static int setEnumFlag(int value, boolean flag) {
        int value2 = value;
        if (flag) {
            value2 |= 16384;
        } else {
            value2 &= -16385;
        }

        return value2;
    }

    public static boolean isBridge(int value) {
        int value2 = value;
        value2 = (value & 64) != 0 ? 1 : 0;

        return value2 != 0;
    }

    public static boolean isPrivate(int value) {
        int value2 = value;
        value2 = (value & 2) != 0 ? 1 : 0;

        return value2 != 0;
    }

    public static int addSynchronized(int value) {
        return setSynchronizedFlag(value, true);
    }

    public static int addProtected(int value) {
        int value2 = value;
        return value2 | 4;
    }

    public static boolean isStatic(int value) {
        int value2 = value;
        value2 = (value & 8) != 0 ? 1 : 0;

        return value2 != 0;
    }

    public static boolean isPackagePrivate(int value) {
        return (value & 7) == 0;
    }

    public static int addPrivate(int value) {
        int value2 = value;
        return value2 | 2;
    }

    public final void makePublic() {
        this.flags = makePublic(this.flags);
    }

    public final boolean isSynthetic() {
        return isSynthetic(this.flags);
    }

    public final void markVarargs() {
        this.flags = setVarargsFlag(this.flags, true);
    }

    public final int getFlags() {
        return this.flags;
    }

    public void setFlags(int flags) {
        this.flags = flags;
    }

    public final void makeProtected() {
        this.flags = makeProtected(this.flags);
    }

    public final boolean isInterface() {
        return isInterface(this.flags);
    }

    public final void setSynthetic() {
        this.flags = setSyntheticFlag(this.flags, false);
    }

    public final boolean isStatic() {
        return isStatic(this.flags);
    }

    public final boolean isBridge() {
        return isBridge(this.flags);
    }

    @Override
    public void collectUsedConstants(char character, int value, UsedConstantsCollector usedConstantsCollector, char bc) {}

    public final void makePrivate() {
        this.flags = makePrivate(this.flags);
    }

    public final void setStatic() {
        this.flags = setStaticFlag(this.flags, true);
    }

    public final boolean isSynchronized() {
        return isSynchronized(this.flags);
    }

    public final boolean isPrivate() {
        return isPrivate(this.flags);
    }

    @Override
    public Object clone() {
        return new AccessFlags(this.getParent(), this.flags);
    }

    public final boolean isAbstract() {
        return isAbstract(this.flags);
    }

    public final boolean isModule() {
        return isModule(this.flags);
    }

    public final void setBridge() {
        this.flags = setBridgeFlag(this.flags, false);
    }

    public final void setAnnotation() {
        this.flags = setAnnotationFlag(this.flags, false);
    }

    public final boolean isVolatile() {
        return isVolatile(this.flags);
    }

    public final void setEnum() {
        this.flags = setEnumFlag(this.flags, false);
    }

    public int getVisibilityRank() {
        if (this.isPublic()) {
            return 4;
        } else if (this.isProtected()) {
            return 3;
        } else {
            return this.isPrivate() ? 1 : 2;
        }
    }

    public final boolean isAnnotation() {
        return isAnnotation(this.flags);
    }

    public final boolean isNative() {
        return isNative(this.flags);
    }

    public final boolean isPackagePrivate() {
        return isPackagePrivate(this.flags);
    }

    public final boolean isPublic() {
        return isPublic(this.flags);
    }

    public final void makePackagePrivate() {
        this.flags = makePackagePrivate(this.flags);
    }

    public final String formatModifiers(boolean flag) {
        return formatModifiers(this.flags, this.getParentKind(), flag);
    }

    public final boolean isProtected() {
        return isProtected(this.flags);
    }

    public final void setVarargs() {
        this.flags = setVarargsFlag(this.flags, false);
    }

    public final boolean isFinal() {
        return isFinal(this.flags);
    }

    public final void setFinal(boolean flag) {
        this.flags = setFinalFlag(this.flags, flag);
    }

    public String getModifierString() {
        return this.formatModifiers(false);
    }

    public final boolean isSuper() {
        return isSuper(this.flags);
    }

    public final boolean isEnum() {
        return isEnum(this.flags);
    }

    public final boolean isVarargs() {
        return isVarargs(this.flags);
    }

    public final boolean isTransient() {
        return isTransient(this.flags);
    }
}
