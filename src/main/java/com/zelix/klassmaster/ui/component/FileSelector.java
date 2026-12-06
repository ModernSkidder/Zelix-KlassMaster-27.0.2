package com.zelix.klassmaster.ui.component;

import com.zelix.klassmaster.ui.dialog.EscapeClosingDialogBase;

import javax.swing.*;
import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;

public class FileSelector extends ObservingPanel implements PropertyChangeListener, FileChooserComponent {
    public static File defaultDirectory = new File(System.getProperty("user.dir"));
    public static String newFolderPrompt = "New Folder Name";
    public static String selectorLayoutSpec = "midPoint=container.width/2;directoryComboBox.top=5;directoryComboBox.left=5;directoryComboBox.right=container.right-5;upFolderButton.top=directoryComboBox.bottom+5;upFolderButton.left=container.left+5;upFolderButton.right=midPoint-3;newFolderButton.top=directoryComboBox.bottom+5;newFolderButton.left=upFolderButton.right+5;newFolderButton.right=container.right-5;fileList.left=5;fileList.right=container.right-5;fileList.top=upFolderButton.bottom+10;fileList.bottom=container.bottom-lowerComponetsHeight;filesDisplay.top=fileList.bottom+10;filesDisplay.right=container.right-5;filterComboBox.left=5;filterComboBox.top=filesDisplay.bottom+5;filterComboBox.right=container.right-5;lowerComponetsHeight=filesDisplay.defaultHeight+filterComboBox.defaultHeight+20;";
    public static String filesDisplayLayoutSpec = "filesDisplay.left=5";
    public static String labeledFilesDisplayLayoutSpec = "filesDisplayLbl.left=5;filesDisplayLbl.centerY=filesDisplay.centerY;filesDisplay.left=filesDisplayLbl.right+1";
    public static String[] dialogLayoutSpec = new String[]{
            "layout.minWidth=btnWidth*3+20",
            "btnWidth=max(approveBtn.defaultWidth,cancelBtn.defaultWidth)",
            "btnHeight=max(approveBtn.defaultHeight,cancelBtn.defaultHeight)",
            "fileSelector.top=5",
            "fileSelector.left=5",
            "fileSelector.right=container.right-5",
            "fileSelector.bottom=container.bottom-approveBtn.defaultHeight-10",
            "approveBtn.bottom=container.bottom-5",
            "approveBtn.centerX=container.width*25/100",
            "approveBtn.width=btnWidth",
            "cancelBtn.bottom=approveBtn.bottom",
            "cancelBtn.centerX=container.width*75/100",
            "cancelBtn.width=btnWidth"
    };
    public NewFolderButton newFolderButton;
    public DirectoryComboBox directoryComboBox;
    public JButton approveBtn;
    public EscapeClosingDialogBase dialog;
    public FilesDisplay filesDisplay;
    public UpFolderButton upFolderButton;
    public FilterComboBox filterComboBox;
    public JButton cancelBtn;
    public FileListView fileListView;
    public int dialogResult;
    public boolean multiSelection;
    public boolean showFileNameLabel;

    public FileSelector(File file1, boolean multiSelection, int value, ZKMFileFilter[] zkmFileFilters,
            boolean showFileNameLabel) {
        label16:
        {
            this.dialogResult = -1;
            File file2;
            if (file1 != null) {
                if (file1.isDirectory()) {
                    this.multiSelection = multiSelection;
                    break label16;
                }

                file2 = defaultDirectory;
            } else {
                file2 = defaultDirectory;
            }

            file1 = file2;
            this.multiSelection = multiSelection;
        }

        this.showFileNameLabel = showFileNameLabel;
        this.buildComponents(file1, multiSelection, value, zkmFileFilters, showFileNameLabel);
    }

    public static NewFolderButton getNewFolderButton(FileSelector fileSelector1) {
        return fileSelector1.newFolderButton;
    }

    public static UpFolderButton getUpFolderButton(FileSelector fileSelector1) {
        return fileSelector1.upFolderButton;
    }

    public static JButton getApproveButton(FileSelector fileSelector1) {
        return fileSelector1.approveBtn;
    }

    public static JButton getCancelButton(FileSelector fileSelector1) {
        return fileSelector1.cancelBtn;
    }

