package com.zelix.klassmaster.archive;

import com.zelix.klassmaster.config.HiddenOptionFlags;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.log.MessageReporter;
import com.zelix.klassmaster.util.BooleanFlag;
import com.zelix.klassmaster.util.EnumerableMap;
import com.zelix.klassmaster.xml.ResourcePathTranslator;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Enumeration;

public class ManifestEntrySection extends AbstractManifestProcessor {
    public ManifestEntrySection(BufferedReader bufferedReader) throws ZKMException, IOException {
        super(bufferedReader);
    }

    public String getSectionName() {
        return this.getUnwrappedHeaderValue("Name");
    }

    @Override
    public void writeSection(PrintWriter printWriter, EnumerableMap enumerableMap, EnumerableMap enumerableMap1,
            Object resourcePathTranslator, String text, boolean flag,
            MessageReporter messageReporter1) throws IOException {
        ResourcePathTranslator resourcePathTranslator1 = (ResourcePathTranslator) resourcePathTranslator;
        String markerString = ResourcePathTranslator.getMarkerString();
        Enumeration enumeration = super.headers.keys();
        String text2 = markerString;

        while (enumeration.hasMoreElements()) {
            String text3 = (String) enumeration.nextElement();
            if (text3.equals("Name")) {
                String sectionName = this.getSectionName();
                if (sectionName != null && sectionName.length() <= 0) {
                    printWriter.println(this.wrapManifestLine("Name: "));
                } else {
                    printWriter.println(
                            this.wrapManifestLine("Name: " + AbstractManifestProcessor.translateResourcePath(sectionName, enumerableMap1, resourcePathTranslator1))
                    );
                }
            } else if (text3.equals("Java-Bean")) {
                String rawHeaderValue = this.getRawHeaderValue("Java-Bean");
                printWriter.println("Java-Bean: " + rawHeaderValue);
            } else if (text3.equals("Sealed")) {
                String rawHeaderValue2 = this.getRawHeaderValue("Sealed");
                printWriter.println("Sealed: " + rawHeaderValue2);
            } else if (!text3.equals("Magic") && text3.indexOf("Digest") == -1) {
                BooleanFlag booleanFlag = new BooleanFlag();
                String message = this.translateClassListAttribute(text3, enumerableMap, enumerableMap1, booleanFlag, text, flag, messageReporter1);
                if (!booleanFlag.getValue() || HiddenOptionFlags.KEEP_UNCHANGED_MANIFEST_ENTRIES) {
                    printWriter.println(message);
                }
            }

            if (text2 == null) {
                break;
            }
        }

        printWriter.println();
    }

    public void collectEntryPointClasses() {}

    @Override
    public String normalizeHeaderName(String text) {
        if (text.equalsIgnoreCase("Name")) {
            return "Name";
        } else if (text.equalsIgnoreCase("Java-Bean")) {
            return "Java-Bean";
        } else {
            return text.equalsIgnoreCase("Sealed") ? "Sealed" : text;
        }
    }
}
