package com.zelix.klassmaster.ui.component;

import javax.swing.*;
import java.awt.*;
import java.io.File;

public class DirectoryComboBoxRenderer extends DefaultListCellRenderer {
    public final DirectoryComboBox comboBox;
    public IndentedIcon indentedIcon;
    public FileIconProvider iconProvider;

    public DirectoryComboBoxRenderer(DirectoryComboBox directoryComboBox1) {
        this.comboBox = directoryComboBox1;
        this.indentedIcon = new IndentedIcon();
        this.iconProvider = new FileIconProvider();
    }

    @Override
    public Component getListCellRendererComponent(JList jList, Object file, int value, boolean flag, boolean flag2) {
        super.getListCellRendererComponent(jList, file, value, flag, flag2);
        File file1 = (File) file;
        if (file1 == null) {
            this.setText("");
            return this;
        }

        int index = 0;
        FileIconProvider fileIconProvider;
        if (value != -1) {
            for (File file2 = file1.getParentFile(); file2 != null; file2 = file2.getParentFile()) {
                index++;
            }

            fileIconProvider = this.iconProvider;
        } else {
            fileIconProvider = this.iconProvider;
        }

        Icon icon1 = fileIconProvider.getFileIcon(file1);
        this.indentedIcon.icon = icon1;
        this.indentedIcon.indentLevel = index;
        this.setIcon(this.indentedIcon);
        return this;
    }
}