    public static EscapeClosingDialogBase getDialog(FileSelector fileSelector1) {
        return fileSelector1.dialog;
    }

    public void buildComponents(File file1, boolean flag, int value, ZKMFileFilter[] zkmFileFilters, boolean flag2) {
        ConstraintLayout constraintLayout1 = new ConstraintLayout(this);
        this.setLayout(constraintLayout1);
        this.fileListView = new FileListView(file1, flag, value, zkmFileFilters[0]);
        this.directoryComboBox = new DirectoryComboBox(file1);
        this.upFolderButton = new UpFolderButton();
        this.newFolderButton = new NewFolderButton();
        this.add(this.directoryComboBox, "directoryComboBox");
        this.add(this.upFolderButton, "upFolderButton");
        this.add(this.newFolderButton, "newFolderButton");
        this.add(new ZKMScrollPane(this.fileListView), "fileList");
        String text = selectorLayoutSpec;
        if (flag2) {
            JLabel jLabel = new JLabel("File name:");
            this.add(jLabel, "filesDisplayLbl");
            text = text + labeledFilesDisplayLayoutSpec;
        } else {
            text = text + filesDisplayLayoutSpec;
        }

        this.filesDisplay = new FilesDisplay(file1, flag2, value, flag);
        this.add(this.filesDisplay, "filesDisplay");
        this.filterComboBox = new FilterComboBox(zkmFileFilters);
        this.add(this.filterComboBox, "filterComboBox");
        this.filesDisplay.setFont(this.filterComboBox.getFont());
        this.fileListView.addPropertyChangeListener(this.directoryComboBox);
        this.fileListView.addPropertyChangeListener(this.filesDisplay);
        this.directoryComboBox.addPropertyChangeListener(this.fileListView);
        this.filesDisplay.addPropertyChangeListener(this.fileListView);
        this.fileListView.addPropertyChangeListener(this.filesDisplay);
        this.filesDisplay.addPropertyChangeListener(this);
        this.fileListView.addPropertyChangeListener(this);
        this.filterComboBox.addPropertyChangeListener(this.fileListView);
        FileSelectorButtonListener fileSelectorButtonListener = new FileSelectorButtonListener(this);
        FileSelectorKeyListener fileSelectorKeyListener = new FileSelectorKeyListener(this);
        this.upFolderButton.addActionListener(fileSelectorButtonListener);
        this.upFolderButton.addKeyListener(fileSelectorKeyListener);
        this.newFolderButton.addActionListener(fileSelectorButtonListener);
        this.newFolderButton.addKeyListener(fileSelectorKeyListener);
        constraintLayout1.parseConstraints(text);
    }

    public void promptCreateFolder() {
        String text = JOptionPane.showInputDialog(this, newFolderPrompt, newFolderPrompt, 3);
        if (text != null && text.trim().length() > 0 && !this.fileListView.createFolder(text)) {
            JOptionPane.showMessageDialog(this, "'" + text + "' could not be created", "Error", 0);
        }
    }

    public int showSelectorDialog(JFrame jFrame, String text, String text2, String toolTipText, String text3,
            String toolTipText2, String toolTipText3, String toolTipText4) {
        this.dialog = new FileSelectorOwnedDialog(this, jFrame, text);
        Container container1 = this.dialog.getContentPane();
        ConstraintLayout constraintLayout1 = new ConstraintLayout(container1);
        container1.setLayout(constraintLayout1);
        container1.add(this, "fileSelector");
        this.approveBtn = new JButton(text2);
        this.approveBtn.setToolTipText(toolTipText);
        container1.add(this.approveBtn, "approveBtn");
        this.cancelBtn = new JButton(text3);
        this.cancelBtn.setToolTipText(toolTipText2);
        container1.add(this.cancelBtn, "cancelBtn");
        constraintLayout1.setConstraints(dialogLayoutSpec);
        FileSelectorFieldKeyListener fileSelectorFieldKeyListener = new FileSelectorFieldKeyListener(this);
        this.approveBtn.addActionListener(fileSelectorFieldKeyListener);
        this.cancelBtn.addActionListener(fileSelectorFieldKeyListener);
        this.approveBtn.addKeyListener(fileSelectorFieldKeyListener);
        this.cancelBtn.addKeyListener(fileSelectorFieldKeyListener);
        this.fileListView.addPropertyChangeListener(new FileSelectionListener(this));
        this.filesDisplay.addPropertyChangeListener(new FileNameChangeListener(this));
        this.directoryComboBox.setToolTipText(toolTipText3);
        this.filesDisplay.setToolTipText(toolTipText4);
        SwingUtils.packOnEdt(this.dialog);
        this.dialog.showCenteredOnOwner();
        return this.dialogResult;
    }

