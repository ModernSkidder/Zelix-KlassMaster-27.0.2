package com.zelix.klassmaster.obfuscator.parameters;

import com.zelix.klassmaster.util.BooleanFlag;
import com.zelix.klassmaster.util.PairMultiMap;
import com.zelix.klassmaster.util.ZKMUtils;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class RootKeyNode implements EncryptionKeyChain {
    public final Random random;
    public final Map keyChainMap;
    public final ParameterKeyGenerator keyGenerator;
    public EncryptionKeyChain next;
    public PairMultiMap keyPairMap;

    private RootKeyNode(Random random1, int value, List list1, ParameterKeyGenerator parameterKeyGenerator) {
        this.random = random1;
        this.keyChainMap = ZKMUtils.createHashMap(ZKMUtils.getPrimeCapacity(value));
        this.keyGenerator = parameterKeyGenerator;
        boolean flag = false;
        this.keyPairMap = new PairMultiMap(value);
        BooleanFlag booleanFlag = new BooleanFlag(false);

        for (int i = 0; !booleanFlag.getValue(); i++) {
            long bc = this.generateRandomKey();
            LongKeyNode longKeyNode = (LongKeyNode) parameterKeyGenerator.getOrCreateNode(bc, booleanFlag);
            list1.add(bc);
            EncryptionKeyChain encryptionKeyChain;
            PairMultiMap pairMultiMap;
            if (!flag && random1.nextInt(value / 2) == 0) {
                encryptionKeyChain = this;
                flag = true;
                list1.add(this);
                pairMultiMap = this.keyPairMap;
            } else {
                long bd = this.generateRandomKey();
                encryptionKeyChain = parameterKeyGenerator.getOrCreateNode(bd, booleanFlag);
                list1.add(bd);
                pairMultiMap = this.keyPairMap;
            }

            pairMultiMap.addPair(longKeyNode.toKeyString(), longKeyNode, encryptionKeyChain);
            this.keyChainMap.put(longKeyNode, encryptionKeyChain);
        }
    }

    public static RootKeyNode create(Random random1, int value, List list1, ParameterKeyGenerator parameterKeyGenerator) {
        return new RootKeyNode(random1, value, list1, parameterKeyGenerator);
    }

    @Override
    public boolean isOrderedBefore(EncryptionKeyChain encryptionKeyChain) {
        if (this == encryptionKeyChain) {
            return true;
        }
        return encryptionKeyChain instanceof RootKeyNode ? System.identityHashCode(this) - System.identityHashCode(encryptionKeyChain) <= 0 : false;
    }

    public Map getKeyChainMap() {
        return Collections.unmodifiableMap(this.keyChainMap);
    }

    @Override
    public long getMixedKey() {
        return 0L;
    }

    public long generateRandomKey() {
        int value = this.random.nextInt(256);
        long value2 = this.keyGenerator.nextMiddleValue();
        int bc = this.random.nextInt(256);
        return MethodParameterChanger.composeKey(value, value2, bc, this.keyGenerator.getCurrentLayout());
    }

    @Override
    public boolean isKeyed() {
        return false;
    }

    @Override
    public long getCurrentKey() {
        return 0L;
    }

    @Override
    public void appendToChain(Object encryptionKeyChain2) {
        EncryptionKeyChain encryptionKeyChain = (EncryptionKeyChain) encryptionKeyChain2;
        if (this != encryptionKeyChain) {
            if (this.next == null) {
                this.next = encryptionKeyChain;
            } else {
                this.next.appendToChain(encryptionKeyChain);
            }
        }
    }

    public PairMultiMap getKeyPairMap() {
        return this.keyPairMap;
    }

    @Override
    public long pushKey(long value) {
        return value;
    }
}
