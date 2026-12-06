package com.zelix.klassmaster.xml;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.util.ZKMStringUtils;

import java.io.IOException;

public class WildcardStringMatcher implements DescriptorMatcher {
    public static final DescriptorMatcher MATCH_ALL = new WildcardStringMatcher("*");
    public final String pattern;

    public WildcardStringMatcher(String text) {
        this.pattern = text;
    }

    @Override
    public boolean matchesDescriptor(String text) throws ZKMException, IOException {
        return ZKMStringUtils.matchesWildcard(text, this.pattern);
    }
}
