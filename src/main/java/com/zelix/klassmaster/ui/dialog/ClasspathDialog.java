package com.zelix.klassmaster.ui.dialog;

import com.zelix.GuiResources;
import com.zelix.UserPreferences;
import com.zelix.klassmaster.KlassMaster;
import com.zelix.klassmaster.classfile.hierarchy.ZKMClasspath;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.log.MessageReporter;
import com.zelix.klassmaster.ui.component.*;
import com.zelix.klassmaster.util.DialogCallback;
import com.zelix.klassmaster.util.ObservableHolder;
import com.zelix.klassmaster.util.SystemEnvironmentConstants;
import com.zelix.klassmaster.util.ZKMUtils;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.List;

public class ClasspathDialog extends PathListDialog {
    public File lastDirectory = new File(SystemEnvironmentConstants.USER_DIR);
    public ZKMClasspath classpath;
    public DialogCallback dialogCallback;
    public UserPreferences userPreferences;

    public ClasspathDialog(JFrame jFrame, String text, ZKMClasspath zkmClasspath, String text2, String text3,
            String text4, UserPreferences userPreferences1, DialogCallback dialogCallback1) {
        super(jFrame, text, zkmClasspath.getUserClasspathEntries(), text2, text3, text4);
        this.classpath = zkmClasspath;
        this.dialogCallback = dialogCallback1;
        this.userPreferences = userPreferences1;
        this.showCenteredOnOwner();
        SwingUtils.requestFocusOnEdt(super.okBtn);
    }

    @Override
    public void showHelp() {
        GuiResources.showHelpTopic("017");
    }

    public boolean validateClasspath(String text, Enumeration enumeration) throws ZKMException, IOException {
        boolean flag = false;
        ObservableHolder observableHolder = new ObservableHolder();
        if (!ZKMClasspath.validateClasspath(
                text, new File(SystemEnvironmentConstants.USER_DIR), new ObservableHolder(), (MessageReporter) null, observableHolder
        )) {
            SwingUtils.createMessageDialog(this, "Invalid classpath", "Invalid classpath", (String) observableHolder.getValue());
        } else {
            StringBuilder stringBuilder = new StringBuilder();

            while (enumeration.hasMoreElements()) {
                File file1 = (File) enumeration.nextElement();
                stringBuilder.append(file1.getAbsolutePath());
            }

            String classpath2 = this.classpath.getClasspath();
            this.classpath.setClasspath(stringBuilder.toString());
            if (!this.classpath.locateRuntimeClasses(new ObservableHolder(), new ObservableHolder())) {
                this.classpath.setClasspath(classpath2);
                this.classpath.locateRuntimeClasses(new ObservableHolder(), new ObservableHolder());
                SwingUtils.createMessageDialog(
                        this,
                        "Incomplete classpath",
                        "Incomplete classpath",
                        "No path to java.lang.Object. (Note that current 'java.home' is '" + SystemEnvironmentConstants.JAVA_HOME + "')"
                );
            }

            flag = true;
        }

        return flag;
    }

    @Override
    public final void acceptPaths() throws ZKMException, IOException {
        int size = super.pathListModel.getSize();
        StringBuilder stringBuilder = new StringBuilder();

        for (int i = 0; i < size; i++) {
            File file1 = (File) super.pathListModel.getElementAt(i);
            if (!file1.isAbsolute()) {
                stringBuilder.append(file1.getPath().trim());
            } else {
                stringBuilder.append(file1.getAbsolutePath().trim());
            }

            if (i < size - 1) {
                stringBuilder.append(SystemEnvironmentConstants.PATH_SEPARATOR_String);
            }
        }

        String classpath2 = stringBuilder.toString();
        String classpath3 = this.classpath.getClasspath();
        if (classpath3.equals(classpath2) || this.validateClasspath(classpath2, super.pathListModel.elements())) {
            if (!classpath3.equals(classpath2)) {
                this.saveClasspathPreference(classpath2);
                this.classpath.setClasspath(classpath2);
                this.classpath.locateRuntimeClasses(new ObservableHolder(), new ObservableHolder());
                super.closedByButton = true;
            } else {
                super.closedByButton = true;
            }

            this.closeFrame();
            this.dialogCallback.onDialogResult_v(this.classpath, 1);
        }
    }

