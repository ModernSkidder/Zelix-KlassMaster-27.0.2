package com.zelix.klassmaster.log;

import com.zelix.klassmaster.util.ZKMUtils;

import java.io.OutputStream;
import java.io.PrintWriter;
import java.io.Writer;
import java.util.HashMap;

public class DedupPrintWriter extends PrintWriter {
    public HashMap printedLines = ZKMUtils.createHashMap();

    public DedupPrintWriter(Writer writer1) {
        super(writer1, true);
    }

    public DedupPrintWriter(OutputStream outputStream) {
        super(outputStream);
    }

    @Override
    public void println(String message) {
        if (this.printedLines.put(message, message) == null) {
            super.println(message);
        }
    }
}
