package com.zelix.klassmaster.classfile.attribute;

import com.zelix.klassmaster.classfile.ProgramClass;
import com.zelix.klassmaster.classfile.constpool.ConstantPoolEntry;
import com.zelix.klassmaster.classfile.constpool.ResolvedStringConstant;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.util.MutableInt;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public class BootstrapMethodIndex {
    public static final String ARG_PLACEHOLDER = String.valueOf('\u0001');
    public static final String CONST_PLACEHOLDER = String.valueOf('\u0002');
    public final BootstrapMethodsAttribute bootstrapMethodsAttribute;
    private final ProgramClass programClass;
    public Map infoByEntry = ZKMUtils.createHashMap();

    public BootstrapMethodIndex(ProgramClass programClass1, BootstrapMethodsAttribute bootstrapMethodsAttribute1) {
        this.programClass = programClass1;
        this.bootstrapMethodsAttribute = bootstrapMethodsAttribute1;
    }

    public static List tokenizeRecipe(String text, MutableInt mutableInt) {
        ArrayList arrayList = new ArrayList();
        int value = 0;
        int index = 0;
        int bc = 0;

        int bd;
        do {
            boolean flag = false;
            int be = text.indexOf(1, bc);
            int bf = text.indexOf(2, bc);
            if (be > -1 && bf == -1) {
                bd = be;
                flag = true;
            } else if (be == -1 && bf > -1) {
                bd = bf;
                index++;
            } else if (be <= -1 || bf <= -1) {
                bd = -1;
            } else if (be < bf) {
                flag = true;
                bd = be;
            } else {
                bd = bf;
                index++;
            }

            if (bd > -1) {
                value++;
                if (bd > bc) {
                    arrayList.add(text.substring(bc, bd));
                    index++;
                }

                arrayList.add(flag ? ARG_PLACEHOLDER : CONST_PLACEHOLDER);
                bc = bd + 1;
            }
        } while (bd > -1);

        if (bc < text.length()) {
            arrayList.add(text.substring(bc));
            index++;
        }

        if (index > 0) {
            mutableInt.setValue(value);
            return arrayList;
        }
        return null;
    }

    public void expandRecipeConstants() {
        Iterator iterator = this.infoByEntry.entrySet().iterator();

        while (iterator.hasNext()) {
            BootstrapMethodInfo bootstrapMethodInfo = (BootstrapMethodInfo) ((Entry) iterator.next()).getValue();
            StringBuilder stringBuilder = new StringBuilder();
            List list1 = bootstrapMethodInfo.getRecipeTokens();
            ConstantPoolEntry[] constantPoolEntrys = bootstrapMethodInfo.getConstantArguments();
            int index = 0;

            for (int i = 0; i < list1.size(); i++) {
                String text = (String) list1.get(i);
                stringBuilder.append(ARG_PLACEHOLDER);
                if (!text.equals(ARG_PLACEHOLDER)) {
                    if (text.equals(CONST_PLACEHOLDER)) {
                        ResolvedStringConstant resolvedStringConstant = (ResolvedStringConstant) constantPoolEntrys[index];
                        ConcatRecipePart concatRecipePart = new ConcatRecipePart(i, resolvedStringConstant.getValueString(), resolvedStringConstant);
                        bootstrapMethodInfo.addRecipePart(concatRecipePart);
                        index++;
                    } else {
                        ConcatRecipePart concatRecipePart1 = new ConcatRecipePart(i, text);
                        bootstrapMethodInfo.addRecipePart(concatRecipePart1);
                    }
                }
            }

            bootstrapMethodInfo.setRewrittenRecipe(stringBuilder.toString());
        }
    }

    public void applyRewrittenRecipes() throws ZKMException, IOException {
        boolean flag = false;
        Iterator iterator = this.infoByEntry.entrySet().iterator();

        while (iterator.hasNext()) {
            BootstrapMethodInfo bootstrapMethodInfo = (BootstrapMethodInfo) ((Entry) iterator.next()).getValue();
            bootstrapMethodInfo.getRecipeConstant().setValueFromString(bootstrapMethodInfo.getRewrittenRecipe());
            if (bootstrapMethodInfo.getConstantArguments().length > 0) {
                flag = true;
                bootstrapMethodInfo.getBootstrapEntry().truncateArguments();
            }
        }

        if (flag) {
            this.bootstrapMethodsAttribute.getLength();
        }
    }

    public boolean isEmpty() {
        return this.infoByEntry.isEmpty();
    }

    public BootstrapMethodInfo getInfo(Object context) {
        return (BootstrapMethodInfo) this.infoByEntry.get(context);
    }

    public boolean hasInfo(Object context) {
        return this.infoByEntry.containsKey(context);
    }

    public void registerConcatBootstrap(BootstrapMethodEntry bootstrapMethodEntry, List list1, int value) {
        this.infoByEntry.put(bootstrapMethodEntry, new BootstrapMethodInfo(bootstrapMethodEntry, list1, value));
    }
}
