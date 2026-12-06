package com.zelix.klassmaster.obfuscator.exclude;

import com.zelix.klassmaster.classfile.AccessFlags;

public class AccessFlagsSpec {
    public int memberKind;
    private boolean packageRequired;
    private boolean packageForbidden;
    private int requiredFlags;
    private int forbiddenFlags;

    private AccessFlagsSpec(AccessFlagsSpec accessFlagsSpec2) {
        this.memberKind = accessFlagsSpec2.memberKind;
        this.packageRequired = accessFlagsSpec2.packageRequired;
        this.packageForbidden = accessFlagsSpec2.packageForbidden;
        this.requiredFlags = accessFlagsSpec2.requiredFlags;
        this.forbiddenFlags = accessFlagsSpec2.forbiddenFlags;
    }

    public AccessFlagsSpec(int memberKind) {
        this.memberKind = memberKind;
    }

    public final boolean isStaticForbidden() {
        return AccessFlags.isStatic(this.forbiddenFlags);
    }

    public final void setStaticForbidden(boolean flag) {
        this.forbiddenFlags = AccessFlags.setStaticFlag(this.forbiddenFlags, flag);
    }

    public final void forbidProtected() {
        this.forbiddenFlags = AccessFlags.addProtected(this.forbiddenFlags);
    }

    public final boolean isNativeForbidden() {
        return AccessFlags.isNative(this.forbiddenFlags);
    }

    public final void setNativeForbidden(boolean flag) {
        this.forbiddenFlags = AccessFlags.setNativeFlag(this.forbiddenFlags, flag);
    }

    public final void clearRequiredAccess() {
        this.requiredFlags = AccessFlags.makePackagePrivate(this.requiredFlags);
        this.packageRequired = false;
    }

    public final boolean isTransientForbidden() {
        return AccessFlags.isTransient(this.forbiddenFlags);
    }

    public final void setTransientForbidden(boolean flag) {
        this.forbiddenFlags = AccessFlags.setTransientFlag(this.forbiddenFlags, flag);
    }

    public final void forbidPrivate() {
        this.forbiddenFlags = AccessFlags.addPrivate(this.forbiddenFlags);
    }

    public final boolean isStaticRequired() {
        return AccessFlags.isStatic(this.requiredFlags);
    }

    public final void setStaticRequired(boolean flag) {
        this.requiredFlags = AccessFlags.setStaticFlag(this.requiredFlags, flag);
    }

    @Override
    public Object clone() {
        return new AccessFlagsSpec(this);
    }

    public final void forbidPackage() {
        this.packageForbidden = true;
    }

    public final boolean isAbstractForbidden() {
        return AccessFlags.isAbstract(this.forbiddenFlags);
    }

    public final void setAbstractForbidden(boolean flag) {
        this.forbiddenFlags = AccessFlags.setAbstractFlag(this.forbiddenFlags, flag);
    }

    public final void forbidInterface() {
        this.forbiddenFlags = AccessFlags.addInterface(this.forbiddenFlags);
    }

    public final void requirePublic() {
        this.requiredFlags = AccessFlags.makePublic(this.requiredFlags);
        this.packageRequired = false;
    }

    public final boolean isPackageForbidden() {
        return this.packageForbidden;
    }

    public final boolean isNativeRequired() {
        return AccessFlags.isNative(this.requiredFlags);
    }

    public final void setNativeRequired(boolean flag) {
        this.requiredFlags = AccessFlags.setNativeFlag(this.requiredFlags, flag);
    }

    public final boolean isProtectedRequired() {
        return AccessFlags.isProtected(this.requiredFlags);
    }

    public final boolean isSynchronizedRequired() {
        return AccessFlags.isSynchronized(this.requiredFlags);
    }

    public final void setSynchronizedRequired(boolean flag) {
        this.requiredFlags = AccessFlags.setSynchronizedFlag(this.requiredFlags, flag);
    }

    public final void forbidEnum() {
        this.forbiddenFlags = AccessFlags.addEnum(this.forbiddenFlags);
    }

