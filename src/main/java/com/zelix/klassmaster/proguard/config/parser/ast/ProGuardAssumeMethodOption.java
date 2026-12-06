package com.zelix.klassmaster.proguard.config.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.proguard.ProGuardClassNameEntry;
import com.zelix.klassmaster.proguard.ProGuardConfigTranslator;

import java.io.IOException;
import java.util.Iterator;

public abstract class ProGuardAssumeMethodOption extends ProGuardClassSpecification {
    static {
        try {
            staticInit();
        } catch (Exception exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    public ProGuardAssumeMethodOption(int value) {
        super(value);
    }

    private static void staticInit() {}

    public void addAssumeMethodSpec(ProGuardConfigTranslator proGuardConfigTranslator, String text, boolean flag) {
        if (flag) {
            proGuardConfigTranslator.addRemoveMethodCallsExclude(text);
        } else {
            proGuardConfigTranslator.addRemoveMethodCallsInclude(text);
        }
    }

    @Override
    public boolean appliesToClass() {
        return false;
    }

    @Override
    public boolean requiresMatchingMembers() {
        return false;
    }

    @Override
    public final void translateOption(Object proGuardConfigTranslator2) throws ZKMException, IOException {
        ProGuardConfigTranslator proGuardConfigTranslator = (ProGuardConfigTranslator) proGuardConfigTranslator2;
        super.classNameEntries = this.buildClassNameEntries(proGuardConfigTranslator);
        Iterator iterator = super.classNameEntries.iterator();

        while (iterator.hasNext()) {
            ProGuardClassNameEntry proGuardClassNameEntry = (ProGuardClassNameEntry) iterator.next();
            String className = proGuardClassNameEntry.getClassName();
            if (super.memberSpecs.size() == 0) {
                proGuardConfigTranslator.logWarning("ProGuard '" + this.getOptionName() + "' at line " + this.getLineNumber() + " requires a method specification.");
            } else {
                Iterator iterator1 = super.memberSpecs.iterator();

                while (iterator1.hasNext()) {
                    String text = (String) iterator1.next();
                    String text2 = className + ' ' + text + "";
                    this.addAssumeMethodSpec(proGuardConfigTranslator, text2, proGuardClassNameEntry.isNegated());
                }
            }
        }
    }
}
