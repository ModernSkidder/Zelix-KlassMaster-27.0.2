package com.zelix.klassmaster.proguard.config.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.proguard.*;
import com.zelix.klassmaster.proguard.config.parser.ProGuardConfigSimpleNode;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.IOException;
import java.util.*;
import java.util.Map.Entry;

public class ASTMemberSpecification extends ProGuardConfigSimpleNode
        implements ProGuardClassNameClause, ProGuardModifierReceiver, ProGuardNameReceiver {
    public static final Map ACCESS_TO_NEGATED_ACCESS = ZKMUtils.createHashMap();
    public static final Set NEGATED_ACCESS_MODIFIERS = ZKMUtils.createHashSet();

    static {
        ACCESS_TO_NEGATED_ACCESS.put("public", "!public");
        ACCESS_TO_NEGATED_ACCESS.put("protected", "!protected");
        ACCESS_TO_NEGATED_ACCESS.put("package", "!package");
        ACCESS_TO_NEGATED_ACCESS.put("private", "!private");
        NEGATED_ACCESS_MODIFIERS.add("!public");
        NEGATED_ACCESS_MODIFIERS.add("!protected");
        NEGATED_ACCESS_MODIFIERS.add("!package");
        NEGATED_ACCESS_MODIFIERS.add("!private");
    }

    public String memberName;
    public String memberType;
    public List argumentTypes;
    public String annotationName;
    public boolean isField = false;
    public boolean isMethod = false;
    public List modifiers = new ArrayList();

    public ASTMemberSpecification() {
        super(75);
    }

    @Override
    public void setName(String text) {
        this.memberName = text;
    }

    public List normalizeAccessModifiers(List list1) {
        List list2 = list1;
        HashSet hashSet = ZKMUtils.createHashSet();
        HashSet hashSet1 = ZKMUtils.createHashSet();
        HashSet hashSet2 = ZKMUtils.createHashSet();
        Iterator iterator = list1.iterator();

        while (iterator.hasNext()) {
            String text = (String) iterator.next();
            if (ACCESS_TO_NEGATED_ACCESS.containsKey(text)) {
                hashSet.add(text);
            } else if (NEGATED_ACCESS_MODIFIERS.contains(text)) {
                hashSet1.add(text);
            } else {
                hashSet2.add(text);
            }
        }

        if (hashSet.size() > 1) {
            list2 = new ArrayList();
            iterator = ACCESS_TO_NEGATED_ACCESS.entrySet().iterator();

            while (iterator.hasNext()) {
                Entry entry = (Entry) iterator.next();
                String text2 = (String) entry.getKey();
                if (!hashSet.contains(text2)) {
                    String text3 = (String) entry.getValue();
                    if (!hashSet1.contains(text3)) {
                        list2.add(text3);
                    }
                }
            }

            iterator = hashSet1.iterator();

            while (iterator.hasNext()) {
                String text4 = (String) iterator.next();
                list2.add(text4);
            }

            iterator = hashSet2.iterator();

            while (iterator.hasNext()) {
                String text5 = (String) iterator.next();
                list2.add(text5);
            }
        }

        return list2;
    }

    public void setArgumentTypes(List list1) {
        this.argumentTypes = list1;
    }

    public void setMemberType(String text) {
        this.memberType = text;
    }

    @Override
    public final void translate(Object context, Object proGuardConfigTranslator2) throws ZKMException, IOException {
        ProGuardConfigTranslator proGuardConfigTranslator = (ProGuardConfigTranslator) proGuardConfigTranslator2;

        for (int i = 0; i < this.jjtGetNumChildren(); i++) {
            this.jjtGetChild(i).translate(this, proGuardConfigTranslator);
        }

        ASTLbraceClause lbraceClause = (ASTLbraceClause) this.jjtGetParent();
        StringBuilder stringBuilder = new StringBuilder();
        if (this.annotationName != null) {
            stringBuilder.append('@');
            stringBuilder.append(ProGuardWildcardConverter.convertClassPattern(this.annotationName));
            stringBuilder.append(' ');
        }

        this.modifiers = this.normalizeAccessModifiers(this.modifiers);
        Iterator iterator = this.modifiers.iterator();

        while (iterator.hasNext()) {
            String text = (String) iterator.next();
            stringBuilder.append(text);
            stringBuilder.append(' ');
        }

        if (this.memberType != null
                && this.memberType.indexOf("*") == -1
                && this.memberType.indexOf("?") == -1
                && this.memberType.indexOf("%") == -1
                && this.memberType.indexOf(60) == -1) {
            stringBuilder.append(this.memberType);
            stringBuilder.append(' ');
        }

        if (this.isField) {
            stringBuilder.append(ProGuardWildcardConverter.convertFieldPattern(this.memberName));
        } else {
            stringBuilder.append(ProGuardWildcardConverter.convertMethodPattern(this.memberName));
        }

        if (this.isField) {
            lbraceClause.addFieldSpec(stringBuilder.toString());
        }

        if (this.isMethod) {
            stringBuilder.append('(');
            int index = 0;
            int bc = index;

            for (List list1 = this.argumentTypes; bc < list1.size(); list1 = this.argumentTypes) {
                stringBuilder.append(ProGuardWildcardConverter.convertParameterPattern((String) this.argumentTypes.get(index)));
                if (index < this.argumentTypes.size() - 1) {
                    stringBuilder.append(',');
                }

                bc = ++index;
            }

            stringBuilder.append(')');
            lbraceClause.addMethodSpec(stringBuilder.toString());
        }
    }

    @Override
    public void setAnnotationName(String text) {
        this.annotationName = text;
    }

    public void markAsField() {
        this.isField = true;
    }

    @Override
    public void addModifier(Object context) {
        this.modifiers.add(context);
    }

    public void markAsMethod() {
        this.isMethod = true;
    }
}
