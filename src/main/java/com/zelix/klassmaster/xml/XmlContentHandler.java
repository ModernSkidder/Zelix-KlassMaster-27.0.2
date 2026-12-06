package com.zelix.klassmaster.xml;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.util.TwoKeyMap;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public interface XmlContentHandler {
    void analyzeProcessingInstruction(Object context);

    void finishAnalysis(Object context, Object context2) throws ZKMException, IOException;

    void analyzeCharacterData(String text, String text2, Map map1, Object context) throws ZKMException, IOException;

    void rewriteCharacterData(String text, String text2, List list1) throws XmlContentException, IOException;

    void rewriteProcessingInstruction(Object context, List list1);

    boolean shouldFlushOutput();

    void analyzeStartTag(XmlElementNode xmlElementNode, Map map1, Map map2, Map map3,
            TwoKeyMap twoKeyMap) throws ZKMException, IOException;

    void analyzeEmptyElementTag(XmlElementNode xmlElementNode, Map map1, Map map2, Map map3,
            TwoKeyMap twoKeyMap) throws ZKMException, IOException;

    void rewriteStartTag(XmlElementNode xmlElementNode, List list1) throws ZKMException, IOException;

    void rewriteEmptyElementTag(Object context, List list1) throws ZKMException, IOException;

    void beforeFlushOutput() throws ZKMException, IOException;

    void handleEndTag(String text, List list1);
}
