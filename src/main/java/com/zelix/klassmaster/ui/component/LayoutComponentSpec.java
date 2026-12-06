package com.zelix.klassmaster.ui.component;

import java.awt.*;

public class LayoutComponentSpec implements LayoutConstraintMarker {
    public Point cachedLocation;
    public int bottomPad;
    public Dimension cachedSize;
    public int rightPad;
    public LayoutExpression[] preferredSizeExpressions;
    public LayoutExpression[] expressions = new LayoutExpression[10];
    public Integer[] values = new Integer[10];
    public String componentName;
    public Component component;
    public ConstraintLayout layout;

    public LayoutComponentSpec(String text, Component component2, ConstraintLayout constraintLayout1) {
        this.componentName = text;
        this.component = component2;
        this.layout = constraintLayout1;
    }

    public int getBottomPad() {
        return this.bottomPad;
    }

    public boolean isBoundsResolved() {
        return this.values[0] != null && this.values[1] != null && this.values[3] != null && this.values[2] != null;
    }

    public boolean areExpressionsResolved(boolean flag) {
        int index = 0;
        int index2 = 0;

        for (byte bc = 10; index2 < bc; bc = 10) {
            LayoutExpression layoutExpression = this.expressions[index];
            if (layoutExpression != null && !layoutExpression.tryEvaluate(flag)) {
                return false;
            }

            index2 = ++index;
        }

        return true;
    }

    public void evaluateProperty(int index, LayoutExpression[] layoutExpressions, boolean[] flags, boolean flag) {
        if (this.values[index] == null) {
            LayoutExpression layoutExpression = layoutExpressions[index];
            if (layoutExpression != null && layoutExpression.tryEvaluate(flag)) {
                this.values[index] = layoutExpression.getValue();
                flags[0] = true;
            }
        }
    }

    public int getRightPad() {
        return this.rightPad;
    }

    public void reset() {
        this.cachedSize = null;
        this.cachedLocation = null;
        int index = 0;
        int bc = 0;

        for (byte bd = 10; bc < bd; bd = 10) {
            this.values[index] = null;
            bc = ++index;
        }

        index = 0;
        bc = 0;

        for (byte count = 10; bc < count; count = 10) {
            LayoutExpression layoutExpression = this.expressions[index];
            if (layoutExpression != null) {
                layoutExpression.reset();
            }

            bc = ++index;
        }
    }

    public String toDebugString() {
        StringBuffer stringBuffer = new StringBuffer(this.componentName + " : {");
        int index = 0;
        int bc = 0;

        for (byte bd = 10; bc < bd; bd = 10) {
            LayoutExpression layoutExpression = this.expressions[index];
            if (layoutExpression != null) {
                stringBuffer.append(" " + ConstraintLayout.getPropertyName(index) + "=" + layoutExpression.getExpressionText());
            }

            bc = ++index;
        }

        stringBuffer.append("} {");
        index = 0;
        bc = 0;

        for (byte count = 10; bc < count; count = 10) {
            stringBuffer.append(" " + ConstraintLayout.getPropertyName(index) + "=" + this.values[index]);
            bc = ++index;
        }

        stringBuffer.append("}");
        return stringBuffer.toString();
    }

    public String getComponentName() {
        return this.componentName;
    }

    public int getPropertyValue(int index) {
        if (index == 10) {
            return this.component.getPreferredSize().width;
        }
        return index == 11 ? this.component.getPreferredSize().height : this.values[index];
    }

    public Point getBottomRight() {
        return new Point(this.values[5], this.values[4]);
    }

    public boolean isPropertyResolved(int index) {
        return index == 10 || index == 11 ? true : this.values[index] != null;
    }

