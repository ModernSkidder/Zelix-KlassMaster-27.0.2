package com.zelix.klassmaster.config;

import com.zelix.klassmaster.exceptions.AssertionFailedException;
import com.zelix.klassmaster.util.SettingsObjectInputStream;

import java.io.*;
import java.util.LinkedHashMap;

public class TrimExcludeSettings extends WizardAppSettings implements Serializable {
    public static TrimExcludeSettings loadFromFile(final String parent) {
        final File file = new File(parent, "ZKM_TEX.ser");
        if (file.exists() && !file.isDirectory() && file.canRead()) {
            ObjectInputStream objectInputStream = null;
            try {
                objectInputStream = new SettingsObjectInputStream(new FileInputStream(file));
                final TrimExcludeSettings trimExcludeSettings = (TrimExcludeSettings) objectInputStream.readObject();
                if (trimExcludeSettings.l == null) {
                    trimExcludeSettings.l = new LinkedHashMap();
                    trimExcludeSettings.p = true;
                } else {
                    trimExcludeSettings.p = true;
                }
                final TrimExcludeSettings trimExcludeSettings2 = trimExcludeSettings;
                try {
                    objectInputStream.close();
                } catch (final IOException exception) {}
                return trimExcludeSettings2;
            } catch (final IOException exception2) {} catch (final ClassNotFoundException exception3) {} catch (final ClassCastException exception4) {} catch (final AssertionFailedException exception5) {
                throw exception5;
            } catch (final Throwable t) {} finally {
                if (objectInputStream != null) {
                    try {
                        objectInputStream.close();
                    } catch (final IOException exception6) {}
                }
            }
        }
        return new TrimExcludeSettings();
    }
}
