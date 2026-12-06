package com.zelix.klassmaster.ui.dialog;

import com.zelix.klassmaster.KlassMaster;
import com.zelix.klassmaster.config.PersistedStringList;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.exceptions.ZKMRuntimeException;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.ZKMScriptTokenMgrError;
import com.zelix.klassmaster.script.parser.ZKMScriptParseException;
import com.zelix.klassmaster.script.parser.ZKMScriptParser;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;
import com.zelix.klassmaster.script.parser.ast.ASTRenameFilterParameter;
import com.zelix.klassmaster.script.parser.ast.ASTSingleRenameFilterParameter;
import com.zelix.klassmaster.ui.ZKMMainWindow;
import com.zelix.klassmaster.ui.component.*;
import com.zelix.klassmaster.util.DialogCallback;
import com.zelix.klassmaster.util.OrderedIndexedMap;
import com.zelix.klassmaster.util.ParamEditorMarker;

import javax.swing.*;
import java.awt.*;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.Enumeration;

public abstract class ParameterListDialog extends EscapeClosableFrame implements ParamEditorMarker {
    public boolean removingItem;
    public String lastSelectedParameter;
    public JButton cancelBtn;
    public JTextArea explanationArea;
    public SelfRenderingList paramList;
    public JButton mainDeleteBtn;
    public DefaultListModel paramListModel;
    public boolean closedByButton;
    public JButton mainModifyBtn;
    public JButton mainAddBtn;
    public JButton okBtn;
    public int editIndex;
    public OrderedIndexedMap paramIndexMap;
    public JButton helpBtn;
    public BevelBorderPanel mainPnl = new BevelBorderPanel(true);
    public ZKMMainWindow mainWindow;
    public DialogCallback callback;
    public ScriptEnvironment scriptEnvironment;
    public int paramKind;

    public ParameterListDialog(ZKMMainWindow zkmMainWindow, ScriptEnvironment scriptEnvironment1,
            DialogCallback dialogCallback1, int paramKind) {
        this.mainWindow = zkmMainWindow;
        this.callback = dialogCallback1;
        this.scriptEnvironment = scriptEnvironment1;
        this.paramKind = paramKind;
    }

    @Override
    public final Action createEscapeAction() {
        return new ExclusionDialogCancelAction(this);
    }

    public final void removeParameter(String text) throws ZKMException, IOException {
        this.removeParameterAt(this.paramIndexMap.indexOfKey(text));
    }

    public boolean canAccept() throws ZKMException, IOException {
        return true;
    }

    public final void showDefaultCursor() {
        Cursor cursor1 = Cursor.getDefaultCursor();
        this.setCursor(cursor1);
        this.explanationArea.setCursor(cursor1);
    }

    public final void showWaitCursor() {
        Cursor cursor1 = new Cursor(3);
        this.setCursor(cursor1);
        this.explanationArea.setCursor(cursor1);
    }

    public final void initComponents(String title) throws ZKMException, IOException {
        this.setTitle(title);
        Container container1 = this.getContentPane();
        ConstraintLayout constraintLayout1 = new ConstraintLayout(container1);
        container1.setLayout(constraintLayout1);
        ParamDialogWindowCloser paramDialogWindowCloser = new ParamDialogWindowCloser(this);
        this.addWindowListener(paramDialogWindowCloser);
        container1.add(this.mainPnl, "mainPnl");
        this.buildMainPanel();
        this.loadParameters(container1);
        this.layoutButtons(constraintLayout1, container1);
        this.initToolTips();
        Dimension dimension = Toolkit.getDefaultToolkit().getScreenSize();
        this.setIconImage(KlassMaster.getLogoImage(this));
        int bc = dimension.width;
        int be = Math.min(600, bc);
        int bd = dimension.height;
        this.setSize(be, Math.min(500, bd));
        Dimension dimension1 = this.getSize();
        Point point = this.mainWindow.getLocationOnScreen();
        Dimension dimension2 = this.mainWindow.getSize();
        int value = dimension2.width / 2 - dimension1.width / 2 + point.x;
        int value2 = dimension2.height / 2 - dimension1.height / 2 + point.y;
        value = Math.max(0, value);
        value2 = Math.max(0, value2);
        this.setLocation(value, value2);
        this.mainWindow.setEnabled(false);
        SwingUtils.setVisibleOnEdt(this);
    }

    @Override
    public final void closeFrame() throws ZKMException, IOException {
        super.closeFrame();
        if (!this.closedByButton) {
            this.callback.onDialogCancelled();
        }
    }

