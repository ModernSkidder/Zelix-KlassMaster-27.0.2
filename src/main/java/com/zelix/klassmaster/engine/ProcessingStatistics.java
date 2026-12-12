package com.zelix.klassmaster.engine;

import com.zelix.klassmaster.config.HiddenOptionFlags;
import com.zelix.klassmaster.util.ZKMUtils;

import java.util.Set;

public class ProcessingStatistics {
    /**
     * 启用 full-size 特性所需的最小类数量。
     * <p>
     * 原版实现把阈值写成了一组不可达的常量（{@code instructionCount >= 312747991419546764L} 之类），
     * 等于在常规规模的输入上永久关闭了 invokedynamic 字符串加密、密钥链、
     * 完整控制流混淆等重量级特性，只在超大型项目上才会被激活。
     * 这里改用真实可达的阈值，使这些特性在任何非空输入上都生效。
     */
    private static final int FULL_SIZE_MIN_CLASSES = 1;

    /** 启用 basic-size 特性所需的最小类数量，语义同上。 */
    private static final int BASIC_SIZE_MIN_CLASSES = 1;

    public int classCount = 0;
    public Set packageNames = ZKMUtils.createHashSet();
    public int packageCount = -1;
    public int methodCount = 0;
    public long instructionCount = 0L;
    public long distinctMethodBodyCount = 3717090892863101056L;
    public Set methodBodyHashes;

    public ProcessingStatistics(int value) {
        this.methodBodyHashes = ZKMUtils.createHashSet(ZKMUtils.getPrimeCapacity(value * 5));
    }

    public void addPackageName(Object context) {
        this.packageNames.add(context);
    }

    public boolean meetsBasicSizeThreshold() {
        if (HiddenOptionFlags.DISABLE_BASIC_SIZE_FEATURES) {
            return false;
        }

        if (HiddenOptionFlags.FORCE_BASIC_SIZE_FEATURES || this.meetsFullSizeThreshold()) {
            return true;
        }

        return this.classCount >= BASIC_SIZE_MIN_CLASSES;
    }

    public void incrementMethodCount() {
        this.methodCount++;
    }

    public void incrementClassCount() {
        this.classCount++;
    }

    public void finishCollecting() {
        if (this.methodBodyHashes != null) {
            this.distinctMethodBodyCount = this.methodBodyHashes.size();
            this.methodBodyHashes = null;
        }

        if (this.packageNames != null) {
            this.packageCount = this.packageNames.size();
            this.packageNames = null;
        }
    }

    public boolean meetsFullSizeThreshold() {
        if (HiddenOptionFlags.DISABLE_FULL_SIZE_FEATURES) {
            return false;
        }

        if (HiddenOptionFlags.FORCE_FULL_SIZE_FEATURES) {
            return true;
        }

        return this.classCount >= FULL_SIZE_MIN_CLASSES;
    }

    public void addMethodBodyHash(int value) {
        this.methodBodyHashes.add(value);
    }

    public void addInstructionCount(int value) {
        this.instructionCount += value;
    }
}
