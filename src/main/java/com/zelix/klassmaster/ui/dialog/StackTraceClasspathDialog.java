package com.zelix.klassmaster.ui.dialog;

import com.zelix.GuiResources;
import com.zelix.UserPreferences;
import com.zelix.klassmaster.classfile.hierarchy.ZKMClasspath;
import com.zelix.klassmaster.util.DialogCallback;

import javax.swing.*;

public class StackTraceClasspathDialog extends ClasspathDialog {
    private static final String HELP_PAGE_ID = "038";

    public StackTraceClasspathDialog(JFrame jFrame, ZKMClasspath zkmClasspath, String text, String text2,
            UserPreferences userPreferences1, DialogCallback dialogCallback1) {
        super(jFrame, "Obfuscated Bytecode Classpath", zkmClasspath, text, "OK", text2, userPreferences1, dialogCallback1);
    }

    @Override
    public void saveClasspathPreference(String bytecodeClasspath) {
        super.userPreferences.setBytecodeClasspath(bytecodeClasspath);
        super.userPreferences.savePreferences();
    }

    @Override
    public void showHelp() {
        GuiResources.showHelpTopic(HELP_PAGE_ID);
    }
}
