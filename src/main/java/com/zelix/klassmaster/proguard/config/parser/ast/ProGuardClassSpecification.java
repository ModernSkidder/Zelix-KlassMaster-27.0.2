package com.zelix.klassmaster.proguard.config.parser.ast;

import com.zelix.klassmaster.proguard.NamePatternEntry;
import com.zelix.klassmaster.proguard.ProGuardClassNameEntry;
import com.zelix.klassmaster.proguard.ProGuardConfigTranslator;

import java.util.*;

public abstract class ProGuardClassSpecification extends ProGuardOptionNode {
    public String inheritanceText;
    public String modifiersText;
    public String annotationText;
    public ASTIfOption ifOption;
    public List classNameEntries;
    public Set memberSpecs = new LinkedHashSet();
    public List classNamePatterns = new ArrayList();

    public ProGuardClassSpecification(int value) {
        super(value);
    }

    public static String qualifyClassPattern(String text) {
        return text.indexOf(46) > -1 ? text : "*." + text;
    }

    public static String toClassNameOnlyPattern(String text) {
        int count = text.length();
        int index = text.lastIndexOf(46);
        if (index > 0 && index < count - 1 && text.charAt(index + 1) == ')') {
            index++;
        }

        if (index > 0 && index < count - 1) {
            return text.substring(0, index + 1) + "^" + text.substring(index + 1) + "^";
        }
        return text.charAt(0) == '.' && text.charAt(count - 1) == '.' ? text : "*.^" + text + "^";
    }

    public List buildClassNameEntries(ProGuardConfigTranslator proGuardConfigTranslator) {
        ArrayList arrayList = new ArrayList(this.classNamePatterns.size());
        Iterator iterator = this.classNamePatterns.iterator();

        while (iterator.hasNext()) {
            NamePatternEntry namePatternEntry = (NamePatternEntry) iterator.next();
            String text = this.translateClassSpec(namePatternEntry.getPattern(), proGuardConfigTranslator);
            arrayList.add(new ProGuardClassNameEntry(text, namePatternEntry.isNegated(), namePatternEntry.isInList()));
        }

        return arrayList;
    }

    public final void addClassNamePattern(Object context) {
        this.classNamePatterns.add(context);
    }

    public void setIfOption(ASTIfOption ifOption2) {
        this.ifOption = ifOption2;
    }

    public abstract boolean appliesToClass();

