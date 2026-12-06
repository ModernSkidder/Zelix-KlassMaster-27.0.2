package com.zelix;

import com.zelix.klassmaster.config.HiddenOptionFlags;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.ui.dialog.HelpViewerDialog;
import com.zelix.klassmaster.util.IntPair;
import com.zelix.klassmaster.util.SerializableDimension;

import java.awt.*;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class GuiResources {
    public static final GuiResources INSTANCE = new GuiResources();
    public static HelpViewerDialog helpViewer;
    public static ResourceBundle tooltipBundle;
    public String resourceBasePath;
    public IntPair windowLocation;
    public SerializableDimension windowSize;

    private GuiResources() {
        String name = this.getClass().getName();
        String text = name.substring(0, name.lastIndexOf(".") + 1);
        this.resourceBasePath = "/" + text.replace('.', '/');
        UserPreferences userPreferences1 = HiddenOptionFlags.USER_PREFERENCES;
        Dimension dimension = Toolkit.getDefaultToolkit().getScreenSize();
        this.windowLocation = userPreferences1.getHelpWindowLocation();
        if (this.windowLocation.getFirst() > dimension.getWidth() - 50.0 || this.windowLocation.getSecond() > dimension.getHeight() - 50.0) {
            this.windowLocation = new IntPair(0, 0);
        }

        this.windowSize = userPreferences1.getHelpWindowSize();
        if (this.windowSize.getWidth() >= dimension.getWidth() - 25.0) {
            this.windowSize = new SerializableDimension((int) dimension.getWidth() - 50, this.windowSize.getHeight());
        }

        if (this.windowSize.getHeight() >= dimension.getHeight() - 25.0) {
            this.windowSize = new SerializableDimension(this.windowSize.getWidth(), (int) dimension.getHeight() - 50);
        }

        if (this.windowSize.getWidth() < 300) {
            this.windowSize = new SerializableDimension(300, this.windowSize.getHeight());
        }

        if (this.windowSize.getHeight() < 300) {
            this.windowSize = new SerializableDimension(this.windowSize.getWidth(), 300);
        }

        try {
            tooltipBundle = ResourceBundle.getBundle(text + "tooltip");
        } catch (Throwable throwable) {}
    }

    public static String getTooltipText(String text) {
        if (tooltipBundle != null) {
            try {
                return tooltipBundle.getString(text);
            } catch (Throwable throwable) {
                return "";
            }
        } else {
            return "";
        }
    }

    public static void clearHelpViewer() {
        helpViewer = null;
    }

    public static void closeHelpViewer() throws ZKMException, IOException {
        if (helpViewer != null) {
            helpViewer.closeFrame();
        }
    }

    public static void showHelpPage(String text, String text2) {
        HelpViewerDialog helpViewerDialog1;
        if (helpViewer == null) {
            helpViewer = new HelpViewerDialog(INSTANCE);
            helpViewerDialog1 = helpViewer;
        } else {
            helpViewerDialog1 = helpViewer;
        }

        helpViewerDialog1.showPageOnEdt(getHelpPageUrl(text, text2));
    }

    public static boolean isHelpViewerOpen() {
        return helpViewer != null;
    }

    public static URL getHelpPageUrl(String text, String text2) {
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append(INSTANCE.resourceBasePath);
        if (text != null && text.trim().length() > 0) {
            stringBuffer.append(text.trim());
            stringBuffer.append(".html");
        }

        GuiResources guiResources1;
        if (text2 != null) {
            if (text2.trim().length() > 0) {
                stringBuffer.append("#");
                stringBuffer.append(text2.trim());
                guiResources1 = INSTANCE;
            } else {
                guiResources1 = INSTANCE;
            }
        } else {
            guiResources1 = INSTANCE;
        }

        return guiResources1.getClass().getResource(stringBuffer.toString());
    }

    public static void showHelpTopic(String text) {
        showHelpPage(text, (String) null);
    }

    public static URL getHelpTopicUrl(String text) {
        return getHelpPageUrl(text, (String) null);
    }

    public SerializableDimension getWindowSize() {
        return this.windowSize;
    }

    public IntPair getWindowLocation() {
        return this.windowLocation;
    }
}
