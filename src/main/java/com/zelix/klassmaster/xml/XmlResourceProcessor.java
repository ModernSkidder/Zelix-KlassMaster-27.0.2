package com.zelix.klassmaster.xml;

import com.zelix.klassmaster.archive.ZKMFileUtils;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.util.MutableInt;
import com.zelix.klassmaster.util.ObservableHolder;
import com.zelix.klassmaster.util.TwoKeyMap;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public class XmlResourceProcessor {
    private static final String[] ASCII_CHAR_STRINGS = new String[]{
            "\u0000",
            "\u0001",
            "\u0002",
            "\u0003",
            "\u0004",
            "\u0005",
            "\u0006",
            "\u0007",
            "\b",
            "\t",
            "\n",
            "\u000b",
            "\f",
            "\r",
            "\u000e",
            "\u000f",
            "\u0010",
            "\u0011",
            "\u0012",
            "\u0013",
            "\u0014",
            "\u0015",
            "\u0016",
            "\u0017",
            "\u0018",
            "\u0019",
            "\u001a",
            "\u001b",
            "\u001c",
            "\u001d",
            "\u001e",
            "\u001f",
            " ",
            "!",
            "\"",
            "#",
            "$",
            "%",
            "&",
            "'",
            "(",
            ")",
            "*",
            "+",
            ",",
            "-",
            ".",
            "/",
            "0",
            "1",
            "2",
            "3",
            "4",
            "5",
            "6",
            "7",
            "8",
            "9",
            ":",
            ";",
            "<",
            "=",
            ">",
            "?",
            "@",
            "A",
            "B",
            "C",
            "D",
            "E",
            "F",
            "G",
            "H",
            "I",
            "J",
            "K",
            "L",
            "M",
            "N",
            "O",
            "P",
            "Q",
            "R",
            "S",
            "T",
            "U",
            "V",
            "W",
            "X",
            "Y",
            "Z",
            "[",
            "\\",
            "]",
            "^",
            "_",
            "`",
            "a",
            "b",
            "c",
            "d",
            "e",
            "f",
            "g",
            "h",
            "i",
            "j",
            "k",
            "l",
            "m",
            "n",
            "o",
            "p",
            "q",
            "r",
            "s",
            "t",
            "u",
            "v",
            "w",
            "x",
            "y",
            "z",
            "{",
            "|",
            "}",
            "~",
            "\u007f"
    };
    public final XmlContentHandler contentHandler;
    public final String resourceName;
    public String currentTagName;
    public XmlElementNode currentElement;
    public Map methodReferences;
    public Map classReferences;
    public TwoKeyMap methodNameReferences;
    public Map fieldReferences;
    public int attributeState = 1;
    public StringBuilder characterData = new StringBuilder();
    public StringBuilder tagNameBuffer = new StringBuilder();
    public boolean tagNameStarted = false;
    public boolean tagNameComplete = false;
    public StringBuilder processingInstruction = new StringBuilder();
    public StringBuilder pendingWhitespace = new StringBuilder();
    private int parserState = 1;
    private char quoteChar = '~';
    private StringBuilder tokenBuffer = new StringBuilder();
    private boolean hasNonWhitespaceText = false;

    public XmlResourceProcessor(InputStream inputStream1, OutputStream outputStream,
            XmlContentHandler xmlContentHandler, String text, int value, int value2, int bc, String text2,
            boolean flag) throws ZKMException, IOException {
        String text3;
        if (text == null) {
            text3 = "UTF-8";
        } else {
            text3 = text;
        }

        ZKMFileUtils.readBytes(inputStream1, value);
        PushbackReader pushbackReader = new PushbackReader(new BufferedReader(new InputStreamReader(inputStream1, text3)), 7);
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        this.contentHandler = xmlContentHandler;
        this.resourceName = text2;
        PrintWriter printWriter = new PrintWriter(new BufferedWriter(new OutputStreamWriter(byteArrayOutputStream, text3)));
        ArrayList arrayList = new ArrayList();
        this.parse(pushbackReader, arrayList, printWriter, flag);
        this.flushOutput(arrayList, printWriter);
        printWriter.close();
        byte[] bd = byteArrayOutputStream.toByteArray();
        bd = prependByteOrderMark(bd, value2, bc);
        outputStream.write(bd);
        outputStream.flush();
    }

    public XmlResourceProcessor(InputStream inputStream1, XmlContentHandler xmlContentHandler, String text, int value,
            Map map1, Map map2, Map map3, TwoKeyMap twoKeyMap, String text2) throws ZKMException, IOException {
        String text3;
        if (text == null) {
            text3 = "UTF-8";
        } else {
            text3 = text;
        }

        ZKMFileUtils.readBytes(inputStream1, value);
        PushbackReader pushbackReader = new PushbackReader(new BufferedReader(new InputStreamReader(inputStream1, text3)), 7);
        this.contentHandler = xmlContentHandler;
        this.resourceName = text2;
        this.classReferences = map1;
        this.fieldReferences = map2;
        this.methodReferences = map3;
        this.methodNameReferences = twoKeyMap;
        Boolean boolean1 = false;
        Object printWriter = null;
        this.parse(pushbackReader, (List) null, (PrintWriter) printWriter, boolean1);
    }

    public static String readFileContent(File file1, ObservableHolder observableHolder, MutableInt mutableInt,
            MutableInt mutableInt1, MutableInt mutableInt2) throws ZKMException, IOException {
        String value = detectEncoding(new FileInputStream(file1), mutableInt, mutableInt1, mutableInt2);
        observableHolder.setValue(value);
        return ZKMFileUtils.readFileAsString(file1, value);
    }

    public static String detectByteOrderMark(PushbackInputStream pushbackInputStream, MutableInt mutableInt,
            MutableInt mutableInt1, MutableInt mutableInt2) throws IOException {
        mutableInt1.setValue(0);
        mutableInt.setValue(0);
        mutableInt2.setValue(Integer.MAX_VALUE);
        String text = "UTF-8";
        byte[] array = new byte[4];
        int index = ZKMFileUtils.readFully(pushbackInputStream, array);
        if (index == -1) {
            index = 0;
            pushbackInputStream.unread(array);
        } else {
            pushbackInputStream.unread(array);
        }

        if (index > 1) {
            int bc = array[0] & 255;
            int bd = array[1] & 255;
            int be = array[2] & 255;
            int bf = array[3] & 255;
            if (bc != 60 || bd != 63 || be != 120 || bf != 109) {
                if (bc == 239 && bd == 187 && be == 191) {
                    mutableInt1.setValue(3);
                    mutableInt.setValue(3);
                } else if (bc == 255 && bd == 254) {
                    text = "UTF-16";
                    mutableInt1.setValue(2);
                    mutableInt2.setValue(0);
                } else if (bc == 254 && bd == 255) {
                    text = "UTF-16";
                    mutableInt1.setValue(2);
                    mutableInt2.setValue(1);
                } else if (bc == 60 && bd == 0 && be == 63 && bf == 0) {
                    text = "UTF-16LE";
                    mutableInt2.setValue(0);
                } else if (bc == 0 && bd == 60 && be == 0 && bf == 63) {
                    text = "UTF-16BE";
                    mutableInt2.setValue(1);
                }
            }
        }

        return text;
    }

    public static String readZipEntryContent(ZipFile zipFile1, ZipEntry zipEntry1, ObservableHolder observableHolder,
            MutableInt mutableInt, MutableInt mutableInt1, MutableInt mutableInt2) throws ZKMException, IOException {
        String value = detectEncoding(zipFile1.getInputStream(zipEntry1), mutableInt, mutableInt1, mutableInt2);
        observableHolder.setValue(value);
        return ZKMFileUtils.readEntryAsString(zipFile1, zipEntry1, value);
    }

    public static byte[] prependByteOrderMark(byte[] values, int index, int bc) {
        byte[] bd = values;
        if (index > 0) {
            switch (index) {
                case 2:
                    if (bd.length < 2 || bd[0] != -2 && bd[0] != -1) {
                        byte[] bg = new byte[2];
                        if (bc == 1) {
                            bg[0] = -2;
                            bg[1] = -1;
                        } else if (bc == 0) {
                            bg[0] = -1;
                            bg[1] = -2;
                        }

                        byte[] bf = new byte[bd.length + 2];
                        bf[0] = bg[0];
                        bf[1] = bg[1];
                        System.arraycopy(bd, 0, bf, 2, bd.length);
                        bd = bf;
                    }
                    break;
                case 3:
                    if (bd.length < 3 || bd[0] != -17) {
                        byte[] be = new byte[bd.length + 3];
                        be[0] = -17;
                        be[1] = -69;
                        be[2] = -65;
                        System.arraycopy(bd, 0, be, 3, bd.length);
                        bd = be;
                    }
            }
        }

        return bd;
    }

    public static String detectEncoding(final InputStream in, final MutableInt mutableInt, final MutableInt mutableInt2,
            final MutableInt mutableInt3) {
        String detectByteOrderMark = null;
        String trim = null;
        PushbackReader pushbackReader = null;
        final PushbackInputStream in2 = new PushbackInputStream(in, 4);
        try {
            int n = 1;
            final StringBuffer sb = new StringBuffer();
            detectByteOrderMark = detectByteOrderMark(in2, mutableInt, mutableInt2, mutableInt3);
            ZKMFileUtils.readBytes(in2, mutableInt.getValue());
            pushbackReader = new PushbackReader(new BufferedReader(new InputStreamReader(in2, detectByteOrderMark)), 7);
            int read;
            while ((read = pushbackReader.read()) != -1) {
                final char c = (char) read;
                if (c != ' ' && c != '\t' && c != '\n') {
                    if (c == '\r') {
                        continue;
                    }
                    if (n != 0) {
                        n = 0;
                        final int read2;
                        if (c == '<' && (read2 = pushbackReader.read()) != -1 && (char) read2 == '?') {
                            continue;
                        }
                        break;
                    } else if (c == '?') {
                        final int read3;
                        if ((read3 = pushbackReader.read()) != -1) {
                            final char character = (char) read3;
                            if (character == '>') {
                                break;
                            }
                            pushbackReader.unread(character);
                            sb.append(c);
                        } else {
                            sb.append(c);
                        }
                    } else {
                        sb.append(c);
                    }
                }
            }
            final String text = sb.toString();
            final int index = text.indexOf("encoding=\"");
            if (index > -1) {
                final int index3 = index + "encoding=\"".length();
                if (index3 < text.length()) {
                    final int index2 = text.indexOf(34, index3);
                    if (index2 > -1) {
                        trim = text.substring(index3, index2).trim();
                        if (trim.length() == 0) {
                            trim = null;
                        }
                    }
                }
            }
            try {
                pushbackReader.close();
            } catch (final IOException exception) {}
        } catch (final IOException exception2) {} finally {
            if (pushbackReader != null) {
                try {
                    pushbackReader.close();
                } catch (final IOException exception3) {}
            } else if (in != null) {
                try {
                    in.close();
                } catch (final IOException exception4) {}
            }
        }
        if (trim == null) {
            trim = detectByteOrderMark;
        }
        if (trim.equals("UTF-16")) {
            if (mutableInt2.getValue() == 2) {
                mutableInt.setValue(2);
            }
            if (mutableInt3.getValue() == 0) {
                trim = "UTF-16LE";
            } else if (mutableInt3.getValue() == 1) {
                trim = "UTF-16BE";
            }
        }
        return trim;
    }

    public void parse(PushbackReader pushbackReader, List list1, PrintWriter printWriter,
            boolean flag) throws ZKMException, IOException {
        boolean flag2 = false;
        int value = 0;

        while (value != -1 && (value = pushbackReader.read()) != -1) {
            char index = (char) value;
            boolean flag3 = index == ' ' || index == '\t' || index == '\n' || index == '\r';
            label490:
            switch (this.parserState) {
                case 1:
                    if (index == '<') {
                        this.hasNonWhitespaceText = false;
                        String text = this.characterData.toString();
                        if (text.length() > 0) {
                            this.handleCharacterData(text, this.currentTagName, list1, printWriter);
                            this.characterData.setLength(0);
                        }

                        if (list1 != null) {
                            list1.add(this.pendingWhitespace.toString());
                            this.pendingWhitespace.setLength(0);
                            list1.add(ASCII_CHAR_STRINGS[index]);
                        }

                        if ((value = pushbackReader.read()) != -1) {
                            char bn = (char) value;
                            if (bn == '!') {
                                if (list1 != null) {
                                    list1.add(ASCII_CHAR_STRINGS[bn]);
                                }

                                if ((value = pushbackReader.read()) != -1) {
                                    char bd = (char) value;
                                    if (bd == '-') {
                                        if ((value = pushbackReader.read()) != -1) {
                                            char be = (char) value;
                                            if (be == '-') {
                                                if (list1 != null) {
                                                    list1.add("--");
                                                }

                                                StringBuilder stringBuilder1 = new StringBuilder();
                                                this.readComment(stringBuilder1, pushbackReader);
                                                if (list1 != null) {
                                                    if (!flag) {
                                                        list1.add(stringBuilder1.toString());
                                                    } else {
                                                        list1.remove(list1.size() - 1);
                                                        list1.remove(list1.size() - 1);
                                                        list1.remove(list1.size() - 1);
                                                    }
                                                }
                                            } else {
                                                pushbackReader.unread(be);
                                                pushbackReader.unread(bd);
                                                this.setParserState(3);
                                            }
                                        } else if (list1 != null) {
                                            list1.add(ASCII_CHAR_STRINGS[bd]);
                                        }
                                    } else if (bd == '[') {
                                        if ((value = pushbackReader.read()) != -1) {
                                            char bp = (char) value;
                                            if (bp == 'C') {
                                                if ((value = pushbackReader.read()) != -1) {
                                                    char br = (char) value;
                                                    if (br == 'D') {
                                                        if ((value = pushbackReader.read()) != -1) {
                                                            char bf = (char) value;
                                                            if (bf == 'A') {
                                                                if ((value = pushbackReader.read()) != -1) {
                                                                    char bg = (char) value;
                                                                    if (bg == 'T') {
                                                                        if ((value = pushbackReader.read()) != -1) {
                                                                            char bh = (char) value;
                                                                            if (bh == 'A') {
                                                                                if ((value = pushbackReader.read()) != -1) {
                                                                                    char bi = (char) value;
                                                                                    if (bi == '[') {
                                                                                        XmlResourceProcessor xmlResourceProcessor1;
                                                                                        byte ck;
                                                                                        if (list1 != null) {
                                                                                            list1.add("[CDATA[");
                                                                                            xmlResourceProcessor1 = this;
                                                                                            ck = 6;
                                                                                        } else {
                                                                                            xmlResourceProcessor1 = this;
                                                                                            ck = 6;
                                                                                        }

                                                                                        Integer integer = Integer.valueOf(ck);
                                                                                        xmlResourceProcessor1.setParserState(integer);
                                                                                    } else {
                                                                                        pushbackReader.unread(bi);
                                                                                        pushbackReader.unread(bh);
                                                                                        pushbackReader.unread(bg);
                                                                                        pushbackReader.unread(bf);
                                                                                        pushbackReader.unread(br);
                                                                                        pushbackReader.unread(bp);
                                                                                        pushbackReader.unread(bd);
                                                                                        this.setParserState(3);
                                                                                    }
                                                                                } else if (list1 != null) {
                                                                                    list1.add("[CDATA");
                                                                                }
                                                                            } else {
                                                                                pushbackReader.unread(bh);
                                                                                pushbackReader.unread(bg);
                                                                                pushbackReader.unread(bf);
                                                                                pushbackReader.unread(br);
                                                                                pushbackReader.unread(bp);
                                                                                pushbackReader.unread(bd);
                                                                                this.setParserState(3);
                                                                            }
                                                                        } else if (list1 != null) {
                                                                            list1.add("[CDAT");
                                                                        }
                                                                    } else {
                                                                        pushbackReader.unread(bg);
                                                                        pushbackReader.unread(bf);
                                                                        pushbackReader.unread(br);
                                                                        pushbackReader.unread(bp);
                                                                        pushbackReader.unread(bd);
                                                                        this.setParserState(3);
                                                                    }
                                                                } else if (list1 != null) {
                                                                    list1.add("[CDA");
                                                                }
                                                            } else {
                                                                pushbackReader.unread(bf);
                                                                pushbackReader.unread(br);
                                                                pushbackReader.unread(bp);
                                                                pushbackReader.unread(bd);
                                                                this.setParserState(3);
                                                            }
                                                        } else if (list1 != null) {
                                                            list1.add("[CD");
                                                        }
                                                    } else {
                                                        pushbackReader.unread(br);
                                                        pushbackReader.unread(bp);
                                                        pushbackReader.unread(bd);
                                                        this.setParserState(3);
                                                    }
                                                } else if (list1 != null) {
                                                    list1.add("[C");
                                                }
                                            } else {
                                                pushbackReader.unread(bp);
                                                pushbackReader.unread(bd);
                                                this.setParserState(3);
                                            }
                                        } else if (list1 != null) {
                                            list1.add(bd);
                                        }
                                    } else if (bd == 'D') {
                                        if ((value = pushbackReader.read()) != -1) {
                                            char bq = (char) value;
                                            if (bq == 'O') {
                                                if ((value = pushbackReader.read()) != -1) {
                                                    char bs = (char) value;
                                                    if (bs == 'C') {
                                                        if ((value = pushbackReader.read()) != -1) {
                                                            char bt = (char) value;
                                                            if (bt == 'T') {
                                                                if ((value = pushbackReader.read()) != -1) {
                                                                    char bu = (char) value;
                                                                    if (bu == 'Y') {
                                                                        if ((value = pushbackReader.read()) != -1) {
                                                                            char bv = (char) value;
                                                                            if (bv == 'P') {
                                                                                if ((value = pushbackReader.read()) != -1) {
                                                                                    char bw = (char) value;
                                                                                    if (bw == 'E') {
                                                                                        if (list1 != null) {
                                                                                            list1.add("DOCTYPE");
                                                                                        }

                                                                                        this.setParserState(4);
                                                                                    } else {
                                                                                        pushbackReader.unread(bw);
                                                                                        pushbackReader.unread(bv);
                                                                                        pushbackReader.unread(bu);
                                                                                        pushbackReader.unread(bt);
                                                                                        pushbackReader.unread(bs);
                                                                                        pushbackReader.unread(bq);
                                                                                        pushbackReader.unread(bd);
                                                                                        this.setParserState(3);
                                                                                    }
                                                                                } else if (list1 != null) {
                                                                                    list1.add("DOCTYP");
                                                                                }
                                                                            } else {
                                                                                pushbackReader.unread(bv);
                                                                                pushbackReader.unread(bu);
                                                                                pushbackReader.unread(bt);
                                                                                pushbackReader.unread(bs);
                                                                                pushbackReader.unread(bq);
                                                                                pushbackReader.unread(bd);
                                                                                this.setParserState(3);
                                                                            }
                                                                        } else if (list1 != null) {
                                                                            list1.add("DOCTY");
                                                                        }
                                                                    } else {
                                                                        pushbackReader.unread(bu);
                                                                        pushbackReader.unread(bt);
                                                                        pushbackReader.unread(bs);
                                                                        pushbackReader.unread(bq);
                                                                        pushbackReader.unread(bd);
                                                                        this.setParserState(3);
                                                                    }
                                                                } else if (list1 != null) {
                                                                    list1.add("DOCT");
                                                                }
                                                            } else {
                                                                pushbackReader.unread(bt);
                                                                pushbackReader.unread(bs);
                                                                pushbackReader.unread(bq);
                                                                pushbackReader.unread(bd);
                                                                this.setParserState(3);
                                                            }
                                                        } else if (list1 != null) {
                                                            list1.add("DOC");
                                                        }
                                                    } else {
                                                        pushbackReader.unread(bs);
                                                        pushbackReader.unread(bq);
                                                        pushbackReader.unread(bd);
                                                        this.setParserState(3);
                                                    }
                                                } else if (list1 != null) {
                                                    list1.add("DO");
                                                }
                                            } else {
                                                pushbackReader.unread(bq);
                                                pushbackReader.unread(bd);
                                                this.setParserState(3);
                                            }
                                        } else if (list1 != null) {
                                            list1.add(ASCII_CHAR_STRINGS[bd]);
                                        }
                                    } else {
                                        pushbackReader.unread(bd);
                                        this.setParserState(3);
                                    }
                                }
                            } else if (bn == '?') {
                                if (list1 != null) {
                                    list1.add(ASCII_CHAR_STRINGS[bn]);
                                }

                                this.setParserState(2);
                            } else if (bn == '/') {
                                XmlResourceProcessor xmlResourceProcessor2;
                                byte value2;
                                if (list1 != null) {
                                    list1.add(ASCII_CHAR_STRINGS[bn]);
                                    xmlResourceProcessor2 = this;
                                    value2 = 8;
                                } else {
                                    xmlResourceProcessor2 = this;
                                    value2 = 8;
                                }

                                Integer integer1 = Integer.valueOf(value2);
                                xmlResourceProcessor2.setParserState(integer1);
                            } else {
                                pushbackReader.unread(bn);
                                this.setParserState(7);
                            }
                        }
                    } else if (flag3) {
                        if (!this.hasNonWhitespaceText) {
                            if (list1 != null) {
                                list1.add(ASCII_CHAR_STRINGS[index]);
                            }
                        } else {
                            StringBuffer stringBuffer = new StringBuffer();
                            stringBuffer.append(index);

                            do {
                                value = pushbackReader.read();
                                if (value != -1) {
                                    char bo = (char) value;
                                    if (bo != ' ' && bo != '\t' && bo != '\n' && bo != '\r') {
                                        if (bo == '<') {
                                            pushbackReader.unread(bo);
                                            this.pendingWhitespace.setLength(0);
                                            this.pendingWhitespace.append(stringBuffer.toString());
                                        } else {
                                            stringBuffer.append(bo);
                                            this.characterData.append(stringBuffer);
                                        }
                                        break label490;
                                    }

                                    stringBuffer.append(bo);
                                } else {
                                    this.characterData.append(stringBuffer);
                                }
                            } while (value != -1);
                        }
                    } else {
                        this.hasNonWhitespaceText = true;
                        this.characterData.append(index);
                    }
                    break;
                case 2:
                    if (index == '?') {
                        if ((value = pushbackReader.read()) != -1) {
                            char bm = (char) value;
                            if (bm == '>') {
                                this.handleProcessingInstruction(this.processingInstruction, list1);
                                if (list1 != null) {
                                    list1.add("?>");
                                }

                                this.setParserState(1);
                            } else {
                                this.processingInstruction.append(index);
                                pushbackReader.unread(bm);
                            }
                        }
                    } else {
                        this.processingInstruction.append(index);
                    }
                    break;
                case 3:
                    char bz;
                    byte cc;
                    if (list1 != null) {
                        list1.add(index < ASCII_CHAR_STRINGS.length ? ASCII_CHAR_STRINGS[index] : index);
                        bz = index;
                        cc = 62;
                    } else {
                        bz = index;
                        cc = 62;
                    }

                    if (bz == cc) {
                        this.setParserState(1);
                    }
                    break;
                case 4:
                    char by;
                    byte cb;
                    if (list1 != null) {
                        list1.add(index < ASCII_CHAR_STRINGS.length ? ASCII_CHAR_STRINGS[index] : index);
                        by = index;
                        cb = 62;
                    } else {
                        by = index;
                        cb = 62;
                    }

                    if (by == cb) {
                        this.setParserState(1);
                    } else if (index == '[') {
                        this.setParserState(5);
                    }
                    break;
                case 5:
                    if (list1 != null) {
                        list1.add(index < ASCII_CHAR_STRINGS.length ? ASCII_CHAR_STRINGS[index] : index);
                    }

                    if (this.isQuoteChar(index)) {
                        flag2 = !flag2;
                        if (flag2) {
                            this.quoteChar = index;
                        }
                    } else if (!flag2 && index == ']') {
                        this.setParserState(4);
                    }
                    break;
                case 6:
                    char bx;
                    byte ca;
                    if (list1 != null) {
                        list1.add(index < ASCII_CHAR_STRINGS.length ? ASCII_CHAR_STRINGS[index] : index);
                        bx = index;
                        ca = 93;
                    } else {
                        bx = index;
                        ca = 93;
                    }

                    if (bx == ca && (value = pushbackReader.read()) != -1) {
                        char bk = (char) value;
                        if (bk == ']') {
                            if ((value = pushbackReader.read()) != -1) {
                                char bc = (char) value;
                                if (bc == '>') {
                                    if (list1 != null) {
                                        list1.add("]>");
                                    }

                                    this.setParserState(1);
                                } else {
                                    pushbackReader.unread(bc);
                                    pushbackReader.unread(bk);
                                }
                            } else if (list1 != null) {
                                list1.add(bk < ASCII_CHAR_STRINGS.length ? ASCII_CHAR_STRINGS[bk] : bk);
                            }
                        } else {
                            pushbackReader.unread(bk);
                        }
                    }
                    break;
                case 7:
                    char ci;
                    byte cj;
                    if (this.isQuoteChar(index)) {
                        flag2 = !flag2;
                        if (flag2) {
                            this.quoteChar = index;
                            ci = index;
                            cj = 62;
                        } else {
                            ci = index;
                            cj = 62;
                        }
                    } else {
                        ci = index;
                        cj = 62;
                    }

                    if (ci == cj) {
                        if (!flag2) {
                            switch (this.attributeState) {
                                case 1:
                                    this.tokenBuffer.append(index);
                                    this.currentElement.addRawText(this.tokenBuffer.toString());
                                    this.tokenBuffer.setLength(0);
                                    break;
                                case 2:
                                    this.currentElement.addName(this.tokenBuffer.toString());
                                    if (!this.tagNameComplete) {
                                        this.tagNameComplete = true;
                                        this.tagNameBuffer.append(this.tokenBuffer);
                                    }

                                    this.tokenBuffer.setLength(0);
                                    this.tokenBuffer.append(index);
                                    this.currentElement.addRawText(this.tokenBuffer.toString());
                                    this.tokenBuffer.setLength(0);
                            }

                            this.dispatchTag(1, list1, printWriter);
                            this.setParserState(1);
                            break;
                        }

                        ci = index;
                        cj = 47;
                    } else {
                        ci = index;
                        cj = 47;
                    }

                    if (ci == cj && !flag2) {
                        if ((value = pushbackReader.read()) != -1) {
                            char bj = (char) value;
                            if (bj == '>') {
                                switch (this.attributeState) {
                                    case 1:
                                        this.tokenBuffer.append(index);
                                        this.tokenBuffer.append(bj);
                                        this.currentElement.addRawText(this.tokenBuffer.toString());
                                        this.tokenBuffer.setLength(0);
                                        break;
                                    case 2:
                                        this.currentElement.addName(this.tokenBuffer.toString());
                                        if (!this.tagNameComplete) {
                                            this.tagNameComplete = true;
                                            this.tagNameBuffer.append(this.tokenBuffer);
                                        }

                                        this.tokenBuffer.setLength(0);
                                        this.tokenBuffer.append(index);
                                        this.tokenBuffer.append(bj);
                                        this.currentElement.addRawText(this.tokenBuffer.toString());
                                        this.tokenBuffer.setLength(0);
                                }

                                this.dispatchTag(3, list1, printWriter);
                                this.setParserState(1);
                            } else {
                                this.tokenBuffer.append(index);
                                pushbackReader.unread(bj);
                            }
                        }
                    } else {
                        switch (this.attributeState) {
                            case 1:
                                if (!flag3 && index != '=' && index != this.quoteChar) {
                                    this.currentElement.addRawText(this.tokenBuffer.toString());
                                    this.tokenBuffer.setLength(0);
                                    this.tokenBuffer.append(index);
                                    this.attributeState = 2;
                                } else {
                                    this.tokenBuffer.append(index);
                                    if (index == this.quoteChar) {
                                        this.currentElement.addRawText(this.tokenBuffer.toString());
                                        this.tokenBuffer.setLength(0);
                                        this.attributeState = 3;
                                    }
                                }
                                break;
                            case 2:
                                if (!flag3 && index != '=') {
                                    this.tokenBuffer.append(index);
                                    break;
                                }

                                this.currentElement.addName(this.tokenBuffer.toString());
                                if (!this.tagNameComplete) {
                                    this.tagNameComplete = true;
                                    this.tagNameBuffer.append(this.tokenBuffer);
                                }

                                this.tokenBuffer.setLength(0);
                                this.tokenBuffer.append(index);
                                this.attributeState = 1;
                                break;
                            case 3:
                                if (index == this.quoteChar) {
                                    this.currentElement.addAttributeValue(this.tokenBuffer.toString());
                                    this.tokenBuffer.setLength(0);
                                    this.tokenBuffer.append(index);
                                    this.attributeState = 1;
                                } else {
                                    this.tokenBuffer.append(index);
                                }
                        }

                        if (this.tokenBuffer.length() == "<!--".length() && this.tokenBuffer.toString().equals("<!--")) {
                            this.readComment(this.tokenBuffer, pushbackReader);
                            this.currentElement.addRawText(this.tokenBuffer.toString());
                            this.tokenBuffer.setLength(0);
                            this.attributeState = 1;
                        }
                    }
                    break;
                case 8:
                    if (index == '>') {
                        this.dispatchTag(2, list1, printWriter);
                        if (list1 != null) {
                            if (this.pendingWhitespace.length() > 0) {
                                list1.add(this.pendingWhitespace.toString());
                                this.pendingWhitespace.setLength(0);
                            }

                            list1.add(index < ASCII_CHAR_STRINGS.length ? ASCII_CHAR_STRINGS[index] : index);
                        }

                        this.setParserState(1);
                    } else if (flag3) {
                        if (this.tagNameStarted && !this.tagNameComplete) {
                            this.tagNameComplete = true;
                            this.pendingWhitespace.setLength(0);
                        }

                        if (list1 != null) {
                            if (this.tagNameStarted) {
                                this.pendingWhitespace.append(index);
                            } else {
                                list1.add(index < ASCII_CHAR_STRINGS.length ? ASCII_CHAR_STRINGS[index] : index);
                            }
                        }
                    } else if (index == '<') {
                        StringBuilder stringBuilder = new StringBuilder();
                        stringBuilder.append(index);
                        this.readComment(stringBuilder, pushbackReader);
                        this.pendingWhitespace.append(stringBuilder.toString());
                    } else {
                        this.tagNameStarted = true;
                        if (!this.tagNameComplete) {
                            this.tagNameBuffer.append(index);
                        }
                    }
            }

            if (!flag2 && this.quoteChar != '~') {
                this.quoteChar = '~';
            }
        }

        if (this.parserState == 1 && this.characterData.length() > 0) {
            String text2 = this.characterData.toString();
            List list2 = list1;
            this.handleCharacterData(text2, (String) null, list2, printWriter);
        }
    }

    public void handleProcessingInstruction(StringBuilder stringBuilder, List list1) {
        if (list1 != null) {
            this.contentHandler.rewriteProcessingInstruction(stringBuilder.toString().trim(), list1);
        } else {
            this.contentHandler.analyzeProcessingInstruction(stringBuilder.toString().trim());
        }
    }

    public void handleStartTag(XmlElementNode xmlElementNode, List list1,
            PrintWriter printWriter) throws ZKMException, IOException {
        if (list1 != null) {
            this.contentHandler.rewriteStartTag(xmlElementNode, list1);
            if (this.contentHandler.shouldFlushOutput()) {
                this.flushOutput(list1, printWriter);
            }
        } else {
            this.contentHandler.analyzeStartTag(xmlElementNode, this.classReferences, this.fieldReferences, this.methodReferences, this.methodNameReferences);
        }
    }

    private void handleCharacterData(String text, String text2, List list1,
            PrintWriter printWriter) throws ZKMException, IOException {
        String text3 = text2;
        if (text3 == null) {
            String text4 = text.trim();
            if (text4.length() > 1 && text4.charAt(0) == '&' && text4.charAt(text4.length() - 1) == ';') {
                text3 = "!ENTITY";
            }
        }

        if (list1 != null) {
            this.contentHandler.rewriteCharacterData(text, text3, list1);
            if (this.contentHandler.shouldFlushOutput()) {
                this.flushOutput(list1, printWriter);
            }
        } else {
            this.contentHandler.analyzeCharacterData(text, text3, this.classReferences, this.fieldReferences);
        }
    }

    private boolean isQuoteChar(int value) {
        return this.quoteChar != '~' ? value == this.quoteChar : value == 39 || value == 34;
    }

    public void handleEmptyElementTag(XmlElementNode xmlElementNode, List list1,
            PrintWriter printWriter) throws ZKMException, IOException {
        if (list1 != null) {
            this.contentHandler.rewriteEmptyElementTag(xmlElementNode, list1);
            if (this.contentHandler.shouldFlushOutput()) {
                this.flushOutput(list1, printWriter);
            }
        } else {
            this.contentHandler
                    .analyzeEmptyElementTag(xmlElementNode, this.classReferences, this.fieldReferences, this.methodReferences, this.methodNameReferences);
        }
    }

    public final void setParserState(int parserState) {
        this.parserState = parserState;
        switch (this.parserState) {
            case 1:
                this.tagNameBuffer.setLength(0);
                this.tagNameStarted = false;
                this.tagNameComplete = false;
                this.pendingWhitespace.setLength(0);
                break;
            case 2:
                this.processingInstruction.setLength(0);
                break;
            case 7:
                this.attributeState = 1;
                this.currentElement = new XmlElementNode();
                this.tokenBuffer.setLength(0);
            default:
                this.characterData.setLength(0);
        }
    }

    public void dispatchTag(int value, List list1, PrintWriter printWriter) throws ZKMException, IOException {
        this.tagNameComplete = true;
        this.currentTagName = this.tagNameBuffer.toString().trim();
        switch (value) {
            case 1:
                this.handleStartTag(this.currentElement, list1, printWriter);
                break;
            case 2:
                this.handleEndTag(this.currentTagName, list1, printWriter);
                break;
            case 3:
                this.handleEmptyElementTag(this.currentElement, list1, printWriter);
        }
    }

    public void flushOutput(List list1, PrintWriter printWriter) throws ZKMException, IOException {
        this.contentHandler.beforeFlushOutput();

        for (Object message : list1) {
            printWriter.print(message);
        }

        list1.clear();
    }

    public final void handleEndTag(String text, List list1, PrintWriter printWriter) throws ZKMException, IOException {
        if (text.length() > 0) {
            this.contentHandler.handleEndTag(text, list1);
            if (list1 != null && this.contentHandler.shouldFlushOutput()) {
                this.flushOutput(list1, printWriter);
            }
        }
    }

    private void readComment(StringBuilder stringBuilder,
            PushbackReader pushbackReader) throws XmlContentException, IOException {
        int value;
        while ((value = pushbackReader.read()) != -1) {
            char text = (char) value;
            stringBuilder.append(text);
            if (text == '-' && (value = pushbackReader.read()) != -1) {
                char bc = (char) value;
                if (bc == '-') {
                    if ((value = pushbackReader.read()) != -1) {
                        char bd = (char) value;
                        if (bd == '>') {
                            stringBuilder.append("->");
                            return;
                        }

                        pushbackReader.unread(bd);
                        pushbackReader.unread(bc);
                    } else {
                        pushbackReader.unread(bc);
                    }
                } else {
                    pushbackReader.unread(bc);
                }
            }
        }

        throw new XmlContentException("Unterminated comment in '" + this.resourceName + "'");
    }
}
