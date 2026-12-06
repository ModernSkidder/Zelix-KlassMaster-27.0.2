package com.zelix.klassmaster.config;

import com.zelix.klassmaster.util.ZKMAssert;

import java.io.*;
import java.util.*;

public abstract class PersistedStringList implements Serializable {
    public transient boolean p;
    public Map l = new LinkedHashMap();

    public final Enumeration enumerateEntries() {
        ZKMAssert.assertNotNull(this.l, "Unexpected null value (A) : " + this.p);
        Set set1 = this.l.keySet();
        ZKMAssert.assertNotNull(set1, "Unexpected null value (B) : " + this.p);
        return Collections.enumeration(set1);
    }

    public final int getEntryCount() {
        return this.l.size();
    }

    public void setEntries(List list1) {
        this.l.clear();

        for (int i = 0; i < list1.size(); i++) {
            String text = (String) list1.get(i);
            this.l.put(text, text);
        }
    }

    public final List getEntryList() {
        return new ArrayList(this.l.keySet());
    }

    public final void saveToFile(final String parent, final String child) {
        final File file = new File(parent, child);
        if (file.exists() && (file.isDirectory() || !file.canWrite())) {
            return;
        }
        ObjectOutputStream objectOutputStream = null;
        try {
            objectOutputStream = new ObjectOutputStream(new FileOutputStream(file));
            objectOutputStream.writeObject(this);
            this.p = true;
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

    public final boolean isSaved() {
        return this.p;
    }
}
