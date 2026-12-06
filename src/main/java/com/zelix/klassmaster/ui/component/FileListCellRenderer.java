package com.zelix.klassmaster.ui.component;

import javax.swing.*;
import java.awt.*;
import java.io.File;

public class FileListCellRenderer extends DefaultListCellRenderer {
    public final FilePathList fileList;
    public FileIconProvider iconProvider;

    public FileListCellRenderer(FilePathList filePathList) {
        this.fileList = filePathList;
        this.iconProvider = new FileIconProvider();
    }

    @Override
    public Component getListCellRendererComponent(JList jList, Object context, int value, boolean flag, boolean flag2) {
        super.getListCellRendererComponent(jList, context, value, flag, flag2);
        String text = context.toString();
        String parent = text;
        if (parent.equals(".")) {
            parent = this.fileList.workingDirPath;
        } else if (parent.equals("..")) {
            parent = this.fileList.workingDir.getParent();
            if (parent == null) {
                parent = this.fileList.workingDirPath;
            }
        }

        File file1 = new File(parent);
        Icon icon1 = this.iconProvider.getFileIcon(file1);
        if (icon1 != null) {
            this.setIcon(icon1);
        }

        if (text.equals(".") || text.equals("..")) {
            this.setText(text);
        } else if (this.fileList.showFullPaths) {
            this.setText(file1.getAbsolutePath());
        } else {
            this.setText(file1.getName());
        }

        return this;
    }
}
