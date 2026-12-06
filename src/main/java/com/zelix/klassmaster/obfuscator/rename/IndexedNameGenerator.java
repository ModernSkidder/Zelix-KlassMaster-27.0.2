package com.zelix.klassmaster.obfuscator.rename;

import java.util.ArrayList;

public class IndexedNameGenerator extends JavaKeywords {
    public final int firstCharRadix;
    public final int subsequentCharRadix;
    public char[] charBuffer = new char[6];
    public int caseMode = 0;
    public String prefix;
    private ArrayList nameCache = new ArrayList(1024);

    public IndexedNameGenerator() {
        this(null);
    }

    public IndexedNameGenerator(String text) {
        this.prefix = text;
        this.firstCharRadix = 52;
        this.subsequentCharRadix = 62;
    }

    public final char getSubsequentChar(int index) {
        char character;
        if (this.caseMode == 0) {
            if (index <= 25) {
                character = (char) (97 + index);
            } else if (index <= 51) {
                character = (char) (39 + index);
            } else {
                character = (char) (index - 4);
            }
        } else if (index <= 25) {
            character = (char) (97 + index);
        } else {
            character = (char) (22 + index);
        }

        return character;
    }

    public final String getNonKeywordName(int value) {
        String nameAt;
        do {
            nameAt = this.getNameAt(value);
        } while (nameAt == null);

        return nameAt;
    }

    public final String getNameAt(int index) {
        if (index < this.nameCache.size()) {
            return (String) this.nameCache.get(index);
        }

        int index2 = 0;
        this.charBuffer[index2++] = this.getFirstChar(index % this.firstCharRadix);

        for (int i = index / this.firstCharRadix; i > 0; i /= this.subsequentCharRadix) {
            this.charBuffer[index2++] = this.getSubsequentChar(i % this.subsequentCharRadix);
        }

        String text = new String(this.charBuffer, 0, index2);
        if (this.prefix != null) {
            text = this.prefix + text;
        }

        if (JavaKeywords.RESERVED_WORDS.contains(text)) {
            text = null;
        }

        if (index == this.nameCache.size()) {
            this.nameCache.add(text);
        }

        return text;
    }

    public final char getFirstChar(int index) {
        return index <= 25 ? (char) (97 + index) : (char) (39 + index);
    }
}
