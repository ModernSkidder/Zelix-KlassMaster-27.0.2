package com.zelix.klassmaster.proguard.config.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.proguard.ProGuardConfigTranslator;
import com.zelix.klassmaster.proguard.ProGuardFilterReceiver;
import com.zelix.klassmaster.proguard.config.parser.ProGuardConfigNode;
import com.zelix.klassmaster.proguard.config.parser.ProGuardConfigSimpleNode;
import com.zelix.klassmaster.util.SyncIndexedSet;

import java.io.File;
import java.io.IOException;
import java.util.Iterator;
import java.util.Set;

public class ASTTildeClause extends ProGuardConfigSimpleNode implements ProGuardFilterReceiver {
    public Set paths = new SyncIndexedSet();
    public Set archiveFilters = new SyncIndexedSet();
    public Set fileFilters = new SyncIndexedSet();

    public ASTTildeClause() {
        super(70);
    }

    @Override
    public void translate(Object context, Object proGuardConfigTranslator2) throws ZKMException, IOException {
        ProGuardConfigTranslator proGuardConfigTranslator = (ProGuardConfigTranslator) proGuardConfigTranslator2;

        for (int i = 0; i < this.jjtGetNumChildren(); i++) {
            ProGuardConfigNode proGuardConfigNode = this.jjtGetChild(i);
            proGuardConfigNode.translate(this, proGuardConfigTranslator);
            if (proGuardConfigNode instanceof ASTQuote122Clause) {
                String value = ((ASTQuote122Clause) proGuardConfigNode).getValue();
                this.paths.add(value.trim());
            } else if (proGuardConfigNode instanceof ASTFilterSpecification) {
                ;
            }
        }
    }

    public String buildClassPathText() {
        StringBuilder stringBuilder = new StringBuilder();
        int index = 0;

        for (Iterator iterator = this.paths.iterator(); iterator.hasNext(); index++) {
            String text = (String) iterator.next();
            StringBuilder stringBuilder3;
            char bd;
            if (index > 0) {
                stringBuilder.append(File.pathSeparatorChar);
                stringBuilder3 = stringBuilder;
                bd = '"';
            } else {
                stringBuilder3 = stringBuilder;
                bd = '"';
            }

            stringBuilder3.append(bd);
            stringBuilder.append(text);
            stringBuilder.append('"');
        }

        if (!this.fileFilters.isEmpty()) {
            stringBuilder.append('(');
            if (!this.archiveFilters.isEmpty()) {
                index = 0;

                for (Iterator iterator1 = this.archiveFilters.iterator(); iterator1.hasNext(); index++) {
                    String text2 = (String) iterator1.next();
                    StringBuilder stringBuilder1;
                    char text3;
                    if (index > 0) {
                        stringBuilder.append(',');
                        stringBuilder1 = stringBuilder;
                        text3 = '"';
                    } else {
                        stringBuilder1 = stringBuilder;
                        text3 = '"';
                    }

                    stringBuilder1.append(text3);
                    stringBuilder.append(text2);
                    stringBuilder.append('"');
                }

                stringBuilder.append(File.pathSeparatorChar);
            }

            index = 0;

            for (Iterator iterator2 = this.fileFilters.iterator(); iterator2.hasNext(); index++) {
                String text4 = (String) iterator2.next();
                StringBuilder stringBuilder2;
                char bc;
                if (index > 0) {
                    stringBuilder.append(',');
                    stringBuilder2 = stringBuilder;
                    bc = '"';
                } else {
                    stringBuilder2 = stringBuilder;
                    bc = '"';
                }

                stringBuilder2.append(bc);
                stringBuilder.append(text4);
                stringBuilder.append('"');
            }

            stringBuilder.append(')');
        }

        return stringBuilder.toString();
    }

    public Set getFileFilters() {
        return new SyncIndexedSet(this.fileFilters);
    }

    @Override
    public boolean addFileFilter(Object context) {
        return this.fileFilters.add(context);
    }

    public boolean hasArchiveFilters() {
        return !this.archiveFilters.isEmpty();
    }

    public Set getPaths() {
        return new SyncIndexedSet(this.paths);
    }

    @Override
    public boolean addArchiveFilter(Object context) {
        return this.archiveFilters.add(context);
    }

    public boolean hasFileFilters() {
        return !this.fileFilters.isEmpty();
    }

    public String buildArchiveFilterText() {
        StringBuilder stringBuilder = new StringBuilder();
        if (!this.archiveFilters.isEmpty()) {
            int index = 0;

            for (Iterator iterator = this.archiveFilters.iterator(); iterator.hasNext(); index++) {
                String text = (String) iterator.next();
                StringBuilder stringBuilder1;
                char text2;
                if (index > 0) {
                    stringBuilder.append(',');
                    stringBuilder1 = stringBuilder;
                    text2 = '"';
                } else {
                    stringBuilder1 = stringBuilder;
                    text2 = '"';
                }

                stringBuilder1.append(text2);
                stringBuilder.append(text);
                stringBuilder.append('"');
            }

            stringBuilder.append(File.pathSeparatorChar);
        }

        return stringBuilder.toString();
    }
}
