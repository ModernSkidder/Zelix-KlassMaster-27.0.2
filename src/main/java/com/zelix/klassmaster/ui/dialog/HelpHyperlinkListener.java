package com.zelix.klassmaster.ui.dialog;

import javax.swing.event.HyperlinkEvent;
import javax.swing.event.HyperlinkEvent.EventType;
import javax.swing.event.HyperlinkListener;
import java.net.URL;

public class HelpHyperlinkListener implements HyperlinkListener {
    private static final String SEPARATOR = " : ";
    public final ClassOpenWarningsDialog dialog;

    public HelpHyperlinkListener(ClassOpenWarningsDialog classOpenWarningsDialog) {
        this.dialog = classOpenWarningsDialog;
    }

    @Override
    public void hyperlinkUpdate(HyperlinkEvent hyperlinkEvent) {
        if (hyperlinkEvent.getEventType() == EventType.ACTIVATED) {
            URL uRL = null;

            try {
                uRL = hyperlinkEvent.getURL();
                this.dialog.helpPane.setPage(uRL);
            } catch (Throwable throwable) {
                this.dialog.helpPane.setText(throwable.toString() + SEPARATOR + uRL);
            }
        }
    }
}
