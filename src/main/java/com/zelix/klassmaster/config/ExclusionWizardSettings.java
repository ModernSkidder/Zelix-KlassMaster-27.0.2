package com.zelix.klassmaster.config;

import com.zelix.klassmaster.exceptions.AssertionFailedException;
import com.zelix.klassmaster.util.SettingsObjectInputStream;

import java.io.*;
import java.util.LinkedHashMap;
import java.util.List;

public class ExclusionWizardSettings extends WizardAppSettings implements Serializable {
    public boolean g = false;
    public String h = null;

    public static ExclusionWizardSettings loadFromFile(final String parent) {
        final File file = new File(parent, "ZKM_EX.ser");
        if (file.exists() && !file.isDirectory() && file.canRead()) {
            ObjectInputStream objectInputStream = null;
            try {
                objectInputStream = new SettingsObjectInputStream(new FileInputStream(file));
                final ExclusionWizardSettings exclusionWizardSettings = (ExclusionWizardSettings) objectInputStream.readObject();
                if (exclusionWizardSettings.l == null) {
                    exclusionWizardSettings.l = new LinkedHashMap();
                    exclusionWizardSettings.p = true;
                } else {
                    exclusionWizardSettings.p = true;
                }
                final ExclusionWizardSettings exclusionWizardSettings2 = exclusionWizardSettings;
                try {
                    objectInputStream.close();
                } catch (final IOException exception) {}
                return exclusionWizardSettings2;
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
        return new ExclusionWizardSettings();
    }

    public String getSelectedPackageName() {
        return this.h;
    }

    public boolean isPackageSelected() {
        return this.g;
    }

    public boolean isExactPackageName(String text) {
        return text != null && text.length() > 0 && text.indexOf("*") == -1 && text.indexOf("^") == -1 && text.charAt(text.length() - 1) == '.';
    }

    public void setPackageSelection(boolean flag, String text) {
        this.g = flag;
        this.h = text;
    }

    @Override
    public void setEntries(List list1) {
        super.l.clear();
        int index = 0;
        String text = null;

        for (int i = 0; i < list1.size(); i++) {
            String text2 = (String) list1.get(i);
            super.l.put(text2, text2);
            if (this.isExactPackageName(text2)) {
                if (++index == 1) {
                    text = text2;
                }
            }
        }

        boolean flag;
        if (super.f != null) {
            if (super.f.length() > 0) {
                if (super.d) {
                    if (!super.l.containsKey(super.f)) {
                        super.d = false;
                        flag = this.g;
                    } else {
                        flag = this.g;
                    }
                } else if (super.l.containsKey(super.f)) {
                    super.d = true;
                    flag = this.g;
                } else {
                    flag = this.g;
                }
            } else {
                flag = this.g;
            }
        } else {
            flag = this.g;
        }

        if (flag) {
            if (!super.l.containsKey(this.h)) {
                this.g = false;
                flag = this.g;
            } else {
                flag = this.g;
            }
        } else if (super.l.containsKey(this.h)) {
            this.g = true;
            flag = this.g;
        } else {
            flag = this.g;
        }

        if (!flag && index > 0) {
            this.g = true;
            this.h = text;
        }
    }
}
