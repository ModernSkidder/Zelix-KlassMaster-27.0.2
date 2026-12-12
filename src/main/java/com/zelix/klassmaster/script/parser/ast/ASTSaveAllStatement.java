package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.classfile.hierarchy.ClassRepository;
import com.zelix.klassmaster.engine.FlowHardener;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.log.MessageReporter;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.util.DialogCallback;

import java.io.File;
import java.io.IOException;

public class ASTSaveAllStatement extends SaveStatementNode {
    private static final String STATEMENT_NAME = "saveAll";

    @Override
    public String getStatementName() {
        return STATEMENT_NAME;
    }

    @Override
    public void saveClasses(ClassRepository classRepository1, File file1, MessageReporter messageReporter1,
            ScriptEnvironment scriptEnvironment1, DialogCallback dialogCallback1) throws ZKMException, IOException {
        classRepository1.saveAll(
                this.getArchiveCompression(),
                this.isDeleteEmptyDirectories(),
                this.isDeleteXmlComments(),
                this.getLastModifiedTime(),
                file1,
                messageReporter1,
                scriptEnvironment1,
                dialogCallback1
        );
        // 控制流加固：把每个方法的控制流改写成随机状态值的状态机，
        // 并带上 guard 校验链。只对 jar 产物生效，失败时静默跳过。
        FlowHardener.harden(file1);
    }
}