    @Override
    public void browseToAddPath() {
        ZKMFileFilter[] zkmFileFilters = new ZKMFileFilter[]{new ArchiveAndFolderFileFilter()};
        String absolutePath = this.lastDirectory.getAbsolutePath();
        FileSelector fileSelector1 = new FileSelector(this.lastDirectory, true, 3, zkmFileFilters, false);
        if (fileSelector1.showOpenDialog(this, "Classpath") == 1) {
            if (!absolutePath.equals(fileSelector1.getCurrentDirectory().getAbsolutePath())) {
                this.lastDirectory = fileSelector1.getCurrentDirectory();
            }

            File[] files = fileSelector1.getSelectedFiles();

            for (int i = 0; i < files.length; i++) {
                File file1 = files[i];
                String absolutePath2 = file1.getAbsolutePath();
                if (!file1.exists()) {
                    new MessageBoxDialog(this, "File Error", "'" + absolutePath2 + "' does not exist");
                    break;
                }

                if (this.addPath(absolutePath2)) {
                    this.updateButtonStates();
                }
            }
        }
    }

    public void saveClasspathPreference(String classpath2) {
        this.userPreferences.setClasspath(classpath2);
        this.userPreferences.savePreferences();
    }

    @Override
    public void buildContents(Object list, Object context, Object context2, Object context3, Object context4,
            Object context5) {
        super.pathMap = ZKMUtils.createHashMap();
        List list1 = (List) list;
        String text = (String) context;
        String text2 = (String) context2;
        String text3 = (String) context3;
        Container container1 = this.getContentPane();
        ConstraintLayout constraintLayout1 = new ConstraintLayout(container1);
        container1.setLayout(constraintLayout1);
        BorderedPanel borderedPanel = new BorderedPanel(5, 5);
        ConstraintLayout constraintLayout2 = new ConstraintLayout(borderedPanel);
        borderedPanel.setLayout(constraintLayout2);
        super.messageLabel = new JLabel(text);
        borderedPanel.add(super.messageLabel, "msgLbl");
        super.pathList = new FilePathList(new DefaultListModel());
        super.pathListModel = (DefaultListModel) super.pathList.getModel();
        if (list1 != null) {
            Iterator iterator = list1.iterator();

            while (iterator.hasNext()) {
                String text4 = (String) iterator.next();
                this.addPath(text4);
            }
        }

        borderedPanel.add(new ZKMScrollPane(super.pathList), "pathLst");
        super.pathList.setSelectionMode(2);
        super.addBtn = new JButton("Add");
        super.addBtn.setToolTipText(GuiResources.getTooltipText("BROWSE_CLASSPATH"));
        borderedPanel.add(super.addBtn, "browseBtn");
        super.removeBtn = new JButton("Remove");
        super.removeBtn.setToolTipText(GuiResources.getTooltipText("REMOVE_FROM_CLASSPATH"));
        borderedPanel.add(super.removeBtn, "removeBtn");
        super.moveUpBtn = new JButton("Move Up");
        super.moveUpBtn.setToolTipText(GuiResources.getTooltipText("MOVE_UP_IN_LIST"));
        borderedPanel.add(super.moveUpBtn, "upBtn");
        super.moveDownBtn = new JButton("Move Down");
        super.moveDownBtn.setToolTipText(GuiResources.getTooltipText("MOVE_DOWN_IN_LIST"));
        borderedPanel.add(super.moveDownBtn, "downBtn");
        constraintLayout2.setConstraints(PathListDialog.LAYOUT_CONSTRAINTS);
        container1.add(borderedPanel, "listPnl");
        super.pathList.addListSelectionListener(this);
        super.pathList.addKeyListener(this);
        super.removeBtn.addActionListener(this);
        super.moveUpBtn.addActionListener(this);
        super.moveDownBtn.addActionListener(this);
        super.addBtn.addActionListener(this);
        super.removeBtn.addKeyListener(this);
        super.moveUpBtn.addKeyListener(this);
        super.moveDownBtn.addKeyListener(this);
        super.addBtn.addKeyListener(this);
        this.updateButtonStates();
        StringBuffer stringBuffer = new StringBuffer(
                "layout.minWidth=btnWidth*6+25;layout.minHeight=250;listPnl.top=5;listPnl.left=5;listPnl.right=container.right-5;listPnl.bottom=container.bottom-btnHeight-20;"
        );
        this.createMainButtons(text2, text3, stringBuffer, container1);
        constraintLayout1.parseConstraints(stringBuffer.toString());
        this.setIconImage(KlassMaster.getLogoImage(this));
        SwingUtils.packOnEdt(this);
    }

    @Override
    public void closeFrame() throws ZKMException, IOException {
        super.closeFrame();
        if (!super.closedByButton) {
            this.dialogCallback.onDialogCancelled();
        }
    }

    @Override
    public void cancelDialog() throws ZKMException, IOException {
        super.closedByButton = true;
        this.closeFrame();
        this.dialogCallback.onDialogCancelled();
    }
}
