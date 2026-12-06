package com.zelix.klassmaster.classfile.insn;

public class MonitorEnterInstruction extends MonitorInstruction {
    static {
        try {
            staticInit();
        } catch (Exception exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    public MonitorEnterInstruction() {
        super(194);
    }

    private static void staticInit() {}

    @Override
    public void updateHeldMonitors(StackFrameState stackFrameState) {
        stackFrameState.pushMonitorEnter(this);
    }
}
