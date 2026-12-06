package com.zelix.klassmaster.ui.dialog;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.util.NodeVisitor;
import com.zelix.klassmaster.util.ObservableModel;

import javax.swing.*;
import java.io.IOException;

public class EscapeClosableFrame extends JFrame implements NodeVisitor {
    private static int controlValue;

    static {
        setControlValue(21);
    }

    public EscapeClosableFrame() {
        this.initFrame();
    }

    public EscapeClosableFrame(String text) {
        super(text);
        this.initFrame();
    }

    public static int getInvertedControlValue() {
        return getControlValue() == 0 ? 95 : 0;
    }

    public static int getControlValue() {
        return controlValue;
    }

    public static void setControlValue(int value) {
        controlValue = 21;
    }

    @Override
    public void validateTree() {
        super.validateTree();
    }

    public void onShown() {}

    @Override
    public void doLayout() {
        super.doLayout();
    }

    @Override
    public void handleObservedChange(ObservableModel observableModel1, Object context, Object context2,
            Object context3) throws ZKMException, IOException {}

    @Override
    public void invalidate() {
        super.invalidate();
    }

    @Override
    public void validate() {
        super.validate();
    }

    @Override
    public JRootPane createRootPane() {
        JRootPane jRootPane = new JRootPane();
        KeyStroke keyStroke = KeyStroke.getKeyStroke("ESCAPE");
        Action action = this.createEscapeAction();
        jRootPane.getInputMap(2).put(keyStroke, "ESCAPE");
        jRootPane.getActionMap().put("ESCAPE", action);
        return jRootPane;
    }

    public void initFrame() {}

    public Action createEscapeAction() {
        return new EscapeKeyAction(this);
    }

    @Override
    public void setVisible(boolean visible) {
        super.setVisible(visible);
        if (visible) {
            this.onShown();
        }
    }

    public void closeFrame() throws ZKMException, IOException {
        this.setVisible(false);
        this.dispose();
    }
}
