package com.zelix.klassmaster.proguard.config.parser;

import com.zelix.klassmaster.proguard.ProGuardConfigParserJJCalls;
import com.zelix.klassmaster.proguard.ProGuardConfigParserLookaheadSuccess;
import com.zelix.klassmaster.proguard.ProGuardConfigTreeState;
import com.zelix.klassmaster.proguard.config.parser.ast.*;
import com.zelix.klassmaster.util.ZKMStringUtils;

import java.io.Reader;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class ProGuardConfigParser implements ProGuardConfigTreeConstants, ProGuardConfigConstants {
    private static final String ESCAPED_QUOTE = "\"\"";
    public static int[] jj_la1_1;
    public static int[] jj_la1_0;
    public static int[] jj_la1_3;
    public static int[] jj_la1_4;
    public static int[] jj_la1_2;

    static {
        jj_la1_init_0();
        jj_la1_init_1();
        jj_la1_init_2();
        jj_la1_init_3();
        jj_la1_init_4();
    }

    public final int[] jj_la1 = new int[71];
    public final ProGuardConfigParserJJCalls[] jj_2_rtns = new ProGuardConfigParserJJCalls[6];
    public final ProGuardConfigParserLookaheadSuccess jj_ls = new ProGuardConfigParserLookaheadSuccess(null);
    public int[] jj_expentry;
    public ProGuardConfigToken jj_lastpos;
    public ProGuardConfigToken jj_scanpos;
    public int jj_la;
    public int jj_endpos;
    public int lastOptionKind;
    public ProGuardConfigTreeState jjtree = new ProGuardConfigTreeState();
    public boolean jj_rescan = false;
    public int jj_gc = 0;
    public List jj_expentries = new ArrayList();
    public int jj_kind = -1;
    public int[] jj_lasttokens = new int[100];
    public ProGuardConfigSimpleCharStream jj_input_stream;
    public ProGuardConfigTokenManager token_source;
    public ProGuardConfigToken token;
    public ProGuardConfigToken jj_nt;
    public int jj_gen;

    public ProGuardConfigParser(Reader reader1) {
        this.jj_input_stream = new ProGuardConfigSimpleCharStream(reader1);
        this.token_source = new ProGuardConfigTokenManager(this.jj_input_stream);
        this.token = new ProGuardConfigToken();
        this.token.Y = this.jj_nt = this.token_source.getNextToken();
        this.jj_gen = 0;
        int index = 0;
        int index2 = 0;

        for (byte bc = 71; index2 < bc; bc = 71) {
            this.jj_la1[index] = -1;
            index2 = ++index;
        }

        index = 0;
        index2 = 0;

        for (ProGuardConfigParserJJCalls[] proGuardConfigParserJJCalls = this.jj_2_rtns;
             index2 < proGuardConfigParserJJCalls.length;
             proGuardConfigParserJJCalls = this.jj_2_rtns
        ) {
            this.jj_2_rtns[index] = new ProGuardConfigParserJJCalls();
            index2 = ++index;
        }
    }

    public static void jj_la1_init_0() {
        jj_la1_0 = new int[]{
                1024,
                1644167168,
                1644167168,
                4096,
                0,
                4096,
                0,
                4096,
                4096,
                4096,
                4096,
                4096,
                0,
                0,
                4096,
                0,
                0,
                4096,
                0,
                0,
                0,
                4096,
                65536,
                0,
                4096,
                0,
                4096,
                0,
                4096,
                0,
                4096,
                0,
                17367040,
                0,
                0,
                65536,
                65536,
                1048576,
                2048,
                1048576,
                4096,
                4096,
                16384,
                0,
                0,
                353189888,
                4194304,
                16384,
                268500992,
                84672512,
                84672512,
                84672512,
                218890240,
                84672512,
                16384,
                16384,
                4096,
                218890240,
                84672512,
                84672512,
                84672512,
                4096,
                65536,
                17301504,
                17301504,
                65536,
                -1879048192,
                65536,
                0,
                65536,
                268435456
        };
    }

    public static void jj_la1_init_4() {
        jj_la1_4 = new int[]{
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0
        };
    }

    public static void jj_la1_init_3() {
        jj_la1_3 = new int[]{
                0,
                33554175,
                33554175,
                0,
                67108864,
                0,
                256,
                0,
                0,
                0,
                0,
                0,
                67108864,
                67108864,
                0,
                67108864,
                67108864,
                0,
                67108864,
                67108864,
                67108864,
                0,
                1610612736,
                67108864,
                0,
                67108864,
                0,
                67108864,
                0,
                67108864,
                0,
                67108864,
                1610612736,
                67108864,
                67108864,
                0,
                1610612736,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                -536870912,
                0,
                0,
                0,
                -536870912,
                -536870912,
                -536870912,
                -536870912,
                -536870912,
                0,
                0,
                0,
                -536870912,
                -536870912,
                -536870912,
                -536870912,
                0,
                0,
                1610612736,
                1610612736,
                0,
                0,
                0,
                0,
                0,
                0
        };
    }

    public static void jj_la1_init_2() {
        jj_la1_2 = new int[]{
                0,
                -2361361,
                -2361361,
                0,
                0,
                0,
                2361344,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                16,
                0,
                0,
                16,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                16
        };
    }

    public static void jj_la1_init_1() {
        jj_la1_1 = new int[]{
                0,
                663282432,
                663282432,
                0,
                0,
                0,
                Integer.MIN_VALUE,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                1073741824,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                128,
                268435456,
                5708927,
                0,
                0,
                5573743,
                4096,
                0,
                0,
                0,
                131088,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                1073741824,
                16,
                0,
                136314880,
                0,
                4456451,
                0,
                5573743
        };
    }

    public final void FieldSpecification() throws ProGuardConfigParseException {
        ASTFieldSpecification production1 = new ASTFieldSpecification();
        boolean flag = true;
        this.jjtree.openNodeScope(production1);
        try {
            if (this.jj_2_6()) {
                switch (this.jj_nt.s) {
                    case 18:
                    case 19:
                    case 24:
                    case 26:
                    case 125:
                    case 126:
                    case 127: {
                        this.InvalidFieldTypeClause();
                        break;
                    }
                    default: {
                        this.jj_la1[50] = this.jj_gen;
                    }
                }
                this.FieldsClause();
            } else {
                switch (this.jj_nt.s) {
                    case 18:
                    case 19:
                    case 24:
                    case 26:
                    case 125:
                    case 126:
                    case 127: {
                        this.FieldTypeClause();
                        this.WildcardClause();
                        break;
                    }
                    default: {
                        this.jj_la1[51] = this.jj_gen;
                        this.jj_consume_token(-1);
                        throw new ProGuardConfigParseException();
                    }
                }
            }
            this.jjtree.closeNodeScope(production1);
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (throwable instanceof ProGuardConfigParseException) {
                    throw (ProGuardConfigParseException) throwable;
                }
                throw (Error) throwable;
            } catch (Throwable throwable2) {
                if (flag) {
                    this.jjtree.closeNodeScope(production1);
                }
                throw throwable2;
            }
        }
    }

    public final void ArgumentTypeClause() throws ProGuardConfigParseException {
        ASTArgumentTypeClause percentClause = new ASTArgumentTypeClause();
        boolean flag = true;
        this.jjtree.openNodeScope(percentClause);

        try {
            switch (this.jj_nt.s) {
                case 18:
                    ProGuardConfigToken proGuardConfigToken7 = this.jj_consume_token(PERCENT);
                    this.jjtree.closeNodeScope(percentClause);
                    flag = false;
                    percentClause.setValue(proGuardConfigToken7.M);
                    break;
                case 19:
                    ProGuardConfigToken proGuardConfigToken6 = this.jj_consume_token(STAR);
                    this.jjtree.closeNodeScope(percentClause);
                    flag = false;
                    percentClause.setValue(proGuardConfigToken6.M);
                    break;
                case 24:
                    ProGuardConfigToken proGuardConfigToken5 = this.jj_consume_token(DOUBLE_STAR);
                    this.jjtree.closeNodeScope(percentClause);
                    flag = false;
                    percentClause.setValue(proGuardConfigToken5.M);
                    break;
                case 26:
                    ProGuardConfigToken proGuardConfigToken4 = this.jj_consume_token(TRIPLE_STAR);
                    this.jjtree.closeNodeScope(percentClause);
                    flag = false;
                    percentClause.setValue(proGuardConfigToken4.M);
                    break;
                case 27:
                    ProGuardConfigToken proGuardConfigToken3 = this.jj_consume_token(ELLIPSIS);
                    this.jjtree.closeNodeScope(percentClause);
                    flag = false;
                    percentClause.setValue(proGuardConfigToken3.M);
                    break;
                case 125:
                    ProGuardConfigToken proGuardConfigToken2 = this.jj_consume_token(NAME);
                    this.jjtree.closeNodeScope(percentClause);
                    flag = false;
                    percentClause.setValue(proGuardConfigToken2.M);
                    break;
                case 126:
                    ProGuardConfigToken proGuardConfigToken1 = this.jj_consume_token(WILDCARD_NAME);
                    this.jjtree.closeNodeScope(percentClause);
                    flag = false;
                    percentClause.setValue(proGuardConfigToken1.M);
                    break;
                case 127:
                    ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(WILDCARD_TYPE);
                    this.jjtree.closeNodeScope(percentClause);
                    flag = false;
                    percentClause.setValue(proGuardConfigToken.M);
                    break;
                default:
                    this.jj_la1[57] = this.jj_gen;
                    this.jj_consume_token(-1);
                    throw new ProGuardConfigParseException();
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(percentClause);
            }
        }
    }

    public boolean jj_3R_1() {
        return this.jj_3R_8();
    }

    public boolean jj_3R_2() {
        return this.jj_scan_token(DOUBLE_STAR);
    }

    public final void WildcardClause() throws ProGuardConfigParseException {
        ASTWildcardClause starClause = new ASTWildcardClause();
        boolean flag = true;
        this.jjtree.openNodeScope(starClause);

        try {
            switch (this.jj_nt.s) {
                case 19:
                    ProGuardConfigToken proGuardConfigToken4 = this.jj_consume_token(STAR);
                    this.jjtree.closeNodeScope(starClause);
                    flag = false;
                    starClause.setValue(proGuardConfigToken4.M);
                    break;
                case 24:
                    ProGuardConfigToken proGuardConfigToken3 = this.jj_consume_token(DOUBLE_STAR);
                    this.jjtree.closeNodeScope(starClause);
                    flag = false;
                    starClause.setValue(proGuardConfigToken3.M);
                    break;
                case 36:
                    ProGuardConfigToken proGuardConfigToken2 = this.jj_consume_token(INIT);
                    this.jjtree.closeNodeScope(starClause);
                    flag = false;
                    starClause.setValue(proGuardConfigToken2.M);
                    break;
                case 125:
                    ProGuardConfigToken proGuardConfigToken1 = this.jj_consume_token(NAME);
                    this.jjtree.closeNodeScope(starClause);
                    flag = false;
                    starClause.setValue(proGuardConfigToken1.M);
                    break;
                case 126:
                    ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(WILDCARD_NAME);
                    this.jjtree.closeNodeScope(starClause);
                    flag = false;
                    starClause.setValue(proGuardConfigToken.M);
                    break;
                default:
                    this.jj_la1[64] = this.jj_gen;
                    this.jj_consume_token(-1);
                    throw new ProGuardConfigParseException();
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(starClause);
            }
        }
    }

    public boolean jj_3R_3() {
        return this.jj_3R_32();
    }

    public ProGuardConfigToken jj_consume_token(int jj_kind) throws ProGuardConfigParseException {
        ProGuardConfigToken proGuardConfigToken = this.token;
        if ((this.token = this.jj_nt).Y != null) {
            this.jj_nt = this.jj_nt.Y;
        } else {
            this.jj_nt = this.jj_nt.Y = this.token_source.getNextToken();
        }

        if (this.token.s != jj_kind) {
            this.jj_nt = this.token;
            this.token = proGuardConfigToken;
            this.jj_kind = jj_kind;
            throw this.generateParseException();
        }

        this.jj_gen++;
        if (++this.jj_gc > 100) {
            this.jj_gc = 0;

            for (int i = 0; i < this.jj_2_rtns.length; i++) {
                ProGuardConfigParserJJCalls proGuardConfigParserJJCalls = this.jj_2_rtns[i];

                while (proGuardConfigParserJJCalls != null) {
                    ProGuardConfigParserJJCalls proGuardConfigParserJJCalls1;
                    if (proGuardConfigParserJJCalls.gen < this.jj_gen) {
                        proGuardConfigParserJJCalls.first = null;
                        proGuardConfigParserJJCalls1 = proGuardConfigParserJJCalls.next;
                    } else {
                        proGuardConfigParserJJCalls1 = proGuardConfigParserJJCalls.next;
                    }

                    proGuardConfigParserJJCalls = proGuardConfigParserJJCalls1;
                }
            }
        }

        return this.token;
    }

    public boolean jj_2_1() {
        this.jj_la = Integer.MAX_VALUE;
        this.jj_lastpos = this.jj_scanpos = this.token;

        try {
            return !this.jj_3R_25();
        } catch (ProGuardConfigParserLookaheadSuccess proGuardConfigParserLookaheadSuccess) {} finally {
            this.jj_save(0);
        }

        return true;
    }

    public final void DontNoteOption() throws ProGuardConfigParseException {
        ASTDontNoteOption dontNoteOption = new ASTDontNoteOption();
        boolean flag = true;
        this.jjtree.openNodeScope(dontNoteOption);

        try {
            ProGuardConfigToken proGuardConfigToken;
            ProGuardConfigTreeState proGuardConfigTreeState;
            proGuardConfigToken = this.jj_consume_token(OPT_DONTNOTE);
            this.lastOptionKind = 57;
            label83:
            switch (this.jj_nt.s) {
                case 122:
                    this.Quote122Clause();
                    ProGuardConfigToken proGuardConfigToken1 = this.jj_nt;

                    while (true) {
                        switch (proGuardConfigToken1.s) {
                            case 12:
                                this.jj_consume_token(COMMA);
                                this.Quote122Clause();
                                proGuardConfigToken1 = this.jj_nt;
                                break;
                            default:
                                this.jj_la1[30] = this.jj_gen;
                                proGuardConfigTreeState = this.jjtree;
                                break label83;
                        }
                    }
                default:
                    this.jj_la1[31] = this.jj_gen;
                    proGuardConfigTreeState = this.jjtree;
            }

            proGuardConfigTreeState.closeNodeScope(dontNoteOption);
            flag = false;
            dontNoteOption.setLineNumber(proGuardConfigToken.c);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ProGuardConfigParseException) {
                throw (ProGuardConfigParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(dontNoteOption);
            }
        }
    }

    public boolean jj_scan_token(int value) {
        if (this.jj_scanpos == this.jj_lastpos) {
            this.jj_la--;
            if (this.jj_scanpos.Y == null) {
                this.jj_lastpos = this.jj_scanpos = this.jj_scanpos.Y = this.token_source.getNextToken();
            } else {
                this.jj_lastpos = this.jj_scanpos = this.jj_scanpos.Y;
            }
        } else {
            this.jj_scanpos = this.jj_scanpos.Y;
        }

        if (this.jj_rescan) {
            int index = 0;

            ProGuardConfigToken proGuardConfigToken;
            for (proGuardConfigToken = this.token;
                 proGuardConfigToken != null && proGuardConfigToken != this.jj_scanpos;
                 proGuardConfigToken = proGuardConfigToken.Y
            ) {
                index++;
            }

            if (proGuardConfigToken != null) {
                this.jj_add_error_token(value, index);
            }
        }

        if (this.jj_scanpos.s != value) {
            return true;
        } else if (this.jj_la == 0 && this.jj_scanpos == this.jj_lastpos) {
            throw this.jj_ls;
        } else {
            return false;
        }
    }

    public boolean jj_3R_4() {
        return this.jj_scan_token(NAME);
    }

    public final void DontSkipNonPublicLibraryClassMembersOption() throws ProGuardConfigParseException {
        ASTDontSkipNonPublicLibraryClassMembersOption dontSkipNonPublicLibraryClassMembersOption = new ASTDontSkipNonPublicLibraryClassMembersOption();
        boolean flag = true;
        this.jjtree.openNodeScope(dontSkipNonPublicLibraryClassMembersOption);

        try {
            ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(OPT_DONTSKIPNONPUBLICLIBRARYCLASSMEMBERS);
            this.lastOptionKind = 120;
            this.jjtree.closeNodeScope(dontSkipNonPublicLibraryClassMembersOption);
            flag = false;
            dontSkipNonPublicLibraryClassMembersOption.setLineNumber(proGuardConfigToken.c);
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(dontSkipNonPublicLibraryClassMembersOption);
            }
        }
    }

    public final void KeepClassMembersOption() throws ProGuardConfigParseException {
        ASTKeepClassMembersOption keepClassMembersOption = new ASTKeepClassMembersOption();
        boolean flag = true;
        this.jjtree.openNodeScope(keepClassMembersOption);

        try {
            ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(OPT_KEEPCLASSMEMBERS);
            this.lastOptionKind = 86;
            ProGuardConfigToken proGuardConfigToken1 = this.jj_nt;

            while (true) {
                switch (proGuardConfigToken1.s) {
                    case 12:
                        this.jj_consume_token(COMMA);
                        this.AllowShrinkingClause();
                        proGuardConfigToken1 = this.jj_nt;
                        break;
                    default:
                        this.jj_la1[7] = this.jj_gen;
                        this.LbraceClause();
                        this.jjtree.closeNodeScope(keepClassMembersOption);
                        flag = false;
                        keepClassMembersOption.setLineNumber(proGuardConfigToken.c);
                        return;
                }
            }
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ProGuardConfigParseException) {
                throw (ProGuardConfigParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(keepClassMembersOption);
            }
        }
    }

    public final void AtClause() throws ProGuardConfigParseException {
        ASTAtClause atClause = new ASTAtClause();
        boolean flag = true;
        this.jjtree.openNodeScope(atClause);
        try {
            this.jj_consume_token(14);
            this.ClassNamePattern();
            this.jjtree.closeNodeScope(atClause);
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (throwable instanceof ProGuardConfigParseException) {
                    throw (ProGuardConfigParseException) throwable;
                }
                throw (Error) throwable;
            } catch (Throwable throwable2) {
                if (flag) {
                    this.jjtree.closeNodeScope(atClause);
                }
                throw throwable2;
            }
        }
    }

    public final void DontCompressOption() throws ProGuardConfigParseException {
        ASTDontCompressOption dontCompressOption = new ASTDontCompressOption();
        boolean flag = true;
        this.jjtree.openNodeScope(dontCompressOption);

        try {
            ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(OPT_DONTCOMPRESS);
            this.lastOptionKind = 74;
            this.jjtree.closeNodeScope(dontCompressOption);
            flag = false;
            dontCompressOption.setLineNumber(proGuardConfigToken.c);
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(dontCompressOption);
            }
        }
    }

    public final void LibraryJarsOption() throws ProGuardConfigParseException {
        ASTLibraryJarsOption libraryJarsOption = new ASTLibraryJarsOption();
        boolean flag = true;
        this.jjtree.openNodeScope(libraryJarsOption);

        try {
            ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(OPT_LIBRARYJARS);
            this.lastOptionKind = 67;
            this.TildeClause();
            this.jjtree.closeNodeScope(libraryJarsOption);
            flag = false;
            libraryJarsOption.setLineNumber(proGuardConfigToken.c);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ProGuardConfigParseException) {
                throw (ProGuardConfigParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(libraryJarsOption);
            }
        }
    }

    public final void AndroidOption() throws ProGuardConfigParseException {
        ASTAndroidOption androidOption = new ASTAndroidOption();
        boolean flag = true;
        this.jjtree.openNodeScope(androidOption);

        try {
            ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(OPT_ANDROID);
            this.lastOptionKind = 51;
            this.jjtree.closeNodeScope(androidOption);
            flag = false;
            androidOption.setLineNumber(proGuardConfigToken.c);
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(androidOption);
            }
        }
    }

    public boolean jj_3R_5() {
        ProGuardConfigToken proGuardConfigToken = this.jj_scanpos;
        if (this.jj_3R_1()) {
            this.jj_scanpos = proGuardConfigToken;
            if (this.jj_3_2()) {
                this.jj_scanpos = proGuardConfigToken;
                if (this.jj_3_3()) {
                    return true;
                }
            }
        }

        return false;
    }

    public boolean jj_3_1() {
        return this.jj_scan_token(COMMA) ? true : this.jj_3R_29();
    }

    public final void Quote122Clause() throws ProGuardConfigParseException {
        ASTQuote122Clause quote122Clause = new ASTQuote122Clause();
        boolean flag = true;
        this.jjtree.openNodeScope(quote122Clause);

        try {
            ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(QUOTE_122);
            this.jjtree.closeNodeScope(quote122Clause);
            flag = false;
            String value = proGuardConfigToken.M;
            value = value.substring(1, value.length() - 1);
            value = ZKMStringUtils.replaceAll(value, ESCAPED_QUOTE, "\"");
            quote122Clause.setValue(value);
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(quote122Clause);
            }
        }
    }

    public final void BangClause() throws ProGuardConfigParseException {
        ASTBangClause bangClause = new ASTBangClause();
        this.jjtree.openNodeScope(bangClause);

        try {
            this.jj_consume_token(BANG);
        } finally {
            this.jjtree.closeNodeScope(bangClause);
        }
    }

    public boolean jj_2_2() {
        this.jj_la = Integer.MAX_VALUE;
        this.jj_lastpos = this.jj_scanpos = this.token;

        try {
            return !this.jj_3R_9();
        } catch (ProGuardConfigParserLookaheadSuccess proGuardConfigParserLookaheadSuccess) {} finally {
            this.jj_save(5);
        }

        return true;
    }

    public final void IncludeOption() throws ProGuardConfigParseException {
        ASTIncludeOption includeOption = new ASTIncludeOption();
        boolean flag = true;
        this.jjtree.openNodeScope(includeOption);

        try {
            ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(OPT_INCLUDE);
            this.lastOptionKind = 46;
            this.Quote122Clause();
            this.jjtree.closeNodeScope(includeOption);
            flag = false;
            includeOption.setLineNumber(proGuardConfigToken.c);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ProGuardConfigParseException) {
                throw (ProGuardConfigParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(includeOption);
            }
        }
    }

    public final void PackageObfuscationDictionaryOption() throws ProGuardConfigParseException {
        ASTPackageObfuscationDictionaryOption packageObfuscationDictionaryOption = new ASTPackageObfuscationDictionaryOption();
        boolean flag = true;
        this.jjtree.openNodeScope(packageObfuscationDictionaryOption);

        try {
            ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(OPT_PACKAGEOBFUSCATIONDICTIONARY);
            this.lastOptionKind = 118;
            this.Quote122Clause();
            this.jjtree.closeNodeScope(packageObfuscationDictionaryOption);
            flag = false;
            packageObfuscationDictionaryOption.setLineNumber(proGuardConfigToken.c);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ProGuardConfigParseException) {
                throw (ProGuardConfigParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(packageObfuscationDictionaryOption);
            }
        }
    }

    public final void DontPreverifyOption() throws ProGuardConfigParseException {
        ASTDontPreverifyOption dontPreverifyOption = new ASTDontPreverifyOption();
        boolean flag = true;
        this.jjtree.openNodeScope(dontPreverifyOption);

        try {
            ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(OPT_DONTPREVERIFY);
            this.lastOptionKind = 77;
            this.jjtree.closeNodeScope(dontPreverifyOption);
            flag = false;
            dontPreverifyOption.setLineNumber(proGuardConfigToken.c);
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(dontPreverifyOption);
            }
        }
    }

    public final void IntegerClause() throws ProGuardConfigParseException {
        ASTIntegerClause integerClause = new ASTIntegerClause();
        boolean flag = true;
        this.jjtree.openNodeScope(integerClause);

        try {
            ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(INTEGER);
            this.jjtree.closeNodeScope(integerClause);
            flag = false;
            integerClause.setValue(proGuardConfigToken.M);
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(integerClause);
            }
        }
    }

    public final void TildeClause() throws ProGuardConfigParseException {
        ASTTildeClause tildeClause = new ASTTildeClause();
        boolean flag = true;
        this.jjtree.openNodeScope(tildeClause);
        try {
            this.Quote122Clause();
            switch (this.jj_nt.s) {
                case 20: {
                    this.FilterSpecification();
                    break;
                }
                default: {
                    this.jj_la1[37] = this.jj_gen;
                }
            }
            block13:
            while (true) {
                switch (this.jj_nt.s) {
                    case 11: {
                        break;
                    }
                    default: {
                        this.jj_la1[38] = this.jj_gen;
                        break block13;
                    }
                }
                this.jj_consume_token(11);
                this.Quote122Clause();
                switch (this.jj_nt.s) {
                    case 20: {
                        this.FilterSpecification();
                        continue;
                    }
                }
                this.jj_la1[39] = this.jj_gen;
            }
            this.jjtree.closeNodeScope(tildeClause);
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (throwable instanceof ProGuardConfigParseException) {
                    throw (ProGuardConfigParseException) throwable;
                }
                throw (Error) throwable;
            } catch (Throwable throwable2) {
                if (flag) {
                    this.jjtree.closeNodeScope(tildeClause);
                }
                throw throwable2;
            }
        }
    }

    public final void KeepNamesOption() throws ProGuardConfigParseException {
        ASTKeepNamesOption keepNamesOption = new ASTKeepNamesOption();
        boolean flag = true;
        this.jjtree.openNodeScope(keepNamesOption);

        try {
            ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(OPT_KEEPNAMES);
            this.lastOptionKind = 61;
            ProGuardConfigToken proGuardConfigToken1 = this.jj_nt;

            while (true) {
                switch (proGuardConfigToken1.s) {
                    case 12:
                        this.jj_consume_token(COMMA);
                        this.AllowShrinkingClause();
                        proGuardConfigToken1 = this.jj_nt;
                        break;
                    default:
                        this.jj_la1[9] = this.jj_gen;
                        this.LbraceClause();
                        this.jjtree.closeNodeScope(keepNamesOption);
                        flag = false;
                        keepNamesOption.setLineNumber(proGuardConfigToken.c);
                        return;
                }
            }
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ProGuardConfigParseException) {
                throw (ProGuardConfigParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(keepNamesOption);
            }
        }
    }

    public boolean jj_2_3() {
        this.jj_la = Integer.MAX_VALUE;
        this.jj_lastpos = this.jj_scanpos = this.token;

        try {
            return !this.jj_3R_33();
        } catch (ProGuardConfigParserLookaheadSuccess proGuardConfigParserLookaheadSuccess) {} finally {
            this.jj_save(3);
        }

        return true;
    }

    public final void FieldTypeClause() throws ProGuardConfigParseException {
        ASTFieldTypeClause percentClause2 = new ASTFieldTypeClause();
        boolean flag = true;
        this.jjtree.openNodeScope(percentClause2);

        try {
            switch (this.jj_nt.s) {
                case 18:
                    ProGuardConfigToken proGuardConfigToken6 = this.jj_consume_token(PERCENT);
                    this.jjtree.closeNodeScope(percentClause2);
                    flag = false;
                    percentClause2.setValue(proGuardConfigToken6.M);
                    break;
                case 19:
                    ProGuardConfigToken proGuardConfigToken5 = this.jj_consume_token(STAR);
                    this.jjtree.closeNodeScope(percentClause2);
                    flag = false;
                    percentClause2.setValue(proGuardConfigToken5.M);
                    break;
                case 24:
                    ProGuardConfigToken proGuardConfigToken4 = this.jj_consume_token(DOUBLE_STAR);
                    this.jjtree.closeNodeScope(percentClause2);
                    flag = false;
                    percentClause2.setValue(proGuardConfigToken4.M);
                    break;
                case 26:
                    ProGuardConfigToken proGuardConfigToken3 = this.jj_consume_token(TRIPLE_STAR);
                    this.jjtree.closeNodeScope(percentClause2);
                    flag = false;
                    percentClause2.setValue(proGuardConfigToken3.M);
                    break;
                case 125:
                    ProGuardConfigToken proGuardConfigToken2 = this.jj_consume_token(NAME);
                    this.jjtree.closeNodeScope(percentClause2);
                    flag = false;
                    percentClause2.setValue(proGuardConfigToken2.M);
                    break;
                case 126:
                    ProGuardConfigToken proGuardConfigToken1 = this.jj_consume_token(WILDCARD_NAME);
                    this.jjtree.closeNodeScope(percentClause2);
                    flag = false;
                    percentClause2.setValue(proGuardConfigToken1.M);
                    break;
                case 127:
                    ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(WILDCARD_TYPE);
                    this.jjtree.closeNodeScope(percentClause2);
                    flag = false;
                    percentClause2.setValue(proGuardConfigToken.M);
                    break;
                default:
                    this.jj_la1[58] = this.jj_gen;
                    this.jj_consume_token(-1);
                    throw new ProGuardConfigParseException();
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(percentClause2);
            }
        }
    }

    public boolean jj_3R_6() {
        return this.jj_scan_token(PERCENT);
    }

    public final void ZipAlignOption() throws ProGuardConfigParseException {
        ASTZipAlignOption zipAlignOption = new ASTZipAlignOption();
        boolean flag = true;
        this.jjtree.openNodeScope(zipAlignOption);

        try {
            ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(OPT_ZIPALIGN);
            this.lastOptionKind = 56;
            this.IntegerClause();
            this.jjtree.closeNodeScope(zipAlignOption);
            flag = false;
            zipAlignOption.setLineNumber(proGuardConfigToken.c);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ProGuardConfigParseException) {
                throw (ProGuardConfigParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(zipAlignOption);
            }
        }
    }

    public final void ClassNamePatternList() throws ProGuardConfigParseException {
        ASTClassNamePatternList production2 = new ASTClassNamePatternList();
        boolean flag = true;
        this.jjtree.openNodeScope(production2);
        try {
            this.ClassNamePattern();
            ProGuardConfigToken proGuardConfigToken = this.jj_nt;
            block7:
            while (true) {
                switch (proGuardConfigToken.s) {
                    case 12: {
                        break;
                    }
                    default: {
                        this.jj_la1[61] = this.jj_gen;
                        break block7;
                    }
                }
                this.jj_consume_token(12);
                this.ClassNamePattern();
                proGuardConfigToken = this.jj_nt;
            }
            this.jjtree.closeNodeScope(production2);
            return;
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (!(throwable instanceof ProGuardConfigParseException)) throw (Error) throwable;
                throw (ProGuardConfigParseException) throwable;
            } catch (Throwable throwable2) {
                if (!flag) throw throwable2;
                this.jjtree.closeNodeScope(production2);
                throw throwable2;
            }
        }
    }

    public final void DontShrinkOption() throws ProGuardConfigParseException {
        ASTDontShrinkOption dontShrinkOption = new ASTDontShrinkOption();
        boolean flag = true;
        this.jjtree.openNodeScope(dontShrinkOption);

        try {
            ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(OPT_DONTSHRINK);
            this.lastOptionKind = 65;
            this.jjtree.closeNodeScope(dontShrinkOption);
            flag = false;
            dontShrinkOption.setLineNumber(proGuardConfigToken.c);
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(dontShrinkOption);
            }
        }
    }

    public boolean jj_3R_7() {
        return this.jj_scan_token(FIELDS);
    }

    public boolean jj_3R_8() {
        return this.jj_scan_token(METHODS);
    }

    public final void AssumeNoExternalSideEffectsOption() throws ProGuardConfigParseException {
        ASTAssumeNoExternalSideEffectsOption assumeNoExternalSideEffectsOption = new ASTAssumeNoExternalSideEffectsOption();
        boolean flag = true;
        this.jjtree.openNodeScope(assumeNoExternalSideEffectsOption);

        try {
            ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(OPT_ASSUMENOEXTERNALSIDEEFFECTS);
            this.lastOptionKind = 114;
            this.LbraceClause();
            this.jjtree.closeNodeScope(assumeNoExternalSideEffectsOption);
            flag = false;
            assumeNoExternalSideEffectsOption.setLineNumber(proGuardConfigToken.c);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ProGuardConfigParseException) {
                throw (ProGuardConfigParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(assumeNoExternalSideEffectsOption);
            }
        }
    }

    public final void DontOptimizeOption() throws ProGuardConfigParseException {
        ASTDontOptimizeOption dontOptimizeOption = new ASTDontOptimizeOption();
        boolean flag = true;
        this.jjtree.openNodeScope(dontOptimizeOption);

        try {
            ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(OPT_DONTOPTIMIZE);
            this.lastOptionKind = 73;
            this.jjtree.closeNodeScope(dontOptimizeOption);
            flag = false;
            dontOptimizeOption.setLineNumber(proGuardConfigToken.c);
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(dontOptimizeOption);
            }
        }
    }

    public boolean jj_2_4() {
        this.jj_la = Integer.MAX_VALUE;
        this.jj_lastpos = this.jj_scanpos = this.token;

        try {
            return !this.jj_3R_15();
        } catch (ProGuardConfigParserLookaheadSuccess proGuardConfigParserLookaheadSuccess) {} finally {
            this.jj_save(1);
        }

        return true;
    }

    public boolean jj_3R_9() {
        return this.jj_3R_13() ? true : this.jj_3R_10();
    }

    public final void AdaptResourceFileContentsOption() throws ProGuardConfigParseException {
        ASTAdaptResourceFileContentsOption adaptResourceFileContentsOption = new ASTAdaptResourceFileContentsOption();
        boolean flag = true;
        this.jjtree.openNodeScope(adaptResourceFileContentsOption);

        try {
            ProGuardConfigToken proGuardConfigToken;
            proGuardConfigToken = this.jj_consume_token(OPT_ADAPTRESOURCEFILECONTENTS);
            this.lastOptionKind = 108;
            label81:
            switch (this.jj_nt.s) {
                case 122:
                    this.Quote122Clause();
                    ProGuardConfigToken proGuardConfigToken1 = this.jj_nt;

                    while (true) {
                        switch (proGuardConfigToken1.s) {
                            case 12:
                                this.jj_consume_token(COMMA);
                                this.Quote122Clause();
                                proGuardConfigToken1 = this.jj_nt;
                                break;
                            default:
                                this.jj_la1[28] = this.jj_gen;
                                break label81;
                        }
                    }
                default:
                    this.jj_la1[29] = this.jj_gen;
            }

            this.jjtree.closeNodeScope(adaptResourceFileContentsOption);
            flag = false;
            adaptResourceFileContentsOption.setLineNumber(proGuardConfigToken.c);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ProGuardConfigParseException) {
                throw (ProGuardConfigParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(adaptResourceFileContentsOption);
            }
        }
    }

    public final void RepackageClassesOption() throws ProGuardConfigParseException {
        ASTRepackageClassesOption repackageClassesOption = new ASTRepackageClassesOption();
        boolean flag = true;
        this.jjtree.openNodeScope(repackageClassesOption);

        try {
            ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(OPT_REPACKAGECLASSES);
            this.lastOptionKind = 88;
            switch (this.jj_nt.s) {
                case 122:
                    this.Quote122Clause();
                    break;
                default:
                    this.jj_la1[20] = this.jj_gen;
            }

            this.jjtree.closeNodeScope(repackageClassesOption);
            flag = false;
            repackageClassesOption.setLineNumber(proGuardConfigToken.c);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ProGuardConfigParseException) {
                throw (ProGuardConfigParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(repackageClassesOption);
            }
        }
    }

    public boolean jj_3R_10() {
        ProGuardConfigToken proGuardConfigToken = this.jj_scanpos;
        if (this.jj_3R_30()) {
            this.jj_scanpos = proGuardConfigToken;
            if (this.jj_3R_2()) {
                this.jj_scanpos = proGuardConfigToken;
                if (this.jj_3R_12()) {
                    this.jj_scanpos = proGuardConfigToken;
                    if (this.jj_3R_4()) {
                        this.jj_scanpos = proGuardConfigToken;
                        if (this.jj_3R_27()) {
                            return true;
                        }
                    }
                }
            }
        }

        return false;
    }

    public boolean jj_3R_11() {
        return this.jj_scan_token(DOUBLE_STAR);
    }

    public boolean jj_3R_12() {
        return this.jj_scan_token(INIT);
    }

    public boolean jj_3_2() {
        if (this.jj_3R_13()) {
            return true;
        } else {
            return this.jj_3R_10() ? true : this.jj_scan_token(LPAREN);
        }
    }

    public final void DontProcessKotlinMetadataOption() throws ProGuardConfigParseException {
        ASTDontProcessKotlinMetadataOption dontProcessKotlinMetadataOption = new ASTDontProcessKotlinMetadataOption();
        boolean flag = true;
        this.jjtree.openNodeScope(dontProcessKotlinMetadataOption);

        try {
            ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(OPT_DONTPROCESSKOTLINMETADATA);
            this.lastOptionKind = 105;
            this.jjtree.closeNodeScope(dontProcessKotlinMetadataOption);
            flag = false;
            dontProcessKotlinMetadataOption.setLineNumber(proGuardConfigToken.c);
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(dontProcessKotlinMetadataOption);
            }
        }
    }

    public final void KeepOption() throws ProGuardConfigParseException {
        ASTKeepOption keepOption = new ASTKeepOption();
        boolean flag = true;
        this.jjtree.openNodeScope(keepOption);

        try {
            ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(OPT_KEEP);
            this.lastOptionKind = 30;
            ProGuardConfigToken proGuardConfigToken1 = this.jj_nt;

            while (true) {
                switch (proGuardConfigToken1.s) {
                    case 12:
                        this.jj_consume_token(COMMA);
                        this.AllowShrinkingClause();
                        proGuardConfigToken1 = this.jj_nt;
                        break;
                    default:
                        this.jj_la1[5] = this.jj_gen;
                        this.LbraceClause();
                        this.jjtree.closeNodeScope(keepOption);
                        flag = false;
                        keepOption.setLineNumber(proGuardConfigToken.c);
                        return;
                }
            }
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ProGuardConfigParseException) {
                throw (ProGuardConfigParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(keepOption);
            }
        }
    }

    public final void OutJarsOption() throws ProGuardConfigParseException {
        ASTOutJarsOption outJarsOption = new ASTOutJarsOption();
        boolean flag = true;
        this.jjtree.openNodeScope(outJarsOption);

        try {
            ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(OPT_OUTJARS);
            this.lastOptionKind = 47;
            this.TildeClause();
            this.jjtree.closeNodeScope(outJarsOption);
            flag = false;
            outJarsOption.setLineNumber(proGuardConfigToken.c);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ProGuardConfigParseException) {
                throw (ProGuardConfigParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(outJarsOption);
            }
        }
    }

    public boolean jj_3R_13() {
        ProGuardConfigToken proGuardConfigToken = this.jj_scanpos;
        if (this.jj_3R_17()) {
            this.jj_scanpos = proGuardConfigToken;
            if (this.jj_3R_23()) {
                this.jj_scanpos = proGuardConfigToken;
                if (this.jj_3R_24()) {
                    this.jj_scanpos = proGuardConfigToken;
                    if (this.jj_3R_28()) {
                        this.jj_scanpos = proGuardConfigToken;
                        if (this.jj_3R_14()) {
                            this.jj_scanpos = proGuardConfigToken;
                            if (this.jj_3R_31()) {
                                this.jj_scanpos = proGuardConfigToken;
                                if (this.jj_3R_22()) {
                                    return true;
                                }
                            }
                        }
                    }
                }
            }
        }

        return false;
    }

    public final void PrintUsageOption() throws ProGuardConfigParseException {
        ASTPrintUsageOption printUsageOption = new ASTPrintUsageOption();
        boolean flag = true;
        this.jjtree.openNodeScope(printUsageOption);

        try {
            ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(OPT_PRINTUSAGE);
            this.lastOptionKind = 66;
            switch (this.jj_nt.s) {
                case 122:
                    this.Quote122Clause();
                    break;
                default:
                    this.jj_la1[13] = this.jj_gen;
            }

            this.jjtree.closeNodeScope(printUsageOption);
            flag = false;
            printUsageOption.setLineNumber(proGuardConfigToken.c);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ProGuardConfigParseException) {
                throw (ProGuardConfigParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(printUsageOption);
            }
        }
    }

    public final ProGuardConfigSimpleNode BomClause() throws ProGuardConfigParseException {
        ASTBomClause bomClause = new ASTBomClause();
        boolean flag = true;
        this.jjtree.openNodeScope(bomClause);

        try {
            switch (this.jj_nt.s) {
                case 10:
                    this.jj_consume_token(BOM);
                    break;
                default:
                    this.jj_la1[0] = this.jj_gen;
            }

            while (true) {
                switch (this.jj_nt.s) {
                    case 25:
                    case 29:
                    case 30:
                    case 40:
                    case 41:
                    case 45:
                    case 46:
                    case 47:
                    case 51:
                    case 55:
                    case 56:
                    case 57:
                    case 58:
                    case 61:
                    case 64:
                    case 65:
                    case 66:
                    case 67:
                    case 69:
                    case 70:
                    case 71:
                    case 72:
                    case 73:
                    case 74:
                    case 76:
                    case 77:
                    case 78:
                    case 79:
                    case 80:
                    case 81:
                    case 83:
                    case 84:
                    case 86:
                    case 87:
                    case 88:
                    case 89:
                    case 90:
                    case 91:
                    case 92:
                    case 93:
                    case 94:
                    case 95:
                    case 96:
                    case 97:
                    case 98:
                    case 99:
                    case 100:
                    case 101:
                    case 102:
                    case 103:
                    case 105:
                    case 106:
                    case 107:
                    case 108:
                    case 109:
                    case 110:
                    case 111:
                    case 112:
                    case 113:
                    case 114:
                    case 115:
                    case 116:
                    case 117:
                    case 118:
                    case 119:
                    case 120:
                        this.ProGuardConfigRoot();
                        break;
                    case 26:
                    case 27:
                    case 28:
                    case 31:
                    case 32:
                    case 33:
                    case 34:
                    case 35:
                    case 36:
                    case 37:
                    case 38:
                    case 39:
                    case 42:
                    case 43:
                    case 44:
                    case 48:
                    case 49:
                    case 50:
                    case 52:
                    case 53:
                    case 54:
                    case 59:
                    case 60:
                    case 62:
                    case 63:
                    case 68:
                    case 75:
                    case 82:
                    case 85:
                    case 104:
                    default:
                        this.jj_la1[1] = this.jj_gen;
                        this.jj_consume_token(EOF);
                        this.jjtree.closeNodeScope(bomClause);
                        flag = false;
                        return bomClause;
                }
            }
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ProGuardConfigParseException) {
                throw (ProGuardConfigParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(bomClause);
            }
        }
    }

    public final void ExtendsClause() throws ProGuardConfigParseException {
        ProGuardConfigASTExtendsClause proGuardConfigASTExtendsClause = new ProGuardConfigASTExtendsClause();
        boolean flag = true;
        this.jjtree.openNodeScope(proGuardConfigASTExtendsClause);
        try {
            this.jj_consume_token(39);
            switch (this.jj_nt.s) {
                case 14: {
                    this.AtClause();
                    break;
                }
                default: {
                    this.jj_la1[54] = this.jj_gen;
                }
            }
            this.ClassNamePattern();
            this.jjtree.closeNodeScope(proGuardConfigASTExtendsClause);
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (throwable instanceof ProGuardConfigParseException) {
                    throw (ProGuardConfigParseException) throwable;
                }
                throw (Error) throwable;
            } catch (Throwable throwable2) {
                if (flag) {
                    this.jjtree.closeNodeScope(proGuardConfigASTExtendsClause);
                }
                throw throwable2;
            }
        }
    }

    public final void DontSkipNonPublicLibraryClassesOption() throws ProGuardConfigParseException {
        ASTDontSkipNonPublicLibraryClassesOption dontSkipNonPublicLibraryClassesOption = new ASTDontSkipNonPublicLibraryClassesOption();
        boolean flag = true;
        this.jjtree.openNodeScope(dontSkipNonPublicLibraryClassesOption);

        try {
            ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(OPT_DONTSKIPNONPUBLICLIBRARYCLASSES);
            this.lastOptionKind = 119;
            this.jjtree.closeNodeScope(dontSkipNonPublicLibraryClassesOption);
            flag = false;
            dontSkipNonPublicLibraryClassesOption.setLineNumber(proGuardConfigToken.c);
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(dontSkipNonPublicLibraryClassesOption);
            }
        }
    }

    public final void MethodsClause() throws ProGuardConfigParseException {
        ASTMethodsClause methodsClause = new ASTMethodsClause();
        this.jjtree.openNodeScope(methodsClause);

        try {
            this.jj_consume_token(METHODS);
        } finally {
            this.jjtree.closeNodeScope(methodsClause);
        }
    }

    public boolean jj_3R_14() {
        return this.jj_scan_token(NAME);
    }

    public final void AllowAccessModificationOption() throws ProGuardConfigParseException {
        ASTAllowAccessModificationOption allowAccessModificationOption = new ASTAllowAccessModificationOption();
        boolean flag = true;
        this.jjtree.openNodeScope(allowAccessModificationOption);

        try {
            ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(OPT_ALLOWACCESSMODIFICATION);
            this.lastOptionKind = 103;
            this.jjtree.closeNodeScope(allowAccessModificationOption);
            flag = false;
            allowAccessModificationOption.setLineNumber(proGuardConfigToken.c);
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(allowAccessModificationOption);
            }
        }
    }

    public final void ReturnTypeClause() throws ProGuardConfigParseException {
        ASTReturnTypeClause percentClause3 = new ASTReturnTypeClause();
        boolean flag = true;
        this.jjtree.openNodeScope(percentClause3);

        try {
            switch (this.jj_nt.s) {
                case 18:
                    ProGuardConfigToken proGuardConfigToken6 = this.jj_consume_token(PERCENT);
                    this.jjtree.closeNodeScope(percentClause3);
                    flag = false;
                    percentClause3.setValue(proGuardConfigToken6.M);
                    break;
                case 19:
                    ProGuardConfigToken proGuardConfigToken5 = this.jj_consume_token(STAR);
                    this.jjtree.closeNodeScope(percentClause3);
                    flag = false;
                    percentClause3.setValue(proGuardConfigToken5.M);
                    break;
                case 24:
                    ProGuardConfigToken proGuardConfigToken4 = this.jj_consume_token(DOUBLE_STAR);
                    this.jjtree.closeNodeScope(percentClause3);
                    flag = false;
                    percentClause3.setValue(proGuardConfigToken4.M);
                    break;
                case 26:
                    ProGuardConfigToken proGuardConfigToken3 = this.jj_consume_token(TRIPLE_STAR);
                    this.jjtree.closeNodeScope(percentClause3);
                    flag = false;
                    percentClause3.setValue(proGuardConfigToken3.M);
                    break;
                case 125:
                    ProGuardConfigToken proGuardConfigToken2 = this.jj_consume_token(NAME);
                    this.jjtree.closeNodeScope(percentClause3);
                    flag = false;
                    percentClause3.setValue(proGuardConfigToken2.M);
                    break;
                case 126:
                    ProGuardConfigToken proGuardConfigToken1 = this.jj_consume_token(WILDCARD_NAME);
                    this.jjtree.closeNodeScope(percentClause3);
                    flag = false;
                    percentClause3.setValue(proGuardConfigToken1.M);
                    break;
                case 127:
                    ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(WILDCARD_TYPE);
                    this.jjtree.closeNodeScope(percentClause3);
                    flag = false;
                    percentClause3.setValue(proGuardConfigToken.M);
                    break;
                default:
                    this.jj_la1[60] = this.jj_gen;
                    this.jj_consume_token(-1);
                    throw new ProGuardConfigParseException();
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(percentClause3);
            }
        }
    }

    public final void ImplementsClause() throws ProGuardConfigParseException {
        ProGuardConfigASTImplementsClause proGuardConfigASTImplementsClause = new ProGuardConfigASTImplementsClause();
        boolean flag = true;
        this.jjtree.openNodeScope(proGuardConfigASTImplementsClause);
        try {
            this.jj_consume_token(60);
            switch (this.jj_nt.s) {
                case 14: {
                    this.AtClause();
                    break;
                }
                default: {
                    this.jj_la1[55] = this.jj_gen;
                }
            }
            this.ClassNamePattern();
            this.jjtree.closeNodeScope(proGuardConfigASTImplementsClause);
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (throwable instanceof ProGuardConfigParseException) {
                    throw (ProGuardConfigParseException) throwable;
                }
                throw (Error) throwable;
            } catch (Throwable throwable2) {
                if (flag) {
                    this.jjtree.closeNodeScope(proGuardConfigASTImplementsClause);
                }
                throw throwable2;
            }
        }
    }

    public boolean jj_3R_15() {
        ProGuardConfigToken proGuardConfigToken = this.jj_scanpos;
        ProGuardConfigToken proGuardConfigToken1;
        if (this.jj_scan_token(BANG)) {
            this.jj_scanpos = proGuardConfigToken;
            proGuardConfigToken1 = this.jj_scanpos;
        } else {
            proGuardConfigToken1 = this.jj_scanpos;
        }

        proGuardConfigToken = proGuardConfigToken1;
        if (this.jj_scan_token(PUBLIC)) {
            this.jj_scanpos = proGuardConfigToken;
            if (this.jj_scan_token(FINAL)) {
                this.jj_scanpos = proGuardConfigToken;
                if (this.jj_scan_token(ABSTRACT)) {
                    this.jj_scanpos = proGuardConfigToken;
                    if (this.jj_scan_token(SYNTHETIC)) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    public final void AdaptResourceFilenamesOption() throws ProGuardConfigParseException {
        ASTAdaptResourceFilenamesOption adaptResourceFilenamesOption = new ASTAdaptResourceFilenamesOption();
        boolean flag = true;
        this.jjtree.openNodeScope(adaptResourceFilenamesOption);

        try {
            ProGuardConfigToken proGuardConfigToken;
            ProGuardConfigTreeState proGuardConfigTreeState;
            proGuardConfigToken = this.jj_consume_token(OPT_ADAPTRESOURCEFILENAMES);
            this.lastOptionKind = 100;
            label83:
            switch (this.jj_nt.s) {
                case 122:
                    this.Quote122Clause();
                    ProGuardConfigToken proGuardConfigToken1 = this.jj_nt;

                    while (true) {
                        switch (proGuardConfigToken1.s) {
                            case 12:
                                this.jj_consume_token(COMMA);
                                this.Quote122Clause();
                                proGuardConfigToken1 = this.jj_nt;
                                break;
                            default:
                                this.jj_la1[26] = this.jj_gen;
                                proGuardConfigTreeState = this.jjtree;
                                break label83;
                        }
                    }
                default:
                    this.jj_la1[27] = this.jj_gen;
                    proGuardConfigTreeState = this.jjtree;
            }

            proGuardConfigTreeState.closeNodeScope(adaptResourceFilenamesOption);
            flag = false;
            adaptResourceFilenamesOption.setLineNumber(proGuardConfigToken.c);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ProGuardConfigParseException) {
                throw (ProGuardConfigParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(adaptResourceFilenamesOption);
            }
        }
    }

    public boolean jj_3R_16() {
        return this.jj_scan_token(WILDCARD_NAME);
    }

    public final void VerboseOption() throws ProGuardConfigParseException {
        ASTVerboseOption verboseOption = new ASTVerboseOption();
        boolean flag = true;
        this.jjtree.openNodeScope(verboseOption);

        try {
            ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(OPT_VERBOSE);
            this.lastOptionKind = 45;
            this.jjtree.closeNodeScope(verboseOption);
            flag = false;
            verboseOption.setLineNumber(proGuardConfigToken.c);
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(verboseOption);
            }
        }
    }

    public boolean jj_3R_17() {
        return this.jj_scan_token(PERCENT);
    }

    public final void ApplyMappingOption() throws ProGuardConfigParseException {
        ASTApplyMappingOption applyMappingOption = new ASTApplyMappingOption();
        boolean flag = true;
        this.jjtree.openNodeScope(applyMappingOption);

        try {
            ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(OPT_APPLYMAPPING);
            this.lastOptionKind = 69;
            switch (this.jj_nt.s) {
                case 122:
                    this.Quote122Clause();
                    break;
                default:
                    this.jj_la1[15] = this.jj_gen;
            }

            this.jjtree.closeNodeScope(applyMappingOption);
            flag = false;
            applyMappingOption.setLineNumber(proGuardConfigToken.c);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ProGuardConfigParseException) {
                throw (ProGuardConfigParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(applyMappingOption);
            }
        }
    }

    public final void KeepKotlinMetadataOption() throws ProGuardConfigParseException {
        ASTKeepKotlinMetadataOption keepKotlinMetadataOption = new ASTKeepKotlinMetadataOption();
        boolean flag = true;
        this.jjtree.openNodeScope(keepKotlinMetadataOption);

        try {
            ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(OPT_KEEPKOTLINMETADATA);
            this.lastOptionKind = 91;
            this.jjtree.closeNodeScope(keepKotlinMetadataOption);
            flag = false;
            keepKotlinMetadataOption.setLineNumber(proGuardConfigToken.c);
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(keepKotlinMetadataOption);
            }
        }
    }

    public boolean jj_3R_18() {
        return this.jj_scan_token(NAME);
    }

    public final void PrintMappingOption() throws ProGuardConfigParseException {
        ASTPrintMappingOption printMappingOption = new ASTPrintMappingOption();
        boolean flag = true;
        this.jjtree.openNodeScope(printMappingOption);

        try {
            ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(OPT_PRINTMAPPING);
            this.lastOptionKind = 71;
            switch (this.jj_nt.s) {
                case 122:
                    this.Quote122Clause();
                    break;
                default:
                    this.jj_la1[16] = this.jj_gen;
            }

            this.jjtree.closeNodeScope(printMappingOption);
            flag = false;
            printMappingOption.setLineNumber(proGuardConfigToken.c);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ProGuardConfigParseException) {
                throw (ProGuardConfigParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(printMappingOption);
            }
        }
    }

    public final void ArgumentTypeList() throws ProGuardConfigParseException {
        ASTArgumentTypeList production3 = new ASTArgumentTypeList();
        boolean flag = true;
        this.jjtree.openNodeScope(production3);
        try {
            this.ArgumentTypeClause();
            ProGuardConfigToken proGuardConfigToken = this.jj_nt;
            block7:
            while (true) {
                switch (proGuardConfigToken.s) {
                    case 12: {
                        break;
                    }
                    default: {
                        this.jj_la1[56] = this.jj_gen;
                        break block7;
                    }
                }
                this.jj_consume_token(12);
                this.ArgumentTypeClause();
                proGuardConfigToken = this.jj_nt;
            }
            this.jjtree.closeNodeScope(production3);
            return;
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (!(throwable instanceof ProGuardConfigParseException)) throw (Error) throwable;
                throw (ProGuardConfigParseException) throwable;
            } catch (Throwable throwable2) {
                if (!flag) throw throwable2;
                this.jjtree.closeNodeScope(production3);
                throw throwable2;
            }
        }
    }

    public boolean jj_3_3() {
        return this.jj_3R_10() ? true : this.jj_scan_token(LPAREN);
    }

    public void jj_add_error_token(int value, int jj_endpos) {
        if (jj_endpos < 100) {
            if (jj_endpos == this.jj_endpos + 1) {
                this.jj_lasttokens[this.jj_endpos++] = value;
            } else if (this.jj_endpos != 0) {
                this.jj_expentry = new int[this.jj_endpos];
                int bc = 0;
                int bg = 0;

                for (int i = this.jj_endpos; bg < i; i = this.jj_endpos) {
                    this.jj_expentry[bc] = this.jj_lasttokens[bc];
                    bg = ++bc;
                }

                Iterator iterator = this.jj_expentries.iterator();

                label45:
                while (iterator.hasNext()) {
                    int[] bd = (int[]) iterator.next();
                    if (bd.length == this.jj_expentry.length) {
                        int be = 0;
                        bg = be;

                        for (int[] jj_expentry = this.jj_expentry; bg < jj_expentry.length; jj_expentry = this.jj_expentry) {
                            if (bd[be] != this.jj_expentry[be]) {
                                continue label45;
                            }

                            bg = ++be;
                        }

                        this.jj_expentries.add(this.jj_expentry);
                        break;
                    }
                }

                if (jj_endpos != 0) {
                    this.jj_lasttokens[(this.jj_endpos = jj_endpos) - 1] = value;
                }
            }
        }
    }

    public final void AssumeNoSideEffectsOption() throws ProGuardConfigParseException {
        ASTAssumeNoSideEffectsOption assumeNoSideEffectsOption = new ASTAssumeNoSideEffectsOption();
        boolean flag = true;
        this.jjtree.openNodeScope(assumeNoSideEffectsOption);

        try {
            ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(OPT_ASSUMENOSIDEEFFECTS);
            this.lastOptionKind = 96;
            this.LbraceClause();
            this.jjtree.closeNodeScope(assumeNoSideEffectsOption);
            flag = false;
            assumeNoSideEffectsOption.setLineNumber(proGuardConfigToken.c);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ProGuardConfigParseException) {
                throw (ProGuardConfigParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(assumeNoSideEffectsOption);
            }
        }
    }

    public final void PrintSeedsOption() throws ProGuardConfigParseException {
        ASTPrintSeedsOption printSeedsOption = new ASTPrintSeedsOption();
        boolean flag = true;
        this.jjtree.openNodeScope(printSeedsOption);

        try {
            ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(OPT_PRINTSEEDS);
            this.lastOptionKind = 64;
            ProGuardConfigTreeState proGuardConfigTreeState;
            switch (this.jj_nt.s) {
                case 122:
                    this.Quote122Clause();
                    proGuardConfigTreeState = this.jjtree;
                    break;
                default:
                    this.jj_la1[12] = this.jj_gen;
                    proGuardConfigTreeState = this.jjtree;
            }

            proGuardConfigTreeState.closeNodeScope(printSeedsOption);
            flag = false;
            printSeedsOption.setLineNumber(proGuardConfigToken.c);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ProGuardConfigParseException) {
                throw (ProGuardConfigParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(printSeedsOption);
            }
        }
    }

    public final void BaseDirectoryOption() throws ProGuardConfigParseException {
        ASTBaseDirectoryOption baseDirectoryOption = new ASTBaseDirectoryOption();
        boolean flag = true;
        this.jjtree.openNodeScope(baseDirectoryOption);

        try {
            ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(OPT_BASEDIRECTORY);
            this.lastOptionKind = 78;
            this.Quote122Clause();
            this.jjtree.closeNodeScope(baseDirectoryOption);
            flag = false;
            baseDirectoryOption.setLineNumber(proGuardConfigToken.c);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ProGuardConfigParseException) {
                throw (ProGuardConfigParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(baseDirectoryOption);
            }
        }
    }

    public boolean jj_2_5() {
        this.jj_la = Integer.MAX_VALUE;
        this.jj_lastpos = this.jj_scanpos = this.token;

        try {
            return !this.jj_3R_5();
        } catch (ProGuardConfigParserLookaheadSuccess proGuardConfigParserLookaheadSuccess) {} finally {
            this.jj_save(2);
        }

        return true;
    }

    public final void KeepClassesWithMemberNamesOption() throws ProGuardConfigParseException {
        ASTKeepClassesWithMemberNamesOption keepClassesWithMemberNamesOption = new ASTKeepClassesWithMemberNamesOption();
        boolean flag = true;
        this.jjtree.openNodeScope(keepClassesWithMemberNamesOption);

        try {
            ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(OPT_KEEPCLASSESWITHMEMBERNAMES);
            this.lastOptionKind = 112;
            ProGuardConfigToken proGuardConfigToken1 = this.jj_nt;

            while (true) {
                switch (proGuardConfigToken1.s) {
                    case 12:
                        this.jj_consume_token(COMMA);
                        this.AllowShrinkingClause();
                        proGuardConfigToken1 = this.jj_nt;
                        break;
                    default:
                        this.jj_la1[11] = this.jj_gen;
                        this.LbraceClause();
                        this.jjtree.closeNodeScope(keepClassesWithMemberNamesOption);
                        flag = false;
                        keepClassesWithMemberNamesOption.setLineNumber(proGuardConfigToken.c);
                        return;
                }
            }
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ProGuardConfigParseException) {
                throw (ProGuardConfigParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(keepClassesWithMemberNamesOption);
            }
        }
    }

    public final void AttributeName() throws ProGuardConfigParseException {
        ASTAttributeName production4 = new ASTAttributeName();
        boolean flag = true;
        this.jjtree.openNodeScope(production4);

        try {
            switch (this.jj_nt.s) {
                case 16:
                case 125:
                    ProGuardConfigParser proGuardConfigParser1;
                    byte value;
                    switch (this.jj_nt.s) {
                        case 16:
                            this.BangClause();
                            proGuardConfigParser1 = this;
                            value = 125;
                            break;
                        default:
                            this.jj_la1[35] = this.jj_gen;
                            proGuardConfigParser1 = this;
                            value = 125;
                    }

                    ProGuardConfigToken proGuardConfigToken1 = proGuardConfigParser1.jj_consume_token(value);
                    this.jjtree.closeNodeScope(production4);
                    flag = false;
                    production4.setValue(proGuardConfigToken1.M);
                    break;
                case 126:
                    ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(WILDCARD_NAME);
                    this.jjtree.closeNodeScope(production4);
                    flag = false;
                    production4.setValue(proGuardConfigToken.M);
                    break;
                default:
                    this.jj_la1[36] = this.jj_gen;
                    this.jj_consume_token(-1);
                    throw new ProGuardConfigParseException();
            }
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ProGuardConfigParseException) {
                throw (ProGuardConfigParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(production4);
            }
        }
    }

    public boolean jj_3R_19() {
        return this.jj_scan_token(WILDCARD_TYPE);
    }

    public final void OverloadAggressivelyOption() throws ProGuardConfigParseException {
        ASTOverloadAggressivelyOption overloadAggressivelyOption = new ASTOverloadAggressivelyOption();
        boolean flag = true;
        this.jjtree.openNodeScope(overloadAggressivelyOption);

        try {
            ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(OPT_OVERLOADAGGRESSIVELY);
            this.lastOptionKind = 97;
            this.jjtree.closeNodeScope(overloadAggressivelyOption);
            flag = false;
            overloadAggressivelyOption.setLineNumber(proGuardConfigToken.c);
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(overloadAggressivelyOption);
            }
        }
    }

    public final void InvalidFieldTypeClause() throws ProGuardConfigParseException {
        ASTInvalidFieldTypeClause percentClause4 = new ASTInvalidFieldTypeClause();
        boolean flag = true;
        this.jjtree.openNodeScope(percentClause4);

        try {
            switch (this.jj_nt.s) {
                case 18:
                    ProGuardConfigToken proGuardConfigToken6 = this.jj_consume_token(PERCENT);
                    this.jjtree.closeNodeScope(percentClause4);
                    flag = false;
                    percentClause4.setValue(proGuardConfigToken6.M);
                    break;
                case 19:
                    ProGuardConfigToken proGuardConfigToken5 = this.jj_consume_token(STAR);
                    this.jjtree.closeNodeScope(percentClause4);
                    flag = false;
                    percentClause4.setValue(proGuardConfigToken5.M);
                    break;
                case 24:
                    ProGuardConfigToken proGuardConfigToken4 = this.jj_consume_token(DOUBLE_STAR);
                    this.jjtree.closeNodeScope(percentClause4);
                    flag = false;
                    percentClause4.setValue(proGuardConfigToken4.M);
                    break;
                case 26:
                    ProGuardConfigToken proGuardConfigToken3 = this.jj_consume_token(TRIPLE_STAR);
                    this.jjtree.closeNodeScope(percentClause4);
                    flag = false;
                    percentClause4.setValue(proGuardConfigToken3.M);
                    break;
                case 125:
                    ProGuardConfigToken proGuardConfigToken2 = this.jj_consume_token(NAME);
                    this.jjtree.closeNodeScope(percentClause4);
                    flag = false;
                    percentClause4.setValue(proGuardConfigToken2.M);
                    break;
                case 126:
                    ProGuardConfigToken proGuardConfigToken1 = this.jj_consume_token(WILDCARD_NAME);
                    this.jjtree.closeNodeScope(percentClause4);
                    flag = false;
                    percentClause4.setValue(proGuardConfigToken1.M);
                    break;
                case 127:
                    ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(WILDCARD_TYPE);
                    this.jjtree.closeNodeScope(percentClause4);
                    flag = false;
                    percentClause4.setValue(proGuardConfigToken.M);
                    break;
                default:
                    this.jj_la1[59] = this.jj_gen;
                    this.jj_consume_token(-1);
                    throw new ProGuardConfigParseException();
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(percentClause4);
            }
        }
    }

    public final void AdaptKotlinMetadataOption() throws ProGuardConfigParseException {
        ASTAdaptKotlinMetadataOption adaptKotlinMetadataOption = new ASTAdaptKotlinMetadataOption();
        boolean flag = true;
        this.jjtree.openNodeScope(adaptKotlinMetadataOption);

        try {
            ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(OPT_ADAPTKOTLINMETADATA);
            this.lastOptionKind = 95;
            this.jjtree.closeNodeScope(adaptKotlinMetadataOption);
            flag = false;
            adaptKotlinMetadataOption.setLineNumber(proGuardConfigToken.c);
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(adaptKotlinMetadataOption);
            }
        }
    }

    public final void KeepCodeOption() throws ProGuardConfigParseException {
        ASTKeepCodeOption keepCodeOption = new ASTKeepCodeOption();
        boolean flag = true;
        this.jjtree.openNodeScope(keepCodeOption);

        try {
            ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(OPT_KEEPCODE);
            this.lastOptionKind = 55;
            this.LbraceClause();
            this.jjtree.closeNodeScope(keepCodeOption);
            flag = false;
            keepCodeOption.setLineNumber(proGuardConfigToken.c);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ProGuardConfigParseException) {
                throw (ProGuardConfigParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(keepCodeOption);
            }
        }
    }

    public boolean jj_3R_20() {
        if (this.jj_3R_29()) {
            return true;
        }

        ProGuardConfigToken proGuardConfigToken;
        do {
            proGuardConfigToken = this.jj_scanpos;
        } while (!this.jj_3_1());

        this.jj_scanpos = proGuardConfigToken;
        return this.jj_scan_token(TILDE);
    }

    public final void DontObfuscateOption() throws ProGuardConfigParseException {
        ASTDontObfuscateOption dontObfuscateOption = new ASTDontObfuscateOption();
        boolean flag = true;
        this.jjtree.openNodeScope(dontObfuscateOption);

        try {
            ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(OPT_DONTOBFUSCATE);
            this.lastOptionKind = 79;
            this.jjtree.closeNodeScope(dontObfuscateOption);
            flag = false;
            dontObfuscateOption.setLineNumber(proGuardConfigToken.c);
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(dontObfuscateOption);
            }
        }
    }

    public final void MethodSpecification() throws ProGuardConfigParseException {
        ASTMethodSpecification lparenClause = new ASTMethodSpecification();
        boolean flag = true;
        this.jjtree.openNodeScope(lparenClause);
        try {
            switch (this.jj_nt.s) {
                case 49: {
                    this.MethodsClause();
                    break;
                }
                case 18:
                case 19:
                case 24:
                case 26:
                case 36:
                case 125:
                case 126:
                case 127: {
                    if (this.jj_2_2()) {
                        this.ReturnTypeClause();
                    }
                    this.WildcardClause();
                    this.jj_consume_token(20);
                    switch (this.jj_nt.s) {
                        case 18:
                        case 19:
                        case 24:
                        case 26:
                        case 27:
                        case 125:
                        case 126:
                        case 127: {
                            this.ArgumentTypeList();
                            break;
                        }
                        default: {
                            this.jj_la1[52] = this.jj_gen;
                        }
                    }
                    this.jj_consume_token(21);
                    break;
                }
                default: {
                    this.jj_la1[53] = this.jj_gen;
                    this.jj_consume_token(-1);
                    throw new ProGuardConfigParseException();
                }
            }
            this.jjtree.closeNodeScope(lparenClause);
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (throwable instanceof ProGuardConfigParseException) {
                    throw (ProGuardConfigParseException) throwable;
                }
                throw (Error) throwable;
            } catch (Throwable throwable2) {
                if (flag) {
                    this.jjtree.closeNodeScope(lparenClause);
                }
                throw throwable2;
            }
        }
    }

    public final void DontWarnOption() throws ProGuardConfigParseException {
        ASTDontWarnOption dontWarnOption = new ASTDontWarnOption();
        boolean flag = true;
        this.jjtree.openNodeScope(dontWarnOption);

        try {
            ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(OPT_DONTWARN);
            this.lastOptionKind = 58;
            switch (this.jj_nt.s) {
                case 16:
                case 19:
                case 24:
                case 62:
                case 125:
                case 126:
                    this.ClassNamePatternList();
                    break;
                default:
                    this.jj_la1[32] = this.jj_gen;
            }

            this.jjtree.closeNodeScope(dontWarnOption);
            flag = false;
            dontWarnOption.setLineNumber(proGuardConfigToken.c);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ProGuardConfigParseException) {
                throw (ProGuardConfigParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(dontWarnOption);
            }
        }
    }

    public final void ClassBlockModifier() throws ProGuardConfigParseException {
        ASTClassBlockModifier publicClause = new ASTClassBlockModifier();
        boolean flag = true;
        this.jjtree.openNodeScope(publicClause);

        try {
            switch (this.jj_nt.s) {
                case 16:
                    this.BangClause();
                    break;
                default:
                    this.jj_la1[67] = this.jj_gen;
            }

            switch (this.jj_nt.s) {
                case 32:
                    ProGuardConfigToken proGuardConfigToken3 = this.jj_consume_token(FINAL);
                    this.jjtree.closeNodeScope(publicClause);
                    flag = false;
                    publicClause.setValue(proGuardConfigToken3.M);
                    break;
                case 33:
                    ProGuardConfigToken proGuardConfigToken2 = this.jj_consume_token(PUBLIC);
                    this.jjtree.closeNodeScope(publicClause);
                    flag = false;
                    publicClause.setValue(proGuardConfigToken2.M);
                    break;
                case 50:
                    ProGuardConfigToken proGuardConfigToken1 = this.jj_consume_token(ABSTRACT);
                    this.jjtree.closeNodeScope(publicClause);
                    flag = false;
                    publicClause.setValue(proGuardConfigToken1.M);
                    break;
                case 54:
                    ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(SYNTHETIC);
                    this.jjtree.closeNodeScope(publicClause);
                    flag = false;
                    publicClause.setValue(proGuardConfigToken.M);
                    break;
                default:
                    this.jj_la1[68] = this.jj_gen;
                    this.jj_consume_token(-1);
                    throw new ProGuardConfigParseException();
            }
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ProGuardConfigParseException) {
                throw (ProGuardConfigParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(publicClause);
            }
        }
    }

    public final void KeepClassesWithMembersOption() throws ProGuardConfigParseException {
        ASTKeepClassesWithMembersOption keepClassesWithMembersOption = new ASTKeepClassesWithMembersOption();
        boolean flag = true;
        this.jjtree.openNodeScope(keepClassesWithMembersOption);

        try {
            ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(OPT_KEEPCLASSESWITHMEMBERS);
            this.lastOptionKind = 101;
            ProGuardConfigToken proGuardConfigToken1 = this.jj_nt;

            while (true) {
                switch (proGuardConfigToken1.s) {
                    case 12:
                        this.jj_consume_token(COMMA);
                        this.AllowShrinkingClause();
                        proGuardConfigToken1 = this.jj_nt;
                        break;
                    default:
                        this.jj_la1[8] = this.jj_gen;
                        this.LbraceClause();
                        this.jjtree.closeNodeScope(keepClassesWithMembersOption);
                        flag = false;
                        keepClassesWithMembersOption.setLineNumber(proGuardConfigToken.c);
                        return;
                }
            }
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ProGuardConfigParseException) {
                throw (ProGuardConfigParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(keepClassesWithMembersOption);
            }
        }
    }

    public final void ClassObfuscationDictionaryOption() throws ProGuardConfigParseException {
        ASTClassObfuscationDictionaryOption classObfuscationDictionaryOption = new ASTClassObfuscationDictionaryOption();
        boolean flag = true;
        this.jjtree.openNodeScope(classObfuscationDictionaryOption);

        try {
            ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(OPT_CLASSOBFUSCATIONDICTIONARY);
            this.lastOptionKind = 113;
            this.Quote122Clause();
            this.jjtree.closeNodeScope(classObfuscationDictionaryOption);
            flag = false;
            classObfuscationDictionaryOption.setLineNumber(proGuardConfigToken.c);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ProGuardConfigParseException) {
                throw (ProGuardConfigParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(classObfuscationDictionaryOption);
            }
        }
    }

    public boolean jj_3R_21() {
        return this.jj_scan_token(STAR);
    }

    public boolean jj_2_6() {
        this.jj_la = Integer.MAX_VALUE;
        this.jj_lastpos = this.jj_scanpos = this.token;

        try {
            return !this.jj_3R_26();
        } catch (ProGuardConfigParserLookaheadSuccess proGuardConfigParserLookaheadSuccess) {} finally {
            this.jj_save(4);
        }

        return true;
    }

    public final void KeepDirectoriesOption() throws ProGuardConfigParseException {
        ASTKeepDirectoriesOption keepDirectoriesOption = new ASTKeepDirectoriesOption();
        boolean flag = true;
        this.jjtree.openNodeScope(keepDirectoriesOption);

        try {
            ProGuardConfigToken proGuardConfigToken;
            ProGuardConfigTreeState proGuardConfigTreeState;
            proGuardConfigToken = this.jj_consume_token(OPT_KEEPDIRECTORIES);
            this.lastOptionKind = 83;
            label83:
            switch (this.jj_nt.s) {
                case 122:
                    this.Quote122Clause();
                    ProGuardConfigToken proGuardConfigToken1 = this.jj_nt;

                    while (true) {
                        switch (proGuardConfigToken1.s) {
                            case 12:
                                this.jj_consume_token(COMMA);
                                this.Quote122Clause();
                                proGuardConfigToken1 = this.jj_nt;
                                break;
                            default:
                                this.jj_la1[3] = this.jj_gen;
                                proGuardConfigTreeState = this.jjtree;
                                break label83;
                        }
                    }
                default:
                    this.jj_la1[4] = this.jj_gen;
                    proGuardConfigTreeState = this.jjtree;
            }

            proGuardConfigTreeState.closeNodeScope(keepDirectoriesOption);
            flag = false;
            keepDirectoriesOption.setLineNumber(proGuardConfigToken.c);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ProGuardConfigParseException) {
                throw (ProGuardConfigParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(keepDirectoriesOption);
            }
        }
    }

    public final void DumpOption() throws ProGuardConfigParseException {
        ASTDumpOption dumpOption = new ASTDumpOption();
        boolean flag = true;
        this.jjtree.openNodeScope(dumpOption);

        try {
            ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(OPT_DUMP);
            this.lastOptionKind = 29;
            switch (this.jj_nt.s) {
                case 122:
                    this.Quote122Clause();
                    break;
                default:
                    this.jj_la1[34] = this.jj_gen;
            }

            this.jjtree.closeNodeScope(dumpOption);
            flag = false;
            dumpOption.setLineNumber(proGuardConfigToken.c);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ProGuardConfigParseException) {
                throw (ProGuardConfigParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(dumpOption);
            }
        }
    }

    public final void InJarsOption() throws ProGuardConfigParseException {
        ASTInJarsOption inJarsOption = new ASTInJarsOption();
        boolean flag = true;
        this.jjtree.openNodeScope(inJarsOption);

        try {
            ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(OPT_INJARS);
            this.lastOptionKind = 41;
            this.TildeClause();
            this.jjtree.closeNodeScope(inJarsOption);
            flag = false;
            inJarsOption.setLineNumber(proGuardConfigToken.c);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ProGuardConfigParseException) {
                throw (ProGuardConfigParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(inJarsOption);
            }
        }
    }

    public final void MergeInterfacesAggressivelyOption() throws ProGuardConfigParseException {
        ASTMergeInterfacesAggressivelyOption mergeInterfacesAggressivelyOption = new ASTMergeInterfacesAggressivelyOption();
        boolean flag = true;
        this.jjtree.openNodeScope(mergeInterfacesAggressivelyOption);

        try {
            ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(OPT_MERGEINTERFACESAGGRESSIVELY);
            this.lastOptionKind = 116;
            this.jjtree.closeNodeScope(mergeInterfacesAggressivelyOption);
            flag = false;
            mergeInterfacesAggressivelyOption.setLineNumber(proGuardConfigToken.c);
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(mergeInterfacesAggressivelyOption);
            }
        }
    }

    public boolean jj_3R_22() {
        return this.jj_scan_token(WILDCARD_TYPE);
    }

    public final void PrintConfigurationOption() throws ProGuardConfigParseException {
        ASTPrintConfigurationOption printConfigurationOption = new ASTPrintConfigurationOption();
        boolean flag = true;
        this.jjtree.openNodeScope(printConfigurationOption);

        try {
            ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(OPT_PRINTCONFIGURATION);
            this.lastOptionKind = 92;
            switch (this.jj_nt.s) {
                case 122:
                    this.Quote122Clause();
                    break;
                default:
                    this.jj_la1[33] = this.jj_gen;
            }

            this.jjtree.closeNodeScope(printConfigurationOption);
            flag = false;
            printConfigurationOption.setLineNumber(proGuardConfigToken.c);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ProGuardConfigParseException) {
                throw (ProGuardConfigParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(printConfigurationOption);
            }
        }
    }

    public boolean jj_3R_23() {
        return this.jj_scan_token(STAR);
    }

    public final void FlattenPackageHierarchyOption() throws ProGuardConfigParseException {
        ASTFlattenPackageHierarchyOption flattenPackageHierarchyOption = new ASTFlattenPackageHierarchyOption();
        boolean flag = true;
        this.jjtree.openNodeScope(flattenPackageHierarchyOption);

        try {
            ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(OPT_FLATTENPACKAGEHIERARCHY);
            this.lastOptionKind = 102;
            ProGuardConfigTreeState proGuardConfigTreeState;
            switch (this.jj_nt.s) {
                case 122:
                    this.Quote122Clause();
                    proGuardConfigTreeState = this.jjtree;
                    break;
                default:
                    this.jj_la1[19] = this.jj_gen;
                    proGuardConfigTreeState = this.jjtree;
            }

            proGuardConfigTreeState.closeNodeScope(flattenPackageHierarchyOption);
            flag = false;
            flattenPackageHierarchyOption.setLineNumber(proGuardConfigToken.c);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ProGuardConfigParseException) {
                throw (ProGuardConfigParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(flattenPackageHierarchyOption);
            }
        }
    }

    public final void AdaptClassStringsOption() throws ProGuardConfigParseException {
        ASTAdaptClassStringsOption adaptClassStringsOption = new ASTAdaptClassStringsOption();
        boolean flag = true;
        this.jjtree.openNodeScope(adaptClassStringsOption);

        try {
            ProGuardConfigToken proGuardConfigToken;
            ProGuardConfigTreeState proGuardConfigTreeState;
            proGuardConfigToken = this.jj_consume_token(OPT_ADAPTCLASSSTRINGS);
            this.lastOptionKind = 90;
            label83:
            switch (this.jj_nt.s) {
                case 122:
                    this.Quote122Clause();
                    ProGuardConfigToken proGuardConfigToken1 = this.jj_nt;

                    while (true) {
                        switch (proGuardConfigToken1.s) {
                            case 12:
                                this.jj_consume_token(COMMA);
                                this.Quote122Clause();
                                proGuardConfigToken1 = this.jj_nt;
                                break;
                            default:
                                this.jj_la1[24] = this.jj_gen;
                                proGuardConfigTreeState = this.jjtree;
                                break label83;
                        }
                    }
                default:
                    this.jj_la1[25] = this.jj_gen;
                    proGuardConfigTreeState = this.jjtree;
            }

            proGuardConfigTreeState.closeNodeScope(adaptClassStringsOption);
            flag = false;
            adaptClassStringsOption.setLineNumber(proGuardConfigToken.c);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ProGuardConfigParseException) {
                throw (ProGuardConfigParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(adaptClassStringsOption);
            }
        }
    }

    public boolean jj_3R_24() {
        return this.jj_scan_token(DOUBLE_STAR);
    }

    public final void AssumeNoExternalReturnValuesOption() throws ProGuardConfigParseException {
        ASTAssumeNoExternalReturnValuesOption assumeNoExternalReturnValuesOption = new ASTAssumeNoExternalReturnValuesOption();
        boolean flag = true;
        this.jjtree.openNodeScope(assumeNoExternalReturnValuesOption);

        try {
            ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(OPT_ASSUMENOEXTERNALRETURNVALUES);
            this.lastOptionKind = 117;
            this.LbraceClause();
            this.jjtree.closeNodeScope(assumeNoExternalReturnValuesOption);
            flag = false;
            assumeNoExternalReturnValuesOption.setLineNumber(proGuardConfigToken.c);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ProGuardConfigParseException) {
                throw (ProGuardConfigParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(assumeNoExternalReturnValuesOption);
            }
        }
    }

    public final void KeepPackageNamesOption() throws ProGuardConfigParseException {
        ASTKeepPackageNamesOption keepPackageNamesOption = new ASTKeepPackageNamesOption();
        boolean flag = true;
        this.jjtree.openNodeScope(keepPackageNamesOption);

        try {
            ProGuardConfigToken proGuardConfigToken;
            ProGuardConfigTreeState proGuardConfigTreeState;
            proGuardConfigToken = this.jj_consume_token(OPT_KEEPPACKAGENAMES);
            this.lastOptionKind = 87;
            label83:
            switch (this.jj_nt.s) {
                case 122:
                    this.Quote122Clause();
                    ProGuardConfigToken proGuardConfigToken1 = this.jj_nt;

                    while (true) {
                        switch (proGuardConfigToken1.s) {
                            case 12:
                                this.jj_consume_token(COMMA);
                                this.Quote122Clause();
                                proGuardConfigToken1 = this.jj_nt;
                                break;
                            default:
                                this.jj_la1[17] = this.jj_gen;
                                proGuardConfigTreeState = this.jjtree;
                                break label83;
                        }
                    }
                default:
                    this.jj_la1[18] = this.jj_gen;
                    proGuardConfigTreeState = this.jjtree;
            }

            proGuardConfigTreeState.closeNodeScope(keepPackageNamesOption);
            flag = false;
            keepPackageNamesOption.setLineNumber(proGuardConfigToken.c);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ProGuardConfigParseException) {
                throw (ProGuardConfigParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(keepPackageNamesOption);
            }
        }
    }

    public final void ClassNamePattern() throws ProGuardConfigParseException {
        ASTClassNamePattern starClause2 = new ASTClassNamePattern();
        boolean flag = true;
        this.jjtree.openNodeScope(starClause2);

        try {
            switch (this.jj_nt.s) {
                case 16:
                    this.BangClause();
                    break;
                default:
                    this.jj_la1[62] = this.jj_gen;
            }

            switch (this.jj_nt.s) {
                case 19:
                    ProGuardConfigToken proGuardConfigToken4 = this.jj_consume_token(STAR);
                    this.jjtree.closeNodeScope(starClause2);
                    flag = false;
                    starClause2.setValue(proGuardConfigToken4.M);
                    break;
                case 24:
                    ProGuardConfigToken proGuardConfigToken3 = this.jj_consume_token(DOUBLE_STAR);
                    this.jjtree.closeNodeScope(starClause2);
                    flag = false;
                    starClause2.setValue(proGuardConfigToken3.M);
                    break;
                case 62:
                    ProGuardConfigToken proGuardConfigToken2 = this.jj_consume_token(MODULE_INFO);
                    this.jjtree.closeNodeScope(starClause2);
                    flag = false;
                    starClause2.setValue(proGuardConfigToken2.M);
                    break;
                case 125:
                    ProGuardConfigToken proGuardConfigToken1 = this.jj_consume_token(NAME);
                    this.jjtree.closeNodeScope(starClause2);
                    flag = false;
                    starClause2.setValue(proGuardConfigToken1.M);
                    break;
                case 126:
                    ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(WILDCARD_NAME);
                    this.jjtree.closeNodeScope(starClause2);
                    flag = false;
                    starClause2.setValue(proGuardConfigToken.M);
                    break;
                default:
                    this.jj_la1[63] = this.jj_gen;
                    this.jj_consume_token(-1);
                    throw new ProGuardConfigParseException();
            }
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ProGuardConfigParseException) {
                throw (ProGuardConfigParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(starClause2);
            }
        }
    }

    public void jj_save(int index) {
        com.zelix.klassmaster.proguard.ProGuardConfigParserJJCalls proGuardConfigParserJJCalls1 = null;
        ProGuardConfigParserJJCalls proGuardConfigParserJJCalls = this.jj_2_rtns[index];
        int index2 = proGuardConfigParserJJCalls.gen;

        int bc;
        while (true) {
            if (index2 <= this.jj_gen) {
                proGuardConfigParserJJCalls1 = proGuardConfigParserJJCalls;
                bc = this.jj_gen;
                break;
            }

            if (proGuardConfigParserJJCalls.next == null) {
                proGuardConfigParserJJCalls = proGuardConfigParserJJCalls.next = new ProGuardConfigParserJJCalls();
                proGuardConfigParserJJCalls1 = proGuardConfigParserJJCalls;
                bc = this.jj_gen;
                break;
            }

            proGuardConfigParserJJCalls = proGuardConfigParserJJCalls.next;
            index2 = proGuardConfigParserJJCalls.gen;
        }

        proGuardConfigParserJJCalls1.gen = bc + Integer.MAX_VALUE - this.jj_la;
        proGuardConfigParserJJCalls.first = this.token;
        proGuardConfigParserJJCalls.arg = Integer.MAX_VALUE;
    }

    public boolean jj_3R_25() {
        return this.jj_3R_20();
    }

    public boolean jj_3R_26() {
        ProGuardConfigToken proGuardConfigToken = this.jj_scanpos;
        if (this.jj_3R_3()) {
            this.jj_scanpos = proGuardConfigToken;
        }

        return this.jj_3R_7();
    }

    public boolean jj_3R_27() {
        return this.jj_scan_token(WILDCARD_NAME);
    }

    public boolean jj_3R_28() {
        return this.jj_scan_token(TRIPLE_STAR);
    }

    public boolean jj_3R_29() {
        return this.jj_scan_token(QUOTE_122);
    }

    public final void ArchiveFilterList() throws ProGuardConfigParseException {
        ASTArchiveFilterList production5 = new ASTArchiveFilterList();
        boolean flag = true;
        this.jjtree.openNodeScope(production5);
        try {
            this.Quote122Clause();
            ProGuardConfigToken proGuardConfigToken = this.jj_nt;
            block7:
            while (true) {
                switch (proGuardConfigToken.s) {
                    case 12: {
                        break;
                    }
                    default: {
                        this.jj_la1[40] = this.jj_gen;
                        break block7;
                    }
                }
                this.jj_consume_token(12);
                this.Quote122Clause();
                proGuardConfigToken = this.jj_nt;
            }
            this.jj_consume_token(11);
            this.jjtree.closeNodeScope(production5);
            return;
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (!(throwable instanceof ProGuardConfigParseException)) throw (Error) throwable;
                throw (ProGuardConfigParseException) throwable;
            } catch (Throwable throwable2) {
                if (!flag) throw throwable2;
                this.jjtree.closeNodeScope(production5);
                throw throwable2;
            }
        }
    }

    public final void AssumeNoEscapingParametersOption() throws ProGuardConfigParseException {
        ASTAssumeNoEscapingParametersOption assumeNoEscapingParametersOption = new ASTAssumeNoEscapingParametersOption();
        boolean flag = true;
        this.jjtree.openNodeScope(assumeNoEscapingParametersOption);

        try {
            ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(OPT_ASSUMENOESCAPINGPARAMETERS);
            this.lastOptionKind = 110;
            this.LbraceClause();
            this.jjtree.closeNodeScope(assumeNoEscapingParametersOption);
            flag = false;
            assumeNoEscapingParametersOption.setLineNumber(proGuardConfigToken.c);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ProGuardConfigParseException) {
                throw (ProGuardConfigParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(assumeNoEscapingParametersOption);
            }
        }
    }

    public boolean jj_3R_30() {
        return this.jj_scan_token(STAR);
    }

    public final void TargetOption() throws ProGuardConfigParseException {
        ASTTargetOption targetOption = new ASTTargetOption();
        boolean flag = true;
        this.jjtree.openNodeScope(targetOption);

        try {
            ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(OPT_TARGET);
            this.lastOptionKind = 40;
            this.Quote122Clause();
            this.jjtree.closeNodeScope(targetOption);
            flag = false;
            targetOption.setLineNumber(proGuardConfigToken.c);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ProGuardConfigParseException) {
                throw (ProGuardConfigParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(targetOption);
            }
        }
    }

    public final void UseUniqueClassMemberNamesOption() throws ProGuardConfigParseException {
        ASTUseUniqueClassMemberNamesOption useUniqueClassMemberNamesOption = new ASTUseUniqueClassMemberNamesOption();
        boolean flag = true;
        this.jjtree.openNodeScope(useUniqueClassMemberNamesOption);

        try {
            ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(OPT_USEUNIQUECLASSMEMBERNAMES);
            this.lastOptionKind = 109;
            this.jjtree.closeNodeScope(useUniqueClassMemberNamesOption);
            flag = false;
            useUniqueClassMemberNamesOption.setLineNumber(proGuardConfigToken.c);
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(useUniqueClassMemberNamesOption);
            }
        }
    }

    public final void KeepClassMemberNamesOption() throws ProGuardConfigParseException {
        ASTKeepClassMemberNamesOption keepClassMemberNamesOption = new ASTKeepClassMemberNamesOption();
        boolean flag = true;
        this.jjtree.openNodeScope(keepClassMemberNamesOption);

        try {
            ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(OPT_KEEPCLASSMEMBERNAMES);
            this.lastOptionKind = 98;
            ProGuardConfigToken proGuardConfigToken1 = this.jj_nt;

            while (true) {
                switch (proGuardConfigToken1.s) {
                    case 12:
                        this.jj_consume_token(COMMA);
                        this.AllowShrinkingClause();
                        proGuardConfigToken1 = this.jj_nt;
                        break;
                    default:
                        this.jj_la1[10] = this.jj_gen;
                        this.LbraceClause();
                        this.jjtree.closeNodeScope(keepClassMemberNamesOption);
                        flag = false;
                        keepClassMemberNamesOption.setLineNumber(proGuardConfigToken.c);
                        return;
                }
            }
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ProGuardConfigParseException) {
                throw (ProGuardConfigParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(keepClassMemberNamesOption);
            }
        }
    }

    public boolean jj_3R_31() {
        return this.jj_scan_token(WILDCARD_NAME);
    }

    public void jj_rescan_token() {
        this.jj_rescan = true;
        int index = 0;
        int index2 = 0;

        for (byte bc = 6; index2 < bc; bc = 6) {
            try {
                ProGuardConfigParserJJCalls proGuardConfigParserJJCalls = this.jj_2_rtns[index];
                index2 = proGuardConfigParserJJCalls.gen;

                while (true) {
                    ProGuardConfigParserJJCalls proGuardConfigParserJJCalls1;
                    if (index2 > this.jj_gen) {
                        this.jj_la = proGuardConfigParserJJCalls.arg;
                        this.jj_lastpos = this.jj_scanpos = proGuardConfigParserJJCalls.first;
                        switch (index) {
                            case 0:
                                this.jj_3R_25();
                                proGuardConfigParserJJCalls1 = proGuardConfigParserJJCalls.next;
                                break;
                            case 1:
                                this.jj_3R_15();
                                proGuardConfigParserJJCalls1 = proGuardConfigParserJJCalls.next;
                                break;
                            case 2:
                                this.jj_3R_5();
                                proGuardConfigParserJJCalls1 = proGuardConfigParserJJCalls.next;
                                break;
                            case 3:
                                this.jj_3R_33();
                                proGuardConfigParserJJCalls1 = proGuardConfigParserJJCalls.next;
                                break;
                            case 4:
                                this.jj_3R_26();
                                proGuardConfigParserJJCalls1 = proGuardConfigParserJJCalls.next;
                                break;
                            case 5:
                                this.jj_3R_9();
                                proGuardConfigParserJJCalls1 = proGuardConfigParserJJCalls.next;
                                break;
                            default:
                                proGuardConfigParserJJCalls1 = proGuardConfigParserJJCalls.next;
                        }
                    } else {
                        proGuardConfigParserJJCalls1 = proGuardConfigParserJJCalls.next;
                    }

                    proGuardConfigParserJJCalls = proGuardConfigParserJJCalls1;
                    if (proGuardConfigParserJJCalls == null) {
                        break;
                    }

                    index2 = proGuardConfigParserJJCalls.gen;
                }
            } catch (ProGuardConfigParserLookaheadSuccess proGuardConfigParserLookaheadSuccess) {}

            index2 = ++index;
        }

        this.jj_rescan = false;
    }

    public final void OptimizationsOption() throws ProGuardConfigParseException {
        ASTOptimizationsOption optimizationsOption = new ASTOptimizationsOption();
        boolean flag = true;
        this.jjtree.openNodeScope(optimizationsOption);

        try {
            ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(OPT_OPTIMIZATIONS);
            this.lastOptionKind = 76;
            this.Quote122Clause();
            ProGuardConfigToken proGuardConfigToken1 = this.jj_nt;

            while (true) {
                switch (proGuardConfigToken1.s) {
                    case 12:
                        this.jj_consume_token(COMMA);
                        this.Quote122Clause();
                        proGuardConfigToken1 = this.jj_nt;
                        break;
                    default:
                        this.jj_la1[14] = this.jj_gen;
                        this.jjtree.closeNodeScope(optimizationsOption);
                        flag = false;
                        optimizationsOption.setLineNumber(proGuardConfigToken.c);
                        return;
                }
            }
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ProGuardConfigParseException) {
                throw (ProGuardConfigParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(optimizationsOption);
            }
        }
    }

    public final void RenameSourceFileAttributeOption() throws ProGuardConfigParseException {
        ASTRenameSourceFileAttributeOption renameSourceFileAttributeOption = new ASTRenameSourceFileAttributeOption();
        boolean flag = true;
        this.jjtree.openNodeScope(renameSourceFileAttributeOption);

        try {
            ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(OPT_RENAMESOURCEFILEATTRIBUTE);
            this.lastOptionKind = 107;
            switch (this.jj_nt.s) {
                case 122:
                    this.Quote122Clause();
                    break;
                default:
                    this.jj_la1[23] = this.jj_gen;
            }

            this.jjtree.closeNodeScope(renameSourceFileAttributeOption);
            flag = false;
            renameSourceFileAttributeOption.setLineNumber(proGuardConfigToken.c);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ProGuardConfigParseException) {
                throw (ProGuardConfigParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(renameSourceFileAttributeOption);
            }
        }
    }

    public final void AssumeValuesOption() throws ProGuardConfigParseException {
        ASTAssumeValuesOption assumeValuesOption = new ASTAssumeValuesOption();
        boolean flag = true;
        this.jjtree.openNodeScope(assumeValuesOption);

        try {
            ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(OPT_ASSUMEVALUES);
            this.lastOptionKind = 72;
            this.LbraceClause();
            this.jjtree.closeNodeScope(assumeValuesOption);
            flag = false;
            assumeValuesOption.setLineNumber(proGuardConfigToken.c);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ProGuardConfigParseException) {
                throw (ProGuardConfigParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(assumeValuesOption);
            }
        }
    }

    public final void OptimizationPassesOption() throws ProGuardConfigParseException {
        ASTOptimizationPassesOption optimizationPassesOption = new ASTOptimizationPassesOption();
        boolean flag = true;
        this.jjtree.openNodeScope(optimizationPassesOption);

        try {
            ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(OPT_OPTIMIZATIONPASSES);
            this.lastOptionKind = 94;
            this.IntegerClause();
            this.jjtree.closeNodeScope(optimizationPassesOption);
            flag = false;
            optimizationPassesOption.setLineNumber(proGuardConfigToken.c);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ProGuardConfigParseException) {
                throw (ProGuardConfigParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(optimizationPassesOption);
            }
        }
    }

    public final void KeepParameterNamesOption() throws ProGuardConfigParseException {
        ASTKeepParameterNamesOption keepParameterNamesOption = new ASTKeepParameterNamesOption();
        boolean flag = true;
        this.jjtree.openNodeScope(keepParameterNamesOption);

        try {
            ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(OPT_KEEPPARAMETERNAMES);
            this.lastOptionKind = 93;
            this.jjtree.closeNodeScope(keepParameterNamesOption);
            flag = false;
            keepParameterNamesOption.setLineNumber(proGuardConfigToken.c);
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(keepParameterNamesOption);
            }
        }
    }

    public ProGuardConfigParseException generateParseException() {
        this.jj_expentries.clear();
        boolean[] array = new boolean[130];
        if (this.jj_kind >= 0) {
            array[this.jj_kind] = true;
            this.jj_kind = -1;
        }

        int index = 0;
        int bi = index;

        for (byte bj = 71; bi < bj; bj = 71) {
            if (this.jj_la1[index] == this.jj_gen) {
                int index2 = 0;
                bi = index2;

                for (byte bg = 32; bi < bg; bg = 32) {
                    if ((jj_la1_0[index] & 1 << index2) != 0) {
                        array[index2] = true;
                    }

                    if ((jj_la1_1[index] & 1 << index2) != 0) {
                        array[32 + index2] = true;
                    }

                    int[] be;
                    if ((jj_la1_2[index] & 1 << index2) != 0) {
                        array[64 + index2] = true;
                        be = jj_la1_3;
                    } else {
                        be = jj_la1_3;
                    }

                    int[] bf;
                    if ((be[index] & 1 << index2) != 0) {
                        array[96 + index2] = true;
                        bf = jj_la1_4;
                    } else {
                        bf = jj_la1_4;
                    }

                    if ((bf[index] & 1 << index2) != 0) {
                        array[128 + index2] = true;
                    }

                    bi = ++index2;
                }
            }

            bi = ++index;
        }

        index = 0;
        bi = 0;

        for (short bh = 130; bi < bh; bh = 130) {
            if (array[index]) {
                this.jj_expentry = new int[1];
                this.jj_expentry[0] = index;
                this.jj_expentries.add(this.jj_expentry);
            }

            bi = ++index;
        }

        this.jj_endpos = 0;
        this.jj_rescan_token();
        this.jj_add_error_token(0, 0);
        int[][] bc = new int[this.jj_expentries.size()][];
        int bd = 0;
        bi = 0;

        for (List list1 = this.jj_expentries; bi < list1.size(); list1 = this.jj_expentries) {
            bc[bd] = (int[]) this.jj_expentries.get(bd);
            bi = ++bd;
        }

        return new ProGuardConfigParseException(this.token, bc, ProGuardConfigConstants.TOKEN_IMAGE);
    }

    public final void ForceProcessingOption() throws ProGuardConfigParseException {
        ASTForceProcessingOption forceProcessingOption = new ASTForceProcessingOption();
        boolean flag = true;
        this.jjtree.openNodeScope(forceProcessingOption);

        try {
            ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(OPT_FORCEPROCESSING);
            this.lastOptionKind = 84;
            this.jjtree.closeNodeScope(forceProcessingOption);
            flag = false;
            forceProcessingOption.setLineNumber(proGuardConfigToken.c);
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(forceProcessingOption);
            }
        }
    }

    public final void MemberModifier() throws ProGuardConfigParseException {
        ASTMemberModifier publicClause2 = new ASTMemberModifier();
        boolean flag = true;
        this.jjtree.openNodeScope(publicClause2);

        try {
            switch (this.jj_nt.s) {
                case 16:
                    this.BangClause();
                    break;
                default:
                    this.jj_la1[69] = this.jj_gen;
            }

            switch (this.jj_nt.s) {
                case 28:
                    ProGuardConfigToken proGuardConfigToken13 = this.jj_consume_token(ENUM);
                    this.jjtree.closeNodeScope(publicClause2);
                    flag = false;
                    publicClause2.setValue(proGuardConfigToken13.M);
                    break;
                case 29:
                case 30:
                case 31:
                case 36:
                case 39:
                case 40:
                case 41:
                case 44:
                case 45:
                case 46:
                case 47:
                case 49:
                case 51:
                case 53:
                case 55:
                case 56:
                case 57:
                case 58:
                case 59:
                case 60:
                case 61:
                case 62:
                case 63:
                case 64:
                case 65:
                case 66:
                case 67:
                default:
                    this.jj_la1[70] = this.jj_gen;
                    this.jj_consume_token(-1);
                    throw new ProGuardConfigParseException();
                case 32:
                    ProGuardConfigToken proGuardConfigToken12 = this.jj_consume_token(FINAL);
                    this.jjtree.closeNodeScope(publicClause2);
                    flag = false;
                    publicClause2.setValue(proGuardConfigToken12.M);
                    break;
                case 33:
                    ProGuardConfigToken proGuardConfigToken11 = this.jj_consume_token(PUBLIC);
                    this.jjtree.closeNodeScope(publicClause2);
                    flag = false;
                    publicClause2.setValue(proGuardConfigToken11.M);
                    break;
                case 34:
                    ProGuardConfigToken proGuardConfigToken10 = this.jj_consume_token(STATIC);
                    this.jjtree.closeNodeScope(publicClause2);
                    flag = false;
                    publicClause2.setValue(proGuardConfigToken10.M);
                    break;
                case 35:
                    ProGuardConfigToken proGuardConfigToken9 = this.jj_consume_token(NATIVE);
                    this.jjtree.closeNodeScope(publicClause2);
                    flag = false;
                    publicClause2.setValue(proGuardConfigToken9.M);
                    break;
                case 37:
                    ProGuardConfigToken proGuardConfigToken8 = this.jj_consume_token(BRIDGE);
                    this.jjtree.closeNodeScope(publicClause2);
                    flag = false;
                    publicClause2.setValue(proGuardConfigToken8.M);
                    break;
                case 38:
                    ProGuardConfigToken proGuardConfigToken7 = this.jj_consume_token(PRIVATE);
                    this.jjtree.closeNodeScope(publicClause2);
                    flag = false;
                    publicClause2.setValue(proGuardConfigToken7.M);
                    break;
                case 42:
                    ProGuardConfigToken proGuardConfigToken6 = this.jj_consume_token(VOLATILE);
                    this.jjtree.closeNodeScope(publicClause2);
                    flag = false;
                    publicClause2.setValue(proGuardConfigToken6.M);
                    break;
                case 43:
                    ProGuardConfigToken proGuardConfigToken5 = this.jj_consume_token(STRICTFP);
                    this.jjtree.closeNodeScope(publicClause2);
                    flag = false;
                    publicClause2.setValue(proGuardConfigToken5.M);
                    break;
                case 48:
                    ProGuardConfigToken proGuardConfigToken4 = this.jj_consume_token(PROTECTED);
                    this.jjtree.closeNodeScope(publicClause2);
                    flag = false;
                    publicClause2.setValue(proGuardConfigToken4.M);
                    break;
                case 50:
                    ProGuardConfigToken proGuardConfigToken3 = this.jj_consume_token(ABSTRACT);
                    this.jjtree.closeNodeScope(publicClause2);
                    flag = false;
                    publicClause2.setValue(proGuardConfigToken3.M);
                    break;
                case 52:
                    ProGuardConfigToken proGuardConfigToken2 = this.jj_consume_token(TRANSIENT);
                    this.jjtree.closeNodeScope(publicClause2);
                    flag = false;
                    publicClause2.setValue(proGuardConfigToken2.M);
                    break;
                case 54:
                    ProGuardConfigToken proGuardConfigToken1 = this.jj_consume_token(SYNTHETIC);
                    this.jjtree.closeNodeScope(publicClause2);
                    flag = false;
                    publicClause2.setValue(proGuardConfigToken1.M);
                    break;
                case 68:
                    ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(SYNCHRONIZED);
                    this.jjtree.closeNodeScope(publicClause2);
                    flag = false;
                    publicClause2.setValue(proGuardConfigToken.M);
            }
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ProGuardConfigParseException) {
                throw (ProGuardConfigParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(publicClause2);
            }
        }
    }

    public final void KeepAttributesOption() throws ProGuardConfigParseException {
        ASTKeepAttributesOption keepAttributesOption = new ASTKeepAttributesOption();
        boolean flag = true;
        this.jjtree.openNodeScope(keepAttributesOption);

        try {
            ProGuardConfigToken proGuardConfigToken;
            ProGuardConfigTreeState proGuardConfigTreeState;
            proGuardConfigToken = this.jj_consume_token(OPT_KEEPATTRIBUTES);
            this.lastOptionKind = 80;
            label83:
            switch (this.jj_nt.s) {
                case 16:
                case 125:
                case 126:
                    this.AttributeName();
                    ProGuardConfigToken proGuardConfigToken1 = this.jj_nt;

                    while (true) {
                        switch (proGuardConfigToken1.s) {
                            case 12:
                                this.jj_consume_token(COMMA);
                                this.AttributeName();
                                proGuardConfigToken1 = this.jj_nt;
                                break;
                            default:
                                this.jj_la1[21] = this.jj_gen;
                                proGuardConfigTreeState = this.jjtree;
                                break label83;
                        }
                    }
                default:
                    this.jj_la1[22] = this.jj_gen;
                    proGuardConfigTreeState = this.jjtree;
            }

            proGuardConfigTreeState.closeNodeScope(keepAttributesOption);
            flag = false;
            keepAttributesOption.setLineNumber(proGuardConfigToken.c);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ProGuardConfigParseException) {
                throw (ProGuardConfigParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(keepAttributesOption);
            }
        }
    }

    public final void MemberSpecification() throws ProGuardConfigParseException {
        ASTMemberSpecification production6 = new ASTMemberSpecification();
        boolean flag = true;
        this.jjtree.openNodeScope(production6);
        try {
            switch (this.jj_nt.s) {
                case 14: {
                    this.AtClause();
                    break;
                }
                default: {
                    this.jj_la1[47] = this.jj_gen;
                }
            }
            block13:
            while (true) {
                switch (this.jj_nt.s) {
                    case 16:
                    case 28:
                    case 32:
                    case 33:
                    case 34:
                    case 35:
                    case 37:
                    case 38:
                    case 42:
                    case 43:
                    case 48:
                    case 50:
                    case 52:
                    case 54:
                    case 68: {
                        break;
                    }
                    default: {
                        this.jj_la1[48] = this.jj_gen;
                        break block13;
                    }
                }
                this.MemberModifier();
            }
            if (this.jj_2_5()) {
                this.MethodSpecification();
            } else if (this.jj_2_3()) {
                this.AnyMemberWildcard();
            } else {
                switch (this.jj_nt.s) {
                    case 18:
                    case 19:
                    case 24:
                    case 26:
                    case 44:
                    case 125:
                    case 126:
                    case 127: {
                        this.FieldSpecification();
                        break;
                    }
                    default: {
                        this.jj_la1[49] = this.jj_gen;
                        this.jj_consume_token(-1);
                        throw new ProGuardConfigParseException();
                    }
                }
            }
            this.jj_consume_token(13);
            this.jjtree.closeNodeScope(production6);
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (throwable instanceof ProGuardConfigParseException) {
                    throw (ProGuardConfigParseException) throwable;
                }
                throw (Error) throwable;
            } catch (Throwable throwable2) {
                if (flag) {
                    this.jjtree.closeNodeScope(production6);
                }
                throw throwable2;
            }
        }
    }

    public final void AllowShrinkingClause() throws ProGuardConfigParseException {
        ASTAllowShrinkingClause allowShrinkingClause = new ASTAllowShrinkingClause();
        boolean flag = true;
        this.jjtree.openNodeScope(allowShrinkingClause);

        try {
            switch (this.jj_nt.s) {
                case 63:
                    ProGuardConfigToken proGuardConfigToken4 = this.jj_consume_token(INCLUDECODE);
                    this.jjtree.closeNodeScope(allowShrinkingClause);
                    flag = false;
                    allowShrinkingClause.setValue(proGuardConfigToken4.M);
                    break;
                case 75:
                    ProGuardConfigToken proGuardConfigToken3 = this.jj_consume_token(ALLOWSHRINKING);
                    this.jjtree.closeNodeScope(allowShrinkingClause);
                    flag = false;
                    allowShrinkingClause.setValue(proGuardConfigToken3.M);
                    break;
                case 82:
                    ProGuardConfigToken proGuardConfigToken2 = this.jj_consume_token(ALLOWOBFUSCATION);
                    this.jjtree.closeNodeScope(allowShrinkingClause);
                    flag = false;
                    allowShrinkingClause.setValue(proGuardConfigToken2.M);
                    break;
                case 85:
                    ProGuardConfigToken proGuardConfigToken1 = this.jj_consume_token(ALLOWOPTIMIZATION);
                    this.jjtree.closeNodeScope(allowShrinkingClause);
                    flag = false;
                    allowShrinkingClause.setValue(proGuardConfigToken1.M);
                    break;
                case 104:
                    ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(INCLUDEDESCRIPTORCLASSES);
                    this.jjtree.closeNodeScope(allowShrinkingClause);
                    flag = false;
                    allowShrinkingClause.setValue(proGuardConfigToken.M);
                    break;
                default:
                    this.jj_la1[6] = this.jj_gen;
                    this.jj_consume_token(-1);
                    throw new ProGuardConfigParseException();
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(allowShrinkingClause);
            }
        }
    }

    public final void FileFilterList() throws ProGuardConfigParseException {
        ASTFileFilterList production7 = new ASTFileFilterList();
        boolean flag = true;
        this.jjtree.openNodeScope(production7);
        try {
            this.Quote122Clause();
            ProGuardConfigToken proGuardConfigToken = this.jj_nt;
            block7:
            while (true) {
                switch (proGuardConfigToken.s) {
                    case 12: {
                        break;
                    }
                    default: {
                        this.jj_la1[41] = this.jj_gen;
                        break block7;
                    }
                }
                this.jj_consume_token(12);
                this.Quote122Clause();
                proGuardConfigToken = this.jj_nt;
            }
            this.jjtree.closeNodeScope(production7);
            return;
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (!(throwable instanceof ProGuardConfigParseException)) throw (Error) throwable;
                throw (ProGuardConfigParseException) throwable;
            } catch (Throwable throwable2) {
                if (!flag) throw throwable2;
                this.jjtree.closeNodeScope(production7);
                throw throwable2;
            }
        }
    }

    public final void AddConfigurationDebuggingOption() throws ProGuardConfigParseException {
        ASTAddConfigurationDebuggingOption addConfigurationDebuggingOption = new ASTAddConfigurationDebuggingOption();
        boolean flag = true;
        this.jjtree.openNodeScope(addConfigurationDebuggingOption);

        try {
            ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(OPT_ADDCONFIGURATIONDEBUGGING);
            this.lastOptionKind = 106;
            this.jjtree.closeNodeScope(addConfigurationDebuggingOption);
            flag = false;
            addConfigurationDebuggingOption.setLineNumber(proGuardConfigToken.c);
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(addConfigurationDebuggingOption);
            }
        }
    }

    public final void SkipNonPublicLibraryClassesOption() throws ProGuardConfigParseException {
        ASTSkipNonPublicLibraryClassesOption skipNonPublicLibraryClassesOption = new ASTSkipNonPublicLibraryClassesOption();
        boolean flag = true;
        this.jjtree.openNodeScope(skipNonPublicLibraryClassesOption);

        try {
            ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(OPT_SKIPNONPUBLICLIBRARYCLASSES);
            this.lastOptionKind = 115;
            this.jjtree.closeNodeScope(skipNonPublicLibraryClassesOption);
            flag = false;
            skipNonPublicLibraryClassesOption.setLineNumber(proGuardConfigToken.c);
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(skipNonPublicLibraryClassesOption);
            }
        }
    }

    public final void InterfaceClause() throws ProGuardConfigParseException {
        ASTInterfaceClause interfaceClause = new ASTInterfaceClause();
        boolean flag = true;
        this.jjtree.openNodeScope(interfaceClause);

        try {
            switch (this.jj_nt.s) {
                case 16:
                    this.BangClause();
                    break;
                default:
                    this.jj_la1[65] = this.jj_gen;
            }

            switch (this.jj_nt.s) {
                case 28:
                    ProGuardConfigToken proGuardConfigToken3 = this.jj_consume_token(ENUM);
                    this.jjtree.closeNodeScope(interfaceClause);
                    flag = false;
                    interfaceClause.setValue(proGuardConfigToken3.M);
                    break;
                case 31:
                    ProGuardConfigToken proGuardConfigToken2 = this.jj_consume_token(31);
                    this.jjtree.closeNodeScope(interfaceClause);
                    flag = false;
                    interfaceClause.setValue(proGuardConfigToken2.M);
                    break;
                case 53:
                    ProGuardConfigToken proGuardConfigToken1 = this.jj_consume_token(INTERFACE);
                    this.jjtree.closeNodeScope(interfaceClause);
                    flag = false;
                    interfaceClause.setValue(proGuardConfigToken1.M);
                    break;
                case 59:
                    ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(INTERFACE_59);
                    this.jjtree.closeNodeScope(interfaceClause);
                    flag = false;
                    interfaceClause.setValue(proGuardConfigToken.M);
                    break;
                default:
                    this.jj_la1[66] = this.jj_gen;
                    this.jj_consume_token(-1);
                    throw new ProGuardConfigParseException();
            }
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ProGuardConfigParseException) {
                throw (ProGuardConfigParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(interfaceClause);
            }
        }
    }

    public final void IfOption() throws ProGuardConfigParseException {
        ASTIfOption ifOption = new ASTIfOption();
        boolean flag = true;
        this.jjtree.openNodeScope(ifOption);

        try {
            ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(OPT_IF);
            this.lastOptionKind = 25;
            this.LbraceClause();
            this.jjtree.closeNodeScope(ifOption);
            flag = false;
            ifOption.setLineNumber(proGuardConfigToken.c);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ProGuardConfigParseException) {
                throw (ProGuardConfigParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(ifOption);
            }
        }
    }

    public final void MicroEditionOption() throws ProGuardConfigParseException {
        ASTMicroEditionOption microEditionOption = new ASTMicroEditionOption();
        boolean flag = true;
        this.jjtree.openNodeScope(microEditionOption);

        try {
            ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(OPT_MICROEDITION);
            this.lastOptionKind = 70;
            this.jjtree.closeNodeScope(microEditionOption);
            flag = false;
            microEditionOption.setLineNumber(proGuardConfigToken.c);
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(microEditionOption);
            }
        }
    }

    public final void WhyAreYouKeepingOption() throws ProGuardConfigParseException {
        ASTWhyAreYouKeepingOption whyAreYouKeepingOption = new ASTWhyAreYouKeepingOption();
        boolean flag = true;
        this.jjtree.openNodeScope(whyAreYouKeepingOption);

        try {
            ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(OPT_WHYAREYOUKEEPING);
            this.lastOptionKind = 89;
            this.LbraceClause();
            this.jjtree.closeNodeScope(whyAreYouKeepingOption);
            flag = false;
            whyAreYouKeepingOption.setLineNumber(proGuardConfigToken.c);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ProGuardConfigParseException) {
                throw (ProGuardConfigParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(whyAreYouKeepingOption);
            }
        }
    }

    public final void ProGuardConfigRoot() throws ProGuardConfigParseException {
        ASTProGuardConfigRoot production8 = new ASTProGuardConfigRoot();
        boolean flag = true;
        this.jjtree.openNodeScope(production8);
        try {
            switch (this.jj_nt.s) {
                case 46: {
                    this.IncludeOption();
                    break;
                }
                case 41: {
                    this.InJarsOption();
                    break;
                }
                case 47: {
                    this.OutJarsOption();
                    break;
                }
                case 67: {
                    this.LibraryJarsOption();
                    break;
                }
                case 78: {
                    this.BaseDirectoryOption();
                    break;
                }
                case 115: {
                    this.SkipNonPublicLibraryClassesOption();
                    break;
                }
                case 119: {
                    this.DontSkipNonPublicLibraryClassesOption();
                    break;
                }
                case 120: {
                    this.DontSkipNonPublicLibraryClassMembersOption();
                    break;
                }
                case 83: {
                    this.KeepDirectoriesOption();
                    break;
                }
                case 40: {
                    this.TargetOption();
                    break;
                }
                case 84: {
                    this.ForceProcessingOption();
                    break;
                }
                case 25: {
                    this.IfOption();
                    break;
                }
                case 30: {
                    this.KeepOption();
                    break;
                }
                case 86: {
                    this.KeepClassMembersOption();
                    break;
                }
                case 101: {
                    this.KeepClassesWithMembersOption();
                    break;
                }
                case 61: {
                    this.KeepNamesOption();
                    break;
                }
                case 98: {
                    this.KeepClassMemberNamesOption();
                    break;
                }
                case 112: {
                    this.KeepClassesWithMemberNamesOption();
                    break;
                }
                case 64: {
                    this.PrintSeedsOption();
                    break;
                }
                case 65: {
                    this.DontShrinkOption();
                    break;
                }
                case 66: {
                    this.PrintUsageOption();
                    break;
                }
                case 89: {
                    this.WhyAreYouKeepingOption();
                    break;
                }
                case 73: {
                    this.DontOptimizeOption();
                    break;
                }
                case 76: {
                    this.OptimizationsOption();
                    break;
                }
                case 94: {
                    this.OptimizationPassesOption();
                    break;
                }
                case 96: {
                    this.AssumeNoSideEffectsOption();
                    break;
                }
                case 103: {
                    this.AllowAccessModificationOption();
                    break;
                }
                case 116: {
                    this.MergeInterfacesAggressivelyOption();
                    break;
                }
                case 79: {
                    this.DontObfuscateOption();
                    break;
                }
                case 69: {
                    this.ApplyMappingOption();
                    break;
                }
                case 71: {
                    this.PrintMappingOption();
                    break;
                }
                case 99: {
                    this.ObfuscationDictionaryOption();
                    break;
                }
                case 113: {
                    this.ClassObfuscationDictionaryOption();
                    break;
                }
                case 118: {
                    this.PackageObfuscationDictionaryOption();
                    break;
                }
                case 97: {
                    this.OverloadAggressivelyOption();
                    break;
                }
                case 109: {
                    this.UseUniqueClassMemberNamesOption();
                    break;
                }
                case 111: {
                    this.DontusemixedcaseclassnamesOption();
                    break;
                }
                case 87: {
                    this.KeepPackageNamesOption();
                    break;
                }
                case 102: {
                    this.FlattenPackageHierarchyOption();
                    break;
                }
                case 88: {
                    this.RepackageClassesOption();
                    break;
                }
                case 80: {
                    this.KeepAttributesOption();
                    break;
                }
                case 93: {
                    this.KeepParameterNamesOption();
                    break;
                }
                case 107: {
                    this.RenameSourceFileAttributeOption();
                    break;
                }
                case 90: {
                    this.AdaptClassStringsOption();
                    break;
                }
                case 100: {
                    this.AdaptResourceFilenamesOption();
                    break;
                }
                case 108: {
                    this.AdaptResourceFileContentsOption();
                    break;
                }
                case 77: {
                    this.DontPreverifyOption();
                    break;
                }
                case 70: {
                    this.MicroEditionOption();
                    break;
                }
                case 51: {
                    this.AndroidOption();
                    break;
                }
                case 45: {
                    this.VerboseOption();
                    break;
                }
                case 57: {
                    this.DontNoteOption();
                    break;
                }
                case 58: {
                    this.DontWarnOption();
                    break;
                }
                case 81: {
                    this.IgnoreWarningsOption();
                    break;
                }
                case 92: {
                    this.PrintConfigurationOption();
                    break;
                }
                case 106: {
                    this.AddConfigurationDebuggingOption();
                    break;
                }
                case 110: {
                    this.AssumeNoEscapingParametersOption();
                    break;
                }
                case 117: {
                    this.AssumeNoExternalReturnValuesOption();
                    break;
                }
                case 114: {
                    this.AssumeNoExternalSideEffectsOption();
                    break;
                }
                case 72: {
                    this.AssumeValuesOption();
                    break;
                }
                case 95: {
                    this.AdaptKotlinMetadataOption();
                    break;
                }
                case 55: {
                    this.KeepCodeOption();
                    break;
                }
                case 74: {
                    this.DontCompressOption();
                    break;
                }
                case 56: {
                    this.ZipAlignOption();
                    break;
                }
                case 91: {
                    this.KeepKotlinMetadataOption();
                    break;
                }
                case 105: {
                    this.DontProcessKotlinMetadataOption();
                    break;
                }
                case 29: {
                    this.DumpOption();
                    break;
                }
                default: {
                    this.jj_la1[2] = this.jj_gen;
                    this.jj_consume_token(-1);
                    throw new ProGuardConfigParseException();
                }
            }
            this.jjtree.closeNodeScope(production8);
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (throwable instanceof ProGuardConfigParseException) {
                    throw (ProGuardConfigParseException) throwable;
                }
                throw (Error) throwable;
            } catch (Throwable throwable2) {
                if (flag) {
                    this.jjtree.closeNodeScope(production8);
                }
                throw throwable2;
            }
        }
    }

    public final void FieldsClause() throws ProGuardConfigParseException {
        ASTFieldsClause fieldsClause = new ASTFieldsClause();
        this.jjtree.openNodeScope(fieldsClause);

        try {
            this.jj_consume_token(FIELDS);
        } finally {
            this.jjtree.closeNodeScope(fieldsClause);
        }
    }

    public final void ObfuscationDictionaryOption() throws ProGuardConfigParseException {
        ASTObfuscationDictionaryOption obfuscationDictionaryOption = new ASTObfuscationDictionaryOption();
        boolean flag = true;
        this.jjtree.openNodeScope(obfuscationDictionaryOption);

        try {
            ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(OPT_OBFUSCATIONDICTIONARY);
            this.lastOptionKind = 99;
            this.Quote122Clause();
            this.jjtree.closeNodeScope(obfuscationDictionaryOption);
            flag = false;
            obfuscationDictionaryOption.setLineNumber(proGuardConfigToken.c);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ProGuardConfigParseException) {
                throw (ProGuardConfigParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(obfuscationDictionaryOption);
            }
        }
    }

    public final void DontusemixedcaseclassnamesOption() throws ProGuardConfigParseException {
        ASTDontusemixedcaseclassnamesOption dontusemixedcaseclassnamesOption = new ASTDontusemixedcaseclassnamesOption();
        boolean flag = true;
        this.jjtree.openNodeScope(dontusemixedcaseclassnamesOption);

        try {
            ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(OPT_DONTUSEMIXEDCASECLASSNAMES);
            this.lastOptionKind = 111;
            this.jjtree.closeNodeScope(dontusemixedcaseclassnamesOption);
            flag = false;
            dontusemixedcaseclassnamesOption.setLineNumber(proGuardConfigToken.c);
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(dontusemixedcaseclassnamesOption);
            }
        }
    }

    public final void AnyMemberWildcard() throws ProGuardConfigParseException {
        ASTAnyMemberWildcard starClause3 = new ASTAnyMemberWildcard();
        this.jjtree.openNodeScope(starClause3);

        try {
            this.jj_consume_token(STAR);
        } finally {
            this.jjtree.closeNodeScope(starClause3);
        }
    }

    public final void FilterSpecification() throws ProGuardConfigParseException {
        ASTFilterSpecification lparenClause2 = new ASTFilterSpecification();
        boolean flag = true;
        this.jjtree.openNodeScope(lparenClause2);
        try {
            this.jj_consume_token(20);
            if (this.jj_2_1()) {
                this.ArchiveFilterList();
            }
            this.FileFilterList();
            this.jj_consume_token(21);
            this.jjtree.closeNodeScope(lparenClause2);
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (throwable instanceof ProGuardConfigParseException) {
                    throw (ProGuardConfigParseException) throwable;
                }
                throw (Error) throwable;
            } catch (Throwable throwable2) {
                if (flag) {
                    this.jjtree.closeNodeScope(lparenClause2);
                }
                throw throwable2;
            }
        }
    }

    public boolean jj_3R_32() {
        ProGuardConfigToken proGuardConfigToken = this.jj_scanpos;
        if (this.jj_3R_6()) {
            this.jj_scanpos = proGuardConfigToken;
            if (this.jj_3R_21()) {
                this.jj_scanpos = proGuardConfigToken;
                if (this.jj_3R_11()) {
                    this.jj_scanpos = proGuardConfigToken;
                    if (this.jj_3R_34()) {
                        this.jj_scanpos = proGuardConfigToken;
                        if (this.jj_3R_18()) {
                            this.jj_scanpos = proGuardConfigToken;
                            if (this.jj_3R_16()) {
                                this.jj_scanpos = proGuardConfigToken;
                                if (this.jj_3R_19()) {
                                    return true;
                                }
                            }
                        }
                    }
                }
            }
        }

        return false;
    }

    public boolean jj_3R_33() {
        return this.jj_scan_token(STAR) ? true : this.jj_scan_token(SEMICOLON);
    }

    public final void LbraceClause() throws ProGuardConfigParseException {
        ASTLbraceClause lbraceClause = new ASTLbraceClause();
        boolean flag = true;
        this.jjtree.openNodeScope(lbraceClause);
        try {
            ProGuardConfigParser proGuardConfigParser;
            block23:
            {
                block22:
                {
                    switch (this.jj_nt.s) {
                        case 14: {
                            this.AtClause();
                            break;
                        }
                        default: {
                            this.jj_la1[42] = this.jj_gen;
                            break block22;
                        }
                    }
                    proGuardConfigParser = this;
                    break block23;
                }
                proGuardConfigParser = this;
            }
            while (proGuardConfigParser.jj_2_4()) {
                this.ClassBlockModifier();
                proGuardConfigParser = this;
            }
            this.InterfaceClause();
            this.ClassNamePatternList();
            switch (this.jj_nt.s) {
                case 39: {
                    this.ExtendsClause();
                    break;
                }
                default: {
                    this.jj_la1[43] = this.jj_gen;
                }
            }
            switch (this.jj_nt.s) {
                case 60: {
                    this.ImplementsClause();
                    break;
                }
                default: {
                    this.jj_la1[44] = this.jj_gen;
                }
            }
            switch (this.jj_nt.s) {
                case 22: {
                    this.jj_consume_token(22);
                    ProGuardConfigToken proGuardConfigToken = this.jj_nt;
                    block20:
                    while (true) {
                        switch (proGuardConfigToken.s) {
                            case 14:
                            case 16:
                            case 18:
                            case 19:
                            case 24:
                            case 26:
                            case 28:
                            case 32:
                            case 33:
                            case 34:
                            case 35:
                            case 36:
                            case 37:
                            case 38:
                            case 42:
                            case 43:
                            case 44:
                            case 48:
                            case 49:
                            case 50:
                            case 52:
                            case 54:
                            case 68:
                            case 125:
                            case 126:
                            case 127: {
                                break;
                            }
                            default: {
                                this.jj_la1[45] = this.jj_gen;
                                break block20;
                            }
                        }
                        this.MemberSpecification();
                        proGuardConfigToken = this.jj_nt;
                    }
                    this.jj_consume_token(23);
                    break;
                }
                default: {
                    this.jj_la1[46] = this.jj_gen;
                }
            }
            this.jjtree.closeNodeScope(lbraceClause);
            return;
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (!(throwable instanceof ProGuardConfigParseException)) throw (Error) throwable;
                throw (ProGuardConfigParseException) throwable;
            } catch (Throwable throwable2) {
                if (!flag) throw throwable2;
                this.jjtree.closeNodeScope(lbraceClause);
                throw throwable2;
            }
        }
    }

    public boolean jj_3R_34() {
        return this.jj_scan_token(TRIPLE_STAR);
    }

    public final void IgnoreWarningsOption() throws ProGuardConfigParseException {
        ASTIgnoreWarningsOption ignoreWarningsOption = new ASTIgnoreWarningsOption();
        boolean flag = true;
        this.jjtree.openNodeScope(ignoreWarningsOption);

        try {
            ProGuardConfigToken proGuardConfigToken = this.jj_consume_token(OPT_IGNOREWARNINGS);
            this.lastOptionKind = 81;
            this.jjtree.closeNodeScope(ignoreWarningsOption);
            flag = false;
            ignoreWarningsOption.setLineNumber(proGuardConfigToken.c);
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(ignoreWarningsOption);
            }
        }
    }
}
