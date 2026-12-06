package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.classfile.ClassFileBase;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.obfuscator.exclude.PackageNamePattern;
import com.zelix.klassmaster.obfuscator.exclude.SimpleNamePattern;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.TypeTextHolder;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;

import java.io.IOException;

public class ASTStandAloneAnnotation extends ZKMScriptSimpleNode implements TypeTextHolder {
    public String annotationName;

    public ASTStandAloneAnnotation() {
        super(178);
    }

    @Override
    public void execute(Object astRenameFilterParameter, Object scriptEnvironment) throws ZKMException, IOException {
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        this.jjtGetNumChildren();
        this.jjtGetChild(0).execute(this, scriptEnvironment1);
        ASTRenameFilterParameter renameFilterParameter = (ASTRenameFilterParameter) astRenameFilterParameter;
        if (this.annotationName != null) {
            renameFilterParameter.markStandaloneAnnotation();
            String packagePath = ClassFileBase.getPackagePath(this.annotationName);
            String text = ClassFileBase.stripPackage(this.annotationName);
            if (packagePath.length() > 0) {
                PackageNamePattern packageNamePattern = new PackageNamePattern(packagePath);
                renameFilterParameter.setPackagePattern(packageNamePattern);
            }

            ASTRenameFilterParameter renameFilterParameter1;
            String text2;
            if (text.length() > 0) {
                SimpleNamePattern simpleNamePattern = new SimpleNamePattern(text);
                renameFilterParameter.setClassNamePattern(simpleNamePattern);
                renameFilterParameter1 = renameFilterParameter;
                text2 = "java/lang/annotation/Annotation";
            } else {
                renameFilterParameter1 = renameFilterParameter;
                text2 = "java/lang/annotation/Annotation";
            }

            renameFilterParameter1.addImplementsName(text2);
            renameFilterParameter.addImplementsAnnotation(null);
            renameFilterParameter.addClassModifier("annotation");
        }
    }

    @Override
    public void setTypeText(Object context) {
        this.annotationName = (String) context;
    }
}
