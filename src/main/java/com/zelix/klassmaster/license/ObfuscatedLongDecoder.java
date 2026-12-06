package com.zelix.klassmaster.license;

public class ObfuscatedLongDecoder {
    private ObfuscatedLongDecoder() {}

    public static long decodeLong(String text) {
        char[] chars = text.toCharArray();
        char[] array = new char[chars.length];

        for (int i = 0; i < chars.length; i++) {
            char bd = chars[i];
            if (bd >= '0' && bd <= '9') {
                if (bd > '0') {
                    bd = (char) (':' - bd + 48);
                }
            } else if (bd >= 'A' && bd <= 'J') {
                bd = (char) (bd - 17);
            } else if (bd >= 'K' && bd <= 'T') {
                bd = (char) (bd - 27);
            } else if (bd >= 'U' && bd <= 'Z') {
                bd = (char) (bd - '%');
            } else if (bd >= 'a' && bd <= 'd') {
                bd = (char) (bd - '+');
            } else if (bd >= 'e' && bd <= 'n') {
                bd = (char) (bd - '5');
            } else if (bd >= 'o' && bd <= 'x') {
                bd = (char) (bd - '?');
            }

            array[i] = bd;
        }

        return Long.parseLong(new String(array));
    }
}
