package com.zelix.klassmaster.proguard;

import com.zelix.klassmaster.util.StringKeyTransform;

public class LineCommentStripper implements StringKeyTransform {
    private static final String COMMENT_PREFIX = "//";

    @Override
    public String transformLine(String text) {
        int index = text.indexOf(COMMENT_PREFIX);
        return index > -1 ? text.substring(0, index) : text;
    }
}
