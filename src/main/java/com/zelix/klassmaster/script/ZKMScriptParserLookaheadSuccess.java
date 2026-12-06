package com.zelix.klassmaster.script;

import com.zelix.klassmaster.exceptions.ParserLookaheadMarker;

public class ZKMScriptParserLookaheadSuccess extends Error {
    private ZKMScriptParserLookaheadSuccess() {}

    public ZKMScriptParserLookaheadSuccess(ParserLookaheadMarker parserLookaheadMarker) {
        this();
    }
}
