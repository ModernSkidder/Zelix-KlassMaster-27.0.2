package com.zelix.klassmaster.xml;

import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.IOException;

public interface DescriptorMatcher {
    boolean matchesDescriptor(String text) throws ZKMException, IOException;
}
