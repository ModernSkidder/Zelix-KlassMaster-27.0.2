package com.zelix.klassmaster.ui.component;

import com.zelix.klassmaster.ui.dialog.EscapeClosableFrame;

import javax.swing.*;
import java.awt.*;

public class DisableableListItem extends ListItemWrapper {
    static {
        try {
            staticInit();
        } catch (Exception exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    public boolean disabled;

    public DisableableListItem(Object context, boolean disabled) {
        super(context);
        this.disabled = disabled;
    }

    private static void staticInit() {}

    @Override
    public void applyRenderStyle(Component component, JList jList, boolean flag) {
        if (this.disabled) {
            Color color = component.getForeground();
            Color color1 = component.getBackground();
            Color color2 = jList.getSelectionForeground();
            Color color3 = jList.getSelectionBackground();
            Color color4 = UIManager.getColor("Button.disabledForeground");
            if (color4 != null
                    && color4 instanceof Color
                    && (flag || SwingUtils.hasStrongContrast(color, color4))
                    && (flag || SwingUtils.hasStrongContrast(color1, color4))
                    && (!flag || SwingUtils.hasStrongContrast(color2, color4))
                    && (!flag || SwingUtils.hasStrongContrast(color3, color4))) {
                component.setForeground(color4);
                return;
            }

            color4 = UIManager.getColor("Menu.disabledForeground");
            if (color4 != null
                    && color4 instanceof Color
                    && (flag || SwingUtils.hasStrongContrast(color, color4))
                    && (flag || SwingUtils.hasStrongContrast(color1, color4))
                    && (!flag || SwingUtils.hasStrongContrast(color2, color4))
                    && (!flag || SwingUtils.hasStrongContrast(color3, color4))) {
                component.setForeground(color4);
                return;
            }

            Color color5;
            if (!flag && (SwingUtils.isNearBlack(color) || SwingUtils.isNearWhite(color))
                    || flag && (SwingUtils.isNearBlack(color1) || SwingUtils.isNearWhite(color2))) {
                if (!flag) {
                    if (SwingUtils.isDark(color3)) {
                        color5 = Color.gray;
                    } else {
                        color5 = Color.lightGray;
                    }
                } else if (SwingUtils.isDark(color1)) {
                    color5 = Color.gray;
                } else {
                    color5 = Color.lightGray;
                }
            } else if (flag) {
                color5 = this.adjustBrightness(color2, color2);
            } else {
                color5 = this.adjustBrightness(color, color);
            }

            if (SwingUtils.hasStrongContrast(color1, color5)) {
                component.setForeground(color5);
                return;
            }

            byte value = 100;
            int index = 0;

            do {
                if (flag) {
                    color5 = this.adjustBrightness(color5, color2);
                } else {
                    color5 = this.adjustBrightness(color5, color);
                }

                if ((flag || SwingUtils.hasContrast(color, color5, value))
                        && (flag || SwingUtils.hasContrast(color1, color5, value))
                        && (!flag || SwingUtils.hasContrast(color2, color5, value))) {
                    if (!flag) {
                        component.setForeground(color5);
                        return;
                    }

                    if (SwingUtils.hasContrast(color3, color5, value)) {
                        component.setForeground(color5);
                        return;
                    }
                }
            } while (index++ < 3);
        }
    }

    @Override
    public boolean equals(Object disableableListItem) {
        int controlValue = EscapeClosableFrame.getControlValue();
        boolean flag = disableableListItem instanceof DisableableListItem;
        if (controlValue != 0) {
            if (flag) {
                return super.item.equals(((DisableableListItem) disableableListItem).item);
            }

            flag = false;
        }

        return flag;
    }

    public boolean isDisabled() {
        return this.disabled;
    }

    public Color adjustBrightness(Color color, Color color1) {
        return !SwingUtils.isNearWhite(color1) ? color.brighter() : color.darker();
    }
}
