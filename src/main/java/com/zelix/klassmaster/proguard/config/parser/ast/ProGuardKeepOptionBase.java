package com.zelix.klassmaster.proguard.config.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.proguard.ProGuardClassNameEntry;
import com.zelix.klassmaster.proguard.ProGuardConfigTranslator;
import com.zelix.klassmaster.proguard.config.parser.ProGuardConfigNode;
import com.zelix.klassmaster.script.parser.ast.ASTRenameFilterParameter;
import com.zelix.klassmaster.util.ItemCollector;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.IOException;
import java.util.Iterator;
import java.util.Set;

public abstract class ProGuardKeepOptionBase extends ProGuardClassSpecification implements ItemCollector {
    static {
        try {
            staticInit();
        } catch (Exception exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    public Set keepModifiers = ZKMUtils.createHashSet();
    public boolean keepFromShrinking = true;
    public boolean keepFromObfuscation = true;
    public boolean includeDescriptorClasses = false;

    public ProGuardKeepOptionBase(int value) {
        super(value);
    }

    public static boolean isMethodSpec(String text) {
        return text.indexOf("(") > -1;
    }

    private static void staticInit() {}

    @Override
    public void translate(Object proGuardConfigNode2, Object proGuardConfigTranslator2) throws ZKMException, IOException {
        ProGuardConfigNode proGuardConfigNode = (ProGuardConfigNode) proGuardConfigNode2;
        ProGuardConfigTranslator proGuardConfigTranslator = (ProGuardConfigTranslator) proGuardConfigTranslator2;
        super.translate(proGuardConfigNode, proGuardConfigTranslator);
    }

    public void addKeepExclusion(ProGuardConfigTranslator proGuardConfigTranslator, String text, boolean flag) {
        if (this.keepFromShrinking) {
            if (flag) {
                proGuardConfigTranslator.addTrimUnexclude(text);
            } else {
                proGuardConfigTranslator.addTrimExclude(text);
            }
        }

        if (this.keepFromObfuscation) {
            if (flag) {
                proGuardConfigTranslator.addUnexclude(text);
            } else {
                proGuardConfigTranslator.addExclude(text);
            }
        }
    }

    @Override
    public final void translateOption(Object proGuardConfigTranslator2) throws ZKMException, IOException {
        ProGuardConfigTranslator proGuardConfigTranslator = (ProGuardConfigTranslator) proGuardConfigTranslator2;
        ProGuardConfigOptionBase proGuardConfigOptionBase = this.getPreviousOption();
        Set set1;
        if (proGuardConfigOptionBase != null) {
            if (proGuardConfigOptionBase instanceof ASTIfOption) {
                ASTIfOption ifOption = (ASTIfOption) proGuardConfigOptionBase;
                this.setIfOption(ifOption);
                set1 = this.keepModifiers;
            } else {
                set1 = this.keepModifiers;
            }
        } else {
            set1 = this.keepModifiers;
        }

        Iterator iterator1 = set1.iterator();

        while (iterator1.hasNext()) {
            String text = (String) iterator1.next();
            if (text.equals("allowshrinking")) {
                this.keepFromShrinking = false;
            } else if (text.equals("allowobfuscation")) {
                this.keepFromObfuscation = false;
            } else if (text.equals("includedescriptorclasses")) {
                this.includeDescriptorClasses = true;
            }
        }

        super.classNameEntries = this.buildClassNameEntries(proGuardConfigTranslator);
        iterator1 = super.classNameEntries.iterator();

        while (iterator1.hasNext()) {
            ProGuardClassNameEntry proGuardClassNameEntry = (ProGuardClassNameEntry) iterator1.next();
            String className = proGuardClassNameEntry.getClassName();
            if (super.memberSpecs.size() == 0) {
                this.addKeepExclusion(proGuardConfigTranslator, className, proGuardClassNameEntry.isNegated());
            } else {
                Iterator iterator = super.memberSpecs.iterator();

                while (iterator.hasNext()) {
                    String text2 = (String) iterator.next();
                    String text3 = "";
                    if (this.includeDescriptorClasses) {
                        if (isMethodSpec(text2)) {
                            text3 = " +signatureClasses";
                        } else {
                            proGuardConfigTranslator.logWarning(
                                    "ProGuard keep modifier 'includedescriptorclasses' is not supported for fields in '"
                                            + this.getOptionName()
                                            + "' at line "
                                            + this.getLineNumber()
                                            + "."
                            );
                        }
                    }

                    String text4 = className + ' ' + text2 + text3;
                    this.addKeepExclusion(proGuardConfigTranslator, text4, proGuardClassNameEntry.isNegated());
                }

                if (this.appliesToClass() && !this.requiresMatchingMembers()) {
                    if (className.charAt(className.length() - 1) == ASTRenameFilterParameter.CARET_TAG) {
                        className = className.substring(0, className.length() - 1);
                    }

                    this.addKeepExclusion(proGuardConfigTranslator, className, proGuardClassNameEntry.isNegated());
                }
            }
        }
    }

    @Override
    public final void addItem(Object context) {
        this.keepModifiers.add(context);
    }
}
