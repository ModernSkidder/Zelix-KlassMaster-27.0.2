package com.zelix.klassmaster.ui.component;

import com.zelix.klassmaster.exceptions.ZKMRuntimeException;
import com.zelix.klassmaster.ui.dialog.CopyableMessageDialog;
import com.zelix.klassmaster.ui.dialog.EscapeClosableDialog;
import com.zelix.klassmaster.ui.dialog.MessageBoxDialog;

import javax.swing.*;
import java.awt.*;
import java.lang.reflect.InvocationTargetException;

public class SwingUtils {
    public static final Class[] EMPTY_CLASS_ARRAY = new Class[0];
    public static final String LINE_SEPARATOR = System.getProperty("line.separator", "\n");

    private SwingUtils() {}

    public static EscapeClosableDialog createMessageDialog(JFrame jFrame, String text, String text2, String text3) {
        return text3.length() > 150 ? new CopyableMessageDialog(jFrame, text, text2, text3) : new MessageBoxDialog(jFrame, text, text3);
    }

    public static boolean isNearBlack(Color color) {
        return color.getRed() + color.getBlue() + color.getGreen() < 50;
    }

    public static void setVisibleOnEdt(Window window1) {
        if (SwingUtilities.isEventDispatchThread()) {
            window1.setVisible(true);
        } else {
            try {
                SwingUtilities.invokeAndWait(new SetWindowVisibleTask(window1));
            } catch (InterruptedException interruptedException) {
                throw new ZKMRuntimeException(interruptedException.getMessage() + " " + window1.getClass().getName());
            } catch (InvocationTargetException invocationTargetException) {
                throw new ZKMRuntimeException(invocationTargetException.getTargetException().getMessage() + " " + window1.getClass().getName());
            }
        }
    }

    public static void setHtmlText(JEditorPane jEditorPane, String text2) {
        jEditorPane.setContentType("text/html");
        jEditorPane.setText(text2);
        jEditorPane.setCaretPosition(0);
    }

    public static boolean hasContrast(Color color, Color color1, int count) {
        int red = color.getRed();
        int blue = color.getBlue();
        int green = color.getGreen();
        int be = color1.getRed();
        int bf = color1.getBlue();
        int bg = color1.getGreen();
        int bh = Math.abs(red - be);
        bh += Math.abs(blue - bf);
        bh += Math.abs(green - bg);
        int bj = Math.abs(red - be);
        int bi = bj;
        bj = Math.abs(blue - bf);
        if (bj > bi) {
            bi = bj;
        }

        bj = Math.abs(green - bg);
        if (bj > bi) {
            bi = bj;
        }

        return bh >= count || bi > count * 2 / 3;
    }

    public static void setHtmlTextOnEdt(JEditorPane jEditorPane, String text) {
        if (SwingUtilities.isEventDispatchThread()) {
            setHtmlText(jEditorPane, text);
        } else {
            SwingUtilities.invokeLater(new SetEditorTextTask(jEditorPane, text));
        }
    }

    public static void packOnEdt(Window window1) {
        if (SwingUtilities.isEventDispatchThread()) {
            window1.pack();
        } else {
            try {
                SwingUtilities.invokeAndWait(new WindowPackTask(window1));
            } catch (InterruptedException interruptedException) {
                throw new ZKMRuntimeException(interruptedException.getMessage() + " " + window1.getClass().getName());
            } catch (InvocationTargetException invocationTargetException) {
                throw new ZKMRuntimeException(invocationTargetException.getTargetException().getMessage() + " " + window1.getClass().getName());
            }
        }
    }

    public static boolean isNearWhite(Color color) {
        int value = color.getRed() + color.getBlue() + color.getGreen();
        return 765 - value < 50;
    }

    public static void requestFocusCompat(Component component) {
        try {
            component.getClass().getMethod("requestFocusInWindow", EMPTY_CLASS_ARRAY).invoke(component, EMPTY_CLASS_ARRAY);
        } catch (Throwable throwable) {
            component.requestFocus();
        }
    }

    public static void applyHtmlText(JEditorPane jEditorPane, String text) {
        setHtmlText(jEditorPane, text);
    }

    public static boolean isDark(Color color) {
        return color.getRed() + color.getBlue() + color.getGreen() < 255;
    }

    public static boolean hasStrongContrast(Color color, Color color1) {
        return hasContrast(color, color1, 150);
    }

    public static void requestFocusOnEdt(Component focusRequestRunnable) {
        if (SwingUtilities.isEventDispatchThread()) {
            requestFocusCompat(focusRequestRunnable);
        } else {
            SwingUtilities.invokeLater(new FocusRequestRunnable(focusRequestRunnable));
        }
    }

    public static void requestFocusNow(Component component) {
        requestFocusCompat(component);
    }
}