    public final void forbidAnnotation() {
        this.forbiddenFlags = AccessFlags.addAnnotation(this.forbiddenFlags);
    }

    public final void forbidVolatile() {
        long value = 70103916668044L;
        value = 96617610827666L ^ value;
        int forbiddenFlags = this.forbiddenFlags;
        this.forbiddenFlags = AccessFlags.addBridge(forbiddenFlags);
    }

    public final boolean isVolatileRequired() {
        return AccessFlags.isVolatile(this.requiredFlags);
    }

    public final void setVolatileRequired(boolean flag) {
        this.requiredFlags = AccessFlags.setVolatileFlag(this.requiredFlags, flag);
    }

    public final boolean isVolatileForbidden() {
        return AccessFlags.isVolatile(this.forbiddenFlags);
    }

    public final void setVolatileForbidden(boolean flag) {
        this.forbiddenFlags = AccessFlags.setVolatileFlag(this.forbiddenFlags, flag);
    }

    public final void forbidNative() {
        this.forbiddenFlags = AccessFlags.addNative(this.forbiddenFlags);
    }

    public boolean isContradictory() {
        return (this.requiredFlags & this.forbiddenFlags) != 0 || this.packageRequired && this.packageForbidden;
    }

    public final boolean isFinalRequired() {
        return AccessFlags.isFinal(this.requiredFlags);
    }

    public final void setFinalRequired(boolean flag) {
        this.requiredFlags = AccessFlags.setFinalFlag(this.requiredFlags, flag);
    }

    public final void requireFinal() {
        this.requiredFlags = AccessFlags.addFinal(this.requiredFlags);
    }

    public final void requireProtected() {
        this.requiredFlags = AccessFlags.makeProtected(this.requiredFlags);
        this.packageRequired = false;
    }

    public final void requireSynthetic() {
        this.requiredFlags = AccessFlags.addSynthetic(this.requiredFlags);
    }

    public final void requireInterface() {
        this.requiredFlags = AccessFlags.addInterface(this.requiredFlags);
    }

    public final void requireSynchronized() {
        long value = 69119499534881L;
        value = 96617610827666L ^ value;
        int requiredFlags = this.requiredFlags;
        this.requiredFlags = AccessFlags.addSynchronized(requiredFlags);
    }

    public final void requirePrivate() {
        this.requiredFlags = AccessFlags.makePrivate(this.requiredFlags);
        this.packageRequired = false;
    }

    public final void forbidTransient() {
        long value = 17435564844073L;
        value = 96617610827666L ^ value;
        int forbiddenFlags = this.forbiddenFlags;
        this.forbiddenFlags = AccessFlags.addTransient(forbiddenFlags);
    }

    public final void forbidBridge() {
        this.forbiddenFlags = AccessFlags.addVolatile(this.forbiddenFlags);
    }

    public final void forbidPublic() {
        this.forbiddenFlags = AccessFlags.addPublic(this.forbiddenFlags);
    }

    public final void forbidAbstract() {
        this.forbiddenFlags = AccessFlags.addAbstract(this.forbiddenFlags);
    }

    public final boolean isFinalForbidden() {
        return AccessFlags.isFinal(this.forbiddenFlags);
    }

    public final void setFinalForbidden(boolean flag) {
        this.forbiddenFlags = AccessFlags.setFinalFlag(this.forbiddenFlags, flag);
    }

    public final void requireTransient() {
        long value = 115929878650718L;
        value = 96617610827666L ^ value;
        int requiredFlags = this.requiredFlags;
        this.requiredFlags = AccessFlags.addTransient(requiredFlags);
    }

    public final boolean isPackageRequired() {
        return this.packageRequired;
    }

    public final void forbidSynthetic() {
        this.forbiddenFlags = AccessFlags.addSynthetic(this.forbiddenFlags);
    }

    public final void forbidStatic() {
        long value = 113055165470325L;
        value = 96617610827666L ^ value;
        Integer integer = this.forbiddenFlags;
        this.forbiddenFlags = AccessFlags.addStatic(integer);
    }

