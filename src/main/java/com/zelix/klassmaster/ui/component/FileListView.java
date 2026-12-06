package com.zelix.klassmaster.ui.component;

import javax.swing.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.File;
import java.io.FileFilter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class FileListView extends FilePathList
        implements MouseListener, KeyListener, PropertyChangeListener, FileChooserComponent {
    static {
        try {
            staticInit();
        } catch (Exception exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    public File currentDirectory;
    public File[] directoryFiles;
    public boolean adjustingSelection;
    public DefaultListModel listModel;
    public FileFilter fileFilter;
    public boolean multiSelection;
    public int fileSelectionMode;

    public FileListView(File file1, boolean multiSelection, int fileSelectionMode, FileFilter fileFilter1) {
        this.setShowFullPaths();
        this.listModel = new DefaultListModel();
        this.setModel(this.listModel);
        this.fileFilter = fileFilter1;
        this.multiSelection = multiSelection;
        if (multiSelection) {
            this.setSelectionMode(2);
        } else {
            this.setSelectionMode(0);
        }

        this.fileSelectionMode = fileSelectionMode;
        this.setCurrentDirectory(file1);
        FileListSelectionListener fileListSelectionListener = new FileListSelectionListener(this);
        this.addListSelectionListener(fileListSelectionListener);
        this.addMouseListener(this);
        this.addKeyListener(this);
    }

    public static void onSelectionChanged(FileListView fileListView1) {
        fileListView1.filterSelection();
    }

    private static void staticInit() {}

    public void goToParentDirectory() {
        if (this.currentDirectory != null) {
            File file1 = this.currentDirectory.getParentFile();
            if (file1 != null) {
                this.setCurrentDirectory(file1);
                this.firePropertyChange("directoryChanged", null, file1);
            }
        }
    }

    public void selectFile(File file1, Boolean boolean1) {
        if (file1 != null && this.listModel.contains(file1)) {
            this.setSelectedValue(file1, boolean1);
        }
    }

    public void reloadFiles() {
        if (this.fileFilter != null) {
            this.directoryFiles = this.currentDirectory.listFiles(this.fileFilter);
        } else {
            this.directoryFiles = this.currentDirectory.listFiles();
        }

        if (this.directoryFiles == null) {
            this.directoryFiles = new File[0];
        }

        DirectoryFirstFileComparator directoryFirstFileComparator = DirectoryFirstFileComparator.getInstance();
        Arrays.sort(this.directoryFiles, directoryFirstFileComparator);
        DefaultListModel defaultListModel = new DefaultListModel();
        int index = 0;
        int index2 = 0;

        for (File[] files = this.directoryFiles; index2 < files.length; files = this.directoryFiles) {
            defaultListModel.addElement(this.directoryFiles[index]);
            index2 = ++index;
        }

        this.listModel = defaultListModel;
        this.setModel(defaultListModel);
    }

    @Override
    public void mouseEntered(MouseEvent mouseEvent) {}

    @Override
    public void mouseClicked(MouseEvent mouseEvent) {
        if (mouseEvent.getClickCount() == 2) {
            int index = this.locationToIndex(mouseEvent.getPoint());
            if (index > -1) {
                File file1 = (File) this.listModel.get(index);
                if (file1.isDirectory()) {
                    this.setCurrentDirectory(file1);
                    this.firePropertyChange("directoryChanged", null, file1);
                } else if ((this.fileSelectionMode == 1 || this.fileSelectionMode == 3) && this.getSelectedValuesList().size() == 1) {
                    this.firePropertyChange("finalSelection", null, file1);
                }
            }
        }
    }

    @Override
    public void mouseExited(MouseEvent mouseEvent) {}

    @Override
    public void mousePressed(MouseEvent mouseEvent) {}

    public void filterSelection() {
        int[] selectedIndices = this.getSelectedIndices();
        boolean flag = false;
        this.adjustingSelection = true;

        for (int i = 0; i < selectedIndices.length; i++) {
            int bc = selectedIndices[i];
            File file1 = (File) this.listModel.get(bc);
            switch (this.fileSelectionMode) {
                case 1:
                    if (file1.isDirectory()) {
                        this.removeSelectionInterval(bc, bc);
                    } else {
                        flag = true;
                    }
                    break;
                case 2:
                    if (!file1.isDirectory()) {
                        this.removeSelectionInterval(bc, bc);
                    } else {
                        flag = true;
                    }
                    break;
                case 3:
                    flag = true;
            }
        }

        this.adjustingSelection = false;
        if (flag) {
            this.firePropertyChange("selectionChanged", null, this.getSelectedFiles());
        }
    }

    public File getCurrentDirectory() {
        return this.currentDirectory;
    }

    public void setCurrentDirectory(File file1) {
        if (this.currentDirectory == null || !this.currentDirectory.equals(file1)) {
            this.currentDirectory = file1;
            this.reloadFiles();
            if (this.listModel.getSize() > 0) {
                this.ensureIndexIsVisible(0);
            }
        }
    }

    @Override
    public void keyPressed(KeyEvent keyEvent) {
        if (keyEvent.getKeyCode() == 10) {
            List list1 = this.getSelectedValuesList();
            if (list1.size() == 1) {
                File file1 = (File) list1.get(0);
                if (!file1.isDirectory()) {
                    if (this.fileSelectionMode == 1 || this.fileSelectionMode == 3) {
                        this.firePropertyChange("finalSelection", null, file1);
                    }
                } else {
                    this.setCurrentDirectory(file1);
                    this.firePropertyChange("directoryChanged", null, file1);
                }
            }
        }
    }

    @Override
    public void mouseReleased(MouseEvent mouseEvent) {}

    public void setFileFilter(FileFilter fileFilter1) {
        if (this.fileFilter != fileFilter1) {
            this.fileFilter = fileFilter1;
            List list1 = this.getSelectedValuesList();
            this.reloadFiles();
            ArrayList arrayList = new ArrayList(list1.size());

            for (int i = 0; i < list1.size(); i++) {
                int index = this.listModel.indexOf(list1.get(i));
                if (index > -1) {
                    arrayList.add(index);
                }
            }

            int[] bc = new int[arrayList.size()];

            for (int i = 0; i < arrayList.size(); i++) {
                bc[i] = (Integer) arrayList.get(i);
            }

            this.setSelectedIndices(bc);
            if (bc.length > 0) {
                this.ensureIndexIsVisible(bc[0]);
            }
        }
    }

    public boolean createFolder(String text) {
        File file1 = new File(this.currentDirectory, text);
        boolean flag = file1.mkdir();
        if (flag) {
            this.reloadFiles();
            this.setSelectedValue(file1, true);
            SwingUtils.requestFocusOnEdt(this);
        }

        return flag;
    }

    @Override
    public void propertyChange(PropertyChangeEvent propertyChangeEvent) {
        if (propertyChangeEvent.getPropertyName().equals("directoryChanged")) {
            File file1 = (File) propertyChangeEvent.getNewValue();
            this.setCurrentDirectory(file1);
        } else if (propertyChangeEvent.getPropertyName().equals("fileFilterChanged")) {
            this.setFileFilter((FileFilter) propertyChangeEvent.getNewValue());
        } else if (propertyChangeEvent.getPropertyName().equals("finalSelection")) {
            this.firePropertyChange("finalSelection", null, propertyChangeEvent.getNewValue());
        }
    }

    @Override
    public void keyReleased(KeyEvent keyEvent) {}

    public File[] getSelectedFiles() {
        List list1 = this.getSelectedValuesList();
        File[] files = new File[list1.size()];
        return ((java.io.File[]) (list1.toArray(files)));
    }

    @Override
    public void keyTyped(KeyEvent keyEvent) {}
}
