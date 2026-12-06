package com.zelix.klassmaster.classfile;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class ClassFileInputStream extends DataInputStream {
    private static String b;
    private static String digestAlgorithm;
    private static long readChunkSize;

    static {
        try {
            staticInit();
        } catch (Exception exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    public ByteArrayInputStream byteStream;
    public byte[] digest;

    private ClassFileInputStream(ByteArrayInputStream byteArrayInputStream, byte[] values, boolean flag) {
        super(byteArrayInputStream);
        this.byteStream = byteArrayInputStream;
        if (flag) {
            try {
                MessageDigest messageDigest1 = MessageDigest.getInstance(digestAlgorithm);
                this.digest = messageDigest1.digest(values);
            } catch (NoSuchAlgorithmException noSuchAlgorithmException) {
                this.digest = new byte[0];
            }
        }
    }

    public static ClassFileInputStream fromStream(InputStream inputStream1, int value) throws IOException {
        Boolean boolean1 = true;
        return fromStream(inputStream1, value, boolean1);
    }

    public static ClassFileInputStream fromBytes(byte[] byteArrayInputStream2, boolean flag) throws IOException {
        ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(byteArrayInputStream2);
        return new ClassFileInputStream(byteArrayInputStream, byteArrayInputStream2, flag);
    }

    public static String Q() {
        return b;
    }

    public static ClassFileInputStream fromStream(InputStream inputStream1, int count,
            Boolean boolean1) throws IOException {
        try {
            byte[] array = new byte[count];
            int bc = 0;

            int bd;
            while (bc < count && (bd = inputStream1.read(array, bc, Math.min((int) readChunkSize, count - bc))) != -1) {
                bc += bd;
            }

            ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(array);
            return new ClassFileInputStream(byteArrayInputStream, array, boolean1);
        } finally {
            inputStream1.close();
        }
    }

    public static void n() {
        b = "Lz93oc";
    }

    private static void staticInit() {
        if (Q() != null) {
            n();
        }

        digestAlgorithm = "SHA-1";
        readChunkSize = -5685789525918343168L;
    }

    public byte[] getDigest() {
        return this.digest != null ? this.digest.clone() : null;
    }

    @Override
    public void reset() {
        this.byteStream.reset();
    }
}
