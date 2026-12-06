package com.zelix.klassmaster.ant;

import org.apache.tools.ant.Project;
import org.apache.tools.ant.types.Path;

public class ProGuardTaskPath extends Path {
    public String fileName;

    public ProGuardTaskPath(Project project) {
        super(project);
    }

    public String getFileName() {
        return this.fileName;
    }

    public void setFile(String text) {
        this.fileName = text;
    }

    public void setDir(String text) {
        this.fileName = text;
    }
}