    public void deriveProperty(int index, LayoutExpression[] layoutExpressions, boolean[] flags) {
        if (layoutExpressions[index] == null && this.values[index] == null) {
            int value = Integer.MIN_VALUE;
            switch (index) {
                case 0:
                    if (layoutExpressions[3] != null && layoutExpressions[5] != null) {
                        if (this.values[3] != null && this.values[5] != null) {
                            value = this.values[5] - this.values[3];
                        }
                    } else if (layoutExpressions[3] != null && layoutExpressions[6] != null) {
                        if (this.values[3] != null && this.values[6] != null) {
                            value = (this.values[6] - this.values[3]) * 2;
                        }
                    } else {
                        Component component3;
                        if (layoutExpressions[6] != null) {
                            if (layoutExpressions[5] != null) {
                                if (this.values[6] != null && this.values[5] != null) {
                                    value = (this.values[5] - this.values[6]) * 2;
                                }
                                break;
                            }

                            component3 = this.component;
                        } else {
                            component3 = this.component;
                        }

                        value = component3.getPreferredSize().width;
                        LayoutExpression layoutExpression1 = this.expressions[8];
                        if (layoutExpression1 != null) {
                            value = Math.max(value, layoutExpression1.getValue());
                        }
                    }
                    break;
                case 1:
                    if (layoutExpressions[4] != null && layoutExpressions[2] != null) {
                        if (this.values[4] != null && this.values[2] != null) {
                            value = this.values[4] - this.values[2];
                        }
                    } else if (layoutExpressions[2] != null && layoutExpressions[7] != null) {
                        if (this.values[7] != null && this.values[2] != null) {
                            value = (this.values[7] - this.values[2]) * 2;
                        }
                    } else {
                        Component component4;
                        if (layoutExpressions[7] != null) {
                            if (layoutExpressions[4] != null) {
                                if (this.values[7] != null && this.values[4] != null) {
                                    value = (this.values[4] - this.values[7]) * 2;
                                }
                                break;
                            }

                            component4 = this.component;
                        } else {
                            component4 = this.component;
                        }

                        value = component4.getPreferredSize().height;
                        LayoutExpression layoutExpression = this.expressions[9];
                        if (layoutExpression != null) {
                            value = Math.max(value, layoutExpression.getValue());
                        }
                    }
                    break;
                case 2:
                    if (layoutExpressions[7] == null && layoutExpressions[4] == null) {
                        value = 0;
                    } else {
                        if (this.values[1] == null) {
                            return;
                        }

                        int bh = this.values[1];
                        if (this.values[4] != null) {
                            value = this.values[4] - bh;
                        } else if (this.values[7] != null) {
                            value = this.values[7] - bh / 2;
                        }
                    }
                    break;
                case 3:
                    if (layoutExpressions[6] == null && layoutExpressions[5] == null) {
                        value = 0;
                    } else {
                        if (this.values[0] == null) {
                            return;
                        }

                        int bg = this.values[0];
                        if (this.values[5] != null) {
                            value = this.values[5] - bg;
                        } else if (this.values[6] != null) {
                            value = this.values[6] - bg / 2;
                        }
                    }
                    break;
                case 4:
                    if (this.values[1] == null) {
                        return;
                    }

                    int bc = this.values[1];
                    if (this.values[2] != null) {
                        value = this.values[2] + bc;
                    } else if (this.values[7] != null) {
                        value = this.values[7] + bc / 2;
                    }
                    break;
                case 5:
                    if (this.values[0] == null) {
                        return;
                    }

                    int bd = this.values[0];
                    if (this.values[3] != null) {
                        value = this.values[3] + bd;
                    } else if (this.values[6] != null) {
                        value = this.values[6] + bd / 2;
                    }
                    break;
                case 6:
                    if (this.values[0] == null) {
                        return;
                    }

                    int bf = this.values[0];
                    if (this.values[3] != null) {
                        value = this.values[3] + bf / 2;
                    } else if (this.values[5] != null) {
                        value = this.values[5] - bf / 2;
                    }
                    break;
                case 7:
                    if (this.values[1] == null) {
                        return;
                    }

                    int be = this.values[1];
                    if (this.values[2] != null) {
                        value = this.values[2] + be / 2;
                    } else if (this.values[4] != null) {
                        value = this.values[4] - be / 2;
                    }
            }

            if (value != Integer.MIN_VALUE) {
                flags[0] = true;
                this.values[index] = value;
            }
        }
    }

    public Point getLocation() {
        return new Point(this.values[3], this.values[2]);
    }

    public String validateExpressions() {
        this.cachedSize = null;
        this.cachedLocation = null;
        int index = 0;
        int index2 = 0;

        for (byte bc = 10; index2 < bc; bc = 10) {
            LayoutExpression layoutExpression = this.expressions[index];
            if (layoutExpression != null) {
                String text = layoutExpression.prepare();
                if (text != null) {
                    return text;
                }
            }

            index2 = ++index;
        }

        return null;
    }

    public boolean resolveProperties(boolean flag, LayoutExpression[] layoutExpressions) {
        boolean[] array = new boolean[]{false};
        int index = 0;
        int bd = 0;

        for (byte be = 10; bd < be; be = 10) {
            this.evaluateProperty(index, layoutExpressions, array, flag);
            bd = ++index;
        }

        boolean flag2 = false;

        for (boolean flag3 = true; flag3; flag2 = flag3 ? true : flag2) {
            boolean[] array2 = new boolean[]{false};
            int index2 = 0;
            bd = 0;

            for (byte bc = 8; bd < bc; bc = 8) {
                this.deriveProperty(index2, layoutExpressions, array2);
                bd = ++index2;
            }

            flag3 = array2[0];
        }

        return array[0] || flag2;
    }

    public String setProperty(String text, String text2) {
        int propertyIndex = ConstraintLayout.getPropertyIndex(text);
        this.expressions[propertyIndex] = new LayoutExpression(this.layout, text2);
        return null;
    }

    public boolean resolve(boolean flag) {
        return this.resolveProperties(flag, this.expressions);
    }

    public Dimension getSize() {
        return new Dimension(this.values[0], this.values[1]);
    }

    public boolean resolvePreferredSize() {
        if (this.preferredSizeExpressions == null) {
            this.preferredSizeExpressions = new LayoutExpression[10];
            System.arraycopy(this.expressions, 0, this.preferredSizeExpressions, 0, 10);
            int index = 0;
            int index2 = 0;

            for (byte bc = 10; index2 < bc; bc = 10) {
                LayoutExpression layoutExpression = this.preferredSizeExpressions[index];
                if (layoutExpression != null && !layoutExpression.isResolved()) {
                    if (layoutExpression.isContainerSizeRelative()) {
                        this.preferredSizeExpressions[index] = null;
                    } else if (layoutExpression.isContainerTrailingEdge()) {
                        if (layoutExpression.getContainerPropertyIndex() == 5) {
                            this.rightPad = layoutExpression.getPaddingValue();
                        } else {
                            this.bottomPad = layoutExpression.getPaddingValue();
                        }

                        this.preferredSizeExpressions[index] = null;
                    } else if (layoutExpression.isContainerLeadingEdge()) {
                        layoutExpression.tryEvaluate(true);
                    }
                }

                index2 = ++index;
            }
        }

        boolean flag = false;

        while (this.resolveProperties(false, this.preferredSizeExpressions)) {
            flag = true;
        }

        return flag;
    }
}
