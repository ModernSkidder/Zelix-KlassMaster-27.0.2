package com.zelix;

import com.zelix.klassmaster.ant.ProGuardTaskPath;
import com.zelix.klassmaster.archive.ZKMFileUtils;
import com.zelix.klassmaster.engine.ZKMApiBase;
import com.zelix.klassmaster.util.ObservableHolder;
import org.apache.tools.ant.BuildException;
import org.apache.tools.ant.Project;
import org.apache.tools.ant.Task;

import java.io.File;

public class ZKM_PG_Task extends Task {
    public File configurationFile;
    public StringBuilder proGuardOptions = new StringBuilder();

    public void addText(String text) {
        if (this.proGuardOptions.length() > 0) {
            this.proGuardOptions.append(' ');
        }

        this.proGuardOptions.append(this.getProject().replaceProperties(text));
    }

    public void setRenamesourcefileattribute(String text) {
        if (this.proGuardOptions.length() > 0) {
            this.proGuardOptions.append(' ');
        }

        this.proGuardOptions.append("-renamesourcefileattribute");
        if (text != null) {
            this.proGuardOptions.append(' ');
            this.proGuardOptions.append('"');
            this.proGuardOptions.append(text);
            this.proGuardOptions.append('"');
        }
    }

    public void setFlattenpackagehierarchy(String text) {
        if (this.proGuardOptions.length() > 0) {
            this.proGuardOptions.append(' ');
        }

        this.proGuardOptions.append("-flattenpackagehierarchy");
        if (text != null) {
            this.proGuardOptions.append(' ');
            this.proGuardOptions.append('"');
            this.proGuardOptions.append(text);
            this.proGuardOptions.append('"');
        }
    }

    public void setMergeinterfacesaggressively(boolean flag) {
        if (flag) {
            if (this.proGuardOptions.length() > 0) {
                this.proGuardOptions.append(' ');
            }

            this.proGuardOptions.append("-mergeinterfacesaggressively");
        }
    }

    public void setOptimizationpasses(int text) {
        StringBuilder stringBuilder;
        if (this.proGuardOptions.length() > 0) {
            this.proGuardOptions.append(' ');
            stringBuilder = this.proGuardOptions;
        } else {
            stringBuilder = this.proGuardOptions;
        }

        stringBuilder.append("-optimizationpasses");
        this.proGuardOptions.append(' ');
        this.proGuardOptions.append(text);
    }

    public void setConfiguration(File file1) {
        this.configurationFile = file1;
    }

    public void setPackageobfuscationdictionary(File file1) {
        StringBuilder stringBuilder;
        if (this.proGuardOptions.length() > 0) {
            this.proGuardOptions.append(' ');
            stringBuilder = this.proGuardOptions;
        } else {
            stringBuilder = this.proGuardOptions;
        }

        stringBuilder.append("-packageobfuscationdictionary");
        this.proGuardOptions.append(' ');
        this.proGuardOptions.append('"');
        this.proGuardOptions.append(file1.getAbsolutePath());
        this.proGuardOptions.append('"');
    }

    public void setVerbose(boolean flag) {
        if (flag) {
            if (this.proGuardOptions.length() > 0) {
                this.proGuardOptions.append(' ');
            }

            this.proGuardOptions.append("-verbose");
        }
    }

    public void setMicroedition(boolean flag) {
        if (!flag) {
            if (this.proGuardOptions.length() > 0) {
                this.proGuardOptions.append(' ');
            }

            this.proGuardOptions.append("-microedition");
        }
    }

    public void addConfiguredOutjar(ProGuardTaskPath proGuardTaskPath) {
        StringBuilder stringBuilder;
        if (this.proGuardOptions.length() > 0) {
            this.proGuardOptions.append(' ');
            stringBuilder = this.proGuardOptions;
        } else {
            stringBuilder = this.proGuardOptions;
        }

        stringBuilder.append("-outjars");
        this.proGuardOptions.append(' ');
        this.proGuardOptions.append(proGuardTaskPath.getFileName());
    }

