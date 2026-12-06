package com.zelix.klassmaster.classfile.constpool;

import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Map;

public class RemappedConstantPool extends AbstractConstantPool {
    private final Map replacementMap;

    public RemappedConstantPool(AbstractConstantPool abstractConstantPool, ConstantPoolEntry[] constantPoolEntrys,
            Map map1) {
        super(abstractConstantPool.classFile);
        this.entries = constantPoolEntrys;
        this.replacementMap = map1;
        this.renumberEntries();
    }

    @Override
    public boolean isProgramPool() {
        return true;
    }

    @Override
    public void renameThisClass(Object context) {}

    public void writeEntries(DataOutputStream dataOutputStream) throws IOException {
        dataOutputStream.writeShort(this.entries.length);

        for (int i = 1; i < this.entries.length; i++) {
            if (this.entries[i] != null) {
                this.entries[i].writeRemappedTo(dataOutputStream, this.replacementMap);
            }
        }
    }

    @Override
    public void applyPackageRenames(Object context) {}

    public Map getReplacementMap() {
        return this.replacementMap;
    }

    @Override
    public void applyClassRenames(Object context, Object context2) throws ZKMException, IOException {}
}
