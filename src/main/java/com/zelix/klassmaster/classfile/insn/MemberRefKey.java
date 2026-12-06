package com.zelix.klassmaster.classfile.insn;

public class MemberRefKey {
    public final String className;
    public final String memberName;
    public final String descriptor;
    private final int hash;

    public MemberRefKey(String text, String text2, String text3) {
        this.className = text;
        this.memberName = text2;
        this.descriptor = text3;
        this.hash = text.hashCode() ^ text2.hashCode() ^ text3.hashCode();
    }

    @Override
    public int hashCode() {
        return this.hash;
    }

    @Override
    public boolean equals(Object memberRefKey) {
        if (!(memberRefKey instanceof MemberRefKey)) {
            return false;
        }

        MemberRefKey memberRefKey1 = (MemberRefKey) memberRefKey;
        return this.hash == memberRefKey1.hash
                && this.className.equals(memberRefKey1.className)
                && this.memberName.equals(memberRefKey1.memberName)
                && this.descriptor.equals(memberRefKey1.descriptor);
    }
}