    public void setPrintseeds(File file1) {
        StringBuilder stringBuilder;
        if (this.proGuardOptions.length() > 0) {
            this.proGuardOptions.append(' ');
            stringBuilder = this.proGuardOptions;
        } else {
            stringBuilder = this.proGuardOptions;
        }

        stringBuilder.append("-printseeds");
        this.proGuardOptions.append(' ');
        this.proGuardOptions.append('"');
        this.proGuardOptions.append(file1.getAbsolutePath());
        this.proGuardOptions.append('"');
    }

    public void setNote(boolean flag) {
        if (!flag) {
            if (this.proGuardOptions.length() > 0) {
                this.proGuardOptions.append(' ');
            }

            this.proGuardOptions.append("-dontnote");
        }
    }

    public void setWarn(boolean flag) {
        if (!flag) {
            if (this.proGuardOptions.length() > 0) {
                this.proGuardOptions.append(' ');
            }

            this.proGuardOptions.append("-dontwarn");
        }
    }

    public void setDump(File file1) {
        StringBuilder stringBuilder;
        if (this.proGuardOptions.length() > 0) {
            this.proGuardOptions.append(' ');
            stringBuilder = this.proGuardOptions;
        } else {
            stringBuilder = this.proGuardOptions;
        }

        stringBuilder.append("-dump");
        this.proGuardOptions.append(' ');
        this.proGuardOptions.append('"');
        this.proGuardOptions.append(file1.getAbsolutePath());
        this.proGuardOptions.append('"');
    }

    public void setPreverify(boolean flag) {
        if (!flag) {
            if (this.proGuardOptions.length() > 0) {
                this.proGuardOptions.append(' ');
            }

            this.proGuardOptions.append("-dontpreverify");
        }
    }

    public void setAllowaccessmodification(boolean flag) {
        if (flag) {
            if (this.proGuardOptions.length() > 0) {
                this.proGuardOptions.append(' ');
            }

            this.proGuardOptions.append("-allowaccessmodification");
        }
    }

    public void setSkipnonpubliclibraryclassmembers(boolean flag) {
        if (!flag) {
            if (this.proGuardOptions.length() > 0) {
                this.proGuardOptions.append(' ');
            }

            this.proGuardOptions.append("-dontskipnonpubliclibraryclasses");
        }
    }

    public void setDefaultpackage(String repackageclasses) {
        this.setRepackageclasses(repackageclasses);
    }

    public void setObfuscate(boolean flag) {
        if (!flag) {
            if (this.proGuardOptions.length() > 0) {
                this.proGuardOptions.append(' ');
            }

            this.proGuardOptions.append("-dontobfuscate");
        }
    }

    public void setObfuscationdictionary(File file1) {
        StringBuilder stringBuilder;
        if (this.proGuardOptions.length() > 0) {
            this.proGuardOptions.append(' ');
            stringBuilder = this.proGuardOptions;
        } else {
            stringBuilder = this.proGuardOptions;
        }

        stringBuilder.append("-obfuscationdictionary");
        this.proGuardOptions.append(' ');
        this.proGuardOptions.append('"');
        this.proGuardOptions.append(file1.getAbsolutePath());
        this.proGuardOptions.append('"');
    }

    public void setUsemixedcaseclassnames(boolean flag) {
        if (!flag) {
            if (this.proGuardOptions.length() > 0) {
                this.proGuardOptions.append(' ');
            }

            this.proGuardOptions.append("-dontusemixedcaseclassnames");
        }
    }

    public void setPrintconfiguration(File file1) {
        StringBuilder stringBuilder;
        if (this.proGuardOptions.length() > 0) {
            this.proGuardOptions.append(' ');
            stringBuilder = this.proGuardOptions;
        } else {
            stringBuilder = this.proGuardOptions;
        }

        stringBuilder.append("-printconfiguration");
        this.proGuardOptions.append(' ');
        this.proGuardOptions.append('"');
        this.proGuardOptions.append(file1.getAbsolutePath());
        this.proGuardOptions.append('"');
    }

