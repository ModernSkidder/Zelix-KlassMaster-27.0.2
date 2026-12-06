package com.zelix.klassmaster.util;

public class ByteConversionUtils {
    private ByteConversionUtils() {}

    public static final int lowByte(int value) {
        return value & 0xFF;
    }

    public static byte[] intToBytes(int value) {
        return new byte[]{(byte) (value >>> 24), (byte) (value >>> 16), (byte) (value >>> 8), (byte) value};
    }

    public static byte[] longToBytes(long value) {
        return new byte[]{
                (byte) (value >>> 56), (byte) (value >>> 48), (byte) (value >>> 40), (byte) (value >>> 32), (byte) (value >>> 24), (byte) (value >>> 16), (byte) (value >>> 8), (byte) value
        };
    }

    public static final int toUnsignedByte(int index) {
        return index < 0 ? 256 + index : index;
    }

    public static final int bytesToUnsignedShort(int value, int value2) {
        return (value & 0xFF) << 8 | value2 & 0xFF;
    }

    public static long bytesToLong(byte[] values) {
        return (values[0] & 255L) << 56
                | (values[1] & 255L) << 48
                | (values[2] & 255L) << 40
                | (values[3] & 255L) << 32
                | (values[4] & 255L) << 24
                | (values[5] & 255L) << 16
                | (values[6] & 255L) << 8
                | values[7] & 255L;
    }

    public static final int highByte(int value) {
        return (value & 0xFF00) >> 8;
    }
}