    public String translateClassSpec(String text, ProGuardConfigTranslator proGuardConfigTranslator) {
        String text2 = text;
        boolean flag = false;
        ASTLbraceClause lbraceClause = null;
        if (text2.indexOf("<") > -1) {
            if (text2.equals("<1>")) {
                if (this.ifOption != null) {
                    lbraceClause = this.ifOption.getClassSpecClause();
                    List list1 = lbraceClause.getClassNamePatterns();
                    if (list1.size() == 1) {
                        String pattern = ((NamePatternEntry) list1.get(0)).getPattern();
                        if (pattern.equals("*.*")) {
                            text2 = "*.*";
                        } else if (pattern.startsWith("*")) {
                            String text3 = pattern.substring(1);
                            if (text3.length() > 0) {
                                text2 = "<link>" + text3;
                                flag = true;
                            }
                        } else {
                            proGuardConfigTranslator.logWarning(
                                    "Does not support more complicated <n> syntax in '"
                                            + this.getOptionName()
                                            + "' at line "
                                            + this.getLineNumber()
                                            + ". : '"
                                            + text2
                                            + "' : '"
                                            + pattern
                                            + "'. (A)"
                            );
                        }
                    } else {
                        proGuardConfigTranslator.logWarning(
                                "Does not support more complicated <n> syntax in '"
                                        + this.getOptionName()
                                        + "' at line "
                                        + this.getLineNumber()
                                        + ". : '"
                                        + text2
                                        + "' : "
                                        + this.ifOption.classNameEntries.size()
                                        + " (B)"
                        );
                    }
                } else {
                    proGuardConfigTranslator.logWarning(
                            "<n> syntax in '" + this.getOptionName() + "' at line " + this.getLineNumber() + " with no preceding '-if' command. : '" + text2 + "'. (B)"
                    );
                }
            } else {
                proGuardConfigTranslator.logWarning(
                        "Does not support more complicated <n> syntax in '" + this.getOptionName() + "' at line " + this.getLineNumber() + ". : '" + text2 + "'. (C)"
                );
            }
        }

        StringBuilder stringBuilder = new StringBuilder();
        if (lbraceClause != null && lbraceClause.hasAnnotation()) {
            String annotationText2 = lbraceClause.getAnnotationText(6471, 31638, -27990);
            if (flag) {
                proGuardConfigTranslator.logWarning(
                        "Does not support more complicated <n> syntax in '"
                                + this.getOptionName()
                                + "' at line "
                                + this.getLineNumber()
                                + ". : '"
                                + annotationText2
                                + "' : '"
                                + text2
                                + "'. (D)"
                );
            }

            stringBuilder.append(annotationText2);
        }

        if (this.annotationText != null) {
            StringBuilder stringBuilder2;
            String text4;
            if (flag) {
                proGuardConfigTranslator.logWarning(
                        "Does not support more complicated <n> syntax in '"
                                + this.getOptionName()
                                + "' at line "
                                + this.getLineNumber()
                                + ". : '"
                                + this.annotationText
                                + "' : '"
                                + text2
                                + "'. (E)"
                );
                stringBuilder2 = stringBuilder;
                text4 = this.annotationText;
            } else {
                stringBuilder2 = stringBuilder;
                text4 = this.annotationText;
            }

            stringBuilder2.append(text4);
        }

        if (lbraceClause != null && lbraceClause.hasModifiers()) {
            String modifiersText2 = lbraceClause.getModifiersText(103429512437761L);
            if (flag) {
                proGuardConfigTranslator.logWarning(
                        "Does not support more complicated <n> syntax in '"
                                + this.getOptionName()
                                + "' at line "
                                + this.getLineNumber()
                                + ". : '"
                                + text2
                                + "' : '"
                                + modifiersText2
                                + "'. (F)"
                );
            } else {
                stringBuilder.append(modifiersText2);
            }
        }

        if (this.modifiersText != null) {
            if (flag) {
                proGuardConfigTranslator.logWarning(
                        "Does not support more complicated <n> syntax in '"
                                + this.getOptionName()
                                + "' at line "
                                + this.getLineNumber()
                                + ". : '"
                                + text2
                                + "' : '"
                                + this.modifiersText
                                + "'. (G)"
                );
            } else {
                stringBuilder.append(this.modifiersText);
            }
        }

        if (this.appliesToClass()) {
            stringBuilder.append(toClassNameOnlyPattern(text2));
            if (this.memberSpecs.size() == 0 && (lbraceClause == null || !lbraceClause.hasFieldSpecs() && !lbraceClause.hasMethodSpecs())) {
                stringBuilder.setLength(stringBuilder.length() - 1);
            }
        } else {
            stringBuilder.append(qualifyClassPattern(text2));
        }

        int index = lbraceClause != null ? lbraceClause.getFieldSpecs().size() + lbraceClause.getMethodSpecs().size() : 0;
        int count = this.memberSpecs.size();
        if (this.requiresMatchingMembers() && count > 0 || index > 0) {
            if (flag) {
                proGuardConfigTranslator.logWarning(
                        "Does not support more complicated <n> syntax in '" + this.getOptionName() + "' at line " + this.getLineNumber() + ". : '" + text2 + "'. (H)"
                );
            } else {
                stringBuilder.append(" containing {");
                if (count > 1) {
                    stringBuilder.append('(');
                }

                stringBuilder.append(this.buildMemberSpecsText());
                if (count > 1) {
                    stringBuilder.append(')');
                }

                stringBuilder.append("}");
            }
        }

        boolean flag2 = false;
        boolean flag3 = false;
        String text5;
        if (lbraceClause != null) {
            if (lbraceClause.hasInheritanceClause()) {
                String inheritanceText2 = lbraceClause.getInheritanceText(4252833208356L);
                stringBuilder.append(inheritanceText2);
                if (inheritanceText2.indexOf("extends ") > -1) {
                    flag2 = true;
                }

                if (inheritanceText2.indexOf("implements ") > -1) {
                    flag3 = true;
                    text5 = this.inheritanceText;
                } else {
                    text5 = this.inheritanceText;
                }
            } else {
                text5 = this.inheritanceText;
            }
        } else {
            text5 = this.inheritanceText;
        }

        if (text5 != null) {
            if (flag2 && this.inheritanceText.indexOf("extends ") > -1) {
                proGuardConfigTranslator.logWarning(
                        "Does not support more complicated <n> syntax in '"
                                + this.getOptionName()
                                + "' at line "
                                + this.getLineNumber()
                                + ". Two 'extends' clauses : '"
                                + this.inheritanceText
                                + "' : '"
                                + text2
                                + "'. (I)"
                );
            } else {
                StringBuilder stringBuilder1;
                String text6;
                if (flag3) {
                    if (this.inheritanceText.indexOf("implements ") > -1) {
                        proGuardConfigTranslator.logWarning(
                                "Does not support more complicated <n> syntax in '"
                                        + this.getOptionName()
                                        + "' at line "
                                        + this.getLineNumber()
                                        + ". Two 'implements' clauses : '"
                                        + this.inheritanceText
                                        + "' : '"
                                        + text2
                                        + "'. (J)"
                        );
                        return stringBuilder.toString();
                    }

                    stringBuilder1 = stringBuilder;
                    text6 = this.inheritanceText;
                } else {
                    stringBuilder1 = stringBuilder;
                    text6 = this.inheritanceText;
                }

                stringBuilder1.append(text6);
            }
        }

        return stringBuilder.toString();
    }

