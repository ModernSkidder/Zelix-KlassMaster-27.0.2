package com.zelix.klassmaster.util;

import java.io.BufferedInputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class Sha256Digester {
    public final MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
    public byte[] digest;

    public Sha256Digester(String text) throws IOException, NoSuchAlgorithmException {
        BufferedInputStream bufferedInputStream = null;
        try {
            bufferedInputStream = new BufferedInputStream(new FileInputStream(text), 32768);
            this.digestStream(bufferedInputStream);
        } catch (Throwable throwable) {
            if (bufferedInputStream != null) {
                bufferedInputStream.close();
            }
            throw throwable;
        }
        bufferedInputStream.close();
    }

    public Sha256Digester(BufferedInputStream bufferedInputStream) throws IOException, NoSuchAlgorithmException {
        this.digestStream(bufferedInputStream);
    }

    public byte[] getDigest() {
        return this.digest.clone();
    }

    public void digestStream(BufferedInputStream bufferedInputStream) throws IOException {
        byte[] array = new byte[32768];
        int bd = bufferedInputStream.read(array);

        while (true) {
            int index = bd;
            if (index > 0) {
                int bc = index;
                this.messageDigest.update(array, 0, bc);
            }

            if (index == -1) {
                bufferedInputStream.close();
                this.digest = this.messageDigest.digest();
                return;
            }

            bd = bufferedInputStream.read(array);
        }
    }

    public String getHexDigest() {
        byte[] digest = this.getDigest();
        StringBuilder stringBuilder = new StringBuilder();

        for (int i = 0; i < digest.length; i++) {
            String text = Integer.toHexString(digest[i] & 255);
            if (text.length() == 1) {
                text = "0" + text;
            }

            stringBuilder.append(text);
        }

        return stringBuilder.toString();
    }
}
