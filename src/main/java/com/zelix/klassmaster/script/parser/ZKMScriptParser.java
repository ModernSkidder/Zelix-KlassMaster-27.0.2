package com.zelix.klassmaster.script.parser;

import com.zelix.klassmaster.script.ZKMScriptParserJJCalls;
import com.zelix.klassmaster.script.ZKMScriptParserLookaheadSuccess;
import com.zelix.klassmaster.script.ZKMScriptTreeState;
import com.zelix.klassmaster.script.parser.ast.*;
import com.zelix.klassmaster.util.ZKMStringUtils;

import java.io.Reader;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class ZKMScriptParser implements ZKMScriptTreeConstants, ZKMScriptConstants {
    private static final String ESCAPED_QUOTE = "\"\"";
    public static int[] jj_la1_3;
    public static int[] jj_la1_1;
    public static int[] jj_la1_4;
    public static int[] jj_la1_2;
    public static int[] jj_la1_5;
    public static int[] jj_la1_0;
    public static int[] jj_la1_6;

    static {
        jj_la1_init_0();
        jj_la1_init_1();
        jj_la1_init_2();
        jj_la1_init_3();
        jj_la1_init_4();
        jj_la1_init_5();
        jj_la1_init_6();
    }

    public final int[] jj_la1 = new int[187];
    public final ZKMScriptParserJJCalls[] jj_2_rtns = new ZKMScriptParserJJCalls[28];
    public final ZKMScriptParserLookaheadSuccess jj_ls = new ZKMScriptParserLookaheadSuccess(null);
    public int currentStatementKind;
    public int[] jj_expentry;
    public int jj_la;
    public ZKMScriptToken jj_lastpos;
    public int jj_endpos;
    public ZKMScriptTreeState jjtree = new ZKMScriptTreeState();
    public boolean jj_rescan = false;
    public int jj_gc = 0;
    public List jj_expentries = new ArrayList();
    public int jj_kind = -1;
    public int[] jj_lasttokens = new int[100];
    public ZKMScriptSimpleCharStream jj_input_stream;
    public ZKMScriptTokenManager token_source;
    public ZKMScriptToken token;
    public ZKMScriptToken jj_nt;
    public int jj_gen;
    private ZKMScriptToken jj_scanpos;

    public ZKMScriptParser(Reader reader1) {
        this.jj_input_stream = new ZKMScriptSimpleCharStream(reader1);
        this.token_source = new ZKMScriptTokenManager(this.jj_input_stream);
        this.token = new ZKMScriptToken();
        this.token.next = this.jj_nt = this.token_source.getNextToken();
        this.jj_gen = 0;
        int index = 0;
        int bc = 0;

        for (short bd = 187; bc < bd; bd = 187) {
            this.jj_la1[index] = -1;
            bc = ++index;
        }

        for (int i = 0; i < this.jj_2_rtns.length; i++) {
            this.jj_2_rtns[i] = new ZKMScriptParserJJCalls();
        }
    }

    public static void jj_la1_init_4() {
        jj_la1_4 = new int[]{
                0,
                -989527040,
                -989527040,
                4,
                0,
                33562624,
                0,
                0,
                33562624,
                0,
                33562624,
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
                419072489,
                536870930,
                0,
                536870930,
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
                419072489,
                0,
                0,
                32768,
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
                16384,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                4096,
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
                512,
                0
        };
    }

    public static void jj_la1_init_1() {
        jj_la1_1 = new int[]{
                0,
                24720,
                24720,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                12,
                12,
                0,
                0,
                64,
                64,
                64,
                64,
                64,
                64,
                64,
                64,
                64,
                64,
                64,
                64,
                64,
                64,
                64,
                -1289884240,
                64,
                64,
                0,
                64,
                0,
                0,
                64,
                0,
                64,
                64,
                0,
                64,
                0,
                0,
                64,
                0,
                64,
                64,
                64,
                64,
                0,
                64,
                0,
                0,
                64,
                0,
                0,
                64,
                0,
                0,
                64,
                0,
                0,
                64,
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
                6176,
                0,
                64,
                0,
                0,
                236192000,
                -1323700832,
                -1084363360,
                0,
                -1323700816,
                0,
                0,
                0,
                16777216,
                33816832,
                0,
                0,
                236192000,
                -1323700832,
                -1082266208,
                -1289884240,
                -1289884240,
                0,
                0,
                0,
                0,
                0,
                0,
                524288,
                33816832,
                33816832,
                236192000,
                -1084363360,
                -1289884240,
                -1084363360,
                0,
                4,
                8,
                236192000,
                -1323700832,
                0,
                0,
                0,
                0,
                0,
                100352,
                536872960,
                -1610610688,
                536872960,
                0,
                536905728,
                536872960,
                537004544,
                536872960,
                536872960,
                268436480,
                268436480,
                268436480,
                0,
                0,
                4,
                8,
                -1323700816,
                0,
                0,
                4,
                8,
                -1323700816,
                0,
                0,
                0,
                4,
                8,
                -1323700816,
                -1323700816,
                0,
                -1323700832,
                -1323700832,
                0,
                0,
                0,
                4,
                8,
                -1323700832,
                -1323700832,
                -1323700832,
                0,
                4,
                8,
                -1323700832,
                -1323700831,
                1073741824,
                -1323700831,
                1073741824,
                0,
                -1323700831,
                2097152,
                -1319506528,
                0,
                4,
                8,
                -1319506528,
                0,
                0,
                -1323700831,
                0,
                0,
                -1323700832,
                131584,
                131584,
                131584
        };
    }

    public static void jj_la1_init_5() {
        jj_la1_5 = new int[]{
                0,
                -328175882,
                -328175882,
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
                1048576,
                0,
                0,
                0,
                921608,
                310411521,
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
                921608,
                310411521,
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
                16777216,
                65536,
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
                -1073706988,
                -1073706988,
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
                2,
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
                520046496,
                16777216,
                0,
                16777216,
                0,
                0,
                0,
                0,
                0,
                8,
                0,
                8,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                8,
                0,
                8,
                2,
                2,
                0,
                520046496,
                0,
                0,
                16384,
                524416,
                0,
                0,
                0,
                8,
                8,
                2,
                8,
                0,
                0,
                0,
                8,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                64,
                0,
                4096,
                8192,
                0,
                64,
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
                2,
                0,
                0,
                0,
                0,
                0,
                2,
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
                536870912,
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
                1
        };
    }

    public static void jj_la1_init_0() {
        jj_la1_0 = new int[]{
                16384,
                0,
                0,
                0,
                1073741824,
                0,
                16842752,
                1073741824,
                0,
                16842752,
                0,
                33554432,
                0,
                0,
                33554432,
                33554432,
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
                444596224,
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
                16384,
                0,
                0,
                16384,
                0,
                0,
                16384,
                0,
                0,
                16384,
                0,
                0,
                16384,
                0,
                16384,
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
                33554432,
                310378496,
                444596224,
                0,
                310378496,
                0,
                0,
                1048576,
                0,
                33554432,
                0,
                0,
                33554432,
                310378496,
                444596224,
                310378496,
                444596224,
                0,
                0,
                1048576,
                1048576,
                0,
                0,
                0,
                0,
                0,
                0,
                444596224,
                444596224,
                444596224,
                33554432,
                0,
                0,
                33554432,
                310378496,
                436207616,
                436207616,
                1048576,
                436207616,
                1048576,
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
                436207616,
                33554432,
                0,
                0,
                310378496,
                67108864,
                33554432,
                0,
                0,
                310378496,
                2097152,
                67108864,
                33554432,
                0,
                0,
                8388608,
                8388608,
                2097152,
                8388608,
                310378496,
                83886080,
                83886080,
                33554432,
                0,
                0,
                8388608,
                0,
                310378496,
                33554432,
                0,
                0,
                8388608,
                444596224,
                0,
                444596224,
                0,
                0,
                444596224,
                0,
                310378496,
                33554432,
                0,
                0,
                8388608,
                1048576,
                436207616,
                8388608,
                2097152,
                131072,
                0,
                0,
                0,
                0
        };
    }

    public static void jj_la1_init_6() {
        jj_la1_6 = new int[]{
                0,
                55787,
                55787,
                0,
                0,
                0,
                262144,
                0,
                0,
                262144,
                0,
                262144,
                0,
                0,
                262144,
                262144,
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
                31719424,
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
                2,
                0,
                0,
                256,
                0,
                0,
                0,
                0,
                1310720,
                1310720,
                16,
                516,
                0,
                262144,
                0,
                0,
                1048576,
                0,
                0,
                0,
                0,
                6291456,
                6291456,
                262144,
                6291456,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                6291456,
                39845888,
                6553600,
                23330816,
                16,
                516,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                6291456,
                31719424,
                6291456,
                0,
                0,
                0,
                0,
                6291456,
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
                73728,
                0,
                0,
                0,
                0,
                0,
                14680064,
                0,
                0,
                0,
                0,
                6291456,
                0,
                0,
                0,
                0,
                0,
                14680064,
                6291456,
                0,
                6291456,
                6291456,
                0,
                0,
                0,
                0,
                0,
                6291456,
                2097152,
                6291456,
                0,
                0,
                0,
                6291456,
                2097152,
                0,
                2097152,
                0,
                0,
                2097152,
                33554432,
                6291456,
                0,
                0,
                0,
                6291456,
                0,
                0,
                2097152,
                0,
                0,
                2097152,
                0,
                0,
                0
        };
    }

    public static void jj_la1_init_2() {
        jj_la1_2 = new int[]{
                0,
                1078165539,
                1078165539,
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
                82519465,
                0,
                0,
                268435456,
                0,
                268435456,
                268435456,
                0,
                268435456,
                0,
                0,
                268435456,
                0,
                268435456,
                268435456,
                0,
                268435456,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                1,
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
                0,
                0,
                0,
                -2145370112,
                0,
                0,
                0,
                0,
                0,
                0,
                4,
                134217728,
                1321240,
                81994913,
                83308473,
                0,
                81994921,
                4,
                134217728,
                0,
                0,
                8921352,
                4,
                134217728,
                1321240,
                81994913,
                83308473,
                82519465,
                82519465,
                0,
                -2145370112,
                0,
                0,
                0,
                0,
                4096,
                8921352,
                8921352,
                1321240,
                83308473,
                82519465,
                83308473,
                0,
                0,
                0,
                1321240,
                81994913,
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
                67108864,
                0,
                67109888,
                67108864,
                0,
                128,
                131072,
                537001984,
                0,
                0,
                0,
                0,
                81994913,
                0,
                0,
                0,
                0,
                81994921,
                0,
                0,
                0,
                0,
                0,
                81994913,
                81994921,
                0,
                79897761,
                81994913,
                0,
                0,
                0,
                0,
                0,
                81994913,
                81994913,
                81994913,
                0,
                0,
                0,
                81994913,
                81994913,
                0,
                81994913,
                0,
                0,
                81994913,
                0,
                81995425,
                0,
                0,
                0,
                81995425,
                0,
                0,
                81994913,
                0,
                0,
                81994913,
                0,
                0,
                0
        };
    }

    public final void AndPackageSpecifier() throws ZKMScriptParseException {
        ASTAndPackageSpecifier andPackageSpecifier = new ASTAndPackageSpecifier();
        boolean flag = true;
        this.jjtree.openNodeScope(andPackageSpecifier);
        try {
            this.ComplexPackageSpecifier();
            ZKMScriptToken zkmScriptToken = this.jj_nt;
            block7:
            while (true) {
                switch (zkmScriptToken.kind) {
                    case 35: {
                        break;
                    }
                    default: {
                        this.jj_la1[148] = this.jj_gen;
                        break block7;
                    }
                }
                this.jj_consume_token(35);
                this.ComplexPackageSpecifier();
                zkmScriptToken = this.jj_nt;
            }
            this.jjtree.closeNodeScope(andPackageSpecifier);
            return;
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (!(throwable instanceof ZKMScriptParseException)) throw (Error) throwable;
                throw (ZKMScriptParseException) throwable;
            } catch (Throwable throwable2) {
                if (!flag) throw throwable2;
                this.jjtree.closeNodeScope(andPackageSpecifier);
                throw throwable2;
            }
        }
    }

    public boolean jj_3_1() {
        return this.jj_scan_token(OR) ? true : this.jj_3R_93();
    }

    public boolean jj_3R_1() {
        return this.jj_3R_75();
    }

    public boolean jj_3R_2() {
        return this.jj_scan_token(RANDOMIZE);
    }

    public final void WildcardType() throws ZKMScriptParseException {
        ASTWildcardType wildcardType = new ASTWildcardType();
        this.jjtree.openNodeScope(wildcardType);

        try {
            this.jj_consume_token(STAR);
        } finally {
            this.jjtree.closeNodeScope(wildcardType);
        }
    }

    public boolean jj_3R_3() {
        return this.jj_scan_token(NAME);
    }

    public boolean jj_2_1() {
        this.jj_la = Integer.MAX_VALUE;
        this.jj_lastpos = this.jj_scanpos = this.token;

        try {
            return !this.jj_3R_57();
        } catch (ZKMScriptParserLookaheadSuccess zkmScriptParserLookaheadSuccess) {} finally {
            this.jj_save(4, Integer.MAX_VALUE);
        }

        return true;
    }

    public boolean jj_3R_4() {
        return this.jj_scan_token(KEEP);
    }

    public boolean jj_3R_5() {
        return this.jj_scan_token(SCRAMBLE) ? true : this.jj_scan_token(DOT);
    }

    public boolean jj_3R_6() {
        ZKMScriptToken zkmScriptToken = this.jj_scanpos;
        if (this.jj_scan_token(BANG)) {
            this.jj_scanpos = zkmScriptToken;
        }

        return this.jj_3R_159();
    }

    public final void DeleteDebugExtensionAttributesParameter() throws ZKMScriptParseException {
        ASTDeleteDebugExtensionAttributesParameter deleteDebugExtensionAttributesParameter = new ASTDeleteDebugExtensionAttributesParameter();
        boolean flag = true;
        this.jjtree.openNodeScope(deleteDebugExtensionAttributesParameter);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(DELETE_DEBUG_EXTENSION_ATTRIBUTES);
            this.jj_consume_token(ASSIGN);
            this.Boolean();
            this.jjtree.closeNodeScope(deleteDebugExtensionAttributesParameter);
            flag = false;
            deleteDebugExtensionAttributesParameter.setParameterName(zkmScriptToken.image);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(deleteDebugExtensionAttributesParameter);
            }
        }
    }

    public final ZKMScriptSimpleNode ObfuscateExceptionsUnexcludeStatement() throws ZKMScriptParseException {
        ASTObfuscateExceptionsUnexcludeStatement obfuscateExceptionsUnexcludeStatement = new ASTObfuscateExceptionsUnexcludeStatement();
        boolean flag = true;
        this.jjtree.openNodeScope(obfuscateExceptionsUnexcludeStatement);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(OBFUSCATE_EXCEPTIONS_UNEXCLUDE);
            this.currentStatementKind = 186;
            this.RenameFilterParameter();
            ZKMScriptToken zkmScriptToken1 = this.jj_nt;

            while (true) {
                switch (zkmScriptToken1.kind) {
                    case AND:
                        this.jj_consume_token(AND);
                        this.RenameFilterParameter();
                        zkmScriptToken1 = this.jj_nt;
                        break;
                    default:
                        this.jj_la1[21] = this.jj_gen;
                        this.jj_consume_token(SEMICOLON);
                        this.jjtree.closeNodeScope(obfuscateExceptionsUnexcludeStatement);
                        flag = false;
                        obfuscateExceptionsUnexcludeStatement.setLineNumber(zkmScriptToken.endLine);
                        return obfuscateExceptionsUnexcludeStatement;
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
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(obfuscateExceptionsUnexcludeStatement);
            }
        }
    }

    public final void ObfuscateReferenceStructuresParameter() throws ZKMScriptParseException {
        ASTObfuscateReferenceStructuresParameter obfuscateReferenceStructuresParameter = new ASTObfuscateReferenceStructuresParameter();
        boolean flag = true;
        this.jjtree.openNodeScope(obfuscateReferenceStructuresParameter);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(OBFUSCATE_REFERENCE_STRUCTURES);
            this.jj_consume_token(ASSIGN);
            this.ObfuscateReferenceStructuresType();
            this.jjtree.closeNodeScope(obfuscateReferenceStructuresParameter);
            flag = false;
            obfuscateReferenceStructuresParameter.setParameterName(zkmScriptToken.image);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(obfuscateReferenceStructuresParameter);
            }
        }
    }

    public boolean jj_3R_7() {
        return this.jj_3R_161();
    }

    public boolean jj_3_2() {
        return this.jj_3R_45() ? true : this.jj_scan_token(LPAREN);
    }

    public final void ExpectedInitialHash() throws ZKMScriptParseException {
        ASTExpectedInitialHash expectedInitialHash = new ASTExpectedInitialHash();
        boolean flag = true;
        this.jjtree.openNodeScope(expectedInitialHash);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(EXPECTED_INITIAL_SHA256);
            this.jj_consume_token(ASSIGN);
            this.StringLiteral();
            this.jjtree.closeNodeScope(expectedInitialHash);
            flag = false;
            expectedInitialHash.setParameterName(zkmScriptToken.image);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(expectedInitialHash);
            }
        }
    }

    public final void ComplexModuleSpecifier() throws ZKMScriptParseException {
        ASTComplexModuleSpecifier complexModuleSpecifier = new ASTComplexModuleSpecifier();
        boolean flag = true;
        this.jjtree.openNodeScope(complexModuleSpecifier);
        try {
            switch (this.jj_nt.kind) {
                case 25:
                case 28: {
                    this.BracketedModuleSpecifier();
                    break;
                }
                case 23:
                case 36:
                case 37:
                case 39:
                case 40:
                case 42:
                case 43:
                case 45:
                case 46:
                case 47:
                case 48:
                case 51:
                case 52:
                case 56:
                case 60:
                case 61:
                case 63:
                case 64:
                case 69:
                case 71:
                case 74:
                case 77:
                case 80:
                case 81:
                case 85:
                case 86:
                case 87:
                case 90:
                case 213:
                case 214:
                case 215: {
                    this.ModuleName();
                    break;
                }
                default: {
                    this.jj_la1[138] = this.jj_gen;
                    this.jj_consume_token(-1);
                    throw new ZKMScriptParseException();
                }
            }
            switch (this.jj_nt.kind) {
                case 26: {
                    this.jj_consume_token(26);
                    complexModuleSpecifier.setExcludesModuleName();
                    break;
                }
                default: {
                    this.jj_la1[139] = this.jj_gen;
                }
            }
            this.jjtree.closeNodeScope(complexModuleSpecifier);
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (throwable instanceof ZKMScriptParseException) {
                    throw (ZKMScriptParseException) throwable;
                }
                throw (Error) throwable;
            } catch (Throwable throwable2) {
                if (flag) {
                    this.jjtree.closeNodeScope(complexModuleSpecifier);
                }
                throw throwable2;
            }
        }
    }

    public final ZKMScriptSimpleNode RemoveMethodCallsIncludeStatement() throws ZKMScriptParseException {
        ASTRemoveMethodCallsIncludeStatement removeMethodCallsIncludeStatement = new ASTRemoveMethodCallsIncludeStatement();
        boolean flag = true;
        this.jjtree.openNodeScope(removeMethodCallsIncludeStatement);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(REMOVE_METHOD_CALLS_INCLUDE);
            this.currentStatementKind = 165;
            switch (this.jj_nt.kind) {
                case CONTAINED_IN:
                    this.ContainedInClause();
                    break;
                default:
                    this.jj_la1[42] = this.jj_gen;
            }

            this.RenameFilterParameter();
            ZKMScriptToken zkmScriptToken1 = this.jj_nt;

            while (true) {
                switch (zkmScriptToken1.kind) {
                    case AND:
                        this.jj_consume_token(AND);
                        switch (this.jj_nt.kind) {
                            case CONTAINED_IN:
                                this.ContainedInClause();
                                break;
                            default:
                                this.jj_la1[44] = this.jj_gen;
                        }

                        this.RenameFilterParameter();
                        zkmScriptToken1 = this.jj_nt;
                        break;
                    default:
                        this.jj_la1[43] = this.jj_gen;
                        this.jj_consume_token(SEMICOLON);
                        this.jjtree.closeNodeScope(removeMethodCallsIncludeStatement);
                        flag = false;
                        removeMethodCallsIncludeStatement.setLineNumber(zkmScriptToken.endLine);
                        return removeMethodCallsIncludeStatement;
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
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(removeMethodCallsIncludeStatement);
            }
        }
    }

    public boolean jj_3R_8() {
        return this.jj_scan_token(KEEP);
    }

    public final void ArrayLevel() throws ZKMScriptParseException {
        ZKMScriptASTArrayLevel zkmScriptASTArrayLevel = new ZKMScriptASTArrayLevel();
        this.jjtree.openNodeScope(zkmScriptASTArrayLevel);

        try {
            this.jj_consume_token(LBRACKET);
            this.jj_consume_token(RBRACKET);
        } finally {
            this.jjtree.closeNodeScope(zkmScriptASTArrayLevel);
        }
    }

    public final void AndClassSpecifier() throws ZKMScriptParseException {
        ASTAndClassSpecifier andClassSpecifier = new ASTAndClassSpecifier();
        boolean flag = true;
        this.jjtree.openNodeScope(andClassSpecifier);
        try {
            this.ComplexClassSpecifier();
            ZKMScriptToken zkmScriptToken = this.jj_nt;
            block7:
            while (true) {
                switch (zkmScriptToken.kind) {
                    case 35: {
                        break;
                    }
                    default: {
                        this.jj_la1[158] = this.jj_gen;
                        break block7;
                    }
                }
                this.jj_consume_token(35);
                this.ComplexClassSpecifier();
                zkmScriptToken = this.jj_nt;
            }
            this.jjtree.closeNodeScope(andClassSpecifier);
            return;
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (!(throwable instanceof ZKMScriptParseException)) throw (Error) throwable;
                throw (ZKMScriptParseException) throwable;
            } catch (Throwable throwable2) {
                if (!flag) throw throwable2;
                this.jjtree.closeNodeScope(andClassSpecifier);
                throw throwable2;
            }
        }
    }

    public final void ThrowsClause() throws ZKMScriptParseException {
        ASTThrowsClause throwsClause = new ASTThrowsClause();
        boolean flag = true;
        this.jjtree.openNodeScope(throwsClause);
        try {
            this.jj_consume_token(62);
            this.QualifiedClassName();
            ZKMScriptToken zkmScriptToken = this.jj_nt;
            block7:
            while (true) {
                switch (zkmScriptToken.kind) {
                    case 20: {
                        break;
                    }
                    default: {
                        this.jj_la1[120] = this.jj_gen;
                        break block7;
                    }
                }
                this.jj_consume_token(20);
                this.QualifiedClassName();
                zkmScriptToken = this.jj_nt;
            }
            this.jjtree.closeNodeScope(throwsClause);
            return;
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (!(throwable instanceof ZKMScriptParseException)) throw (Error) throwable;
                throw (ZKMScriptParseException) throwable;
            } catch (Throwable throwable2) {
                if (!flag) throw throwable2;
                this.jjtree.closeNodeScope(throwsClause);
                throw throwable2;
            }
        }
    }

    public boolean jj_3R_9() {
        ZKMScriptToken zkmScriptToken = this.jj_scanpos;
        if (this.jj_3R_76()) {
            this.jj_scanpos = zkmScriptToken;
        }

        if (this.jj_scan_token(LPAREN)) {
            return true;
        }

        if (this.jj_3R_176()) {
            return true;
        }

        do {
            zkmScriptToken = this.jj_scanpos;
        } while (!this.jj_3_14());

        this.jj_scanpos = zkmScriptToken;
        return this.jj_scan_token(RPAREN);
    }

    public final void BracketedMemberSpecifier() throws ZKMScriptParseException {
        ASTBracketedMemberSpecifier bracketedMemberSpecifier = new ASTBracketedMemberSpecifier();
        boolean flag = true;
        this.jjtree.openNodeScope(bracketedMemberSpecifier);
        try {
            int n;
            ZKMScriptParser zkmScriptParser;
            block13:
            {
                block12:
                {
                    switch (this.jj_nt.kind) {
                        case 25: {
                            this.jj_consume_token(25);
                            bracketedMemberSpecifier.setNegated();
                            break;
                        }
                        default: {
                            this.jj_la1[111] = this.jj_gen;
                            break block12;
                        }
                    }
                    zkmScriptParser = this;
                    n = 28;
                    break block13;
                }
                zkmScriptParser = this;
                n = 28;
            }
            zkmScriptParser.jj_consume_token(n);
            this.AndMemberSpecifier();
            ZKMScriptToken zkmScriptToken = this.jj_nt;
            block10:
            while (true) {
                switch (zkmScriptToken.kind) {
                    case 34: {
                        break;
                    }
                    default: {
                        this.jj_la1[112] = this.jj_gen;
                        break block10;
                    }
                }
                this.jj_consume_token(34);
                this.AndMemberSpecifier();
                zkmScriptToken = this.jj_nt;
            }
            this.jj_consume_token(29);
            this.jjtree.closeNodeScope(bracketedMemberSpecifier);
            return;
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (!(throwable instanceof ZKMScriptParseException)) throw (Error) throwable;
                throw (ZKMScriptParseException) throwable;
            } catch (Throwable throwable2) {
                if (!flag) throw throwable2;
                this.jjtree.closeNodeScope(bracketedMemberSpecifier);
                throw throwable2;
            }
        }
    }

    public boolean jj_3R_10() {
        return this.jj_scan_token(WILDCARD_NAME) ? true : this.jj_scan_token(DOT);
    }

    public final void ComplexMethodSpecifier() throws ZKMScriptParseException {
        ASTComplexMethodSpecifier complexMethodSpecifier = new ASTComplexMethodSpecifier();
        boolean flag = true;
        this.jjtree.openNodeScope(complexMethodSpecifier);
        try {
            switch (this.jj_nt.kind) {
                case 25:
                case 28: {
                    this.BracketedMethodSpecifier();
                    break;
                }
                case 23:
                case 37:
                case 39:
                case 40:
                case 42:
                case 43:
                case 45:
                case 46:
                case 47:
                case 48:
                case 51:
                case 52:
                case 54:
                case 56:
                case 60:
                case 61:
                case 63:
                case 64:
                case 69:
                case 71:
                case 73:
                case 74:
                case 77:
                case 80:
                case 81:
                case 85:
                case 86:
                case 87:
                case 90:
                case 213:
                case 214: {
                    this.MethodName();
                    break;
                }
                default: {
                    this.jj_la1[173] = this.jj_gen;
                    this.jj_consume_token(-1);
                    throw new ZKMScriptParseException();
                }
            }
            this.jjtree.closeNodeScope(complexMethodSpecifier);
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (throwable instanceof ZKMScriptParseException) {
                    throw (ZKMScriptParseException) throwable;
                }
                throw (Error) throwable;
            } catch (Throwable throwable2) {
                if (flag) {
                    this.jjtree.closeNodeScope(complexMethodSpecifier);
                }
                throw throwable2;
            }
        }
    }

    public boolean jj_3R_11() {
        ZKMScriptToken zkmScriptToken = this.jj_scanpos;
        if (this.jj_scan_token(BANG)) {
            this.jj_scanpos = zkmScriptToken;
        }

        return this.jj_3R_138();
    }

    public final void LinkClassName() throws ZKMScriptParseException {
        ASTLinkClassName linkClassName = new ASTLinkClassName();
        boolean flag = true;
        this.jjtree.openNodeScope(linkClassName);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(LINKED_CLASS_NAME_WITH_SUFFIX);
            linkClassName.setValue(zkmScriptToken.image);
            this.jjtree.closeNodeScope(linkClassName);
            flag = false;
            zkmScriptToken.setParameterKind(6);
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(linkClassName);
            }
        }
    }

    public boolean jj_3R_12() {
        return this.jj_3R_222();
    }

    public final void PlusSignatureClasses() throws ZKMScriptParseException {
        ASTPlusSignatureClasses plusSignatureClasses = new ASTPlusSignatureClasses();
        this.jjtree.openNodeScope(plusSignatureClasses);

        try {
            this.jj_consume_token(SIGNATURE_CLASSES);
        } finally {
            this.jjtree.closeNodeScope(plusSignatureClasses);
        }
    }

    public boolean jj_3R_13() {
        return this.jj_scan_token(NORMAL) ? true : this.jj_scan_token(DOT);
    }

    public boolean jj_3R_14() {
        return this.jj_3R_9();
    }

    public boolean jj_3R_15() {
        return this.jj_3R_125();
    }

    public boolean jj_3R_16() {
        return this.jj_scan_token(PRINT);
    }

    public final ZKMScriptSimpleNode AccessedByReflectionStatement() throws ZKMScriptParseException {
        ASTAccessedByReflectionStatement accessedByReflectionStatement = new ASTAccessedByReflectionStatement();
        boolean flag = true;
        this.jjtree.openNodeScope(accessedByReflectionStatement);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(ACCESSED_BY_REFLECTION);
            this.currentStatementKind = 146;
            this.RenameFilterParameter();
            ZKMScriptToken zkmScriptToken1 = this.jj_nt;

            while (true) {
                switch (zkmScriptToken1.kind) {
                    case AND:
                        this.jj_consume_token(AND);
                        this.RenameFilterParameter();
                        zkmScriptToken1 = this.jj_nt;
                        break;
                    default:
                        this.jj_la1[40] = this.jj_gen;
                        this.jj_consume_token(SEMICOLON);
                        this.jjtree.closeNodeScope(accessedByReflectionStatement);
                        flag = false;
                        accessedByReflectionStatement.setLineNumber(zkmScriptToken.endLine);
                        return accessedByReflectionStatement;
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
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(accessedByReflectionStatement);
            }
        }
    }

    public final void UnSkipArchivePath() throws ZKMScriptParseException {
        ASTUnSkipArchivePath unSkipArchivePath = new ASTUnSkipArchivePath();
        boolean flag = true;
        this.jjtree.openNodeScope(unSkipArchivePath);
        try {
            this.jj_consume_token(24);
            this.StringLiteral();
            this.jjtree.closeNodeScope(unSkipArchivePath);
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (throwable instanceof ZKMScriptParseException) {
                    throw (ZKMScriptParseException) throwable;
                }
                throw (Error) throwable;
            } catch (Throwable throwable2) {
                if (flag) {
                    this.jjtree.closeNodeScope(unSkipArchivePath);
                }
                throw throwable2;
            }
        }
    }

    public final void SaveAllStatement() throws ZKMScriptParseException {
        ASTSaveAllStatement saveAllStatement = new ASTSaveAllStatement();
        boolean flag = true;
        this.jjtree.openNodeScope(saveAllStatement);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(SAVE_ALL);
            this.currentStatementKind = 65;
            ZKMScriptToken zkmScriptToken1 = this.jj_nt;

            while (true) {
                switch (zkmScriptToken1.kind) {
                    case LAST_MODIFIED_TIME:
                    case DELETE_XMLCOMMENTS:
                    case ARCHIVE_COMPRESSION:
                    case 157:
                        this.SaveAllParameter();
                        zkmScriptToken1 = this.jj_nt;
                        break;
                    default:
                        this.jj_la1[73] = this.jj_gen;

                        while (true) {
                            this.StringLiteral();
                            switch (this.jj_nt.kind) {
                                case QUOTE_210:
                                    break;
                                default:
                                    this.jj_la1[74] = this.jj_gen;
                                    this.jj_consume_token(SEMICOLON);
                                    this.jjtree.closeNodeScope(saveAllStatement);
                                    flag = false;
                                    saveAllStatement.setLineNumber(zkmScriptToken.endLine);
                                    return;
                            }
                        }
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
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(saveAllStatement);
            }
        }
    }

    public boolean jj_3R_17() {
        return this.jj_scan_token(PACKAGE_INFO);
    }

    public final void StandAloneAnnotation() throws ZKMScriptParseException {
        ASTStandAloneAnnotation standAloneAnnotation = new ASTStandAloneAnnotation();
        boolean flag = true;
        this.jjtree.openNodeScope(standAloneAnnotation);
        try {
            this.jj_consume_token(27);
            this.QualifiedClassName();
            this.jjtree.closeNodeScope(standAloneAnnotation);
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (throwable instanceof ZKMScriptParseException) {
                    throw (ZKMScriptParseException) throwable;
                }
                throw (Error) throwable;
            } catch (Throwable throwable2) {
                if (flag) {
                    this.jjtree.closeNodeScope(standAloneAnnotation);
                }
                throw throwable2;
            }
        }
    }

    public boolean jj_2_2() {
        this.jj_la = Integer.MAX_VALUE;
        this.jj_lastpos = this.jj_scanpos = this.token;

        try {
            return !this.jj_3R_267();
        } catch (ZKMScriptParserLookaheadSuccess zkmScriptParserLookaheadSuccess) {} finally {
            this.jj_save(13, Integer.MAX_VALUE);
        }

        return true;
    }

    public boolean jj_3_3() {
        return this.jj_scan_token(OR) ? true : this.jj_3R_123();
    }

    public boolean jj_3R_18() {
        if (this.jj_3R_198()) {
            return true;
        }

        ZKMScriptToken zkmScriptToken;
        do {
            zkmScriptToken = this.jj_scanpos;
        } while (!this.jj_3_17());

        this.jj_scanpos = zkmScriptToken;
        return false;
    }

    public final void TrimParameter() throws ZKMScriptParseException {
        ASTTrimParameter trimParameter = new ASTTrimParameter();
        boolean flag = true;
        this.jjtree.openNodeScope(trimParameter);
        try {
            switch (this.jj_nt.kind) {
                case 178: {
                    this.DeleteSourceFileAttributesParameter();
                    break;
                }
                case 179: {
                    this.DeleteDeprecatedAttributesParameter();
                    break;
                }
                case 177: {
                    this.DeleteAnnotationsParameter();
                    break;
                }
                case 163: {
                    this.DeleteUnknownAttributesParameter();
                    break;
                }
                case 172: {
                    this.DeleteExceptionAttributesParameter();
                    break;
                }
                case 196: {
                    this.DeleteDebugExtensionAttributesParameter();
                    break;
                }
                default: {
                    this.jj_la1[98] = this.jj_gen;
                    this.jj_consume_token(-1);
                    throw new ZKMScriptParseException();
                }
            }
            this.jjtree.closeNodeScope(trimParameter);
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (throwable instanceof ZKMScriptParseException) {
                    throw (ZKMScriptParseException) throwable;
                }
                throw (Error) throwable;
            } catch (Throwable throwable2) {
                if (flag) {
                    this.jjtree.closeNodeScope(trimParameter);
                }
                throw throwable2;
            }
        }
    }

    public final void EncryptionType() throws ZKMScriptParseException {
        ASTEncryptionType encryptionType = new ASTEncryptionType();
        boolean flag = true;
        this.jjtree.openNodeScope(encryptionType);

        try {
            switch (this.jj_nt.kind) {
                case 41:
                    ZKMScriptToken zkmScriptToken6 = this.jj_consume_token(41);
                    this.jjtree.closeNodeScope(encryptionType);
                    flag = false;
                    encryptionType.setValue(zkmScriptToken6.image);
                    break;
                case 43:
                    ZKMScriptToken zkmScriptToken5 = this.jj_consume_token(43);
                    this.jjtree.closeNodeScope(encryptionType);
                    flag = false;
                    encryptionType.setValue(zkmScriptToken5.image);
                    break;
                case FALSE:
                    ZKMScriptToken zkmScriptToken4 = this.jj_consume_token(FALSE);
                    this.jjtree.closeNodeScope(encryptionType);
                    flag = false;
                    encryptionType.setValue(zkmScriptToken4.image);
                    break;
                case NORMAL:
                    ZKMScriptToken zkmScriptToken3 = this.jj_consume_token(NORMAL);
                    this.jjtree.closeNodeScope(encryptionType);
                    flag = false;
                    encryptionType.setValue(zkmScriptToken3.image);
                    break;
                case ENHANCED:
                    ZKMScriptToken zkmScriptToken2 = this.jj_consume_token(ENHANCED);
                    this.jjtree.closeNodeScope(encryptionType);
                    flag = false;
                    encryptionType.setValue(zkmScriptToken2.image);
                    break;
                case 90:
                    ZKMScriptToken zkmScriptToken1 = this.jj_consume_token(90);
                    this.jjtree.closeNodeScope(encryptionType);
                    flag = false;
                    encryptionType.setValue(zkmScriptToken1.image);
                    break;
                case FLOW_OBFUSCATE:
                    ZKMScriptToken zkmScriptToken = this.jj_consume_token(FLOW_OBFUSCATE);
                    this.jjtree.closeNodeScope(encryptionType);
                    flag = false;
                    encryptionType.setValue(zkmScriptToken.image);
                    break;
                default:
                    this.jj_la1[128] = this.jj_gen;
                    this.jj_consume_token(-1);
                    throw new ZKMScriptParseException();
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(encryptionType);
            }
        }
    }

    public boolean jj_2_3() {
        this.jj_la = Integer.MAX_VALUE;
        this.jj_lastpos = this.jj_scanpos = this.token;

        try {
            return !this.jj_3R_215();
        } catch (ZKMScriptParserLookaheadSuccess zkmScriptParserLookaheadSuccess) {} finally {
            this.jj_save(7, Integer.MAX_VALUE);
        }

        return true;
    }

    public final void DeleteEmptyDirectoriesParameter() throws ZKMScriptParseException {
        ASTDeleteEmptyDirectoriesParameter deleteEmptyDirectoriesParameter = new ASTDeleteEmptyDirectoriesParameter();
        boolean flag = true;
        this.jjtree.openNodeScope(deleteEmptyDirectoriesParameter);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(157);
            this.jj_consume_token(ASSIGN);
            this.Boolean();
            this.jjtree.closeNodeScope(deleteEmptyDirectoriesParameter);
            flag = false;
            deleteEmptyDirectoriesParameter.setParameterName(zkmScriptToken.image);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(deleteEmptyDirectoriesParameter);
            }
        }
    }

    public final void GarbageCollectStatement() throws ZKMScriptParseException {
        ASTGarbageCollectStatement garbageCollectStatement = new ASTGarbageCollectStatement();
        boolean flag = true;
        this.jjtree.openNodeScope(garbageCollectStatement);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(GC);
            this.currentStatementKind = 36;
            ZKMScriptParser zkmScriptParser1;
            byte value;
            switch (this.jj_nt.kind) {
                case INTEGER_LITERAL:
                    this.IntegerLiteral();
                    zkmScriptParser1 = this;
                    value = 19;
                    break;
                default:
                    this.jj_la1[77] = this.jj_gen;
                    zkmScriptParser1 = this;
                    value = 19;
            }

            zkmScriptParser1.jj_consume_token(value);
            this.jjtree.closeNodeScope(garbageCollectStatement);
            flag = false;
            garbageCollectStatement.setLineNumber(zkmScriptToken.endLine);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(garbageCollectStatement);
            }
        }
    }

    public boolean jj_3R_19() {
        return this.jj_scan_token(PRINT);
    }

    public boolean jj_3R_20() {
        return this.jj_scan_token(ANNOTATION);
    }

    public boolean jj_3R_21() {
        return this.jj_scan_token(PRINT);
    }

    public final void RandomizeParameter() throws ZKMScriptParseException {
        ASTRandomizeParameter randomizeParameter = new ASTRandomizeParameter();
        boolean flag = true;
        this.jjtree.openNodeScope(randomizeParameter);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(RANDOMIZE);
            this.jj_consume_token(ASSIGN);
            this.Boolean();
            this.jjtree.closeNodeScope(randomizeParameter);
            flag = false;
            randomizeParameter.setParameterName(zkmScriptToken.image);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(randomizeParameter);
            }
        }
    }

    public ZKMScriptParseException generateParseException() {
        this.jj_expentries.clear();
        boolean[] array = new boolean[218];
        if (this.jj_kind >= 0) {
            array[this.jj_kind] = true;
            this.jj_kind = -1;
        }

        int index = 0;
        int bi = index;

        for (short bj = 187; bi < bj; bj = 187) {
            if (this.jj_la1[index] == this.jj_gen) {
                int index2 = 0;
                bi = index2;

                for (byte bg = 32; bi < bg; bg = 32) {
                    int[] be;
                    if ((jj_la1_0[index] & 1 << index2) != 0) {
                        array[index2] = true;
                        be = jj_la1_1;
                    } else {
                        be = jj_la1_1;
                    }

                    if ((be[index] & 1 << index2) != 0) {
                        array[32 + index2] = true;
                    }

                    if ((jj_la1_2[index] & 1 << index2) != 0) {
                        array[64 + index2] = true;
                    }

                    if ((jj_la1_3[index] & 1 << index2) != 0) {
                        array[96 + index2] = true;
                    }

                    if ((jj_la1_4[index] & 1 << index2) != 0) {
                        array[128 + index2] = true;
                    }

                    int[] bf;
                    if ((jj_la1_5[index] & 1 << index2) != 0) {
                        array[160 + index2] = true;
                        bf = jj_la1_6;
                    } else {
                        bf = jj_la1_6;
                    }

                    if ((bf[index] & 1 << index2) != 0) {
                        array[192 + index2] = true;
                    }

                    bi = ++index2;
                }
            }

            bi = ++index;
        }

        index = 0;
        bi = 0;

        for (short bh = 218; bi < bh; bh = 218) {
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

        return new ZKMScriptParseException(this.token, bc, ZKMScriptConstants.TOKEN_IMAGE, this.currentStatementKind);
    }

    public boolean jj_2_4() {
        this.jj_la = Integer.MAX_VALUE;
        this.jj_lastpos = this.jj_scanpos = this.token;

        try {
            return !this.jj_3_19();
        } catch (ZKMScriptParserLookaheadSuccess zkmScriptParserLookaheadSuccess) {} finally {
            this.jj_save(3, Integer.MAX_VALUE);
        }

        return true;
    }

    public final ZKMScriptSimpleNode IgnoreMissingReferencesStatement() throws ZKMScriptParseException {
        ASTIgnoreMissingReferencesStatement ignoreMissingReferencesStatement = new ASTIgnoreMissingReferencesStatement();
        boolean flag = true;
        this.jjtree.openNodeScope(ignoreMissingReferencesStatement);

        try {
            ZKMScriptToken zkmScriptToken;
            ZKMScriptParser zkmScriptParser1;
            byte value;
            zkmScriptToken = this.jj_consume_token(IGNORE_MISSING_REFERENCES);
            this.currentStatementKind = 161;
            label82:
            switch (this.jj_nt.kind) {
                case STAR:
                case BANG:
                case AT:
                case LPAREN:
                case GC:
                case 37:
                case OPEN:
                case ENUM:
                case KEEP:
                case 43:
                case TRIM:
                case PRINT:
                case LIGHT:
                case 48:
                case FINAL:
                case ASCII:
                case BRIDGE:
                case SEARCH:
                case PUBLIC:
                case DELETE:
                case NORMAL:
                case RANDOM:
                case EXCLUDE:
                case PACKAGE:
                case EXECUTE:
                case SCRAMBLE:
                case ABSTRACT:
                case ENHANCED:
                case SYNTHETIC:
                case CLASSPATH:
                case OBFUSCATE:
                case INTERFACE:
                case RANDOMIZE:
                case GROUPINGS:
                case ANNOTATION:
                case 90:
                case PACKAGE_INFO:
                case QUOTE_210:
                case NAME:
                case WILDCARD_NAME:
                case MODULE_NAME:
                case LINKED_CLASS_NAME_WITH_SUFFIX:
                    this.RenameFilterParameter();
                    ZKMScriptToken zkmScriptToken1 = this.jj_nt;

                    while (true) {
                        switch (zkmScriptToken1.kind) {
                            case AND:
                                this.jj_consume_token(AND);
                                this.RenameFilterParameter();
                                zkmScriptToken1 = this.jj_nt;
                                break;
                            default:
                                this.jj_la1[30] = this.jj_gen;
                                zkmScriptParser1 = this;
                                value = 19;
                                break label82;
                        }
                    }
                case PLUS:
                case CARET:
                case RPAREN:
                case LBRACE:
                case RBRACE:
                case HOOK:
                case GT:
                case OR:
                case AND_AND:
                case AND:
                case 41:
                case AS_IS:
                case FALSE:
                case LINK:
                case INIT:
                case SPARSE:
                case STATIC:
                case NATIVE:
                case THROWS:
                case SAVE_ALL:
                case EXTENDS:
                case PRIVATE:
                case MODERATE:
                case CLINIT:
                case VOLATILE:
                case NON_ASCII:
                case PREVERIFY:
                case UNEXCLUDE:
                case PROTECTED:
                case TRANSIENT:
                case CONTAINING:
                case SAVE_ALL_OLD:
                case IMPLEMENTS:
                case CONTAINED_IN:
                case KEEP_VISIBLE:
                case TRIM_EXCLUDE:
                case LINE_NUMBERS:
                case IF_IN_ARCHIVE:
                case FIXED_CLASSES:
                case SYNCHRONIZED:
                case TRIM_UNEXCLUDE:
                case OBFUSCATE_FLOW:
                case FLOW_OBFUSCATE:
                case CHANGE_LOG_FILE:
                case LOCAL_VARIABLES:
                case HIDE_FIELD_NAMES:
                case NEW_NAMES_PREFIX:
                case RESET_GROUPINGS:
                case IN_SPECIAL_CLASS:
                case EXTRA_AGGRESSIVE:
                case CHANGE_LOG_FILE_IN:
                case RESET_EXCLUSIONS:
                case UNIQUE_CLASS_NAMES:
                case METHOD_PARAMETERS:
                case KEEP_GENERICS_INFO:
                case CHANGE_LOG_FILE_OUT:
                case LEGAL_IDENTIFIERS:
                case ALL_CLASSES_OPENED:
                case NEW_CLASS_NAME_FILE:
                case NEW_FIELD_NAME_FILE:
                case LAST_MODIFIED_TIME:
                case MAKE_CLASSES_PUBLIC:
                case UNIQUE_METHOD_NAMES:
                case NEW_METHOD_NAME_FILE:
                case KEEP_BALANCED_LOCKS:
                case SIGNATURE_CLASSES:
                case RESET_FIXED_CLASSES:
                case REMOVE_METHOD_CALLS:
                case NEW_NAME_CHARACTERS:
                case DELETE_XMLCOMMENTS:
                case OPEN_NESTED_ARCHIVES:
                case NEW_PACKAGE_NAME_FILE:
                case ARCHIVE_COMPRESSION:
                case KEEP_INNER_CLASS_INFO:
                case AUTO_REFLECTION_HASH:
                case OBFUSCATE_PARAMETERS:
                case MIXED_CASE_CLASS_NAMES:
                case IF_NAME_NOT_OBFUSCATED:
                case RESET_TRIM_EXCLUSIONS:
                case OBFUSCATE_REFERENCES:
                case KEEP_IF_NOT_OBFUSCATED:
                case EXPECTED_FINAL_SHA256:
                case IN_REFERENCING_CLASSES:
                case LOOSE_CHANGE_LOG_FILE_IN:
                case OBFUSCATE_FLOW_EXCLUDE:
                case EXCEPTION_OBFUSCATION:
                case ACCESSED_BY_REFLECTION:
                case ASSUME_RUNTIME_VERSION:
                case ENCRYPT_LONG_CONSTANTS:
                case HIDE_STATIC_METHOD_NAMES:
                case ENCRYPT_STRING_LITERALS:
                case AUTO_REFLECTION_PACKAGE:
                case LONG_ENCRYPTION_EXCLUDE:
                case EXPECTED_INITIAL_SHA256:
                case OBFUSCATE_FLOW_UNEXCLUDE:
                case METHOD_PARAMETER_CHANGES:
                case AUTO_REFLECTION_HANDLING:
                case 157:
                case RESET_REMOVE_METHOD_CALLS:
                case LONG_ENCRYPTION_UNEXCLUDE:
                case ENCRYPT_INTEGER_CONSTANTS:
                case IGNORE_MISSING_REFERENCES:
                case STRING_ENCRYPTION_EXCLUDE:
                case DELETE_UNKNOWN_ATTRIBUTES:
                case INTEGER_ENCRYPTION_EXCLUDE:
                case REMOVE_METHOD_CALLS_INCLUDE:
                case REMOVE_METHOD_CALLS_EXCLUDE:
                case CLASS_INITIALIZATION_ORDER:
                case AGGRESSIVE_METHOD_RENAMING:
                case EXISTING_SERIALIZED_CLASSES:
                case STRING_ENCRYPTION_UNEXCLUDE:
                case RESET_ACCESSED_BY_REFLECTION:
                case DELETE_EXCEPTION_ATTRIBUTES:
                case OBFUSCATE_EXCEPTIONS_EXCLUDE:
                case INTEGER_ENCRYPTION_UNEXCLUDE:
                case OBFUSCATE_REFERENCES_PACKAGE:
                case KEEP_VISIBLE_IF_NOT_OBFUSCATED:
                case DELETE_ANNOTATION_ATTRIBUTES:
                case DELETE_SOURCE_FILE_ATTRIBUTES:
                case DELETE_DEPRECATED_ATTRIBUTES:
                case OBFUSCATE_REFERENCES_INCLUDE:
                case OBFUSCATE_REFERENCES_EXCLUDE:
                case ACCESSED_BY_REFLECTION_EXCLUDE:
                case ALLOW_METHOD_PARAMETER_CHANGES:
                case KEEP_VISIBLE_METHOD_PARAMETERS:
                case COLLAPSE_PACKAGES_WITH_DEFAULT:
                case OBFUSCATE_EXCEPTIONS_UNEXCLUDE:
                case RESET_IGNORE_MISSING_REFERENCES:
                case OBFUSCATE_REFERENCE_STRUCTURES:
                case RESET_OBFUSCATE_FLOW_EXCLUSIONS:
                case RESET_LONG_ENCRYPTION_EXCLUSIONS:
                case RESET_CLASS_INITIALIZATION_ORDER:
                case METHOD_PARAMETER_CHANGES_INCLUDE:
                case METHOD_PARAMETER_CHANGES_EXCLUDE:
                case METHOD_PARAMETER_CHANGES_PACKAGE:
                case RESET_EXISTING_SERIALIZED_CLASSES:
                case DELETE_DEBUG_EXTENSION_ATTRIBUTES:
                case RESET_STRING_ENCRYPTION_EXCLUSIONS:
                case RESET_INTEGER_ENCRYPTION_EXCLUSIONS:
                case METHOD_PARAMETER_OBFUSCATION_INCLUDE:
                case METHOD_PARAMETER_OBFUSCATION_EXCLUDE:
                case DERIVE_GROUPINGS_FROM_INPUT_CHANGE_LOG:
                case DERIVE_SUBCLASS_NAMES_FROM_SUPERCLASS:
                case RESET_OBFUSCATE_REFERENCE_EXCLUSIONS:
                case RESET_OBFUSCATE_EXCEPTIONS_EXCLUSIONS:
                case KEEP_METHOD_PARAMETERS_IF_NOT_OBFUSCATED:
                case RESET_METHOD_PARAMETER_CHANGES_EXCLUSIONS:
                case RESET_METHOD_PARAMETER_OBFUSCATION_EXCLUSIONS:
                case KEEP_VISIBLE_METHOD_PARAMETERS_IF_NOT_OBFUSCATED:
                case QUOTE:
                case TOKEN_211:
                case INTEGER_LITERAL:
                default:
                    this.jj_la1[31] = this.jj_gen;
                    zkmScriptParser1 = this;
                    value = 19;
            }

            zkmScriptParser1.jj_consume_token(value);
            this.jjtree.closeNodeScope(ignoreMissingReferencesStatement);
            flag = false;
            ignoreMissingReferencesStatement.setLineNumber(zkmScriptToken.endLine);
            return ignoreMissingReferencesStatement;
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(ignoreMissingReferencesStatement);
            }
        }
    }

    public boolean jj_2_5() {
        this.jj_la = Integer.MAX_VALUE;
        this.jj_lastpos = this.jj_scanpos = this.token;

        try {
            return !this.jj_3R_104();
        } catch (ZKMScriptParserLookaheadSuccess zkmScriptParserLookaheadSuccess) {} finally {
            this.jj_save(24, Integer.MAX_VALUE);
        }

        return true;
    }

    public boolean jj_3R_22() {
        return this.jj_scan_token(WILDCARD_NAME);
    }

    public final ZKMScriptSimpleNode IntegerEncryptionExcludeStatement() throws ZKMScriptParseException {
        ASTIntegerEncryptionExcludeStatement integerEncryptionExcludeStatement = new ASTIntegerEncryptionExcludeStatement();
        boolean flag = true;
        this.jjtree.openNodeScope(integerEncryptionExcludeStatement);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(INTEGER_ENCRYPTION_EXCLUDE);
            this.currentStatementKind = 164;
            this.RenameFilterParameter();
            ZKMScriptToken zkmScriptToken1 = this.jj_nt;

            while (true) {
                switch (zkmScriptToken1.kind) {
                    case AND:
                        this.jj_consume_token(AND);
                        this.RenameFilterParameter();
                        zkmScriptToken1 = this.jj_nt;
                        break;
                    default:
                        this.jj_la1[24] = this.jj_gen;
                        this.jj_consume_token(SEMICOLON);
                        this.jjtree.closeNodeScope(integerEncryptionExcludeStatement);
                        flag = false;
                        integerEncryptionExcludeStatement.setLineNumber(zkmScriptToken.endLine);
                        return integerEncryptionExcludeStatement;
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
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(integerEncryptionExcludeStatement);
            }
        }
    }

    public boolean jj_3R_23() {
        return this.jj_scan_token(CLINIT);
    }

    public boolean jj_3R_24() {
        return this.jj_scan_token(GROUPINGS) ? true : this.jj_scan_token(DOT);
    }

    public boolean jj_3R_25() {
        return this.jj_scan_token(ANNOTATION);
    }

    public final ZKMScriptSimpleNode DefaultTrimExcludeStatement() throws ZKMScriptParseException {
        ASTDefaultTrimExcludeStatement defaultTrimExcludeStatement = new ASTDefaultTrimExcludeStatement();
        boolean flag = true;
        this.jjtree.openNodeScope(defaultTrimExcludeStatement);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(TRIM_EXCLUDE);
            this.currentStatementKind = 94;
            this.RenameFilterParameter();
            ZKMScriptToken zkmScriptToken1 = this.jj_nt;

            while (true) {
                switch (zkmScriptToken1.kind) {
                    case AND:
                        this.jj_consume_token(AND);
                        this.RenameFilterParameter();
                        zkmScriptToken1 = this.jj_nt;
                        break;
                    default:
                        this.jj_la1[59] = this.jj_gen;
                        this.jj_consume_token(SEMICOLON);
                        this.jjtree.closeNodeScope(defaultTrimExcludeStatement);
                        flag = false;
                        defaultTrimExcludeStatement.setLineNumber(zkmScriptToken.endLine);
                        return defaultTrimExcludeStatement;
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
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(defaultTrimExcludeStatement);
            }
        }
    }

    public boolean jj_3R_26() {
        return this.jj_3R_249();
    }

    public boolean jj_3R_27() {
        return this.jj_3R_137();
    }

    public final void UniqueClassNamesParameter() throws ZKMScriptParseException {
        ASTUniqueClassNamesParameter uniqueClassNamesParameter = new ASTUniqueClassNamesParameter();
        boolean flag = true;
        this.jjtree.openNodeScope(uniqueClassNamesParameter);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(UNIQUE_CLASS_NAMES);
            this.jj_consume_token(ASSIGN);
            this.Boolean();
            this.jjtree.closeNodeScope(uniqueClassNamesParameter);
            flag = false;
            uniqueClassNamesParameter.setParameterName(zkmScriptToken.image);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(uniqueClassNamesParameter);
            }
        }
    }

    public final void LoadParameter() throws ZKMScriptParseException {
        ASTLoadParameter loadParameter = new ASTLoadParameter();
        boolean flag = true;
        this.jjtree.openNodeScope(loadParameter);
        try {
            switch (this.jj_nt.kind) {
                case 153: {
                    this.ExpectedInitialHash();
                    break;
                }
                case 141: {
                    this.ExpectedFinalHash();
                    break;
                }
                default: {
                    this.jj_la1[10] = this.jj_gen;
                    this.jj_consume_token(-1);
                    throw new ZKMScriptParseException();
                }
            }
            this.jjtree.closeNodeScope(loadParameter);
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (throwable instanceof ZKMScriptParseException) {
                    throw (ZKMScriptParseException) throwable;
                }
                throw (Error) throwable;
            } catch (Throwable throwable2) {
                if (flag) {
                    this.jjtree.closeNodeScope(loadParameter);
                }
                throw throwable2;
            }
        }
    }

    public final ZKMScriptSimpleNode ObfuscateReferencesExcludeStatement() throws ZKMScriptParseException {
        ASTObfuscateReferencesExcludeStatement obfuscateReferencesExcludeStatement = new ASTObfuscateReferencesExcludeStatement();
        boolean flag = true;
        this.jjtree.openNodeScope(obfuscateReferencesExcludeStatement);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(OBFUSCATE_REFERENCES_EXCLUDE);
            this.currentStatementKind = 181;
            switch (this.jj_nt.kind) {
                case CONTAINED_IN:
                    this.ContainedInClause();
                    break;
                default:
                    this.jj_la1[37] = this.jj_gen;
            }

            this.RenameFilterParameter();
            ZKMScriptToken zkmScriptToken1 = this.jj_nt;

            while (true) {
                switch (zkmScriptToken1.kind) {
                    case AND:
                        this.jj_consume_token(AND);
                        switch (this.jj_nt.kind) {
                            case CONTAINED_IN:
                                this.ContainedInClause();
                                break;
                            default:
                                this.jj_la1[39] = this.jj_gen;
                        }

                        this.RenameFilterParameter();
                        zkmScriptToken1 = this.jj_nt;
                        break;
                    default:
                        this.jj_la1[38] = this.jj_gen;
                        this.jj_consume_token(SEMICOLON);
                        this.jjtree.closeNodeScope(obfuscateReferencesExcludeStatement);
                        flag = false;
                        obfuscateReferencesExcludeStatement.setLineNumber(zkmScriptToken.endLine);
                        return obfuscateReferencesExcludeStatement;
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
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(obfuscateReferencesExcludeStatement);
            }
        }
    }

    public ZKMScriptToken jj_consume_token(int jj_kind) throws ZKMScriptParseException {
        ZKMScriptToken zkmScriptToken = this.token;
        if ((this.token = this.jj_nt).next != null) {
            this.jj_nt = this.jj_nt.next;
        } else {
            this.jj_nt = this.jj_nt.next = this.token_source.getNextToken();
        }

        if (this.token.kind != jj_kind) {
            this.jj_nt = this.token;
            this.token = zkmScriptToken;
            this.jj_kind = jj_kind;
            throw this.generateParseException();
        }

        this.jj_gen++;
        if (++this.jj_gc > 100) {
            this.jj_gc = 0;

            for (int i = 0; i < this.jj_2_rtns.length; i++) {
                ZKMScriptParserJJCalls zkmScriptParserJJCalls = this.jj_2_rtns[i];

                while (zkmScriptParserJJCalls != null) {
                    ZKMScriptParserJJCalls zkmScriptParserJJCalls1;
                    if (zkmScriptParserJJCalls.gen < this.jj_gen) {
                        zkmScriptParserJJCalls.first = null;
                        zkmScriptParserJJCalls1 = zkmScriptParserJJCalls.next;
                    } else {
                        zkmScriptParserJJCalls1 = zkmScriptParserJJCalls.next;
                    }

                    zkmScriptParserJJCalls = zkmScriptParserJJCalls1;
                }
            }
        }

        return this.token;
    }

    public boolean jj_2_6() {
        this.jj_la = Integer.MAX_VALUE;
        this.jj_lastpos = this.jj_scanpos = this.token;

        try {
            return !this.jj_3R_131();
        } catch (ZKMScriptParserLookaheadSuccess zkmScriptParserLookaheadSuccess) {} finally {
            this.jj_save(1, Integer.MAX_VALUE);
        }

        return true;
    }

    public boolean jj_3R_28() {
        return this.jj_scan_token(ENUM);
    }

    public boolean jj_3R_29() {
        return this.jj_3R_128();
    }

    public final void KeepInnerClassesParameter() throws ZKMScriptParseException {
        ASTKeepInnerClassesParameter keepInnerClassesParameter = new ASTKeepInnerClassesParameter();
        boolean flag = true;
        this.jjtree.openNodeScope(keepInnerClassesParameter);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(KEEP_INNER_CLASS_INFO);
            this.jj_consume_token(ASSIGN);
            this.BooleanOrIfNameNotObfuscated();
            this.jjtree.closeNodeScope(keepInnerClassesParameter);
            flag = false;
            keepInnerClassesParameter.setParameterName(zkmScriptToken.image);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(keepInnerClassesParameter);
            }
        }
    }

    public final void MemberModifierHelper() throws ZKMScriptParseException {
        ASTMemberModifierHelper memberModifierHelper = new ASTMemberModifierHelper();
        boolean flag = true;
        this.jjtree.openNodeScope(memberModifierHelper);

        try {
            switch (this.jj_nt.kind) {
                case ENUM:
                    ZKMScriptToken zkmScriptToken13 = this.jj_consume_token(ENUM);
                    this.jjtree.closeNodeScope(memberModifierHelper);
                    flag = false;
                    memberModifierHelper.setValue(zkmScriptToken13.image);
                    break;
                case 41:
                case KEEP:
                case 43:
                case AS_IS:
                case TRIM:
                case PRINT:
                case LIGHT:
                case 48:
                case FALSE:
                case ASCII:
                case LINK:
                case INIT:
                case SPARSE:
                case SEARCH:
                case DELETE:
                case NORMAL:
                case THROWS:
                case RANDOM:
                case EXCLUDE:
                case SAVE_ALL:
                case EXTENDS:
                case EXECUTE:
                case MODERATE:
                case SCRAMBLE:
                case CLINIT:
                case ENHANCED:
                case NON_ASCII:
                case PREVERIFY:
                case UNEXCLUDE:
                case CLASSPATH:
                case OBFUSCATE:
                case INTERFACE:
                case RANDOMIZE:
                case GROUPINGS:
                case ANNOTATION:
                case CONTAINING:
                case SAVE_ALL_OLD:
                case 90:
                case IMPLEMENTS:
                case CONTAINED_IN:
                case KEEP_VISIBLE:
                case TRIM_EXCLUDE:
                case LINE_NUMBERS:
                case IF_IN_ARCHIVE:
                case PACKAGE_INFO:
                case FIXED_CLASSES:
                default:
                    this.jj_la1[107] = this.jj_gen;
                    this.jj_consume_token(-1);
                    throw new ZKMScriptParseException();
                case FINAL:
                    ZKMScriptToken zkmScriptToken12 = this.jj_consume_token(FINAL);
                    this.jjtree.closeNodeScope(memberModifierHelper);
                    flag = false;
                    memberModifierHelper.setValue(zkmScriptToken12.image);
                    break;
                case BRIDGE:
                    ZKMScriptToken zkmScriptToken11 = this.jj_consume_token(BRIDGE);
                    this.jjtree.closeNodeScope(memberModifierHelper);
                    flag = false;
                    memberModifierHelper.setValue(zkmScriptToken11.image);
                    break;
                case PUBLIC:
                    ZKMScriptToken zkmScriptToken10 = this.jj_consume_token(PUBLIC);
                    this.jjtree.closeNodeScope(memberModifierHelper);
                    flag = false;
                    memberModifierHelper.setValue(zkmScriptToken10.image);
                    break;
                case STATIC:
                    ZKMScriptToken zkmScriptToken9 = this.jj_consume_token(STATIC);
                    this.jjtree.closeNodeScope(memberModifierHelper);
                    flag = false;
                    memberModifierHelper.setValue(zkmScriptToken9.image);
                    break;
                case NATIVE:
                    ZKMScriptToken zkmScriptToken8 = this.jj_consume_token(NATIVE);
                    this.jjtree.closeNodeScope(memberModifierHelper);
                    flag = false;
                    memberModifierHelper.setValue(zkmScriptToken8.image);
                    break;
                case PACKAGE:
                    ZKMScriptToken zkmScriptToken7 = this.jj_consume_token(PACKAGE);
                    this.jjtree.closeNodeScope(memberModifierHelper);
                    flag = false;
                    memberModifierHelper.setValue(zkmScriptToken7.image);
                    break;
                case PRIVATE:
                    ZKMScriptToken zkmScriptToken6 = this.jj_consume_token(PRIVATE);
                    this.jjtree.closeNodeScope(memberModifierHelper);
                    flag = false;
                    memberModifierHelper.setValue(zkmScriptToken6.image);
                    break;
                case ABSTRACT:
                    ZKMScriptToken zkmScriptToken5 = this.jj_consume_token(ABSTRACT);
                    this.jjtree.closeNodeScope(memberModifierHelper);
                    flag = false;
                    memberModifierHelper.setValue(zkmScriptToken5.image);
                    break;
                case VOLATILE:
                    ZKMScriptToken zkmScriptToken4 = this.jj_consume_token(VOLATILE);
                    this.jjtree.closeNodeScope(memberModifierHelper);
                    flag = false;
                    memberModifierHelper.setValue(zkmScriptToken4.image);
                    break;
                case SYNTHETIC:
                    ZKMScriptToken zkmScriptToken3 = this.jj_consume_token(SYNTHETIC);
                    this.jjtree.closeNodeScope(memberModifierHelper);
                    flag = false;
                    memberModifierHelper.setValue(zkmScriptToken3.image);
                    break;
                case PROTECTED:
                    ZKMScriptToken zkmScriptToken2 = this.jj_consume_token(PROTECTED);
                    this.jjtree.closeNodeScope(memberModifierHelper);
                    flag = false;
                    memberModifierHelper.setValue(zkmScriptToken2.image);
                    break;
                case TRANSIENT:
                    ZKMScriptToken zkmScriptToken1 = this.jj_consume_token(TRANSIENT);
                    this.jjtree.closeNodeScope(memberModifierHelper);
                    flag = false;
                    memberModifierHelper.setValue(zkmScriptToken1.image);
                    break;
                case SYNCHRONIZED:
                    ZKMScriptToken zkmScriptToken = this.jj_consume_token(SYNCHRONIZED);
                    this.jjtree.closeNodeScope(memberModifierHelper);
                    flag = false;
                    memberModifierHelper.setValue(zkmScriptToken.image);
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(memberModifierHelper);
            }
        }
    }

    public boolean jj_3R_30() {
        return this.jj_scan_token(BANG);
    }

    public final void BracketedMethodSpecifier() throws ZKMScriptParseException {
        ASTBracketedMethodSpecifier bracketedMethodSpecifier = new ASTBracketedMethodSpecifier();
        boolean flag = true;
        this.jjtree.openNodeScope(bracketedMethodSpecifier);
        try {
            int n;
            ZKMScriptParser zkmScriptParser;
            block13:
            {
                block12:
                {
                    switch (this.jj_nt.kind) {
                        case 25: {
                            this.jj_consume_token(25);
                            bracketedMethodSpecifier.setNegated();
                            break;
                        }
                        default: {
                            this.jj_la1[174] = this.jj_gen;
                            break block12;
                        }
                    }
                    zkmScriptParser = this;
                    n = 28;
                    break block13;
                }
                zkmScriptParser = this;
                n = 28;
            }
            zkmScriptParser.jj_consume_token(n);
            this.AndMethodSpecifier();
            ZKMScriptToken zkmScriptToken = this.jj_nt;
            block10:
            while (true) {
                switch (zkmScriptToken.kind) {
                    case 34: {
                        break;
                    }
                    default: {
                        this.jj_la1[175] = this.jj_gen;
                        break block10;
                    }
                }
                this.jj_consume_token(34);
                this.AndMethodSpecifier();
                zkmScriptToken = this.jj_nt;
            }
            this.jj_consume_token(29);
            this.jjtree.closeNodeScope(bracketedMethodSpecifier);
            return;
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (!(throwable instanceof ZKMScriptParseException)) throw (Error) throwable;
                throw (ZKMScriptParseException) throwable;
            } catch (Throwable throwable2) {
                if (!flag) throw throwable2;
                this.jjtree.closeNodeScope(bracketedMethodSpecifier);
                throw throwable2;
            }
        }
    }

    public final void NegatedClassModifier() throws ZKMScriptParseException {
        ASTNegatedClassModifier negatedClassModifier = new ASTNegatedClassModifier();
        boolean flag = true;
        this.jjtree.openNodeScope(negatedClassModifier);

        try {
            this.jj_consume_token(BANG);
            switch (this.jj_nt.kind) {
                case ENUM:
                    ZKMScriptToken zkmScriptToken7 = this.jj_consume_token(ENUM);
                    this.jjtree.closeNodeScope(negatedClassModifier);
                    flag = false;
                    negatedClassModifier.setValue(zkmScriptToken7.image);
                    break;
                case FINAL:
                    ZKMScriptToken zkmScriptToken6 = this.jj_consume_token(FINAL);
                    this.jjtree.closeNodeScope(negatedClassModifier);
                    flag = false;
                    negatedClassModifier.setValue(zkmScriptToken6.image);
                    break;
                case PUBLIC:
                    ZKMScriptToken zkmScriptToken5 = this.jj_consume_token(PUBLIC);
                    this.jjtree.closeNodeScope(negatedClassModifier);
                    flag = false;
                    negatedClassModifier.setValue(zkmScriptToken5.image);
                    break;
                case PACKAGE:
                    ZKMScriptToken zkmScriptToken4 = this.jj_consume_token(PACKAGE);
                    this.jjtree.closeNodeScope(negatedClassModifier);
                    flag = false;
                    negatedClassModifier.setValue(zkmScriptToken4.image);
                    break;
                case ABSTRACT:
                    ZKMScriptToken zkmScriptToken3 = this.jj_consume_token(ABSTRACT);
                    this.jjtree.closeNodeScope(negatedClassModifier);
                    flag = false;
                    negatedClassModifier.setValue(zkmScriptToken3.image);
                    break;
                case SYNTHETIC:
                    ZKMScriptToken zkmScriptToken2 = this.jj_consume_token(SYNTHETIC);
                    this.jjtree.closeNodeScope(negatedClassModifier);
                    flag = false;
                    negatedClassModifier.setValue(zkmScriptToken2.image);
                    break;
                case INTERFACE:
                    ZKMScriptToken zkmScriptToken1 = this.jj_consume_token(INTERFACE);
                    this.jjtree.closeNodeScope(negatedClassModifier);
                    flag = false;
                    negatedClassModifier.setValue(zkmScriptToken1.image);
                    break;
                case ANNOTATION:
                    ZKMScriptToken zkmScriptToken = this.jj_consume_token(ANNOTATION);
                    this.jjtree.closeNodeScope(negatedClassModifier);
                    flag = false;
                    negatedClassModifier.setValue(zkmScriptToken.image);
                    break;
                default:
                    this.jj_la1[106] = this.jj_gen;
                    this.jj_consume_token(-1);
                    throw new ZKMScriptParseException();
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(negatedClassModifier);
            }
        }
    }

    public final void ClasspathStatement() throws ZKMScriptParseException {
        ASTClasspathStatement classpathStatement = new ASTClasspathStatement();
        boolean flag = true;
        this.jjtree.openNodeScope(classpathStatement);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(CLASSPATH);
            this.currentStatementKind = 80;
            ZKMScriptToken zkmScriptToken1 = this.jj_nt;

            while (true) {
                switch (zkmScriptToken1.kind) {
                    case QUOTE_210:
                        this.StringLiteral();
                        break;
                    case INTEGER_LITERAL:
                        this.IntegerLiteral();
                        break;
                    default:
                        this.jj_la1[69] = this.jj_gen;
                        this.jj_consume_token(-1);
                        throw new ZKMScriptParseException();
                }

                switch (this.jj_nt.kind) {
                    case QUOTE_210:
                    case INTEGER_LITERAL:
                        zkmScriptToken1 = this.jj_nt;
                        break;
                    default:
                        this.jj_la1[70] = this.jj_gen;
                        this.jj_consume_token(SEMICOLON);
                        this.jjtree.closeNodeScope(classpathStatement);
                        flag = false;
                        classpathStatement.setLineNumber(zkmScriptToken.endLine);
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
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(classpathStatement);
            }
        }
    }

    public final void BooleanOrIfInArchive() throws ZKMScriptParseException {
        ASTBooleanOrIfInArchive booleanOrIfInArchive = new ASTBooleanOrIfInArchive();
        boolean flag = true;
        this.jjtree.openNodeScope(booleanOrIfInArchive);

        try {
            switch (this.jj_nt.kind) {
                case 41:
                    ZKMScriptToken zkmScriptToken2 = this.jj_consume_token(41);
                    this.jjtree.closeNodeScope(booleanOrIfInArchive);
                    flag = false;
                    booleanOrIfInArchive.setValue(zkmScriptToken2.image);
                    break;
                case FALSE:
                    ZKMScriptToken zkmScriptToken1 = this.jj_consume_token(FALSE);
                    this.jjtree.closeNodeScope(booleanOrIfInArchive);
                    flag = false;
                    booleanOrIfInArchive.setValue(zkmScriptToken1.image);
                    break;
                case IF_IN_ARCHIVE:
                    ZKMScriptToken zkmScriptToken = this.jj_consume_token(IF_IN_ARCHIVE);
                    this.jjtree.closeNodeScope(booleanOrIfInArchive);
                    flag = false;
                    booleanOrIfInArchive.setValue(zkmScriptToken.image);
                    break;
                default:
                    this.jj_la1[186] = this.jj_gen;
                    this.jj_consume_token(-1);
                    throw new ZKMScriptParseException();
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(booleanOrIfInArchive);
            }
        }
    }

    public boolean jj_3R_31() {
        return this.jj_scan_token(PRINT);
    }

    public final void AndMemberSpecifier() throws ZKMScriptParseException {
        ASTAndMemberSpecifier andMemberSpecifier = new ASTAndMemberSpecifier();
        boolean flag = true;
        this.jjtree.openNodeScope(andMemberSpecifier);
        try {
            this.ComplexMemberSpecifier();
            ZKMScriptToken zkmScriptToken = this.jj_nt;
            block7:
            while (true) {
                switch (zkmScriptToken.kind) {
                    case 35: {
                        break;
                    }
                    default: {
                        this.jj_la1[113] = this.jj_gen;
                        break block7;
                    }
                }
                this.jj_consume_token(35);
                this.ComplexMemberSpecifier();
                zkmScriptToken = this.jj_nt;
            }
            this.jjtree.closeNodeScope(andMemberSpecifier);
            return;
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (!(throwable instanceof ZKMScriptParseException)) throw (Error) throwable;
                throw (ZKMScriptParseException) throwable;
            } catch (Throwable throwable2) {
                if (!flag) throw throwable2;
                this.jjtree.closeNodeScope(andMemberSpecifier);
                throw throwable2;
            }
        }
    }

    public final void ClassInitializationOrder() throws ZKMScriptParseException {
        ASTClassInitializationOrder classInitializationOrder = new ASTClassInitializationOrder();
        boolean flag = true;
        this.jjtree.openNodeScope(classInitializationOrder);
        try {
            this.QualifiedClassName();
            this.jj_consume_token(33);
            this.QualifiedClassName();
            this.jjtree.closeNodeScope(classInitializationOrder);
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (throwable instanceof ZKMScriptParseException) {
                    throw (ZKMScriptParseException) throwable;
                }
                throw (Error) throwable;
            } catch (Throwable throwable2) {
                if (flag) {
                    this.jjtree.closeNodeScope(classInitializationOrder);
                }
                throw throwable2;
            }
        }
    }

    public boolean jj_3R_32() {
        ZKMScriptToken zkmScriptToken = this.jj_scanpos;
        if (this.jj_3R_237()) {
            this.jj_scanpos = zkmScriptToken;
            if (this.jj_3R_7()) {
                return true;
            }
        }

        return false;
    }

    public final void MemberSpecifierModifier() throws ZKMScriptParseException {
        ASTMemberSpecifierModifier memberSpecifierModifier = new ASTMemberSpecifierModifier();
        boolean flag = true;
        this.jjtree.openNodeScope(memberSpecifierModifier);
        try {
            this.MemberModifierHelper();
            this.jjtree.closeNodeScope(memberSpecifierModifier);
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (throwable instanceof ZKMScriptParseException) {
                    throw (ZKMScriptParseException) throwable;
                }
                throw (Error) throwable;
            } catch (Throwable throwable2) {
                if (flag) {
                    this.jjtree.closeNodeScope(memberSpecifierModifier);
                }
                throw throwable2;
            }
        }
    }

    public boolean jj_3R_33() {
        return this.jj_scan_token(PRIVATE);
    }

    public boolean jj_3R_34() {
        return this.jj_scan_token(SYNTHETIC);
    }

    public boolean jj_3R_35() {
        return this.jj_scan_token(RANDOM) ? true : this.jj_scan_token(DOT);
    }

    public final void ObfuscateParameter() throws ZKMScriptParseException {
        ASTObfuscateParameter obfuscateParameter = new ASTObfuscateParameter();
        boolean flag = true;
        this.jjtree.openNodeScope(obfuscateParameter);
        try {
            switch (this.jj_nt.kind) {
                case 110:
                case 143: {
                    this.ChangeLogInParameter();
                    break;
                }
                case 103:
                case 115: {
                    this.ChangeLogOutParameter();
                    break;
                }
                case 150: {
                    this.EncryptParameter();
                    break;
                }
                case 160: {
                    this.EncryptIntegerConstantsParameter();
                    break;
                }
                case 148: {
                    this.EncryptLongConstantsParameter();
                    break;
                }
                case 101: {
                    this.ObfuscateFlowParameter();
                    break;
                }
                case 135: {
                    this.ObfuscateParametersParameter();
                    break;
                }
                case 168: {
                    this.AggressiveOverloadParameter();
                    break;
                }
                case 133: {
                    this.KeepInnerClassesParameter();
                    break;
                }
                case 114: {
                    this.KeepGenericsParameter();
                    break;
                }
                case 95: {
                    this.LineNumbersParameter();
                    break;
                }
                case 104: {
                    this.LocalVariablesParameter();
                    break;
                }
                case 113: {
                    this.MethodParametersParameter();
                    break;
                }
                case 185: {
                    this.CollapsePackages();
                    break;
                }
                case 116: {
                    this.LegalIdsParameter();
                    break;
                }
                case 128: {
                    this.NewNameCharactersParameter();
                    break;
                }
                case 106: {
                    this.NewNamesPrefixParameter();
                    break;
                }
                case 85: {
                    this.RandomizeParameter();
                    break;
                }
                case 117: {
                    this.EnhancedIncrementalParameter();
                    break;
                }
                case 201: {
                    this.DeriveGroupingsFromChangeLogParameter();
                    break;
                }
                case 105: {
                    this.HideFieldNamesParameter();
                    break;
                }
                case 149: {
                    this.HideStaticMethodNamesParameter();
                    break;
                }
                case 145: {
                    this.ExceptionObfuscationParameter();
                    break;
                }
                case 151: {
                    this.AutoReflectionPackageParameter();
                    break;
                }
                case 134: {
                    this.AutoReflectionHashParameter();
                    break;
                }
                case 156: {
                    this.AutoReflectionParameter();
                    break;
                }
                case 78: {
                    this.PreverifyParameter();
                    break;
                }
                case 121: {
                    this.MakeClassesPublicParameter();
                    break;
                }
                case 124: {
                    this.KeepBalancedLocksParameter();
                    break;
                }
                case 136: {
                    this.MixedCaseClassNamesParameter();
                    break;
                }
                case 112: {
                    this.UniqueClassNamesParameter();
                    break;
                }
                case 122: {
                    this.UniqueMethodNamesParameter();
                    break;
                }
                case 139: {
                    this.ObfuscateReferencesParameter();
                    break;
                }
                case 188: {
                    this.ObfuscateReferenceStructuresParameter();
                    break;
                }
                case 175: {
                    this.ObfuscateReferencesPackageParameter();
                    break;
                }
                case 147: {
                    this.AssumeRuntimeVersionParameter();
                    break;
                }
                case 183: {
                    this.AllowMethodParameterChangesParameter();
                    break;
                }
                case 155: {
                    this.MethodParameterChangesParameter();
                    break;
                }
                case 194: {
                    this.MethodParameterChangePackageParameter();
                    break;
                }
                case 131: {
                    this.NewPackageNameFileParameter();
                    break;
                }
                case 118: {
                    this.NewClassNameFileParameter();
                    break;
                }
                case 119: {
                    this.NewFieldNameFileParameter();
                    break;
                }
                case 123: {
                    this.NewMethodNameFileParameter();
                    break;
                }
                default: {
                    this.jj_la1[99] = this.jj_gen;
                    this.jj_consume_token(-1);
                    throw new ZKMScriptParseException();
                }
            }
            this.jjtree.closeNodeScope(obfuscateParameter);
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (throwable instanceof ZKMScriptParseException) {
                    throw (ZKMScriptParseException) throwable;
                }
                throw (Error) throwable;
            } catch (Throwable throwable2) {
                if (flag) {
                    this.jjtree.closeNodeScope(obfuscateParameter);
                }
                throw throwable2;
            }
        }
    }

    public boolean jj_3R_36() {
        return this.jj_scan_token(ABSTRACT);
    }

    public boolean jj_3R_37() {
        return this.jj_scan_token(NAME);
    }

    public final void ExpectedFinalHash() throws ZKMScriptParseException {
        ASTExpectedFinalHash expectedFinalHash = new ASTExpectedFinalHash();
        boolean flag = true;
        this.jjtree.openNodeScope(expectedFinalHash);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(EXPECTED_FINAL_SHA256);
            this.jj_consume_token(ASSIGN);
            this.StringLiteral();
            this.jjtree.closeNodeScope(expectedFinalHash);
            flag = false;
            expectedFinalHash.setParameterName(zkmScriptToken.image);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(expectedFinalHash);
            }
        }
    }

    public final void LineNumberParameterType() throws ZKMScriptParseException {
        ASTLineNumberParameterType lineNumberParameterType = new ASTLineNumberParameterType();
        boolean flag = true;
        this.jjtree.openNodeScope(lineNumberParameterType);

        try {
            switch (this.jj_nt.kind) {
                case KEEP:
                    ZKMScriptToken zkmScriptToken2 = this.jj_consume_token(KEEP);
                    this.jjtree.closeNodeScope(lineNumberParameterType);
                    flag = false;
                    lineNumberParameterType.setValue(zkmScriptToken2.image);
                    break;
                case DELETE:
                    ZKMScriptToken zkmScriptToken1 = this.jj_consume_token(DELETE);
                    this.jjtree.closeNodeScope(lineNumberParameterType);
                    flag = false;
                    lineNumberParameterType.setValue(zkmScriptToken1.image);
                    break;
                case SCRAMBLE:
                    ZKMScriptToken zkmScriptToken = this.jj_consume_token(SCRAMBLE);
                    this.jjtree.closeNodeScope(lineNumberParameterType);
                    flag = false;
                    lineNumberParameterType.setValue(zkmScriptToken.image);
                    break;
                default:
                    this.jj_la1[131] = this.jj_gen;
                    this.jj_consume_token(-1);
                    throw new ZKMScriptParseException();
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(lineNumberParameterType);
            }
        }
    }

    public boolean jj_3R_38() {
        return this.jj_scan_token(STAR);
    }

    public boolean jj_3R_39() {
        return this.jj_3R_143();
    }

    public final ZKMScriptSimpleNode ObfuscateFlowExcludeStatement() throws ZKMScriptParseException {
        ASTObfuscateFlowExcludeStatement obfuscateFlowExcludeStatement = new ASTObfuscateFlowExcludeStatement();
        boolean flag = true;
        this.jjtree.openNodeScope(obfuscateFlowExcludeStatement);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(OBFUSCATE_FLOW_EXCLUDE);
            this.currentStatementKind = 144;
            this.RenameFilterParameter();
            ZKMScriptToken zkmScriptToken1 = this.jj_nt;

            while (true) {
                switch (zkmScriptToken1.kind) {
                    case AND:
                        this.jj_consume_token(AND);
                        this.RenameFilterParameter();
                        zkmScriptToken1 = this.jj_nt;
                        break;
                    default:
                        this.jj_la1[18] = this.jj_gen;
                        this.jj_consume_token(SEMICOLON);
                        this.jjtree.closeNodeScope(obfuscateFlowExcludeStatement);
                        flag = false;
                        obfuscateFlowExcludeStatement.setLineNumber(zkmScriptToken.endLine);
                        return obfuscateFlowExcludeStatement;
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
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(obfuscateFlowExcludeStatement);
            }
        }
    }

    public boolean jj_3R_40() {
        return this.jj_scan_token(RANDOM);
    }

    public boolean jj_3R_41() {
        return this.jj_scan_token(RANDOMIZE);
    }

    public final void AndFileFilterComponent() throws ZKMScriptParseException {
        ASTAndFileFilterComponent andFileFilterComponent = new ASTAndFileFilterComponent();
        boolean flag = true;
        this.jjtree.openNodeScope(andFileFilterComponent);
        try {
            this.jj_consume_token(35);
            switch (this.jj_nt.kind) {
                case 210: {
                    this.FileFilterComponent();
                    break;
                }
                case 25: {
                    this.NegatedFileFilterComponent();
                    break;
                }
                default: {
                    this.jj_la1[14] = this.jj_gen;
                    this.jj_consume_token(-1);
                    throw new ZKMScriptParseException();
                }
            }
            this.jjtree.closeNodeScope(andFileFilterComponent);
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (throwable instanceof ZKMScriptParseException) {
                    throw (ZKMScriptParseException) throwable;
                }
                throw (Error) throwable;
            } catch (Throwable throwable2) {
                if (flag) {
                    this.jjtree.closeNodeScope(andFileFilterComponent);
                }
                throw throwable2;
            }
        }
    }

    public final void IntegerEncryptionType() throws ZKMScriptParseException {
        ASTIntegerEncryptionType integerEncryptionType = new ASTIntegerEncryptionType();
        boolean flag = true;
        this.jjtree.openNodeScope(integerEncryptionType);

        try {
            switch (this.jj_nt.kind) {
                case 43:
                    ZKMScriptToken zkmScriptToken2 = this.jj_consume_token(43);
                    this.jjtree.closeNodeScope(integerEncryptionType);
                    flag = false;
                    integerEncryptionType.setValue(zkmScriptToken2.image);
                    break;
                case NORMAL:
                    ZKMScriptToken zkmScriptToken1 = this.jj_consume_token(NORMAL);
                    this.jjtree.closeNodeScope(integerEncryptionType);
                    flag = false;
                    integerEncryptionType.setValue(zkmScriptToken1.image);
                    break;
                case 90:
                    ZKMScriptToken zkmScriptToken = this.jj_consume_token(90);
                    this.jjtree.closeNodeScope(integerEncryptionType);
                    flag = false;
                    integerEncryptionType.setValue(zkmScriptToken.image);
                    break;
                default:
                    this.jj_la1[129] = this.jj_gen;
                    this.jj_consume_token(-1);
                    throw new ZKMScriptParseException();
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(integerEncryptionType);
            }
        }
    }

    public boolean jj_3R_42() {
        return this.jj_scan_token(RANDOM);
    }

    public boolean jj_3R_43() {
        return this.jj_scan_token(ANNOTATION);
    }

    public boolean jj_3R_44() {
        return this.jj_scan_token(NAME);
    }

    public boolean jj_3R_45() {
        ZKMScriptToken zkmScriptToken = this.jj_scanpos;
        if (this.jj_3R_110()) {
            this.jj_scanpos = zkmScriptToken;
            if (this.jj_3R_86()) {
                return true;
            }
        }

        return false;
    }

    public boolean jj_3R_46() {
        return this.jj_scan_token(LIGHT);
    }

    public boolean jj_3R_47() {
        return this.jj_scan_token(LIGHT);
    }

    public boolean jj_3R_48() {
        return this.jj_scan_token(RANDOM);
    }

    public final ZKMScriptSimpleNode ObfuscateReferencesIncludeStatement() throws ZKMScriptParseException {
        ASTObfuscateReferencesIncludeStatement obfuscateReferencesIncludeStatement = new ASTObfuscateReferencesIncludeStatement();
        boolean flag = true;
        this.jjtree.openNodeScope(obfuscateReferencesIncludeStatement);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(OBFUSCATE_REFERENCES_INCLUDE);
            this.currentStatementKind = 180;
            switch (this.jj_nt.kind) {
                case CONTAINED_IN:
                    this.ContainedInClause();
                    break;
                default:
                    this.jj_la1[34] = this.jj_gen;
            }

            this.RenameFilterParameter();
            ZKMScriptToken zkmScriptToken1 = this.jj_nt;

            while (true) {
                switch (zkmScriptToken1.kind) {
                    case AND:
                        this.jj_consume_token(AND);
                        switch (this.jj_nt.kind) {
                            case CONTAINED_IN:
                                this.ContainedInClause();
                                break;
                            default:
                                this.jj_la1[36] = this.jj_gen;
                        }

                        this.RenameFilterParameter();
                        zkmScriptToken1 = this.jj_nt;
                        break;
                    default:
                        this.jj_la1[35] = this.jj_gen;
                        this.jj_consume_token(SEMICOLON);
                        this.jjtree.closeNodeScope(obfuscateReferencesIncludeStatement);
                        flag = false;
                        obfuscateReferencesIncludeStatement.setLineNumber(zkmScriptToken.endLine);
                        return obfuscateReferencesIncludeStatement;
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
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(obfuscateReferencesIncludeStatement);
            }
        }
    }

    public final void AndFieldSpecifier() throws ZKMScriptParseException {
        ASTAndFieldSpecifier andFieldSpecifier = new ASTAndFieldSpecifier();
        boolean flag = true;
        this.jjtree.openNodeScope(andFieldSpecifier);
        try {
            this.ComplexFieldSpecifier();
            ZKMScriptToken zkmScriptToken = this.jj_nt;
            block7:
            while (true) {
                switch (zkmScriptToken.kind) {
                    case 35: {
                        break;
                    }
                    default: {
                        this.jj_la1[164] = this.jj_gen;
                        break block7;
                    }
                }
                this.jj_consume_token(35);
                this.ComplexFieldSpecifier();
                zkmScriptToken = this.jj_nt;
            }
            this.jjtree.closeNodeScope(andFieldSpecifier);
            return;
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (!(throwable instanceof ZKMScriptParseException)) throw (Error) throwable;
                throw (ZKMScriptParseException) throwable;
            } catch (Throwable throwable2) {
                if (!flag) throw throwable2;
                this.jjtree.closeNodeScope(andFieldSpecifier);
                throw throwable2;
            }
        }
    }

    public final void Type() throws ZKMScriptParseException {
        ZKMScriptASTType zkmScriptASTType = new ZKMScriptASTType();
        boolean flag = true;
        this.jjtree.openNodeScope(zkmScriptASTType);

        try {
            switch (this.jj_nt.kind) {
                case 37:
                    ZKMScriptToken zkmScriptToken26 = this.jj_consume_token(37);
                    this.jjtree.closeNodeScope(zkmScriptASTType);
                    flag = false;
                    zkmScriptASTType.setValue(zkmScriptToken26.image);
                    break;
                case OPEN:
                    ZKMScriptToken zkmScriptToken25 = this.jj_consume_token(OPEN);
                    this.jjtree.closeNodeScope(zkmScriptASTType);
                    flag = false;
                    zkmScriptASTType.setValue(zkmScriptToken25.image);
                    break;
                case ENUM:
                    ZKMScriptToken zkmScriptToken24 = this.jj_consume_token(ENUM);
                    this.jjtree.closeNodeScope(zkmScriptASTType);
                    flag = false;
                    zkmScriptASTType.setValue(zkmScriptToken24.image);
                    break;
                case KEEP:
                    ZKMScriptToken zkmScriptToken23 = this.jj_consume_token(KEEP);
                    this.jjtree.closeNodeScope(zkmScriptASTType);
                    flag = false;
                    zkmScriptASTType.setValue(zkmScriptToken23.image);
                    break;
                case 43:
                    ZKMScriptToken zkmScriptToken22 = this.jj_consume_token(43);
                    this.jjtree.closeNodeScope(zkmScriptASTType);
                    flag = false;
                    zkmScriptASTType.setValue(zkmScriptToken22.image);
                    break;
                case TRIM:
                    ZKMScriptToken zkmScriptToken21 = this.jj_consume_token(TRIM);
                    this.jjtree.closeNodeScope(zkmScriptASTType);
                    flag = false;
                    zkmScriptASTType.setValue(zkmScriptToken21.image);
                    break;
                case PRINT:
                    ZKMScriptToken zkmScriptToken20 = this.jj_consume_token(PRINT);
                    this.jjtree.closeNodeScope(zkmScriptASTType);
                    flag = false;
                    zkmScriptASTType.setValue(zkmScriptToken20.image);
                    break;
                case LIGHT:
                    ZKMScriptToken zkmScriptToken19 = this.jj_consume_token(LIGHT);
                    this.jjtree.closeNodeScope(zkmScriptASTType);
                    flag = false;
                    zkmScriptASTType.setValue(zkmScriptToken19.image);
                    break;
                case 48:
                    ZKMScriptToken zkmScriptToken18 = this.jj_consume_token(48);
                    this.jjtree.closeNodeScope(zkmScriptASTType);
                    flag = false;
                    zkmScriptASTType.setValue(zkmScriptToken18.image);
                    break;
                case ASCII:
                    ZKMScriptToken zkmScriptToken17 = this.jj_consume_token(ASCII);
                    this.jjtree.closeNodeScope(zkmScriptASTType);
                    flag = false;
                    zkmScriptASTType.setValue(zkmScriptToken17.image);
                    break;
                case BRIDGE:
                    ZKMScriptToken zkmScriptToken16 = this.jj_consume_token(BRIDGE);
                    this.jjtree.closeNodeScope(zkmScriptASTType);
                    flag = false;
                    zkmScriptASTType.setValue(zkmScriptToken16.image);
                    break;
                case SEARCH:
                    ZKMScriptToken zkmScriptToken15 = this.jj_consume_token(SEARCH);
                    this.jjtree.closeNodeScope(zkmScriptASTType);
                    flag = false;
                    zkmScriptASTType.setValue(zkmScriptToken15.image);
                    break;
                case DELETE:
                    ZKMScriptToken zkmScriptToken14 = this.jj_consume_token(DELETE);
                    this.jjtree.closeNodeScope(zkmScriptASTType);
                    flag = false;
                    zkmScriptASTType.setValue(zkmScriptToken14.image);
                    break;
                case NORMAL:
                    ZKMScriptToken zkmScriptToken13 = this.jj_consume_token(NORMAL);
                    this.jjtree.closeNodeScope(zkmScriptASTType);
                    flag = false;
                    zkmScriptASTType.setValue(zkmScriptToken13.image);
                    break;
                case RANDOM:
                    ZKMScriptToken zkmScriptToken12 = this.jj_consume_token(RANDOM);
                    this.jjtree.closeNodeScope(zkmScriptASTType);
                    flag = false;
                    zkmScriptASTType.setValue(zkmScriptToken12.image);
                    break;
                case EXCLUDE:
                    ZKMScriptToken zkmScriptToken11 = this.jj_consume_token(EXCLUDE);
                    this.jjtree.closeNodeScope(zkmScriptASTType);
                    flag = false;
                    zkmScriptASTType.setValue(zkmScriptToken11.image);
                    break;
                case EXECUTE:
                    ZKMScriptToken zkmScriptToken10 = this.jj_consume_token(EXECUTE);
                    this.jjtree.closeNodeScope(zkmScriptASTType);
                    flag = false;
                    zkmScriptASTType.setValue(zkmScriptToken10.image);
                    break;
                case SCRAMBLE:
                    ZKMScriptToken zkmScriptToken9 = this.jj_consume_token(SCRAMBLE);
                    this.jjtree.closeNodeScope(zkmScriptASTType);
                    flag = false;
                    zkmScriptASTType.setValue(zkmScriptToken9.image);
                    break;
                case ENHANCED:
                    ZKMScriptToken zkmScriptToken8 = this.jj_consume_token(ENHANCED);
                    this.jjtree.closeNodeScope(zkmScriptASTType);
                    flag = false;
                    zkmScriptASTType.setValue(zkmScriptToken8.image);
                    break;
                case SYNTHETIC:
                    ZKMScriptToken zkmScriptToken7 = this.jj_consume_token(SYNTHETIC);
                    this.jjtree.closeNodeScope(zkmScriptASTType);
                    flag = false;
                    zkmScriptASTType.setValue(zkmScriptToken7.image);
                    break;
                case CLASSPATH:
                    ZKMScriptToken zkmScriptToken6 = this.jj_consume_token(CLASSPATH);
                    this.jjtree.closeNodeScope(zkmScriptASTType);
                    flag = false;
                    zkmScriptASTType.setValue(zkmScriptToken6.image);
                    break;
                case OBFUSCATE:
                    ZKMScriptToken zkmScriptToken5 = this.jj_consume_token(OBFUSCATE);
                    this.jjtree.closeNodeScope(zkmScriptASTType);
                    flag = false;
                    zkmScriptASTType.setValue(zkmScriptToken5.image);
                    break;
                case RANDOMIZE:
                    ZKMScriptToken zkmScriptToken4 = this.jj_consume_token(RANDOMIZE);
                    this.jjtree.closeNodeScope(zkmScriptASTType);
                    flag = false;
                    zkmScriptASTType.setValue(zkmScriptToken4.image);
                    break;
                case GROUPINGS:
                    ZKMScriptToken zkmScriptToken3 = this.jj_consume_token(GROUPINGS);
                    this.jjtree.closeNodeScope(zkmScriptASTType);
                    flag = false;
                    zkmScriptASTType.setValue(zkmScriptToken3.image);
                    break;
                case ANNOTATION:
                    ZKMScriptToken zkmScriptToken2 = this.jj_consume_token(ANNOTATION);
                    this.jjtree.closeNodeScope(zkmScriptASTType);
                    flag = false;
                    zkmScriptASTType.setValue(zkmScriptToken2.image);
                    break;
                case 90:
                    ZKMScriptToken zkmScriptToken1 = this.jj_consume_token(90);
                    this.jjtree.closeNodeScope(zkmScriptASTType);
                    flag = false;
                    zkmScriptASTType.setValue(zkmScriptToken1.image);
                    break;
                case NAME:
                    ZKMScriptToken zkmScriptToken = this.jj_consume_token(NAME);
                    this.jjtree.closeNodeScope(zkmScriptASTType);
                    flag = false;
                    zkmScriptASTType.setValue(zkmScriptToken.image);
                    break;
                default:
                    this.jj_la1[183] = this.jj_gen;
                    this.jj_consume_token(-1);
                    throw new ZKMScriptParseException();
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(zkmScriptASTType);
            }
        }
    }

    public boolean jj_2_7() {
        this.jj_la = Integer.MAX_VALUE;
        this.jj_lastpos = this.jj_scanpos = this.token;

        try {
            return !this.jj_3_18();
        } catch (ZKMScriptParserLookaheadSuccess zkmScriptParserLookaheadSuccess) {} finally {
            this.jj_save(11, Integer.MAX_VALUE);
        }

        return true;
    }

    public boolean jj_2_8() {
        this.jj_la = Integer.MAX_VALUE;
        this.jj_lastpos = this.jj_scanpos = this.token;

        try {
            return !this.jj_3R_154();
        } catch (ZKMScriptParserLookaheadSuccess zkmScriptParserLookaheadSuccess) {} finally {
            this.jj_save(16, Integer.MAX_VALUE);
        }

        return true;
    }

    public boolean jj_3R_49() {
        return this.jj_scan_token(STAR);
    }

    public final ZKMScriptSimpleNode DefaultMethodParameterChangesExcludeInput() throws ZKMScriptParseException {
        ASTDefaultMethodParameterChangesExcludeInput defaultMethodParameterChangesExcludeInput = new ASTDefaultMethodParameterChangesExcludeInput();
        boolean flag = true;
        this.jjtree.openNodeScope(defaultMethodParameterChangesExcludeInput);

        try {
            switch (this.jj_nt.kind) {
                case BOM:
                    this.jj_consume_token(BOM);
                    break;
                default:
                    this.jj_la1[60] = this.jj_gen;
            }

            switch (this.jj_nt.kind) {
                case METHOD_PARAMETER_CHANGES_EXCLUDE:
                    this.DefaultMethodParameterChangesExcludeStatement();
                    break;
                default:
                    this.jj_la1[61] = this.jj_gen;
            }

            this.jj_consume_token(EOF);
            this.jjtree.closeNodeScope(defaultMethodParameterChangesExcludeInput);
            flag = false;
            return defaultMethodParameterChangesExcludeInput;
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(defaultMethodParameterChangesExcludeInput);
            }
        }
    }

    public boolean jj_3R_50() {
        return this.jj_scan_token(EXECUTE);
    }

    public boolean jj_3R_51() {
        return this.jj_scan_token(DOT);
    }

    public final void ObfuscateReferencesType() throws ZKMScriptParseException {
        ASTObfuscateReferencesType obfuscateReferencesType = new ASTObfuscateReferencesType();
        boolean flag = true;
        this.jjtree.openNodeScope(obfuscateReferencesType);

        try {
            switch (this.jj_nt.kind) {
                case 43:
                    ZKMScriptToken zkmScriptToken1 = this.jj_consume_token(43);
                    this.jjtree.closeNodeScope(obfuscateReferencesType);
                    flag = false;
                    obfuscateReferencesType.setValue(zkmScriptToken1.image);
                    break;
                case NORMAL:
                    ZKMScriptToken zkmScriptToken = this.jj_consume_token(NORMAL);
                    this.jjtree.closeNodeScope(obfuscateReferencesType);
                    flag = false;
                    obfuscateReferencesType.setValue(zkmScriptToken.image);
                    break;
                default:
                    this.jj_la1[124] = this.jj_gen;
                    this.jj_consume_token(-1);
                    throw new ZKMScriptParseException();
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(obfuscateReferencesType);
            }
        }
    }

    public boolean jj_3R_52() {
        return this.jj_scan_token(43);
    }

    public final void DeleteUnknownAttributesParameter() throws ZKMScriptParseException {
        ASTDeleteUnknownAttributesParameter deleteUnknownAttributesParameter = new ASTDeleteUnknownAttributesParameter();
        boolean flag = true;
        this.jjtree.openNodeScope(deleteUnknownAttributesParameter);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(DELETE_UNKNOWN_ATTRIBUTES);
            this.jj_consume_token(ASSIGN);
            this.Boolean();
            this.jjtree.closeNodeScope(deleteUnknownAttributesParameter);
            flag = false;
            deleteUnknownAttributesParameter.setParameterName(zkmScriptToken.image);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(deleteUnknownAttributesParameter);
            }
        }
    }

    public boolean jj_3R_53() {
        ZKMScriptToken zkmScriptToken = this.jj_scanpos;
        if (this.jj_3R_155()) {
            this.jj_scanpos = zkmScriptToken;
            if (this.jj_3R_265()) {
                this.jj_scanpos = zkmScriptToken;
                if (this.jj_3R_172()) {
                    this.jj_scanpos = zkmScriptToken;
                    if (this.jj_3R_84()) {
                        this.jj_scanpos = zkmScriptToken;
                        if (this.jj_3R_69()) {
                            this.jj_scanpos = zkmScriptToken;
                            if (this.jj_3R_41()) {
                                this.jj_scanpos = zkmScriptToken;
                                if (this.jj_3R_200()) {
                                    this.jj_scanpos = zkmScriptToken;
                                    if (this.jj_3R_16()) {
                                        this.jj_scanpos = zkmScriptToken;
                                        if (this.jj_3R_60()) {
                                            this.jj_scanpos = zkmScriptToken;
                                            if (this.jj_3R_98()) {
                                                this.jj_scanpos = zkmScriptToken;
                                                if (this.jj_3R_201()) {
                                                    this.jj_scanpos = zkmScriptToken;
                                                    if (this.jj_3R_90()) {
                                                        this.jj_scanpos = zkmScriptToken;
                                                        if (this.jj_3R_193()) {
                                                            this.jj_scanpos = zkmScriptToken;
                                                            if (this.jj_3R_62()) {
                                                                this.jj_scanpos = zkmScriptToken;
                                                                if (this.jj_3R_85()) {
                                                                    this.jj_scanpos = zkmScriptToken;
                                                                    if (this.jj_3R_199()) {
                                                                        this.jj_scanpos = zkmScriptToken;
                                                                        if (this.jj_3R_47()) {
                                                                            this.jj_scanpos = zkmScriptToken;
                                                                            if (this.jj_3R_183()) {
                                                                                this.jj_scanpos = zkmScriptToken;
                                                                                if (this.jj_3R_148()) {
                                                                                    this.jj_scanpos = zkmScriptToken;
                                                                                    if (this.jj_3R_269()) {
                                                                                        this.jj_scanpos = zkmScriptToken;
                                                                                        if (this.jj_3R_94()) {
                                                                                            this.jj_scanpos = zkmScriptToken;
                                                                                            if (this.jj_3R_242()) {
                                                                                                this.jj_scanpos = zkmScriptToken;
                                                                                                if (this.jj_3R_227()) {
                                                                                                    this.jj_scanpos = zkmScriptToken;
                                                                                                    if (this.jj_3R_238()) {
                                                                                                        this.jj_scanpos = zkmScriptToken;
                                                                                                        if (this.jj_3R_55()) {
                                                                                                            this.jj_scanpos = zkmScriptToken;
                                                                                                            if (this.jj_3R_166()) {
                                                                                                                this.jj_scanpos = zkmScriptToken;
                                                                                                                if (this.jj_3R_20()) {
                                                                                                                    this.jj_scanpos = zkmScriptToken;
                                                                                                                    if (this.jj_3R_195()) {
                                                                                                                        this.jj_scanpos = zkmScriptToken;
                                                                                                                        if (this.jj_3R_111()) {
                                                                                                                            this.jj_scanpos = zkmScriptToken;
                                                                                                                            if (this.jj_3R_184()) {
                                                                                                                                this.jj_scanpos = zkmScriptToken;
                                                                                                                                if (this.jj_3R_275()) {
                                                                                                                                    return true;
                                                                                                                                }
                                                                                                                            }
                                                                                                                        }
                                                                                                                    }
                                                                                                                }
                                                                                                            }
                                                                                                        }
                                                                                                    }
                                                                                                }
                                                                                            }
                                                                                        }
                                                                                    }
                                                                                }
                                                                            }
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        return false;
    }

    public final void BasicMethodSignature() throws ZKMScriptParseException {
        ASTBasicMethodSignature basicMethodSignature = new ASTBasicMethodSignature();
        boolean flag = true;
        this.jjtree.openNodeScope(basicMethodSignature);
        try {
            this.ComplexMethodSpecifier();
            this.jj_consume_token(28);
            switch (this.jj_nt.kind) {
                case 23:
                case 25:
                case 27:
                case 28:
                case 32:
                case 37:
                case 39:
                case 40:
                case 42:
                case 43:
                case 45:
                case 46:
                case 47:
                case 48:
                case 51:
                case 52:
                case 56:
                case 60:
                case 61:
                case 63:
                case 64:
                case 69:
                case 71:
                case 74:
                case 77:
                case 80:
                case 81:
                case 85:
                case 86:
                case 87:
                case 90:
                case 213: {
                    this.MethodArguments();
                    break;
                }
                default: {
                    this.jj_la1[166] = this.jj_gen;
                }
            }
            this.jj_consume_token(29);
            switch (this.jj_nt.kind) {
                case 62: {
                    this.ThrowsClause();
                    break;
                }
                default: {
                    this.jj_la1[167] = this.jj_gen;
                }
            }
            this.jjtree.closeNodeScope(basicMethodSignature);
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (throwable instanceof ZKMScriptParseException) {
                    throw (ZKMScriptParseException) throwable;
                }
                throw (Error) throwable;
            } catch (Throwable throwable2) {
                if (flag) {
                    this.jjtree.closeNodeScope(basicMethodSignature);
                }
                throw throwable2;
            }
        }
    }

    public boolean jj_3R_54() {
        return this.jj_scan_token(PACKAGE) ? true : this.jj_scan_token(DOT);
    }

    public final void HideFieldNamesParameter() throws ZKMScriptParseException {
        ASTHideFieldNamesParameter hideFieldNamesParameter = new ASTHideFieldNamesParameter();
        boolean flag = true;
        this.jjtree.openNodeScope(hideFieldNamesParameter);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(HIDE_FIELD_NAMES);
            this.jj_consume_token(ASSIGN);
            this.Boolean();
            this.jjtree.closeNodeScope(hideFieldNamesParameter);
            flag = false;
            hideFieldNamesParameter.setParameterName(zkmScriptToken.image);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(hideFieldNamesParameter);
            }
        }
    }

    public boolean jj_3R_55() {
        return this.jj_scan_token(SYNTHETIC);
    }

    public void jj_save(int index, int value) {
        com.zelix.klassmaster.script.ZKMScriptParserJJCalls zkmScriptParserJJCalls1 = null;
        ZKMScriptParserJJCalls zkmScriptParserJJCalls = this.jj_2_rtns[index];
        int bc = zkmScriptParserJJCalls.gen;

        int bd;
        while (true) {
            if (bc <= this.jj_gen) {
                zkmScriptParserJJCalls1 = zkmScriptParserJJCalls;
                bd = this.jj_gen;
                break;
            }

            if (zkmScriptParserJJCalls.next == null) {
                zkmScriptParserJJCalls = zkmScriptParserJJCalls.next = new ZKMScriptParserJJCalls();
                zkmScriptParserJJCalls1 = zkmScriptParserJJCalls;
                bd = this.jj_gen;
                break;
            }

            zkmScriptParserJJCalls = zkmScriptParserJJCalls.next;
            bc = zkmScriptParserJJCalls.gen;
        }

        zkmScriptParserJJCalls1.gen = bd + value - this.jj_la;
        zkmScriptParserJJCalls.first = this.token;
        zkmScriptParserJJCalls.arg = value;
    }

    public boolean jj_3R_56() {
        return this.jj_scan_token(DELETE);
    }

    public final ZKMScriptSimpleNode LongEncryptionExcludeStatement() throws ZKMScriptParseException {
        ASTLongEncryptionExcludeStatement longEncryptionExcludeStatement = new ASTLongEncryptionExcludeStatement();
        boolean flag = true;
        this.jjtree.openNodeScope(longEncryptionExcludeStatement);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(LONG_ENCRYPTION_EXCLUDE);
            this.currentStatementKind = 152;
            this.RenameFilterParameter();
            ZKMScriptToken zkmScriptToken1 = this.jj_nt;

            while (true) {
                switch (zkmScriptToken1.kind) {
                    case AND:
                        this.jj_consume_token(AND);
                        this.RenameFilterParameter();
                        zkmScriptToken1 = this.jj_nt;
                        break;
                    default:
                        this.jj_la1[26] = this.jj_gen;
                        this.jj_consume_token(SEMICOLON);
                        this.jjtree.closeNodeScope(longEncryptionExcludeStatement);
                        flag = false;
                        longEncryptionExcludeStatement.setLineNumber(zkmScriptToken.endLine);
                        return longEncryptionExcludeStatement;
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
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(longEncryptionExcludeStatement);
            }
        }
    }

    public final ZKMScriptSimpleNode StringEncryptionUnexcludeStatement() throws ZKMScriptParseException {
        ASTStringEncryptionUnexcludeStatement stringEncryptionUnexcludeStatement = new ASTStringEncryptionUnexcludeStatement();
        boolean flag = true;
        this.jjtree.openNodeScope(stringEncryptionUnexcludeStatement);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(STRING_ENCRYPTION_UNEXCLUDE);
            this.currentStatementKind = 170;
            this.RenameFilterParameter();
            ZKMScriptToken zkmScriptToken1 = this.jj_nt;

            while (true) {
                switch (zkmScriptToken1.kind) {
                    case AND:
                        this.jj_consume_token(AND);
                        this.RenameFilterParameter();
                        zkmScriptToken1 = this.jj_nt;
                        break;
                    default:
                        this.jj_la1[23] = this.jj_gen;
                        this.jj_consume_token(SEMICOLON);
                        this.jjtree.closeNodeScope(stringEncryptionUnexcludeStatement);
                        flag = false;
                        stringEncryptionUnexcludeStatement.setLineNumber(zkmScriptToken.endLine);
                        return stringEncryptionUnexcludeStatement;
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
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(stringEncryptionUnexcludeStatement);
            }
        }
    }

    public boolean jj_3R_57() {
        return this.jj_3R_222();
    }

    public final ZKMScriptSimpleNode ObfuscateExceptionsExcludeStatement() throws ZKMScriptParseException {
        ASTObfuscateExceptionsExcludeStatement obfuscateExceptionsExcludeStatement = new ASTObfuscateExceptionsExcludeStatement();
        boolean flag = true;
        this.jjtree.openNodeScope(obfuscateExceptionsExcludeStatement);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(OBFUSCATE_EXCEPTIONS_EXCLUDE);
            this.currentStatementKind = 173;
            this.RenameFilterParameter();
            ZKMScriptToken zkmScriptToken1 = this.jj_nt;

            while (true) {
                switch (zkmScriptToken1.kind) {
                    case AND:
                        this.jj_consume_token(AND);
                        this.RenameFilterParameter();
                        zkmScriptToken1 = this.jj_nt;
                        break;
                    default:
                        this.jj_la1[20] = this.jj_gen;
                        this.jj_consume_token(SEMICOLON);
                        this.jjtree.closeNodeScope(obfuscateExceptionsExcludeStatement);
                        flag = false;
                        obfuscateExceptionsExcludeStatement.setLineNumber(zkmScriptToken.endLine);
                        return obfuscateExceptionsExcludeStatement;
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
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(obfuscateExceptionsExcludeStatement);
            }
        }
    }

    public final void ResetAccessedByReflectionStatement() throws ZKMScriptParseException {
        ASTResetAccessedByReflectionStatement resetAccessedByReflectionStatement = new ASTResetAccessedByReflectionStatement();
        boolean flag = true;
        this.jjtree.openNodeScope(resetAccessedByReflectionStatement);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(RESET_ACCESSED_BY_REFLECTION);
            this.currentStatementKind = 171;
            this.jj_consume_token(SEMICOLON);
            this.jjtree.closeNodeScope(resetAccessedByReflectionStatement);
            flag = false;
            resetAccessedByReflectionStatement.setLineNumber(zkmScriptToken.endLine);
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(resetAccessedByReflectionStatement);
            }
        }
    }

    public boolean jj_3R_58() {
        return this.jj_scan_token(OBFUSCATE);
    }

    public boolean jj_3R_59() {
        ZKMScriptToken zkmScriptToken = this.jj_scanpos;
        if (this.jj_scan_token(BANG)) {
            this.jj_scanpos = zkmScriptToken;
        }

        return this.jj_3R_159();
    }

    public final void ContainingClause() throws ZKMScriptParseException {
        ASTContainingClause containingClause = new ASTContainingClause();
        boolean flag = true;
        this.jjtree.openNodeScope(containingClause);
        try {
            this.jj_consume_token(88);
            this.jj_consume_token(30);
            switch (this.jj_nt.kind) {
                case 23:
                case 25:
                case 27:
                case 28:
                case 37:
                case 39:
                case 40:
                case 42:
                case 43:
                case 45:
                case 46:
                case 47:
                case 48:
                case 50:
                case 51:
                case 52:
                case 54:
                case 56:
                case 57:
                case 58:
                case 59:
                case 60:
                case 61:
                case 63:
                case 64:
                case 67:
                case 68:
                case 69:
                case 71:
                case 72:
                case 73:
                case 74:
                case 75:
                case 77:
                case 80:
                case 81:
                case 82:
                case 84:
                case 85:
                case 86:
                case 87:
                case 90:
                case 99:
                case 213:
                case 214: {
                    this.ComplexMemberSpecifier();
                    break;
                }
                default: {
                    this.jj_la1[108] = this.jj_gen;
                }
            }
            this.jj_consume_token(31);
            this.jjtree.closeNodeScope(containingClause);
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (throwable instanceof ZKMScriptParseException) {
                    throw (ZKMScriptParseException) throwable;
                }
                throw (Error) throwable;
            } catch (Throwable throwable2) {
                if (flag) {
                    this.jjtree.closeNodeScope(containingClause);
                }
                throw throwable2;
            }
        }
    }

    public boolean jj_3R_60() {
        return this.jj_scan_token(DELETE);
    }

    public final void ResetClassInitializationOrderStatement() throws ZKMScriptParseException {
        ASTResetClassInitializationOrderStatement resetClassInitializationOrderStatement = new ASTResetClassInitializationOrderStatement();
        boolean flag = true;
        this.jjtree.openNodeScope(resetClassInitializationOrderStatement);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(RESET_CLASS_INITIALIZATION_ORDER);
            this.currentStatementKind = 191;
            this.jj_consume_token(SEMICOLON);
            this.jjtree.closeNodeScope(resetClassInitializationOrderStatement);
            flag = false;
            resetClassInitializationOrderStatement.setLineNumber(zkmScriptToken.endLine);
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(resetClassInitializationOrderStatement);
            }
        }
    }

    public final void ClassName() throws ZKMScriptParseException {
        ASTClassName className = new ASTClassName();
        boolean flag = true;
        this.jjtree.openNodeScope(className);

        try {
            switch (this.jj_nt.kind) {
                case STAR:
                    ZKMScriptToken zkmScriptToken29 = this.jj_consume_token(STAR);
                    className.setValue(zkmScriptToken29.image);
                    this.jjtree.closeNodeScope(className);
                    flag = false;
                    zkmScriptToken29.setParameterKind(3);
                    break;
                case 37:
                    ZKMScriptToken zkmScriptToken28 = this.jj_consume_token(37);
                    className.setValue(zkmScriptToken28.image);
                    this.jjtree.closeNodeScope(className);
                    flag = false;
                    zkmScriptToken28.setParameterKind(3);
                    break;
                case OPEN:
                    ZKMScriptToken zkmScriptToken27 = this.jj_consume_token(OPEN);
                    className.setValue(zkmScriptToken27.image);
                    this.jjtree.closeNodeScope(className);
                    flag = false;
                    zkmScriptToken27.setParameterKind(3);
                    break;
                case ENUM:
                    ZKMScriptToken zkmScriptToken26 = this.jj_consume_token(ENUM);
                    className.setValue(zkmScriptToken26.image);
                    this.jjtree.closeNodeScope(className);
                    flag = false;
                    zkmScriptToken26.setParameterKind(3);
                    break;
                case KEEP:
                    ZKMScriptToken zkmScriptToken25 = this.jj_consume_token(KEEP);
                    className.setValue(zkmScriptToken25.image);
                    this.jjtree.closeNodeScope(className);
                    flag = false;
                    zkmScriptToken25.setParameterKind(3);
                    break;
                case 43:
                    ZKMScriptToken zkmScriptToken24 = this.jj_consume_token(43);
                    className.setValue(zkmScriptToken24.image);
                    this.jjtree.closeNodeScope(className);
                    flag = false;
                    zkmScriptToken24.setParameterKind(3);
                    break;
                case TRIM:
                    ZKMScriptToken zkmScriptToken23 = this.jj_consume_token(TRIM);
                    className.setValue(zkmScriptToken23.image);
                    this.jjtree.closeNodeScope(className);
                    flag = false;
                    zkmScriptToken23.setParameterKind(3);
                    break;
                case PRINT:
                    ZKMScriptToken zkmScriptToken22 = this.jj_consume_token(PRINT);
                    className.setValue(zkmScriptToken22.image);
                    this.jjtree.closeNodeScope(className);
                    flag = false;
                    zkmScriptToken22.setParameterKind(3);
                    break;
                case LIGHT:
                    ZKMScriptToken zkmScriptToken21 = this.jj_consume_token(LIGHT);
                    className.setValue(zkmScriptToken21.image);
                    this.jjtree.closeNodeScope(className);
                    flag = false;
                    zkmScriptToken21.setParameterKind(3);
                    break;
                case 48:
                    ZKMScriptToken zkmScriptToken20 = this.jj_consume_token(48);
                    className.setValue(zkmScriptToken20.image);
                    this.jjtree.closeNodeScope(className);
                    flag = false;
                    zkmScriptToken20.setParameterKind(3);
                    break;
                case ASCII:
                    ZKMScriptToken zkmScriptToken19 = this.jj_consume_token(ASCII);
                    this.jj_consume_token(DOT);
                    className.setValue(zkmScriptToken19.image);
                    this.jjtree.closeNodeScope(className);
                    flag = false;
                    zkmScriptToken19.setParameterKind(3);
                    break;
                case BRIDGE:
                    ZKMScriptToken zkmScriptToken18 = this.jj_consume_token(BRIDGE);
                    className.setValue(zkmScriptToken18.image);
                    this.jjtree.closeNodeScope(className);
                    flag = false;
                    zkmScriptToken18.setParameterKind(3);
                    break;
                case SEARCH:
                    ZKMScriptToken zkmScriptToken17 = this.jj_consume_token(SEARCH);
                    className.setValue(zkmScriptToken17.image);
                    this.jjtree.closeNodeScope(className);
                    flag = false;
                    zkmScriptToken17.setParameterKind(3);
                    break;
                case DELETE:
                    ZKMScriptToken zkmScriptToken16 = this.jj_consume_token(DELETE);
                    className.setValue(zkmScriptToken16.image);
                    this.jjtree.closeNodeScope(className);
                    flag = false;
                    zkmScriptToken16.setParameterKind(3);
                    break;
                case NORMAL:
                    ZKMScriptToken zkmScriptToken15 = this.jj_consume_token(NORMAL);
                    className.setValue(zkmScriptToken15.image);
                    this.jjtree.closeNodeScope(className);
                    flag = false;
                    zkmScriptToken15.setParameterKind(3);
                    break;
                case RANDOM:
                    ZKMScriptToken zkmScriptToken14 = this.jj_consume_token(RANDOM);
                    className.setValue(zkmScriptToken14.image);
                    this.jjtree.closeNodeScope(className);
                    flag = false;
                    zkmScriptToken14.setParameterKind(3);
                    break;
                case EXCLUDE:
                    ZKMScriptToken zkmScriptToken13 = this.jj_consume_token(EXCLUDE);
                    className.setValue(zkmScriptToken13.image);
                    this.jjtree.closeNodeScope(className);
                    flag = false;
                    zkmScriptToken13.setParameterKind(3);
                    break;
                case EXECUTE:
                    ZKMScriptToken zkmScriptToken12 = this.jj_consume_token(EXECUTE);
                    className.setValue(zkmScriptToken12.image);
                    this.jjtree.closeNodeScope(className);
                    flag = false;
                    zkmScriptToken12.setParameterKind(3);
                    break;
                case SCRAMBLE:
                    ZKMScriptToken zkmScriptToken11 = this.jj_consume_token(SCRAMBLE);
                    className.setValue(zkmScriptToken11.image);
                    this.jjtree.closeNodeScope(className);
                    flag = false;
                    zkmScriptToken11.setParameterKind(3);
                    break;
                case ENHANCED:
                    ZKMScriptToken zkmScriptToken10 = this.jj_consume_token(ENHANCED);
                    className.setValue(zkmScriptToken10.image);
                    this.jjtree.closeNodeScope(className);
                    flag = false;
                    zkmScriptToken10.setParameterKind(3);
                    break;
                case SYNTHETIC:
                    ZKMScriptToken zkmScriptToken9 = this.jj_consume_token(SYNTHETIC);
                    className.setValue(zkmScriptToken9.image);
                    this.jjtree.closeNodeScope(className);
                    flag = false;
                    zkmScriptToken9.setParameterKind(3);
                    break;
                case CLASSPATH:
                    ZKMScriptToken zkmScriptToken8 = this.jj_consume_token(CLASSPATH);
                    className.setValue(zkmScriptToken8.image);
                    this.jjtree.closeNodeScope(className);
                    flag = false;
                    zkmScriptToken8.setParameterKind(3);
                    break;
                case OBFUSCATE:
                    ZKMScriptToken zkmScriptToken7 = this.jj_consume_token(OBFUSCATE);
                    className.setValue(zkmScriptToken7.image);
                    this.jjtree.closeNodeScope(className);
                    flag = false;
                    zkmScriptToken7.setParameterKind(3);
                    break;
                case RANDOMIZE:
                    ZKMScriptToken zkmScriptToken6 = this.jj_consume_token(RANDOMIZE);
                    className.setValue(zkmScriptToken6.image);
                    this.jjtree.closeNodeScope(className);
                    flag = false;
                    zkmScriptToken6.setParameterKind(3);
                    break;
                case GROUPINGS:
                    ZKMScriptToken zkmScriptToken5 = this.jj_consume_token(GROUPINGS);
                    className.setValue(zkmScriptToken5.image);
                    this.jjtree.closeNodeScope(className);
                    flag = false;
                    zkmScriptToken5.setParameterKind(3);
                    break;
                case ANNOTATION:
                    ZKMScriptToken zkmScriptToken4 = this.jj_consume_token(ANNOTATION);
                    className.setValue(zkmScriptToken4.image);
                    this.jjtree.closeNodeScope(className);
                    flag = false;
                    zkmScriptToken4.setParameterKind(3);
                    break;
                case 90:
                    ZKMScriptToken zkmScriptToken3 = this.jj_consume_token(90);
                    className.setValue(zkmScriptToken3.image);
                    this.jjtree.closeNodeScope(className);
                    flag = false;
                    zkmScriptToken3.setParameterKind(3);
                    break;
                case PACKAGE_INFO:
                    ZKMScriptToken zkmScriptToken2 = this.jj_consume_token(PACKAGE_INFO);
                    className.setValue(zkmScriptToken2.image);
                    this.jjtree.closeNodeScope(className);
                    flag = false;
                    zkmScriptToken2.setParameterKind(3);
                    break;
                case NAME:
                    ZKMScriptToken zkmScriptToken1 = this.jj_consume_token(NAME);
                    className.setValue(zkmScriptToken1.image);
                    this.jjtree.closeNodeScope(className);
                    flag = false;
                    zkmScriptToken1.setParameterKind(3);
                    break;
                case WILDCARD_NAME:
                    ZKMScriptToken zkmScriptToken = this.jj_consume_token(WILDCARD_NAME);
                    className.setValue(zkmScriptToken.image);
                    this.jjtree.closeNodeScope(className);
                    flag = false;
                    zkmScriptToken.setParameterKind(3);
                    break;
                default:
                    this.jj_la1[159] = this.jj_gen;
                    this.jj_consume_token(-1);
                    throw new ZKMScriptParseException();
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(className);
            }
        }
    }

    public final void NewNamesPrefixParameter() throws ZKMScriptParseException {
        ASTNewNamesPrefixParameter newNamesPrefixParameter = new ASTNewNamesPrefixParameter();
        boolean flag = true;
        this.jjtree.openNodeScope(newNamesPrefixParameter);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(NEW_NAMES_PREFIX);
            this.jj_consume_token(ASSIGN);
            this.StringLiteral();
            newNamesPrefixParameter.setParameterName(zkmScriptToken.image);
            this.jjtree.closeNodeScope(newNamesPrefixParameter);
            flag = false;
            newNamesPrefixParameter.setParameterName(zkmScriptToken.image);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(newNamesPrefixParameter);
            }
        }
    }

    public boolean jj_3R_61() {
        return this.jj_scan_token(TRIM);
    }

    public final ZKMScriptSimpleNode FixedClassesStatement() throws ZKMScriptParseException {
        ASTFixedClassesStatement fixedClassesStatement = new ASTFixedClassesStatement();
        boolean flag = true;
        this.jjtree.openNodeScope(fixedClassesStatement);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(FIXED_CLASSES);
            this.currentStatementKind = 98;
            this.RenameFilterParameter();
            ZKMScriptToken zkmScriptToken1 = this.jj_nt;

            while (true) {
                switch (zkmScriptToken1.kind) {
                    case AND:
                        this.jj_consume_token(AND);
                        this.RenameFilterParameter();
                        zkmScriptToken1 = this.jj_nt;
                        break;
                    default:
                        this.jj_la1[29] = this.jj_gen;
                        this.jj_consume_token(SEMICOLON);
                        this.jjtree.closeNodeScope(fixedClassesStatement);
                        flag = false;
                        fixedClassesStatement.setLineNumber(zkmScriptToken.endLine);
                        return fixedClassesStatement;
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
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(fixedClassesStatement);
            }
        }
    }

    public boolean jj_3R_62() {
        return this.jj_scan_token(SCRAMBLE);
    }

    public final void LinkPackageName() throws ZKMScriptParseException {
        ASTLinkPackageName linkPackageName = new ASTLinkPackageName();
        boolean flag = true;
        this.jjtree.openNodeScope(linkPackageName);
        try {
            this.LinkLiteralPackageComponent();
            while (this.jj_2_16()) {
                this.jj_consume_token(21);
                this.LinkLiteralPackageComponent();
            }
            switch (this.jj_nt.kind) {
                case 21: {
                    this.jj_consume_token(21);
                    break;
                }
                default: {
                    this.jj_la1[151] = this.jj_gen;
                }
            }
            this.jjtree.closeNodeScope(linkPackageName);
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (throwable instanceof ZKMScriptParseException) {
                    throw (ZKMScriptParseException) throwable;
                }
                throw (Error) throwable;
            } catch (Throwable throwable2) {
                if (flag) {
                    this.jjtree.closeNodeScope(linkPackageName);
                }
                throw throwable2;
            }
        }
    }

    public boolean jj_3R_63() {
        return this.jj_scan_token(OPEN) ? true : this.jj_scan_token(DOT);
    }

    public boolean jj_3R_64() {
        return this.jj_scan_token(SYNTHETIC);
    }

    public final void ModuleNameComponent() throws ZKMScriptParseException {
        ASTModuleNameComponent moduleNameComponent = new ASTModuleNameComponent();
        boolean flag = true;
        this.jjtree.openNodeScope(moduleNameComponent);

        try {
            switch (this.jj_nt.kind) {
                case STAR:
                    ZKMScriptToken zkmScriptToken30 = this.jj_consume_token(STAR);
                    moduleNameComponent.setValue(zkmScriptToken30.image);
                    this.jjtree.closeNodeScope(moduleNameComponent);
                    flag = false;
                    zkmScriptToken30.setParameterKind(1);
                    break;
                case GC:
                    ZKMScriptToken zkmScriptToken29 = this.jj_consume_token(GC);
                    moduleNameComponent.setValue(zkmScriptToken29.image);
                    this.jjtree.closeNodeScope(moduleNameComponent);
                    flag = false;
                    zkmScriptToken29.setParameterKind(1);
                    break;
                case 37:
                    ZKMScriptToken zkmScriptToken28 = this.jj_consume_token(37);
                    moduleNameComponent.setValue(zkmScriptToken28.image);
                    this.jjtree.closeNodeScope(moduleNameComponent);
                    flag = false;
                    zkmScriptToken28.setParameterKind(1);
                    break;
                case OPEN:
                    ZKMScriptToken zkmScriptToken27 = this.jj_consume_token(OPEN);
                    moduleNameComponent.setValue(zkmScriptToken27.image);
                    this.jjtree.closeNodeScope(moduleNameComponent);
                    flag = false;
                    zkmScriptToken27.setParameterKind(1);
                    break;
                case ENUM:
                    ZKMScriptToken zkmScriptToken26 = this.jj_consume_token(ENUM);
                    moduleNameComponent.setValue(zkmScriptToken26.image);
                    this.jjtree.closeNodeScope(moduleNameComponent);
                    flag = false;
                    zkmScriptToken26.setParameterKind(1);
                    break;
                case KEEP:
                    ZKMScriptToken zkmScriptToken25 = this.jj_consume_token(KEEP);
                    moduleNameComponent.setValue(zkmScriptToken25.image);
                    this.jjtree.closeNodeScope(moduleNameComponent);
                    flag = false;
                    zkmScriptToken25.setParameterKind(1);
                    break;
                case 43:
                    ZKMScriptToken zkmScriptToken24 = this.jj_consume_token(43);
                    moduleNameComponent.setValue(zkmScriptToken24.image);
                    this.jjtree.closeNodeScope(moduleNameComponent);
                    flag = false;
                    zkmScriptToken24.setParameterKind(1);
                    break;
                case TRIM:
                    ZKMScriptToken zkmScriptToken23 = this.jj_consume_token(TRIM);
                    moduleNameComponent.setValue(zkmScriptToken23.image);
                    this.jjtree.closeNodeScope(moduleNameComponent);
                    flag = false;
                    zkmScriptToken23.setParameterKind(1);
                    break;
                case PRINT:
                    ZKMScriptToken zkmScriptToken22 = this.jj_consume_token(PRINT);
                    moduleNameComponent.setValue(zkmScriptToken22.image);
                    this.jjtree.closeNodeScope(moduleNameComponent);
                    flag = false;
                    zkmScriptToken22.setParameterKind(1);
                    break;
                case LIGHT:
                    ZKMScriptToken zkmScriptToken21 = this.jj_consume_token(LIGHT);
                    moduleNameComponent.setValue(zkmScriptToken21.image);
                    this.jjtree.closeNodeScope(moduleNameComponent);
                    flag = false;
                    zkmScriptToken21.setParameterKind(1);
                    break;
                case 48:
                    ZKMScriptToken zkmScriptToken20 = this.jj_consume_token(48);
                    moduleNameComponent.setValue(zkmScriptToken20.image);
                    this.jjtree.closeNodeScope(moduleNameComponent);
                    flag = false;
                    zkmScriptToken20.setParameterKind(1);
                    break;
                case ASCII:
                    ZKMScriptToken zkmScriptToken19 = this.jj_consume_token(ASCII);
                    moduleNameComponent.setValue(zkmScriptToken19.image);
                    this.jjtree.closeNodeScope(moduleNameComponent);
                    flag = false;
                    zkmScriptToken19.setParameterKind(1);
                    break;
                case BRIDGE:
                    ZKMScriptToken zkmScriptToken18 = this.jj_consume_token(BRIDGE);
                    moduleNameComponent.setValue(zkmScriptToken18.image);
                    this.jjtree.closeNodeScope(moduleNameComponent);
                    flag = false;
                    zkmScriptToken18.setParameterKind(1);
                    break;
                case SEARCH:
                    ZKMScriptToken zkmScriptToken17 = this.jj_consume_token(SEARCH);
                    moduleNameComponent.setValue(zkmScriptToken17.image);
                    this.jjtree.closeNodeScope(moduleNameComponent);
                    flag = false;
                    zkmScriptToken17.setParameterKind(1);
                    break;
                case DELETE:
                    ZKMScriptToken zkmScriptToken16 = this.jj_consume_token(DELETE);
                    moduleNameComponent.setValue(zkmScriptToken16.image);
                    this.jjtree.closeNodeScope(moduleNameComponent);
                    flag = false;
                    zkmScriptToken16.setParameterKind(1);
                    break;
                case NORMAL:
                    ZKMScriptToken zkmScriptToken15 = this.jj_consume_token(NORMAL);
                    moduleNameComponent.setValue(zkmScriptToken15.image);
                    this.jjtree.closeNodeScope(moduleNameComponent);
                    flag = false;
                    zkmScriptToken15.setParameterKind(1);
                    break;
                case RANDOM:
                    ZKMScriptToken zkmScriptToken14 = this.jj_consume_token(RANDOM);
                    moduleNameComponent.setValue(zkmScriptToken14.image);
                    this.jjtree.closeNodeScope(moduleNameComponent);
                    flag = false;
                    zkmScriptToken14.setParameterKind(1);
                    break;
                case EXCLUDE:
                    ZKMScriptToken zkmScriptToken13 = this.jj_consume_token(EXCLUDE);
                    moduleNameComponent.setValue(zkmScriptToken13.image);
                    this.jjtree.closeNodeScope(moduleNameComponent);
                    flag = false;
                    zkmScriptToken13.setParameterKind(1);
                    break;
                case EXECUTE:
                    ZKMScriptToken zkmScriptToken12 = this.jj_consume_token(EXECUTE);
                    moduleNameComponent.setValue(zkmScriptToken12.image);
                    this.jjtree.closeNodeScope(moduleNameComponent);
                    flag = false;
                    zkmScriptToken12.setParameterKind(1);
                    break;
                case SCRAMBLE:
                    ZKMScriptToken zkmScriptToken11 = this.jj_consume_token(SCRAMBLE);
                    moduleNameComponent.setValue(zkmScriptToken11.image);
                    this.jjtree.closeNodeScope(moduleNameComponent);
                    flag = false;
                    zkmScriptToken11.setParameterKind(1);
                    break;
                case ENHANCED:
                    ZKMScriptToken zkmScriptToken10 = this.jj_consume_token(ENHANCED);
                    moduleNameComponent.setValue(zkmScriptToken10.image);
                    this.jjtree.closeNodeScope(moduleNameComponent);
                    flag = false;
                    zkmScriptToken10.setParameterKind(1);
                    break;
                case SYNTHETIC:
                    ZKMScriptToken zkmScriptToken9 = this.jj_consume_token(SYNTHETIC);
                    moduleNameComponent.setValue(zkmScriptToken9.image);
                    this.jjtree.closeNodeScope(moduleNameComponent);
                    flag = false;
                    zkmScriptToken9.setParameterKind(1);
                    break;
                case CLASSPATH:
                    ZKMScriptToken zkmScriptToken8 = this.jj_consume_token(CLASSPATH);
                    moduleNameComponent.setValue(zkmScriptToken8.image);
                    this.jjtree.closeNodeScope(moduleNameComponent);
                    flag = false;
                    zkmScriptToken8.setParameterKind(1);
                    break;
                case OBFUSCATE:
                    ZKMScriptToken zkmScriptToken7 = this.jj_consume_token(OBFUSCATE);
                    moduleNameComponent.setValue(zkmScriptToken7.image);
                    this.jjtree.closeNodeScope(moduleNameComponent);
                    flag = false;
                    zkmScriptToken7.setParameterKind(1);
                    break;
                case RANDOMIZE:
                    ZKMScriptToken zkmScriptToken6 = this.jj_consume_token(RANDOMIZE);
                    moduleNameComponent.setValue(zkmScriptToken6.image);
                    this.jjtree.closeNodeScope(moduleNameComponent);
                    flag = false;
                    zkmScriptToken6.setParameterKind(1);
                    break;
                case GROUPINGS:
                    ZKMScriptToken zkmScriptToken5 = this.jj_consume_token(GROUPINGS);
                    moduleNameComponent.setValue(zkmScriptToken5.image);
                    this.jjtree.closeNodeScope(moduleNameComponent);
                    flag = false;
                    zkmScriptToken5.setParameterKind(1);
                    break;
                case ANNOTATION:
                    ZKMScriptToken zkmScriptToken4 = this.jj_consume_token(ANNOTATION);
                    moduleNameComponent.setValue(zkmScriptToken4.image);
                    this.jjtree.closeNodeScope(moduleNameComponent);
                    flag = false;
                    zkmScriptToken4.setParameterKind(1);
                    break;
                case 90:
                    ZKMScriptToken zkmScriptToken3 = this.jj_consume_token(90);
                    moduleNameComponent.setValue(zkmScriptToken3.image);
                    this.jjtree.closeNodeScope(moduleNameComponent);
                    flag = false;
                    zkmScriptToken3.setParameterKind(1);
                    break;
                case NAME:
                    ZKMScriptToken zkmScriptToken2 = this.jj_consume_token(NAME);
                    moduleNameComponent.setValue(zkmScriptToken2.image);
                    this.jjtree.closeNodeScope(moduleNameComponent);
                    flag = false;
                    zkmScriptToken2.setParameterKind(1);
                    break;
                case WILDCARD_NAME:
                    ZKMScriptToken zkmScriptToken1 = this.jj_consume_token(WILDCARD_NAME);
                    moduleNameComponent.setValue(zkmScriptToken1.image);
                    this.jjtree.closeNodeScope(moduleNameComponent);
                    flag = false;
                    zkmScriptToken1.setParameterKind(1);
                    break;
                case MODULE_NAME:
                    ZKMScriptToken zkmScriptToken = this.jj_consume_token(MODULE_NAME);
                    moduleNameComponent.setValue(zkmScriptToken.image);
                    this.jjtree.closeNodeScope(moduleNameComponent);
                    flag = false;
                    zkmScriptToken.setParameterKind(1);
                    break;
                default:
                    this.jj_la1[149] = this.jj_gen;
                    this.jj_consume_token(-1);
                    throw new ZKMScriptParseException();
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(moduleNameComponent);
            }
        }
    }

    public boolean jj_3R_65() {
        return this.jj_scan_token(WILDCARD_NAME);
    }

    public boolean jj_3R_66() {
        return this.jj_scan_token(NORMAL);
    }

    public boolean jj_3R_67() {
        return this.jj_scan_token(LIGHT);
    }

    public final void MethodParametersParameterType() throws ZKMScriptParseException {
        ASTMethodParametersParameterType methodParametersParameterType = new ASTMethodParametersParameterType();
        boolean flag = true;
        this.jjtree.openNodeScope(methodParametersParameterType);

        try {
            switch (this.jj_nt.kind) {
                case KEEP:
                    ZKMScriptToken zkmScriptToken5 = this.jj_consume_token(KEEP);
                    this.jjtree.closeNodeScope(methodParametersParameterType);
                    flag = false;
                    methodParametersParameterType.setValue(zkmScriptToken5.image);
                    break;
                case DELETE:
                    ZKMScriptToken zkmScriptToken4 = this.jj_consume_token(DELETE);
                    this.jjtree.closeNodeScope(methodParametersParameterType);
                    flag = false;
                    methodParametersParameterType.setValue(zkmScriptToken4.image);
                    break;
                case OBFUSCATE:
                    ZKMScriptToken zkmScriptToken3 = this.jj_consume_token(OBFUSCATE);
                    this.jjtree.closeNodeScope(methodParametersParameterType);
                    flag = false;
                    methodParametersParameterType.setValue(zkmScriptToken3.image);
                    break;
                case KEEP_VISIBLE:
                    ZKMScriptToken zkmScriptToken2 = this.jj_consume_token(KEEP_VISIBLE);
                    this.jjtree.closeNodeScope(methodParametersParameterType);
                    flag = false;
                    methodParametersParameterType.setValue(zkmScriptToken2.image);
                    break;
                case KEEP_IF_NOT_OBFUSCATED:
                    ZKMScriptToken zkmScriptToken1 = this.jj_consume_token(KEEP_IF_NOT_OBFUSCATED);
                    this.jjtree.closeNodeScope(methodParametersParameterType);
                    flag = false;
                    methodParametersParameterType.setValue(zkmScriptToken1.image);
                    break;
                case KEEP_VISIBLE_IF_NOT_OBFUSCATED:
                    ZKMScriptToken zkmScriptToken = this.jj_consume_token(KEEP_VISIBLE_IF_NOT_OBFUSCATED);
                    this.jjtree.closeNodeScope(methodParametersParameterType);
                    flag = false;
                    methodParametersParameterType.setValue(zkmScriptToken.image);
                    break;
                default:
                    this.jj_la1[133] = this.jj_gen;
                    this.jj_consume_token(-1);
                    throw new ZKMScriptParseException();
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(methodParametersParameterType);
            }
        }
    }

    public final void RenameFilterParameter() throws ZKMScriptParseException {
        ASTRenameFilterParameter renameFilterParameter = new ASTRenameFilterParameter();
        boolean flag = true;
        this.jjtree.openNodeScope(renameFilterParameter);
        try {
            block89:
            {
                if (this.jj_2_15()) {
                    this.ComplexModuleSpecifier();
                } else if (this.jj_2_9()) {
                    this.ComplexPackageSpecifier();
                } else if (this.jj_2_8()) {
                    this.StandAloneAnnotation();
                } else if (this.jj_2_19()) {
                    this.ReferencingAnnotation();
                    this.jj_consume_token(28);
                    this.ReferencingAnnotationComponentName();
                    this.jj_consume_token(15);
                    if (this.jj_2_26()) {
                        this.ComplexPackageSpecifier();
                    }
                    this.ComplexClassSpecifier();
                    this.jj_consume_token(29);
                    switch (this.jj_nt.kind) {
                        case 66: {
                            this.ExtendsClause();
                            break;
                        }
                        default: {
                            this.jj_la1[79] = this.jj_gen;
                        }
                    }
                    switch (this.jj_nt.kind) {
                        case 91: {
                            this.ImplementsClause();
                            break;
                        }
                        default: {
                            this.jj_la1[80] = this.jj_gen;
                        }
                    }
                    block8:
                    switch (this.jj_nt.kind) {
                        case 23:
                        case 25:
                        case 27:
                        case 28:
                        case 37:
                        case 39:
                        case 40:
                        case 42:
                        case 43:
                        case 45:
                        case 46:
                        case 47:
                        case 48:
                        case 50:
                        case 51:
                        case 52:
                        case 54:
                        case 56:
                        case 57:
                        case 58:
                        case 59:
                        case 60:
                        case 61:
                        case 63:
                        case 64:
                        case 67:
                        case 68:
                        case 69:
                        case 71:
                        case 72:
                        case 73:
                        case 74:
                        case 75:
                        case 77:
                        case 80:
                        case 81:
                        case 82:
                        case 84:
                        case 85:
                        case 86:
                        case 87:
                        case 90:
                        case 99:
                        case 213:
                        case 214: {
                            if (this.jj_2_6()) {
                                this.MemberComplexAnnotationSpecifier();
                            }
                            while (this.jj_2_22()) {
                                switch (this.jj_nt.kind) {
                                    case 40:
                                    case 50:
                                    case 52:
                                    case 57:
                                    case 58:
                                    case 59:
                                    case 67:
                                    case 68:
                                    case 72:
                                    case 75:
                                    case 77:
                                    case 82:
                                    case 84:
                                    case 99: {
                                        this.MemberModifier();
                                        continue;
                                    }
                                    case 25: {
                                        this.NegatedMemberModifier();
                                        continue;
                                    }
                                }
                                this.jj_la1[81] = this.jj_gen;
                                this.jj_consume_token(-1);
                                throw new ZKMScriptParseException();
                            }
                            if (this.jj_2_4()) {
                                this.MethodSignature();
                                break;
                            }
                            switch (this.jj_nt.kind) {
                                case 23:
                                case 25:
                                case 28:
                                case 37:
                                case 39:
                                case 40:
                                case 42:
                                case 43:
                                case 45:
                                case 46:
                                case 47:
                                case 48:
                                case 51:
                                case 52:
                                case 56:
                                case 60:
                                case 61:
                                case 63:
                                case 64:
                                case 69:
                                case 71:
                                case 74:
                                case 77:
                                case 80:
                                case 81:
                                case 85:
                                case 86:
                                case 87:
                                case 90:
                                case 213:
                                case 214: {
                                    this.FieldSignature();
                                    break block8;
                                }
                            }
                            this.jj_la1[82] = this.jj_gen;
                            this.jj_consume_token(-1);
                            throw new ZKMScriptParseException();
                        }
                        default: {
                            this.jj_la1[83] = this.jj_gen;
                            break;
                        }
                    }
                } else {
                    block18:
                    switch (this.jj_nt.kind) {
                        case 23:
                        case 25:
                        case 27:
                        case 28:
                        case 36:
                        case 37:
                        case 39:
                        case 40:
                        case 42:
                        case 43:
                        case 45:
                        case 46:
                        case 47:
                        case 48:
                        case 50:
                        case 51:
                        case 52:
                        case 56:
                        case 57:
                        case 60:
                        case 61:
                        case 63:
                        case 64:
                        case 67:
                        case 69:
                        case 71:
                        case 72:
                        case 74:
                        case 77:
                        case 80:
                        case 81:
                        case 83:
                        case 85:
                        case 86:
                        case 87:
                        case 90:
                        case 97:
                        case 210:
                        case 213:
                        case 214:
                        case 216: {
                            if (this.jj_2_1()) {
                                this.ClassComplexAnnotationSpecifier();
                            }
                            if (this.jj_2_2()) {
                                switch (this.jj_nt.kind) {
                                    case 210: {
                                        this.JarQualifier();
                                        break;
                                    }
                                    default: {
                                        this.jj_la1[84] = this.jj_gen;
                                    }
                                }
                                switch (this.jj_nt.kind) {
                                    case 23:
                                    case 25:
                                    case 28:
                                    case 36:
                                    case 37:
                                    case 39:
                                    case 40:
                                    case 42:
                                    case 43:
                                    case 45:
                                    case 46:
                                    case 47:
                                    case 48:
                                    case 51:
                                    case 52:
                                    case 56:
                                    case 60:
                                    case 61:
                                    case 63:
                                    case 64:
                                    case 67:
                                    case 69:
                                    case 71:
                                    case 74:
                                    case 77:
                                    case 80:
                                    case 81:
                                    case 85:
                                    case 86:
                                    case 87:
                                    case 90:
                                    case 213:
                                    case 214: {
                                        this.ComplexPackageSpecifier();
                                        break;
                                    }
                                    default: {
                                        this.jj_la1[85] = this.jj_gen;
                                    }
                                }
                                this.LinkClassName();
                                switch (this.jj_nt.kind) {
                                    case 66: {
                                        this.ExtendsClause();
                                        break;
                                    }
                                    default: {
                                        this.jj_la1[86] = this.jj_gen;
                                    }
                                }
                                switch (this.jj_nt.kind) {
                                    case 91: {
                                        this.ImplementsClause();
                                        break;
                                    }
                                    default: {
                                        this.jj_la1[87] = this.jj_gen;
                                    }
                                }
                                block33:
                                switch (this.jj_nt.kind) {
                                    case 56: {
                                        this.jj_consume_token(56);
                                        this.LinkPackageName();
                                        ZKMScriptToken zkmScriptToken = this.jj_nt;
                                        while (true) {
                                            switch (zkmScriptToken.kind) {
                                                case 20: {
                                                    break;
                                                }
                                                default: {
                                                    this.jj_la1[88] = this.jj_gen;
                                                    break block33;
                                                }
                                            }
                                            this.jj_consume_token(20);
                                            this.LinkPackageName();
                                            zkmScriptToken = this.jj_nt;
                                        }
                                    }
                                    default: {
                                        this.jj_la1[89] = this.jj_gen;
                                        break;
                                    }
                                }
                                break block89;
                            } else {
                                switch (this.jj_nt.kind) {
                                    case 23:
                                    case 25:
                                    case 28:
                                    case 36:
                                    case 37:
                                    case 39:
                                    case 40:
                                    case 42:
                                    case 43:
                                    case 45:
                                    case 46:
                                    case 47:
                                    case 48:
                                    case 50:
                                    case 51:
                                    case 52:
                                    case 56:
                                    case 57:
                                    case 60:
                                    case 61:
                                    case 63:
                                    case 64:
                                    case 67:
                                    case 69:
                                    case 71:
                                    case 72:
                                    case 74:
                                    case 77:
                                    case 80:
                                    case 81:
                                    case 83:
                                    case 85:
                                    case 86:
                                    case 87:
                                    case 90:
                                    case 97:
                                    case 210:
                                    case 213:
                                    case 214: {
                                        break block18;
                                    }
                                }
                                this.jj_la1[96] = this.jj_gen;
                                this.jj_consume_token(-1);
                                throw new ZKMScriptParseException();
                            }
                        }
                        default: {
                            this.jj_la1[97] = this.jj_gen;
                            this.jj_consume_token(-1);
                            throw new ZKMScriptParseException();
                        }
                    }
                    while (this.jj_2_25()) {
                        switch (this.jj_nt.kind) {
                            case 40:
                            case 50:
                            case 57:
                            case 67:
                            case 72:
                            case 77:
                            case 83:
                            case 87: {
                                this.ClassModifier();
                                continue;
                            }
                            case 25: {
                                this.NegatedClassModifier();
                                continue;
                            }
                        }
                        this.jj_la1[90] = this.jj_gen;
                        this.jj_consume_token(-1);
                        throw new ZKMScriptParseException();
                    }
                    if (this.jj_2_11()) {
                        this.JarQualifier();
                    }
                    if (this.jj_2_3()) {
                        this.ComplexPackageSpecifier();
                    }
                    this.ComplexClassSpecifier();
                    if (this.jj_2_28()) {
                        this.ContainingClause();
                    }
                    switch (this.jj_nt.kind) {
                        case 66: {
                            this.ExtendsClause();
                            break;
                        }
                        default: {
                            this.jj_la1[91] = this.jj_gen;
                        }
                    }
                    switch (this.jj_nt.kind) {
                        case 91: {
                            this.ImplementsClause();
                            break;
                        }
                        default: {
                            this.jj_la1[92] = this.jj_gen;
                        }
                    }
                    block52:
                    switch (this.jj_nt.kind) {
                        case 23:
                        case 25:
                        case 27:
                        case 28:
                        case 37:
                        case 39:
                        case 40:
                        case 42:
                        case 43:
                        case 45:
                        case 46:
                        case 47:
                        case 48:
                        case 50:
                        case 51:
                        case 52:
                        case 53:
                        case 54:
                        case 56:
                        case 57:
                        case 58:
                        case 59:
                        case 60:
                        case 61:
                        case 63:
                        case 64:
                        case 67:
                        case 68:
                        case 69:
                        case 71:
                        case 72:
                        case 73:
                        case 74:
                        case 75:
                        case 77:
                        case 80:
                        case 81:
                        case 82:
                        case 84:
                        case 85:
                        case 86:
                        case 87:
                        case 90:
                        case 99:
                        case 213:
                        case 214:
                        case 217: {
                            if (this.jj_2_27()) {
                                this.MemberComplexAnnotationSpecifier();
                            }
                            while (this.jj_2_10()) {
                                switch (this.jj_nt.kind) {
                                    case 40:
                                    case 50:
                                    case 52:
                                    case 57:
                                    case 58:
                                    case 59:
                                    case 67:
                                    case 68:
                                    case 72:
                                    case 75:
                                    case 77:
                                    case 82:
                                    case 84:
                                    case 99: {
                                        this.MemberModifier();
                                        continue;
                                    }
                                    case 25: {
                                        this.NegatedMemberModifier();
                                        continue;
                                    }
                                }
                                this.jj_la1[93] = this.jj_gen;
                                this.jj_consume_token(-1);
                                throw new ZKMScriptParseException();
                            }
                            if (this.jj_2_7()) {
                                this.MethodSignature();
                                break;
                            }
                            if (this.jj_2_18()) {
                                this.LinkMethodSignature();
                                break;
                            }
                            switch (this.jj_nt.kind) {
                                case 23:
                                case 25:
                                case 28:
                                case 37:
                                case 39:
                                case 40:
                                case 42:
                                case 43:
                                case 45:
                                case 46:
                                case 47:
                                case 48:
                                case 51:
                                case 52:
                                case 56:
                                case 60:
                                case 61:
                                case 63:
                                case 64:
                                case 69:
                                case 71:
                                case 74:
                                case 77:
                                case 80:
                                case 81:
                                case 85:
                                case 86:
                                case 87:
                                case 90:
                                case 213:
                                case 214: {
                                    this.FieldSignature();
                                    break block52;
                                }
                            }
                            this.jj_la1[94] = this.jj_gen;
                            this.jj_consume_token(-1);
                            throw new ZKMScriptParseException();
                        }
                        default: {
                            this.jj_la1[95] = this.jj_gen;
                            break;
                        }
                    }
                }
            }
            this.jjtree.closeNodeScope(renameFilterParameter);
            return;
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (!(throwable instanceof ZKMScriptParseException)) throw (Error) throwable;
                throw (ZKMScriptParseException) throwable;
            } catch (Throwable throwable2) {
                if (!flag) throw throwable2;
                this.jjtree.closeNodeScope(renameFilterParameter);
                throw throwable2;
            }
        }
    }

    public final void ResetExistingSerializedClassesStatement() throws ZKMScriptParseException {
        ASTResetExistingSerializedClassesStatement resetExistingSerializedClassesStatement = new ASTResetExistingSerializedClassesStatement();
        boolean flag = true;
        this.jjtree.openNodeScope(resetExistingSerializedClassesStatement);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(RESET_EXISTING_SERIALIZED_CLASSES);
            this.currentStatementKind = 195;
            this.jj_consume_token(SEMICOLON);
            this.jjtree.closeNodeScope(resetExistingSerializedClassesStatement);
            flag = false;
            resetExistingSerializedClassesStatement.setLineNumber(zkmScriptToken.endLine);
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(resetExistingSerializedClassesStatement);
            }
        }
    }

    public final ZKMScriptSimpleNode MethodParameterObfuscationExcludeStatement() throws ZKMScriptParseException {
        ASTMethodParameterObfuscationExcludeStatement methodParameterObfuscationExcludeStatement = new ASTMethodParameterObfuscationExcludeStatement();
        boolean flag = true;
        this.jjtree.openNodeScope(methodParameterObfuscationExcludeStatement);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(METHOD_PARAMETER_OBFUSCATION_EXCLUDE);
            this.currentStatementKind = 200;
            this.RenameFilterParameter();
            ZKMScriptToken zkmScriptToken1 = this.jj_nt;

            while (true) {
                switch (zkmScriptToken1.kind) {
                    case AND:
                        this.jj_consume_token(AND);
                        this.RenameFilterParameter();
                        zkmScriptToken1 = this.jj_nt;
                        break;
                    default:
                        this.jj_la1[51] = this.jj_gen;
                        this.jj_consume_token(SEMICOLON);
                        this.jjtree.closeNodeScope(methodParameterObfuscationExcludeStatement);
                        flag = false;
                        methodParameterObfuscationExcludeStatement.setLineNumber(zkmScriptToken.endLine);
                        return methodParameterObfuscationExcludeStatement;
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
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(methodParameterObfuscationExcludeStatement);
            }
        }
    }

    public boolean jj_3_4() {
        return this.jj_scan_token(OR) ? true : this.jj_3R_100();
    }

    public boolean jj_3R_68() {
        return this.jj_scan_token(90) ? true : this.jj_scan_token(DOT);
    }

    public boolean jj_3R_69() {
        return this.jj_scan_token(OPEN);
    }

    public boolean jj_3_5() {
        return this.jj_scan_token(AND_AND) ? true : this.jj_3R_32();
    }

    public final ZKMScriptSimpleNode TrimExcludeStatement() throws ZKMScriptParseException {
        ASTTrimExcludeStatement trimExcludeStatement = new ASTTrimExcludeStatement();
        boolean flag = true;
        this.jjtree.openNodeScope(trimExcludeStatement);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(TRIM_EXCLUDE);
            this.currentStatementKind = 94;
            this.RenameFilterParameter();
            ZKMScriptToken zkmScriptToken1 = this.jj_nt;

            while (true) {
                switch (zkmScriptToken1.kind) {
                    case AND:
                        this.jj_consume_token(AND);
                        this.RenameFilterParameter();
                        zkmScriptToken1 = this.jj_nt;
                        break;
                    default:
                        this.jj_la1[32] = this.jj_gen;
                        this.jj_consume_token(SEMICOLON);
                        this.jjtree.closeNodeScope(trimExcludeStatement);
                        flag = false;
                        trimExcludeStatement.setLineNumber(zkmScriptToken.endLine);
                        return trimExcludeStatement;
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
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(trimExcludeStatement);
            }
        }
    }

    public boolean jj_3R_70() {
        return this.jj_scan_token(43);
    }

    public boolean jj_2_9() {
        this.jj_la = Integer.MAX_VALUE;
        this.jj_lastpos = this.jj_scanpos = this.token;

        try {
            return !this.jj_3R_89();
        } catch (ZKMScriptParserLookaheadSuccess zkmScriptParserLookaheadSuccess) {} finally {
            this.jj_save(15, Integer.MAX_VALUE);
        }

        return true;
    }

    public final void EnhancedIncrementalParameter() throws ZKMScriptParseException {
        ASTEnhancedIncrementalParameter enhancedIncrementalParameter = new ASTEnhancedIncrementalParameter();
        boolean flag = true;
        this.jjtree.openNodeScope(enhancedIncrementalParameter);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(ALL_CLASSES_OPENED);
            this.jj_consume_token(ASSIGN);
            this.Boolean();
            this.jjtree.closeNodeScope(enhancedIncrementalParameter);
            flag = false;
            enhancedIncrementalParameter.setParameterName(zkmScriptToken.image);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(enhancedIncrementalParameter);
            }
        }
    }

    public boolean jj_3R_71() {
        return this.jj_scan_token(GROUPINGS);
    }

    public final void PackageName() throws ZKMScriptParseException {
        ASTPackageName packageName = new ASTPackageName();
        boolean flag = true;
        this.jjtree.openNodeScope(packageName);
        try {
            do {
                this.LiteralPackageComponent();
            } while (this.jj_2_5());
            this.jjtree.closeNodeScope(packageName);
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (throwable instanceof ZKMScriptParseException) {
                    throw (ZKMScriptParseException) throwable;
                }
                throw (Error) throwable;
            } catch (Throwable throwable2) {
                if (flag) {
                    this.jjtree.closeNodeScope(packageName);
                }
                throw throwable2;
            }
        }
    }

    public boolean jj_3R_72() {
        return this.jj_scan_token(SCRAMBLE);
    }

    public boolean jj_3R_73() {
        return this.jj_scan_token(SEARCH);
    }

    public boolean jj_3R_74() {
        return this.jj_scan_token(EXECUTE);
    }

    public boolean jj_3R_75() {
        ZKMScriptToken zkmScriptToken = this.jj_scanpos;
        if (this.jj_3R_134()) {
            this.jj_scanpos = zkmScriptToken;
            if (this.jj_3R_114()) {
                this.jj_scanpos = zkmScriptToken;
                if (this.jj_3R_10()) {
                    this.jj_scanpos = zkmScriptToken;
                    if (this.jj_3R_63()) {
                        this.jj_scanpos = zkmScriptToken;
                        if (this.jj_3R_218()) {
                            this.jj_scanpos = zkmScriptToken;
                            if (this.jj_3R_122()) {
                                this.jj_scanpos = zkmScriptToken;
                                if (this.jj_3R_180()) {
                                    this.jj_scanpos = zkmScriptToken;
                                    if (this.jj_3R_112()) {
                                        this.jj_scanpos = zkmScriptToken;
                                        if (this.jj_3R_228()) {
                                            this.jj_scanpos = zkmScriptToken;
                                            if (this.jj_3R_169()) {
                                                this.jj_scanpos = zkmScriptToken;
                                                if (this.jj_3R_153()) {
                                                    this.jj_scanpos = zkmScriptToken;
                                                    if (this.jj_3R_260()) {
                                                        this.jj_scanpos = zkmScriptToken;
                                                        if (this.jj_3R_5()) {
                                                            this.jj_scanpos = zkmScriptToken;
                                                            if (this.jj_3R_13()) {
                                                                this.jj_scanpos = zkmScriptToken;
                                                                if (this.jj_3R_170()) {
                                                                    this.jj_scanpos = zkmScriptToken;
                                                                    if (this.jj_3R_268()) {
                                                                        this.jj_scanpos = zkmScriptToken;
                                                                        if (this.jj_3R_231()) {
                                                                            this.jj_scanpos = zkmScriptToken;
                                                                            if (this.jj_3R_120()) {
                                                                                this.jj_scanpos = zkmScriptToken;
                                                                                if (this.jj_3R_179()) {
                                                                                    this.jj_scanpos = zkmScriptToken;
                                                                                    if (this.jj_3R_126()) {
                                                                                        this.jj_scanpos = zkmScriptToken;
                                                                                        if (this.jj_3R_144()) {
                                                                                            this.jj_scanpos = zkmScriptToken;
                                                                                            if (this.jj_3R_24()) {
                                                                                                this.jj_scanpos = zkmScriptToken;
                                                                                                if (this.jj_3R_68()) {
                                                                                                    this.jj_scanpos = zkmScriptToken;
                                                                                                    if (this.jj_3R_274()) {
                                                                                                        this.jj_scanpos = zkmScriptToken;
                                                                                                        if (this.jj_3R_258()) {
                                                                                                            this.jj_scanpos = zkmScriptToken;
                                                                                                            if (this.jj_3R_246()) {
                                                                                                                this.jj_scanpos = zkmScriptToken;
                                                                                                                if (this.jj_3R_254()) {
                                                                                                                    this.jj_scanpos = zkmScriptToken;
                                                                                                                    if (this.jj_3R_146()) {
                                                                                                                        this.jj_scanpos = zkmScriptToken;
                                                                                                                        if (this.jj_3R_35()) {
                                                                                                                            this.jj_scanpos = zkmScriptToken;
                                                                                                                            if (this.jj_3R_54()) {
                                                                                                                                this.jj_scanpos = zkmScriptToken;
                                                                                                                                if (this.jj_3R_82()) {
                                                                                                                                    return true;
                                                                                                                                }
                                                                                                                            }
                                                                                                                        }
                                                                                                                    }
                                                                                                                }
                                                                                                            }
                                                                                                        }
                                                                                                    }
                                                                                                }
                                                                                            }
                                                                                        }
                                                                                    }
                                                                                }
                                                                            }
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        return false;
    }

    public boolean jj_3R_76() {
        return this.jj_scan_token(BANG);
    }

    public final void LineNumbersParameter() throws ZKMScriptParseException {
        ASTLineNumbersParameter lineNumbersParameter = new ASTLineNumbersParameter();
        boolean flag = true;
        this.jjtree.openNodeScope(lineNumbersParameter);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(LINE_NUMBERS);
            this.jj_consume_token(ASSIGN);
            this.LineNumberParameterType();
            this.jjtree.closeNodeScope(lineNumbersParameter);
            flag = false;
            lineNumbersParameter.setParameterName(zkmScriptToken.image);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(lineNumbersParameter);
            }
        }
    }

    public final ZKMScriptSimpleNode RemoveMethodCallsExcludeStatement() throws ZKMScriptParseException {
        ASTRemoveMethodCallsExcludeStatement removeMethodCallsExcludeStatement = new ASTRemoveMethodCallsExcludeStatement();
        boolean flag = true;
        this.jjtree.openNodeScope(removeMethodCallsExcludeStatement);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(REMOVE_METHOD_CALLS_EXCLUDE);
            this.currentStatementKind = 166;
            switch (this.jj_nt.kind) {
                case CONTAINED_IN:
                    this.ContainedInClause();
                    break;
                default:
                    this.jj_la1[45] = this.jj_gen;
            }

            this.RenameFilterParameter();
            ZKMScriptToken zkmScriptToken1 = this.jj_nt;

            while (true) {
                switch (zkmScriptToken1.kind) {
                    case AND:
                        this.jj_consume_token(AND);
                        switch (this.jj_nt.kind) {
                            case CONTAINED_IN:
                                this.ContainedInClause();
                                break;
                            default:
                                this.jj_la1[47] = this.jj_gen;
                        }

                        this.RenameFilterParameter();
                        zkmScriptToken1 = this.jj_nt;
                        break;
                    default:
                        this.jj_la1[46] = this.jj_gen;
                        this.jj_consume_token(SEMICOLON);
                        this.jjtree.closeNodeScope(removeMethodCallsExcludeStatement);
                        flag = false;
                        removeMethodCallsExcludeStatement.setLineNumber(zkmScriptToken.endLine);
                        return removeMethodCallsExcludeStatement;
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
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(removeMethodCallsExcludeStatement);
            }
        }
    }

    public final void ChangeLogInParameter() throws ZKMScriptParseException {
        ASTChangeLogInParameter changeLogInParameter = new ASTChangeLogInParameter();
        boolean flag = true;
        this.jjtree.openNodeScope(changeLogInParameter);

        try {
            switch (this.jj_nt.kind) {
                case CHANGE_LOG_FILE_IN:
                    ZKMScriptToken zkmScriptToken1 = this.jj_consume_token(CHANGE_LOG_FILE_IN);
                    this.jj_consume_token(ASSIGN);
                    this.StringLiteral();
                    ZKMScriptToken zkmScriptToken2 = this.jj_nt;

                    while (true) {
                        switch (zkmScriptToken2.kind) {
                            case COMMA:
                                this.jj_consume_token(COMMA);
                                this.StringLiteral();
                                zkmScriptToken2 = this.jj_nt;
                                break;
                            default:
                                this.jj_la1[100] = this.jj_gen;
                                this.jjtree.closeNodeScope(changeLogInParameter);
                                flag = false;
                                changeLogInParameter.setParameterName(zkmScriptToken1.image);
                                return;
                        }
                    }
                case LOOSE_CHANGE_LOG_FILE_IN:
                    ZKMScriptToken zkmScriptToken = this.jj_consume_token(LOOSE_CHANGE_LOG_FILE_IN);
                    this.jj_consume_token(ASSIGN);
                    this.StringLiteral();
                    ZKMScriptToken zkmScriptToken3 = this.jj_nt;

                    while (true) {
                        switch (zkmScriptToken3.kind) {
                            case COMMA:
                                this.jj_consume_token(COMMA);
                                this.StringLiteral();
                                zkmScriptToken3 = this.jj_nt;
                                break;
                            default:
                                this.jj_la1[101] = this.jj_gen;
                                this.jjtree.closeNodeScope(changeLogInParameter);
                                flag = false;
                                changeLogInParameter.setParameterName(zkmScriptToken.image);
                                changeLogInParameter.setLoose();
                                return;
                        }
                    }
                default:
                    this.jj_la1[102] = this.jj_gen;
                    this.jj_consume_token(-1);
                    throw new ZKMScriptParseException();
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
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(changeLogInParameter);
            }
        }
    }

    public boolean jj_3_6() {
        return this.jj_3R_53() ? true : this.jj_scan_token(DOT);
    }

    public boolean jj_3R_77() {
        return this.jj_scan_token(CLASSPATH);
    }

    public boolean jj_3R_78() {
        return this.jj_scan_token(NORMAL);
    }

    public boolean jj_3R_79() {
        return this.jj_scan_token(ENUM);
    }

    public final void NewClassNameFileParameter() throws ZKMScriptParseException {
        ASTNewClassNameFileParameter newClassNameFileParameter = new ASTNewClassNameFileParameter();
        boolean flag = true;
        this.jjtree.openNodeScope(newClassNameFileParameter);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(NEW_CLASS_NAME_FILE);
            this.jj_consume_token(ASSIGN);
            this.StringLiteral();
            this.jjtree.closeNodeScope(newClassNameFileParameter);
            flag = false;
            newClassNameFileParameter.setParameterName(zkmScriptToken.image);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(newClassNameFileParameter);
            }
        }
    }

    public boolean jj_3R_80() {
        ZKMScriptToken zkmScriptToken = this.jj_scanpos;
        if (this.jj_3R_14()) {
            this.jj_scanpos = zkmScriptToken;
            if (this.jj_3R_96()) {
                return true;
            }
        }

        zkmScriptToken = this.jj_scanpos;
        if (this.jj_3R_165()) {
            this.jj_scanpos = zkmScriptToken;
        }

        return false;
    }

    public final void BracketedPackageSpecifier() throws ZKMScriptParseException {
        ASTBracketedPackageSpecifier bracketedPackageSpecifier = new ASTBracketedPackageSpecifier();
        boolean flag = true;
        this.jjtree.openNodeScope(bracketedPackageSpecifier);
        try {
            int n;
            ZKMScriptParser zkmScriptParser;
            block13:
            {
                block12:
                {
                    switch (this.jj_nt.kind) {
                        case 25: {
                            this.jj_consume_token(25);
                            bracketedPackageSpecifier.setNegated();
                            break;
                        }
                        default: {
                            this.jj_la1[146] = this.jj_gen;
                            break block12;
                        }
                    }
                    zkmScriptParser = this;
                    n = 28;
                    break block13;
                }
                zkmScriptParser = this;
                n = 28;
            }
            zkmScriptParser.jj_consume_token(n);
            this.AndPackageSpecifier();
            ZKMScriptToken zkmScriptToken = this.jj_nt;
            block10:
            while (true) {
                switch (zkmScriptToken.kind) {
                    case 34: {
                        break;
                    }
                    default: {
                        this.jj_la1[147] = this.jj_gen;
                        break block10;
                    }
                }
                this.jj_consume_token(34);
                this.AndPackageSpecifier();
                zkmScriptToken = this.jj_nt;
            }
            this.jj_consume_token(29);
            this.jjtree.closeNodeScope(bracketedPackageSpecifier);
            return;
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (!(throwable instanceof ZKMScriptParseException)) throw (Error) throwable;
                throw (ZKMScriptParseException) throwable;
            } catch (Throwable throwable2) {
                if (!flag) throw throwable2;
                this.jjtree.closeNodeScope(bracketedPackageSpecifier);
                throw throwable2;
            }
        }
    }

    public final void OpenNestedArchivesParameter() throws ZKMScriptParseException {
        ASTOpenNestedArchivesParameter openNestedArchivesParameter = new ASTOpenNestedArchivesParameter();
        boolean flag = true;
        this.jjtree.openNodeScope(openNestedArchivesParameter);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(OPEN_NESTED_ARCHIVES);
            this.jj_consume_token(ASSIGN);
            this.Boolean();
            this.jjtree.closeNodeScope(openNestedArchivesParameter);
            flag = false;
            openNestedArchivesParameter.setParameterName(zkmScriptToken.image);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(openNestedArchivesParameter);
            }
        }
    }

    public final void ExtendsClause() throws ZKMScriptParseException {
        ZKMScriptASTExtendsClause zkmScriptASTExtendsClause = new ZKMScriptASTExtendsClause();
        boolean flag = true;
        this.jjtree.openNodeScope(zkmScriptASTExtendsClause);
        try {
            this.jj_consume_token(66);
            switch (this.jj_nt.kind) {
                case 25:
                case 27:
                case 28: {
                    this.ComplexAnnotationSpecifier();
                    break;
                }
                default: {
                    this.jj_la1[116] = this.jj_gen;
                }
            }
            this.QualifiedClassName();
            this.jjtree.closeNodeScope(zkmScriptASTExtendsClause);
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (throwable instanceof ZKMScriptParseException) {
                    throw (ZKMScriptParseException) throwable;
                }
                throw (Error) throwable;
            } catch (Throwable throwable2) {
                if (flag) {
                    this.jjtree.closeNodeScope(zkmScriptASTExtendsClause);
                }
                throw throwable2;
            }
        }
    }

    public boolean jj_3R_81() {
        return this.jj_3R_249();
    }

    public final void DeleteExceptionAttributesParameter() throws ZKMScriptParseException {
        ASTDeleteExceptionAttributesParameter deleteExceptionAttributesParameter = new ASTDeleteExceptionAttributesParameter();
        boolean flag = true;
        this.jjtree.openNodeScope(deleteExceptionAttributesParameter);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(DELETE_EXCEPTION_ATTRIBUTES);
            this.jj_consume_token(ASSIGN);
            this.Boolean();
            this.jjtree.closeNodeScope(deleteExceptionAttributesParameter);
            flag = false;
            deleteExceptionAttributesParameter.setParameterName(zkmScriptToken.image);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(deleteExceptionAttributesParameter);
            }
        }
    }

    public boolean jj_3R_82() {
        return this.jj_scan_token(ASCII) ? true : this.jj_scan_token(DOT);
    }

    public boolean jj_3R_83() {
        return this.jj_scan_token(NAME);
    }

    public boolean jj_3R_84() {
        return this.jj_scan_token(MODULE_NAME);
    }

    public final void ComplexAnnotationSpecifier() throws ZKMScriptParseException {
        ASTComplexAnnotationSpecifier complexAnnotationSpecifier = new ASTComplexAnnotationSpecifier();
        boolean flag = true;
        this.jjtree.openNodeScope(complexAnnotationSpecifier);
        try {
            switch (this.jj_nt.kind) {
                case 25:
                case 28: {
                    this.BracketedAnnotationSpecifier();
                    break;
                }
                case 27: {
                    this.Annotation();
                    break;
                }
                default: {
                    this.jj_la1[134] = this.jj_gen;
                    this.jj_consume_token(-1);
                    throw new ZKMScriptParseException();
                }
            }
            this.jjtree.closeNodeScope(complexAnnotationSpecifier);
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (throwable instanceof ZKMScriptParseException) {
                    throw (ZKMScriptParseException) throwable;
                }
                throw (Error) throwable;
            } catch (Throwable throwable2) {
                if (flag) {
                    this.jjtree.closeNodeScope(complexAnnotationSpecifier);
                }
                throw throwable2;
            }
        }
    }

    public boolean jj_3R_85() {
        return this.jj_scan_token(NORMAL);
    }

    public boolean jj_3R_86() {
        return this.jj_scan_token(LINK);
    }

    public boolean jj_3R_87() {
        return this.jj_scan_token(SEARCH);
    }

    public final ZKMScriptSimpleNode UnexcludeStatement() throws ZKMScriptParseException {
        ASTUnexcludeStatement unexcludeStatement = new ASTUnexcludeStatement();
        boolean flag = true;
        this.jjtree.openNodeScope(unexcludeStatement);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(UNEXCLUDE);
            this.currentStatementKind = 79;
            this.RenameFilterParameter();
            ZKMScriptToken zkmScriptToken1 = this.jj_nt;

            while (true) {
                switch (zkmScriptToken1.kind) {
                    case AND:
                        this.jj_consume_token(AND);
                        this.RenameFilterParameter();
                        zkmScriptToken1 = this.jj_nt;
                        break;
                    default:
                        this.jj_la1[17] = this.jj_gen;
                        this.jj_consume_token(SEMICOLON);
                        this.jjtree.closeNodeScope(unexcludeStatement);
                        flag = false;
                        unexcludeStatement.setLineNumber(zkmScriptToken.endLine);
                        return unexcludeStatement;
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
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(unexcludeStatement);
            }
        }
    }

    public boolean jj_3R_88() {
        return this.jj_scan_token(ENHANCED);
    }

    public boolean jj_3R_89() {
        if (this.jj_3R_128()) {
            return true;
        }

        ZKMScriptToken zkmScriptToken = this.jj_scanpos;
        if (this.jj_scan_token(AND)) {
            this.jj_scanpos = zkmScriptToken;
            if (this.jj_scan_token(SEMICOLON)) {
                this.jj_scanpos = zkmScriptToken;
                if (this.jj_scan_token(RBRACE)) {
                    return true;
                }
            }
        }

        return false;
    }

    public boolean jj_3R_90() {
        return this.jj_scan_token(KEEP);
    }

    public boolean jj_3R_91() {
        return this.jj_scan_token(BRIDGE);
    }

    public boolean jj_3R_92() {
        return this.jj_scan_token(PACKAGE);
    }

    public final void ObfuscateReferencesParameter() throws ZKMScriptParseException {
        ASTObfuscateReferencesParameter obfuscateReferencesParameter = new ASTObfuscateReferencesParameter();
        boolean flag = true;
        this.jjtree.openNodeScope(obfuscateReferencesParameter);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(OBFUSCATE_REFERENCES);
            this.jj_consume_token(ASSIGN);
            this.ObfuscateReferencesType();
            this.jjtree.closeNodeScope(obfuscateReferencesParameter);
            flag = false;
            obfuscateReferencesParameter.setParameterName(zkmScriptToken.image);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(obfuscateReferencesParameter);
            }
        }
    }

    public final void Boolean() throws ZKMScriptParseException {
        ASTBoolean astBoolean = new ASTBoolean();
        boolean flag = true;
        this.jjtree.openNodeScope(astBoolean);

        try {
            switch (this.jj_nt.kind) {
                case 41:
                    ZKMScriptToken zkmScriptToken1 = this.jj_consume_token(41);
                    this.jjtree.closeNodeScope(astBoolean);
                    flag = false;
                    astBoolean.setValue(zkmScriptToken1.image);
                    break;
                case FALSE:
                    ZKMScriptToken zkmScriptToken = this.jj_consume_token(FALSE);
                    this.jjtree.closeNodeScope(astBoolean);
                    flag = false;
                    astBoolean.setValue(zkmScriptToken.image);
                    break;
                default:
                    this.jj_la1[184] = this.jj_gen;
                    this.jj_consume_token(-1);
                    throw new ZKMScriptParseException();
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(astBoolean);
            }
        }
    }

    public boolean jj_3R_93() {
        if (this.jj_3R_32()) {
            return true;
        }

        ZKMScriptToken zkmScriptToken;
        do {
            zkmScriptToken = this.jj_scanpos;
        } while (!this.jj_3_5());

        this.jj_scanpos = zkmScriptToken;
        return false;
    }

    public boolean jj_3R_94() {
        return this.jj_scan_token(OBFUSCATE);
    }

    public final ZKMScriptSimpleNode AccessedByReflectionExcludeStatement() throws ZKMScriptParseException {
        ASTAccessedByReflectionExcludeStatement accessedByReflectionExcludeStatement = new ASTAccessedByReflectionExcludeStatement();
        boolean flag = true;
        this.jjtree.openNodeScope(accessedByReflectionExcludeStatement);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(ACCESSED_BY_REFLECTION_EXCLUDE);
            this.currentStatementKind = 182;
            this.RenameFilterParameter();
            ZKMScriptToken zkmScriptToken1 = this.jj_nt;

            while (true) {
                switch (zkmScriptToken1.kind) {
                    case AND:
                        this.jj_consume_token(AND);
                        this.RenameFilterParameter();
                        zkmScriptToken1 = this.jj_nt;
                        break;
                    default:
                        this.jj_la1[41] = this.jj_gen;
                        this.jj_consume_token(SEMICOLON);
                        this.jjtree.closeNodeScope(accessedByReflectionExcludeStatement);
                        flag = false;
                        accessedByReflectionExcludeStatement.setLineNumber(zkmScriptToken.endLine);
                        return accessedByReflectionExcludeStatement;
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
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(accessedByReflectionExcludeStatement);
            }
        }
    }

    public boolean jj_3R_95() {
        return this.jj_scan_token(SYNTHETIC);
    }

    public boolean jj_3R_96() {
        return this.jj_3R_239();
    }

    public boolean jj_3R_97() {
        return this.jj_scan_token(SYNCHRONIZED);
    }

    public final void EncryptIntegerConstantsParameter() throws ZKMScriptParseException {
        ASTEncryptIntegerConstantsParameter encryptIntegerConstantsParameter = new ASTEncryptIntegerConstantsParameter();
        boolean flag = true;
        this.jjtree.openNodeScope(encryptIntegerConstantsParameter);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(ENCRYPT_INTEGER_CONSTANTS);
            this.jj_consume_token(ASSIGN);
            this.IntegerEncryptionType();
            this.jjtree.closeNodeScope(encryptIntegerConstantsParameter);
            flag = false;
            encryptIntegerConstantsParameter.setParameterName(zkmScriptToken.image);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(encryptIntegerConstantsParameter);
            }
        }
    }

    public boolean jj_3R_98() {
        return this.jj_scan_token(SEARCH);
    }

    public final void ExceptionObfuscationType() throws ZKMScriptParseException {
        ASTExceptionObfuscationType exceptionObfuscationType = new ASTExceptionObfuscationType();
        boolean flag = true;
        this.jjtree.openNodeScope(exceptionObfuscationType);

        try {
            switch (this.jj_nt.kind) {
                case 43:
                    ZKMScriptToken zkmScriptToken2 = this.jj_consume_token(43);
                    this.jjtree.closeNodeScope(exceptionObfuscationType);
                    flag = false;
                    exceptionObfuscationType.setValue(zkmScriptToken2.image);
                    break;
                case LIGHT:
                    ZKMScriptToken zkmScriptToken1 = this.jj_consume_token(LIGHT);
                    this.jjtree.closeNodeScope(exceptionObfuscationType);
                    flag = false;
                    exceptionObfuscationType.setValue(zkmScriptToken1.image);
                    break;
                case 48:
                    ZKMScriptToken zkmScriptToken = this.jj_consume_token(48);
                    this.jjtree.closeNodeScope(exceptionObfuscationType);
                    flag = false;
                    exceptionObfuscationType.setValue(zkmScriptToken.image);
                    break;
                default:
                    this.jj_la1[121] = this.jj_gen;
                    this.jj_consume_token(-1);
                    throw new ZKMScriptParseException();
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(exceptionObfuscationType);
            }
        }
    }

    public final void NewMethodNameFileParameter() throws ZKMScriptParseException {
        ASTNewMethodNameFileParameter newMethodNameFileParameter = new ASTNewMethodNameFileParameter();
        boolean flag = true;
        this.jjtree.openNodeScope(newMethodNameFileParameter);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(NEW_METHOD_NAME_FILE);
            this.jj_consume_token(ASSIGN);
            this.StringLiteral();
            this.jjtree.closeNodeScope(newMethodNameFileParameter);
            flag = false;
            newMethodNameFileParameter.setParameterName(zkmScriptToken.image);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(newMethodNameFileParameter);
            }
        }
    }

    public boolean jj_3R_99() {
        return this.jj_scan_token(STATIC);
    }

    public final void LinkLiteralPackageComponent() throws ZKMScriptParseException {
        ASTLinkLiteralPackageComponent linkLiteralPackageComponent = new ASTLinkLiteralPackageComponent();
        boolean flag = true;
        this.jjtree.openNodeScope(linkLiteralPackageComponent);

        try {
            switch (this.jj_nt.kind) {
                case STAR:
                    ZKMScriptToken zkmScriptToken27 = this.jj_consume_token(STAR);
                    linkLiteralPackageComponent.setValue(zkmScriptToken27.image);
                    this.jjtree.closeNodeScope(linkLiteralPackageComponent);
                    flag = false;
                    zkmScriptToken27.setParameterKind(7);
                    break;
                case 37:
                    ZKMScriptToken zkmScriptToken26 = this.jj_consume_token(37);
                    linkLiteralPackageComponent.setValue(zkmScriptToken26.image);
                    this.jjtree.closeNodeScope(linkLiteralPackageComponent);
                    flag = false;
                    zkmScriptToken26.setParameterKind(7);
                    break;
                case OPEN:
                    ZKMScriptToken zkmScriptToken25 = this.jj_consume_token(OPEN);
                    linkLiteralPackageComponent.setValue(zkmScriptToken25.image);
                    this.jjtree.closeNodeScope(linkLiteralPackageComponent);
                    flag = false;
                    zkmScriptToken25.setParameterKind(7);
                    break;
                case ENUM:
                    ZKMScriptToken zkmScriptToken24 = this.jj_consume_token(ENUM);
                    this.jj_consume_token(DOT);
                    linkLiteralPackageComponent.setValue(zkmScriptToken24.image);
                    this.jjtree.closeNodeScope(linkLiteralPackageComponent);
                    flag = false;
                    zkmScriptToken24.setParameterKind(7);
                    break;
                case KEEP:
                    ZKMScriptToken zkmScriptToken23 = this.jj_consume_token(KEEP);
                    linkLiteralPackageComponent.setValue(zkmScriptToken23.image);
                    this.jjtree.closeNodeScope(linkLiteralPackageComponent);
                    flag = false;
                    zkmScriptToken23.setParameterKind(7);
                    break;
                case 43:
                    ZKMScriptToken zkmScriptToken22 = this.jj_consume_token(43);
                    linkLiteralPackageComponent.setValue(zkmScriptToken22.image);
                    this.jjtree.closeNodeScope(linkLiteralPackageComponent);
                    flag = false;
                    zkmScriptToken22.setParameterKind(7);
                    break;
                case TRIM:
                    ZKMScriptToken zkmScriptToken21 = this.jj_consume_token(TRIM);
                    linkLiteralPackageComponent.setValue(zkmScriptToken21.image);
                    this.jjtree.closeNodeScope(linkLiteralPackageComponent);
                    flag = false;
                    zkmScriptToken21.setParameterKind(7);
                    break;
                case PRINT:
                    ZKMScriptToken zkmScriptToken20 = this.jj_consume_token(PRINT);
                    linkLiteralPackageComponent.setValue(zkmScriptToken20.image);
                    this.jjtree.closeNodeScope(linkLiteralPackageComponent);
                    flag = false;
                    zkmScriptToken20.setParameterKind(7);
                    break;
                case LIGHT:
                    ZKMScriptToken zkmScriptToken19 = this.jj_consume_token(LIGHT);
                    linkLiteralPackageComponent.setValue(zkmScriptToken19.image);
                    this.jjtree.closeNodeScope(linkLiteralPackageComponent);
                    flag = false;
                    zkmScriptToken19.setParameterKind(7);
                    break;
                case 48:
                    ZKMScriptToken zkmScriptToken18 = this.jj_consume_token(48);
                    linkLiteralPackageComponent.setValue(zkmScriptToken18.image);
                    this.jjtree.closeNodeScope(linkLiteralPackageComponent);
                    flag = false;
                    zkmScriptToken18.setParameterKind(7);
                    break;
                case ASCII:
                    ZKMScriptToken zkmScriptToken17 = this.jj_consume_token(ASCII);
                    this.jj_consume_token(DOT);
                    linkLiteralPackageComponent.setValue(zkmScriptToken17.image);
                    this.jjtree.closeNodeScope(linkLiteralPackageComponent);
                    flag = false;
                    zkmScriptToken17.setParameterKind(7);
                    break;
                case BRIDGE:
                    ZKMScriptToken zkmScriptToken16 = this.jj_consume_token(BRIDGE);
                    this.jj_consume_token(DOT);
                    linkLiteralPackageComponent.setValue(zkmScriptToken16.image);
                    this.jjtree.closeNodeScope(linkLiteralPackageComponent);
                    flag = false;
                    zkmScriptToken16.setParameterKind(7);
                    break;
                case SEARCH:
                    ZKMScriptToken zkmScriptToken15 = this.jj_consume_token(SEARCH);
                    linkLiteralPackageComponent.setValue(zkmScriptToken15.image);
                    this.jjtree.closeNodeScope(linkLiteralPackageComponent);
                    flag = false;
                    zkmScriptToken15.setParameterKind(7);
                    break;
                case DELETE:
                    ZKMScriptToken zkmScriptToken14 = this.jj_consume_token(DELETE);
                    linkLiteralPackageComponent.setValue(zkmScriptToken14.image);
                    this.jjtree.closeNodeScope(linkLiteralPackageComponent);
                    flag = false;
                    zkmScriptToken14.setParameterKind(7);
                    break;
                case NORMAL:
                    ZKMScriptToken zkmScriptToken13 = this.jj_consume_token(NORMAL);
                    linkLiteralPackageComponent.setValue(zkmScriptToken13.image);
                    this.jjtree.closeNodeScope(linkLiteralPackageComponent);
                    flag = false;
                    zkmScriptToken13.setParameterKind(7);
                    break;
                case RANDOM:
                    ZKMScriptToken zkmScriptToken12 = this.jj_consume_token(RANDOM);
                    this.jj_consume_token(DOT);
                    linkLiteralPackageComponent.setValue(zkmScriptToken12.image);
                    this.jjtree.closeNodeScope(linkLiteralPackageComponent);
                    flag = false;
                    zkmScriptToken12.setParameterKind(7);
                    break;
                case EXCLUDE:
                    ZKMScriptToken zkmScriptToken11 = this.jj_consume_token(EXCLUDE);
                    linkLiteralPackageComponent.setValue(zkmScriptToken11.image);
                    this.jjtree.closeNodeScope(linkLiteralPackageComponent);
                    flag = false;
                    zkmScriptToken11.setParameterKind(7);
                    break;
                case EXECUTE:
                    ZKMScriptToken zkmScriptToken10 = this.jj_consume_token(EXECUTE);
                    linkLiteralPackageComponent.setValue(zkmScriptToken10.image);
                    this.jjtree.closeNodeScope(linkLiteralPackageComponent);
                    flag = false;
                    zkmScriptToken10.setParameterKind(7);
                    break;
                case SCRAMBLE:
                    ZKMScriptToken zkmScriptToken9 = this.jj_consume_token(SCRAMBLE);
                    linkLiteralPackageComponent.setValue(zkmScriptToken9.image);
                    this.jjtree.closeNodeScope(linkLiteralPackageComponent);
                    flag = false;
                    zkmScriptToken9.setParameterKind(7);
                    break;
                case ENHANCED:
                    ZKMScriptToken zkmScriptToken8 = this.jj_consume_token(ENHANCED);
                    this.jj_consume_token(DOT);
                    linkLiteralPackageComponent.setValue(zkmScriptToken8.image);
                    this.jjtree.closeNodeScope(linkLiteralPackageComponent);
                    flag = false;
                    zkmScriptToken8.setParameterKind(7);
                    break;
                case SYNTHETIC:
                    ZKMScriptToken zkmScriptToken7 = this.jj_consume_token(SYNTHETIC);
                    this.jj_consume_token(DOT);
                    linkLiteralPackageComponent.setValue(zkmScriptToken7.image);
                    this.jjtree.closeNodeScope(linkLiteralPackageComponent);
                    flag = false;
                    zkmScriptToken7.setParameterKind(7);
                    break;
                case CLASSPATH:
                    ZKMScriptToken zkmScriptToken6 = this.jj_consume_token(CLASSPATH);
                    linkLiteralPackageComponent.setValue(zkmScriptToken6.image);
                    this.jjtree.closeNodeScope(linkLiteralPackageComponent);
                    flag = false;
                    zkmScriptToken6.setParameterKind(7);
                    break;
                case OBFUSCATE:
                    ZKMScriptToken zkmScriptToken5 = this.jj_consume_token(OBFUSCATE);
                    linkLiteralPackageComponent.setValue(zkmScriptToken5.image);
                    this.jjtree.closeNodeScope(linkLiteralPackageComponent);
                    flag = false;
                    zkmScriptToken5.setParameterKind(7);
                    break;
                case GROUPINGS:
                    ZKMScriptToken zkmScriptToken4 = this.jj_consume_token(GROUPINGS);
                    linkLiteralPackageComponent.setValue(zkmScriptToken4.image);
                    this.jjtree.closeNodeScope(linkLiteralPackageComponent);
                    flag = false;
                    zkmScriptToken4.setParameterKind(7);
                    break;
                case ANNOTATION:
                    ZKMScriptToken zkmScriptToken3 = this.jj_consume_token(ANNOTATION);
                    this.jj_consume_token(DOT);
                    linkLiteralPackageComponent.setValue(zkmScriptToken3.image);
                    this.jjtree.closeNodeScope(linkLiteralPackageComponent);
                    flag = false;
                    zkmScriptToken3.setParameterKind(7);
                    break;
                case 90:
                    ZKMScriptToken zkmScriptToken2 = this.jj_consume_token(90);
                    linkLiteralPackageComponent.setValue(zkmScriptToken2.image);
                    this.jjtree.closeNodeScope(linkLiteralPackageComponent);
                    flag = false;
                    zkmScriptToken2.setParameterKind(7);
                    break;
                case NAME:
                    ZKMScriptToken zkmScriptToken1 = this.jj_consume_token(NAME);
                    linkLiteralPackageComponent.setValue(zkmScriptToken1.image);
                    this.jjtree.closeNodeScope(linkLiteralPackageComponent);
                    flag = false;
                    zkmScriptToken1.setParameterKind(7);
                    break;
                case WILDCARD_NAME:
                    ZKMScriptToken zkmScriptToken = this.jj_consume_token(WILDCARD_NAME);
                    linkLiteralPackageComponent.setValue(zkmScriptToken.image);
                    this.jjtree.closeNodeScope(linkLiteralPackageComponent);
                    flag = false;
                    zkmScriptToken.setParameterKind(7);
                    break;
                default:
                    this.jj_la1[152] = this.jj_gen;
                    this.jj_consume_token(-1);
                    throw new ZKMScriptParseException();
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(linkLiteralPackageComponent);
            }
        }
    }

    public final void LinkMethodName() throws ZKMScriptParseException {
        ASTLinkMethodName linkMethodName = new ASTLinkMethodName();
        boolean flag = true;
        this.jjtree.openNodeScope(linkMethodName);

        try {
            switch (this.jj_nt.kind) {
                case LINK:
                    ZKMScriptToken zkmScriptToken1 = this.jj_consume_token(LINK);
                    linkMethodName.setValue(zkmScriptToken1.image);
                    this.jjtree.closeNodeScope(linkMethodName);
                    flag = false;
                    zkmScriptToken1.setParameterKind(8);
                    break;
                case LINKED_METHOD_NAME:
                    ZKMScriptToken zkmScriptToken = this.jj_consume_token(LINKED_METHOD_NAME);
                    linkMethodName.setValue(zkmScriptToken.image);
                    this.jjtree.closeNodeScope(linkMethodName);
                    flag = false;
                    zkmScriptToken.setParameterKind(8);
                    break;
                default:
                    this.jj_la1[172] = this.jj_gen;
                    this.jj_consume_token(-1);
                    throw new ZKMScriptParseException();
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(linkMethodName);
            }
        }
    }

    public final void AutoReflectionParameter() throws ZKMScriptParseException {
        ASTAutoReflectionParameter autoReflectionParameter = new ASTAutoReflectionParameter();
        boolean flag = true;
        this.jjtree.openNodeScope(autoReflectionParameter);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(AUTO_REFLECTION_HANDLING);
            this.jj_consume_token(ASSIGN);
            this.AutoReflectionType();
            this.jjtree.closeNodeScope(autoReflectionParameter);
            flag = false;
            autoReflectionParameter.setParameterName(zkmScriptToken.image);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(autoReflectionParameter);
            }
        }
    }

    public final void MemberSpecifierComplexAnnotationSpecifier() throws ZKMScriptParseException {
        ASTMemberSpecifierComplexAnnotationSpecifier memberSpecifierComplexAnnotationSpecifier = new ASTMemberSpecifierComplexAnnotationSpecifier();
        boolean flag = true;
        this.jjtree.openNodeScope(memberSpecifierComplexAnnotationSpecifier);
        try {
            this.ComplexAnnotationSpecifier();
            this.jjtree.closeNodeScope(memberSpecifierComplexAnnotationSpecifier);
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (throwable instanceof ZKMScriptParseException) {
                    throw (ZKMScriptParseException) throwable;
                }
                throw (Error) throwable;
            } catch (Throwable throwable2) {
                if (flag) {
                    this.jjtree.closeNodeScope(memberSpecifierComplexAnnotationSpecifier);
                }
                throw throwable2;
            }
        }
    }

    public boolean jj_3R_100() {
        if (this.jj_3R_222()) {
            return true;
        }

        ZKMScriptToken zkmScriptToken;
        do {
            zkmScriptToken = this.jj_scanpos;
        } while (!this.jj_3_12());

        this.jj_scanpos = zkmScriptToken;
        return false;
    }

    public final void ResetStringEncryptionExclusionsStatement() throws ZKMScriptParseException {
        ASTResetStringEncryptionExclusionsStatement resetStringEncryptionExclusionsStatement = new ASTResetStringEncryptionExclusionsStatement();
        boolean flag = true;
        this.jjtree.openNodeScope(resetStringEncryptionExclusionsStatement);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(RESET_STRING_ENCRYPTION_EXCLUSIONS);
            this.currentStatementKind = 197;
            this.jj_consume_token(SEMICOLON);
            this.jjtree.closeNodeScope(resetStringEncryptionExclusionsStatement);
            flag = false;
            resetStringEncryptionExclusionsStatement.setLineNumber(zkmScriptToken.endLine);
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(resetStringEncryptionExclusionsStatement);
            }
        }
    }

    public boolean jj_3R_101() {
        return this.jj_scan_token(OPEN);
    }

    public boolean jj_3R_102() {
        return this.jj_scan_token(GROUPINGS);
    }

    public boolean jj_3R_103() {
        return this.jj_scan_token(48);
    }

    public boolean jj_3R_104() {
        return this.jj_3R_75();
    }

    public final void JarQualifier() throws ZKMScriptParseException {
        ASTJarQualifier jarQualifier = new ASTJarQualifier();
        boolean flag = true;
        this.jjtree.openNodeScope(jarQualifier);
        try {
            this.StringLiteral();
            this.jj_consume_token(25);
            this.jjtree.closeNodeScope(jarQualifier);
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (throwable instanceof ZKMScriptParseException) {
                    throw (ZKMScriptParseException) throwable;
                }
                throw (Error) throwable;
            } catch (Throwable throwable2) {
                if (flag) {
                    this.jjtree.closeNodeScope(jarQualifier);
                }
                throw throwable2;
            }
        }
    }

    public boolean jj_3R_105() {
        return this.jj_scan_token(37);
    }

    public boolean jj_3R_106() {
        return this.jj_scan_token(LIGHT);
    }

    public boolean jj_3R_107() {
        return this.jj_scan_token(SCRAMBLE);
    }

    public final void ResetIgnoreMissingReferencesStatement() throws ZKMScriptParseException {
        ASTResetIgnoreMissingReferencesStatement resetIgnoreMissingReferencesStatement = new ASTResetIgnoreMissingReferencesStatement();
        boolean flag = true;
        this.jjtree.openNodeScope(resetIgnoreMissingReferencesStatement);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(RESET_IGNORE_MISSING_REFERENCES);
            this.currentStatementKind = 187;
            this.jj_consume_token(SEMICOLON);
            this.jjtree.closeNodeScope(resetIgnoreMissingReferencesStatement);
            flag = false;
            resetIgnoreMissingReferencesStatement.setLineNumber(zkmScriptToken.endLine);
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(resetIgnoreMissingReferencesStatement);
            }
        }
    }

    public final void MethodName() throws ZKMScriptParseException {
        ZKMScriptASTMethodName zkmScriptASTMethodName = new ZKMScriptASTMethodName();
        boolean flag = true;
        this.jjtree.openNodeScope(zkmScriptASTMethodName);

        try {
            switch (this.jj_nt.kind) {
                case STAR:
                    ZKMScriptToken zkmScriptToken30 = this.jj_consume_token(STAR);
                    zkmScriptASTMethodName.setValue(zkmScriptToken30.image);
                    this.jjtree.closeNodeScope(zkmScriptASTMethodName);
                    flag = false;
                    zkmScriptToken30.setParameterKind(5);
                    break;
                case 37:
                    ZKMScriptToken zkmScriptToken29 = this.jj_consume_token(37);
                    zkmScriptASTMethodName.setValue(zkmScriptToken29.image);
                    this.jjtree.closeNodeScope(zkmScriptASTMethodName);
                    flag = false;
                    zkmScriptToken29.setParameterKind(5);
                    break;
                case OPEN:
                    ZKMScriptToken zkmScriptToken28 = this.jj_consume_token(OPEN);
                    zkmScriptASTMethodName.setValue(zkmScriptToken28.image);
                    this.jjtree.closeNodeScope(zkmScriptASTMethodName);
                    flag = false;
                    zkmScriptToken28.setParameterKind(5);
                    break;
                case ENUM:
                    ZKMScriptToken zkmScriptToken27 = this.jj_consume_token(ENUM);
                    zkmScriptASTMethodName.setValue(zkmScriptToken27.image);
                    this.jjtree.closeNodeScope(zkmScriptASTMethodName);
                    flag = false;
                    zkmScriptToken27.setParameterKind(5);
                    break;
                case KEEP:
                    ZKMScriptToken zkmScriptToken26 = this.jj_consume_token(KEEP);
                    zkmScriptASTMethodName.setValue(zkmScriptToken26.image);
                    this.jjtree.closeNodeScope(zkmScriptASTMethodName);
                    flag = false;
                    zkmScriptToken26.setParameterKind(5);
                    break;
                case 43:
                    ZKMScriptToken zkmScriptToken25 = this.jj_consume_token(43);
                    zkmScriptASTMethodName.setValue(zkmScriptToken25.image);
                    this.jjtree.closeNodeScope(zkmScriptASTMethodName);
                    flag = false;
                    zkmScriptToken25.setParameterKind(5);
                    break;
                case TRIM:
                    ZKMScriptToken zkmScriptToken24 = this.jj_consume_token(TRIM);
                    zkmScriptASTMethodName.setValue(zkmScriptToken24.image);
                    this.jjtree.closeNodeScope(zkmScriptASTMethodName);
                    flag = false;
                    zkmScriptToken24.setParameterKind(5);
                    break;
                case PRINT:
                    ZKMScriptToken zkmScriptToken23 = this.jj_consume_token(PRINT);
                    zkmScriptASTMethodName.setValue(zkmScriptToken23.image);
                    this.jjtree.closeNodeScope(zkmScriptASTMethodName);
                    flag = false;
                    zkmScriptToken23.setParameterKind(5);
                    break;
                case LIGHT:
                    ZKMScriptToken zkmScriptToken22 = this.jj_consume_token(LIGHT);
                    zkmScriptASTMethodName.setValue(zkmScriptToken22.image);
                    this.jjtree.closeNodeScope(zkmScriptASTMethodName);
                    flag = false;
                    zkmScriptToken22.setParameterKind(5);
                    break;
                case 48:
                    ZKMScriptToken zkmScriptToken21 = this.jj_consume_token(48);
                    zkmScriptASTMethodName.setValue(zkmScriptToken21.image);
                    this.jjtree.closeNodeScope(zkmScriptASTMethodName);
                    flag = false;
                    zkmScriptToken21.setParameterKind(5);
                    break;
                case ASCII:
                    ZKMScriptToken zkmScriptToken20 = this.jj_consume_token(ASCII);
                    zkmScriptASTMethodName.setValue(zkmScriptToken20.image);
                    this.jjtree.closeNodeScope(zkmScriptASTMethodName);
                    flag = false;
                    zkmScriptToken20.setParameterKind(5);
                    break;
                case BRIDGE:
                    ZKMScriptToken zkmScriptToken19 = this.jj_consume_token(BRIDGE);
                    zkmScriptASTMethodName.setValue(zkmScriptToken19.image);
                    this.jjtree.closeNodeScope(zkmScriptASTMethodName);
                    flag = false;
                    zkmScriptToken19.setParameterKind(5);
                    break;
                case INIT:
                    ZKMScriptToken zkmScriptToken18 = this.jj_consume_token(INIT);
                    zkmScriptASTMethodName.setValue(zkmScriptToken18.image);
                    this.jjtree.closeNodeScope(zkmScriptASTMethodName);
                    flag = false;
                    zkmScriptToken18.setParameterKind(5);
                    break;
                case SEARCH:
                    ZKMScriptToken zkmScriptToken17 = this.jj_consume_token(SEARCH);
                    zkmScriptASTMethodName.setValue(zkmScriptToken17.image);
                    this.jjtree.closeNodeScope(zkmScriptASTMethodName);
                    flag = false;
                    zkmScriptToken17.setParameterKind(5);
                    break;
                case DELETE:
                    ZKMScriptToken zkmScriptToken16 = this.jj_consume_token(DELETE);
                    zkmScriptASTMethodName.setValue(zkmScriptToken16.image);
                    this.jjtree.closeNodeScope(zkmScriptASTMethodName);
                    flag = false;
                    zkmScriptToken16.setParameterKind(5);
                    break;
                case NORMAL:
                    ZKMScriptToken zkmScriptToken15 = this.jj_consume_token(NORMAL);
                    zkmScriptASTMethodName.setValue(zkmScriptToken15.image);
                    this.jjtree.closeNodeScope(zkmScriptASTMethodName);
                    flag = false;
                    zkmScriptToken15.setParameterKind(5);
                    break;
                case RANDOM:
                    ZKMScriptToken zkmScriptToken14 = this.jj_consume_token(RANDOM);
                    zkmScriptASTMethodName.setValue(zkmScriptToken14.image);
                    this.jjtree.closeNodeScope(zkmScriptASTMethodName);
                    flag = false;
                    zkmScriptToken14.setParameterKind(5);
                    break;
                case EXCLUDE:
                    ZKMScriptToken zkmScriptToken13 = this.jj_consume_token(EXCLUDE);
                    zkmScriptASTMethodName.setValue(zkmScriptToken13.image);
                    this.jjtree.closeNodeScope(zkmScriptASTMethodName);
                    flag = false;
                    zkmScriptToken13.setParameterKind(5);
                    break;
                case EXECUTE:
                    ZKMScriptToken zkmScriptToken12 = this.jj_consume_token(EXECUTE);
                    zkmScriptASTMethodName.setValue(zkmScriptToken12.image);
                    this.jjtree.closeNodeScope(zkmScriptASTMethodName);
                    flag = false;
                    zkmScriptToken12.setParameterKind(5);
                    break;
                case SCRAMBLE:
                    ZKMScriptToken zkmScriptToken11 = this.jj_consume_token(SCRAMBLE);
                    zkmScriptASTMethodName.setValue(zkmScriptToken11.image);
                    this.jjtree.closeNodeScope(zkmScriptASTMethodName);
                    flag = false;
                    zkmScriptToken11.setParameterKind(5);
                    break;
                case CLINIT:
                    ZKMScriptToken zkmScriptToken10 = this.jj_consume_token(CLINIT);
                    zkmScriptASTMethodName.setValue(zkmScriptToken10.image);
                    this.jjtree.closeNodeScope(zkmScriptASTMethodName);
                    flag = false;
                    zkmScriptToken10.setParameterKind(5);
                    break;
                case ENHANCED:
                    ZKMScriptToken zkmScriptToken9 = this.jj_consume_token(ENHANCED);
                    zkmScriptASTMethodName.setValue(zkmScriptToken9.image);
                    this.jjtree.closeNodeScope(zkmScriptASTMethodName);
                    flag = false;
                    zkmScriptToken9.setParameterKind(5);
                    break;
                case SYNTHETIC:
                    ZKMScriptToken zkmScriptToken8 = this.jj_consume_token(SYNTHETIC);
                    zkmScriptASTMethodName.setValue(zkmScriptToken8.image);
                    this.jjtree.closeNodeScope(zkmScriptASTMethodName);
                    flag = false;
                    zkmScriptToken8.setParameterKind(5);
                    break;
                case CLASSPATH:
                    ZKMScriptToken zkmScriptToken7 = this.jj_consume_token(CLASSPATH);
                    zkmScriptASTMethodName.setValue(zkmScriptToken7.image);
                    this.jjtree.closeNodeScope(zkmScriptASTMethodName);
                    flag = false;
                    zkmScriptToken7.setParameterKind(5);
                    break;
                case OBFUSCATE:
                    ZKMScriptToken zkmScriptToken6 = this.jj_consume_token(OBFUSCATE);
                    zkmScriptASTMethodName.setValue(zkmScriptToken6.image);
                    this.jjtree.closeNodeScope(zkmScriptASTMethodName);
                    flag = false;
                    zkmScriptToken6.setParameterKind(5);
                    break;
                case RANDOMIZE:
                    ZKMScriptToken zkmScriptToken5 = this.jj_consume_token(RANDOMIZE);
                    zkmScriptASTMethodName.setValue(zkmScriptToken5.image);
                    this.jjtree.closeNodeScope(zkmScriptASTMethodName);
                    flag = false;
                    zkmScriptToken5.setParameterKind(5);
                    break;
                case GROUPINGS:
                    ZKMScriptToken zkmScriptToken4 = this.jj_consume_token(GROUPINGS);
                    zkmScriptASTMethodName.setValue(zkmScriptToken4.image);
                    this.jjtree.closeNodeScope(zkmScriptASTMethodName);
                    flag = false;
                    zkmScriptToken4.setParameterKind(5);
                    break;
                case ANNOTATION:
                    ZKMScriptToken zkmScriptToken3 = this.jj_consume_token(ANNOTATION);
                    zkmScriptASTMethodName.setValue(zkmScriptToken3.image);
                    this.jjtree.closeNodeScope(zkmScriptASTMethodName);
                    flag = false;
                    zkmScriptToken3.setParameterKind(5);
                    break;
                case 90:
                    ZKMScriptToken zkmScriptToken2 = this.jj_consume_token(90);
                    zkmScriptASTMethodName.setValue(zkmScriptToken2.image);
                    this.jjtree.closeNodeScope(zkmScriptASTMethodName);
                    flag = false;
                    zkmScriptToken2.setParameterKind(5);
                    break;
                case NAME:
                    ZKMScriptToken zkmScriptToken1 = this.jj_consume_token(NAME);
                    zkmScriptASTMethodName.setValue(zkmScriptToken1.image);
                    this.jjtree.closeNodeScope(zkmScriptASTMethodName);
                    flag = false;
                    zkmScriptToken1.setParameterKind(5);
                    break;
                case WILDCARD_NAME:
                    ZKMScriptToken zkmScriptToken = this.jj_consume_token(WILDCARD_NAME);
                    zkmScriptASTMethodName.setValue(zkmScriptToken.image);
                    this.jjtree.closeNodeScope(zkmScriptASTMethodName);
                    flag = false;
                    zkmScriptToken.setParameterKind(5);
                    break;
                default:
                    this.jj_la1[177] = this.jj_gen;
                    this.jj_consume_token(-1);
                    throw new ZKMScriptParseException();
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(zkmScriptASTMethodName);
            }
        }
    }

    public final ZKMScriptSimpleNode ObfuscateFlowUnexcludeStatement() throws ZKMScriptParseException {
        ASTObfuscateFlowUnexcludeStatement obfuscateFlowUnexcludeStatement = new ASTObfuscateFlowUnexcludeStatement();
        boolean flag = true;
        this.jjtree.openNodeScope(obfuscateFlowUnexcludeStatement);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(OBFUSCATE_FLOW_UNEXCLUDE);
            this.currentStatementKind = 154;
            this.RenameFilterParameter();
            ZKMScriptToken zkmScriptToken1 = this.jj_nt;

            while (true) {
                switch (zkmScriptToken1.kind) {
                    case AND:
                        this.jj_consume_token(AND);
                        this.RenameFilterParameter();
                        zkmScriptToken1 = this.jj_nt;
                        break;
                    default:
                        this.jj_la1[19] = this.jj_gen;
                        this.jj_consume_token(SEMICOLON);
                        this.jjtree.closeNodeScope(obfuscateFlowUnexcludeStatement);
                        flag = false;
                        obfuscateFlowUnexcludeStatement.setLineNumber(zkmScriptToken.endLine);
                        return obfuscateFlowUnexcludeStatement;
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
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(obfuscateFlowUnexcludeStatement);
            }
        }
    }

    public boolean jj_3R_108() {
        return this.jj_scan_token(QUOTE_210);
    }

    public final void ResetLongEncryptionExclusionsStatement() throws ZKMScriptParseException {
        ASTResetLongEncryptionExclusionsStatement resetLongEncryptionExclusionsStatement = new ASTResetLongEncryptionExclusionsStatement();
        boolean flag = true;
        this.jjtree.openNodeScope(resetLongEncryptionExclusionsStatement);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(RESET_LONG_ENCRYPTION_EXCLUSIONS);
            this.currentStatementKind = 190;
            this.jj_consume_token(SEMICOLON);
            this.jjtree.closeNodeScope(resetLongEncryptionExclusionsStatement);
            flag = false;
            resetLongEncryptionExclusionsStatement.setLineNumber(zkmScriptToken.endLine);
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(resetLongEncryptionExclusionsStatement);
            }
        }
    }

    public final void MixedCaseClassNamesParameter() throws ZKMScriptParseException {
        ASTMixedCaseClassNamesParameter mixedCaseClassNamesParameter = new ASTMixedCaseClassNamesParameter();
        boolean flag = true;
        this.jjtree.openNodeScope(mixedCaseClassNamesParameter);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(MIXED_CASE_CLASS_NAMES);
            this.jj_consume_token(ASSIGN);
            this.BooleanOrIfInArchive();
            this.jjtree.closeNodeScope(mixedCaseClassNamesParameter);
            flag = false;
            mixedCaseClassNamesParameter.setParameterName(zkmScriptToken.image);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(mixedCaseClassNamesParameter);
            }
        }
    }

    public boolean jj_3R_109() {
        return this.jj_3R_233();
    }

    public final void MethodParameter() throws ZKMScriptParseException {
        ASTMethodParameter methodParameter = new ASTMethodParameter();
        boolean flag = true;
        this.jjtree.openNodeScope(methodParameter);
        try {
            switch (this.jj_nt.kind) {
                case 25:
                case 27:
                case 28: {
                    this.ParameterComplexAnnotationSpecifier();
                    break;
                }
                default: {
                    this.jj_la1[179] = this.jj_gen;
                }
            }
            switch (this.jj_nt.kind) {
                case 37:
                case 39:
                case 40:
                case 42:
                case 43:
                case 45:
                case 46:
                case 47:
                case 48:
                case 51:
                case 52:
                case 56:
                case 60:
                case 61:
                case 63:
                case 64:
                case 69:
                case 71:
                case 74:
                case 77:
                case 80:
                case 81:
                case 85:
                case 86:
                case 87:
                case 90:
                case 213: {
                    this.QualifiedType();
                    break;
                }
                case 23: {
                    this.WildcardType();
                    break;
                }
                case 32: {
                    this.ParameterPlaceHolder();
                    break;
                }
                default: {
                    this.jj_la1[180] = this.jj_gen;
                    this.jj_consume_token(-1);
                    throw new ZKMScriptParseException();
                }
            }
            this.jjtree.closeNodeScope(methodParameter);
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (throwable instanceof ZKMScriptParseException) {
                    throw (ZKMScriptParseException) throwable;
                }
                throw (Error) throwable;
            } catch (Throwable throwable2) {
                if (flag) {
                    this.jjtree.closeNodeScope(methodParameter);
                }
                throw throwable2;
            }
        }
    }

    public boolean jj_3R_110() {
        return this.jj_scan_token(LINKED_METHOD_NAME);
    }

    public final void NewFieldNameFileParameter() throws ZKMScriptParseException {
        ASTNewFieldNameFileParameter newFieldNameFileParameter = new ASTNewFieldNameFileParameter();
        boolean flag = true;
        this.jjtree.openNodeScope(newFieldNameFileParameter);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(NEW_FIELD_NAME_FILE);
            this.jj_consume_token(ASSIGN);
            this.StringLiteral();
            this.jjtree.closeNodeScope(newFieldNameFileParameter);
            flag = false;
            newFieldNameFileParameter.setParameterName(zkmScriptToken.image);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(newFieldNameFileParameter);
            }
        }
    }

    public final void ResetGroupingsStatement() throws ZKMScriptParseException {
        ASTResetGroupingsStatement resetGroupingsStatement = new ASTResetGroupingsStatement();
        boolean flag = true;
        this.jjtree.openNodeScope(resetGroupingsStatement);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(RESET_GROUPINGS);
            this.currentStatementKind = 107;
            this.jj_consume_token(SEMICOLON);
            this.jjtree.closeNodeScope(resetGroupingsStatement);
            flag = false;
            resetGroupingsStatement.setLineNumber(zkmScriptToken.endLine);
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(resetGroupingsStatement);
            }
        }
    }

    public boolean jj_3_7() {
        return this.jj_scan_token(OR) ? true : this.jj_3R_18();
    }

    public final ZKMScriptSimpleNode DefaultMethodParameterChangesExcludeStatement() throws ZKMScriptParseException {
        ASTDefaultMethodParameterChangesExcludeStatement defaultMethodParameterChangesExcludeStatement = new ASTDefaultMethodParameterChangesExcludeStatement();
        boolean flag = true;
        this.jjtree.openNodeScope(defaultMethodParameterChangesExcludeStatement);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(METHOD_PARAMETER_CHANGES_EXCLUDE);
            this.currentStatementKind = 193;
            this.RenameFilterParameter();
            ZKMScriptToken zkmScriptToken1 = this.jj_nt;

            while (true) {
                switch (zkmScriptToken1.kind) {
                    case AND:
                        this.jj_consume_token(AND);
                        this.RenameFilterParameter();
                        zkmScriptToken1 = this.jj_nt;
                        break;
                    default:
                        this.jj_la1[62] = this.jj_gen;
                        this.jj_consume_token(SEMICOLON);
                        this.jjtree.closeNodeScope(defaultMethodParameterChangesExcludeStatement);
                        flag = false;
                        defaultMethodParameterChangesExcludeStatement.setLineNumber(zkmScriptToken.endLine);
                        return defaultMethodParameterChangesExcludeStatement;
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
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(defaultMethodParameterChangesExcludeStatement);
            }
        }
    }

    public boolean jj_3R_111() {
        return this.jj_scan_token(ENHANCED);
    }

    public final void LegalIdsParameter() throws ZKMScriptParseException {
        ASTLegalIdsParameter legalIdsParameter = new ASTLegalIdsParameter();
        boolean flag = true;
        this.jjtree.openNodeScope(legalIdsParameter);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(LEGAL_IDENTIFIERS);
            this.jj_consume_token(ASSIGN);
            this.Boolean();
            this.jjtree.closeNodeScope(legalIdsParameter);
            flag = false;
            legalIdsParameter.setParameterName(zkmScriptToken.image);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(legalIdsParameter);
            }
        }
    }

    public final void DeleteDeprecatedAttributesParameter() throws ZKMScriptParseException {
        ASTDeleteDeprecatedAttributesParameter deleteDeprecatedAttributesParameter = new ASTDeleteDeprecatedAttributesParameter();
        boolean flag = true;
        this.jjtree.openNodeScope(deleteDeprecatedAttributesParameter);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(DELETE_DEPRECATED_ATTRIBUTES);
            this.jj_consume_token(ASSIGN);
            this.Boolean();
            this.jjtree.closeNodeScope(deleteDeprecatedAttributesParameter);
            flag = false;
            deleteDeprecatedAttributesParameter.setParameterName(zkmScriptToken.image);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(deleteDeprecatedAttributesParameter);
            }
        }
    }

    public boolean jj_3R_112() {
        return this.jj_scan_token(DELETE) ? true : this.jj_scan_token(DOT);
    }

    public boolean jj_3_8() {
        return this.jj_scan_token(AT) ? true : this.jj_3R_213();
    }

    public boolean jj_3R_113() {
        return this.jj_scan_token(BRIDGE);
    }

    public boolean jj_3R_114() {
        return this.jj_scan_token(NAME) ? true : this.jj_scan_token(DOT);
    }

    public final void ParameterComplexAnnotationSpecifier() throws ZKMScriptParseException {
        ASTParameterComplexAnnotationSpecifier parameterComplexAnnotationSpecifier = new ASTParameterComplexAnnotationSpecifier();
        boolean flag = true;
        this.jjtree.openNodeScope(parameterComplexAnnotationSpecifier);
        try {
            this.ComplexAnnotationSpecifier();
            this.jjtree.closeNodeScope(parameterComplexAnnotationSpecifier);
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (throwable instanceof ZKMScriptParseException) {
                    throw (ZKMScriptParseException) throwable;
                }
                throw (Error) throwable;
            } catch (Throwable throwable2) {
                if (flag) {
                    this.jjtree.closeNodeScope(parameterComplexAnnotationSpecifier);
                }
                throw throwable2;
            }
        }
    }

    public final ZKMScriptSimpleNode MethodParameterChangesExcludeStatement() throws ZKMScriptParseException {
        ASTMethodParameterChangesExcludeStatement methodParameterChangesExcludeStatement = new ASTMethodParameterChangesExcludeStatement(38);
        boolean flag = true;
        this.jjtree.openNodeScope(methodParameterChangesExcludeStatement);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(METHOD_PARAMETER_CHANGES_EXCLUDE);
            this.currentStatementKind = 193;
            this.RenameFilterParameter();
            ZKMScriptToken zkmScriptToken1 = this.jj_nt;

            while (true) {
                switch (zkmScriptToken1.kind) {
                    case AND:
                        this.jj_consume_token(AND);
                        this.RenameFilterParameter();
                        zkmScriptToken1 = this.jj_nt;
                        break;
                    default:
                        this.jj_la1[49] = this.jj_gen;
                        this.jj_consume_token(SEMICOLON);
                        this.jjtree.closeNodeScope(methodParameterChangesExcludeStatement);
                        flag = false;
                        methodParameterChangesExcludeStatement.setLineNumber(zkmScriptToken.endLine);
                        return methodParameterChangesExcludeStatement;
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
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(methodParameterChangesExcludeStatement);
            }
        }
    }

    public boolean jj_3R_115() {
        return this.jj_scan_token(CONTAINING) ? true : this.jj_scan_token(LBRACE);
    }

    public final ZKMScriptSimpleNode ExcludeStatement() throws ZKMScriptParseException {
        ASTExcludeStatement excludeStatement = new ASTExcludeStatement();
        boolean flag = true;
        this.jjtree.openNodeScope(excludeStatement);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(EXCLUDE);
            this.currentStatementKind = 64;
            this.RenameFilterParameter();
            ZKMScriptToken zkmScriptToken1 = this.jj_nt;

            while (true) {
                switch (zkmScriptToken1.kind) {
                    case AND:
                        this.jj_consume_token(AND);
                        this.RenameFilterParameter();
                        zkmScriptToken1 = this.jj_nt;
                        break;
                    default:
                        this.jj_la1[16] = this.jj_gen;
                        this.jj_consume_token(SEMICOLON);
                        this.jjtree.closeNodeScope(excludeStatement);
                        flag = false;
                        excludeStatement.setLineNumber(zkmScriptToken.endLine);
                        return excludeStatement;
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
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(excludeStatement);
            }
        }
    }

    public boolean jj_3R_116() {
        return this.jj_scan_token(BANG);
    }

    public final void FileFilter() throws ZKMScriptParseException {
        ASTFileFilter fileFilter = new ASTFileFilter();
        boolean flag = true;
        this.jjtree.openNodeScope(fileFilter);
        try {
            block19:
            {
                this.jj_consume_token(30);
                switch (this.jj_nt.kind) {
                    case 210: {
                        this.FileFilterComponent();
                        break;
                    }
                    case 25: {
                        this.NegatedFileFilterComponent();
                        break;
                    }
                    default: {
                        this.jj_la1[11] = this.jj_gen;
                        this.jj_consume_token(-1);
                        throw new ZKMScriptParseException();
                    }
                }
                while (true) {
                    switch (this.jj_nt.kind) {
                        case 34:
                        case 35: {
                            break;
                        }
                        default: {
                            this.jj_la1[12] = this.jj_gen;
                            break block19;
                        }
                    }
                    switch (this.jj_nt.kind) {
                        case 35: {
                            this.AndFileFilterComponent();
                            continue;
                        }
                        case 34: {
                            this.OrFileFilterComponent();
                            continue;
                        }
                    }
                    break;
                }
                this.jj_la1[13] = this.jj_gen;
                this.jj_consume_token(-1);
                throw new ZKMScriptParseException();
            }
            this.jj_consume_token(31);
            this.jjtree.closeNodeScope(fileFilter);
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (throwable instanceof ZKMScriptParseException) {
                    throw (ZKMScriptParseException) throwable;
                }
                throw (Error) throwable;
            } catch (Throwable throwable2) {
                if (flag) {
                    this.jjtree.closeNodeScope(fileFilter);
                }
                throw throwable2;
            }
        }
    }

    public final void ComplexMemberSpecifier() throws ZKMScriptParseException {
        ASTComplexMemberSpecifier complexMemberSpecifier = new ASTComplexMemberSpecifier();
        boolean flag = true;
        this.jjtree.openNodeScope(complexMemberSpecifier);
        try {
            if (this.jj_2_20()) {
                this.BracketedMemberSpecifier();
            } else {
                switch (this.jj_nt.kind) {
                    case 23:
                    case 25:
                    case 27:
                    case 28:
                    case 37:
                    case 39:
                    case 40:
                    case 42:
                    case 43:
                    case 45:
                    case 46:
                    case 47:
                    case 48:
                    case 50:
                    case 51:
                    case 52:
                    case 54:
                    case 56:
                    case 57:
                    case 58:
                    case 59:
                    case 60:
                    case 61:
                    case 63:
                    case 64:
                    case 67:
                    case 68:
                    case 69:
                    case 71:
                    case 72:
                    case 73:
                    case 74:
                    case 75:
                    case 77:
                    case 80:
                    case 81:
                    case 82:
                    case 84:
                    case 85:
                    case 86:
                    case 87:
                    case 90:
                    case 99:
                    case 213:
                    case 214: {
                        this.MemberSpecifier();
                        break;
                    }
                    default: {
                        this.jj_la1[110] = this.jj_gen;
                        this.jj_consume_token(-1);
                        throw new ZKMScriptParseException();
                    }
                }
            }
            this.jjtree.closeNodeScope(complexMemberSpecifier);
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (throwable instanceof ZKMScriptParseException) {
                    throw (ZKMScriptParseException) throwable;
                }
                throw (Error) throwable;
            } catch (Throwable throwable2) {
                if (flag) {
                    this.jjtree.closeNodeScope(complexMemberSpecifier);
                }
                throw throwable2;
            }
        }
    }

    public boolean jj_2_10() {
        this.jj_la = Integer.MAX_VALUE;
        this.jj_lastpos = this.jj_scanpos = this.token;

        try {
            return !this.jj_3R_59();
        } catch (ZKMScriptParserLookaheadSuccess zkmScriptParserLookaheadSuccess) {} finally {
            this.jj_save(10, Integer.MAX_VALUE);
        }

        return true;
    }

    public boolean jj_3R_117() {
        return this.jj_scan_token(STAR);
    }

    public boolean jj_2_11() {
        this.jj_la = Integer.MAX_VALUE;
        this.jj_lastpos = this.jj_scanpos = this.token;

        try {
            return !this.jj_3R_150();
        } catch (ZKMScriptParserLookaheadSuccess zkmScriptParserLookaheadSuccess) {} finally {
            this.jj_save(6, Integer.MAX_VALUE);
        }

        return true;
    }

    public boolean jj_3R_118() {
        return this.jj_scan_token(ASCII) ? true : this.jj_scan_token(DOT);
    }

    public boolean jj_2_12() {
        this.jj_la = Integer.MAX_VALUE;
        this.jj_lastpos = this.jj_scanpos = this.token;

        try {
            return !this.jj_3_20();
        } catch (ZKMScriptParserLookaheadSuccess zkmScriptParserLookaheadSuccess) {} finally {
            this.jj_save(21, Integer.MAX_VALUE);
        }

        return true;
    }

    public final void NegatedMemberSpecifierModifier() throws ZKMScriptParseException {
        ASTNegatedMemberSpecifierModifier negatedMemberSpecifierModifier = new ASTNegatedMemberSpecifierModifier();
        boolean flag = true;
        this.jjtree.openNodeScope(negatedMemberSpecifierModifier);
        try {
            this.jj_consume_token(25);
            this.MemberModifierHelper();
            this.jjtree.closeNodeScope(negatedMemberSpecifierModifier);
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (throwable instanceof ZKMScriptParseException) {
                    throw (ZKMScriptParseException) throwable;
                }
                throw (Error) throwable;
            } catch (Throwable throwable2) {
                if (flag) {
                    this.jjtree.closeNodeScope(negatedMemberSpecifierModifier);
                }
                throw throwable2;
            }
        }
    }

    public final void ObfuscateParametersParameter() throws ZKMScriptParseException {
        ASTObfuscateParametersParameter obfuscateParametersParameter = new ASTObfuscateParametersParameter();
        boolean flag = true;
        this.jjtree.openNodeScope(obfuscateParametersParameter);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(OBFUSCATE_PARAMETERS);
            this.jj_consume_token(ASSIGN);
            this.ObfuscateParametersType();
            this.jjtree.closeNodeScope(obfuscateParametersParameter);
            flag = false;
            obfuscateParametersParameter.setParameterName(zkmScriptToken.image);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(obfuscateParametersParameter);
            }
        }
    }

    public final void AutoReflectionHashParameter() throws ZKMScriptParseException {
        ASTAutoReflectionHashParameter autoReflectionHashParameter = new ASTAutoReflectionHashParameter();
        boolean flag = true;
        this.jjtree.openNodeScope(autoReflectionHashParameter);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(AUTO_REFLECTION_HASH);
            this.jj_consume_token(ASSIGN);
            this.StringLiteral();
            this.jjtree.closeNodeScope(autoReflectionHashParameter);
            flag = false;
            autoReflectionHashParameter.setParameterName(zkmScriptToken.image);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(autoReflectionHashParameter);
            }
        }
    }

    public boolean jj_3R_119() {
        return this.jj_scan_token(GROUPINGS);
    }

    public boolean jj_3R_120() {
        return this.jj_scan_token(TRIM) ? true : this.jj_scan_token(DOT);
    }

    public final void ChangeLogOutParameter() throws ZKMScriptParseException {
        ASTChangeLogOutParameter changeLogOutParameter = new ASTChangeLogOutParameter();
        boolean flag = true;
        this.jjtree.openNodeScope(changeLogOutParameter);

        try {
            switch (this.jj_nt.kind) {
                case CHANGE_LOG_FILE:
                    ZKMScriptToken zkmScriptToken1 = this.jj_consume_token(CHANGE_LOG_FILE);
                    this.jj_consume_token(ASSIGN);
                    this.StringLiteral();
                    this.jjtree.closeNodeScope(changeLogOutParameter);
                    flag = false;
                    changeLogOutParameter.setParameterName(zkmScriptToken1.image);
                    break;
                case CHANGE_LOG_FILE_OUT:
                    ZKMScriptToken zkmScriptToken = this.jj_consume_token(CHANGE_LOG_FILE_OUT);
                    this.jj_consume_token(ASSIGN);
                    this.StringLiteral();
                    this.jjtree.closeNodeScope(changeLogOutParameter);
                    flag = false;
                    changeLogOutParameter.setParameterName(zkmScriptToken.image);
                    break;
                default:
                    this.jj_la1[103] = this.jj_gen;
                    this.jj_consume_token(-1);
                    throw new ZKMScriptParseException();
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
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(changeLogOutParameter);
            }
        }
    }

    public boolean jj_3R_121() {
        return this.jj_scan_token(GROUPINGS);
    }

    public boolean jj_2_13() {
        this.jj_la = Integer.MAX_VALUE;
        this.jj_lastpos = this.jj_scanpos = this.token;

        try {
            return !this.jj_3_6();
        } catch (ZKMScriptParserLookaheadSuccess zkmScriptParserLookaheadSuccess) {} finally {
            this.jj_save(23, Integer.MAX_VALUE);
        }

        return true;
    }

    public boolean jj_3R_122() {
        return this.jj_scan_token(GC) ? true : this.jj_scan_token(DOT);
    }

    public boolean jj_3R_123() {
        if (this.jj_3R_128()) {
            return true;
        }

        ZKMScriptToken zkmScriptToken;
        do {
            zkmScriptToken = this.jj_scanpos;
        } while (!this.jj_3_21());

        this.jj_scanpos = zkmScriptToken;
        return false;
    }

    public boolean jj_3R_124() {
        return this.jj_scan_token(EXECUTE);
    }

    public boolean jj_3R_125() {
        if (this.jj_scan_token(AT)) {
            return true;
        }

        ZKMScriptToken zkmScriptToken = this.jj_scanpos;
        if (this.jj_3R_81()) {
            this.jj_scanpos = zkmScriptToken;
        }

        return this.jj_3R_133();
    }

    public final void AndAnnotationSpecifier() throws ZKMScriptParseException {
        ASTAndAnnotationSpecifier andAnnotationSpecifier = new ASTAndAnnotationSpecifier();
        boolean flag = true;
        this.jjtree.openNodeScope(andAnnotationSpecifier);
        try {
            this.ComplexAnnotationSpecifier();
            ZKMScriptToken zkmScriptToken = this.jj_nt;
            block7:
            while (true) {
                switch (zkmScriptToken.kind) {
                    case 35: {
                        break;
                    }
                    default: {
                        this.jj_la1[137] = this.jj_gen;
                        break block7;
                    }
                }
                this.jj_consume_token(35);
                this.ComplexAnnotationSpecifier();
                zkmScriptToken = this.jj_nt;
            }
            this.jjtree.closeNodeScope(andAnnotationSpecifier);
            return;
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (!(throwable instanceof ZKMScriptParseException)) throw (Error) throwable;
                throw (ZKMScriptParseException) throwable;
            } catch (Throwable throwable2) {
                if (!flag) throw throwable2;
                this.jjtree.closeNodeScope(andAnnotationSpecifier);
                throw throwable2;
            }
        }
    }

    public boolean jj_3R_126() {
        return this.jj_scan_token(OBFUSCATE) ? true : this.jj_scan_token(DOT);
    }

    public final ZKMScriptSimpleNode Input() throws ZKMScriptParseException {
        ZKMScriptASTInput zkmScriptASTInput = new ZKMScriptASTInput();
        boolean flag = true;
        this.jjtree.openNodeScope(zkmScriptASTInput);

        try {
            ZKMScriptToken zkmScriptToken;
            switch (this.jj_nt.kind) {
                case BOM:
                    this.jj_consume_token(BOM);
                    zkmScriptToken = this.jj_nt;
                    break;
                default:
                    this.jj_la1[0] = this.jj_gen;
                    zkmScriptToken = this.jj_nt;
            }

            while (true) {
                switch (zkmScriptToken.kind) {
                    case GC:
                    case OPEN:
                    case TRIM:
                    case PRINT:
                    case EXCLUDE:
                    case SAVE_ALL:
                    case EXECUTE:
                    case UNEXCLUDE:
                    case CLASSPATH:
                    case OBFUSCATE:
                    case GROUPINGS:
                    case TRIM_EXCLUDE:
                    case FIXED_CLASSES:
                    case TRIM_UNEXCLUDE:
                    case RESET_GROUPINGS:
                    case RESET_EXCLUSIONS:
                    case RESET_FIXED_CLASSES:
                    case REMOVE_METHOD_CALLS:
                    case RESET_TRIM_EXCLUSIONS:
                    case OBFUSCATE_FLOW_EXCLUDE:
                    case ACCESSED_BY_REFLECTION:
                    case LONG_ENCRYPTION_EXCLUDE:
                    case OBFUSCATE_FLOW_UNEXCLUDE:
                    case RESET_REMOVE_METHOD_CALLS:
                    case LONG_ENCRYPTION_UNEXCLUDE:
                    case IGNORE_MISSING_REFERENCES:
                    case STRING_ENCRYPTION_EXCLUDE:
                    case INTEGER_ENCRYPTION_EXCLUDE:
                    case REMOVE_METHOD_CALLS_INCLUDE:
                    case REMOVE_METHOD_CALLS_EXCLUDE:
                    case CLASS_INITIALIZATION_ORDER:
                    case EXISTING_SERIALIZED_CLASSES:
                    case STRING_ENCRYPTION_UNEXCLUDE:
                    case RESET_ACCESSED_BY_REFLECTION:
                    case OBFUSCATE_EXCEPTIONS_EXCLUDE:
                    case INTEGER_ENCRYPTION_UNEXCLUDE:
                    case OBFUSCATE_REFERENCES_INCLUDE:
                    case OBFUSCATE_REFERENCES_EXCLUDE:
                    case ACCESSED_BY_REFLECTION_EXCLUDE:
                    case OBFUSCATE_EXCEPTIONS_UNEXCLUDE:
                    case RESET_IGNORE_MISSING_REFERENCES:
                    case RESET_OBFUSCATE_FLOW_EXCLUSIONS:
                    case RESET_LONG_ENCRYPTION_EXCLUSIONS:
                    case RESET_CLASS_INITIALIZATION_ORDER:
                    case METHOD_PARAMETER_CHANGES_INCLUDE:
                    case METHOD_PARAMETER_CHANGES_EXCLUDE:
                    case RESET_EXISTING_SERIALIZED_CLASSES:
                    case RESET_STRING_ENCRYPTION_EXCLUSIONS:
                    case RESET_INTEGER_ENCRYPTION_EXCLUSIONS:
                    case METHOD_PARAMETER_OBFUSCATION_INCLUDE:
                    case METHOD_PARAMETER_OBFUSCATION_EXCLUDE:
                    case RESET_OBFUSCATE_REFERENCE_EXCLUSIONS:
                    case RESET_OBFUSCATE_EXCEPTIONS_EXCLUSIONS:
                    case RESET_METHOD_PARAMETER_CHANGES_EXCLUSIONS:
                    case RESET_METHOD_PARAMETER_OBFUSCATION_EXCLUSIONS:
                        this.NTStatement();
                        zkmScriptToken = this.jj_nt;
                        break;
                    case 37:
                    case AND:
                    case ENUM:
                    case 41:
                    case KEEP:
                    case 43:
                    case AS_IS:
                    case LIGHT:
                    case 48:
                    case FALSE:
                    case FINAL:
                    case ASCII:
                    case BRIDGE:
                    case LINK:
                    case INIT:
                    case SPARSE:
                    case SEARCH:
                    case PUBLIC:
                    case STATIC:
                    case NATIVE:
                    case DELETE:
                    case NORMAL:
                    case THROWS:
                    case RANDOM:
                    case EXTENDS:
                    case PACKAGE:
                    case PRIVATE:
                    case MODERATE:
                    case SCRAMBLE:
                    case ABSTRACT:
                    case CLINIT:
                    case ENHANCED:
                    case VOLATILE:
                    case NON_ASCII:
                    case SYNTHETIC:
                    case PREVERIFY:
                    case PROTECTED:
                    case INTERFACE:
                    case TRANSIENT:
                    case RANDOMIZE:
                    case ANNOTATION:
                    case CONTAINING:
                    case SAVE_ALL_OLD:
                    case 90:
                    case IMPLEMENTS:
                    case CONTAINED_IN:
                    case KEEP_VISIBLE:
                    case LINE_NUMBERS:
                    case IF_IN_ARCHIVE:
                    case PACKAGE_INFO:
                    case SYNCHRONIZED:
                    case OBFUSCATE_FLOW:
                    case FLOW_OBFUSCATE:
                    case CHANGE_LOG_FILE:
                    case LOCAL_VARIABLES:
                    case HIDE_FIELD_NAMES:
                    case NEW_NAMES_PREFIX:
                    case IN_SPECIAL_CLASS:
                    case EXTRA_AGGRESSIVE:
                    case CHANGE_LOG_FILE_IN:
                    case UNIQUE_CLASS_NAMES:
                    case METHOD_PARAMETERS:
                    case KEEP_GENERICS_INFO:
                    case CHANGE_LOG_FILE_OUT:
                    case LEGAL_IDENTIFIERS:
                    case ALL_CLASSES_OPENED:
                    case NEW_CLASS_NAME_FILE:
                    case NEW_FIELD_NAME_FILE:
                    case LAST_MODIFIED_TIME:
                    case MAKE_CLASSES_PUBLIC:
                    case UNIQUE_METHOD_NAMES:
                    case NEW_METHOD_NAME_FILE:
                    case KEEP_BALANCED_LOCKS:
                    case SIGNATURE_CLASSES:
                    case NEW_NAME_CHARACTERS:
                    case DELETE_XMLCOMMENTS:
                    case OPEN_NESTED_ARCHIVES:
                    case NEW_PACKAGE_NAME_FILE:
                    case ARCHIVE_COMPRESSION:
                    case KEEP_INNER_CLASS_INFO:
                    case AUTO_REFLECTION_HASH:
                    case OBFUSCATE_PARAMETERS:
                    case MIXED_CASE_CLASS_NAMES:
                    case IF_NAME_NOT_OBFUSCATED:
                    case OBFUSCATE_REFERENCES:
                    case KEEP_IF_NOT_OBFUSCATED:
                    case EXPECTED_FINAL_SHA256:
                    case IN_REFERENCING_CLASSES:
                    case LOOSE_CHANGE_LOG_FILE_IN:
                    case EXCEPTION_OBFUSCATION:
                    case ASSUME_RUNTIME_VERSION:
                    case ENCRYPT_LONG_CONSTANTS:
                    case HIDE_STATIC_METHOD_NAMES:
                    case ENCRYPT_STRING_LITERALS:
                    case AUTO_REFLECTION_PACKAGE:
                    case EXPECTED_INITIAL_SHA256:
                    case METHOD_PARAMETER_CHANGES:
                    case AUTO_REFLECTION_HANDLING:
                    case 157:
                    case ENCRYPT_INTEGER_CONSTANTS:
                    case DELETE_UNKNOWN_ATTRIBUTES:
                    case AGGRESSIVE_METHOD_RENAMING:
                    case DELETE_EXCEPTION_ATTRIBUTES:
                    case OBFUSCATE_REFERENCES_PACKAGE:
                    case KEEP_VISIBLE_IF_NOT_OBFUSCATED:
                    case DELETE_ANNOTATION_ATTRIBUTES:
                    case DELETE_SOURCE_FILE_ATTRIBUTES:
                    case DELETE_DEPRECATED_ATTRIBUTES:
                    case ALLOW_METHOD_PARAMETER_CHANGES:
                    case KEEP_VISIBLE_METHOD_PARAMETERS:
                    case COLLAPSE_PACKAGES_WITH_DEFAULT:
                    case OBFUSCATE_REFERENCE_STRUCTURES:
                    case METHOD_PARAMETER_CHANGES_PACKAGE:
                    case DELETE_DEBUG_EXTENSION_ATTRIBUTES:
                    case DERIVE_GROUPINGS_FROM_INPUT_CHANGE_LOG:
                    case DERIVE_SUBCLASS_NAMES_FROM_SUPERCLASS:
                    case KEEP_METHOD_PARAMETERS_IF_NOT_OBFUSCATED:
                    default:
                        this.jj_la1[1] = this.jj_gen;
                        this.jj_consume_token(EOF);
                        this.jjtree.closeNodeScope(zkmScriptASTInput);
                        flag = false;
                        return zkmScriptASTInput;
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
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(zkmScriptASTInput);
            }
        }
    }

    public final void NewPackageNameFileParameter() throws ZKMScriptParseException {
        ASTNewPackageNameFileParameter newPackageNameFileParameter = new ASTNewPackageNameFileParameter();
        boolean flag = true;
        this.jjtree.openNodeScope(newPackageNameFileParameter);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(NEW_PACKAGE_NAME_FILE);
            this.jj_consume_token(ASSIGN);
            this.StringLiteral();
            this.jjtree.closeNodeScope(newPackageNameFileParameter);
            flag = false;
            newPackageNameFileParameter.setParameterName(zkmScriptToken.image);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(newPackageNameFileParameter);
            }
        }
    }

    public final void Annotation() throws ZKMScriptParseException {
        ASTAnnotation annotation = new ASTAnnotation();
        boolean flag = true;
        this.jjtree.openNodeScope(annotation);
        try {
            this.jj_consume_token(27);
            if (this.jj_2_17()) {
                this.PackageName();
            }
            this.ClassName();
            this.jjtree.closeNodeScope(annotation);
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (throwable instanceof ZKMScriptParseException) {
                    throw (ZKMScriptParseException) throwable;
                }
                throw (Error) throwable;
            } catch (Throwable throwable2) {
                if (flag) {
                    this.jjtree.closeNodeScope(annotation);
                }
                throw throwable2;
            }
        }
    }

    public boolean jj_3R_127() {
        return this.jj_scan_token(EXCLUDE);
    }

    public boolean jj_3R_128() {
        ZKMScriptToken zkmScriptToken = this.jj_scanpos;
        if (this.jj_3R_109()) {
            this.jj_scanpos = zkmScriptToken;
            if (this.jj_3R_26()) {
                return true;
            }
        }

        zkmScriptToken = this.jj_scanpos;
        if (this.jj_3R_51()) {
            this.jj_scanpos = zkmScriptToken;
        }

        zkmScriptToken = this.jj_scanpos;
        if (this.jj_3R_232()) {
            this.jj_scanpos = zkmScriptToken;
        }

        return false;
    }

    public boolean jj_3R_129() {
        return this.jj_scan_token(ENHANCED);
    }

    public boolean jj_3R_130() {
        return this.jj_scan_token(90);
    }

    public final void PrintStatement() throws ZKMScriptParseException {
        ASTPrintStatement printStatement = new ASTPrintStatement();
        boolean flag = true;
        this.jjtree.openNodeScope(printStatement);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(PRINT);
            this.currentStatementKind = 46;
            this.StringLiteral();
            this.jj_consume_token(SEMICOLON);
            this.jjtree.closeNodeScope(printStatement);
            flag = false;
            printStatement.setLineNumber(zkmScriptToken.endLine);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(printStatement);
            }
        }
    }

    public boolean jj_3R_131() {
        return this.jj_3R_222();
    }

    public boolean jj_3R_132() {
        return this.jj_scan_token(SYNTHETIC);
    }

    public boolean jj_3R_133() {
        ZKMScriptToken zkmScriptToken = this.jj_scanpos;
        if (this.jj_3R_202()) {
            this.jj_scanpos = zkmScriptToken;
            if (this.jj_3R_3()) {
                this.jj_scanpos = zkmScriptToken;
                if (this.jj_3R_203()) {
                    this.jj_scanpos = zkmScriptToken;
                    if (this.jj_3R_17()) {
                        this.jj_scanpos = zkmScriptToken;
                        if (this.jj_3R_139()) {
                            this.jj_scanpos = zkmScriptToken;
                            if (this.jj_3R_2()) {
                                this.jj_scanpos = zkmScriptToken;
                                if (this.jj_3R_19()) {
                                    this.jj_scanpos = zkmScriptToken;
                                    if (this.jj_3R_164()) {
                                        this.jj_scanpos = zkmScriptToken;
                                        if (this.jj_3R_196()) {
                                            this.jj_scanpos = zkmScriptToken;
                                            if (this.jj_3R_211()) {
                                                this.jj_scanpos = zkmScriptToken;
                                                if (this.jj_3R_189()) {
                                                    this.jj_scanpos = zkmScriptToken;
                                                    if (this.jj_3R_50()) {
                                                        this.jj_scanpos = zkmScriptToken;
                                                        if (this.jj_3R_276()) {
                                                            this.jj_scanpos = zkmScriptToken;
                                                            if (this.jj_3R_66()) {
                                                                this.jj_scanpos = zkmScriptToken;
                                                                if (this.jj_3R_145()) {
                                                                    this.jj_scanpos = zkmScriptToken;
                                                                    if (this.jj_3R_142()) {
                                                                        this.jj_scanpos = zkmScriptToken;
                                                                        if (this.jj_3R_197()) {
                                                                            this.jj_scanpos = zkmScriptToken;
                                                                            if (this.jj_3R_244()) {
                                                                                this.jj_scanpos = zkmScriptToken;
                                                                                if (this.jj_3R_188()) {
                                                                                    this.jj_scanpos = zkmScriptToken;
                                                                                    if (this.jj_3R_207()) {
                                                                                        this.jj_scanpos = zkmScriptToken;
                                                                                        if (this.jj_3R_77()) {
                                                                                            this.jj_scanpos = zkmScriptToken;
                                                                                            if (this.jj_3R_119()) {
                                                                                                this.jj_scanpos = zkmScriptToken;
                                                                                                if (this.jj_3R_271()) {
                                                                                                    this.jj_scanpos = zkmScriptToken;
                                                                                                    if (this.jj_3R_175()) {
                                                                                                        this.jj_scanpos = zkmScriptToken;
                                                                                                        if (this.jj_3R_226()) {
                                                                                                            this.jj_scanpos = zkmScriptToken;
                                                                                                            if (this.jj_3R_209()) {
                                                                                                                this.jj_scanpos = zkmScriptToken;
                                                                                                                if (this.jj_3R_113()) {
                                                                                                                    this.jj_scanpos = zkmScriptToken;
                                                                                                                    if (this.jj_3R_173()) {
                                                                                                                        this.jj_scanpos = zkmScriptToken;
                                                                                                                        if (this.jj_3R_42()) {
                                                                                                                            this.jj_scanpos = zkmScriptToken;
                                                                                                                            if (this.jj_3R_118()) {
                                                                                                                                return true;
                                                                                                                            }
                                                                                                                        }
                                                                                                                    }
                                                                                                                }
                                                                                                            }
                                                                                                        }
                                                                                                    }
                                                                                                }
                                                                                            }
                                                                                        }
                                                                                    }
                                                                                }
                                                                            }
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        return false;
    }

    public final void ResetExclusionsStatement() throws ZKMScriptParseException {
        ASTResetExclusionsStatement resetExclusionsStatement = new ASTResetExclusionsStatement();
        boolean flag = true;
        this.jjtree.openNodeScope(resetExclusionsStatement);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(RESET_EXCLUSIONS);
            this.currentStatementKind = 111;
            this.jj_consume_token(SEMICOLON);
            this.jjtree.closeNodeScope(resetExclusionsStatement);
            flag = false;
            resetExclusionsStatement.setLineNumber(zkmScriptToken.endLine);
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(resetExclusionsStatement);
            }
        }
    }

    public boolean jj_3R_134() {
        return this.jj_scan_token(STAR) ? true : this.jj_scan_token(DOT);
    }

    public final void LiteralPackageComponent() throws ZKMScriptParseException {
        ASTLiteralPackageComponent literalPackageComponent = new ASTLiteralPackageComponent();
        boolean flag = true;
        this.jjtree.openNodeScope(literalPackageComponent);

        try {
            switch (this.jj_nt.kind) {
                case STAR:
                    ZKMScriptToken zkmScriptToken30 = this.jj_consume_token(STAR);
                    this.jj_consume_token(DOT);
                    literalPackageComponent.setValue(zkmScriptToken30.image);
                    this.jjtree.closeNodeScope(literalPackageComponent);
                    flag = false;
                    zkmScriptToken30.setParameterKind(2);
                    break;
                case GC:
                    ZKMScriptToken zkmScriptToken29 = this.jj_consume_token(GC);
                    this.jj_consume_token(DOT);
                    literalPackageComponent.setValue(zkmScriptToken29.image);
                    this.jjtree.closeNodeScope(literalPackageComponent);
                    flag = false;
                    zkmScriptToken29.setParameterKind(2);
                    break;
                case 37:
                    ZKMScriptToken zkmScriptToken28 = this.jj_consume_token(37);
                    this.jj_consume_token(DOT);
                    literalPackageComponent.setValue(zkmScriptToken28.image);
                    this.jjtree.closeNodeScope(literalPackageComponent);
                    flag = false;
                    zkmScriptToken28.setParameterKind(2);
                    break;
                case OPEN:
                    ZKMScriptToken zkmScriptToken27 = this.jj_consume_token(OPEN);
                    this.jj_consume_token(DOT);
                    literalPackageComponent.setValue(zkmScriptToken27.image);
                    this.jjtree.closeNodeScope(literalPackageComponent);
                    flag = false;
                    zkmScriptToken27.setParameterKind(2);
                    break;
                case ENUM:
                    ZKMScriptToken zkmScriptToken26 = this.jj_consume_token(ENUM);
                    this.jj_consume_token(DOT);
                    literalPackageComponent.setValue(zkmScriptToken26.image);
                    this.jjtree.closeNodeScope(literalPackageComponent);
                    flag = false;
                    zkmScriptToken26.setParameterKind(2);
                    break;
                case KEEP:
                    ZKMScriptToken zkmScriptToken25 = this.jj_consume_token(KEEP);
                    this.jj_consume_token(DOT);
                    literalPackageComponent.setValue(zkmScriptToken25.image);
                    this.jjtree.closeNodeScope(literalPackageComponent);
                    flag = false;
                    zkmScriptToken25.setParameterKind(2);
                    break;
                case 43:
                    ZKMScriptToken zkmScriptToken24 = this.jj_consume_token(43);
                    this.jj_consume_token(DOT);
                    literalPackageComponent.setValue(zkmScriptToken24.image);
                    this.jjtree.closeNodeScope(literalPackageComponent);
                    flag = false;
                    zkmScriptToken24.setParameterKind(2);
                    break;
                case TRIM:
                    ZKMScriptToken zkmScriptToken23 = this.jj_consume_token(TRIM);
                    this.jj_consume_token(DOT);
                    literalPackageComponent.setValue(zkmScriptToken23.image);
                    this.jjtree.closeNodeScope(literalPackageComponent);
                    flag = false;
                    zkmScriptToken23.setParameterKind(2);
                    break;
                case PRINT:
                    ZKMScriptToken zkmScriptToken22 = this.jj_consume_token(PRINT);
                    this.jj_consume_token(DOT);
                    literalPackageComponent.setValue(zkmScriptToken22.image);
                    this.jjtree.closeNodeScope(literalPackageComponent);
                    flag = false;
                    zkmScriptToken22.setParameterKind(2);
                    break;
                case LIGHT:
                    ZKMScriptToken zkmScriptToken21 = this.jj_consume_token(LIGHT);
                    this.jj_consume_token(DOT);
                    literalPackageComponent.setValue(zkmScriptToken21.image);
                    this.jjtree.closeNodeScope(literalPackageComponent);
                    flag = false;
                    zkmScriptToken21.setParameterKind(2);
                    break;
                case 48:
                    ZKMScriptToken zkmScriptToken20 = this.jj_consume_token(48);
                    this.jj_consume_token(DOT);
                    literalPackageComponent.setValue(zkmScriptToken20.image);
                    this.jjtree.closeNodeScope(literalPackageComponent);
                    flag = false;
                    zkmScriptToken20.setParameterKind(2);
                    break;
                case ASCII:
                    ZKMScriptToken zkmScriptToken19 = this.jj_consume_token(ASCII);
                    this.jj_consume_token(DOT);
                    literalPackageComponent.setValue(zkmScriptToken19.image);
                    this.jjtree.closeNodeScope(literalPackageComponent);
                    flag = false;
                    zkmScriptToken19.setParameterKind(2);
                    break;
                case BRIDGE:
                    ZKMScriptToken zkmScriptToken18 = this.jj_consume_token(BRIDGE);
                    this.jj_consume_token(DOT);
                    literalPackageComponent.setValue(zkmScriptToken18.image);
                    this.jjtree.closeNodeScope(literalPackageComponent);
                    flag = false;
                    zkmScriptToken18.setParameterKind(2);
                    break;
                case SEARCH:
                    ZKMScriptToken zkmScriptToken17 = this.jj_consume_token(SEARCH);
                    this.jj_consume_token(DOT);
                    literalPackageComponent.setValue(zkmScriptToken17.image);
                    this.jjtree.closeNodeScope(literalPackageComponent);
                    flag = false;
                    zkmScriptToken17.setParameterKind(2);
                    break;
                case DELETE:
                    ZKMScriptToken zkmScriptToken16 = this.jj_consume_token(DELETE);
                    this.jj_consume_token(DOT);
                    literalPackageComponent.setValue(zkmScriptToken16.image);
                    this.jjtree.closeNodeScope(literalPackageComponent);
                    flag = false;
                    zkmScriptToken16.setParameterKind(2);
                    break;
                case NORMAL:
                    ZKMScriptToken zkmScriptToken15 = this.jj_consume_token(NORMAL);
                    this.jj_consume_token(DOT);
                    literalPackageComponent.setValue(zkmScriptToken15.image);
                    this.jjtree.closeNodeScope(literalPackageComponent);
                    flag = false;
                    zkmScriptToken15.setParameterKind(2);
                    break;
                case RANDOM:
                    ZKMScriptToken zkmScriptToken14 = this.jj_consume_token(RANDOM);
                    this.jj_consume_token(DOT);
                    literalPackageComponent.setValue(zkmScriptToken14.image);
                    this.jjtree.closeNodeScope(literalPackageComponent);
                    flag = false;
                    zkmScriptToken14.setParameterKind(2);
                    break;
                case EXCLUDE:
                    ZKMScriptToken zkmScriptToken13 = this.jj_consume_token(EXCLUDE);
                    this.jj_consume_token(DOT);
                    literalPackageComponent.setValue(zkmScriptToken13.image);
                    this.jjtree.closeNodeScope(literalPackageComponent);
                    flag = false;
                    zkmScriptToken13.setParameterKind(2);
                    break;
                case PACKAGE:
                    ZKMScriptToken zkmScriptToken12 = this.jj_consume_token(PACKAGE);
                    this.jj_consume_token(DOT);
                    literalPackageComponent.setValue(zkmScriptToken12.image);
                    this.jjtree.closeNodeScope(literalPackageComponent);
                    flag = false;
                    zkmScriptToken12.setParameterKind(2);
                    break;
                case EXECUTE:
                    ZKMScriptToken zkmScriptToken11 = this.jj_consume_token(EXECUTE);
                    this.jj_consume_token(DOT);
                    literalPackageComponent.setValue(zkmScriptToken11.image);
                    this.jjtree.closeNodeScope(literalPackageComponent);
                    flag = false;
                    zkmScriptToken11.setParameterKind(2);
                    break;
                case SCRAMBLE:
                    ZKMScriptToken zkmScriptToken10 = this.jj_consume_token(SCRAMBLE);
                    this.jj_consume_token(DOT);
                    literalPackageComponent.setValue(zkmScriptToken10.image);
                    this.jjtree.closeNodeScope(literalPackageComponent);
                    flag = false;
                    zkmScriptToken10.setParameterKind(2);
                    break;
                case ENHANCED:
                    ZKMScriptToken zkmScriptToken9 = this.jj_consume_token(ENHANCED);
                    this.jj_consume_token(DOT);
                    literalPackageComponent.setValue(zkmScriptToken9.image);
                    this.jjtree.closeNodeScope(literalPackageComponent);
                    flag = false;
                    zkmScriptToken9.setParameterKind(2);
                    break;
                case SYNTHETIC:
                    ZKMScriptToken zkmScriptToken8 = this.jj_consume_token(SYNTHETIC);
                    this.jj_consume_token(DOT);
                    literalPackageComponent.setValue(zkmScriptToken8.image);
                    this.jjtree.closeNodeScope(literalPackageComponent);
                    flag = false;
                    zkmScriptToken8.setParameterKind(2);
                    break;
                case CLASSPATH:
                    ZKMScriptToken zkmScriptToken7 = this.jj_consume_token(CLASSPATH);
                    this.jj_consume_token(DOT);
                    literalPackageComponent.setValue(zkmScriptToken7.image);
                    this.jjtree.closeNodeScope(literalPackageComponent);
                    flag = false;
                    zkmScriptToken7.setParameterKind(2);
                    break;
                case OBFUSCATE:
                    ZKMScriptToken zkmScriptToken6 = this.jj_consume_token(OBFUSCATE);
                    this.jj_consume_token(DOT);
                    literalPackageComponent.setValue(zkmScriptToken6.image);
                    this.jjtree.closeNodeScope(literalPackageComponent);
                    flag = false;
                    zkmScriptToken6.setParameterKind(2);
                    break;
                case RANDOMIZE:
                    ZKMScriptToken zkmScriptToken5 = this.jj_consume_token(RANDOMIZE);
                    this.jj_consume_token(DOT);
                    literalPackageComponent.setValue(zkmScriptToken5.image);
                    this.jjtree.closeNodeScope(literalPackageComponent);
                    flag = false;
                    zkmScriptToken5.setParameterKind(2);
                    break;
                case GROUPINGS:
                    ZKMScriptToken zkmScriptToken4 = this.jj_consume_token(GROUPINGS);
                    this.jj_consume_token(DOT);
                    literalPackageComponent.setValue(zkmScriptToken4.image);
                    this.jjtree.closeNodeScope(literalPackageComponent);
                    flag = false;
                    zkmScriptToken4.setParameterKind(2);
                    break;
                case ANNOTATION:
                    ZKMScriptToken zkmScriptToken3 = this.jj_consume_token(ANNOTATION);
                    this.jj_consume_token(DOT);
                    literalPackageComponent.setValue(zkmScriptToken3.image);
                    this.jjtree.closeNodeScope(literalPackageComponent);
                    flag = false;
                    zkmScriptToken3.setParameterKind(2);
                    break;
                case 90:
                    ZKMScriptToken zkmScriptToken2 = this.jj_consume_token(90);
                    this.jj_consume_token(DOT);
                    literalPackageComponent.setValue(zkmScriptToken2.image);
                    this.jjtree.closeNodeScope(literalPackageComponent);
                    flag = false;
                    zkmScriptToken2.setParameterKind(2);
                    break;
                case NAME:
                    ZKMScriptToken zkmScriptToken1 = this.jj_consume_token(NAME);
                    this.jj_consume_token(DOT);
                    literalPackageComponent.setValue(zkmScriptToken1.image);
                    this.jjtree.closeNodeScope(literalPackageComponent);
                    flag = false;
                    zkmScriptToken1.setParameterKind(2);
                    break;
                case WILDCARD_NAME:
                    ZKMScriptToken zkmScriptToken = this.jj_consume_token(WILDCARD_NAME);
                    this.jj_consume_token(DOT);
                    literalPackageComponent.setValue(zkmScriptToken.image);
                    this.jjtree.closeNodeScope(literalPackageComponent);
                    flag = false;
                    zkmScriptToken.setParameterKind(2);
                    break;
                default:
                    this.jj_la1[150] = this.jj_gen;
                    this.jj_consume_token(-1);
                    throw new ZKMScriptParseException();
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(literalPackageComponent);
            }
        }
    }

    public final void FileFilterComponent() throws ZKMScriptParseException {
        ASTFileFilterComponent fileFilterComponent = new ASTFileFilterComponent();
        boolean flag = true;
        this.jjtree.openNodeScope(fileFilterComponent);
        try {
            this.StringLiteral();
            this.jjtree.closeNodeScope(fileFilterComponent);
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (throwable instanceof ZKMScriptParseException) {
                    throw (ZKMScriptParseException) throwable;
                }
                throw (Error) throwable;
            } catch (Throwable throwable2) {
                if (flag) {
                    this.jjtree.closeNodeScope(fileFilterComponent);
                }
                throw throwable2;
            }
        }
    }

    public boolean jj_3R_135() {
        return this.jj_scan_token(OPEN);
    }

    public boolean jj_3_9() {
        return this.jj_scan_token(AND_AND) ? true : this.jj_3R_80();
    }

    public boolean jj_3R_136() {
        return this.jj_scan_token(KEEP);
    }

    public final void ObfuscateReferencesPackageParameter() throws ZKMScriptParseException {
        ASTObfuscateReferencesPackageParameter obfuscateReferencesPackageParameter = new ASTObfuscateReferencesPackageParameter();
        boolean flag = true;
        this.jjtree.openNodeScope(obfuscateReferencesPackageParameter);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(OBFUSCATE_REFERENCES_PACKAGE);
            this.jj_consume_token(ASSIGN);
            this.StringLiteral();
            this.jjtree.closeNodeScope(obfuscateReferencesPackageParameter);
            flag = false;
            obfuscateReferencesPackageParameter.setParameterName(zkmScriptToken.image);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(obfuscateReferencesPackageParameter);
            }
        }
    }

    public final void MemberSpecifier() throws ZKMScriptParseException {
        ASTMemberSpecifier memberSpecifier = new ASTMemberSpecifier();
        boolean flag = true;
        this.jjtree.openNodeScope(memberSpecifier);
        try {
            if (this.jj_2_14()) {
                this.MemberSpecifierComplexAnnotationSpecifier();
            }
            while (this.jj_2_24()) {
                switch (this.jj_nt.kind) {
                    case 40:
                    case 50:
                    case 52:
                    case 57:
                    case 58:
                    case 59:
                    case 67:
                    case 68:
                    case 72:
                    case 75:
                    case 77:
                    case 82:
                    case 84:
                    case 99: {
                        this.MemberSpecifierModifier();
                        continue;
                    }
                    case 25: {
                        this.NegatedMemberSpecifierModifier();
                        continue;
                    }
                }
                this.jj_la1[114] = this.jj_gen;
                this.jj_consume_token(-1);
                throw new ZKMScriptParseException();
            }
            if (this.jj_2_12()) {
                this.BasicMethodSignature();
            } else {
                switch (this.jj_nt.kind) {
                    case 23:
                    case 25:
                    case 28:
                    case 37:
                    case 39:
                    case 40:
                    case 42:
                    case 43:
                    case 45:
                    case 46:
                    case 47:
                    case 48:
                    case 51:
                    case 52:
                    case 56:
                    case 60:
                    case 61:
                    case 63:
                    case 64:
                    case 69:
                    case 71:
                    case 74:
                    case 77:
                    case 80:
                    case 81:
                    case 85:
                    case 86:
                    case 87:
                    case 90:
                    case 213:
                    case 214: {
                        this.FieldSignature();
                        break;
                    }
                    default: {
                        this.jj_la1[115] = this.jj_gen;
                        this.jj_consume_token(-1);
                        throw new ZKMScriptParseException();
                    }
                }
            }
            this.jjtree.closeNodeScope(memberSpecifier);
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (throwable instanceof ZKMScriptParseException) {
                    throw (ZKMScriptParseException) throwable;
                }
                throw (Error) throwable;
            } catch (Throwable throwable2) {
                if (flag) {
                    this.jjtree.closeNodeScope(memberSpecifier);
                }
                throw throwable2;
            }
        }
    }

    public boolean jj_3R_137() {
        ZKMScriptToken zkmScriptToken = this.jj_scanpos;
        if (this.jj_3R_30()) {
            this.jj_scanpos = zkmScriptToken;
        }

        if (this.jj_scan_token(LPAREN)) {
            return true;
        }

        if (this.jj_3R_100()) {
            return true;
        }

        do {
            zkmScriptToken = this.jj_scanpos;
        } while (!this.jj_3_4());

        this.jj_scanpos = zkmScriptToken;
        return this.jj_scan_token(RPAREN);
    }

    public boolean jj_3R_138() {
        ZKMScriptToken zkmScriptToken = this.jj_scanpos;
        if (this.jj_3R_171()) {
            this.jj_scanpos = zkmScriptToken;
            if (this.jj_3R_92()) {
                this.jj_scanpos = zkmScriptToken;
                if (this.jj_3R_272()) {
                    this.jj_scanpos = zkmScriptToken;
                    if (this.jj_3R_152()) {
                        this.jj_scanpos = zkmScriptToken;
                        if (this.jj_3R_224()) {
                            this.jj_scanpos = zkmScriptToken;
                            if (this.jj_3R_95()) {
                                this.jj_scanpos = zkmScriptToken;
                                if (this.jj_3R_28()) {
                                    this.jj_scanpos = zkmScriptToken;
                                    if (this.jj_3R_25()) {
                                        return true;
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        return false;
    }

    public final void ClassComplexAnnotationSpecifier() throws ZKMScriptParseException {
        ASTClassComplexAnnotationSpecifier classComplexAnnotationSpecifier = new ASTClassComplexAnnotationSpecifier();
        boolean flag = true;
        this.jjtree.openNodeScope(classComplexAnnotationSpecifier);
        try {
            this.ComplexAnnotationSpecifier();
            this.jjtree.closeNodeScope(classComplexAnnotationSpecifier);
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (throwable instanceof ZKMScriptParseException) {
                    throw (ZKMScriptParseException) throwable;
                }
                throw (Error) throwable;
            } catch (Throwable throwable2) {
                if (flag) {
                    this.jjtree.closeNodeScope(classComplexAnnotationSpecifier);
                }
                throw throwable2;
            }
        }
    }

    public boolean jj_3R_139() {
        return this.jj_scan_token(OPEN);
    }

    public boolean jj_3R_140() {
        return this.jj_3R_249();
    }

    public boolean jj_3R_141() {
        return this.jj_3R_128();
    }

    public boolean jj_3R_142() {
        return this.jj_scan_token(LIGHT);
    }

    public final ZKMScriptSimpleNode LongEncryptionUnexcludeStatement() throws ZKMScriptParseException {
        ASTLongEncryptionUnexcludeStatement longEncryptionUnexcludeStatement = new ASTLongEncryptionUnexcludeStatement();
        boolean flag = true;
        this.jjtree.openNodeScope(longEncryptionUnexcludeStatement);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(LONG_ENCRYPTION_UNEXCLUDE);
            this.currentStatementKind = 159;
            this.RenameFilterParameter();
            ZKMScriptToken zkmScriptToken1 = this.jj_nt;

            while (true) {
                switch (zkmScriptToken1.kind) {
                    case AND:
                        this.jj_consume_token(AND);
                        this.RenameFilterParameter();
                        zkmScriptToken1 = this.jj_nt;
                        break;
                    default:
                        this.jj_la1[27] = this.jj_gen;
                        this.jj_consume_token(SEMICOLON);
                        this.jjtree.closeNodeScope(longEncryptionUnexcludeStatement);
                        flag = false;
                        longEncryptionUnexcludeStatement.setLineNumber(zkmScriptToken.endLine);
                        return longEncryptionUnexcludeStatement;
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
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(longEncryptionUnexcludeStatement);
            }
        }
    }

    public boolean jj_3R_143() {
        ZKMScriptToken zkmScriptToken = this.jj_scanpos;
        if (this.jj_3R_116()) {
            this.jj_scanpos = zkmScriptToken;
        }

        if (this.jj_scan_token(LPAREN)) {
            return true;
        }

        if (this.jj_3R_18()) {
            return true;
        }

        do {
            zkmScriptToken = this.jj_scanpos;
        } while (!this.jj_3_7());

        this.jj_scanpos = zkmScriptToken;
        return this.jj_scan_token(RPAREN);
    }

    public boolean jj_3R_144() {
        return this.jj_scan_token(CLASSPATH) ? true : this.jj_scan_token(DOT);
    }

    public final void EncryptParameter() throws ZKMScriptParseException {
        ASTEncryptParameter encryptParameter = new ASTEncryptParameter();
        boolean flag = true;
        this.jjtree.openNodeScope(encryptParameter);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(ENCRYPT_STRING_LITERALS);
            this.jj_consume_token(ASSIGN);
            this.EncryptionType();
            this.jjtree.closeNodeScope(encryptParameter);
            flag = false;
            encryptParameter.setParameterName(zkmScriptToken.image);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(encryptParameter);
            }
        }
    }

    public final void ParameterPlaceHolder() throws ZKMScriptParseException {
        ASTParameterPlaceHolder parameterPlaceHolder = new ASTParameterPlaceHolder();
        this.jjtree.openNodeScope(parameterPlaceHolder);

        try {
            this.jj_consume_token(HOOK);
        } finally {
            this.jjtree.closeNodeScope(parameterPlaceHolder);
        }
    }

    public final void ArchiveCompressionParameter() throws ZKMScriptParseException {
        ASTArchiveCompressionParameter archiveCompressionParameter = new ASTArchiveCompressionParameter();
        boolean flag = true;
        this.jjtree.openNodeScope(archiveCompressionParameter);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(ARCHIVE_COMPRESSION);
            this.jj_consume_token(ASSIGN);
            this.ArchiveCompressionType();
            this.jjtree.closeNodeScope(archiveCompressionParameter);
            flag = false;
            archiveCompressionParameter.setParameterName(zkmScriptToken.image);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(archiveCompressionParameter);
            }
        }
    }

    public final void MethodParameterChangesParameter() throws ZKMScriptParseException {
        ASTMethodParameterChangesParameter methodParameterChangesParameter = new ASTMethodParameterChangesParameter();
        boolean flag = true;
        this.jjtree.openNodeScope(methodParameterChangesParameter);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(METHOD_PARAMETER_CHANGES);
            this.jj_consume_token(ASSIGN);
            this.MethodParameterChangesType();
            this.jjtree.closeNodeScope(methodParameterChangesParameter);
            flag = false;
            methodParameterChangesParameter.setParameterName(zkmScriptToken.image);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(methodParameterChangesParameter);
            }
        }
    }

    public boolean jj_3R_145() {
        return this.jj_scan_token(43);
    }

    public boolean jj_3R_146() {
        return this.jj_scan_token(ENHANCED) ? true : this.jj_scan_token(DOT);
    }

    public boolean jj_3R_147() {
        return this.jj_scan_token(TRIM);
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

    public final void ComplexFieldSpecifier() throws ZKMScriptParseException {
        ASTComplexFieldSpecifier complexFieldSpecifier = new ASTComplexFieldSpecifier();
        boolean flag = true;
        this.jjtree.openNodeScope(complexFieldSpecifier);
        try {
            switch (this.jj_nt.kind) {
                case 25:
                case 28: {
                    this.BracketedFieldSpecifier();
                    break;
                }
                case 23:
                case 37:
                case 39:
                case 40:
                case 42:
                case 43:
                case 45:
                case 46:
                case 47:
                case 48:
                case 51:
                case 52:
                case 56:
                case 60:
                case 61:
                case 63:
                case 64:
                case 69:
                case 71:
                case 74:
                case 77:
                case 80:
                case 81:
                case 85:
                case 86:
                case 87:
                case 90:
                case 213:
                case 214: {
                    this.FieldName();
                    break;
                }
                default: {
                    this.jj_la1[161] = this.jj_gen;
                    this.jj_consume_token(-1);
                    throw new ZKMScriptParseException();
                }
            }
            this.jjtree.closeNodeScope(complexFieldSpecifier);
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (throwable instanceof ZKMScriptParseException) {
                    throw (ZKMScriptParseException) throwable;
                }
                throw (Error) throwable;
            } catch (Throwable throwable2) {
                if (flag) {
                    this.jjtree.closeNodeScope(complexFieldSpecifier);
                }
                throw throwable2;
            }
        }
    }

    public final void FieldName() throws ZKMScriptParseException {
        ASTFieldName fieldName = new ASTFieldName();
        boolean flag = true;
        this.jjtree.openNodeScope(fieldName);

        try {
            switch (this.jj_nt.kind) {
                case STAR:
                    ZKMScriptToken zkmScriptToken28 = this.jj_consume_token(STAR);
                    fieldName.setValue(zkmScriptToken28.image);
                    this.jjtree.closeNodeScope(fieldName);
                    flag = false;
                    zkmScriptToken28.setParameterKind(4);
                    break;
                case 37:
                    ZKMScriptToken zkmScriptToken27 = this.jj_consume_token(37);
                    fieldName.setValue(zkmScriptToken27.image);
                    this.jjtree.closeNodeScope(fieldName);
                    flag = false;
                    zkmScriptToken27.setParameterKind(4);
                    break;
                case OPEN:
                    ZKMScriptToken zkmScriptToken26 = this.jj_consume_token(OPEN);
                    fieldName.setValue(zkmScriptToken26.image);
                    this.jjtree.closeNodeScope(fieldName);
                    flag = false;
                    zkmScriptToken26.setParameterKind(4);
                    break;
                case ENUM:
                    ZKMScriptToken zkmScriptToken25 = this.jj_consume_token(ENUM);
                    fieldName.setValue(zkmScriptToken25.image);
                    this.jjtree.closeNodeScope(fieldName);
                    flag = false;
                    zkmScriptToken25.setParameterKind(4);
                    break;
                case KEEP:
                    ZKMScriptToken zkmScriptToken24 = this.jj_consume_token(KEEP);
                    fieldName.setValue(zkmScriptToken24.image);
                    this.jjtree.closeNodeScope(fieldName);
                    flag = false;
                    zkmScriptToken24.setParameterKind(4);
                    break;
                case 43:
                    ZKMScriptToken zkmScriptToken23 = this.jj_consume_token(43);
                    fieldName.setValue(zkmScriptToken23.image);
                    this.jjtree.closeNodeScope(fieldName);
                    flag = false;
                    zkmScriptToken23.setParameterKind(4);
                    break;
                case TRIM:
                    ZKMScriptToken zkmScriptToken22 = this.jj_consume_token(TRIM);
                    fieldName.setValue(zkmScriptToken22.image);
                    this.jjtree.closeNodeScope(fieldName);
                    flag = false;
                    zkmScriptToken22.setParameterKind(4);
                    break;
                case PRINT:
                    ZKMScriptToken zkmScriptToken21 = this.jj_consume_token(PRINT);
                    fieldName.setValue(zkmScriptToken21.image);
                    this.jjtree.closeNodeScope(fieldName);
                    flag = false;
                    zkmScriptToken21.setParameterKind(4);
                    break;
                case LIGHT:
                    ZKMScriptToken zkmScriptToken20 = this.jj_consume_token(LIGHT);
                    fieldName.setValue(zkmScriptToken20.image);
                    this.jjtree.closeNodeScope(fieldName);
                    flag = false;
                    zkmScriptToken20.setParameterKind(4);
                    break;
                case 48:
                    ZKMScriptToken zkmScriptToken19 = this.jj_consume_token(48);
                    fieldName.setValue(zkmScriptToken19.image);
                    this.jjtree.closeNodeScope(fieldName);
                    flag = false;
                    zkmScriptToken19.setParameterKind(4);
                    break;
                case ASCII:
                    ZKMScriptToken zkmScriptToken18 = this.jj_consume_token(ASCII);
                    fieldName.setValue(zkmScriptToken18.image);
                    this.jjtree.closeNodeScope(fieldName);
                    flag = false;
                    zkmScriptToken18.setParameterKind(4);
                    break;
                case BRIDGE:
                    ZKMScriptToken zkmScriptToken17 = this.jj_consume_token(BRIDGE);
                    fieldName.setValue(zkmScriptToken17.image);
                    this.jjtree.closeNodeScope(fieldName);
                    flag = false;
                    zkmScriptToken17.setParameterKind(4);
                    break;
                case SEARCH:
                    ZKMScriptToken zkmScriptToken16 = this.jj_consume_token(SEARCH);
                    fieldName.setValue(zkmScriptToken16.image);
                    this.jjtree.closeNodeScope(fieldName);
                    flag = false;
                    zkmScriptToken16.setParameterKind(4);
                    break;
                case DELETE:
                    ZKMScriptToken zkmScriptToken15 = this.jj_consume_token(DELETE);
                    fieldName.setValue(zkmScriptToken15.image);
                    this.jjtree.closeNodeScope(fieldName);
                    flag = false;
                    zkmScriptToken15.setParameterKind(4);
                    break;
                case NORMAL:
                    ZKMScriptToken zkmScriptToken14 = this.jj_consume_token(NORMAL);
                    fieldName.setValue(zkmScriptToken14.image);
                    this.jjtree.closeNodeScope(fieldName);
                    flag = false;
                    zkmScriptToken14.setParameterKind(4);
                    break;
                case RANDOM:
                    ZKMScriptToken zkmScriptToken13 = this.jj_consume_token(RANDOM);
                    fieldName.setValue(zkmScriptToken13.image);
                    this.jjtree.closeNodeScope(fieldName);
                    flag = false;
                    zkmScriptToken13.setParameterKind(4);
                    break;
                case EXCLUDE:
                    ZKMScriptToken zkmScriptToken12 = this.jj_consume_token(EXCLUDE);
                    fieldName.setValue(zkmScriptToken12.image);
                    this.jjtree.closeNodeScope(fieldName);
                    flag = false;
                    zkmScriptToken12.setParameterKind(4);
                    break;
                case EXECUTE:
                    ZKMScriptToken zkmScriptToken11 = this.jj_consume_token(EXECUTE);
                    fieldName.setValue(zkmScriptToken11.image);
                    this.jjtree.closeNodeScope(fieldName);
                    flag = false;
                    zkmScriptToken11.setParameterKind(4);
                    break;
                case SCRAMBLE:
                    ZKMScriptToken zkmScriptToken10 = this.jj_consume_token(SCRAMBLE);
                    fieldName.setValue(zkmScriptToken10.image);
                    this.jjtree.closeNodeScope(fieldName);
                    flag = false;
                    zkmScriptToken10.setParameterKind(4);
                    break;
                case ENHANCED:
                    ZKMScriptToken zkmScriptToken9 = this.jj_consume_token(ENHANCED);
                    fieldName.setValue(zkmScriptToken9.image);
                    this.jjtree.closeNodeScope(fieldName);
                    flag = false;
                    zkmScriptToken9.setParameterKind(4);
                    break;
                case SYNTHETIC:
                    ZKMScriptToken zkmScriptToken8 = this.jj_consume_token(SYNTHETIC);
                    fieldName.setValue(zkmScriptToken8.image);
                    this.jjtree.closeNodeScope(fieldName);
                    flag = false;
                    zkmScriptToken8.setParameterKind(4);
                    break;
                case CLASSPATH:
                    ZKMScriptToken zkmScriptToken7 = this.jj_consume_token(CLASSPATH);
                    fieldName.setValue(zkmScriptToken7.image);
                    this.jjtree.closeNodeScope(fieldName);
                    flag = false;
                    zkmScriptToken7.setParameterKind(4);
                    break;
                case OBFUSCATE:
                    ZKMScriptToken zkmScriptToken6 = this.jj_consume_token(OBFUSCATE);
                    fieldName.setValue(zkmScriptToken6.image);
                    this.jjtree.closeNodeScope(fieldName);
                    flag = false;
                    zkmScriptToken6.setParameterKind(4);
                    break;
                case RANDOMIZE:
                    ZKMScriptToken zkmScriptToken5 = this.jj_consume_token(RANDOMIZE);
                    fieldName.setValue(zkmScriptToken5.image);
                    this.jjtree.closeNodeScope(fieldName);
                    flag = false;
                    zkmScriptToken5.setParameterKind(4);
                    break;
                case GROUPINGS:
                    ZKMScriptToken zkmScriptToken4 = this.jj_consume_token(GROUPINGS);
                    fieldName.setValue(zkmScriptToken4.image);
                    this.jjtree.closeNodeScope(fieldName);
                    flag = false;
                    zkmScriptToken4.setParameterKind(4);
                    break;
                case ANNOTATION:
                    ZKMScriptToken zkmScriptToken3 = this.jj_consume_token(ANNOTATION);
                    fieldName.setValue(zkmScriptToken3.image);
                    this.jjtree.closeNodeScope(fieldName);
                    flag = false;
                    zkmScriptToken3.setParameterKind(4);
                    break;
                case 90:
                    ZKMScriptToken zkmScriptToken2 = this.jj_consume_token(90);
                    fieldName.setValue(zkmScriptToken2.image);
                    this.jjtree.closeNodeScope(fieldName);
                    flag = false;
                    zkmScriptToken2.setParameterKind(4);
                    break;
                case NAME:
                    ZKMScriptToken zkmScriptToken1 = this.jj_consume_token(NAME);
                    fieldName.setValue(zkmScriptToken1.image);
                    this.jjtree.closeNodeScope(fieldName);
                    flag = false;
                    zkmScriptToken1.setParameterKind(4);
                    break;
                case WILDCARD_NAME:
                    ZKMScriptToken zkmScriptToken = this.jj_consume_token(WILDCARD_NAME);
                    fieldName.setValue(zkmScriptToken.image);
                    this.jjtree.closeNodeScope(fieldName);
                    flag = false;
                    zkmScriptToken.setParameterKind(4);
                    break;
                default:
                    this.jj_la1[165] = this.jj_gen;
                    this.jj_consume_token(-1);
                    throw new ZKMScriptParseException();
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(fieldName);
            }
        }
    }

    public final void ContainedInClause() throws ZKMScriptParseException {
        ASTContainedInClause containedInClause = new ASTContainedInClause();
        boolean flag = true;
        this.jjtree.openNodeScope(containedInClause);
        try {
            this.jj_consume_token(92);
            this.jj_consume_token(30);
            switch (this.jj_nt.kind) {
                case 23:
                case 25:
                case 27:
                case 28:
                case 36:
                case 37:
                case 39:
                case 40:
                case 42:
                case 43:
                case 45:
                case 46:
                case 47:
                case 48:
                case 50:
                case 51:
                case 52:
                case 56:
                case 57:
                case 60:
                case 61:
                case 63:
                case 64:
                case 67:
                case 69:
                case 71:
                case 72:
                case 74:
                case 77:
                case 80:
                case 81:
                case 83:
                case 85:
                case 86:
                case 87:
                case 90:
                case 97:
                case 210:
                case 213:
                case 214:
                case 215:
                case 216: {
                    this.RenameFilterParameter();
                    break;
                }
                default: {
                    this.jj_la1[109] = this.jj_gen;
                }
            }
            this.jj_consume_token(31);
            this.jjtree.closeNodeScope(containedInClause);
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (throwable instanceof ZKMScriptParseException) {
                    throw (ZKMScriptParseException) throwable;
                }
                throw (Error) throwable;
            } catch (Throwable throwable2) {
                if (flag) {
                    this.jjtree.closeNodeScope(containedInClause);
                }
                throw throwable2;
            }
        }
    }

    public boolean jj_3R_148() {
        return this.jj_scan_token(TRIM);
    }

    public final void MemberModifier() throws ZKMScriptParseException {
        ZKMScriptASTMemberModifier zkmScriptASTMemberModifier = new ZKMScriptASTMemberModifier();
        boolean flag = true;
        this.jjtree.openNodeScope(zkmScriptASTMemberModifier);
        try {
            this.MemberModifierHelper();
            this.jjtree.closeNodeScope(zkmScriptASTMemberModifier);
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (throwable instanceof ZKMScriptParseException) {
                    throw (ZKMScriptParseException) throwable;
                }
                throw (Error) throwable;
            } catch (Throwable throwable2) {
                if (flag) {
                    this.jjtree.closeNodeScope(zkmScriptASTMemberModifier);
                }
                throw throwable2;
            }
        }
    }

    public boolean jj_3R_149() {
        return this.jj_scan_token(PUBLIC);
    }

    public boolean jj_3R_150() {
        return this.jj_3_10();
    }

    public final void NegatedFileFilterComponent() throws ZKMScriptParseException {
        ASTNegatedFileFilterComponent negatedFileFilterComponent = new ASTNegatedFileFilterComponent();
        boolean flag = true;
        this.jjtree.openNodeScope(negatedFileFilterComponent);
        try {
            this.jj_consume_token(25);
            this.StringLiteral();
            this.jjtree.closeNodeScope(negatedFileFilterComponent);
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (throwable instanceof ZKMScriptParseException) {
                    throw (ZKMScriptParseException) throwable;
                }
                throw (Error) throwable;
            } catch (Throwable throwable2) {
                if (flag) {
                    this.jjtree.closeNodeScope(negatedFileFilterComponent);
                }
                throw throwable2;
            }
        }
    }

    public boolean jj_3R_151() {
        return this.jj_scan_token(SYNTHETIC);
    }

    public final void QualifiedClassName() throws ZKMScriptParseException {
        ASTQualifiedClassName qualifiedClassName = new ASTQualifiedClassName();
        boolean flag = true;
        this.jjtree.openNodeScope(qualifiedClassName);
        try {
            if (this.jj_2_21()) {
                this.PackageName();
            }
            this.ClassName();
            this.jjtree.closeNodeScope(qualifiedClassName);
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (throwable instanceof ZKMScriptParseException) {
                    throw (ZKMScriptParseException) throwable;
                }
                throw (Error) throwable;
            } catch (Throwable throwable2) {
                if (flag) {
                    this.jjtree.closeNodeScope(qualifiedClassName);
                }
                throw throwable2;
            }
        }
    }

    public void jj_rescan_token() {
        this.jj_rescan = true;
        int index = 0;
        int index2 = 0;

        for (byte bc = 28; index2 < bc; bc = 28) {
            try {
                ZKMScriptParserJJCalls zkmScriptParserJJCalls = this.jj_2_rtns[index];
                index2 = zkmScriptParserJJCalls.gen;

                while (true) {
                    ZKMScriptParserJJCalls zkmScriptParserJJCalls1;
                    if (index2 > this.jj_gen) {
                        this.jj_la = zkmScriptParserJJCalls.arg;
                        this.jj_lastpos = this.jj_scanpos = zkmScriptParserJJCalls.first;
                        switch (index) {
                            case 0:
                                this.jj_3R_141();
                                zkmScriptParserJJCalls1 = zkmScriptParserJJCalls.next;
                                break;
                            case 1:
                                this.jj_3R_131();
                                zkmScriptParserJJCalls1 = zkmScriptParserJJCalls.next;
                                break;
                            case 2:
                                this.jj_3R_6();
                                zkmScriptParserJJCalls1 = zkmScriptParserJJCalls.next;
                                break;
                            case 3:
                                this.jj_3_19();
                                zkmScriptParserJJCalls1 = zkmScriptParserJJCalls.next;
                                break;
                            case 4:
                                this.jj_3R_57();
                                zkmScriptParserJJCalls1 = zkmScriptParserJJCalls.next;
                                break;
                            case 5:
                                this.jj_3R_11();
                                zkmScriptParserJJCalls1 = zkmScriptParserJJCalls.next;
                                break;
                            case 6:
                                this.jj_3R_150();
                                zkmScriptParserJJCalls1 = zkmScriptParserJJCalls.next;
                                break;
                            case 7:
                                this.jj_3R_215();
                                zkmScriptParserJJCalls1 = zkmScriptParserJJCalls.next;
                                break;
                            case 8:
                                this.jj_3R_115();
                                zkmScriptParserJJCalls1 = zkmScriptParserJJCalls.next;
                                break;
                            case 9:
                                this.jj_3R_245();
                                zkmScriptParserJJCalls1 = zkmScriptParserJJCalls.next;
                                break;
                            case 10:
                                this.jj_3R_59();
                                zkmScriptParserJJCalls1 = zkmScriptParserJJCalls.next;
                                break;
                            case 11:
                                this.jj_3_18();
                                zkmScriptParserJJCalls1 = zkmScriptParserJJCalls.next;
                                break;
                            case 12:
                                this.jj_3_2();
                                zkmScriptParserJJCalls1 = zkmScriptParserJJCalls.next;
                                break;
                            case 13:
                                this.jj_3R_267();
                                zkmScriptParserJJCalls1 = zkmScriptParserJJCalls.next;
                                break;
                            case 14:
                                this.jj_3R_240();
                                zkmScriptParserJJCalls1 = zkmScriptParserJJCalls.next;
                                break;
                            case 15:
                                this.jj_3R_89();
                                zkmScriptParserJJCalls1 = zkmScriptParserJJCalls.next;
                                break;
                            case 16:
                                this.jj_3R_154();
                                zkmScriptParserJJCalls1 = zkmScriptParserJJCalls.next;
                                break;
                            case 17:
                                this.jj_3_13();
                                zkmScriptParserJJCalls1 = zkmScriptParserJJCalls.next;
                                break;
                            case 18:
                                this.jj_3R_181();
                                zkmScriptParserJJCalls1 = zkmScriptParserJJCalls.next;
                                break;
                            case 19:
                                this.jj_3R_12();
                                zkmScriptParserJJCalls1 = zkmScriptParserJJCalls.next;
                                break;
                            case 20:
                                this.jj_3R_270();
                                zkmScriptParserJJCalls1 = zkmScriptParserJJCalls.next;
                                break;
                            case 21:
                                this.jj_3_20();
                                zkmScriptParserJJCalls1 = zkmScriptParserJJCalls.next;
                                break;
                            case 22:
                                this.jj_3R_182();
                                zkmScriptParserJJCalls1 = zkmScriptParserJJCalls.next;
                                break;
                            case 23:
                                this.jj_3_6();
                                zkmScriptParserJJCalls1 = zkmScriptParserJJCalls.next;
                                break;
                            case 24:
                                this.jj_3R_104();
                                zkmScriptParserJJCalls1 = zkmScriptParserJJCalls.next;
                                break;
                            case 25:
                                this.jj_3_15();
                                zkmScriptParserJJCalls1 = zkmScriptParserJJCalls.next;
                                break;
                            case 26:
                                this.jj_3R_192();
                                zkmScriptParserJJCalls1 = zkmScriptParserJJCalls.next;
                                break;
                            case 27:
                                this.jj_3R_1();
                                zkmScriptParserJJCalls1 = zkmScriptParserJJCalls.next;
                                break;
                            default:
                                zkmScriptParserJJCalls1 = zkmScriptParserJJCalls.next;
                        }
                    } else {
                        zkmScriptParserJJCalls1 = zkmScriptParserJJCalls.next;
                    }

                    zkmScriptParserJJCalls = zkmScriptParserJJCalls1;
                    if (zkmScriptParserJJCalls == null) {
                        break;
                    }

                    index2 = zkmScriptParserJJCalls.gen;
                }
            } catch (ZKMScriptParserLookaheadSuccess zkmScriptParserLookaheadSuccess) {}

            index2 = ++index;
        }

        this.jj_rescan = false;
    }

    public boolean jj_2_14() {
        this.jj_la = Integer.MAX_VALUE;
        this.jj_lastpos = this.jj_scanpos = this.token;

        try {
            return !this.jj_3R_12();
        } catch (ZKMScriptParserLookaheadSuccess zkmScriptParserLookaheadSuccess) {} finally {
            this.jj_save(19, Integer.MAX_VALUE);
        }

        return true;
    }

    public boolean jj_3R_152() {
        return this.jj_scan_token(INTERFACE);
    }

    public boolean jj_3R_153() {
        return this.jj_scan_token(KEEP) ? true : this.jj_scan_token(DOT);
    }

    public final void AutoReflectionType() throws ZKMScriptParseException {
        ASTAutoReflectionType autoReflectionType = new ASTAutoReflectionType();
        boolean flag = true;
        this.jjtree.openNodeScope(autoReflectionType);

        try {
            switch (this.jj_nt.kind) {
                case 43:
                    ZKMScriptToken zkmScriptToken1 = this.jj_consume_token(43);
                    this.jjtree.closeNodeScope(autoReflectionType);
                    flag = false;
                    autoReflectionType.setValue(zkmScriptToken1.image);
                    break;
                case NORMAL:
                    ZKMScriptToken zkmScriptToken = this.jj_consume_token(NORMAL);
                    this.jjtree.closeNodeScope(autoReflectionType);
                    flag = false;
                    autoReflectionType.setValue(zkmScriptToken.image);
                    break;
                default:
                    this.jj_la1[122] = this.jj_gen;
                    this.jj_consume_token(-1);
                    throw new ZKMScriptParseException();
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(autoReflectionType);
            }
        }
    }

    public boolean jj_3R_154() {
        if (this.jj_3_11()) {
            return true;
        }

        ZKMScriptToken zkmScriptToken = this.jj_scanpos;
        if (this.jj_scan_token(AND)) {
            this.jj_scanpos = zkmScriptToken;
            if (this.jj_scan_token(SEMICOLON)) {
                return true;
            }
        }

        return false;
    }

    public boolean jj_3_10() {
        return this.jj_3R_108() ? true : this.jj_scan_token(BANG);
    }

    public final void DeleteAnnotationsParameter() throws ZKMScriptParseException {
        ASTDeleteAnnotationsParameter deleteAnnotationsParameter = new ASTDeleteAnnotationsParameter();
        boolean flag = true;
        this.jjtree.openNodeScope(deleteAnnotationsParameter);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(DELETE_ANNOTATION_ATTRIBUTES);
            this.jj_consume_token(ASSIGN);
            this.Boolean();
            this.jjtree.closeNodeScope(deleteAnnotationsParameter);
            flag = false;
            deleteAnnotationsParameter.setParameterName(zkmScriptToken.image);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(deleteAnnotationsParameter);
            }
        }
    }

    public final void LastModifiedTime() throws ZKMScriptParseException {
        ASTLastModifiedTime lastModifiedTime = new ASTLastModifiedTime();
        boolean flag = true;
        this.jjtree.openNodeScope(lastModifiedTime);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(LAST_MODIFIED_TIME);
            this.jj_consume_token(ASSIGN);
            this.StringLiteral();
            this.jjtree.closeNodeScope(lastModifiedTime);
            flag = false;
            lastModifiedTime.setParameterName(zkmScriptToken.image);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(lastModifiedTime);
            }
        }
    }

    public final void ReferencingAnnotation() throws ZKMScriptParseException {
        ASTReferencingAnnotation referencingAnnotation = new ASTReferencingAnnotation();
        boolean flag = true;
        this.jjtree.openNodeScope(referencingAnnotation);
        try {
            this.jj_consume_token(27);
            this.QualifiedClassName();
            this.jjtree.closeNodeScope(referencingAnnotation);
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (throwable instanceof ZKMScriptParseException) {
                    throw (ZKMScriptParseException) throwable;
                }
                throw (Error) throwable;
            } catch (Throwable throwable2) {
                if (flag) {
                    this.jjtree.closeNodeScope(referencingAnnotation);
                }
                throw throwable2;
            }
        }
    }

    public boolean jj_3R_155() {
        return this.jj_scan_token(STAR);
    }

    public final void StringLiteral() throws ZKMScriptParseException {
        ZKMScriptASTStringLiteral zkmScriptASTStringLiteral = new ZKMScriptASTStringLiteral();
        boolean flag = true;
        this.jjtree.openNodeScope(zkmScriptASTStringLiteral);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(QUOTE_210);
            this.jjtree.closeNodeScope(zkmScriptASTStringLiteral);
            flag = false;
            String value = zkmScriptToken.image;
            value = value.substring(1, value.length() - 1);
            value = ZKMStringUtils.replaceAll(value, ESCAPED_QUOTE, "\"");
            zkmScriptASTStringLiteral.setValue(value);
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(zkmScriptASTStringLiteral);
            }
        }
    }

    public boolean jj_3R_156() {
        return this.jj_scan_token(EXECUTE);
    }

    public boolean jj_3R_157() {
        return this.jj_scan_token(LINKED_CLASS_NAME_WITH_SUFFIX);
    }

    public boolean jj_3R_158() {
        return this.jj_scan_token(43);
    }

    public boolean jj_3R_159() {
        ZKMScriptToken zkmScriptToken = this.jj_scanpos;
        if (this.jj_3R_149()) {
            this.jj_scanpos = zkmScriptToken;
            if (this.jj_3R_210()) {
                this.jj_scanpos = zkmScriptToken;
                if (this.jj_3R_185()) {
                    this.jj_scanpos = zkmScriptToken;
                    if (this.jj_3R_33()) {
                        this.jj_scanpos = zkmScriptToken;
                        if (this.jj_3R_214()) {
                            this.jj_scanpos = zkmScriptToken;
                            if (this.jj_3R_36()) {
                                this.jj_scanpos = zkmScriptToken;
                                if (this.jj_3R_99()) {
                                    this.jj_scanpos = zkmScriptToken;
                                    if (this.jj_3R_167()) {
                                        this.jj_scanpos = zkmScriptToken;
                                        if (this.jj_3R_187()) {
                                            this.jj_scanpos = zkmScriptToken;
                                            if (this.jj_3R_97()) {
                                                this.jj_scanpos = zkmScriptToken;
                                                if (this.jj_3R_204()) {
                                                    this.jj_scanpos = zkmScriptToken;
                                                    if (this.jj_3R_34()) {
                                                        this.jj_scanpos = zkmScriptToken;
                                                        if (this.jj_3R_250()) {
                                                            this.jj_scanpos = zkmScriptToken;
                                                            if (this.jj_3R_162()) {
                                                                return true;
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        return false;
    }

    public boolean jj_3R_160() {
        return this.jj_scan_token(BRIDGE);
    }

    public boolean jj_3R_161() {
        ZKMScriptToken zkmScriptToken = this.jj_scanpos;
        if (this.jj_3R_38()) {
            this.jj_scanpos = zkmScriptToken;
            if (this.jj_3R_83()) {
                this.jj_scanpos = zkmScriptToken;
                if (this.jj_3R_65()) {
                    this.jj_scanpos = zkmScriptToken;
                    if (this.jj_3R_101()) {
                        this.jj_scanpos = zkmScriptToken;
                        if (this.jj_3R_174()) {
                            this.jj_scanpos = zkmScriptToken;
                            if (this.jj_3R_21()) {
                                this.jj_scanpos = zkmScriptToken;
                                if (this.jj_3R_248()) {
                                    this.jj_scanpos = zkmScriptToken;
                                    if (this.jj_3R_87()) {
                                        this.jj_scanpos = zkmScriptToken;
                                        if (this.jj_3R_261()) {
                                            this.jj_scanpos = zkmScriptToken;
                                            if (this.jj_3R_4()) {
                                                this.jj_scanpos = zkmScriptToken;
                                                if (this.jj_3R_74()) {
                                                    this.jj_scanpos = zkmScriptToken;
                                                    if (this.jj_3R_72()) {
                                                        this.jj_scanpos = zkmScriptToken;
                                                        if (this.jj_3R_78()) {
                                                            this.jj_scanpos = zkmScriptToken;
                                                            if (this.jj_3R_158()) {
                                                                this.jj_scanpos = zkmScriptToken;
                                                                if (this.jj_3R_46()) {
                                                                    this.jj_scanpos = zkmScriptToken;
                                                                    if (this.jj_3R_223()) {
                                                                        this.jj_scanpos = zkmScriptToken;
                                                                        if (this.jj_3R_147()) {
                                                                            this.jj_scanpos = zkmScriptToken;
                                                                            if (this.jj_3R_105()) {
                                                                                this.jj_scanpos = zkmScriptToken;
                                                                                if (this.jj_3R_229()) {
                                                                                    this.jj_scanpos = zkmScriptToken;
                                                                                    if (this.jj_3R_190()) {
                                                                                        this.jj_scanpos = zkmScriptToken;
                                                                                        if (this.jj_3R_71()) {
                                                                                            this.jj_scanpos = zkmScriptToken;
                                                                                            if (this.jj_3R_273()) {
                                                                                                this.jj_scanpos = zkmScriptToken;
                                                                                                if (this.jj_3R_132()) {
                                                                                                    this.jj_scanpos = zkmScriptToken;
                                                                                                    if (this.jj_3R_194()) {
                                                                                                        this.jj_scanpos = zkmScriptToken;
                                                                                                        if (this.jj_3R_43()) {
                                                                                                            this.jj_scanpos = zkmScriptToken;
                                                                                                            if (this.jj_3R_235()) {
                                                                                                                this.jj_scanpos = zkmScriptToken;
                                                                                                                if (this.jj_3R_88()) {
                                                                                                                    this.jj_scanpos = zkmScriptToken;
                                                                                                                    if (this.jj_3R_40()) {
                                                                                                                        this.jj_scanpos = zkmScriptToken;
                                                                                                                        if (this.jj_3R_225()) {
                                                                                                                            return true;
                                                                                                                        }
                                                                                                                    }
                                                                                                                }
                                                                                                            }
                                                                                                        }
                                                                                                    }
                                                                                                }
                                                                                            }
                                                                                        }
                                                                                    }
                                                                                }
                                                                            }
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        return false;
    }

    public boolean jj_3R_162() {
        return this.jj_scan_token(BRIDGE);
    }

    public boolean jj_3R_163() {
        return this.jj_scan_token(37);
    }

    public boolean jj_3R_164() {
        return this.jj_scan_token(DELETE);
    }

    public boolean jj_3R_165() {
        return this.jj_scan_token(CARET);
    }

    public boolean jj_3R_166() {
        return this.jj_scan_token(ENUM);
    }

    public final ZKMScriptSimpleNode IntegerEncryptionUnexcludeStatement() throws ZKMScriptParseException {
        ASTIntegerEncryptionUnexcludeStatement integerEncryptionUnexcludeStatement = new ASTIntegerEncryptionUnexcludeStatement();
        boolean flag = true;
        this.jjtree.openNodeScope(integerEncryptionUnexcludeStatement);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(INTEGER_ENCRYPTION_UNEXCLUDE);
            this.currentStatementKind = 174;
            this.RenameFilterParameter();
            ZKMScriptToken zkmScriptToken1 = this.jj_nt;

            while (true) {
                switch (zkmScriptToken1.kind) {
                    case AND:
                        this.jj_consume_token(AND);
                        this.RenameFilterParameter();
                        zkmScriptToken1 = this.jj_nt;
                        break;
                    default:
                        this.jj_la1[25] = this.jj_gen;
                        this.jj_consume_token(SEMICOLON);
                        this.jjtree.closeNodeScope(integerEncryptionUnexcludeStatement);
                        flag = false;
                        integerEncryptionUnexcludeStatement.setLineNumber(zkmScriptToken.endLine);
                        return integerEncryptionUnexcludeStatement;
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
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(integerEncryptionUnexcludeStatement);
            }
        }
    }

    public boolean jj_3R_167() {
        return this.jj_scan_token(VOLATILE);
    }

    public boolean jj_3R_168() {
        return this.jj_scan_token(INIT);
    }

    public boolean jj_2_15() {
        this.jj_la = Integer.MAX_VALUE;
        this.jj_lastpos = this.jj_scanpos = this.token;

        try {
            return !this.jj_3R_240();
        } catch (ZKMScriptParserLookaheadSuccess zkmScriptParserLookaheadSuccess) {} finally {
            this.jj_save(14, Integer.MAX_VALUE);
        }

        return true;
    }

    public boolean jj_3_11() {
        return this.jj_scan_token(AT) ? true : this.jj_3R_213();
    }

    public final void MethodArguments() throws ZKMScriptParseException {
        ZKMScriptASTMethodArguments zkmScriptASTMethodArguments = new ZKMScriptASTMethodArguments();
        boolean flag = true;
        this.jjtree.openNodeScope(zkmScriptASTMethodArguments);
        try {
            this.MethodParameter();
            ZKMScriptToken zkmScriptToken = this.jj_nt;
            block7:
            while (true) {
                switch (zkmScriptToken.kind) {
                    case 20: {
                        break;
                    }
                    default: {
                        this.jj_la1[178] = this.jj_gen;
                        break block7;
                    }
                }
                this.jj_consume_token(20);
                this.MethodParameter();
                zkmScriptToken = this.jj_nt;
            }
            this.jjtree.closeNodeScope(zkmScriptASTMethodArguments);
            return;
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (!(throwable instanceof ZKMScriptParseException)) throw (Error) throwable;
                throw (ZKMScriptParseException) throwable;
            } catch (Throwable throwable2) {
                if (!flag) throw throwable2;
                this.jjtree.closeNodeScope(zkmScriptASTMethodArguments);
                throw throwable2;
            }
        }
    }

    public boolean jj_3R_169() {
        return this.jj_scan_token(EXCLUDE) ? true : this.jj_scan_token(DOT);
    }

    public final void ModuleName() throws ZKMScriptParseException {
        ASTModuleName moduleName = new ASTModuleName();
        boolean flag = true;
        this.jjtree.openNodeScope(moduleName);
        try {
            while (this.jj_2_13()) {
                this.ModuleNameComponent();
                this.jj_consume_token(21);
            }
            this.ModuleNameComponent();
            this.jj_consume_token(22);
            this.jjtree.closeNodeScope(moduleName);
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (throwable instanceof ZKMScriptParseException) {
                    throw (ZKMScriptParseException) throwable;
                }
                throw (Error) throwable;
            } catch (Throwable throwable2) {
                if (flag) {
                    this.jjtree.closeNodeScope(moduleName);
                }
                throw throwable2;
            }
        }
    }

    public boolean jj_3R_170() {
        return this.jj_scan_token(43) ? true : this.jj_scan_token(DOT);
    }

    public boolean jj_3R_171() {
        return this.jj_scan_token(PUBLIC);
    }

    public final void LocalVariableParameterType() throws ZKMScriptParseException {
        ASTLocalVariableParameterType localVariableParameterType = new ASTLocalVariableParameterType();
        boolean flag = true;
        this.jjtree.openNodeScope(localVariableParameterType);

        try {
            switch (this.jj_nt.kind) {
                case KEEP:
                    ZKMScriptToken zkmScriptToken5 = this.jj_consume_token(KEEP);
                    this.jjtree.closeNodeScope(localVariableParameterType);
                    flag = false;
                    localVariableParameterType.setValue(zkmScriptToken5.image);
                    break;
                case DELETE:
                    ZKMScriptToken zkmScriptToken4 = this.jj_consume_token(DELETE);
                    this.jjtree.closeNodeScope(localVariableParameterType);
                    flag = false;
                    localVariableParameterType.setValue(zkmScriptToken4.image);
                    break;
                case OBFUSCATE:
                    ZKMScriptToken zkmScriptToken3 = this.jj_consume_token(OBFUSCATE);
                    this.jjtree.closeNodeScope(localVariableParameterType);
                    flag = false;
                    localVariableParameterType.setValue(zkmScriptToken3.image);
                    break;
                case KEEP_VISIBLE_METHOD_PARAMETERS:
                    ZKMScriptToken zkmScriptToken2 = this.jj_consume_token(KEEP_VISIBLE_METHOD_PARAMETERS);
                    this.jjtree.closeNodeScope(localVariableParameterType);
                    flag = false;
                    localVariableParameterType.setValue(zkmScriptToken2.image);
                    break;
                case KEEP_METHOD_PARAMETERS_IF_NOT_OBFUSCATED:
                    ZKMScriptToken zkmScriptToken1 = this.jj_consume_token(KEEP_METHOD_PARAMETERS_IF_NOT_OBFUSCATED);
                    this.jjtree.closeNodeScope(localVariableParameterType);
                    flag = false;
                    localVariableParameterType.setValue(zkmScriptToken1.image);
                    break;
                case KEEP_VISIBLE_METHOD_PARAMETERS_IF_NOT_OBFUSCATED:
                    ZKMScriptToken zkmScriptToken = this.jj_consume_token(KEEP_VISIBLE_METHOD_PARAMETERS_IF_NOT_OBFUSCATED);
                    this.jjtree.closeNodeScope(localVariableParameterType);
                    flag = false;
                    localVariableParameterType.setValue(zkmScriptToken.image);
                    break;
                default:
                    this.jj_la1[132] = this.jj_gen;
                    this.jj_consume_token(-1);
                    throw new ZKMScriptParseException();
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(localVariableParameterType);
            }
        }
    }

    public final ZKMScriptSimpleNode ExistingSerializedClassesStatement() throws ZKMScriptParseException {
        ASTExistingSerializedClassesStatement existingSerializedClassesStatement = new ASTExistingSerializedClassesStatement();
        boolean flag = true;
        this.jjtree.openNodeScope(existingSerializedClassesStatement);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(EXISTING_SERIALIZED_CLASSES);
            this.currentStatementKind = 169;
            this.RenameFilterParameter();
            ZKMScriptToken zkmScriptToken1 = this.jj_nt;

            while (true) {
                switch (zkmScriptToken1.kind) {
                    case AND:
                        this.jj_consume_token(AND);
                        this.RenameFilterParameter();
                        zkmScriptToken1 = this.jj_nt;
                        break;
                    default:
                        this.jj_la1[28] = this.jj_gen;
                        this.jj_consume_token(SEMICOLON);
                        this.jjtree.closeNodeScope(existingSerializedClassesStatement);
                        flag = false;
                        existingSerializedClassesStatement.setLineNumber(zkmScriptToken.endLine);
                        return existingSerializedClassesStatement;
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
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(existingSerializedClassesStatement);
            }
        }
    }

    public boolean jj_3R_172() {
        return this.jj_scan_token(WILDCARD_NAME);
    }

    public final void ObfuscateFlowParameter() throws ZKMScriptParseException {
        ASTObfuscateFlowParameter obfuscateFlowParameter = new ASTObfuscateFlowParameter();
        boolean flag = true;
        this.jjtree.openNodeScope(obfuscateFlowParameter);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(OBFUSCATE_FLOW);
            this.jj_consume_token(ASSIGN);
            this.FlowObfuscationType();
            this.jjtree.closeNodeScope(obfuscateFlowParameter);
            flag = false;
            obfuscateFlowParameter.setParameterName(zkmScriptToken.image);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(obfuscateFlowParameter);
            }
        }
    }

    public boolean jj_2_16() {
        this.jj_la = 2;
        this.jj_lastpos = this.jj_scanpos = this.token;

        try {
            return !this.jj_3_15();
        } catch (ZKMScriptParserLookaheadSuccess zkmScriptParserLookaheadSuccess) {} finally {
            this.jj_save(25, 2);
        }

        return true;
    }

    public boolean jj_3R_173() {
        return this.jj_scan_token(ENHANCED);
    }

    public final void AllowMethodParameterChangesParameter() throws ZKMScriptParseException {
        ASTAllowMethodParameterChangesParameter allowMethodParameterChangesParameter = new ASTAllowMethodParameterChangesParameter();
        boolean flag = true;
        this.jjtree.openNodeScope(allowMethodParameterChangesParameter);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(ALLOW_METHOD_PARAMETER_CHANGES);
            this.jj_consume_token(ASSIGN);
            this.Boolean();
            this.jjtree.closeNodeScope(allowMethodParameterChangesParameter);
            flag = false;
            allowMethodParameterChangesParameter.setParameterName(zkmScriptToken.image);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(allowMethodParameterChangesParameter);
            }
        }
    }

    public boolean jj_3R_174() {
        return this.jj_scan_token(RANDOMIZE);
    }

    public boolean jj_3R_175() {
        return this.jj_scan_token(SYNTHETIC);
    }

    public boolean jj_3R_176() {
        if (this.jj_3R_80()) {
            return true;
        }

        ZKMScriptToken zkmScriptToken;
        do {
            zkmScriptToken = this.jj_scanpos;
        } while (!this.jj_3_9());

        this.jj_scanpos = zkmScriptToken;
        return false;
    }

    public boolean jj_3R_177() {
        return this.jj_scan_token(BANG);
    }

    public boolean jj_3R_178() {
        return this.jj_scan_token(SEARCH);
    }

    public boolean jj_3R_179() {
        return this.jj_scan_token(37) ? true : this.jj_scan_token(DOT);
    }

    public boolean jj_3_12() {
        return this.jj_scan_token(AND_AND) ? true : this.jj_3R_222();
    }

    public boolean jj_3R_180() {
        return this.jj_scan_token(PRINT) ? true : this.jj_scan_token(DOT);
    }

    public boolean jj_3R_181() {
        ZKMScriptToken zkmScriptToken = this.jj_scanpos;
        if (this.jj_scan_token(BANG)) {
            this.jj_scanpos = zkmScriptToken;
        }

        return this.jj_scan_token(LPAREN);
    }

    public final ZKMScriptSimpleNode DefaultMethodParameterObfuscationExcludeInput() throws ZKMScriptParseException {
        ASTDefaultMethodParameterObfuscationExcludeInput defaultMethodParameterObfuscationExcludeInput = new ASTDefaultMethodParameterObfuscationExcludeInput();
        boolean flag = true;
        this.jjtree.openNodeScope(defaultMethodParameterObfuscationExcludeInput);

        try {
            switch (this.jj_nt.kind) {
                case BOM:
                    this.jj_consume_token(BOM);
                    break;
                default:
                    this.jj_la1[63] = this.jj_gen;
            }

            switch (this.jj_nt.kind) {
                case METHOD_PARAMETER_OBFUSCATION_EXCLUDE:
                    this.DefaultMethodParameterObfuscationExcludeStatement();
                    break;
                default:
                    this.jj_la1[64] = this.jj_gen;
            }

            this.jj_consume_token(EOF);
            this.jjtree.closeNodeScope(defaultMethodParameterObfuscationExcludeInput);
            flag = false;
            return defaultMethodParameterObfuscationExcludeInput;
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(defaultMethodParameterObfuscationExcludeInput);
            }
        }
    }

    public boolean jj_3R_182() {
        return this.jj_3R_75();
    }

    public boolean jj_3R_183() {
        return this.jj_scan_token(48);
    }

    public final void AssumeRuntimeVersionParameter() throws ZKMScriptParseException {
        ASTAssumeRuntimeVersionParameter assumeRuntimeVersionParameter = new ASTAssumeRuntimeVersionParameter();
        boolean flag = true;
        this.jjtree.openNodeScope(assumeRuntimeVersionParameter);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(ASSUME_RUNTIME_VERSION);
            this.jj_consume_token(ASSIGN);
            this.StringLiteral();
            this.jjtree.closeNodeScope(assumeRuntimeVersionParameter);
            flag = false;
            assumeRuntimeVersionParameter.setParameterName(zkmScriptToken.image);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(assumeRuntimeVersionParameter);
            }
        }
    }

    public final void DeriveGroupingsFromChangeLogParameter() throws ZKMScriptParseException {
        ASTDeriveGroupingsFromChangeLogParameter deriveGroupingsFromChangeLogParameter = new ASTDeriveGroupingsFromChangeLogParameter();
        boolean flag = true;
        this.jjtree.openNodeScope(deriveGroupingsFromChangeLogParameter);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(DERIVE_GROUPINGS_FROM_INPUT_CHANGE_LOG);
            this.jj_consume_token(ASSIGN);
            this.Boolean();
            this.jjtree.closeNodeScope(deriveGroupingsFromChangeLogParameter);
            flag = false;
            deriveGroupingsFromChangeLogParameter.setParameterName(zkmScriptToken.image);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(deriveGroupingsFromChangeLogParameter);
            }
        }
    }

    public final void MethodParameterChangesType() throws ZKMScriptParseException {
        ASTMethodParameterChangesType methodParameterChangesType = new ASTMethodParameterChangesType();
        boolean flag = true;
        this.jjtree.openNodeScope(methodParameterChangesType);

        try {
            switch (this.jj_nt.kind) {
                case 43:
                    ZKMScriptToken zkmScriptToken3 = this.jj_consume_token(43);
                    this.jjtree.closeNodeScope(methodParameterChangesType);
                    flag = false;
                    methodParameterChangesType.setValue(zkmScriptToken3.image);
                    break;
                case NORMAL:
                    ZKMScriptToken zkmScriptToken2 = this.jj_consume_token(NORMAL);
                    this.jjtree.closeNodeScope(methodParameterChangesType);
                    flag = false;
                    methodParameterChangesType.setValue(zkmScriptToken2.image);
                    break;
                case RANDOM:
                    ZKMScriptToken zkmScriptToken1 = this.jj_consume_token(RANDOM);
                    this.jjtree.closeNodeScope(methodParameterChangesType);
                    flag = false;
                    methodParameterChangesType.setValue(zkmScriptToken1.image);
                    break;
                case FLOW_OBFUSCATE:
                    ZKMScriptToken zkmScriptToken = this.jj_consume_token(FLOW_OBFUSCATE);
                    this.jjtree.closeNodeScope(methodParameterChangesType);
                    flag = false;
                    methodParameterChangesType.setValue(zkmScriptToken.image);
                    break;
                default:
                    this.jj_la1[123] = this.jj_gen;
                    this.jj_consume_token(-1);
                    throw new ZKMScriptParseException();
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(methodParameterChangesType);
            }
        }
    }

    public boolean jj_3R_184() {
        return this.jj_scan_token(RANDOM);
    }

    public boolean jj_3R_185() {
        return this.jj_scan_token(PACKAGE);
    }

    public boolean jj_3R_186() {
        return this.jj_scan_token(DELETE);
    }

    public boolean jj_2_17() {
        this.jj_la = Integer.MAX_VALUE;
        this.jj_lastpos = this.jj_scanpos = this.token;

        try {
            return !this.jj_3R_182();
        } catch (ZKMScriptParserLookaheadSuccess zkmScriptParserLookaheadSuccess) {} finally {
            this.jj_save(22, Integer.MAX_VALUE);
        }

        return true;
    }

    public final void BracketedClassSpecifier() throws ZKMScriptParseException {
        ASTBracketedClassSpecifier bracketedClassSpecifier = new ASTBracketedClassSpecifier();
        boolean flag = true;
        this.jjtree.openNodeScope(bracketedClassSpecifier);
        try {
            int n;
            ZKMScriptParser zkmScriptParser;
            block13:
            {
                block12:
                {
                    switch (this.jj_nt.kind) {
                        case 25: {
                            this.jj_consume_token(25);
                            bracketedClassSpecifier.setNegated();
                            break;
                        }
                        default: {
                            this.jj_la1[156] = this.jj_gen;
                            break block12;
                        }
                    }
                    zkmScriptParser = this;
                    n = 28;
                    break block13;
                }
                zkmScriptParser = this;
                n = 28;
            }
            zkmScriptParser.jj_consume_token(n);
            this.AndClassSpecifier();
            ZKMScriptToken zkmScriptToken = this.jj_nt;
            block10:
            while (true) {
                switch (zkmScriptToken.kind) {
                    case 34: {
                        break;
                    }
                    default: {
                        this.jj_la1[157] = this.jj_gen;
                        break block10;
                    }
                }
                this.jj_consume_token(34);
                this.AndClassSpecifier();
                zkmScriptToken = this.jj_nt;
            }
            this.jj_consume_token(29);
            this.jjtree.closeNodeScope(bracketedClassSpecifier);
            return;
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (!(throwable instanceof ZKMScriptParseException)) throw (Error) throwable;
                throw (ZKMScriptParseException) throwable;
            } catch (Throwable throwable2) {
                if (!flag) throw throwable2;
                this.jjtree.closeNodeScope(bracketedClassSpecifier);
                throw throwable2;
            }
        }
    }

    public boolean jj_3R_187() {
        return this.jj_scan_token(TRANSIENT);
    }

    public boolean jj_3R_188() {
        return this.jj_scan_token(37);
    }

    public boolean jj_3R_189() {
        return this.jj_scan_token(KEEP);
    }

    public boolean jj_2_18() {
        this.jj_la = Integer.MAX_VALUE;
        this.jj_lastpos = this.jj_scanpos = this.token;

        try {
            return !this.jj_3_2();
        } catch (ZKMScriptParserLookaheadSuccess zkmScriptParserLookaheadSuccess) {} finally {
            this.jj_save(12, Integer.MAX_VALUE);
        }

        return true;
    }

    public boolean jj_3R_190() {
        return this.jj_scan_token(CLASSPATH);
    }

    public final void SkipArchivePath() throws ZKMScriptParseException {
        ASTSkipArchivePath skipArchivePath = new ASTSkipArchivePath();
        boolean flag = true;
        this.jjtree.openNodeScope(skipArchivePath);
        try {
            this.jj_consume_token(16);
            this.StringLiteral();
            this.jjtree.closeNodeScope(skipArchivePath);
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (throwable instanceof ZKMScriptParseException) {
                    throw (ZKMScriptParseException) throwable;
                }
                throw (Error) throwable;
            } catch (Throwable throwable2) {
                if (flag) {
                    this.jjtree.closeNodeScope(skipArchivePath);
                }
                throw throwable2;
            }
        }
    }

    public boolean jj_3R_191() {
        return this.jj_scan_token(48);
    }

    public boolean jj_3_13() {
        if (this.jj_3_8()) {
            return true;
        } else if (this.jj_scan_token(LPAREN)) {
            return true;
        } else {
            return this.jj_3R_44() ? true : this.jj_scan_token(ASSIGN);
        }
    }

    public boolean jj_3R_192() {
        if (this.jj_3R_32()) {
            return true;
        }

        ZKMScriptToken zkmScriptToken = this.jj_scanpos;
        if (this.jj_scan_token(RBRACE)) {
            this.jj_scanpos = zkmScriptToken;
            if (this.jj_scan_token(AND_AND)) {
                this.jj_scanpos = zkmScriptToken;
                if (this.jj_scan_token(OR)) {
                    this.jj_scanpos = zkmScriptToken;
                    if (this.jj_scan_token(RPAREN)) {
                        this.jj_scanpos = zkmScriptToken;
                        if (this.jj_scan_token(AND)) {
                            this.jj_scanpos = zkmScriptToken;
                            if (this.jj_scan_token(SEMICOLON)) {
                                return true;
                            }
                        }
                    }
                }
            }
        }

        return false;
    }

    public boolean jj_3R_193() {
        return this.jj_scan_token(EXECUTE);
    }

    public boolean jj_3R_194() {
        return this.jj_scan_token(ENUM);
    }

    public final void ObfuscateReferenceStructuresType() throws ZKMScriptParseException {
        ASTObfuscateReferenceStructuresType obfuscateReferenceStructuresType = new ASTObfuscateReferenceStructuresType();
        boolean flag = true;
        this.jjtree.openNodeScope(obfuscateReferenceStructuresType);

        try {
            switch (this.jj_nt.kind) {
                case IN_SPECIAL_CLASS:
                    ZKMScriptToken zkmScriptToken1 = this.jj_consume_token(IN_SPECIAL_CLASS);
                    this.jjtree.closeNodeScope(obfuscateReferenceStructuresType);
                    flag = false;
                    obfuscateReferenceStructuresType.setValue(zkmScriptToken1.image);
                    break;
                case IN_REFERENCING_CLASSES:
                    ZKMScriptToken zkmScriptToken = this.jj_consume_token(IN_REFERENCING_CLASSES);
                    this.jjtree.closeNodeScope(obfuscateReferenceStructuresType);
                    flag = false;
                    obfuscateReferenceStructuresType.setValue(zkmScriptToken.image);
                    break;
                default:
                    this.jj_la1[125] = this.jj_gen;
                    this.jj_consume_token(-1);
                    throw new ZKMScriptParseException();
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(obfuscateReferenceStructuresType);
            }
        }
    }

    public boolean jj_2_19() {
        this.jj_la = Integer.MAX_VALUE;
        this.jj_lastpos = this.jj_scanpos = this.token;

        try {
            return !this.jj_3_13();
        } catch (ZKMScriptParserLookaheadSuccess zkmScriptParserLookaheadSuccess) {} finally {
            this.jj_save(17, Integer.MAX_VALUE);
        }

        return true;
    }

    public final void AndMethodSpecifier() throws ZKMScriptParseException {
        ASTAndMethodSpecifier andMethodSpecifier = new ASTAndMethodSpecifier();
        boolean flag = true;
        this.jjtree.openNodeScope(andMethodSpecifier);
        try {
            this.ComplexMethodSpecifier();
            ZKMScriptToken zkmScriptToken = this.jj_nt;
            block7:
            while (true) {
                switch (zkmScriptToken.kind) {
                    case 35: {
                        break;
                    }
                    default: {
                        this.jj_la1[176] = this.jj_gen;
                        break block7;
                    }
                }
                this.jj_consume_token(35);
                this.ComplexMethodSpecifier();
                zkmScriptToken = this.jj_nt;
            }
            this.jjtree.closeNodeScope(andMethodSpecifier);
            return;
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (!(throwable instanceof ZKMScriptParseException)) throw (Error) throwable;
                throw (ZKMScriptParseException) throwable;
            } catch (Throwable throwable2) {
                if (!flag) throw throwable2;
                this.jjtree.closeNodeScope(andMethodSpecifier);
                throw throwable2;
            }
        }
    }

    public final ZKMScriptSimpleNode MethodParameterChangesIncludeStatement() throws ZKMScriptParseException {
        ASTMethodParameterChangesIncludeStatement methodParameterChangesIncludeStatement = new ASTMethodParameterChangesIncludeStatement(37);
        boolean flag = true;
        this.jjtree.openNodeScope(methodParameterChangesIncludeStatement);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(METHOD_PARAMETER_CHANGES_INCLUDE);
            this.currentStatementKind = 192;
            this.RenameFilterParameter();
            ZKMScriptToken zkmScriptToken1 = this.jj_nt;

            while (true) {
                switch (zkmScriptToken1.kind) {
                    case AND:
                        this.jj_consume_token(AND);
                        this.RenameFilterParameter();
                        zkmScriptToken1 = this.jj_nt;
                        break;
                    default:
                        this.jj_la1[48] = this.jj_gen;
                        this.jj_consume_token(SEMICOLON);
                        this.jjtree.closeNodeScope(methodParameterChangesIncludeStatement);
                        flag = false;
                        methodParameterChangesIncludeStatement.setLineNumber(zkmScriptToken.endLine);
                        return methodParameterChangesIncludeStatement;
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
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(methodParameterChangesIncludeStatement);
            }
        }
    }

    public boolean jj_3R_195() {
        return this.jj_scan_token(BRIDGE);
    }

    public final ZKMScriptSimpleNode TrimUnexcludeStatement() throws ZKMScriptParseException {
        ASTTrimUnexcludeStatement trimUnexcludeStatement = new ASTTrimUnexcludeStatement();
        boolean flag = true;
        this.jjtree.openNodeScope(trimUnexcludeStatement);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(TRIM_UNEXCLUDE);
            this.currentStatementKind = 100;
            this.RenameFilterParameter();
            ZKMScriptToken zkmScriptToken1 = this.jj_nt;

            while (true) {
                switch (zkmScriptToken1.kind) {
                    case AND:
                        this.jj_consume_token(AND);
                        this.RenameFilterParameter();
                        zkmScriptToken1 = this.jj_nt;
                        break;
                    default:
                        this.jj_la1[33] = this.jj_gen;
                        this.jj_consume_token(SEMICOLON);
                        this.jjtree.closeNodeScope(trimUnexcludeStatement);
                        flag = false;
                        trimUnexcludeStatement.setLineNumber(zkmScriptToken.endLine);
                        return trimUnexcludeStatement;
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
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(trimUnexcludeStatement);
            }
        }
    }

    public final void MemberComplexAnnotationSpecifier() throws ZKMScriptParseException {
        ASTMemberComplexAnnotationSpecifier memberComplexAnnotationSpecifier = new ASTMemberComplexAnnotationSpecifier();
        boolean flag = true;
        this.jjtree.openNodeScope(memberComplexAnnotationSpecifier);
        try {
            this.ComplexAnnotationSpecifier();
            this.jjtree.closeNodeScope(memberComplexAnnotationSpecifier);
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (throwable instanceof ZKMScriptParseException) {
                    throw (ZKMScriptParseException) throwable;
                }
                throw (Error) throwable;
            } catch (Throwable throwable2) {
                if (flag) {
                    this.jjtree.closeNodeScope(memberComplexAnnotationSpecifier);
                }
                throw throwable2;
            }
        }
    }

    public boolean jj_3R_196() {
        return this.jj_scan_token(SEARCH);
    }

    public boolean jj_3R_197() {
        return this.jj_scan_token(48);
    }

    public final void OrFileFilterComponent() throws ZKMScriptParseException {
        ASTOrFileFilterComponent orFileFilterComponent = new ASTOrFileFilterComponent();
        boolean flag = true;
        this.jjtree.openNodeScope(orFileFilterComponent);
        try {
            this.jj_consume_token(34);
            switch (this.jj_nt.kind) {
                case 210: {
                    this.FileFilterComponent();
                    break;
                }
                case 25: {
                    this.NegatedFileFilterComponent();
                    break;
                }
                default: {
                    this.jj_la1[15] = this.jj_gen;
                    this.jj_consume_token(-1);
                    throw new ZKMScriptParseException();
                }
            }
            this.jjtree.closeNodeScope(orFileFilterComponent);
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (throwable instanceof ZKMScriptParseException) {
                    throw (ZKMScriptParseException) throwable;
                }
                throw (Error) throwable;
            } catch (Throwable throwable2) {
                if (flag) {
                    this.jjtree.closeNodeScope(orFileFilterComponent);
                }
                throw throwable2;
            }
        }
    }

    public final ZKMScriptSimpleNode SingleObfuscateReferencesIncludeInput() throws ZKMScriptParseException {
        ASTSingleObfuscateReferencesIncludeInput singleObfuscateReferencesIncludeInput = new ASTSingleObfuscateReferencesIncludeInput();
        boolean flag = true;
        this.jjtree.openNodeScope(singleObfuscateReferencesIncludeInput);

        try {
            switch (this.jj_nt.kind) {
                case BOM:
                    this.jj_consume_token(BOM);
                    break;
                default:
                    this.jj_la1[66] = this.jj_gen;
            }

            switch (this.jj_nt.kind) {
                case OBFUSCATE_REFERENCES_INCLUDE:
                    this.ObfuscateReferencesIncludeStatement();
                    break;
                default:
                    this.jj_la1[67] = this.jj_gen;
            }

            this.jj_consume_token(EOF);
            this.jjtree.closeNodeScope(singleObfuscateReferencesIncludeInput);
            flag = false;
            return singleObfuscateReferencesIncludeInput;
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(singleObfuscateReferencesIncludeInput);
            }
        }
    }

    public boolean jj_3R_198() {
        ZKMScriptToken zkmScriptToken = this.jj_scanpos;
        if (this.jj_3R_39()) {
            this.jj_scanpos = zkmScriptToken;
            if (this.jj_3R_278()) {
                return true;
            }
        }

        return false;
    }

    public boolean jj_3R_199() {
        return this.jj_scan_token(43);
    }

    public final ZKMScriptSimpleNode SingleRenameFilterParameter() throws ZKMScriptParseException {
        ASTSingleRenameFilterParameter singleRenameFilterParameter = new ASTSingleRenameFilterParameter();
        boolean flag = true;
        this.jjtree.openNodeScope(singleRenameFilterParameter);

        try {
            switch (this.jj_nt.kind) {
                case BOM:
                    this.jj_consume_token(BOM);
                    break;
                default:
                    this.jj_la1[68] = this.jj_gen;
            }

            this.RenameFilterParameter();
            this.jj_consume_token(SEMICOLON);
            this.jj_consume_token(EOF);
            this.jjtree.closeNodeScope(singleRenameFilterParameter);
            flag = false;
            return singleRenameFilterParameter;
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(singleRenameFilterParameter);
            }
        }
    }

    public final void ResetRemoveMethodCallsStatement() throws ZKMScriptParseException {
        ASTResetRemoveMethodCallsStatement resetRemoveMethodCallsStatement = new ASTResetRemoveMethodCallsStatement();
        boolean flag = true;
        this.jjtree.openNodeScope(resetRemoveMethodCallsStatement);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(RESET_REMOVE_METHOD_CALLS);
            this.currentStatementKind = 158;
            this.jj_consume_token(SEMICOLON);
            this.jjtree.closeNodeScope(resetRemoveMethodCallsStatement);
            flag = false;
            resetRemoveMethodCallsStatement.setLineNumber(zkmScriptToken.endLine);
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(resetRemoveMethodCallsStatement);
            }
        }
    }

    public final void LinkMethodSignature() throws ZKMScriptParseException {
        ASTLinkMethodSignature linkMethodSignature = new ASTLinkMethodSignature();
        boolean flag = true;
        this.jjtree.openNodeScope(linkMethodSignature);
        try {
            this.LinkMethodName();
            this.jj_consume_token(28);
            switch (this.jj_nt.kind) {
                case 23:
                case 25:
                case 27:
                case 28:
                case 32:
                case 37:
                case 39:
                case 40:
                case 42:
                case 43:
                case 45:
                case 46:
                case 47:
                case 48:
                case 51:
                case 52:
                case 56:
                case 60:
                case 61:
                case 63:
                case 64:
                case 69:
                case 71:
                case 74:
                case 77:
                case 80:
                case 81:
                case 85:
                case 86:
                case 87:
                case 90:
                case 213: {
                    this.MethodArguments();
                    break;
                }
                default: {
                    this.jj_la1[171] = this.jj_gen;
                }
            }
            this.jj_consume_token(29);
            this.jjtree.closeNodeScope(linkMethodSignature);
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (throwable instanceof ZKMScriptParseException) {
                    throw (ZKMScriptParseException) throwable;
                }
                throw (Error) throwable;
            } catch (Throwable throwable2) {
                if (flag) {
                    this.jjtree.closeNodeScope(linkMethodSignature);
                }
                throw throwable2;
            }
        }
    }

    public boolean jj_3R_200() {
        return this.jj_scan_token(GC);
    }

    public final void NegatedMemberModifier() throws ZKMScriptParseException {
        ASTNegatedMemberModifier negatedMemberModifier = new ASTNegatedMemberModifier();
        boolean flag = true;
        this.jjtree.openNodeScope(negatedMemberModifier);
        try {
            this.jj_consume_token(25);
            this.MemberModifierHelper();
            this.jjtree.closeNodeScope(negatedMemberModifier);
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (throwable instanceof ZKMScriptParseException) {
                    throw (ZKMScriptParseException) throwable;
                }
                throw (Error) throwable;
            } catch (Throwable throwable2) {
                if (flag) {
                    this.jjtree.closeNodeScope(negatedMemberModifier);
                }
                throw throwable2;
            }
        }
    }

    public boolean jj_scan_token(int value) {
        if (this.jj_scanpos == this.jj_lastpos) {
            this.jj_la--;
            if (this.jj_scanpos.next == null) {
                this.jj_lastpos = this.jj_scanpos = this.jj_scanpos.next = this.token_source.getNextToken();
            } else {
                this.jj_lastpos = this.jj_scanpos = this.jj_scanpos.next;
            }
        } else {
            this.jj_scanpos = this.jj_scanpos.next;
        }

        if (this.jj_rescan) {
            int index = 0;

            ZKMScriptToken zkmScriptToken;
            for (zkmScriptToken = this.token; zkmScriptToken != null && zkmScriptToken != this.jj_scanpos; zkmScriptToken = zkmScriptToken.next) {
                index++;
            }

            if (zkmScriptToken != null) {
                this.jj_add_error_token(value, index);
            }
        }

        if (this.jj_scanpos.kind != value) {
            return true;
        } else if (this.jj_la == 0 && this.jj_scanpos == this.jj_lastpos) {
            throw this.jj_ls;
        } else {
            return false;
        }
    }

    public final void SaveAllParameter() throws ZKMScriptParseException {
        ASTSaveAllParameter saveAllParameter = new ASTSaveAllParameter();
        boolean flag = true;
        this.jjtree.openNodeScope(saveAllParameter);
        try {
            switch (this.jj_nt.kind) {
                case 132: {
                    this.ArchiveCompressionParameter();
                    break;
                }
                case 157: {
                    this.DeleteEmptyDirectoriesParameter();
                    break;
                }
                case 129: {
                    this.DeleteXMLCommentsParameter();
                    break;
                }
                case 120: {
                    this.LastModifiedTime();
                    break;
                }
                default: {
                    this.jj_la1[75] = this.jj_gen;
                    this.jj_consume_token(-1);
                    throw new ZKMScriptParseException();
                }
            }
            this.jjtree.closeNodeScope(saveAllParameter);
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (throwable instanceof ZKMScriptParseException) {
                    throw (ZKMScriptParseException) throwable;
                }
                throw (Error) throwable;
            } catch (Throwable throwable2) {
                if (flag) {
                    this.jjtree.closeNodeScope(saveAllParameter);
                }
                throw throwable2;
            }
        }
    }

    public boolean jj_3_14() {
        return this.jj_scan_token(OR) ? true : this.jj_3R_176();
    }

    public boolean jj_3R_201() {
        return this.jj_scan_token(EXCLUDE);
    }

    public boolean jj_3R_202() {
        return this.jj_scan_token(STAR);
    }

    public final void BracketedFieldSpecifier() throws ZKMScriptParseException {
        ASTBracketedFieldSpecifier bracketedFieldSpecifier = new ASTBracketedFieldSpecifier();
        boolean flag = true;
        this.jjtree.openNodeScope(bracketedFieldSpecifier);
        try {
            int n;
            ZKMScriptParser zkmScriptParser;
            block13:
            {
                block12:
                {
                    switch (this.jj_nt.kind) {
                        case 25: {
                            this.jj_consume_token(25);
                            bracketedFieldSpecifier.setNegated();
                            break;
                        }
                        default: {
                            this.jj_la1[162] = this.jj_gen;
                            break block12;
                        }
                    }
                    zkmScriptParser = this;
                    n = 28;
                    break block13;
                }
                zkmScriptParser = this;
                n = 28;
            }
            zkmScriptParser.jj_consume_token(n);
            this.AndFieldSpecifier();
            ZKMScriptToken zkmScriptToken = this.jj_nt;
            block10:
            while (true) {
                switch (zkmScriptToken.kind) {
                    case 34: {
                        break;
                    }
                    default: {
                        this.jj_la1[163] = this.jj_gen;
                        break block10;
                    }
                }
                this.jj_consume_token(34);
                this.AndFieldSpecifier();
                zkmScriptToken = this.jj_nt;
            }
            this.jj_consume_token(29);
            this.jjtree.closeNodeScope(bracketedFieldSpecifier);
            return;
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (!(throwable instanceof ZKMScriptParseException)) throw (Error) throwable;
                throw (ZKMScriptParseException) throwable;
            } catch (Throwable throwable2) {
                if (!flag) throw throwable2;
                this.jjtree.closeNodeScope(bracketedFieldSpecifier);
                throw throwable2;
            }
        }
    }

    public boolean jj_3R_203() {
        return this.jj_scan_token(WILDCARD_NAME);
    }

    public final void MakeClassesPublicParameter() throws ZKMScriptParseException {
        ASTMakeClassesPublicParameter makeClassesPublicParameter = new ASTMakeClassesPublicParameter();
        boolean flag = true;
        this.jjtree.openNodeScope(makeClassesPublicParameter);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(MAKE_CLASSES_PUBLIC);
            this.jj_consume_token(ASSIGN);
            this.Boolean();
            this.jjtree.closeNodeScope(makeClassesPublicParameter);
            flag = false;
            makeClassesPublicParameter.setParameterName(zkmScriptToken.image);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(makeClassesPublicParameter);
            }
        }
    }

    public final ZKMScriptSimpleNode DefaultExcludeInput() throws ZKMScriptParseException {
        ASTDefaultExcludeInput defaultExcludeInput = new ASTDefaultExcludeInput();
        boolean flag = true;
        this.jjtree.openNodeScope(defaultExcludeInput);

        try {
            switch (this.jj_nt.kind) {
                case BOM:
                    this.jj_consume_token(BOM);
                    break;
                default:
                    this.jj_la1[54] = this.jj_gen;
            }

            switch (this.jj_nt.kind) {
                case EXCLUDE:
                    this.DefaultExcludeStatement();
                    break;
                default:
                    this.jj_la1[55] = this.jj_gen;
            }

            this.jj_consume_token(EOF);
            this.jjtree.closeNodeScope(defaultExcludeInput);
            flag = false;
            return defaultExcludeInput;
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(defaultExcludeInput);
            }
        }
    }

    public boolean jj_3_15() {
        return this.jj_scan_token(DOT) ? true : this.jj_3R_205();
    }

    public final void LocalVariablesParameter() throws ZKMScriptParseException {
        ASTLocalVariablesParameter localVariablesParameter = new ASTLocalVariablesParameter();
        boolean flag = true;
        this.jjtree.openNodeScope(localVariablesParameter);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(LOCAL_VARIABLES);
            this.jj_consume_token(ASSIGN);
            this.LocalVariableParameterType();
            this.jjtree.closeNodeScope(localVariablesParameter);
            flag = false;
            localVariablesParameter.setParameterName(zkmScriptToken.image);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(localVariablesParameter);
            }
        }
    }

    public boolean jj_3R_204() {
        return this.jj_scan_token(NATIVE);
    }

    public boolean jj_3R_205() {
        ZKMScriptToken zkmScriptToken = this.jj_scanpos;
        if (this.jj_3R_117()) {
            this.jj_scanpos = zkmScriptToken;
            if (this.jj_3R_264()) {
                this.jj_scanpos = zkmScriptToken;
                if (this.jj_3R_22()) {
                    this.jj_scanpos = zkmScriptToken;
                    if (this.jj_3R_221()) {
                        this.jj_scanpos = zkmScriptToken;
                        if (this.jj_3R_266()) {
                            this.jj_scanpos = zkmScriptToken;
                            if (this.jj_3R_56()) {
                                this.jj_scanpos = zkmScriptToken;
                                if (this.jj_3R_73()) {
                                    this.jj_scanpos = zkmScriptToken;
                                    if (this.jj_3R_212()) {
                                        this.jj_scanpos = zkmScriptToken;
                                        if (this.jj_3R_136()) {
                                            this.jj_scanpos = zkmScriptToken;
                                            if (this.jj_3R_124()) {
                                                this.jj_scanpos = zkmScriptToken;
                                                if (this.jj_3R_243()) {
                                                    this.jj_scanpos = zkmScriptToken;
                                                    if (this.jj_3R_252()) {
                                                        this.jj_scanpos = zkmScriptToken;
                                                        if (this.jj_3R_70()) {
                                                            this.jj_scanpos = zkmScriptToken;
                                                            if (this.jj_3R_67()) {
                                                                this.jj_scanpos = zkmScriptToken;
                                                                if (this.jj_3R_103()) {
                                                                    this.jj_scanpos = zkmScriptToken;
                                                                    if (this.jj_3R_61()) {
                                                                        this.jj_scanpos = zkmScriptToken;
                                                                        if (this.jj_3R_163()) {
                                                                            this.jj_scanpos = zkmScriptToken;
                                                                            if (this.jj_3R_208()) {
                                                                                this.jj_scanpos = zkmScriptToken;
                                                                                if (this.jj_3R_262()) {
                                                                                    this.jj_scanpos = zkmScriptToken;
                                                                                    if (this.jj_3R_121()) {
                                                                                        this.jj_scanpos = zkmScriptToken;
                                                                                        if (this.jj_3R_130()) {
                                                                                            this.jj_scanpos = zkmScriptToken;
                                                                                            if (this.jj_3R_64()) {
                                                                                                this.jj_scanpos = zkmScriptToken;
                                                                                                if (this.jj_3R_79()) {
                                                                                                    this.jj_scanpos = zkmScriptToken;
                                                                                                    if (this.jj_3R_251()) {
                                                                                                        this.jj_scanpos = zkmScriptToken;
                                                                                                        if (this.jj_3R_91()) {
                                                                                                            this.jj_scanpos = zkmScriptToken;
                                                                                                            if (this.jj_3R_206()) {
                                                                                                                this.jj_scanpos = zkmScriptToken;
                                                                                                                if (this.jj_3R_48()) {
                                                                                                                    this.jj_scanpos = zkmScriptToken;
                                                                                                                    if (this.jj_3R_219()) {
                                                                                                                        return true;
                                                                                                                    }
                                                                                                                }
                                                                                                            }
                                                                                                        }
                                                                                                    }
                                                                                                }
                                                                                            }
                                                                                        }
                                                                                    }
                                                                                }
                                                                            }
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        return false;
    }

    public boolean jj_3R_206() {
        return this.jj_scan_token(ENHANCED);
    }

    public boolean jj_3R_207() {
        return this.jj_scan_token(OBFUSCATE);
    }

    public final void ResetIntegerEncryptionExclusionsStatement() throws ZKMScriptParseException {
        ASTResetIntegerEncryptionExclusionsStatement resetIntegerEncryptionExclusionsStatement = new ASTResetIntegerEncryptionExclusionsStatement();
        boolean flag = true;
        this.jjtree.openNodeScope(resetIntegerEncryptionExclusionsStatement);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(RESET_INTEGER_ENCRYPTION_EXCLUSIONS);
            this.currentStatementKind = 198;
            this.jj_consume_token(SEMICOLON);
            this.jjtree.closeNodeScope(resetIntegerEncryptionExclusionsStatement);
            flag = false;
            resetIntegerEncryptionExclusionsStatement.setLineNumber(zkmScriptToken.endLine);
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(resetIntegerEncryptionExclusionsStatement);
            }
        }
    }

    public boolean jj_3R_208() {
        return this.jj_scan_token(OBFUSCATE);
    }

    public boolean jj_3R_209() {
        return this.jj_scan_token(ANNOTATION);
    }

    public final void ComplexPackageSpecifier() throws ZKMScriptParseException {
        ASTComplexPackageSpecifier complexPackageSpecifier = new ASTComplexPackageSpecifier();
        boolean flag = true;
        this.jjtree.openNodeScope(complexPackageSpecifier);
        try {
            switch (this.jj_nt.kind) {
                case 25:
                case 28: {
                    this.BracketedPackageSpecifier();
                    break;
                }
                case 23:
                case 36:
                case 37:
                case 39:
                case 40:
                case 42:
                case 43:
                case 45:
                case 46:
                case 47:
                case 48:
                case 51:
                case 52:
                case 56:
                case 60:
                case 61:
                case 63:
                case 64:
                case 67:
                case 69:
                case 71:
                case 74:
                case 77:
                case 80:
                case 81:
                case 85:
                case 86:
                case 87:
                case 90:
                case 213:
                case 214: {
                    this.PackageName();
                    break;
                }
                default: {
                    this.jj_la1[143] = this.jj_gen;
                    this.jj_consume_token(-1);
                    throw new ZKMScriptParseException();
                }
            }
            switch (this.jj_nt.kind) {
                case 21: {
                    this.jj_consume_token(21);
                    complexPackageSpecifier.setIncludesSubpackages();
                    break;
                }
                default: {
                    this.jj_la1[144] = this.jj_gen;
                }
            }
            switch (this.jj_nt.kind) {
                case 26: {
                    this.jj_consume_token(26);
                    complexPackageSpecifier.setExcludesPackageName();
                    break;
                }
                default: {
                    this.jj_la1[145] = this.jj_gen;
                }
            }
            this.jjtree.closeNodeScope(complexPackageSpecifier);
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (throwable instanceof ZKMScriptParseException) {
                    throw (ZKMScriptParseException) throwable;
                }
                throw (Error) throwable;
            } catch (Throwable throwable2) {
                if (flag) {
                    this.jjtree.closeNodeScope(complexPackageSpecifier);
                }
                throw throwable2;
            }
        }
    }

    public final void ResetObfuscateExceptionsExclusionsStatement() throws ZKMScriptParseException {
        ASTResetObfuscateExceptionsExclusionsStatement resetObfuscateExceptionsExclusionsStatement = new ASTResetObfuscateExceptionsExclusionsStatement();
        boolean flag = true;
        this.jjtree.openNodeScope(resetObfuscateExceptionsExclusionsStatement);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(RESET_OBFUSCATE_EXCEPTIONS_EXCLUSIONS);
            this.currentStatementKind = 204;
            this.jj_consume_token(SEMICOLON);
            this.jjtree.closeNodeScope(resetObfuscateExceptionsExclusionsStatement);
            flag = false;
            resetObfuscateExceptionsExclusionsStatement.setLineNumber(zkmScriptToken.endLine);
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(resetObfuscateExceptionsExclusionsStatement);
            }
        }
    }

    public boolean jj_3R_210() {
        return this.jj_scan_token(PROTECTED);
    }

    public final void BooleanOrIfNameNotObfuscated() throws ZKMScriptParseException {
        ASTBooleanOrIfNameNotObfuscated booleanOrIfNameNotObfuscated = new ASTBooleanOrIfNameNotObfuscated();
        boolean flag = true;
        this.jjtree.openNodeScope(booleanOrIfNameNotObfuscated);

        try {
            switch (this.jj_nt.kind) {
                case 41:
                    ZKMScriptToken zkmScriptToken2 = this.jj_consume_token(41);
                    this.jjtree.closeNodeScope(booleanOrIfNameNotObfuscated);
                    flag = false;
                    booleanOrIfNameNotObfuscated.setValue(zkmScriptToken2.image);
                    break;
                case FALSE:
                    ZKMScriptToken zkmScriptToken1 = this.jj_consume_token(FALSE);
                    this.jjtree.closeNodeScope(booleanOrIfNameNotObfuscated);
                    flag = false;
                    booleanOrIfNameNotObfuscated.setValue(zkmScriptToken1.image);
                    break;
                case IF_NAME_NOT_OBFUSCATED:
                    ZKMScriptToken zkmScriptToken = this.jj_consume_token(IF_NAME_NOT_OBFUSCATED);
                    this.jjtree.closeNodeScope(booleanOrIfNameNotObfuscated);
                    flag = false;
                    booleanOrIfNameNotObfuscated.setValue(zkmScriptToken.image);
                    break;
                default:
                    this.jj_la1[185] = this.jj_gen;
                    this.jj_consume_token(-1);
                    throw new ZKMScriptParseException();
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(booleanOrIfNameNotObfuscated);
            }
        }
    }

    public boolean jj_3R_211() {
        return this.jj_scan_token(EXCLUDE);
    }

    public boolean jj_3R_212() {
        return this.jj_scan_token(EXCLUDE);
    }

    public final void Grouping() throws ZKMScriptParseException {
        ASTGrouping grouping = new ASTGrouping();
        boolean flag = true;
        this.jjtree.openNodeScope(grouping);
        try {
            this.RenameFilterParameter();
            ZKMScriptToken zkmScriptToken = this.jj_nt;
            block7:
            while (true) {
                switch (zkmScriptToken.kind) {
                    case 38: {
                        break;
                    }
                    default: {
                        this.jj_la1[53] = this.jj_gen;
                        break block7;
                    }
                }
                this.jj_consume_token(38);
                this.RenameFilterParameter();
                zkmScriptToken = this.jj_nt;
            }
            this.jjtree.closeNodeScope(grouping);
            return;
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (!(throwable instanceof ZKMScriptParseException)) throw (Error) throwable;
                throw (ZKMScriptParseException) throwable;
            } catch (Throwable throwable2) {
                if (!flag) throw throwable2;
                this.jjtree.closeNodeScope(grouping);
                throw throwable2;
            }
        }
    }

    public boolean jj_3R_213() {
        ZKMScriptToken zkmScriptToken = this.jj_scanpos;
        if (this.jj_3R_140()) {
            this.jj_scanpos = zkmScriptToken;
        }

        return this.jj_3R_133();
    }

    public final void ResetTrimExclusionsStatement() throws ZKMScriptParseException {
        ASTResetTrimExclusionsStatement resetTrimExclusionsStatement = new ASTResetTrimExclusionsStatement();
        boolean flag = true;
        this.jjtree.openNodeScope(resetTrimExclusionsStatement);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(RESET_TRIM_EXCLUSIONS);
            this.currentStatementKind = 138;
            this.jj_consume_token(SEMICOLON);
            this.jjtree.closeNodeScope(resetTrimExclusionsStatement);
            flag = false;
            resetTrimExclusionsStatement.setLineNumber(zkmScriptToken.endLine);
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(resetTrimExclusionsStatement);
            }
        }
    }

    public boolean jj_3R_214() {
        return this.jj_scan_token(FINAL);
    }

    public boolean jj_3R_215() {
        return this.jj_3R_128();
    }

    public boolean jj_2_20() {
        this.jj_la = Integer.MAX_VALUE;
        this.jj_lastpos = this.jj_scanpos = this.token;

        try {
            return !this.jj_3R_181();
        } catch (ZKMScriptParserLookaheadSuccess zkmScriptParserLookaheadSuccess) {} finally {
            this.jj_save(18, Integer.MAX_VALUE);
        }

        return true;
    }

    public boolean jj_3R_216() {
        return this.jj_scan_token(NORMAL);
    }

    public boolean jj_3R_217() {
        return this.jj_scan_token(BANG);
    }

    public boolean jj_3R_218() {
        return this.jj_scan_token(RANDOMIZE) ? true : this.jj_scan_token(DOT);
    }

    public final void ExecuteStatement() throws ZKMScriptParseException {
        ASTExecuteStatement executeStatement = new ASTExecuteStatement();
        boolean flag = true;
        this.jjtree.openNodeScope(executeStatement);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(EXECUTE);
            this.currentStatementKind = 69;
            this.StringLiteral();
            this.jj_consume_token(SEMICOLON);
            this.jjtree.closeNodeScope(executeStatement);
            flag = false;
            executeStatement.setLineNumber(zkmScriptToken.endLine);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(executeStatement);
            }
        }
    }

    public boolean jj_3R_219() {
        return this.jj_scan_token(ASCII);
    }

    public boolean jj_3R_220() {
        return this.jj_scan_token(CLASSPATH);
    }

    public boolean jj_3R_221() {
        return this.jj_scan_token(OPEN);
    }

    public boolean jj_3R_222() {
        ZKMScriptToken zkmScriptToken = this.jj_scanpos;
        if (this.jj_3R_27()) {
            this.jj_scanpos = zkmScriptToken;
            if (this.jj_3R_15()) {
                return true;
            }
        }

        return false;
    }

    public final ZKMScriptSimpleNode StringEncryptionExcludeStatement() throws ZKMScriptParseException {
        ASTStringEncryptionExcludeStatement stringEncryptionExcludeStatement = new ASTStringEncryptionExcludeStatement();
        boolean flag = true;
        this.jjtree.openNodeScope(stringEncryptionExcludeStatement);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(STRING_ENCRYPTION_EXCLUDE);
            this.currentStatementKind = 162;
            this.RenameFilterParameter();
            ZKMScriptToken zkmScriptToken1 = this.jj_nt;

            while (true) {
                switch (zkmScriptToken1.kind) {
                    case AND:
                        this.jj_consume_token(AND);
                        this.RenameFilterParameter();
                        zkmScriptToken1 = this.jj_nt;
                        break;
                    default:
                        this.jj_la1[22] = this.jj_gen;
                        this.jj_consume_token(SEMICOLON);
                        this.jjtree.closeNodeScope(stringEncryptionExcludeStatement);
                        flag = false;
                        stringEncryptionExcludeStatement.setLineNumber(zkmScriptToken.endLine);
                        return stringEncryptionExcludeStatement;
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
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(stringEncryptionExcludeStatement);
            }
        }
    }

    public boolean jj_3R_223() {
        return this.jj_scan_token(48);
    }

    public boolean jj_3R_224() {
        return this.jj_scan_token(ABSTRACT);
    }

    public boolean jj_3R_225() {
        return this.jj_scan_token(ASCII);
    }

    public boolean jj_3R_226() {
        return this.jj_scan_token(ENUM);
    }

    public boolean jj_2_21() {
        this.jj_la = Integer.MAX_VALUE;
        this.jj_lastpos = this.jj_scanpos = this.token;

        try {
            return !this.jj_3R_1();
        } catch (ZKMScriptParserLookaheadSuccess zkmScriptParserLookaheadSuccess) {} finally {
            this.jj_save(27, Integer.MAX_VALUE);
        }

        return true;
    }

    public boolean jj_2_22() {
        this.jj_la = Integer.MAX_VALUE;
        this.jj_lastpos = this.jj_scanpos = this.token;

        try {
            return !this.jj_3R_6();
        } catch (ZKMScriptParserLookaheadSuccess zkmScriptParserLookaheadSuccess) {} finally {
            this.jj_save(2, Integer.MAX_VALUE);
        }

        return true;
    }

    public boolean jj_3R_227() {
        return this.jj_scan_token(GROUPINGS);
    }

    public boolean jj_3R_228() {
        return this.jj_scan_token(SEARCH) ? true : this.jj_scan_token(DOT);
    }

    public final ZKMScriptSimpleNode MethodParameterObfuscationIncludeStatement() throws ZKMScriptParseException {
        ASTMethodParameterObfuscationIncludeStatement methodParameterObfuscationIncludeStatement = new ASTMethodParameterObfuscationIncludeStatement();
        boolean flag = true;
        this.jjtree.openNodeScope(methodParameterObfuscationIncludeStatement);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(METHOD_PARAMETER_OBFUSCATION_INCLUDE);
            this.currentStatementKind = 199;
            this.RenameFilterParameter();
            ZKMScriptToken zkmScriptToken1 = this.jj_nt;

            while (true) {
                switch (zkmScriptToken1.kind) {
                    case AND:
                        this.jj_consume_token(AND);
                        this.RenameFilterParameter();
                        zkmScriptToken1 = this.jj_nt;
                        break;
                    default:
                        this.jj_la1[50] = this.jj_gen;
                        this.jj_consume_token(SEMICOLON);
                        this.jjtree.closeNodeScope(methodParameterObfuscationIncludeStatement);
                        flag = false;
                        methodParameterObfuscationIncludeStatement.setLineNumber(zkmScriptToken.endLine);
                        return methodParameterObfuscationIncludeStatement;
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
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(methodParameterObfuscationIncludeStatement);
            }
        }
    }

    public boolean jj_3R_229() {
        return this.jj_scan_token(OBFUSCATE);
    }

    public boolean jj_3R_230() {
        return this.jj_scan_token(ASCII);
    }

    public boolean jj_3R_231() {
        return this.jj_scan_token(48) ? true : this.jj_scan_token(DOT);
    }

    public boolean jj_3_16() {
        return this.jj_3R_53() ? true : this.jj_scan_token(DOT);
    }

    public boolean jj_2_23() {
        this.jj_la = Integer.MAX_VALUE;
        this.jj_lastpos = this.jj_scanpos = this.token;

        try {
            return !this.jj_3R_192();
        } catch (ZKMScriptParserLookaheadSuccess zkmScriptParserLookaheadSuccess) {} finally {
            this.jj_save(26, Integer.MAX_VALUE);
        }

        return true;
    }

    public boolean jj_3R_232() {
        return this.jj_scan_token(CARET);
    }

    public boolean jj_3R_233() {
        ZKMScriptToken zkmScriptToken = this.jj_scanpos;
        if (this.jj_3R_217()) {
            this.jj_scanpos = zkmScriptToken;
        }

        if (this.jj_scan_token(LPAREN)) {
            return true;
        }

        if (this.jj_3R_123()) {
            return true;
        }

        do {
            zkmScriptToken = this.jj_scanpos;
        } while (!this.jj_3_3());

        this.jj_scanpos = zkmScriptToken;
        return this.jj_scan_token(RPAREN);
    }

    public boolean jj_3R_234() {
        return this.jj_scan_token(RANDOMIZE);
    }

    public boolean jj_3R_235() {
        return this.jj_scan_token(BRIDGE);
    }

    public final ZKMScriptSimpleNode DefaultMethodParameterObfuscationExcludeStatement() throws ZKMScriptParseException {
        ASTDefaultMethodParameterObfuscationExcludeStatement defaultMethodParameterObfuscationExcludeStatement = new ASTDefaultMethodParameterObfuscationExcludeStatement();
        boolean flag = true;
        this.jjtree.openNodeScope(defaultMethodParameterObfuscationExcludeStatement);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(METHOD_PARAMETER_OBFUSCATION_EXCLUDE);
            this.currentStatementKind = 200;
            this.RenameFilterParameter();
            ZKMScriptToken zkmScriptToken1 = this.jj_nt;

            while (true) {
                switch (zkmScriptToken1.kind) {
                    case AND:
                        this.jj_consume_token(AND);
                        this.RenameFilterParameter();
                        zkmScriptToken1 = this.jj_nt;
                        break;
                    default:
                        this.jj_la1[65] = this.jj_gen;
                        this.jj_consume_token(SEMICOLON);
                        this.jjtree.closeNodeScope(defaultMethodParameterObfuscationExcludeStatement);
                        flag = false;
                        defaultMethodParameterObfuscationExcludeStatement.setLineNumber(zkmScriptToken.endLine);
                        return defaultMethodParameterObfuscationExcludeStatement;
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
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(defaultMethodParameterObfuscationExcludeStatement);
            }
        }
    }

    public final void CollapsePackages() throws ZKMScriptParseException {
        ASTCollapsePackages collapsePackages = new ASTCollapsePackages();
        boolean flag = true;
        this.jjtree.openNodeScope(collapsePackages);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(COLLAPSE_PACKAGES_WITH_DEFAULT);
            this.jj_consume_token(ASSIGN);
            this.StringLiteral();
            collapsePackages.setParameterName(zkmScriptToken.image);
            this.jjtree.closeNodeScope(collapsePackages);
            flag = false;
            collapsePackages.setParameterName(zkmScriptToken.image);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(collapsePackages);
            }
        }
    }

    public final void NewNameCharactersParameter() throws ZKMScriptParseException {
        ASTNewNameCharactersParameter newNameCharactersParameter = new ASTNewNameCharactersParameter();
        boolean flag = true;
        this.jjtree.openNodeScope(newNameCharactersParameter);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(NEW_NAME_CHARACTERS);
            this.jj_consume_token(ASSIGN);
            this.CharacterType();
            this.jjtree.closeNodeScope(newNameCharactersParameter);
            flag = false;
            newNameCharactersParameter.setParameterName(zkmScriptToken.image);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(newNameCharactersParameter);
            }
        }
    }

    public boolean jj_3R_236() {
        return this.jj_scan_token(WILDCARD_NAME);
    }

    public boolean jj_2_24() {
        this.jj_la = Integer.MAX_VALUE;
        this.jj_lastpos = this.jj_scanpos = this.token;

        try {
            return !this.jj_3R_270();
        } catch (ZKMScriptParserLookaheadSuccess zkmScriptParserLookaheadSuccess) {} finally {
            this.jj_save(20, Integer.MAX_VALUE);
        }

        return true;
    }

    public boolean jj_3R_237() {
        return this.jj_3R_280();
    }

    public boolean jj_3R_238() {
        return this.jj_scan_token(90);
    }

    public final void FlowObfuscationType() throws ZKMScriptParseException {
        ASTFlowObfuscationType flowObfuscationType = new ASTFlowObfuscationType();
        boolean flag = true;
        this.jjtree.openNodeScope(flowObfuscationType);

        try {
            switch (this.jj_nt.kind) {
                case 43:
                    ZKMScriptToken zkmScriptToken4 = this.jj_consume_token(43);
                    this.jjtree.closeNodeScope(flowObfuscationType);
                    flag = false;
                    flowObfuscationType.setValue(zkmScriptToken4.image);
                    break;
                case LIGHT:
                    ZKMScriptToken zkmScriptToken3 = this.jj_consume_token(LIGHT);
                    this.jjtree.closeNodeScope(flowObfuscationType);
                    flag = false;
                    flowObfuscationType.setValue(zkmScriptToken3.image);
                    break;
                case NORMAL:
                    ZKMScriptToken zkmScriptToken2 = this.jj_consume_token(NORMAL);
                    this.jjtree.closeNodeScope(flowObfuscationType);
                    flag = false;
                    flowObfuscationType.setValue(zkmScriptToken2.image);
                    break;
                case 90:
                    ZKMScriptToken zkmScriptToken1 = this.jj_consume_token(90);
                    this.jjtree.closeNodeScope(flowObfuscationType);
                    flag = false;
                    flowObfuscationType.setValue(zkmScriptToken1.image);
                    break;
                case EXTRA_AGGRESSIVE:
                    ZKMScriptToken zkmScriptToken = this.jj_consume_token(EXTRA_AGGRESSIVE);
                    this.jjtree.closeNodeScope(flowObfuscationType);
                    flag = false;
                    flowObfuscationType.setValue(zkmScriptToken.image);
                    break;
                default:
                    this.jj_la1[126] = this.jj_gen;
                    this.jj_consume_token(-1);
                    throw new ZKMScriptParseException();
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(flowObfuscationType);
            }
        }
    }

    public final ZKMScriptSimpleNode DefaultExcludeStatement() throws ZKMScriptParseException {
        ASTDefaultExcludeStatement defaultExcludeStatement = new ASTDefaultExcludeStatement();
        boolean flag = true;
        this.jjtree.openNodeScope(defaultExcludeStatement);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(EXCLUDE);
            this.currentStatementKind = 64;
            this.RenameFilterParameter();
            ZKMScriptToken zkmScriptToken1 = this.jj_nt;

            while (true) {
                switch (zkmScriptToken1.kind) {
                    case AND:
                        this.jj_consume_token(AND);
                        this.RenameFilterParameter();
                        zkmScriptToken1 = this.jj_nt;
                        break;
                    default:
                        this.jj_la1[56] = this.jj_gen;
                        this.jj_consume_token(SEMICOLON);
                        this.jjtree.closeNodeScope(defaultExcludeStatement);
                        flag = false;
                        defaultExcludeStatement.setLineNumber(zkmScriptToken.endLine);
                        return defaultExcludeStatement;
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
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(defaultExcludeStatement);
            }
        }
    }

    public final void MethodParameterChangePackageParameter() throws ZKMScriptParseException {
        ASTMethodParameterChangePackageParameter methodParameterChangePackageParameter = new ASTMethodParameterChangePackageParameter();
        boolean flag = true;
        this.jjtree.openNodeScope(methodParameterChangePackageParameter);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(METHOD_PARAMETER_CHANGES_PACKAGE);
            this.jj_consume_token(ASSIGN);
            this.StringLiteral();
            this.jjtree.closeNodeScope(methodParameterChangePackageParameter);
            flag = false;
            methodParameterChangePackageParameter.setParameterName(zkmScriptToken.image);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(methodParameterChangePackageParameter);
            }
        }
    }

    public final void ResetMethodParameterObfuscationExclusionsStatement() throws ZKMScriptParseException {
        ASTResetMethodParameterObfuscationExclusionsStatement resetMethodParameterObfuscationExclusionsStatement = new ASTResetMethodParameterObfuscationExclusionsStatement();
        boolean flag = true;
        this.jjtree.openNodeScope(resetMethodParameterObfuscationExclusionsStatement);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(RESET_METHOD_PARAMETER_OBFUSCATION_EXCLUSIONS);
            this.currentStatementKind = 207;
            this.jj_consume_token(SEMICOLON);
            this.jjtree.closeNodeScope(resetMethodParameterObfuscationExclusionsStatement);
            flag = false;
            resetMethodParameterObfuscationExclusionsStatement.setLineNumber(zkmScriptToken.endLine);
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(resetMethodParameterObfuscationExclusionsStatement);
            }
        }
    }

    public boolean jj_2_25() {
        this.jj_la = Integer.MAX_VALUE;
        this.jj_lastpos = this.jj_scanpos = this.token;

        try {
            return !this.jj_3R_11();
        } catch (ZKMScriptParserLookaheadSuccess zkmScriptParserLookaheadSuccess) {} finally {
            this.jj_save(5, Integer.MAX_VALUE);
        }

        return true;
    }

    public final void AggressiveOverloadParameter() throws ZKMScriptParseException {
        ASTAggressiveOverloadParameter aggressiveOverloadParameter = new ASTAggressiveOverloadParameter();
        boolean flag = true;
        this.jjtree.openNodeScope(aggressiveOverloadParameter);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(AGGRESSIVE_METHOD_RENAMING);
            this.jj_consume_token(ASSIGN);
            this.Boolean();
            this.jjtree.closeNodeScope(aggressiveOverloadParameter);
            flag = false;
            aggressiveOverloadParameter.setParameterName(zkmScriptToken.image);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(aggressiveOverloadParameter);
            }
        }
    }

    public final void ObfuscateParametersType() throws ZKMScriptParseException {
        ASTObfuscateParametersType obfuscateParametersType = new ASTObfuscateParametersType();
        boolean flag = true;
        this.jjtree.openNodeScope(obfuscateParametersType);

        try {
            switch (this.jj_nt.kind) {
                case 43:
                    ZKMScriptToken zkmScriptToken1 = this.jj_consume_token(43);
                    this.jjtree.closeNodeScope(obfuscateParametersType);
                    flag = false;
                    obfuscateParametersType.setValue(zkmScriptToken1.image);
                    break;
                case NORMAL:
                    ZKMScriptToken zkmScriptToken = this.jj_consume_token(NORMAL);
                    this.jjtree.closeNodeScope(obfuscateParametersType);
                    flag = false;
                    obfuscateParametersType.setValue(zkmScriptToken.image);
                    break;
                default:
                    this.jj_la1[127] = this.jj_gen;
                    this.jj_consume_token(-1);
                    throw new ZKMScriptParseException();
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(obfuscateParametersType);
            }
        }
    }

    public boolean jj_3R_239() {
        ZKMScriptToken zkmScriptToken;
        do {
            zkmScriptToken = this.jj_scanpos;
        } while (!this.jj_3_16());

        this.jj_scanpos = zkmScriptToken;
        return this.jj_3R_53() ? true : this.jj_scan_token(SLASH);
    }

    public boolean jj_3R_240() {
        if (this.jj_3R_80()) {
            return true;
        }

        ZKMScriptToken zkmScriptToken = this.jj_scanpos;
        if (this.jj_scan_token(AND)) {
            this.jj_scanpos = zkmScriptToken;
            if (this.jj_scan_token(SEMICOLON)) {
                return true;
            }
        }

        return false;
    }

    public boolean jj_3R_241() {
        return this.jj_scan_token(37);
    }

    public boolean jj_3R_242() {
        return this.jj_scan_token(CLASSPATH);
    }

    public boolean jj_3R_243() {
        return this.jj_scan_token(SCRAMBLE);
    }

    public final ZKMScriptSimpleNode DefaultTrimExcludeInput() throws ZKMScriptParseException {
        ASTDefaultTrimExcludeInput defaultTrimExcludeInput = new ASTDefaultTrimExcludeInput();
        boolean flag = true;
        this.jjtree.openNodeScope(defaultTrimExcludeInput);

        try {
            switch (this.jj_nt.kind) {
                case BOM:
                    this.jj_consume_token(BOM);
                    break;
                default:
                    this.jj_la1[57] = this.jj_gen;
            }

            switch (this.jj_nt.kind) {
                case TRIM_EXCLUDE:
                    this.DefaultTrimExcludeStatement();
                    break;
                default:
                    this.jj_la1[58] = this.jj_gen;
            }

            this.jj_consume_token(EOF);
            this.jjtree.closeNodeScope(defaultTrimExcludeInput);
            flag = false;
            return defaultTrimExcludeInput;
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(defaultTrimExcludeInput);
            }
        }
    }

    public boolean jj_3R_244() {
        return this.jj_scan_token(TRIM);
    }

    public final void BracketedAnnotationSpecifier() throws ZKMScriptParseException {
        ASTBracketedAnnotationSpecifier bracketedAnnotationSpecifier = new ASTBracketedAnnotationSpecifier();
        boolean flag = true;
        this.jjtree.openNodeScope(bracketedAnnotationSpecifier);
        try {
            int n;
            ZKMScriptParser zkmScriptParser;
            block13:
            {
                block12:
                {
                    switch (this.jj_nt.kind) {
                        case 25: {
                            this.jj_consume_token(25);
                            bracketedAnnotationSpecifier.setNegated();
                            break;
                        }
                        default: {
                            this.jj_la1[135] = this.jj_gen;
                            break block12;
                        }
                    }
                    zkmScriptParser = this;
                    n = 28;
                    break block13;
                }
                zkmScriptParser = this;
                n = 28;
            }
            zkmScriptParser.jj_consume_token(n);
            this.AndAnnotationSpecifier();
            ZKMScriptToken zkmScriptToken = this.jj_nt;
            block10:
            while (true) {
                switch (zkmScriptToken.kind) {
                    case 34: {
                        break;
                    }
                    default: {
                        this.jj_la1[136] = this.jj_gen;
                        break block10;
                    }
                }
                this.jj_consume_token(34);
                this.AndAnnotationSpecifier();
                zkmScriptToken = this.jj_nt;
            }
            this.jj_consume_token(29);
            this.jjtree.closeNodeScope(bracketedAnnotationSpecifier);
            return;
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (!(throwable instanceof ZKMScriptParseException)) throw (Error) throwable;
                throw (ZKMScriptParseException) throwable;
            } catch (Throwable throwable2) {
                if (!flag) throw throwable2;
                this.jjtree.closeNodeScope(bracketedAnnotationSpecifier);
                throw throwable2;
            }
        }
    }

    public boolean jj_2_26() {
        this.jj_la = Integer.MAX_VALUE;
        this.jj_lastpos = this.jj_scanpos = this.token;

        try {
            return !this.jj_3R_141();
        } catch (ZKMScriptParserLookaheadSuccess zkmScriptParserLookaheadSuccess) {} finally {
            this.jj_save(0, Integer.MAX_VALUE);
        }

        return true;
    }

    public boolean jj_3R_245() {
        return this.jj_3R_222();
    }

    public final void ClassModifier() throws ZKMScriptParseException {
        ZKMScriptASTClassModifier zkmScriptASTClassModifier = new ZKMScriptASTClassModifier();
        boolean flag = true;
        this.jjtree.openNodeScope(zkmScriptASTClassModifier);

        try {
            switch (this.jj_nt.kind) {
                case ENUM:
                    ZKMScriptToken zkmScriptToken7 = this.jj_consume_token(ENUM);
                    this.jjtree.closeNodeScope(zkmScriptASTClassModifier);
                    flag = false;
                    zkmScriptASTClassModifier.setValue(zkmScriptToken7.image);
                    break;
                case FINAL:
                    ZKMScriptToken zkmScriptToken6 = this.jj_consume_token(FINAL);
                    this.jjtree.closeNodeScope(zkmScriptASTClassModifier);
                    flag = false;
                    zkmScriptASTClassModifier.setValue(zkmScriptToken6.image);
                    break;
                case PUBLIC:
                    ZKMScriptToken zkmScriptToken5 = this.jj_consume_token(PUBLIC);
                    this.jjtree.closeNodeScope(zkmScriptASTClassModifier);
                    flag = false;
                    zkmScriptASTClassModifier.setValue(zkmScriptToken5.image);
                    break;
                case PACKAGE:
                    ZKMScriptToken zkmScriptToken4 = this.jj_consume_token(PACKAGE);
                    this.jjtree.closeNodeScope(zkmScriptASTClassModifier);
                    flag = false;
                    zkmScriptASTClassModifier.setValue(zkmScriptToken4.image);
                    break;
                case ABSTRACT:
                    ZKMScriptToken zkmScriptToken3 = this.jj_consume_token(ABSTRACT);
                    this.jjtree.closeNodeScope(zkmScriptASTClassModifier);
                    flag = false;
                    zkmScriptASTClassModifier.setValue(zkmScriptToken3.image);
                    break;
                case SYNTHETIC:
                    ZKMScriptToken zkmScriptToken2 = this.jj_consume_token(SYNTHETIC);
                    this.jjtree.closeNodeScope(zkmScriptASTClassModifier);
                    flag = false;
                    zkmScriptASTClassModifier.setValue(zkmScriptToken2.image);
                    break;
                case INTERFACE:
                    ZKMScriptToken zkmScriptToken1 = this.jj_consume_token(INTERFACE);
                    this.jjtree.closeNodeScope(zkmScriptASTClassModifier);
                    flag = false;
                    zkmScriptASTClassModifier.setValue(zkmScriptToken1.image);
                    break;
                case ANNOTATION:
                    ZKMScriptToken zkmScriptToken = this.jj_consume_token(ANNOTATION);
                    this.jjtree.closeNodeScope(zkmScriptASTClassModifier);
                    flag = false;
                    zkmScriptASTClassModifier.setValue(zkmScriptToken.image);
                    break;
                default:
                    this.jj_la1[105] = this.jj_gen;
                    this.jj_consume_token(-1);
                    throw new ZKMScriptParseException();
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(zkmScriptASTClassModifier);
            }
        }
    }

    public boolean jj_3_17() {
        return this.jj_scan_token(AND_AND) ? true : this.jj_3R_198();
    }

    public final void NTStatement() throws ZKMScriptParseException {
        ASTNTStatement ntStatement = new ASTNTStatement();
        boolean flag = true;
        this.jjtree.openNodeScope(ntStatement);
        try {
            switch (this.jj_nt.kind) {
                case 161: {
                    this.IgnoreMissingReferencesStatement();
                    break;
                }
                case 39: {
                    this.LoadStatement();
                    break;
                }
                case 64: {
                    this.ExcludeStatement();
                    break;
                }
                case 79: {
                    this.UnexcludeStatement();
                    break;
                }
                case 144: {
                    this.ObfuscateFlowExcludeStatement();
                    break;
                }
                case 154: {
                    this.ObfuscateFlowUnexcludeStatement();
                    break;
                }
                case 173: {
                    this.ObfuscateExceptionsExcludeStatement();
                    break;
                }
                case 186: {
                    this.ObfuscateExceptionsUnexcludeStatement();
                    break;
                }
                case 162: {
                    this.StringEncryptionExcludeStatement();
                    break;
                }
                case 170: {
                    this.StringEncryptionUnexcludeStatement();
                    break;
                }
                case 164: {
                    this.IntegerEncryptionExcludeStatement();
                    break;
                }
                case 174: {
                    this.IntegerEncryptionUnexcludeStatement();
                    break;
                }
                case 152: {
                    this.LongEncryptionExcludeStatement();
                    break;
                }
                case 159: {
                    this.LongEncryptionUnexcludeStatement();
                    break;
                }
                case 169: {
                    this.ExistingSerializedClassesStatement();
                    break;
                }
                case 98: {
                    this.FixedClassesStatement();
                    break;
                }
                case 94: {
                    this.TrimExcludeStatement();
                    break;
                }
                case 100: {
                    this.TrimUnexcludeStatement();
                    break;
                }
                case 180: {
                    this.ObfuscateReferencesIncludeStatement();
                    break;
                }
                case 181: {
                    this.ObfuscateReferencesExcludeStatement();
                    break;
                }
                case 165: {
                    this.RemoveMethodCallsIncludeStatement();
                    break;
                }
                case 166: {
                    this.RemoveMethodCallsExcludeStatement();
                    break;
                }
                case 86: {
                    this.GroupingsStatement();
                    break;
                }
                case 127: {
                    this.RemoveMethodCallsStatement();
                    break;
                }
                case 192: {
                    this.MethodParameterChangesIncludeStatement();
                    break;
                }
                case 193: {
                    this.MethodParameterChangesExcludeStatement();
                    break;
                }
                case 199: {
                    this.MethodParameterObfuscationIncludeStatement();
                    break;
                }
                case 200: {
                    this.MethodParameterObfuscationExcludeStatement();
                    break;
                }
                case 45: {
                    this.TrimStatement();
                    break;
                }
                case 80: {
                    this.ClasspathStatement();
                    break;
                }
                case 81: {
                    this.ObfuscateStatement();
                    break;
                }
                case 146: {
                    this.AccessedByReflectionStatement();
                    break;
                }
                case 182: {
                    this.AccessedByReflectionExcludeStatement();
                    break;
                }
                case 167: {
                    this.ClassInitializationOrderStatement();
                    break;
                }
                case 65: {
                    this.SaveAllStatement();
                    break;
                }
                case 111: {
                    this.ResetExclusionsStatement();
                    break;
                }
                case 189: {
                    this.ResetObfuscateFlowExclusionsStatement();
                    break;
                }
                case 204: {
                    this.ResetObfuscateExceptionsExclusionsStatement();
                    break;
                }
                case 197: {
                    this.ResetStringEncryptionExclusionsStatement();
                    break;
                }
                case 198: {
                    this.ResetIntegerEncryptionExclusionsStatement();
                    break;
                }
                case 190: {
                    this.ResetLongEncryptionExclusionsStatement();
                    break;
                }
                case 195: {
                    this.ResetExistingSerializedClassesStatement();
                    break;
                }
                case 126: {
                    this.ResetFixedClassesStatement();
                    break;
                }
                case 107: {
                    this.ResetGroupingsStatement();
                    break;
                }
                case 187: {
                    this.ResetIgnoreMissingReferencesStatement();
                    break;
                }
                case 138: {
                    this.ResetTrimExclusionsStatement();
                    break;
                }
                case 171: {
                    this.ResetAccessedByReflectionStatement();
                    break;
                }
                case 203: {
                    this.ResetObfuscateReferenceExclusionsStatement();
                    break;
                }
                case 158: {
                    this.ResetRemoveMethodCallsStatement();
                    break;
                }
                case 206: {
                    this.ResetMethodParameterChangesExclusionsStatement();
                    break;
                }
                case 207: {
                    this.ResetMethodParameterObfuscationExclusionsStatement();
                    break;
                }
                case 191: {
                    this.ResetClassInitializationOrderStatement();
                    break;
                }
                case 36: {
                    this.GarbageCollectStatement();
                    break;
                }
                case 69: {
                    this.ExecuteStatement();
                    break;
                }
                case 46: {
                    this.PrintStatement();
                    break;
                }
                default: {
                    this.jj_la1[2] = this.jj_gen;
                    this.jj_consume_token(-1);
                    throw new ZKMScriptParseException();
                }
            }
            this.jjtree.closeNodeScope(ntStatement);
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (throwable instanceof ZKMScriptParseException) {
                    throw (ZKMScriptParseException) throwable;
                }
                throw (Error) throwable;
            } catch (Throwable throwable2) {
                if (flag) {
                    this.jjtree.closeNodeScope(ntStatement);
                }
                throw throwable2;
            }
        }
    }

    public final void PreverifyParameter() throws ZKMScriptParseException {
        ASTPreverifyParameter preverifyParameter = new ASTPreverifyParameter();
        boolean flag = true;
        this.jjtree.openNodeScope(preverifyParameter);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(PREVERIFY);
            this.jj_consume_token(ASSIGN);
            this.Boolean();
            this.jjtree.closeNodeScope(preverifyParameter);
            flag = false;
            preverifyParameter.setParameterName(zkmScriptToken.image);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(preverifyParameter);
            }
        }
    }

    public final void HideStaticMethodNamesParameter() throws ZKMScriptParseException {
        ASTHideStaticMethodNamesParameter hideStaticMethodNamesParameter = new ASTHideStaticMethodNamesParameter();
        boolean flag = true;
        this.jjtree.openNodeScope(hideStaticMethodNamesParameter);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(HIDE_STATIC_METHOD_NAMES);
            this.jj_consume_token(ASSIGN);
            this.Boolean();
            this.jjtree.closeNodeScope(hideStaticMethodNamesParameter);
            flag = false;
            hideStaticMethodNamesParameter.setParameterName(zkmScriptToken.image);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(hideStaticMethodNamesParameter);
            }
        }
    }

    public boolean jj_2_27() {
        this.jj_la = Integer.MAX_VALUE;
        this.jj_lastpos = this.jj_scanpos = this.token;

        try {
            return !this.jj_3R_245();
        } catch (ZKMScriptParserLookaheadSuccess zkmScriptParserLookaheadSuccess) {} finally {
            this.jj_save(9, Integer.MAX_VALUE);
        }

        return true;
    }

    public boolean jj_3R_246() {
        return this.jj_scan_token(ANNOTATION) ? true : this.jj_scan_token(DOT);
    }

    public boolean jj_3R_247() {
        return this.jj_3R_75();
    }

    public boolean jj_3R_248() {
        return this.jj_scan_token(DELETE);
    }

    public final void ArchiveCompressionType() throws ZKMScriptParseException {
        ASTArchiveCompressionType archiveCompressionType = new ASTArchiveCompressionType();
        boolean flag = true;
        this.jjtree.openNodeScope(archiveCompressionType);

        try {
            switch (this.jj_nt.kind) {
                case 37:
                    ZKMScriptToken zkmScriptToken2 = this.jj_consume_token(37);
                    this.jjtree.closeNodeScope(archiveCompressionType);
                    flag = false;
                    archiveCompressionType.setValue(zkmScriptToken2.image);
                    break;
                case 43:
                    ZKMScriptToken zkmScriptToken1 = this.jj_consume_token(43);
                    this.jjtree.closeNodeScope(archiveCompressionType);
                    flag = false;
                    archiveCompressionType.setValue(zkmScriptToken1.image);
                    break;
                case AS_IS:
                    ZKMScriptToken zkmScriptToken = this.jj_consume_token(AS_IS);
                    this.jjtree.closeNodeScope(archiveCompressionType);
                    flag = false;
                    archiveCompressionType.setValue(zkmScriptToken.image);
                    break;
                default:
                    this.jj_la1[76] = this.jj_gen;
                    this.jj_consume_token(-1);
                    throw new ZKMScriptParseException();
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(archiveCompressionType);
            }
        }
    }

    public boolean jj_3R_249() {
        if (this.jj_3R_247()) {
            return true;
        }

        ZKMScriptToken zkmScriptToken;
        do {
            zkmScriptToken = this.jj_scanpos;
        } while (!this.jj_3R_247());

        this.jj_scanpos = zkmScriptToken;
        return false;
    }

    public final ZKMScriptSimpleNode GroupingsStatement() throws ZKMScriptParseException {
        ASTGroupingsStatement groupingsStatement = new ASTGroupingsStatement();
        boolean flag = true;
        this.jjtree.openNodeScope(groupingsStatement);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(GROUPINGS);
            this.currentStatementKind = 86;
            ZKMScriptParser zkmScriptParser1 = this;
            byte value = 30;

            while (true) {
                zkmScriptParser1.jj_consume_token(value);
                this.Grouping();
                this.jj_consume_token(RBRACE);
                switch (this.jj_nt.kind) {
                    case LBRACE:
                        zkmScriptParser1 = this;
                        value = 30;
                        break;
                    default:
                        this.jj_la1[52] = this.jj_gen;
                        this.jj_consume_token(SEMICOLON);
                        this.jjtree.closeNodeScope(groupingsStatement);
                        flag = false;
                        groupingsStatement.setLineNumber(zkmScriptToken.endLine);
                        return groupingsStatement;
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
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(groupingsStatement);
            }
        }
    }

    public boolean jj_3R_250() {
        return this.jj_scan_token(ENUM);
    }

    public boolean jj_3R_251() {
        return this.jj_scan_token(ANNOTATION);
    }

    public final void ClassInitializationOrderStatement() throws ZKMScriptParseException {
        ASTClassInitializationOrderStatement classInitializationOrderStatement = new ASTClassInitializationOrderStatement();
        boolean flag = true;
        this.jjtree.openNodeScope(classInitializationOrderStatement);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(CLASS_INITIALIZATION_ORDER);
            this.currentStatementKind = 167;
            this.ClassInitializationOrder();
            ZKMScriptToken zkmScriptToken1 = this.jj_nt;

            while (true) {
                switch (zkmScriptToken1.kind) {
                    case AND:
                        this.jj_consume_token(AND);
                        this.ClassInitializationOrder();
                        zkmScriptToken1 = this.jj_nt;
                        break;
                    default:
                        this.jj_la1[78] = this.jj_gen;
                        this.jj_consume_token(SEMICOLON);
                        this.jjtree.closeNodeScope(classInitializationOrderStatement);
                        flag = false;
                        classInitializationOrderStatement.setLineNumber(zkmScriptToken.endLine);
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
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(classInitializationOrderStatement);
            }
        }
    }

    public boolean jj_3R_252() {
        return this.jj_scan_token(NORMAL);
    }

    public final void KeepBalancedLocksParameter() throws ZKMScriptParseException {
        ASTKeepBalancedLocksParameter keepBalancedLocksParameter = new ASTKeepBalancedLocksParameter();
        boolean flag = true;
        this.jjtree.openNodeScope(keepBalancedLocksParameter);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(KEEP_BALANCED_LOCKS);
            this.jj_consume_token(ASSIGN);
            this.Boolean();
            this.jjtree.closeNodeScope(keepBalancedLocksParameter);
            flag = false;
            keepBalancedLocksParameter.setParameterName(zkmScriptToken.image);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(keepBalancedLocksParameter);
            }
        }
    }

    public boolean jj_3_18() {
        return this.jj_3R_198() ? true : this.jj_scan_token(LPAREN);
    }

    public boolean jj_3R_253() {
        return this.jj_scan_token(ENUM);
    }

    public final void DeleteXMLCommentsParameter() throws ZKMScriptParseException {
        ASTDeleteXMLCommentsParameter deleteXMLCommentsParameter = new ASTDeleteXMLCommentsParameter();
        boolean flag = true;
        this.jjtree.openNodeScope(deleteXMLCommentsParameter);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(DELETE_XMLCOMMENTS);
            this.jj_consume_token(ASSIGN);
            this.Boolean();
            this.jjtree.closeNodeScope(deleteXMLCommentsParameter);
            flag = false;
            deleteXMLCommentsParameter.setParameterName(zkmScriptToken.image);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(deleteXMLCommentsParameter);
            }
        }
    }

    public final void AndModuleSpecifier() throws ZKMScriptParseException {
        ASTAndModuleSpecifier andModuleSpecifier = new ASTAndModuleSpecifier();
        boolean flag = true;
        this.jjtree.openNodeScope(andModuleSpecifier);
        try {
            this.ComplexModuleSpecifier();
            ZKMScriptToken zkmScriptToken = this.jj_nt;
            block7:
            while (true) {
                switch (zkmScriptToken.kind) {
                    case 35: {
                        break;
                    }
                    default: {
                        this.jj_la1[142] = this.jj_gen;
                        break block7;
                    }
                }
                this.jj_consume_token(35);
                this.ComplexModuleSpecifier();
                zkmScriptToken = this.jj_nt;
            }
            this.jjtree.closeNodeScope(andModuleSpecifier);
            return;
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (!(throwable instanceof ZKMScriptParseException)) throw (Error) throwable;
                throw (ZKMScriptParseException) throwable;
            } catch (Throwable throwable2) {
                if (!flag) throw throwable2;
                this.jjtree.closeNodeScope(andModuleSpecifier);
                throw throwable2;
            }
        }
    }

    public boolean jj_3R_254() {
        return this.jj_scan_token(BRIDGE) ? true : this.jj_scan_token(DOT);
    }

    public boolean jj_3R_255() {
        return this.jj_3_10();
    }

    public boolean jj_3R_256() {
        return this.jj_3R_159();
    }

    public final void ReferencingAnnotationComponentName() throws ZKMScriptParseException {
        ASTReferencingAnnotationComponentName referencingAnnotationComponentName = new ASTReferencingAnnotationComponentName();
        boolean flag = true;
        this.jjtree.openNodeScope(referencingAnnotationComponentName);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(NAME);
            this.jjtree.closeNodeScope(referencingAnnotationComponentName);
            flag = false;
            referencingAnnotationComponentName.setValue(zkmScriptToken.image);
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(referencingAnnotationComponentName);
            }
        }
    }

    public final void ResetMethodParameterChangesExclusionsStatement() throws ZKMScriptParseException {
        ASTResetMethodParameterChangesExclusionsStatement resetMethodParameterChangesExclusionsStatement = new ASTResetMethodParameterChangesExclusionsStatement();
        boolean flag = true;
        this.jjtree.openNodeScope(resetMethodParameterChangesExclusionsStatement);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(RESET_METHOD_PARAMETER_CHANGES_EXCLUSIONS);
            this.currentStatementKind = 206;
            this.jj_consume_token(SEMICOLON);
            this.jjtree.closeNodeScope(resetMethodParameterChangesExclusionsStatement);
            flag = false;
            resetMethodParameterChangesExclusionsStatement.setLineNumber(zkmScriptToken.endLine);
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(resetMethodParameterChangesExclusionsStatement);
            }
        }
    }

    public final void ResetObfuscateFlowExclusionsStatement() throws ZKMScriptParseException {
        ASTResetObfuscateFlowExclusionsStatement resetObfuscateFlowExclusionsStatement = new ASTResetObfuscateFlowExclusionsStatement();
        boolean flag = true;
        this.jjtree.openNodeScope(resetObfuscateFlowExclusionsStatement);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(RESET_OBFUSCATE_FLOW_EXCLUSIONS);
            this.currentStatementKind = 189;
            this.jj_consume_token(SEMICOLON);
            this.jjtree.closeNodeScope(resetObfuscateFlowExclusionsStatement);
            flag = false;
            resetObfuscateFlowExclusionsStatement.setLineNumber(zkmScriptToken.endLine);
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(resetObfuscateFlowExclusionsStatement);
            }
        }
    }

    public final void ResetObfuscateReferenceExclusionsStatement() throws ZKMScriptParseException {
        ASTResetObfuscateReferenceExclusionsStatement resetObfuscateReferenceExclusionsStatement = new ASTResetObfuscateReferenceExclusionsStatement();
        boolean flag = true;
        this.jjtree.openNodeScope(resetObfuscateReferenceExclusionsStatement);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(RESET_OBFUSCATE_REFERENCE_EXCLUSIONS);
            this.currentStatementKind = 203;
            this.jj_consume_token(SEMICOLON);
            this.jjtree.closeNodeScope(resetObfuscateReferenceExclusionsStatement);
            flag = false;
            resetObfuscateReferenceExclusionsStatement.setLineNumber(zkmScriptToken.endLine);
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(resetObfuscateReferenceExclusionsStatement);
            }
        }
    }

    public final void MethodParametersParameter() throws ZKMScriptParseException {
        ASTMethodParametersParameter methodParametersParameter = new ASTMethodParametersParameter();
        boolean flag = true;
        this.jjtree.openNodeScope(methodParametersParameter);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(METHOD_PARAMETERS);
            this.jj_consume_token(ASSIGN);
            this.MethodParametersParameterType();
            this.jjtree.closeNodeScope(methodParametersParameter);
            flag = false;
            methodParametersParameter.setParameterName(zkmScriptToken.image);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(methodParametersParameter);
            }
        }
    }

    public final ZKMScriptSimpleNode TrimStatement() throws ZKMScriptParseException {
        ASTTrimStatement trimStatement = new ASTTrimStatement();
        boolean flag = true;
        this.jjtree.openNodeScope(trimStatement);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(TRIM);
            this.currentStatementKind = 45;
            ZKMScriptToken zkmScriptToken1 = this.jj_nt;

            while (true) {
                switch (zkmScriptToken1.kind) {
                    case DELETE_UNKNOWN_ATTRIBUTES:
                    case DELETE_EXCEPTION_ATTRIBUTES:
                    case DELETE_ANNOTATION_ATTRIBUTES:
                    case DELETE_SOURCE_FILE_ATTRIBUTES:
                    case DELETE_DEPRECATED_ATTRIBUTES:
                    case DELETE_DEBUG_EXTENSION_ATTRIBUTES:
                        this.TrimParameter();
                        zkmScriptToken1 = this.jj_nt;
                        break;
                    default:
                        this.jj_la1[71] = this.jj_gen;
                        this.jj_consume_token(SEMICOLON);
                        this.jjtree.closeNodeScope(trimStatement);
                        flag = false;
                        trimStatement.setLineNumber(zkmScriptToken.endLine);
                        return trimStatement;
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
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(trimStatement);
            }
        }
    }

    public boolean jj_3R_257() {
        ZKMScriptToken zkmScriptToken = this.jj_scanpos;
        if (this.jj_3R_49()) {
            this.jj_scanpos = zkmScriptToken;
            if (this.jj_3R_37()) {
                this.jj_scanpos = zkmScriptToken;
                if (this.jj_3R_236()) {
                    this.jj_scanpos = zkmScriptToken;
                    if (this.jj_3R_168()) {
                        this.jj_scanpos = zkmScriptToken;
                        if (this.jj_3R_23()) {
                            this.jj_scanpos = zkmScriptToken;
                            if (this.jj_3R_135()) {
                                this.jj_scanpos = zkmScriptToken;
                                if (this.jj_3R_234()) {
                                    this.jj_scanpos = zkmScriptToken;
                                    if (this.jj_3R_31()) {
                                        this.jj_scanpos = zkmScriptToken;
                                        if (this.jj_3R_186()) {
                                            this.jj_scanpos = zkmScriptToken;
                                            if (this.jj_3R_178()) {
                                                this.jj_scanpos = zkmScriptToken;
                                                if (this.jj_3R_127()) {
                                                    this.jj_scanpos = zkmScriptToken;
                                                    if (this.jj_3R_8()) {
                                                        this.jj_scanpos = zkmScriptToken;
                                                        if (this.jj_3R_156()) {
                                                            this.jj_scanpos = zkmScriptToken;
                                                            if (this.jj_3R_107()) {
                                                                this.jj_scanpos = zkmScriptToken;
                                                                if (this.jj_3R_216()) {
                                                                    this.jj_scanpos = zkmScriptToken;
                                                                    if (this.jj_3R_52()) {
                                                                        this.jj_scanpos = zkmScriptToken;
                                                                        if (this.jj_3R_106()) {
                                                                            this.jj_scanpos = zkmScriptToken;
                                                                            if (this.jj_3R_191()) {
                                                                                this.jj_scanpos = zkmScriptToken;
                                                                                if (this.jj_3R_279()) {
                                                                                    this.jj_scanpos = zkmScriptToken;
                                                                                    if (this.jj_3R_241()) {
                                                                                        this.jj_scanpos = zkmScriptToken;
                                                                                        if (this.jj_3R_58()) {
                                                                                            this.jj_scanpos = zkmScriptToken;
                                                                                            if (this.jj_3R_220()) {
                                                                                                this.jj_scanpos = zkmScriptToken;
                                                                                                if (this.jj_3R_102()) {
                                                                                                    this.jj_scanpos = zkmScriptToken;
                                                                                                    if (this.jj_3R_259()) {
                                                                                                        this.jj_scanpos = zkmScriptToken;
                                                                                                        if (this.jj_3R_151()) {
                                                                                                            this.jj_scanpos = zkmScriptToken;
                                                                                                            if (this.jj_3R_253()) {
                                                                                                                this.jj_scanpos = zkmScriptToken;
                                                                                                                if (this.jj_3R_277()) {
                                                                                                                    this.jj_scanpos = zkmScriptToken;
                                                                                                                    if (this.jj_3R_160()) {
                                                                                                                        this.jj_scanpos = zkmScriptToken;
                                                                                                                        if (this.jj_3R_129()) {
                                                                                                                            this.jj_scanpos = zkmScriptToken;
                                                                                                                            if (this.jj_3R_263()) {
                                                                                                                                this.jj_scanpos = zkmScriptToken;
                                                                                                                                if (this.jj_3R_230()) {
                                                                                                                                    return true;
                                                                                                                                }
                                                                                                                            }
                                                                                                                        }
                                                                                                                    }
                                                                                                                }
                                                                                                            }
                                                                                                        }
                                                                                                    }
                                                                                                }
                                                                                            }
                                                                                        }
                                                                                    }
                                                                                }
                                                                            }
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        return false;
    }

    public boolean jj_3R_258() {
        return this.jj_scan_token(ENUM) ? true : this.jj_scan_token(DOT);
    }

    public boolean jj_3R_259() {
        return this.jj_scan_token(90);
    }

    public boolean jj_3R_260() {
        return this.jj_scan_token(EXECUTE) ? true : this.jj_scan_token(DOT);
    }

    public boolean jj_3R_261() {
        return this.jj_scan_token(EXCLUDE);
    }

    public boolean jj_3R_262() {
        return this.jj_scan_token(CLASSPATH);
    }

    public final void ResetFixedClassesStatement() throws ZKMScriptParseException {
        ASTResetFixedClassesStatement resetFixedClassesStatement = new ASTResetFixedClassesStatement();
        boolean flag = true;
        this.jjtree.openNodeScope(resetFixedClassesStatement);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(RESET_FIXED_CLASSES);
            this.currentStatementKind = 126;
            this.jj_consume_token(SEMICOLON);
            this.jjtree.closeNodeScope(resetFixedClassesStatement);
            flag = false;
            resetFixedClassesStatement.setLineNumber(zkmScriptToken.endLine);
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(resetFixedClassesStatement);
            }
        }
    }

    public final void KeepGenericsParameter() throws ZKMScriptParseException {
        ASTKeepGenericsParameter keepGenericsParameter = new ASTKeepGenericsParameter();
        boolean flag = true;
        this.jjtree.openNodeScope(keepGenericsParameter);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(KEEP_GENERICS_INFO);
            this.jj_consume_token(ASSIGN);
            this.Boolean();
            this.jjtree.closeNodeScope(keepGenericsParameter);
            flag = false;
            keepGenericsParameter.setParameterName(zkmScriptToken.image);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(keepGenericsParameter);
            }
        }
    }

    public boolean jj_3R_263() {
        return this.jj_scan_token(RANDOM);
    }

    public boolean jj_3R_264() {
        return this.jj_scan_token(NAME);
    }

    public boolean jj_3R_265() {
        return this.jj_scan_token(NAME);
    }

    public final void DeleteSourceFileAttributesParameter() throws ZKMScriptParseException {
        ASTDeleteSourceFileAttributesParameter deleteSourceFileAttributesParameter = new ASTDeleteSourceFileAttributesParameter();
        boolean flag = true;
        this.jjtree.openNodeScope(deleteSourceFileAttributesParameter);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(DELETE_SOURCE_FILE_ATTRIBUTES);
            this.jj_consume_token(ASSIGN);
            this.Boolean();
            this.jjtree.closeNodeScope(deleteSourceFileAttributesParameter);
            flag = false;
            deleteSourceFileAttributesParameter.setParameterName(zkmScriptToken.image);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(deleteSourceFileAttributesParameter);
            }
        }
    }

    public final void EncryptLongConstantsParameter() throws ZKMScriptParseException {
        ASTEncryptLongConstantsParameter encryptLongConstantsParameter = new ASTEncryptLongConstantsParameter();
        boolean flag = true;
        this.jjtree.openNodeScope(encryptLongConstantsParameter);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(ENCRYPT_LONG_CONSTANTS);
            this.jj_consume_token(ASSIGN);
            this.LongEncryptionType();
            this.jjtree.closeNodeScope(encryptLongConstantsParameter);
            flag = false;
            encryptLongConstantsParameter.setParameterName(zkmScriptToken.image);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(encryptLongConstantsParameter);
            }
        }
    }

    public boolean jj_3R_266() {
        return this.jj_scan_token(PRINT);
    }

    public final void LongEncryptionType() throws ZKMScriptParseException {
        ASTLongEncryptionType longEncryptionType = new ASTLongEncryptionType();
        boolean flag = true;
        this.jjtree.openNodeScope(longEncryptionType);

        try {
            switch (this.jj_nt.kind) {
                case 43:
                    ZKMScriptToken zkmScriptToken1 = this.jj_consume_token(43);
                    this.jjtree.closeNodeScope(longEncryptionType);
                    flag = false;
                    longEncryptionType.setValue(zkmScriptToken1.image);
                    break;
                case NORMAL:
                    ZKMScriptToken zkmScriptToken = this.jj_consume_token(NORMAL);
                    this.jjtree.closeNodeScope(longEncryptionType);
                    flag = false;
                    longEncryptionType.setValue(zkmScriptToken.image);
                    break;
                default:
                    this.jj_la1[130] = this.jj_gen;
                    this.jj_consume_token(-1);
                    throw new ZKMScriptParseException();
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(longEncryptionType);
            }
        }
    }

    public boolean jj_3R_267() {
        ZKMScriptToken zkmScriptToken = this.jj_scanpos;
        if (this.jj_3R_255()) {
            this.jj_scanpos = zkmScriptToken;
        }

        zkmScriptToken = this.jj_scanpos;
        if (this.jj_3R_29()) {
            this.jj_scanpos = zkmScriptToken;
        }

        return this.jj_3R_157();
    }

    public boolean jj_3_19() {
        return this.jj_3R_198() ? true : this.jj_scan_token(LPAREN);
    }

    public final void LoadStatement() throws ZKMScriptParseException {
        ASTLoadStatement loadStatement = new ASTLoadStatement();
        boolean flag = true;
        this.jjtree.openNodeScope(loadStatement);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(OPEN);
            this.currentStatementKind = 39;
            switch (this.jj_nt.kind) {
                case OPEN_NESTED_ARCHIVES:
                    this.OpenNestedArchivesParameter();
                    break;
                default:
                    this.jj_la1[3] = this.jj_gen;
            }

            this.StringLiteral();
            switch (this.jj_nt.kind) {
                case LBRACE:
                    this.FileFilter();
                    break;
                default:
                    this.jj_la1[4] = this.jj_gen;
            }

            while (true) {
                switch (this.jj_nt.kind) {
                    case EXPECTED_FINAL_SHA256:
                    case EXPECTED_INITIAL_SHA256:
                        this.LoadParameter();
                        break;
                    default:
                        this.jj_la1[5] = this.jj_gen;
                        ZKMScriptToken zkmScriptToken1 = this.jj_nt;

                        label122:
                        while (true) {
                            switch (zkmScriptToken1.kind) {
                                case MINUS:
                                case PLUS:
                                case QUOTE_210:
                                    label115:
                                    switch (this.jj_nt.kind) {
                                        case MINUS:
                                            this.SkipArchivePath();
                                            zkmScriptToken1 = this.jj_nt;
                                            continue;
                                        case PLUS:
                                            this.UnSkipArchivePath();
                                            zkmScriptToken1 = this.jj_nt;
                                            continue;
                                        case QUOTE_210:
                                            this.StringLiteral();
                                            switch (this.jj_nt.kind) {
                                                case LBRACE:
                                                    this.FileFilter();
                                                    break label115;
                                                default:
                                                    this.jj_la1[7] = this.jj_gen;
                                                    break label115;
                                            }
                                        default:
                                            this.jj_la1[9] = this.jj_gen;
                                            this.jj_consume_token(-1);
                                            throw new ZKMScriptParseException();
                                    }

                                    while (true) {
                                        switch (this.jj_nt.kind) {
                                            case EXPECTED_FINAL_SHA256:
                                            case EXPECTED_INITIAL_SHA256:
                                                this.LoadParameter();
                                                break;
                                            default:
                                                this.jj_la1[8] = this.jj_gen;
                                                zkmScriptToken1 = this.jj_nt;
                                                continue label122;
                                        }
                                    }
                                default:
                                    this.jj_la1[6] = this.jj_gen;
                                    this.jj_consume_token(SEMICOLON);
                                    this.jjtree.closeNodeScope(loadStatement);
                                    flag = false;
                                    loadStatement.setLineNumber(zkmScriptToken.endLine);
                                    return;
                            }
                        }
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
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(loadStatement);
            }
        }
    }

    public final void AutoReflectionPackageParameter() throws ZKMScriptParseException {
        ASTAutoReflectionPackageParameter autoReflectionPackageParameter = new ASTAutoReflectionPackageParameter();
        boolean flag = true;
        this.jjtree.openNodeScope(autoReflectionPackageParameter);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(AUTO_REFLECTION_PACKAGE);
            this.jj_consume_token(ASSIGN);
            this.StringLiteral();
            this.jjtree.closeNodeScope(autoReflectionPackageParameter);
            flag = false;
            autoReflectionPackageParameter.setParameterName(zkmScriptToken.image);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(autoReflectionPackageParameter);
            }
        }
    }

    public final void QualifiedType() throws ZKMScriptParseException {
        ZKMScriptASTQualifiedType zkmScriptASTQualifiedType = new ZKMScriptASTQualifiedType();
        boolean flag = true;
        this.jjtree.openNodeScope(zkmScriptASTQualifiedType);
        try {
            this.Type();
            ZKMScriptToken zkmScriptToken = this.jj_nt;
            block10:
            while (true) {
                switch (zkmScriptToken.kind) {
                    case 21: {
                        break;
                    }
                    default: {
                        this.jj_la1[181] = this.jj_gen;
                        break block10;
                    }
                }
                this.jj_consume_token(21);
                this.Type();
                zkmScriptToken = this.jj_nt;
            }
            ZKMScriptToken zkmScriptToken2 = this.jj_nt;
            block11:
            while (true) {
                switch (zkmScriptToken2.kind) {
                    case 17: {
                        break;
                    }
                    default: {
                        this.jj_la1[182] = this.jj_gen;
                        break block11;
                    }
                }
                this.ArrayLevel();
                zkmScriptToken2 = this.jj_nt;
            }
            this.jjtree.closeNodeScope(zkmScriptASTQualifiedType);
            return;
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (!(throwable instanceof ZKMScriptParseException)) throw (Error) throwable;
                throw (ZKMScriptParseException) throwable;
            } catch (Throwable throwable2) {
                if (!flag) throw throwable2;
                this.jjtree.closeNodeScope(zkmScriptASTQualifiedType);
                throw throwable2;
            }
        }
    }

    public boolean jj_3R_268() {
        return this.jj_scan_token(LIGHT) ? true : this.jj_scan_token(DOT);
    }

    public final void ComplexClassSpecifier() throws ZKMScriptParseException {
        ASTComplexClassSpecifier complexClassSpecifier = new ASTComplexClassSpecifier();
        boolean flag = true;
        this.jjtree.openNodeScope(complexClassSpecifier);
        try {
            switch (this.jj_nt.kind) {
                case 25:
                case 28: {
                    this.BracketedClassSpecifier();
                    break;
                }
                case 23:
                case 37:
                case 39:
                case 40:
                case 42:
                case 43:
                case 45:
                case 46:
                case 47:
                case 48:
                case 51:
                case 52:
                case 56:
                case 60:
                case 61:
                case 63:
                case 64:
                case 69:
                case 71:
                case 74:
                case 77:
                case 80:
                case 81:
                case 85:
                case 86:
                case 87:
                case 90:
                case 97:
                case 213:
                case 214: {
                    this.ClassName();
                    break;
                }
                default: {
                    this.jj_la1[153] = this.jj_gen;
                    this.jj_consume_token(-1);
                    throw new ZKMScriptParseException();
                }
            }
            block6:
            switch (this.jj_nt.kind) {
                case 24:
                case 26: {
                    switch (this.jj_nt.kind) {
                        case 26: {
                            this.jj_consume_token(26);
                            complexClassSpecifier.setExcludesClassName();
                            break block6;
                        }
                        case 24: {
                            this.jj_consume_token(24);
                            complexClassSpecifier.setIncludesMembers();
                            break block6;
                        }
                    }
                    this.jj_la1[154] = this.jj_gen;
                    this.jj_consume_token(-1);
                    throw new ZKMScriptParseException();
                }
                default: {
                    this.jj_la1[155] = this.jj_gen;
                }
            }
            this.jjtree.closeNodeScope(complexClassSpecifier);
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (throwable instanceof ZKMScriptParseException) {
                    throw (ZKMScriptParseException) throwable;
                }
                throw (Error) throwable;
            } catch (Throwable throwable2) {
                if (flag) {
                    this.jjtree.closeNodeScope(complexClassSpecifier);
                }
                throw throwable2;
            }
        }
    }

    public boolean jj_3R_269() {
        return this.jj_scan_token(37);
    }

    public final ZKMScriptSimpleNode ObfuscateStatement() throws ZKMScriptParseException {
        ASTObfuscateStatement obfuscateStatement = new ASTObfuscateStatement();
        boolean flag = true;
        this.jjtree.openNodeScope(obfuscateStatement);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(OBFUSCATE);
            this.currentStatementKind = 81;
            ZKMScriptToken zkmScriptToken1 = this.jj_nt;

            while (true) {
                switch (zkmScriptToken1.kind) {
                    case PREVERIFY:
                    case RANDOMIZE:
                    case LINE_NUMBERS:
                    case OBFUSCATE_FLOW:
                    case CHANGE_LOG_FILE:
                    case LOCAL_VARIABLES:
                    case HIDE_FIELD_NAMES:
                    case NEW_NAMES_PREFIX:
                    case CHANGE_LOG_FILE_IN:
                    case UNIQUE_CLASS_NAMES:
                    case METHOD_PARAMETERS:
                    case KEEP_GENERICS_INFO:
                    case CHANGE_LOG_FILE_OUT:
                    case LEGAL_IDENTIFIERS:
                    case ALL_CLASSES_OPENED:
                    case NEW_CLASS_NAME_FILE:
                    case NEW_FIELD_NAME_FILE:
                    case MAKE_CLASSES_PUBLIC:
                    case UNIQUE_METHOD_NAMES:
                    case NEW_METHOD_NAME_FILE:
                    case KEEP_BALANCED_LOCKS:
                    case NEW_NAME_CHARACTERS:
                    case NEW_PACKAGE_NAME_FILE:
                    case KEEP_INNER_CLASS_INFO:
                    case AUTO_REFLECTION_HASH:
                    case OBFUSCATE_PARAMETERS:
                    case MIXED_CASE_CLASS_NAMES:
                    case OBFUSCATE_REFERENCES:
                    case LOOSE_CHANGE_LOG_FILE_IN:
                    case EXCEPTION_OBFUSCATION:
                    case ASSUME_RUNTIME_VERSION:
                    case ENCRYPT_LONG_CONSTANTS:
                    case HIDE_STATIC_METHOD_NAMES:
                    case ENCRYPT_STRING_LITERALS:
                    case AUTO_REFLECTION_PACKAGE:
                    case METHOD_PARAMETER_CHANGES:
                    case AUTO_REFLECTION_HANDLING:
                    case ENCRYPT_INTEGER_CONSTANTS:
                    case AGGRESSIVE_METHOD_RENAMING:
                    case OBFUSCATE_REFERENCES_PACKAGE:
                    case ALLOW_METHOD_PARAMETER_CHANGES:
                    case COLLAPSE_PACKAGES_WITH_DEFAULT:
                    case OBFUSCATE_REFERENCE_STRUCTURES:
                    case METHOD_PARAMETER_CHANGES_PACKAGE:
                    case DERIVE_GROUPINGS_FROM_INPUT_CHANGE_LOG:
                        this.ObfuscateParameter();
                        zkmScriptToken1 = this.jj_nt;
                        break;
                    case UNEXCLUDE:
                    case CLASSPATH:
                    case OBFUSCATE:
                    case PROTECTED:
                    case INTERFACE:
                    case TRANSIENT:
                    case GROUPINGS:
                    case ANNOTATION:
                    case CONTAINING:
                    case SAVE_ALL_OLD:
                    case 90:
                    case IMPLEMENTS:
                    case CONTAINED_IN:
                    case KEEP_VISIBLE:
                    case TRIM_EXCLUDE:
                    case IF_IN_ARCHIVE:
                    case PACKAGE_INFO:
                    case FIXED_CLASSES:
                    case SYNCHRONIZED:
                    case TRIM_UNEXCLUDE:
                    case FLOW_OBFUSCATE:
                    case RESET_GROUPINGS:
                    case IN_SPECIAL_CLASS:
                    case EXTRA_AGGRESSIVE:
                    case RESET_EXCLUSIONS:
                    case LAST_MODIFIED_TIME:
                    case SIGNATURE_CLASSES:
                    case RESET_FIXED_CLASSES:
                    case REMOVE_METHOD_CALLS:
                    case DELETE_XMLCOMMENTS:
                    case OPEN_NESTED_ARCHIVES:
                    case ARCHIVE_COMPRESSION:
                    case IF_NAME_NOT_OBFUSCATED:
                    case RESET_TRIM_EXCLUSIONS:
                    case KEEP_IF_NOT_OBFUSCATED:
                    case EXPECTED_FINAL_SHA256:
                    case IN_REFERENCING_CLASSES:
                    case OBFUSCATE_FLOW_EXCLUDE:
                    case ACCESSED_BY_REFLECTION:
                    case LONG_ENCRYPTION_EXCLUDE:
                    case EXPECTED_INITIAL_SHA256:
                    case OBFUSCATE_FLOW_UNEXCLUDE:
                    case 157:
                    case RESET_REMOVE_METHOD_CALLS:
                    case LONG_ENCRYPTION_UNEXCLUDE:
                    case IGNORE_MISSING_REFERENCES:
                    case STRING_ENCRYPTION_EXCLUDE:
                    case DELETE_UNKNOWN_ATTRIBUTES:
                    case INTEGER_ENCRYPTION_EXCLUDE:
                    case REMOVE_METHOD_CALLS_INCLUDE:
                    case REMOVE_METHOD_CALLS_EXCLUDE:
                    case CLASS_INITIALIZATION_ORDER:
                    case EXISTING_SERIALIZED_CLASSES:
                    case STRING_ENCRYPTION_UNEXCLUDE:
                    case RESET_ACCESSED_BY_REFLECTION:
                    case DELETE_EXCEPTION_ATTRIBUTES:
                    case OBFUSCATE_EXCEPTIONS_EXCLUDE:
                    case INTEGER_ENCRYPTION_UNEXCLUDE:
                    case KEEP_VISIBLE_IF_NOT_OBFUSCATED:
                    case DELETE_ANNOTATION_ATTRIBUTES:
                    case DELETE_SOURCE_FILE_ATTRIBUTES:
                    case DELETE_DEPRECATED_ATTRIBUTES:
                    case OBFUSCATE_REFERENCES_INCLUDE:
                    case OBFUSCATE_REFERENCES_EXCLUDE:
                    case ACCESSED_BY_REFLECTION_EXCLUDE:
                    case KEEP_VISIBLE_METHOD_PARAMETERS:
                    case OBFUSCATE_EXCEPTIONS_UNEXCLUDE:
                    case RESET_IGNORE_MISSING_REFERENCES:
                    case RESET_OBFUSCATE_FLOW_EXCLUSIONS:
                    case RESET_LONG_ENCRYPTION_EXCLUSIONS:
                    case RESET_CLASS_INITIALIZATION_ORDER:
                    case METHOD_PARAMETER_CHANGES_INCLUDE:
                    case METHOD_PARAMETER_CHANGES_EXCLUDE:
                    case RESET_EXISTING_SERIALIZED_CLASSES:
                    case DELETE_DEBUG_EXTENSION_ATTRIBUTES:
                    case RESET_STRING_ENCRYPTION_EXCLUSIONS:
                    case RESET_INTEGER_ENCRYPTION_EXCLUSIONS:
                    case METHOD_PARAMETER_OBFUSCATION_INCLUDE:
                    case METHOD_PARAMETER_OBFUSCATION_EXCLUDE:
                    default:
                        this.jj_la1[72] = this.jj_gen;
                        this.jj_consume_token(SEMICOLON);
                        this.jjtree.closeNodeScope(obfuscateStatement);
                        flag = false;
                        obfuscateStatement.setLineNumber(zkmScriptToken.endLine);
                        return obfuscateStatement;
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
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(obfuscateStatement);
            }
        }
    }

    public boolean jj_3R_270() {
        ZKMScriptToken zkmScriptToken = this.jj_scanpos;
        if (this.jj_scan_token(BANG)) {
            this.jj_scanpos = zkmScriptToken;
        }

        return this.jj_3R_256();
    }

    public boolean jj_3R_271() {
        return this.jj_scan_token(90);
    }

    public boolean jj_3R_272() {
        return this.jj_scan_token(FINAL);
    }

    public final void IntegerLiteral() throws ZKMScriptParseException {
        ASTIntegerLiteral integerLiteral = new ASTIntegerLiteral();
        boolean flag = true;
        this.jjtree.openNodeScope(integerLiteral);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(INTEGER_LITERAL);
            this.jjtree.closeNodeScope(integerLiteral);
            flag = false;
            integerLiteral.setValue(zkmScriptToken.image);
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(integerLiteral);
            }
        }
    }

    public final ZKMScriptSimpleNode RemoveMethodCallsStatement() throws ZKMScriptParseException {
        ASTRemoveMethodCallsStatement removeMethodCallsStatement = new ASTRemoveMethodCallsStatement();
        boolean flag = true;
        this.jjtree.openNodeScope(removeMethodCallsStatement);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(REMOVE_METHOD_CALLS);
            this.currentStatementKind = 127;
            this.jj_consume_token(SEMICOLON);
            this.jjtree.closeNodeScope(removeMethodCallsStatement);
            flag = false;
            removeMethodCallsStatement.setLineNumber(zkmScriptToken.endLine);
            return removeMethodCallsStatement;
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(removeMethodCallsStatement);
            }
        }
    }

    public final void UniqueMethodNamesParameter() throws ZKMScriptParseException {
        ASTUniqueMethodNamesParameter uniqueMethodNamesParameter = new ASTUniqueMethodNamesParameter();
        boolean flag = true;
        this.jjtree.openNodeScope(uniqueMethodNamesParameter);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(UNIQUE_METHOD_NAMES);
            this.jj_consume_token(ASSIGN);
            this.Boolean();
            this.jjtree.closeNodeScope(uniqueMethodNamesParameter);
            flag = false;
            uniqueMethodNamesParameter.setParameterName(zkmScriptToken.image);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(uniqueMethodNamesParameter);
            }
        }
    }

    public final void BracketedModuleSpecifier() throws ZKMScriptParseException {
        ASTBracketedModuleSpecifier bracketedModuleSpecifier = new ASTBracketedModuleSpecifier();
        boolean flag = true;
        this.jjtree.openNodeScope(bracketedModuleSpecifier);
        try {
            int n;
            ZKMScriptParser zkmScriptParser;
            block13:
            {
                block12:
                {
                    switch (this.jj_nt.kind) {
                        case 25: {
                            this.jj_consume_token(25);
                            bracketedModuleSpecifier.setNegated();
                            break;
                        }
                        default: {
                            this.jj_la1[140] = this.jj_gen;
                            break block12;
                        }
                    }
                    zkmScriptParser = this;
                    n = 28;
                    break block13;
                }
                zkmScriptParser = this;
                n = 28;
            }
            zkmScriptParser.jj_consume_token(n);
            this.AndModuleSpecifier();
            ZKMScriptToken zkmScriptToken = this.jj_nt;
            block10:
            while (true) {
                switch (zkmScriptToken.kind) {
                    case 34: {
                        break;
                    }
                    default: {
                        this.jj_la1[141] = this.jj_gen;
                        break block10;
                    }
                }
                this.jj_consume_token(34);
                this.AndModuleSpecifier();
                zkmScriptToken = this.jj_nt;
            }
            this.jj_consume_token(29);
            this.jjtree.closeNodeScope(bracketedModuleSpecifier);
            return;
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (!(throwable instanceof ZKMScriptParseException)) throw (Error) throwable;
                throw (ZKMScriptParseException) throwable;
            } catch (Throwable throwable2) {
                if (!flag) throw throwable2;
                this.jjtree.closeNodeScope(bracketedModuleSpecifier);
                throw throwable2;
            }
        }
    }

    public boolean jj_3R_273() {
        return this.jj_scan_token(90);
    }

    public boolean jj_3R_274() {
        return this.jj_scan_token(SYNTHETIC) ? true : this.jj_scan_token(DOT);
    }

    public boolean jj_3R_275() {
        return this.jj_scan_token(ASCII);
    }

    public boolean jj_3_20() {
        return this.jj_3R_198() ? true : this.jj_scan_token(LPAREN);
    }

    public final void ExceptionObfuscationParameter() throws ZKMScriptParseException {
        ASTExceptionObfuscationParameter exceptionObfuscationParameter = new ASTExceptionObfuscationParameter();
        boolean flag = true;
        this.jjtree.openNodeScope(exceptionObfuscationParameter);

        try {
            ZKMScriptToken zkmScriptToken = this.jj_consume_token(EXCEPTION_OBFUSCATION);
            this.jj_consume_token(ASSIGN);
            this.ExceptionObfuscationType();
            this.jjtree.closeNodeScope(exceptionObfuscationParameter);
            flag = false;
            exceptionObfuscationParameter.setParameterName(zkmScriptToken.image);
        } catch (Throwable throwable) {
            if (flag) {
                this.jjtree.clearNodeScope();
                flag = false;
            } else {
                this.jjtree.popNode();
            }

            if (throwable instanceof RuntimeException) {
                throw (RuntimeException) throwable;
            } else if (throwable instanceof ZKMScriptParseException) {
                throw (ZKMScriptParseException) throwable;
            } else {
                throw (Error) throwable;
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(exceptionObfuscationParameter);
            }
        }
    }

    public boolean jj_2_28() {
        this.jj_la = Integer.MAX_VALUE;
        this.jj_lastpos = this.jj_scanpos = this.token;

        try {
            return !this.jj_3R_115();
        } catch (ZKMScriptParserLookaheadSuccess zkmScriptParserLookaheadSuccess) {} finally {
            this.jj_save(8, Integer.MAX_VALUE);
        }

        return true;
    }

    public final void CharacterType() throws ZKMScriptParseException {
        ASTCharacterType characterType = new ASTCharacterType();
        boolean flag = true;
        this.jjtree.openNodeScope(characterType);

        try {
            switch (this.jj_nt.kind) {
                case ASCII:
                    ZKMScriptToken zkmScriptToken1 = this.jj_consume_token(ASCII);
                    this.jjtree.closeNodeScope(characterType);
                    flag = false;
                    characterType.setValue(zkmScriptToken1.image);
                    break;
                case NON_ASCII:
                    ZKMScriptToken zkmScriptToken = this.jj_consume_token(NON_ASCII);
                    this.jjtree.closeNodeScope(characterType);
                    flag = false;
                    characterType.setValue(zkmScriptToken.image);
                    break;
                default:
                    this.jj_la1[104] = this.jj_gen;
                    this.jj_consume_token(-1);
                    throw new ZKMScriptParseException();
            }
        } finally {
            if (flag) {
                this.jjtree.closeNodeScope(characterType);
            }
        }
    }

    public boolean jj_3R_276() {
        return this.jj_scan_token(SCRAMBLE);
    }

    public boolean jj_3_21() {
        return this.jj_scan_token(AND_AND) ? true : this.jj_3R_128();
    }

    public boolean jj_3R_277() {
        return this.jj_scan_token(ANNOTATION);
    }

    public boolean jj_3R_278() {
        return this.jj_3R_257();
    }

    public final void MethodSignature() throws ZKMScriptParseException {
        ZKMScriptASTMethodSignature zkmScriptASTMethodSignature = new ZKMScriptASTMethodSignature();
        boolean flag = true;
        this.jjtree.openNodeScope(zkmScriptASTMethodSignature);
        try {
            this.ComplexMethodSpecifier();
            this.jj_consume_token(28);
            switch (this.jj_nt.kind) {
                case 23:
                case 25:
                case 27:
                case 28:
                case 32:
                case 37:
                case 39:
                case 40:
                case 42:
                case 43:
                case 45:
                case 46:
                case 47:
                case 48:
                case 51:
                case 52:
                case 56:
                case 60:
                case 61:
                case 63:
                case 64:
                case 69:
                case 71:
                case 74:
                case 77:
                case 80:
                case 81:
                case 85:
                case 86:
                case 87:
                case 90:
                case 213: {
                    this.MethodArguments();
                    break;
                }
                default: {
                    this.jj_la1[168] = this.jj_gen;
                }
            }
            this.jj_consume_token(29);
            switch (this.jj_nt.kind) {
                case 62: {
                    this.ThrowsClause();
                    break;
                }
                default: {
                    this.jj_la1[169] = this.jj_gen;
                }
            }
            switch (this.jj_nt.kind) {
                case 125: {
                    this.PlusSignatureClasses();
                    break;
                }
                default: {
                    this.jj_la1[170] = this.jj_gen;
                }
            }
            this.jjtree.closeNodeScope(zkmScriptASTMethodSignature);
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (throwable instanceof ZKMScriptParseException) {
                    throw (ZKMScriptParseException) throwable;
                }
                throw (Error) throwable;
            } catch (Throwable throwable2) {
                if (flag) {
                    this.jjtree.closeNodeScope(zkmScriptASTMethodSignature);
                }
                throw throwable2;
            }
        }
    }

    public final void ImplementsClause() throws ZKMScriptParseException {
        ZKMScriptASTImplementsClause zkmScriptASTImplementsClause = new ZKMScriptASTImplementsClause();
        boolean flag = true;
        this.jjtree.openNodeScope(zkmScriptASTImplementsClause);
        try {
            this.jj_consume_token(91);
            switch (this.jj_nt.kind) {
                case 25:
                case 27:
                case 28: {
                    this.ComplexAnnotationSpecifier();
                    break;
                }
                default: {
                    this.jj_la1[117] = this.jj_gen;
                }
            }
            this.QualifiedClassName();
            ZKMScriptToken zkmScriptToken = this.jj_nt;
            block13:
            while (true) {
                switch (zkmScriptToken.kind) {
                    case 20: {
                        break;
                    }
                    default: {
                        this.jj_la1[118] = this.jj_gen;
                        break block13;
                    }
                }
                this.jj_consume_token(20);
                switch (this.jj_nt.kind) {
                    case 25:
                    case 27:
                    case 28: {
                        this.ComplexAnnotationSpecifier();
                        break;
                    }
                    default: {
                        this.jj_la1[119] = this.jj_gen;
                    }
                }
                this.QualifiedClassName();
                zkmScriptToken = this.jj_nt;
            }
            this.jjtree.closeNodeScope(zkmScriptASTImplementsClause);
            return;
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (!(throwable instanceof ZKMScriptParseException)) throw (Error) throwable;
                throw (ZKMScriptParseException) throwable;
            } catch (Throwable throwable2) {
                if (!flag) throw throwable2;
                this.jjtree.closeNodeScope(zkmScriptASTImplementsClause);
                throw throwable2;
            }
        }
    }

    public final void FieldSignature() throws ZKMScriptParseException {
        ASTFieldSignature fieldSignature = new ASTFieldSignature();
        boolean flag = true;
        this.jjtree.openNodeScope(fieldSignature);
        try {
            if (this.jj_2_23()) {
                this.ComplexFieldSpecifier();
            } else {
                switch (this.jj_nt.kind) {
                    case 37:
                    case 39:
                    case 40:
                    case 42:
                    case 43:
                    case 45:
                    case 46:
                    case 47:
                    case 48:
                    case 51:
                    case 52:
                    case 56:
                    case 60:
                    case 61:
                    case 63:
                    case 64:
                    case 69:
                    case 71:
                    case 74:
                    case 77:
                    case 80:
                    case 81:
                    case 85:
                    case 86:
                    case 87:
                    case 90:
                    case 213: {
                        this.QualifiedType();
                        this.ComplexFieldSpecifier();
                        break;
                    }
                    default: {
                        this.jj_la1[160] = this.jj_gen;
                        this.jj_consume_token(-1);
                        throw new ZKMScriptParseException();
                    }
                }
            }
            this.jjtree.closeNodeScope(fieldSignature);
        } catch (Throwable throwable) {
            try {
                this.jjtree.clearNodeScope();
                flag = false;
                if (throwable instanceof RuntimeException) {
                    throw (RuntimeException) throwable;
                }
                if (throwable instanceof ZKMScriptParseException) {
                    throw (ZKMScriptParseException) throwable;
                }
                throw (Error) throwable;
            } catch (Throwable throwable2) {
                if (flag) {
                    this.jjtree.closeNodeScope(fieldSignature);
                }
                throw throwable2;
            }
        }
    }

    public boolean jj_3R_279() {
        return this.jj_scan_token(TRIM);
    }

    public boolean jj_3R_280() {
        ZKMScriptToken zkmScriptToken = this.jj_scanpos;
        if (this.jj_3R_177()) {
            this.jj_scanpos = zkmScriptToken;
        }

        if (this.jj_scan_token(LPAREN)) {
            return true;
        }

        if (this.jj_3R_93()) {
            return true;
        }

        do {
            zkmScriptToken = this.jj_scanpos;
        } while (!this.jj_3_1());

        this.jj_scanpos = zkmScriptToken;
        return this.jj_scan_token(RPAREN);
    }
}