    public void setInheritanceText(String text) {
        this.inheritanceText = text;
    }

    public void addMemberSpec(Object context) {
        this.memberSpecs.add(context);
    }

    public String buildMemberSpecsText() {
        StringBuilder stringBuilder = new StringBuilder();
        LinkedHashSet linkedHashSet = new LinkedHashSet();
        LinkedHashSet linkedHashSet1;
        Set set1;
        if (this.ifOption != null) {
            ASTLbraceClause lbraceClause = this.ifOption.getClassSpecClause();
            if (lbraceClause.hasFieldSpecs()) {
                linkedHashSet.addAll(lbraceClause.getFieldSpecs());
            }

            if (lbraceClause.hasMethodSpecs()) {
                linkedHashSet.addAll(lbraceClause.getMethodSpecs());
                linkedHashSet1 = linkedHashSet;
                set1 = this.memberSpecs;
            } else {
                linkedHashSet1 = linkedHashSet;
                set1 = this.memberSpecs;
            }
        } else {
            linkedHashSet1 = linkedHashSet;
            set1 = this.memberSpecs;
        }

        linkedHashSet1.addAll(set1);
        int count = linkedHashSet.size();
        int index = 0;

        for (Iterator iterator = linkedHashSet.iterator(); iterator.hasNext(); index++) {
            String text = (String) iterator.next();
            stringBuilder.append(text);
            if (index < count - 1) {
                stringBuilder.append(" && ");
            }
        }

        return stringBuilder.toString();
    }

    public void setModifiersText(String text) {
        this.modifiersText = text;
    }

    public abstract boolean requiresMatchingMembers();

    public void setAnnotationText(String text) {
        this.annotationText = text;
    }
}
