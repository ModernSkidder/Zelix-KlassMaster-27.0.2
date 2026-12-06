package com.zelix.klassmaster.classfile.insn;

public class MonitorExitInstruction extends MonitorInstruction {
    static {
        try {
            staticInit();
        } catch (Exception exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    public MonitorExitInstruction() {
        super(195);
    }

    private static void staticInit() {}

    @Override
    public void updateHeldMonitors(StackFrameState stackFrameState) {
        stackFrameState.popMatchingMonitorEnter(this);
    }
}
