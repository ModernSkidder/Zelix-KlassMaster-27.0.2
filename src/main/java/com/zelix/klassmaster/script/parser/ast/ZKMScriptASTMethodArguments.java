package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.obfuscator.exclude.MethodArgsPattern;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.TypeTextHolder;
import com.zelix.klassmaster.script.parser.ZKMScriptNode;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.regex.Pattern;

public class ZKMScriptASTMethodArguments extends ZKMScriptSimpleNode implements TypeTextHolder {
    public ArrayList argumentTypes = new ArrayList();
    public ArrayList argumentAnnotations = new ArrayList();

    public ZKMScriptASTMethodArguments() {
        super(213);
    }

    public static String escapeRegexChars(String text) {
        StringBuilder stringBuilder = new StringBuilder();

        for (int i = 0; i < text.length(); i++) {
            char text2 = text.charAt(i);
            switch (text2) {
                case '$':
                    stringBuilder.append("\\$");
                    break;
                case '[':
                    stringBuilder.append("\\[");
                    break;
                default:
                    stringBuilder.append(text2);
            }
        }

        return stringBuilder.toString();
    }

    public Pattern buildArgsRegex() {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("\\(");
        Iterator iterator = this.argumentTypes.iterator();

        while (iterator.hasNext()) {
            String text = (String) iterator.next();
            if (text.equals("*")) {
                if (this.argumentTypes.size() == 1) {
                    stringBuilder.append(".*");
                } else {
                    stringBuilder.append("((\\[*)(([BCDFIJSZ]|L[^;]+;)))");
                }
            } else if (text.equals("?")) {
                stringBuilder.append("((\\[*)(([BCDFIJSZ]|L[^;]+;)))");
            } else {
                stringBuilder.append(escapeRegexChars(text));
            }
        }

        stringBuilder.append("\\)");
        return Pattern.compile(stringBuilder.toString());
    }

    public String buildArgsDescriptor() {
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append('(');
        StringBuffer stringBuffer1;
        if (this.argumentTypes != null) {
            int count = this.argumentTypes.size();

            for (int i = 0; i < count; i++) {
                String text = (String) this.argumentTypes.get(i);
                stringBuffer.append(text);
            }

            stringBuffer1 = stringBuffer;
        } else {
            stringBuffer1 = stringBuffer;
        }

        stringBuffer1.append(')');
        return stringBuffer.toString();
    }

    @Override
    public void execute(Object zkmScriptNode2, Object scriptEnvironment) throws ZKMException, IOException {
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        ZKMScriptNode zkmScriptNode = (ZKMScriptNode) zkmScriptNode2;
        int count = this.jjtGetNumChildren();

        for (int i = 0; i < count; i++) {
            this.jjtGetChild(i).execute(this, scriptEnvironment1);
        }

        MethodSignatureNodeBase methodSignatureNodeBase = (MethodSignatureNodeBase) zkmScriptNode;
        methodSignatureNodeBase.setParameterAnnotations(((com.zelix.klassmaster.script.parser.ast.ASTComplexAnnotationSpecifier[]) (this.argumentAnnotations.toArray(new ASTComplexAnnotationSpecifier[this.argumentAnnotations.size()]))));
        methodSignatureNodeBase.setArgsPattern(new MethodArgsPattern(this.argumentTypes.size(), this.buildArgsDescriptor(), this.buildArgsRegex()));
    }

    @Override
    public void setTypeText(Object context) {
        this.argumentTypes.add(context);
    }

    public void addArgumentAnnotation(Object context) {
        this.argumentAnnotations.add(context);
    }
}
