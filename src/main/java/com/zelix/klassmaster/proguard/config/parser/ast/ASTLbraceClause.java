package com.zelix.klassmaster.proguard.config.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.proguard.*;
import com.zelix.klassmaster.proguard.config.parser.ProGuardConfigSimpleNode;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class ASTLbraceClause extends ProGuardConfigSimpleNode
        implements ProGuardClassNameClause, ProGuardModifierReceiver, ProGuardClassNameListOwner {
    public String implementsClassName;
    public String extendsAnnotation;
    public String implementsAnnotation;
    public String extendsClassName;
    public String annotationName;
    public List modifiers = new ArrayList();
    public List classNamePatterns = new ArrayList();
    public List fieldSpecs = new ArrayList();
    public List methodSpecs = new ArrayList();

    public ASTLbraceClause() {
        super(74);
    }

    @Override
    public void setAnnotationName(String text) {
        this.annotationName = text;
    }

    public boolean hasModifiers() {
        return !this.modifiers.isEmpty();
    }

    public boolean hasAnnotation() {
        return this.annotationName != null && this.annotationName.length() > 0;
    }

    @Override
    public final void translate(Object context, Object proGuardConfigTranslator2) throws ZKMException, IOException {
        ProGuardConfigTranslator proGuardConfigTranslator = (ProGuardConfigTranslator) proGuardConfigTranslator2;

        for (int i = 0; i < this.jjtGetNumChildren(); i++) {
            this.jjtGetChild(i).translate(this, proGuardConfigTranslator);
        }

        ProGuardClassSpecification proGuardClassSpecification = (ProGuardClassSpecification) this.jjtGetParent();
        if (this.annotationName != null) {
            proGuardClassSpecification.setAnnotationText(this.buildAnnotationText());
        }

        if (this.modifiers.size() > 0) {
            proGuardClassSpecification.setModifiersText(this.buildModifiersText());
        }

        if (this.extendsClassName != null || this.implementsClassName != null) {
            proGuardClassSpecification.setInheritanceText(this.buildInheritanceText());
        }

        Iterator iterator = this.fieldSpecs.iterator();

        while (iterator.hasNext()) {
            String text = (String) iterator.next();
            proGuardClassSpecification.addMemberSpec(text);
        }

        iterator = this.methodSpecs.iterator();

        while (iterator.hasNext()) {
            String text2 = (String) iterator.next();
            proGuardClassSpecification.addMemberSpec(text2);
        }

        iterator = this.classNamePatterns.iterator();

        while (iterator.hasNext()) {
            NamePatternEntry namePatternEntry = (NamePatternEntry) iterator.next();
            if (namePatternEntry.isNegated() && !namePatternEntry.isInList()) {
                proGuardConfigTranslator.logWarning(
                        "ProGuard negated class specification '!"
                                + namePatternEntry.getPattern()
                                + "' is not supported outside of a comma separated list in '"
                                + proGuardClassSpecification.getOptionName()
                                + "' at line "
                                + proGuardClassSpecification.getLineNumber()
                                + "."
                );
            } else {
                String pattern = ProGuardWildcardConverter.convertClassPattern(namePatternEntry.getPattern());
                namePatternEntry.setPattern(pattern);
                proGuardClassSpecification.addClassNamePattern(namePatternEntry);
            }
        }
    }

    public void setExtendsAnnotation(String text, ProGuardConfigTranslator proGuardConfigTranslator) {
        if (this.extendsAnnotation != null) {
            proGuardConfigTranslator.logWarning(
                    "More than one 'extends' clause annotation in class specification : '" + text + "' will replace '" + this.extendsAnnotation + "'"
            );
        }

        this.extendsAnnotation = text;
    }

    public void setImplementsClassName(String text) {
        this.implementsClassName = text;
    }

    public List getClassNamePatterns() {
        return this.classNamePatterns;
    }

    public boolean hasInheritanceClause() {
        return this.extendsClassName != null || this.implementsClassName != null;
    }

    @Override
    public void addClassNamePattern(Object context) {
        this.classNamePatterns.add(context);
    }

    public List getMethodSpecs() {
        return this.methodSpecs;
    }

    public void addFieldSpec(Object context) {
        this.fieldSpecs.add(context);
    }

    public String buildModifiersText() {
        StringBuilder stringBuilder = new StringBuilder();
        Iterator iterator = this.modifiers.iterator();

        while (iterator.hasNext()) {
            String text = (String) iterator.next();
            stringBuilder.append(text);
            stringBuilder.append(' ');
        }

        return stringBuilder.toString();
    }

    public String getAnnotationText(int value, int value2, int bc) {
        return this.buildAnnotationText();
    }

    public void setImplementsAnnotation(String text, ProGuardConfigTranslator proGuardConfigTranslator) {
        if (this.implementsAnnotation != null) {
            proGuardConfigTranslator.logWarning(
                    "More than one 'implements' clause in class specification : '" + text + "' will replace '" + this.implementsAnnotation + "'"
            );
        }

        this.implementsAnnotation = text;
    }

    public String getInheritanceText(long value) {
        return this.buildInheritanceText();
    }

    public String buildAnnotationText() {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append('@');
        stringBuilder.append(ProGuardWildcardConverter.convertClassPattern(this.annotationName));
        stringBuilder.append(' ');
        return stringBuilder.toString();
    }

    public void addMethodSpec(Object context) {
        this.methodSpecs.add(context);
    }

    @Override
    public void addModifier(Object context) {
        this.modifiers.add(context);
    }

    public List getFieldSpecs() {
        return this.fieldSpecs;
    }

    public String buildInheritanceText() {
        StringBuilder stringBuilder = new StringBuilder();
        if (this.extendsClassName != null) {
            stringBuilder.append(" extends ");
            if (this.extendsAnnotation != null) {
                stringBuilder.append("@");
                stringBuilder.append(ProGuardWildcardConverter.convertClassPattern(this.extendsAnnotation));
                stringBuilder.append(' ');
            }

            stringBuilder.append(ProGuardWildcardConverter.convertClassPattern(this.extendsClassName));
        }

        if (this.implementsClassName != null) {
            stringBuilder.append(" implements ");
            StringBuilder stringBuilder1;
            String text;
            if (this.implementsAnnotation != null) {
                stringBuilder.append("@");
                stringBuilder.append(ProGuardWildcardConverter.convertClassPattern(this.implementsAnnotation));
                stringBuilder.append(' ');
                stringBuilder1 = stringBuilder;
                text = this.implementsClassName;
            } else {
                stringBuilder1 = stringBuilder;
                text = this.implementsClassName;
            }

            stringBuilder1.append(ProGuardWildcardConverter.convertClassPattern(text));
        }

        return stringBuilder.toString();
    }

    public String getModifiersText(long value) {
        return this.buildModifiersText();
    }

    public void setExtendsClassName(String text, ProGuardConfigTranslator proGuardConfigTranslator) {
        if (this.extendsClassName != null) {
            proGuardConfigTranslator.logWarning(
                    "More than one 'extends' clause in class specification : '" + text + "' will replace '" + this.extendsClassName + "'"
            );
        }

        this.extendsClassName = text;
    }

    public boolean hasFieldSpecs() {
        return !this.fieldSpecs.isEmpty();
    }

    public boolean hasMethodSpecs() {
        return !this.methodSpecs.isEmpty();
    }
}