    public void setForceprocessing(boolean flag) {
        if (flag) {
            if (this.proGuardOptions.length() > 0) {
                this.proGuardOptions.append(' ');
            }

            this.proGuardOptions.append("-forceprocessing");
        }
    }

    public void setPrintmapping(File file1) {
        StringBuilder stringBuilder;
        if (this.proGuardOptions.length() > 0) {
            this.proGuardOptions.append(' ');
            stringBuilder = this.proGuardOptions;
        } else {
            stringBuilder = this.proGuardOptions;
        }

        stringBuilder.append("-printmapping");
        this.proGuardOptions.append(' ');
        this.proGuardOptions.append('"');
        this.proGuardOptions.append(file1.getAbsolutePath());
        this.proGuardOptions.append('"');
    }

    public void setTarget(String text) {
        StringBuilder stringBuilder;
        if (this.proGuardOptions.length() > 0) {
            this.proGuardOptions.append(' ');
            stringBuilder = this.proGuardOptions;
        } else {
            stringBuilder = this.proGuardOptions;
        }

        stringBuilder.append("-target");
        this.proGuardOptions.append(' ');
        this.proGuardOptions.append(text);
    }

    public void setOptimize(boolean flag) {
        if (!flag) {
            if (this.proGuardOptions.length() > 0) {
                this.proGuardOptions.append(' ');
            }

            this.proGuardOptions.append("-dontoptimize");
        }
    }

    public void addConfiguredInjar(ProGuardTaskPath proGuardTaskPath) {
        StringBuilder stringBuilder;
        if (this.proGuardOptions.length() > 0) {
            this.proGuardOptions.append(' ');
            stringBuilder = this.proGuardOptions;
        } else {
            stringBuilder = this.proGuardOptions;
        }

        stringBuilder.append("-injars");
        this.proGuardOptions.append(' ');
        this.proGuardOptions.append(proGuardTaskPath.getFileName());
    }

    public void setSkipnonpubliclibraryclasses(boolean flag) {
        if (this.proGuardOptions.length() > 0) {
            this.proGuardOptions.append(' ');
        }

        if (flag) {
            this.proGuardOptions.append("-skipnonpubliclibraryclasses");
        } else {
            this.proGuardOptions.append("-dontskipnonpubliclibraryclasses");
        }
    }

    public void setShrink(boolean flag) {
        if (!flag) {
            if (this.proGuardOptions.length() > 0) {
                this.proGuardOptions.append(' ');
            }

            this.proGuardOptions.append("-dontshrink");
        }
    }

    public void setApplymapping(File file1) {
        StringBuilder stringBuilder;
        if (this.proGuardOptions.length() > 0) {
            this.proGuardOptions.append(' ');
            stringBuilder = this.proGuardOptions;
        } else {
            stringBuilder = this.proGuardOptions;
        }

        stringBuilder.append("-applymapping");
        this.proGuardOptions.append(' ');
        this.proGuardOptions.append('"');
        this.proGuardOptions.append(file1.getAbsolutePath());
        this.proGuardOptions.append('"');
    }

    public void setIgnorewarnings(boolean flag) {
        if (flag) {
            if (this.proGuardOptions.length() > 0) {
                this.proGuardOptions.append(' ');
            }

            this.proGuardOptions.append("-ignorewarnings");
        }
    }