    public void cancelDialog() {
        this.dialogResult = 0;
        this.dialog.setVisible(false);
        this.dialog.dispose();
    }

    public File[] getSelectedFiles() {
        return this.filesDisplay.getSelectedFiles();
    }

    public void collectFilesRecursively(File file1, ArrayList arrayList) {
        if (file1.isDirectory()) {
            File[] files = this.listSubdirectories(file1);
            if (files != null) {
                for (int i = 0; i < files.length; i++) {
                    arrayList.add(files[i]);
                    this.collectFilesRecursively(files[i], arrayList);
                }
            }
        } else {
            arrayList.add(file1);
        }
    }

    public String getCurrentDirectoryPath() {
        return this.getCurrentDirectory().getAbsolutePath();
    }

    public int showOpenDialog(JFrame jFrame, String text) {
        String text2;
        String text3;
        if (this.multiSelection) {
            text2 = "Open selected files";
            text3 = "Cancel";
        } else {
            text2 = "Open selected file";
            text3 = "Cancel";
        }

        return this.showSelectorDialog(jFrame, text, "OK", text2, text3, "Cancel", "List files at this level", "Selected files");
    }

    public File getCurrentDirectory() {
        return this.fileListView.getCurrentDirectory();
    }

    public void goToParentDirectory() {
        this.fileListView.goToParentDirectory();
    }

    public File getSelectedFile() {
        return this.filesDisplay.getSelectedFile();
    }

    public void setSelectedFile(File file1) {
        if (file1 != null) {
            this.filesDisplay.setSelectedFile(file1);
            this.filesDisplay.selectAll();
            SwingUtils.requestFocusOnEdt(this.filesDisplay);
        }
    }

    @Override
    public void propertyChange(PropertyChangeEvent propertyChangeEvent) {
        if (propertyChangeEvent.getPropertyName().equals("selectionChanged")) {
            this.firePropertyChange("selectionChanged", propertyChangeEvent.getOldValue(), propertyChangeEvent.getNewValue());
        } else if (propertyChangeEvent.getPropertyName().equals("finalSelection")) {
            this.firePropertyChange("finalSelection", propertyChangeEvent.getOldValue(), propertyChangeEvent.getNewValue());
        }
    }

    public void approveSelection() {
        File[] files = this.filesDisplay.getSelectedFiles();
        EscapeClosingDialogBase escapeClosingDialogBase;
        if (files != null) {
            if (files.length > 0) {
                this.dialogResult = 1;
                escapeClosingDialogBase = this.dialog;
            } else {
                escapeClosingDialogBase = this.dialog;
            }
        } else {
            escapeClosingDialogBase = this.dialog;
        }

        escapeClosingDialogBase.setVisible(false);
        this.dialog.dispose();
    }

    public void selectFileInList(File file1) {
        this.fileListView.selectFile(file1, true);
    }

    public int showSaveDialog(JFrame jFrame) {
        return this.showSelectorDialog(jFrame, "Save ZKM Script File", "Save", "Save file in current folder", "Cancel", "Cancel save", "Save in", (String) null);
    }

    public File[] listSubdirectories(File file1) {
        File[] files = null;
        if (file1.isDirectory() && file1.exists()) {
            files = file1.listFiles(new DirectoryFilenameFilter());
        }

        return files;
    }

    public File[] listDirectoryTree(File file1) {
        ArrayList arrayList = new ArrayList();
        arrayList.add(file1);
        this.collectFilesRecursively(file1, arrayList);
        arrayList.size();
        Collections.sort(arrayList, DirectoryFirstFileComparator.getInstance());
        return ((java.io.File[]) (arrayList.toArray(new File[arrayList.size()])));
    }
}
