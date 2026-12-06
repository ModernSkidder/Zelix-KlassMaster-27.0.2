package com.zelix.klassmaster.xml;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.util.ObjectStack;
import com.zelix.klassmaster.util.ZKMStringUtils;

import java.io.IOException;
import java.util.List;

public abstract class XmlResourceParserBase implements XmlContentHandler {
    private static boolean predicateFlag;

    static {
        setPredicateFlag_v();
    }

    public final String resourceName;
    public final String entryName;
    public ObjectStack elementStack = new ObjectStack();

    public XmlResourceParserBase(String text) {
        this.resourceName = text;
        int index = text.lastIndexOf("!");
        if (index > 0) {
            this.entryName = text.substring(index + 1);
        } else {
            this.entryName = text;
        }
    }

    public static String extractDoctype(String text) {
        int index = text.indexOf("<!DOCTYPE");
        if (index > -1) {
            int index2 = text.indexOf(">", index);
            if (index2 > index) {
                return text.substring(index, index2);
            }
        }

        return "";
    }

    public static boolean isPredicateFlagClear() {
        return !getPredicateFlag_boolean();
    }

    public static String extractSchemaLocation(String text) {
        int index = text.indexOf(":schemaLocation=\"");
        if (index > -1) {
            int index2 = text.indexOf("\"", index + ":schemaLocation=\"".length());
            if (index2 > index) {
                return text.substring(index + ":schemaLocation=\"".length(), index2);
            }
        }

        return "";
    }

    public static boolean getPredicateFlag_boolean() {
        return predicateFlag;
    }

    public static void setPredicateFlag_v() {
        predicateFlag = true;
    }

    @Override
    public void beforeFlushOutput() throws ZKMException, IOException {}

    public boolean isWithinElement(String text) {
        return this.elementStack.isEmpty() ? false : this.findOpenElementDepth(text) != -1;
    }

    @Override
    public boolean shouldFlushOutput() {
        return true;
    }

    @Override
    public void rewriteProcessingInstruction(Object context, List list1) {
        list1.add(context);
    }

    public final XmlElementNode getOpenElement(int index) {
        int count = this.elementStack.size();
        return !this.elementStack.isEmpty() && index < count ? (XmlElementNode) this.elementStack.peekAt(index) : null;
    }

    @Override
    public void rewriteCharacterData(String text, String text2, List list1) throws XmlContentException, IOException {
        if (text2 == null) {
            throw new XmlContentException("Character data outside of tag : '" + ZKMStringUtils.escapeJavaString(text) + "' (1)");
        }

        list1.add(text);
    }

    @Override
    public void rewriteStartTag(XmlElementNode xmlElementNode, List list1) throws ZKMException, IOException {
        this.elementStack.push(xmlElementNode);
        list1.add(xmlElementNode);
    }

    public String getCurrentElementName() {
        return this.elementStack.isEmpty() ? null : ((XmlElementNode) this.elementStack.peek()).getTagName();
    }

    public void onElementClosed(Object context) {}

    public int findOpenElementDepth(Object context) {
        int index = 0;
        int index2 = 0;

        for (ObjectStack objectStack = this.elementStack; index2 < objectStack.size(); objectStack = this.elementStack) {
            if (((XmlElementNode) this.elementStack.peekAt(index)).getOriginalTagName().equals(context)) {
                return index;
            }

            index2 = ++index;
        }

        return -1;
    }

    @Override
    public final void handleEndTag(String text, List list1) {
        int value = this.findOpenElementDepth(text);
        if (value != -1) {
            XmlElementNode xmlElementNode = null;
            int count = value + 1;

            for (int i = 0; i < count; i++) {
                xmlElementNode = (XmlElementNode) this.elementStack.pop();
            }

            if (list1 != null) {
                xmlElementNode.getClass();
                list1.add(new XmlElementLabel(xmlElementNode));
            }

            this.onElementClosed(text);
        }
    }

    @Override
    public void rewriteEmptyElementTag(Object context, List list1) throws ZKMException, IOException {
        list1.add(context);
    }

    public String getOpenElementName(int index) {
        int count = this.elementStack.size();
        return !this.elementStack.isEmpty() && index < count ? ((XmlElementNode) this.elementStack.peekAt(index)).getTagName() : null;
    }

    @Override
    public void finishAnalysis(Object context, Object context2) throws ZKMException, IOException {}
}
