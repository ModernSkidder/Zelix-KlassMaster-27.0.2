package com.zelix.klassmaster.changelog.parser;

import java.io.IOException;
import java.io.Reader;

public class ChangeLogSimpleCharStream {
    private static final String SECOND_CONSTRUCTOR_ERROR = "\n   ERROR: Second call to the constructor of a static SimpleCharStream.\n       You must either use ReInit() or set the JavaCC option STATIC to false\n       during the generation of this class.";
    public static int bufsize;
    public static int[] bufline;
    public static int available;
    public static int tokenBegin;
    public static int[] bufcolumn;
    public static Reader inputStream;
    public static char[] buffer;
    public static int bufpos = -1;
    public static int column = 0;
    public static int line = 1;
    public static boolean prevCharIsCR = false;
    public static boolean prevCharIsLF = false;
    public static int maxNextCharInd = 0;
    public static int inBuf = 0;
    public static int tabSize = 8;

    public ChangeLogSimpleCharStream(Reader reader1, int value, int value2, int bc) {
        if (inputStream != null) {
            throw new Error(SECOND_CONSTRUCTOR_ERROR);
        }

        inputStream = reader1;
        line = 1;
        column = 1 - 1;
        bufsize = 4096;
        available = 4096;
        buffer = new char[4096];
        bufline = new int[4096];
        bufcolumn = new int[4096];
    }

    public ChangeLogSimpleCharStream(Reader reader1) {
        this(reader1, 1, 1, 4096);
    }

    public static int getColumn() {
        return bufcolumn[bufpos];
    }

    public static void backup(int value) {
        inBuf += value;
        if ((bufpos -= value) < 0) {
            bufpos = bufpos + bufsize;
        }
    }

    public static String GetImage() {
        return bufpos >= tokenBegin
                ? new String(buffer, tokenBegin, bufpos - tokenBegin + 1)
                : new String(buffer, tokenBegin, bufsize - tokenBegin) + new String(buffer, 0, bufpos + 1);
    }

    public static char[] GetSuffix(int count) {
        char[] array = new char[count];
        if (bufpos + 1 >= count) {
            System.arraycopy(buffer, bufpos - count + 1, array, 0, count);
        } else {
            System.arraycopy(buffer, bufsize - (count - bufpos - 1), array, 0, count - bufpos - 1);
            System.arraycopy(buffer, 0, array, count - bufpos - 1, bufpos + 1);
        }

        return array;
    }

    public static void ExpandBuff(boolean flag) {
        char[] array = new char[bufsize + 2048];
        int[] array2 = new int[bufsize + 2048];
        int[] bc = new int[bufsize + 2048];

        try {
            if (flag) {
                System.arraycopy(buffer, tokenBegin, array, 0, bufsize - tokenBegin);
                System.arraycopy(buffer, 0, array, bufsize - tokenBegin, bufpos);
                buffer = array;
                System.arraycopy(bufline, tokenBegin, array2, 0, bufsize - tokenBegin);
                System.arraycopy(bufline, 0, array2, bufsize - tokenBegin, bufpos);
                bufline = array2;
                System.arraycopy(bufcolumn, tokenBegin, bc, 0, bufsize - tokenBegin);
                System.arraycopy(bufcolumn, 0, bc, bufsize - tokenBegin, bufpos);
                bufcolumn = bc;
                maxNextCharInd = bufpos = bufpos + (bufsize - tokenBegin);
            } else {
                System.arraycopy(buffer, tokenBegin, array, 0, bufsize - tokenBegin);
                buffer = array;
                System.arraycopy(bufline, tokenBegin, array2, 0, bufsize - tokenBegin);
                bufline = array2;
                System.arraycopy(bufcolumn, tokenBegin, bc, 0, bufsize - tokenBegin);
                bufcolumn = bc;
                maxNextCharInd = bufpos = bufpos - tokenBegin;
            }
        } catch (Throwable throwable) {
            throw new Error(throwable.getMessage());
        }

        bufsize += 2048;
        available = bufsize;
        tokenBegin = 0;
    }

    public static void UpdateLineColumn(char character) {
        column++;
        if (prevCharIsLF) {
            prevCharIsLF = false;
            int bc = line;
            column = 1;
            line = bc + 1;
        } else if (prevCharIsCR) {
            prevCharIsCR = false;
            if (character == '\n') {
                prevCharIsLF = true;
            } else {
                int value = line;
                column = 1;
                line = value + 1;
            }
        }

        switch (character) {
            case '\t':
                column--;
                column = column + (tabSize - column % tabSize);
                break;
            case '\n':
                prevCharIsLF = true;
            case '\u000b':
            case '\f':
            default:
                break;
            case '\r':
                prevCharIsCR = true;
        }

        bufline[bufpos] = line;
        bufcolumn[bufpos] = column;
    }

    public static int getLine() {
        return bufcolumn[tokenBegin];
    }

    public static char readChar() throws IOException {
        if (inBuf > 0) {
            inBuf--;
            if (++bufpos == bufsize) {
                bufpos = 0;
            }

            return buffer[bufpos];
        }
        if (++bufpos >= maxNextCharInd) {
            FillBuff();
        }
        char character = buffer[bufpos];
        UpdateLineColumn(character);
        return character;
    }

    public static int getEndColumn() {
        return bufline[bufpos];
    }

    public static char BeginToken() throws IOException {
        tokenBegin = -1;
        char character = readChar();
        tokenBegin = bufpos;
        return character;
    }

    public static void FillBuff() throws IOException {
        if (maxNextCharInd == available) {
            if (available == bufsize) {
                if (tokenBegin > 2048) {
                    maxNextCharInd = 0;
                    bufpos = 0;
                    available = tokenBegin;
                } else if (tokenBegin < 0) {
                    maxNextCharInd = 0;
                    bufpos = 0;
                } else {
                    ExpandBuff(false);
                }
            } else if (available > tokenBegin) {
                available = bufsize;
            } else if (tokenBegin - available < 2048) {
                ExpandBuff(true);
            } else {
                available = tokenBegin;
            }
        }

        try {
            int value;
            if ((value = inputStream.read(buffer, maxNextCharInd, available - maxNextCharInd)) == -1) {
                inputStream.close();
                throw new IOException();
            }

            maxNextCharInd += value;
        } catch (IOException iOException) {
            bufpos--;
            backup(0);
            if (tokenBegin == -1) {
                tokenBegin = bufpos;
            }

            throw iOException;
        }
    }

    public static int getEndLine() {
        return bufline[tokenBegin];
    }

    public void ReInit(Reader reader1) {
        inputStream = reader1;
        line = 1;
        column = 1 - 1;
        if (buffer == null || 4096 != buffer.length) {
            bufsize = 4096;
            available = 4096;
            buffer = new char[4096];
            bufline = new int[4096];
            bufcolumn = new int[4096];
        }

        prevCharIsCR = false;
        prevCharIsLF = false;
        maxNextCharInd = 0;
        inBuf = 0;
        tokenBegin = 0;
        bufpos = -1;
    }

    public void ReInit_v(Reader reader1) {
        this.ReInit(reader1);
    }
}
