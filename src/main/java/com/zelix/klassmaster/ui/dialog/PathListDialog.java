package com.zelix.klassmaster.ui.dialog;

import com.zelix.GuiResources;
import com.zelix.klassmaster.archive.ZKMFileUtils;
import com.zelix.klassmaster.config.HiddenOptionFlags;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.ui.component.*;
import com.zelix.klassmaster.util.ZKMUtils;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.io.*;
import java.util.*;
import java.util.List;

public abstract class PathListDialog extends OwnedFrameDialogBase
        implements HelperDialogMarker, ListSelectionListener, ActionListener, KeyListener {
    public static final String[] LAYOUT_CONSTRAINTS = new String[]{
            "upperBtnWidth=max(browseBtn.defaultWidth, removeBtn.defaultWidth, upBtn.defaultWidth, downBtn.defaultWidth)",
            "msgLbl.top=2",
            "msgLbl.left=5",
            "msgLbl.right=container.right-5",
            "pathLst.left=5",
            "pathLst.right=container.right-upperBtnWidth-10",
            "pathLst.top=msgLbl.bottom+2",
            "pathLst.bottom=container.bottom-5",
            "browseBtn.left=pathLst.right+5",
            "browseBtn.right=container.right-5",
            "browseBtn.bottom=removeBtn.top-3",
            "browseBtn.width=upperBtnWidth",
            "removeBtn.left=pathLst.right+5",
            "removeBtn.right=container.right-5",
            "removeBtn.bottom=upBtn.top-10",
            "removeBtn.width=upperBtnWidth",
            "upBtn.right=container.right-5",
            "upBtn.top=pathLst.centerY+5",
            "upBtn.width=upperBtnWidth",
            "downBtn.right=container.right-5",
            "downBtn.width=upperBtnWidth",
            "downBtn.top=upBtn.bottom+3"
    };
    public JButton exportBtn;
    public JButton helpBtn;
    public boolean closedByButton;
    public JLabel messageLabel;
    public JButton addBtn;
    public JButton removeBtn;
    public FilePathList pathList;
    public JButton okBtn;
    public HashMap pathMap;
    public JButton cancelBtn;
    public DefaultListModel pathListModel;
    public JButton moveDownBtn;
    public JButton moveUpBtn;
    public JButton importBtn;

    public PathListDialog(JFrame jFrame, String text, List list1, String text2, String text3, String text4) {
        super(jFrame, text, list1, text2, text3, text4);
        this.showCenteredOnOwner();
        SwingUtils.requestFocusOnEdt(this.okBtn);
    }

    @Override
    public abstract void cancelDialog() throws ZKMException, IOException;

    public List readPaths(BufferedReader bufferedReader, List list1) throws IOException {
        ArrayList arrayList = new ArrayList();

        String text;
        while ((text = bufferedReader.readLine()) != null) {
            text = text.trim();
            if (text.length() > 0 && !text.startsWith("//")) {
                if (text.length() >= 3 && text.startsWith("\"") && text.endsWith("\"")) {
                    text = text.substring(1, text.length() - 1);
                }

                File file1 = new File(text);
                if (file1.exists()) {
                    arrayList.add(file1);
                } else {
                    list1.add(text);
                }
            }
        }

        return arrayList;
    }

    @Override
    public abstract void buildContents(Object context, Object context2, Object context3, Object context4,
            Object context5, Object context6);

    @Override
    public void actionPerformed(ActionEvent actionEvent) {
        try {
            Object source = actionEvent.getSource();
            if (source == this.removeBtn) {
                this.removeSelectedPaths();
            } else if (source == this.moveUpBtn) {
                this.moveSelectedUp();
            } else if (source == this.moveDownBtn) {
                this.moveSelectedDown();
            } else if (source == this.addBtn) {
                this.browseToAddPath();
            } else if (source == this.okBtn) {
                this.acceptPaths();
            } else if (source == this.cancelBtn) {
                this.cancelDialog();
            } else if (source == this.importBtn) {
                this.importPaths();
            } else if (source == this.exportBtn) {
                this.exportPaths();
            } else if (source == this.helpBtn) {
                this.showHelp();
            }
        } catch (Throwable throwable) {
            throw ZKMUtils.<RuntimeException>sneakyThrow(throwable);
        }
    }

    @Override
    public void keyPressed(KeyEvent keyEvent) {
        try {
            Object source = keyEvent.getSource();
            if (keyEvent.getKeyCode() == 10) {
                if (source == this.removeBtn) {
                    this.removeSelectedPaths();
                } else if (source == this.moveUpBtn) {
                    this.moveSelectedUp();
                } else if (source == this.moveDownBtn) {
                    this.moveSelectedDown();
                } else if (source == this.addBtn) {
                    this.browseToAddPath();
                } else if (source == this.okBtn) {
                    this.acceptPaths();
                } else if (source == this.cancelBtn) {
                    this.cancelDialog();
                } else if (source == this.importBtn) {
                    this.importPaths();
                } else if (source == this.exportBtn) {
                    this.exportPaths();
                } else if (source == this.helpBtn) {
                    this.showHelp();
                } else if (source == this.pathList) {}
            } else if (keyEvent.getKeyCode() == 127 && source == this.pathList) {
                this.removeSelectedPaths();
            }
        } catch (Throwable throwable) {
            throw ZKMUtils.<RuntimeException>sneakyThrow(throwable);
        }
    }

    public void updateButtonStates() {
        int size = this.pathListModel.getSize();
        List list1 = this.pathList.getSelectedValuesList();
        int size2 = this.pathListModel.getSize();
        int bc = 0;

        for (int i = 0; i < list1.size(); i++) {
            Object context = list1.get(i);
            int be = this.pathListModel.indexOf(context);
            if (be < size2) {
                size2 = be;
            }

            if (be > bc) {
                bc = be;
            }
        }

        if (this.pathList.getSelectedIndex() == -1) {
            this.removeBtn.setEnabled(false);
            this.moveUpBtn.setEnabled(false);
            this.moveDownBtn.setEnabled(false);
        } else {
            this.removeBtn.setEnabled(true);
            this.moveUpBtn.setEnabled(bc > list1.size() - 1);
            JButton jButton = this.moveDownBtn;
            if (size2 + list1.size() < size) {
                jButton.setEnabled(true);
            } else {
                jButton.setEnabled(false);
            }
        }

        if (this.moveUpBtn.hasFocus()) {
            if (!this.moveUpBtn.isEnabled()) {
                if (this.moveDownBtn.isEnabled()) {
                    SwingUtils.requestFocusOnEdt(this.moveDownBtn);
                } else {
                    SwingUtils.requestFocusOnEdt(this.addBtn);
                }
            }
        } else if (this.moveDownBtn.hasFocus() && !this.moveDownBtn.isEnabled()) {
            if (this.moveUpBtn.isEnabled()) {
                SwingUtils.requestFocusOnEdt(this.moveUpBtn);
            } else {
                SwingUtils.requestFocusOnEdt(this.addBtn);
            }
        }
    }

    public final void moveSelectedUp() {
        List list1 = this.pathList.getSelectedValuesList();
        int[] array = new int[list1.size()];
        int[] array2 = new int[list1.size()];

        for (int i = 0; i < list1.size(); i++) {
            Object context = list1.get(i);
            int bd = this.pathListModel.indexOf(context);
            array[i] = bd;
        }

        Arrays.sort(array);
        int be = 0;

        for (int i = 0; i < array.length; i++) {
            int bg = array[i];
            if (bg > 0 && bg > be) {
                File file1 = (File) this.pathListModel.getElementAt(bg - 1);
                this.pathListModel.setElementAt(this.pathListModel.getElementAt(bg), bg - 1);
                this.pathListModel.setElementAt(file1, bg);
                array2[i] = bg - 1;
                be = bg - 1;
            } else {
                array2[i] = bg;
                be = bg + 1;
            }
        }

        this.pathList.clearSelection();
        this.pathList.setSelectedIndices(array2);
        this.pathList.ensureIndexIsVisible(array2[0]);
        this.updateButtonStates();
    }

    public void createMainButtons(String text, String toolTipText, StringBuffer stringBuffer, Container container1) {
        this.okBtn = new JButton(text);
        this.okBtn.setToolTipText(toolTipText);
        container1.add(this.okBtn, "okBtn");
        this.cancelBtn = new JButton("Cancel");
        this.cancelBtn.setToolTipText(GuiResources.getTooltipText("CANCEL_DIALOG"));
        container1.add(this.cancelBtn, "cancelBtn");
        this.importBtn = new JButton("Import");
        this.importBtn.setToolTipText(GuiResources.getTooltipText("IMPORT_DIALOG"));
        container1.add(this.importBtn, "importBtn");
        this.exportBtn = new JButton("Export");
        this.exportBtn.setToolTipText(GuiResources.getTooltipText("EXPORT_DIALOG"));
        container1.add(this.exportBtn, "exportBtn");
        this.helpBtn = new JButton("Help");
        this.helpBtn.setToolTipText(GuiResources.getTooltipText("SCREEN_HELP"));
        container1.add(this.helpBtn, "helpBtn");
        this.okBtn.addKeyListener(this);
        this.cancelBtn.addKeyListener(this);
        this.helpBtn.addKeyListener(this);
        this.okBtn.addActionListener(this);
        this.cancelBtn.addActionListener(this);
        this.importBtn.addActionListener(this);
        this.exportBtn.addActionListener(this);
        this.helpBtn.addActionListener(this);
        stringBuffer.append(
                "btnHeight=max(okBtn.defaultHeight, cancelBtn.defaultHeight, importBtn.defaultHeight, exportBtn.defaultHeight, helpBtn.defaultHeight);btnWidth=max(okBtn.defaultWidth, cancelBtn.defaultWidth, importBtn.defaultWidth, exportBtn.defaultWidth, helpBtn.defaultWidth);okBtn.centerX=container.width*10/100;okBtn.bottom=bottom=container.bottom-10;okBtn.height=btnHeight;okBtn.width=btnWidth;cancelBtn.centerX=container.width*30/100;cancelBtn.top=okBtn.top;cancelBtn.height=btnHeight;cancelBtn.width=btnWidth;importBtn.centerX=container.width*50/100;importBtn.top=okBtn.top;importBtn.height=btnHeight;importBtn.width=btnWidth;exportBtn.centerX=container.width*70/100;exportBtn.top=okBtn.top;exportBtn.height=btnHeight;exportBtn.width=btnWidth;helpBtn.centerX=container.width*90/100;helpBtn.top=okBtn.top;helpBtn.height=btnHeight;helpBtn.width=btnWidth"
        );
    }

    @Override
    public void closeFrame() throws ZKMException, IOException {
        super.closeFrame();
    }

    public final void importPaths() {
        final FileSelector fileSelector = new FileSelector(ZKMFileUtils.USER_DIR_FILE, false, 1, new ZKMFileFilter[]{new TextFileFilter(), new AllFilesFilter()}, true);
        if (fileSelector.showOpenDialog(this, "Select import file") == 1) {
            final File selectedFile = fileSelector.getSelectedFile();
            final ArrayList list = new ArrayList();
            BufferedReader bufferedReader = null;
            try {
                bufferedReader = new BufferedReader(new FileReader(selectedFile));
                this.setPaths(this.readPaths(bufferedReader, list), list);
                try {
                    bufferedReader.close();
                } catch (final IOException exception) {}
            } catch (final IOException exception2) {
                final MessageBoxDialog messageBoxDialog = new MessageBoxDialog(this, "File Error", "Couldn't open or read \"" + selectedFile.getAbsolutePath() + "\" : " + exception2.getMessage());
            } finally {
                if (bufferedReader != null) {
                    try {
                        bufferedReader.close();
                    } catch (final IOException exception3) {}
                }
            }
        }
    }

    public final void moveSelectedDown() {
        List list1 = this.pathList.getSelectedValuesList();
        int[] array = new int[list1.size()];
        int[] array2 = new int[list1.size()];

        for (int i = 0; i < list1.size(); i++) {
            Object context = list1.get(i);
            int bd = this.pathListModel.indexOf(context);
            array[i] = bd;
        }

        Arrays.sort(array);
        int bf = this.pathListModel.getSize() - 1;
        int bg = bf;

        for (int i = array.length - 1; i >= 0; i += -1) {
            int be = array[i];
            if (be < bf && be < bg) {
                File file1 = (File) this.pathListModel.getElementAt(be + 1);
                this.pathListModel.setElementAt(this.pathListModel.getElementAt(be), be + 1);
                this.pathListModel.setElementAt(file1, be);
                array2[i] = be + 1;
                bg = be + 1;
            } else {
                array2[i] = be;
                bg = be - 1;
            }
        }

        this.pathList.clearSelection();
        this.pathList.setSelectedIndices(array2);
        this.pathList.ensureIndexIsVisible(array2[array2.length - 1]);
        this.updateButtonStates();
    }

    public abstract void browseToAddPath();

    public boolean addPath(String text) {
        File file1 = new File(text);
        boolean flag = this.pathMap.put(text, file1) == null;
        if (flag) {
            this.pathListModel.addElement(file1);
            this.pathList.setSelectedIndex(this.pathListModel.getSize() - 1);
            this.pathList.ensureIndexIsVisible(this.pathListModel.getSize() - 1);
        } else {
            int selectedIndex = this.pathListModel.indexOf(file1);
            this.pathList.setSelectedIndex(selectedIndex);
            this.pathList.ensureIndexIsVisible(selectedIndex);
        }

        return flag;
    }

    public final void exportPaths() {
        final FileSelector fileSelector = new FileSelector(ZKMFileUtils.USER_DIR_FILE, false, 1, new ZKMFileFilter[]{new TextFileFilter(), new AllFilesFilter()}, true);
        if (fileSelector.showOpenDialog(this, "Select export destination") == 1) {
            final File selectedFile = fileSelector.getSelectedFile();
            BufferedWriter bufferedWriter = null;
            try {
                final String pathsText = this.getPathsText();
                bufferedWriter = new BufferedWriter(new FileWriter(selectedFile));
                bufferedWriter.write(pathsText, 0, pathsText.length());
                try {
                    bufferedWriter.close();
                } catch (final IOException exception) {}
            } catch (final IOException exception2) {
                final MessageBoxDialog messageBoxDialog = new MessageBoxDialog(this, "File Error", "Couldn't save \"" + selectedFile.getAbsolutePath() + "\" : " + exception2.getMessage());
            } finally {
                if (bufferedWriter != null) {
                    try {
                        bufferedWriter.close();
                    } catch (final IOException exception3) {}
                }
            }
        }
    }

    @Override
    public final void keyTyped(KeyEvent keyEvent) {}

    public final void removeSelectedPaths() {
        List list1 = this.pathList.getSelectedValuesList();
        int size = this.pathListModel.getSize();

        for (int i = 0; i < list1.size(); i++) {
            Object file = list1.get(i);
            int bc = this.pathListModel.indexOf(file);
            HashMap hashMap;
            if (bc < size) {
                size = bc;
                hashMap = this.pathMap;
            } else {
                hashMap = this.pathMap;
            }

            hashMap.remove(((File) file).getAbsolutePath());
            this.pathListModel.removeElement(file);
        }

        int bd = this.pathListModel.getSize();
        if (bd > size) {
            this.pathList.setSelectedIndex(size);
        } else if (bd > 0) {
            this.pathList.setSelectedIndex(bd - 1);
        } else {
            SwingUtils.requestFocusOnEdt(this.addBtn);
        }

        this.updateButtonStates();
    }

    public abstract void showHelp();

    public abstract void acceptPaths() throws ZKMException, IOException;

    public String getPathsText() {
        int size = this.pathListModel.getSize();
        StringBuilder stringBuilder = new StringBuilder();

        for (int i = 0; i < size; i++) {
            File file1 = (File) this.pathListModel.getElementAt(i);
            if (!file1.isAbsolute()) {
                stringBuilder.append(file1.getPath().trim());
            } else {
                stringBuilder.append(file1.getAbsolutePath().trim());
            }

            if (i < size - 1) {
                stringBuilder.append(HiddenOptionFlags.LINE_SEPARATOR);
            }
        }

        return stringBuilder.toString();
    }

    public void setPaths(List list1, List list2) {
        this.pathListModel.clear();
        this.pathMap.clear();
        Iterator iterator = list1.iterator();

        while (iterator.hasNext()) {
            File file1 = (File) iterator.next();
            if (this.pathMap.put(file1.getAbsolutePath(), file1) == null) {
                this.pathListModel.addElement(file1);
            }
        }

        if (this.pathListModel.getSize() > 0) {
            this.pathList.setSelectedIndex(this.pathListModel.getSize() - 1);
            this.pathList.ensureIndexIsVisible(this.pathListModel.getSize() - 1);
        }

        if (!list2.isEmpty()) {
            int count = list2.size();
            int bc = Math.min(20, count);
            int value = bc;
            SwingUtils.createMessageDialog(
                    this, "FILE ERROR: Files not found", "These strings did not match an existing file.", ZKMUtils.toQuotedListString(list2.subList(0, value))
            );
        }
    }

    @Override
    public final void valueChanged(ListSelectionEvent listSelectionEvent) {
        if (!listSelectionEvent.getValueIsAdjusting()) {
            this.updateButtonStates();
        }
    }

    @Override
    public final void keyReleased(KeyEvent keyEvent) {}
}
