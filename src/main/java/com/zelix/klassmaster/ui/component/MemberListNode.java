package com.zelix.klassmaster.ui.component;

import com.zelix.klassmaster.classfile.ClassFileComponent;
import com.zelix.klassmaster.classfile.MemberInfo;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.util.IntegerCache;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.IOException;
import java.util.Arrays;
import java.util.Vector;

public class MemberListNode extends ListClassProperty {
    public int memberCount;
    public MemberInfo[] members;

    public MemberListNode(String text, ClassFileComponent classFileComponent, MemberInfo[] memberInfos,
            IntegerCache integerCache1) {
        super(text, classFileComponent, integerCache1);
        this.initMembers(memberInfos);
    }

    public boolean hasNextMember() {
        return super.cursor < this.memberCount;
    }

    public void updateMembers(MemberInfo[] memberInfos) throws ZKMException, IOException {
        this.initMembers(memberInfos);
        this.setChanged();
        this.notifyObservers();
    }

    public String nextMemberText() {
        return this.members[super.cursor++].getSourceName();
    }

    public int getMemberIndex(Object context) {
        if (super.indexMap == null) {
            super.indexMap = ZKMUtils.createHashMap((int) (this.memberCount * 1.5));
            int index = 0;
            int index2 = 0;

            for (int i = this.memberCount; index2 < i; i = this.memberCount) {
                super.indexMap.put(this.members[index], super.integerCache.valueOf(index));
                index2 = ++index;
            }
        }

        Object integer = super.indexMap.get(context);
        return integer != null ? (Integer) integer : -1;
    }

    public MemberInfo getMember(int index) {
        return this.members[index];
    }

    public void initMembers(MemberInfo[] memberInfos) {
        int count = memberInfos.length;
        Vector vector = new Vector(count);

        for (int i = 0; i < count; i++) {
            if (memberInfos[i].isValid()) {
                vector.addElement(memberInfos[i]);
            }
        }

        this.memberCount = vector.size();
        this.members = new MemberInfo[this.memberCount];
        vector.copyInto(this.members);
        Arrays.sort(this.members);
        super.indexMap = null;
        this.resetCursor();
    }
}
