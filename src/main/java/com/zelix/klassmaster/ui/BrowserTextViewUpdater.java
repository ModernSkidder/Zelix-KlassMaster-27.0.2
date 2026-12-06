package com.zelix.klassmaster.ui;

import com.zelix.GuiResources;
import com.zelix.klassmaster.classfile.ClassFileComponent;
import com.zelix.klassmaster.classfile.FieldInfo;
import com.zelix.klassmaster.classfile.MethodInfo;
import com.zelix.klassmaster.classfile.ProgramClass;
import com.zelix.klassmaster.config.HiddenOptionFlags;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.exceptions.ZKMProcessingException;
import com.zelix.klassmaster.ui.component.EdtCallback;
import com.zelix.klassmaster.ui.component.EdtCallbackInvoker;
import com.zelix.klassmaster.ui.component.SelectionHolder;
import com.zelix.klassmaster.ui.component.ZKMScrollPane;
import com.zelix.klassmaster.util.MutableInt;
import com.zelix.klassmaster.util.NodeVisitor;
import com.zelix.klassmaster.util.ObservableModel;

import javax.swing.*;
import java.io.IOException;

public class BrowserTextViewUpdater implements NodeVisitor, EdtCallback {
    public static final String LINE_SEPARATOR = HiddenOptionFlags.LINE_SEPARATOR;
    public static final String TRUNCATED_NOTICE = LINE_SEPARATOR + LINE_SEPARATOR + "Only the first " + 512000 + " bytes shown";
    public SelectionHolder selectionHolder;
    public JTextArea textArea;
    public ZKMScrollPane scrollPane;

    public BrowserTextViewUpdater(SelectionHolder selectionHolder1, JTextArea jTextArea, ZKMScrollPane zkmScrollPane) {
        this.selectionHolder = selectionHolder1;
        this.textArea = jTextArea;
        this.scrollPane = zkmScrollPane;
        this.textArea.setEditable(false);
        selectionHolder1.addObserver(this);
    }

    @Override
    public void handleChangeOnEdt(Object selectionHolder2, Object mutableInt, Object context,
            Object context2) throws ZKMException, IOException {
        ClassFileComponent classFileComponent = (ClassFileComponent) ((SelectionHolder) selectionHolder2).getSelectedNode();
        if (classFileComponent != null) {
            if (mutableInt != null && mutableInt instanceof MutableInt && ((MutableInt) mutableInt).getValue() == 3 && classFileComponent instanceof ProgramClass) {
                return;
            }

            try {
                String text = classFileComponent.formatDeclaration();
                String text2;
                char character;
                char character2;
                if (text.length() > 512000) {
                    text = text.substring(0, 512000) + TRUNCATED_NOTICE;
                    text2 = text;
                    character = 0;
                    character2 = '?';
                } else {
                    text2 = text;
                    character = 0;
                    character2 = '?';
                }

                text = text2.replace(character, character2);
                this.textArea.setText(text);
                this.textArea.setCaretPosition(0);
                if (classFileComponent instanceof ProgramClass) {
                    this.textArea.setToolTipText(GuiResources.getTooltipText("BROWSER_VIEW_CLASS"));
                } else if (classFileComponent instanceof FieldInfo) {
                    this.textArea.setToolTipText(GuiResources.getTooltipText("BROWSER_VIEW_FIELD"));
                } else if (classFileComponent instanceof MethodInfo) {
                    this.textArea.setToolTipText(GuiResources.getTooltipText("BROWSER_VIEW_METHOD"));
                } else {
                    this.textArea.setToolTipText("");
                }
            } catch (ZKMProcessingException zkmProcessingException) {}
        } else {
            this.textArea.setText("");
        }
    }

    @Override
    public void handleObservedChange(ObservableModel observableModel1, Object edtCallbackInvoker,
            Object edtCallbackInvoker2, Object edtCallbackInvoker3) throws ZKMException, IOException {
        new EdtCallbackInvoker(this, observableModel1, edtCallbackInvoker, edtCallbackInvoker2, edtCallbackInvoker3);
    }
}