    public void execute() {
        if (this.configurationFile == null && this.proGuardOptions.length() == 0) {
            throw new BuildException("Missing or empty ProGuard configuration");
        }

        try {
            String text;
            Project project;
            if (this.proGuardOptions.length() > 0) {
                String text2;
                if (this.configurationFile == null) {
                    text2 = this.proGuardOptions.toString();
                } else {
                    StringBuilder stringBuilder = new StringBuilder();
                    stringBuilder.append(this.proGuardOptions.toString());
                    stringBuilder.append(ZKMFileUtils.LINE_SEPARATOR);
                    stringBuilder.append(ZKMFileUtils.readFileAsString(this.configurationFile));
                    text2 = stringBuilder.toString();
                }

                ObservableHolder observableHolder = new ObservableHolder();
                String absolutePath = ZKMFileUtils.writeStringToTempFile(text2, observableHolder).getAbsolutePath();
                if (!observableHolder.isValueNull()) {
                    throw new BuildException((String) observableHolder.getValue());
                }

                text = absolutePath;
                project = this.getProject();
            } else {
                String absolutePath2 = this.configurationFile.getAbsolutePath();
                text = absolutePath2;
                project = this.getProject();
            }

            ZKMApiBase.run(text, project.getProperties());
        } catch (Exception exception) {
            exception.printStackTrace();
            throw new BuildException(exception.toString());
        }
    }

    public void setUseuniqueclassmembernames(boolean flag) {
        if (flag) {
            if (this.proGuardOptions.length() > 0) {
                this.proGuardOptions.append(' ');
            }

            this.proGuardOptions.append("-useuniqueclassmembernames");
        }
    }

    public void setKeepparameternames(boolean flag) {
        if (flag) {
            if (this.proGuardOptions.length() > 0) {
                this.proGuardOptions.append(' ');
            }

            this.proGuardOptions.append("-keepparameternames");
        }
    }

    public void setPrintusage(File file1) {
        StringBuilder stringBuilder;
        if (this.proGuardOptions.length() > 0) {
            this.proGuardOptions.append(' ');
            stringBuilder = this.proGuardOptions;
        } else {
            stringBuilder = this.proGuardOptions;
        }

        stringBuilder.append("-printusage");
        this.proGuardOptions.append(' ');
        this.proGuardOptions.append('"');
        this.proGuardOptions.append(file1.getAbsolutePath());
        this.proGuardOptions.append('"');
    }

    public void setClassobfuscationdictionary(File file1) {
        StringBuilder stringBuilder;
        if (this.proGuardOptions.length() > 0) {
            this.proGuardOptions.append(' ');
            stringBuilder = this.proGuardOptions;
        } else {
            stringBuilder = this.proGuardOptions;
        }

        stringBuilder.append("-classobfuscationdictionary");
        this.proGuardOptions.append(' ');
        this.proGuardOptions.append('"');
        this.proGuardOptions.append(file1.getAbsolutePath());
        this.proGuardOptions.append('"');
    }

    public void setRepackageclasses(String text) {
        if (this.proGuardOptions.length() > 0) {
            this.proGuardOptions.append(' ');
        }

        this.proGuardOptions.append("-repackageclasses");
        if (text != null) {
            this.proGuardOptions.append(' ');
            this.proGuardOptions.append('"');
            this.proGuardOptions.append(text);
            this.proGuardOptions.append('"');
        }
    }

    public void addConfiguredLibraryjar(ProGuardTaskPath proGuardTaskPath) {
        StringBuilder stringBuilder;
        if (this.proGuardOptions.length() > 0) {
            this.proGuardOptions.append(' ');
            stringBuilder = this.proGuardOptions;
        } else {
            stringBuilder = this.proGuardOptions;
        }

        stringBuilder.append("-libraryjars");
        this.proGuardOptions.append(' ');
        this.proGuardOptions.append(proGuardTaskPath.getFileName());
    }

    public void setAndroid(boolean flag) {
        if (!flag) {
            if (this.proGuardOptions.length() > 0) {
                this.proGuardOptions.append(' ');
            }

            this.proGuardOptions.append("-android");
        }
    }

    public void setOverloadaggressively(boolean flag) {
        if (flag) {
            if (this.proGuardOptions.length() > 0) {
                this.proGuardOptions.append(' ');
            }

            this.proGuardOptions.append("-overloadaggressively");
        }
    }
}
