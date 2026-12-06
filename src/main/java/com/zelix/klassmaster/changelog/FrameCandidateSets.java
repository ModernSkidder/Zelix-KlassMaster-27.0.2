package com.zelix.klassmaster.changelog;

import com.zelix.klassmaster.util.ZKMUtils;

import java.util.*;

public class FrameCandidateSets {
    public ArrayList frameCandidates = new ArrayList();

    public FrameCandidateSets(StackTraceCallPath stackTraceCallPath) {
        Enumeration enumeration = stackTraceCallPath.enumerateFrames();

        while (enumeration.hasMoreElements()) {
            HashSet hashSet = ZKMUtils.createHashSet();
            hashSet.add(enumeration.nextElement());
            this.frameCandidates.add(hashSet);
        }
    }

    public void mergeWith(FrameCandidateSets frameCandidateSets1) {
        int index = 0;
        int index2 = 0;

        for (ArrayList arrayList = this.frameCandidates; index2 < arrayList.size(); arrayList = this.frameCandidates) {
            ((HashSet) this.frameCandidates.get(index)).addAll((Collection) frameCandidateSets1.frameCandidates.get(index));
            index2 = ++index;
        }
    }

    public boolean isMergeableWith(FrameCandidateSets frameCandidateSets1) {
        ArrayList arrayList = frameCandidateSets1.frameCandidates;
        int index = 0;
        int index2 = 0;

        for (ArrayList arrayList1 = this.frameCandidates; index2 < arrayList1.size(); arrayList1 = this.frameCandidates) {
            HashSet hashSet = (HashSet) this.frameCandidates.get(index);
            HashSet hashSet1 = (HashSet) arrayList.get(index);
            HashSet hashSet2 = null;
            HashSet hashSet3 = null;
            HashSet hashSet4 = null;
            HashSet hashSet5 = null;
            if (index > 0) {
                hashSet2 = (HashSet) this.frameCandidates.get(index - 1);
                hashSet3 = (HashSet) arrayList.get(index - 1);
                index2 = index;
                arrayList1 = this.frameCandidates;
            } else {
                index2 = index;
                arrayList1 = this.frameCandidates;
            }

            if (index2 < arrayList1.size() - 1) {
                hashSet4 = (HashSet) this.frameCandidates.get(index + 1);
                hashSet5 = (HashSet) arrayList.get(index + 1);
            }

            if (!hashSet.equals(hashSet1) && (hashSet2 != null && !hashSet2.equals(hashSet3) || hashSet4 != null && !hashSet4.equals(hashSet5))) {
                return false;
            }

            index2 = ++index;
        }

        return true;
    }

    public int getFrameCount() {
        return this.frameCandidates.size();
    }

    public Enumeration enumerateFrameCandidates() {
        return Collections.enumeration(this.frameCandidates);
    }
}
