package com.zelix.klassmaster.classfile;

public class ClassMemberRef {
    private final MemberInfo member;
    private final ClassFileBase ownerClass;
    private final int hash;

    public ClassMemberRef(MemberInfo memberInfo1, ClassFileBase classFileBase) {
        this.member = memberInfo1;
        this.ownerClass = classFileBase;
        this.hash = memberInfo1.hashCode() ^ classFileBase.hashCode();
    }

    public String getOwnerLocationName() {
        return this.member.getOwningClass().getDisplayLocationName();
    }

    public String getDescriptor() {
        return this.member.getDescriptor();
    }

    public String getName() {
        return this.member.getSourceName();
    }

    public boolean isProgramMember() {
        return this.member.isProgramMember();
    }

    public MemberInfo getMember() {
        return this.member;
    }

    public String getPackagePath() {
        return this.member.getOwningClass().getPackagePath();
    }

    @Override
    public boolean equals(Object classMemberRef) {
        boolean flag = classMemberRef instanceof ClassMemberRef;
        if (flag) {
            ClassMemberRef classMemberRef1 = (ClassMemberRef) classMemberRef;
            ClassMemberRef classMemberRef2 = this;
            if (this.member != classMemberRef1.member) {
                return false;
            }

            classMemberRef2 = this;

            if (classMemberRef2.ownerClass == classMemberRef1.ownerClass) {
                return true;
            }

            return false;
        }

        flag = false;

        return flag;
    }

    @Override
    public int hashCode() {
        return this.hash;
    }

    public boolean isField() {
        return this.member.isField();
    }

    public ClassFileBase getOwnerClass() {
        return this.ownerClass;
    }
}