    public final void forbidFinal() {
        this.forbiddenFlags = AccessFlags.addFinal(this.forbiddenFlags);
    }

    public final void requireEnum() {
        this.requiredFlags = AccessFlags.addEnum(this.requiredFlags);
    }

    public final boolean isAbstractRequired() {
        return AccessFlags.isAbstract(this.requiredFlags);
    }

    public final void setAbstractRequired(boolean flag) {
        this.requiredFlags = AccessFlags.setAbstractFlag(this.requiredFlags, flag);
    }

    public final void requireNative() {
        this.requiredFlags = AccessFlags.addNative(this.requiredFlags);
    }

    public final void requireStatic() {
        this.requiredFlags = AccessFlags.addStatic(this.requiredFlags);
    }

    public final boolean isTransientRequired() {
        return AccessFlags.isTransient(this.requiredFlags);
    }

    public final void setTransientRequired(boolean flag) {
        this.requiredFlags = AccessFlags.setTransientFlag(this.requiredFlags, flag);
    }

    public final boolean isPrivateRequired() {
        return AccessFlags.isPrivate(this.requiredFlags);
    }

    public final boolean isInterfaceForbidden() {
        return AccessFlags.isInterface(this.forbiddenFlags);
    }

    public final void setInterfaceForbidden(boolean flag) {
        this.forbiddenFlags = AccessFlags.setInterfaceFlag(this.forbiddenFlags, flag);
    }

    public final String toSpecString() {
        String text = AccessFlags.formatModifiers(this.requiredFlags, this.memberKind, true, false);
        String text2 = AccessFlags.formatModifiers(this.forbiddenFlags, this.memberKind, true, true);
        if (text.length() > 0 && text2.length() > 0) {
            return text + text2;
        } else if (text.length() > 0) {
            return text;
        } else {
            return text2.length() > 0 ? text2 : "";
        }
    }

    public final boolean isInterfaceRequired() {
        return AccessFlags.isInterface(this.requiredFlags);
    }

    public final void setInterfaceRequired(boolean flag) {
        this.requiredFlags = AccessFlags.setInterfaceFlag(this.requiredFlags, flag);
    }

    public boolean matches(int value) {
        return (this.requiredFlags & value) == this.requiredFlags
                && (this.forbiddenFlags & value) == 0
                && (!this.packageRequired || AccessFlags.isPackagePrivate(value))
                && (!this.packageForbidden || !AccessFlags.isPackagePrivate(value));
    }

    public final void requireBridge() {
        long value = 58371896757886L;
        value = 96617610827666L ^ value;
        int requiredFlags = this.requiredFlags;
        this.requiredFlags = AccessFlags.addBridge(requiredFlags);
    }

    public final void requirePackage() {
        this.requiredFlags = AccessFlags.makePackagePrivate(this.requiredFlags);
        this.packageRequired = true;
    }

    public final void forbidSynchronized() {
        long value = 32292620972247L;
        value = 96617610827666L ^ value;
        int forbiddenFlags = this.forbiddenFlags;
        this.forbiddenFlags = AccessFlags.addSynchronized(forbiddenFlags);
    }

    public final boolean isSynchronizedForbidden() {
        return AccessFlags.isSynchronized(this.forbiddenFlags);
    }

    public final void setSynchronizedForbidden(boolean flag) {
        this.forbiddenFlags = AccessFlags.setSynchronizedFlag(this.forbiddenFlags, flag);
    }

    public final void requireVolatile() {
        this.requiredFlags = AccessFlags.addVolatile(this.requiredFlags);
    }

    public final void requireAnnotation() {
        this.requiredFlags = AccessFlags.addAnnotation(this.requiredFlags);
    }

    public final void requireAbstract() {
        this.requiredFlags = AccessFlags.addAbstract(this.requiredFlags);
    }

    public final boolean isPublicRequired() {
        return AccessFlags.isPublic(this.requiredFlags);
    }
}