    public final void modifySelectedParameter() throws ZKMException, IOException {
        this.editIndex = this.paramList.getSelectedIndex();
        if (this.editIndex != -1) {
            String text = (String) ((DisableableListItem) this.paramList.getSelectedValue()).getItem();
            RenameFilterModel renameFilterModel = this.parseParameter(text);
            ParamDialogCallback paramDialogCallback = new ParamDialogCallback(this);
            this.editParameter(renameFilterModel, text, paramDialogCallback);
        }
    }

    public final void cancelDialog() throws ZKMException, IOException {
        this.closedByButton = true;
        this.closeFrame();
        this.callback.onDialogCancelled();
    }

    public void removeParameterAt(int selectedIndex2) throws ZKMException, IOException {
        if (selectedIndex2 > -1) {
            this.removingItem = true;
            this.paramListModel.remove(selectedIndex2);
            this.removingItem = false;
            this.paramIndexMap.removeAt(selectedIndex2);
            int size = this.paramListModel.getSize();
            if (selectedIndex2 < size) {
                this.paramList.setSelectedIndex(selectedIndex2);
            } else if (size > 0) {
                this.paramList.setSelectedIndex(size - 1);
            }
        }

        int selectedIndex = this.paramList.getSelectedIndex();
        if (selectedIndex == -1) {
            this.mainModifyBtn.setEnabled(false);
            this.mainDeleteBtn.setEnabled(false);
            this.explanationArea.setText("");
        } else {
            if (((DisableableListItem) this.paramList.getSelectedValue()).isDisabled()) {
                this.mainModifyBtn.setEnabled(false);
                this.mainDeleteBtn.setEnabled(false);
            } else {
                this.mainModifyBtn.setEnabled(true);
                this.mainDeleteBtn.setEnabled(true);
            }

            String text = (String) ((DisableableListItem) this.paramListModel.getElementAt(selectedIndex)).getItem();
            String text2 = this.parseParameter(text).buildDescription(this.paramKind);
            this.explanationArea.setText(text2);
            this.explanationArea.setCaretPosition(0);
        }

        this.onParametersChanged();
    }

    public abstract void editParameter(RenameFilterModel renameFilterModel, String text,
            DialogCallback dialogCallback1) throws ZKMException, IOException;

    public abstract void showHelp();

    public abstract String[] getParamListConstraints();

    public final void acceptParameters() throws ZKMException, IOException {
        if (this.canAccept()) {
            this.closedByButton = true;
            this.closeFrame();
            this.saveParameters();
            this.callback.onDialogResult(1);
        }
    }

    public abstract void openParameterEditor(String text, String text2,
            DialogCallback dialogCallback1) throws ZKMException, IOException;

    public final void removeSelectedParameter() throws ZKMException, IOException {
        int selectedIndex = this.paramList.getSelectedIndex();
        this.removeParameterAt(selectedIndex);
    }

    public final RenameFilterModel parseParameter(String text) throws ZKMException, IOException {
        BufferedReader bufferedReader = new BufferedReader(new StringReader(text + ";"));
        ZKMScriptParser zkmScriptParser = new ZKMScriptParser(bufferedReader);

        ZKMScriptSimpleNode zkmScriptSimpleNode;
        try {
            zkmScriptSimpleNode = zkmScriptParser.SingleRenameFilterParameter();
            zkmScriptSimpleNode.execute(null, this.scriptEnvironment);
        } catch (ZKMScriptParseException zkmScriptParseException) {
            throw new ZKMRuntimeException("Bad parameter '" + text + "' (A)");
        } catch (ZKMScriptTokenMgrError zkmScriptTokenMgrError) {
            throw new ZKMRuntimeException("Bad parameter '" + text + "' (B)");
        }

        ASTRenameFilterParameter renameFilterParameter = ((ASTSingleRenameFilterParameter) zkmScriptSimpleNode).getRenameFilterParameter();
        return new RenameFilterModel(renameFilterParameter);
    }

    public abstract void loadParameters(Object context) throws ZKMException, IOException;

    public final void addParameter(String text) {
        this.addParameterItem(text, false);
    }

    public void onParametersChanged() {}

