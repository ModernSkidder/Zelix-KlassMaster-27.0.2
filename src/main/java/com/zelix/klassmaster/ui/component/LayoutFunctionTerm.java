package com.zelix.klassmaster.ui.component;

import java.util.StringTokenizer;
import java.util.Vector;

public class LayoutFunctionTerm implements LayoutExpressionNode, LayoutConstraintMarker {
    public boolean resolved;
    public boolean parsed;
    public String functionName;
    public int value;
    public Vector arguments = new Vector();
    public ConstraintLayout layout;
    public String functionText;

    public LayoutFunctionTerm(ConstraintLayout constraintLayout1, String text) {
        this.layout = constraintLayout1;
        this.functionText = text.trim();
    }

    public static boolean isFunctionCall(String text) {
        if (!text.startsWith("max") && !text.startsWith("min")) {
            return false;
        }

        char character = text.charAt(3);
        return character == '(' || character == ' ';
    }

    @Override
    public boolean isContainerLeadingEdge() {
        return false;
    }

    @Override
    public String prepare() {
        this.reset();
        String text = null;
        if (!this.parsed) {
            text = this.parseArguments();
        }

        if (text != null) {
            return text;
        }

        if (this.functionName.equals("max")) {
            this.value = Integer.MIN_VALUE;
        } else {
            this.value = Integer.MAX_VALUE;
        }

        return null;
    }

    @Override
    public void reset() {
        this.resolved = false;
        int index = 0;
        int index2 = 0;

        for (Vector vector = this.arguments; index2 < vector.size(); vector = this.arguments) {
            ((LayoutExpression) this.arguments.elementAt(index)).reset();
            index2 = ++index;
        }
    }

    @Override
    public boolean isContainerTrailingEdge() {
        return false;
    }

    public String parseArguments() {
        this.parsed = true;
        StringTokenizer stringTokenizer = new StringTokenizer(this.functionText, "()");
        this.functionName = stringTokenizer.nextToken().trim();
        String text = stringTokenizer.nextToken();
        StringTokenizer stringTokenizer1 = new StringTokenizer(text, ",");

        while (stringTokenizer1.hasMoreTokens()) {
            String text2 = stringTokenizer1.nextToken();
            LayoutExpression layoutExpression = new LayoutExpression(this.layout, text2);
            String text3 = layoutExpression.prepare();
            if (text3 != null) {
                return text3;
            }

            if (layoutExpression.isContainerRelative()) {
                return "Parse Error: Functions cannot take container properties as operands '" + this.functionText + "'";
            }

            this.arguments.addElement(layoutExpression);
        }

        return null;
    }

    @Override
    public boolean isContainerRelative() {
        return false;
    }

    @Override
    public int getValue() {
        return this.value;
    }

    @Override
    public boolean isContainerSizeRelative() {
        return false;
    }

    @Override
    public boolean tryEvaluate(Object context) {
        boolean flag = (Boolean) context;
        if (this.resolved) {
            return true;
        }

        int index = 0;
        int bc = index;

        for (Vector vector1 = this.arguments; bc < vector1.size(); vector1 = this.arguments) {
            LayoutExpression layoutExpression = (LayoutExpression) this.arguments.elementAt(index);
            if (!layoutExpression.tryEvaluate(flag)) {
                return false;
            }

            bc = ++index;
        }

        index = 0;
        bc = 0;

        for (Vector vector = this.arguments; bc < vector.size(); vector = this.arguments) {
            LayoutExpression layoutExpression1 = (LayoutExpression) this.arguments.elementAt(index);
            int value = layoutExpression1.getValue();
            if (this.functionName.equals("max")) {
                this.value = Math.max(value, this.value);
            } else {
                this.value = Math.min(value, this.value);
            }

            bc = ++index;
        }

        this.resolved = true;
        return true;
    }
}
