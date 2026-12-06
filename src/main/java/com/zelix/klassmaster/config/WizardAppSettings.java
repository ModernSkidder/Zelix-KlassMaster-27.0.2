package com.zelix.klassmaster.config;

public abstract class WizardAppSettings extends PersistedStringList {
    public transient int e;
    public String f;
    public boolean c;
    public boolean d = false;

    public boolean isMainClassApplication() {
        return this.c;
    }

    public String getMainClassName() {
        return this.f;
    }

    public int getApplicationType() {
        return this.e;
    }

    public void setApplicationType(int value) {
        this.e = value;
    }

    public void setMainClass(boolean flag, String text, boolean flag2) {
        this.d = flag;
        if (this.d) {
            this.f = text;
            this.c = flag2;
        } else {
            this.f = null;
        }
    }

    public boolean hasMainClass() {
        return this.d;
    }
}
