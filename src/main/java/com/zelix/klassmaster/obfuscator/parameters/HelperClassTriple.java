package com.zelix.klassmaster.obfuscator.parameters;

import com.zelix.klassmaster.classfile.ProgramClass;
import com.zelix.klassmaster.util.ObjectTriple;

public class HelperClassTriple implements LookupClassOption {
    public final ObjectTriple helperClassNames;
    public ObjectTriple helperClasses;

    public HelperClassTriple(ObjectTriple objectTriple) {
        this.helperClassNames = objectTriple;
    }

    public String getFirstClassName() {
        return (String) this.helperClassNames.getFirst();
    }

    public void setHelperClass(ProgramClass programClass1, int value) {
        switch (value) {
            case 0:
                this.helperClasses = new ObjectTriple(programClass1, null, null);
                break;
            case 1:
                this.helperClasses.setSecond(programClass1);
                break;
            case 2:
                this.helperClasses.setThird(programClass1);
        }
    }

    public String getThirdClassName() {
        return (String) this.helperClassNames.getThird();
    }

    public int indexOfClassName(String text) {
        if (((String)this.helperClassNames.getFirst()).equals(text)) {
            return 0;
        }
        return ((String) this.helperClassNames.getSecond()).equals(text) ? 1 : 2;
    }

    @Override
    public boolean shouldMapClassesToLookupClass() {
        return false;
    }

    public String getSecondClassName() {
        return (String) this.helperClassNames.getSecond();
    }
}
