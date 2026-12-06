package com.zelix.klassmaster.script;

import com.zelix.klassmaster.util.ZKMStringUtils;

import java.io.*;

public class ProcessOutputPump extends Thread {
    public InputStream inputStream;
    public PrintWriter logWriter;
    public String linePrefix;
    public boolean isErrorStream;

    public ProcessOutputPump(InputStream inputStream1, PrintWriter printWriter, int value, boolean isErrorStream) {
        this.inputStream = inputStream1;
        this.logWriter = printWriter;
        if (isErrorStream) {
            this.linePrefix = ZKMStringUtils.pad("ERROR: ", 82, value, 32);
        } else {
            this.linePrefix = ZKMStringUtils.pad("", 76, value, 32);
        }

        this.isErrorStream = isErrorStream;
    }

    @Override
    public void run() {
        boolean flag = false;

        try {
            InputStreamReader inputStreamReader = new InputStreamReader(this.inputStream);
            BufferedReader bufferedReader = new BufferedReader(inputStreamReader);

            String text;
            while ((text = bufferedReader.readLine()) != null) {
                flag = true;
                this.logWriter.println(this.linePrefix + text);
            }
        } catch (IOException iOException) {
            iOException.printStackTrace();
        }

        if (flag) {
            System.out.println(this.linePrefix + "Output generated and written to log.");
        }
    }
}
