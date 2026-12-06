package com.zelix.klassmaster.ui.component;

import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import java.awt.*;
import java.util.StringTokenizer;

public class ZKMScrollPane extends JScrollPane implements ChangeListener {
    public static final String JAVA_VENDOR = System.getProperty("java.vendor", "Sun");
    public static final String JAVA_VERSION = System.getProperty("java.version");
    public static final String OS_NAME = System.getProperty("os.name");
    public boolean repaintOnScroll;
    public Component viewComponent;

    public ZKMScrollPane(Component component) {
        super(component);
        this.viewComponent = component;
        this.installViewportListener();
    }

    public static boolean needsRepaintWorkaround() {
        if (JAVA_VENDOR.indexOf("Sun") != -1 && OS_NAME.indexOf("Windows") != -1) {
            StringTokenizer stringTokenizer = new StringTokenizer(JAVA_VERSION, ".");
            int index = 0;

            while (stringTokenizer.hasMoreTokens()) {
                String number = stringTokenizer.nextToken();
                switch (index) {
                    case 0:
                        try {
                            int bc = Integer.parseInt(number);
                            if (bc > 1) {
                                return false;
                            }
                        } catch (NumberFormatException numberFormatException1) {
                            return false;
                        }
                    default:
                        index++;
                        break;
                    case 1:
                        try {
                            int value = Integer.parseInt(number);
                            if (value == 3) {
                                return true;
                            }

                            return false;
                        } catch (NumberFormatException numberFormatException) {
                            return false;
                        }
                }
            }
        }

        return false;
    }

    @Override
    public void stateChanged(ChangeEvent changeEvent) {
        if (this.viewComponent != null) {
            this.viewComponent.repaint();
        }
    }

    public void installViewportListener() {
        this.repaintOnScroll = needsRepaintWorkaround();
        this.getViewport().addChangeListener(this);
    }
}
