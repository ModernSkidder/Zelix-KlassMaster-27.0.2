package com.zelix.klassmaster.xml;

import com.zelix.klassmaster.config.HiddenOptionFlags;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.util.EmptyEnumeration;
import com.zelix.klassmaster.util.ObservableHolder;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.IOException;
import java.util.*;

public class XmlElementNode {
    private static final String NO_NAME_MESSAGE = "Element or attribute has no name : '";
    public ObservableHolder tagNameHolder;
    public ObservableHolder currentAttributeNameHolder;
    public Map attributeNameHolders;
    public String originalTagName;
    public Map attributeValues;
    public List tokens = new ArrayList(10);

    public void addAttributeValue(String text) throws ZKMException, IOException {
        String text2 = text;
        if (this.currentAttributeNameHolder == null) {
            throw new XmlContentException(NO_NAME_MESSAGE + text2 + "'");
        }

        if (HiddenOptionFlags.TRIM_XML_TEXT) {
            text2 = text2.trim();
        }

        ObservableHolder observableHolder = new ObservableHolder(text2);
        String text3 = (String) this.currentAttributeNameHolder.getValue();
        Map map1;
        if (this.attributeNameHolders == null) {
            this.attributeNameHolders = ZKMUtils.createHashMap(13);
            this.attributeValues = ZKMUtils.createHashMap(13);
            map1 = this.attributeNameHolders;
        } else {
            map1 = this.attributeNameHolders;
        }

        map1.put(text3, this.currentAttributeNameHolder);
        this.attributeValues.put(text3, observableHolder);
        this.tokens.add(observableHolder);
    }

    public void addRawText(String text) {
        if (text.length() > 0) {
            this.tokens.add(text);
        }
    }

    public boolean renameAttribute(String text, String value) throws ZKMException, IOException {
        if (this.attributeValues != null) {
            ObservableHolder observableHolder = (ObservableHolder) this.attributeValues.remove(text);
            if (observableHolder != null) {
                this.attributeValues.put(value, observableHolder);
                ((ObservableHolder) this.attributeNameHolders.get(text)).setValue(value);
                return true;
            }
            return false;
        }
        return false;
    }

    public ObservableHolder getAttributeValue(Object context) {
        return this.attributeValues != null ? (ObservableHolder) this.attributeValues.get(context) : null;
    }

    public Enumeration getAttributeNames() {
        return this.attributeValues != null ? Collections.enumeration(new ArrayList(this.attributeValues.keySet())) : new EmptyEnumeration();
    }

    public void addName(String text) throws ZKMException, IOException {
        ObservableHolder observableHolder = new ObservableHolder(text);
        List list1;
        if (this.tagNameHolder == null) {
            this.originalTagName = text;
            this.tagNameHolder = observableHolder;
            list1 = this.tokens;
        } else {
            this.currentAttributeNameHolder = observableHolder;
            list1 = this.tokens;
        }

        list1.add(observableHolder);
    }

    public String getOriginalTagName() {
        return this.originalTagName;
    }

    @Override
    public String toString() {
        StringBuilder stringBuilder = new StringBuilder();
        boolean predicateFlag_boolean = XmlResourceParserBase.getPredicateFlag_boolean();
        int count = this.tokens.size();
        boolean flag = predicateFlag_boolean;
        int index = 0;

        while (index < count) {
            label23:
            {
                Object observableHolder;
                label22:
                {
                    observableHolder = this.tokens.get(index);
                    if (flag) {
                        if (!(observableHolder instanceof ObservableHolder)) {
                            break label22;
                        }

                        stringBuilder.append((String) ((ObservableHolder) observableHolder).getValue());
                    }

                    if (flag) {
                        break label23;
                    }
                }

                stringBuilder.append(observableHolder);
            }

            index++;
            if (!flag) {
                break;
            }
        }

        return stringBuilder.toString();
    }

    public String getTagName() {
        boolean predicateFlagClear = XmlResourceParserBase.isPredicateFlagClear();
        Object value = this;
        if (!predicateFlagClear) {
            if (this.tagNameHolder == null) {
                return null;
            }

            value = this.tagNameHolder.getValue();
        }

        return (String) value;
    }

    public void setTagName(Object value) throws ZKMException, IOException {
        this.tagNameHolder.setValue(value);
    }
}
