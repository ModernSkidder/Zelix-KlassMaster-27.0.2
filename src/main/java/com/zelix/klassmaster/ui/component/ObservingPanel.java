package com.zelix.klassmaster.ui.component;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.util.NodeVisitor;
import com.zelix.klassmaster.util.ObservableModel;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;

public class ObservingPanel extends JPanel implements NodeVisitor {
    private static String fontName;
    private static long fontSize;

    static {
        try {
            staticInit();
        } catch (Exception exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    public ObservingPanel() {
        this.setFont(new Font(fontName, 0, (int) fontSize));
    }

    private static void staticInit() {
        fontName = "Dialog";
        fontSize = 7341899237031936012L;
    }

    @Override
    public void handleObservedChange(ObservableModel observableModel1, Object context, Object context2,
            Object context3) throws ZKMException, IOException {}
}
