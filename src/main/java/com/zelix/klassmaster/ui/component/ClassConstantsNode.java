package com.zelix.klassmaster.ui.component;

import com.zelix.klassmaster.classfile.ClassFileComponent;
import com.zelix.klassmaster.classfile.constpool.LoadableConstant;
import com.zelix.klassmaster.classfile.constpool.NumericConstantEntry;
import com.zelix.klassmaster.classfile.constpool.ResolvedStringConstant;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.util.IntegerCache;
import com.zelix.klassmaster.util.SetMultiMap;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

public class ClassConstantsNode extends ListClassProperty {
    private static final String ENTRY_NOT_FOUND_MSG = "Entry not found in ";
    public NumericConstantEntry[] constants;
    public SetMultiMap duplicateStrings;
    public int constantCount;
    public Map canonicalStrings;

    public ClassConstantsNode(ClassFileComponent classFileComponent, NumericConstantEntry[] numericConstantEntrys,
            IntegerCache integerCache1) {
        super("constants", classFileComponent, integerCache1);
        this.initConstants(numericConstantEntrys);
    }

    public int getConstantIndex(LoadableConstant loadableConstant) {
        if (super.indexMap == null) {
            this.canonicalStrings = ZKMUtils.createHashMap();
            Iterator iterator = this.duplicateStrings.entrySet().iterator();

            while (iterator.hasNext()) {
                Entry entry = (Entry) iterator.next();
                ResolvedStringConstant resolvedStringConstant = (ResolvedStringConstant) entry.getKey();
                Iterator iterator1 = ((Set) entry.getValue()).iterator();

                while (iterator1.hasNext()) {
                    ResolvedStringConstant resolvedStringConstant1 = (ResolvedStringConstant) iterator1.next();
                    this.canonicalStrings.put(resolvedStringConstant1, resolvedStringConstant);
                }
            }

            super.indexMap = ZKMUtils.createHashMap((int) (this.constantCount * 1.5));
            int index = 0;
            int index2 = 0;

            for (int i = this.constantCount; index2 < i; i = this.constantCount) {
                super.indexMap.put(this.constants[index], super.integerCache.valueOf(index));
                index2 = ++index;
            }
        }

        Object integer = super.indexMap
                .get(
                        loadableConstant instanceof ResolvedStringConstant
                                ? ZKMUtils.mapOrSelf((ResolvedStringConstant) loadableConstant, this.canonicalStrings)
                                : loadableConstant
                );
        if (integer != null) {
            return (Integer) integer;
        }
        throw new IllegalArgumentException(ENTRY_NOT_FOUND_MSG + this.getClass().getName());
    }

    public String nextConstantText() {
        return this.constants[super.cursor++].getEditableValue();
    }

    public boolean hasNextConstant() {
        return super.cursor < this.constantCount;
    }

    public void initConstants(NumericConstantEntry[] numericConstantEntrys) {
        this.duplicateStrings = new SetMultiMap();
        ArrayList arrayList = new ArrayList();

        for (NumericConstantEntry numericConstantEntry : numericConstantEntrys) {
            if (numericConstantEntry instanceof ResolvedStringConstant) {
                ResolvedStringConstant resolvedStringConstant = (ResolvedStringConstant) numericConstantEntry;
                ResolvedStringConstant resolvedStringConstant1 = resolvedStringConstant.getSourceConstant();
                if (resolvedStringConstant1 != null) {
                    this.duplicateStrings.addValue(resolvedStringConstant1, resolvedStringConstant);
                } else {
                    arrayList.add(resolvedStringConstant);
                }
            } else {
                arrayList.add(numericConstantEntry);
            }
        }

        this.constantCount = arrayList.size();
        this.constants = new NumericConstantEntry[this.constantCount];
        this.constants = ((com.zelix.klassmaster.classfile.constpool.NumericConstantEntry[]) (arrayList.toArray(this.constants)));
        super.indexMap = null;
        this.resetCursor();
    }

    public int getConstantCount() {
        return this.constantCount;
    }

    public NumericConstantEntry getConstant(int index) {
        return this.constants[index];
    }

    public SetMultiMap getDuplicateStrings() {
        return this.duplicateStrings;
    }

    public void updateConstants(NumericConstantEntry[] numericConstantEntrys) throws ZKMException, IOException {
        this.initConstants(numericConstantEntrys);
        this.setChanged();
        this.notifyObservers();
    }
}
