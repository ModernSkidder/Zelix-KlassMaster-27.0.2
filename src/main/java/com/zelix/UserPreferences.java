package com.zelix;

import com.zelix.klassmaster.exceptions.AssertionFailedException;
import com.zelix.klassmaster.util.IntPair;
import com.zelix.klassmaster.util.SerializableDimension;
import com.zelix.klassmaster.util.SettingsObjectInputStream;

import java.io.*;

public class UserPreferences implements Serializable {
    public String i;
    public String o;
    public boolean u;
    public String b;
    public String a;
    public String g;
    public String c;
    public String h;
    public String d;
    public String e;
    public boolean f = true;
    public int j = 1;
    public boolean k = true;
    public boolean l = true;
    public IntPair m = new IntPair(0, 0);
    public SerializableDimension n = new SerializableDimension(400, 300);

    public UserPreferences() {}

    public UserPreferences(final String s) {
        this.f = true;
        this.j = 1;
        this.k = true;
        this.l = true;
        this.m = new IntPair(0, 0);
        this.n = new SerializableDimension(400, 300);
        this.a = "ZKM_O.ser";
        this.b = s;
        final File file = new File(s, "ZKM_O.ser");
        if (file.exists() && !file.isDirectory() && file.canRead()) {
            ObjectInputStream objectInputStream = null;
            try {
                objectInputStream = new SettingsObjectInputStream(new FileInputStream(file));
                final UserPreferences userPreferences = (UserPreferences) objectInputStream.readObject();
                this.u = userPreferences.u;
                this.c = userPreferences.c;
                this.d = userPreferences.d;
                this.e = userPreferences.e;
                this.f = userPreferences.f;
                this.g = userPreferences.g;
                this.o = userPreferences.o;
                this.h = userPreferences.h;
                this.i = userPreferences.i;
                this.j = userPreferences.j;
                this.k = userPreferences.k;
                this.l = userPreferences.l;
                this.m = userPreferences.m;
                this.n = userPreferences.n;
                try {
                    objectInputStream.close();
                } catch (final IOException exception) {}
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
    }

    public synchronized void saveToFile(final String parent, final String child) {
        final File file = new File(parent, child);
        if (file.exists() && (file.isDirectory() || !file.canWrite())) {
            return;
        }
        ObjectOutputStream objectOutputStream = null;
        try {
            objectOutputStream = new ObjectOutputStream(new FileOutputStream(file));
            objectOutputStream.writeObject(this);
            try {
                objectOutputStream.close();
            } catch (final IOException exception) {}
        } catch (final IOException exception2) {} finally {
            if (objectOutputStream != null) {
                try {
                    objectOutputStream.close();
                } catch (final IOException exception3) {}
            }
        }
    }

    public synchronized void setHelpWindowSize(int value, int value2) {
        this.n = new SerializableDimension(value, value2);
    }

    public synchronized String getLastSavePath() {
        return this.g;
    }

    public synchronized void setLastSavePath(String text) {
        this.g = text;
    }

    public synchronized boolean isOpenNestedArchives() {
        return this.u;
    }

    public synchronized void setOpenNestedArchives(boolean flag) {
        this.u = flag;
    }

    public synchronized void savePreferences() {
        this.saveToFile(this.b, this.a);
    }

    public synchronized SerializableDimension getHelpWindowSize() {
        return this.n;
    }

    public synchronized int getIntSetting() {
        return this.j;
    }

    public synchronized void setIntSetting(int value) {
        this.j = value;
    }

    public synchronized String getScriptSaveDirectory() {
        return this.h;
    }

    public synchronized void setScriptSaveDirectory(String text) {
        this.h = text;
    }

    public synchronized String getOpenClassesDirectory() {
        return this.c;
    }

    public synchronized void setOpenClassesDirectory(String text) {
        this.c = text;
    }

    public synchronized String getProGuardConfigDirectory() {
        return this.o;
    }

    public synchronized void setProGuardConfigDirectory(String text) {
        this.o = text;
    }

    public synchronized String getChangeLogDirectory() {
        return this.d;
    }

    public synchronized void setChangeLogDirectory(String text) {
        this.d = text;
    }

    public synchronized boolean isCrossPlatformLookAndFeel() {
        return this.l;
    }

    public synchronized void setCrossPlatformLookAndFeel(boolean flag) {
        this.l = flag;
    }

    public synchronized void setHelpWindowLocation(int value, int value2) {
        this.m = new IntPair(value, value2);
    }

    public synchronized boolean isUseBytecodeClasspath() {
        return this.f;
    }

    public synchronized void setUseBytecodeClasspath(boolean flag) {
        this.f = flag;
    }

    public synchronized boolean isBuildHelperSelected() {
        return this.k;
    }

    public synchronized void setBuildHelperSelected(boolean flag) {
        this.k = flag;
    }

    public synchronized String getBytecodeClasspath() {
        return this.e;
    }

    public synchronized void setBytecodeClasspath(String text) {
        this.e = text;
    }

    public synchronized String getClasspath() {
        return this.i;
    }

    public synchronized void setClasspath(String text) {
        this.i = text;
    }

    public synchronized IntPair getHelpWindowLocation() {
        return this.m;
    }
}