    public final void buildMainPanel() {
        ConstraintLayout constraintLayout1 = new ConstraintLayout(this.mainPnl);
        this.mainPnl.setLayout(constraintLayout1);
        this.mainAddBtn = new JButton("Add");
        this.mainModifyBtn = new JButton("Modify");
        this.mainDeleteBtn = new JButton("Delete");
        this.paramListModel = new DefaultListModel();
        this.paramList = new SelfRenderingList(this.paramListModel);
        this.paramList.setSelectionMode(0);
        this.paramList.setFont(this.getFont());
        this.paramIndexMap = new OrderedIndexedMap();
        this.explanationArea = new JTextArea();
        this.explanationArea.setEditable(false);
        this.mainPnl.add(this.mainAddBtn, "mainAddBtn");
        this.mainPnl.add(this.mainModifyBtn, "mainModifyBtn");
        this.mainPnl.add(this.mainDeleteBtn, "mainDeleteBtn");
        this.mainPnl.add(new ZKMScrollPane(this.paramList), "mainParamList");
        this.mainPnl.add(new ZKMScrollPane(this.explanationArea), "explanationArea");
        constraintLayout1.setConstraints(this.getParamListConstraints());
        this.mainModifyBtn.setEnabled(false);
        this.mainDeleteBtn.setEnabled(false);
        ExclusionListSelectionListener exclusionListSelectionListener = new ExclusionListSelectionListener(this);
        this.paramList.addListSelectionListener(exclusionListSelectionListener);
        ExclusionListButtonListener exclusionListButtonListener = new ExclusionListButtonListener(this);
        this.mainAddBtn.addActionListener(exclusionListButtonListener);
        this.mainModifyBtn.addActionListener(exclusionListButtonListener);
        this.mainDeleteBtn.addActionListener(exclusionListButtonListener);
        this.paramList.addMouseListener(new ParamListMouseListener(this));
        ParamListKeyListener paramListKeyListener = new ParamListKeyListener(this);
        this.mainAddBtn.addKeyListener(paramListKeyListener);
        this.mainModifyBtn.addKeyListener(paramListKeyListener);
        this.mainDeleteBtn.addKeyListener(paramListKeyListener);
        this.paramList.addKeyListener(paramListKeyListener);
    }

    public final void updateEditedParameter(String text) throws ZKMException, IOException {
        DisableableListItem disableableListItem = new DisableableListItem(text, false);
        this.paramListModel.setElementAt(disableableListItem, this.editIndex);
        if (this.paramIndexMap.containsKey(text) && this.paramIndexMap.indexOfKey(text) != this.editIndex) {
            this.removingItem = true;
            this.paramListModel.remove(this.editIndex);
            this.removingItem = false;
            this.paramIndexMap.removeAt(this.editIndex);
            this.paramList.setSelectedIndex(this.paramListModel.indexOf(disableableListItem));
        } else {
            this.paramIndexMap.replaceEntryAt(this.editIndex, text, disableableListItem);
            String text2 = this.parseParameter(text).buildDescription(this.paramKind);
            this.explanationArea.setText(text2);
            this.explanationArea.setCaretPosition(0);
        }
    }

    public abstract void initToolTips();

    public final void startAddParameter() {
        ParameterAddCallback parameterAddCallback = new ParameterAddCallback(this);
        this.openParameterTypeDialog(parameterAddCallback);
    }

    public final void addParameterItem(String text, Boolean boolean1) {
        if (!this.paramIndexMap.containsKey(text)) {
            DisableableListItem disableableListItem = new DisableableListItem(text, boolean1);
            this.paramListModel.addElement(disableableListItem);
            this.paramIndexMap.put(text, disableableListItem);
            this.paramList.setSelectedIndex(this.paramListModel.indexOf(disableableListItem));
            if (this.paramList.getSelectedIndex() == -1) {
                this.mainModifyBtn.setEnabled(false);
                this.mainDeleteBtn.setEnabled(false);
                this.explanationArea.setText("");
            } else {
                this.paramList.ensureIndexIsVisible(this.paramList.getSelectedIndex());
            }
        }
    }

    public abstract void openParameterTypeDialog(DialogCallback dialogCallback1);

    public abstract PersistedStringList getParameterStore();

    public void saveParameters() {
        ArrayList arrayList = new ArrayList();
        Enumeration enumeration = this.paramListModel.elements();

        while (enumeration.hasMoreElements()) {
            DisableableListItem disableableListItem = (DisableableListItem) enumeration.nextElement();
            if (!disableableListItem.isDisabled()) {
                arrayList.add(disableableListItem.getItem());
            }
        }

        this.getParameterStore().setEntries(arrayList);
    }

    public abstract void layoutButtons(ConstraintLayout constraintLayout1, Container container1);
}
