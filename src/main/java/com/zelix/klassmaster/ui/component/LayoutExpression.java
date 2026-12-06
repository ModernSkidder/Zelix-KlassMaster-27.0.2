package com.zelix.klassmaster.ui.component;

import java.util.ArrayList;
import java.util.List;
import java.util.StringTokenizer;

public class LayoutExpression implements LayoutExpressionNode, LayoutConstraintMarker {
    static {
        try {
            staticInit();
        } catch (Exception exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    public boolean resolved;
    public int value;
    public boolean parsed;
    public List operands = new ArrayList();
    public List operators = new ArrayList();
    public ConstraintLayout layout;
    public String expressionText;

    public LayoutExpression(ConstraintLayout constraintLayout1, String text) {
        this.layout = constraintLayout1;
        this.expressionText = text;
    }

    private static void staticInit() {}

    public boolean isOperator(String text) {
        return text.equals("+") || text.equals("-") || text.equals("*") || text.equals("/");
    }

    @Override
    public boolean tryEvaluate(Object context) {
        boolean flag = (Boolean) context;
        if (!this.resolved) {
            this.resolved = true;
            int index = 0;
            int bc = 0;

            for (List list1 = this.operands; bc < list1.size(); list1 = this.operands) {
                int value2 = 0;
                LayoutExpressionNode layoutExpressionNode = (LayoutExpressionNode) this.operands.get(index);
                if (layoutExpressionNode.tryEvaluate(flag)) {
                    value2 = layoutExpressionNode.getValue();
                } else {
                    this.resolved = false;
                }

                if (this.resolved) {
                    if (index == 0) {
                        this.value = value2;
                    } else {
                        String text = (String) this.operators.get(index - 1);
                        this.value = this.applyOperator(this.value, value2, text);
                    }
                }

                bc = ++index;
            }
        }

        return this.resolved;
    }

    @Override
    public boolean isContainerRelative() {
        return ((LayoutExpressionNode) this.operands.get(0)).isContainerRelative();
    }

    public int getPaddingValue() {
        int value2 = 0;
        int index = 1;
        int bd = 1;

        for (List list1 = this.operands; bd < list1.size(); list1 = this.operands) {
            LayoutExpressionNode layoutExpressionNode = (LayoutExpressionNode) this.operands.get(index);
            if (layoutExpressionNode.tryEvaluate(false)) {
                int value = layoutExpressionNode.getValue();
                String text = (String) this.operators.get(index - 1);
                value2 = this.applyOperator(value2, value, text);
            }

            bd = ++index;
        }

        return value2 * -1;
    }

    @Override
    public void reset() {
        int index = 0;
        int index2 = 0;

        for (List list1 = this.operands; index2 < list1.size(); list1 = this.operands) {
            ((LayoutExpressionNode) this.operands.get(index)).reset();
            index2 = ++index;
        }

        this.resolved = false;
        this.value = Integer.MIN_VALUE;
    }

    public String parseExpression() {
        this.parsed = true;
        StringTokenizer stringTokenizer = new StringTokenizer(this.expressionText, "+-*/", true);

        while (stringTokenizer.hasMoreTokens()) {
            String number = stringTokenizer.nextToken().trim();
            if (this.isOperator(number)) {
                this.operators.add(number);
            } else {
                int value2 = number.indexOf(".");
                LayoutExpressionNode layoutExpressionNode;
                if (LayoutFunctionTerm.isFunctionCall(number)) {
                    LayoutFunctionTerm layoutFunctionTerm = new LayoutFunctionTerm(this.layout, number);
                    String text = layoutFunctionTerm.prepare();
                    if (text != null) {
                        return text;
                    }

                    layoutExpressionNode = layoutFunctionTerm;
                } else if (value2 != -1) {
                    String text2 = number.substring(0, value2).trim();
                    String text3 = number.substring(value2 + 1).trim();
                    int propertyIndex = ConstraintLayout.getPropertyIndex(text3);
                    if (text2.equals("container")) {
                        layoutExpressionNode = new LayoutConstantTerm(this.layout, propertyIndex);
                    } else {
                        LayoutComponentSpec layoutComponentSpec = this.layout.getComponentSpec(text2);
                        layoutExpressionNode = new LayoutConstraintRef(layoutComponentSpec, propertyIndex);
                    }
                } else if (Character.isDigit(number.charAt(0))) {
                    try {
                        int bc = Integer.parseInt(number);
                        layoutExpressionNode = new LayoutNumberTerm(bc);
                    } catch (NumberFormatException numberFormatException) {
                        return "Parse error '" + this.expressionText + "'";
                    }
                } else {
                    LayoutExpression layoutExpression1 = this.layout.getVariable(number);
                    String text4 = layoutExpression1.prepare();
                    if (text4 != null) {
                        return text4;
                    }

                    layoutExpressionNode = layoutExpression1;
                }

                this.operands.add(layoutExpressionNode);
                if (this.operands.size() > 1 && layoutExpressionNode.isContainerRelative()) {
                    return "Parse error. Only the first operand can be container relative : '" + number + "' in '" + this.expressionText + "'";
                }
            }
        }

        return null;
    }

    @Override
    public boolean isContainerSizeRelative() {
        return ((LayoutExpressionNode) this.operands.get(0)).isContainerSizeRelative();
    }

    public int applyOperator(int value2, int value3, String text) {
        if (text.equals("+")) {
            return value2 + value3;
        } else if (text.equals("-")) {
            return value2 - value3;
        } else {
            return text.equals("*") ? value2 * value3 : value2 / value3;
        }
    }

    public String getExpressionText() {
        return this.expressionText;
    }

    public boolean isResolved() {
        return this.resolved;
    }

    public int getContainerPropertyIndex() {
        LayoutExpressionNode layoutExpressionNode = (LayoutExpressionNode) this.operands.get(0);
        return layoutExpressionNode instanceof LayoutConstantTerm ? ((LayoutConstantTerm) layoutExpressionNode).getPropertyIndex() : 0;
    }

    @Override
    public boolean isContainerLeadingEdge() {
        return ((LayoutExpressionNode) this.operands.get(0)).isContainerLeadingEdge();
    }

    @Override
    public int getValue() {
        return this.value;
    }

    @Override
    public boolean isContainerTrailingEdge() {
        return ((LayoutExpressionNode) this.operands.get(0)).isContainerTrailingEdge();
    }

    @Override
    public String prepare() {
        this.reset();
        return !this.parsed ? this.parseExpression() : null;
    }
}
