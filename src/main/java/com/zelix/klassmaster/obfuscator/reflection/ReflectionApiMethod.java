package com.zelix.klassmaster.obfuscator.reflection;

import com.zelix.klassmaster.classfile.constpool.ResolvedMethodRef;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

public class ReflectionApiMethod {
    static {
        try {
            staticInit();
        } catch (Exception exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    public final InvocationKind invocationKind;
    public final ReflectionTargetKind targetKind;
    public final boolean receiverIsTargetClass;
    public final boolean reportable;
    public final ReflectionLookupTemplate lookupTemplate;
    public final ReflectionTargetScope targetScope;
    public final String methodSignature;
    private final int parameterCount;
    public List paramDetails = new ArrayList();

    public ReflectionApiMethod(int parameterCount, InvocationKind invocationKind1,
            ReflectionTargetKind reflectionTargetKind, boolean receiverIsTargetClass, boolean reportable, String text,
            ReflectionLookupTemplate reflectionLookupTemplate, ReflectionTargetScope reflectionTargetScope) {
        this.parameterCount = parameterCount;
        this.invocationKind = invocationKind1;
        this.targetKind = reflectionTargetKind;
        this.receiverIsTargetClass = receiverIsTargetClass;
        this.reportable = reportable;
        this.lookupTemplate = reflectionLookupTemplate;
        this.targetScope = reflectionTargetScope;
        this.methodSignature = text;
    }

    public ReflectionApiMethod(int value, InvocationKind invocationKind1, ReflectionTargetKind reflectionTargetKind,
            String text) {
        this(value, invocationKind1, reflectionTargetKind, false, true, text);
    }

    public ReflectionApiMethod(int value, InvocationKind invocationKind1, ReflectionTargetKind reflectionTargetKind,
            boolean flag, String text, ReflectionLookupTemplate reflectionLookupTemplate,
            ReflectionTargetScope reflectionTargetScope) {
        this(value, invocationKind1, reflectionTargetKind, flag, true, text, reflectionLookupTemplate, reflectionTargetScope);
    }

    public ReflectionApiMethod(int value, InvocationKind invocationKind1, ReflectionTargetKind reflectionTargetKind,
            boolean flag, boolean flag2, String text) {
        this(value, invocationKind1, reflectionTargetKind, flag, flag2, text, null, ReflectionTargetScope.NONE);
    }

    public static int getFieldTypeParamIndex(ReflectionApiMethod reflectionApiMethod) {
        for (int i = 0; i < reflectionApiMethod.getParamDetailCount(); i++) {
            if (reflectionApiMethod.getParamDetail(i).isFieldTypeParam()) {
                return i;
            }
        }

        return -1;
    }

    public static int getMemberNameParamIndex(ReflectionApiMethod reflectionApiMethod) {
        for (int i = 0; i < reflectionApiMethod.getParamDetailCount(); i++) {
            ReflectionParamDetail reflectionParamDetail = reflectionApiMethod.getParamDetail(i);
            if (reflectionParamDetail.isFieldNameParam() || reflectionParamDetail.isMethodNameParam()) {
                return i;
            }
        }

        return -1;
    }

    public static int getTargetClassArgIndex(ReflectionApiMethod reflectionApiMethod) {
        if (reflectionApiMethod.isReceiverTargetClass()) {
            return reflectionApiMethod.getParamDetailCount();
        }

        for (int i = 0; i < reflectionApiMethod.getParamDetailCount(); i++) {
            if (reflectionApiMethod.getParamDetail(i).isTargetClassParam()) {
                return i;
            }
        }

        return -1;
    }

    public static String getPrimitiveFieldTypeDescriptor(ReflectionApiMethod reflectionApiMethod) {
        if (reflectionApiMethod == ResolvedMethodRef.INTEGER_FIELD_UPDATER_NEW) {
            return "I";
        }
        return reflectionApiMethod == ResolvedMethodRef.LONG_FIELD_UPDATER_NEW ? "J" : null;
    }

    public static boolean isPrimitiveFieldUpdater(ReflectionApiMethod reflectionApiMethod) {
        return reflectionApiMethod == ResolvedMethodRef.INTEGER_FIELD_UPDATER_NEW || reflectionApiMethod == ResolvedMethodRef.LONG_FIELD_UPDATER_NEW;
    }

    private static void staticInit() {}

    public boolean isFieldLookup() {
        return this.targetKind == ReflectionTargetKind.FIELD_TYPE;
    }

    public List getParamDetails() {
        return Collections.unmodifiableList(this.paramDetails);
    }

    public boolean isConstructorLookup() {
        switch (ReflectionScopeSwitchMap.TARGET_KIND_SWITCH[this.targetKind.ordinal()]) {
            case 1:
            case 2:
            case 3:
                return true;
            case 4:
                if (this.getMethodName().equals("findConstructor")) {
                    return true;
                }

                return false;
            default:
                return false;
        }
    }

    public boolean isMethodHandleLookup() {
        return this.targetKind == ReflectionTargetKind.METHOD_HANDLE_TYPE;
    }

    public boolean isHandlingEnabled(boolean flag, boolean flag2, boolean flag3) {
        switch (ReflectionScopeSwitchMap.TARGET_SCOPE_SWITCH[this.targetScope.ordinal()]) {
            case 1:
            case 2:
                return flag;
            case 3:
            case 4:
            case 5:
            case 6:
            case 7:
                return flag2;
            case 8:
            case 9:
            case 10:
            case 11:
                return flag3;
            case 12:
                return false;
            default:
                return false;
        }
    }

    public int getArgumentOffset() {
        return this.invocationKind.getArgumentOffset();
    }

    public boolean hasMethodNameParam() {
        Iterator iterator = this.paramDetails.iterator();

        while (iterator.hasNext()) {
            if (((ReflectionParamDetail) iterator.next()).isMethodNameParam()) {
                return true;
            }
        }

        return false;
    }

    public boolean isMethodTypeLookup() {
        return this.targetKind == ReflectionTargetKind.METHOD_TYPE_TYPE;
    }

    public String getMethodName() {
        return this.methodSignature.substring(0, this.methodSignature.indexOf(40));
    }

    public boolean isReceiverTargetClass() {
        return this.receiverIsTargetClass;
    }

    public void addParamDetail(int value, ReflectionParamType reflectionParamType, boolean flag) {
        Boolean boolean3 = false;
        Boolean boolean2 = false;
        Boolean boolean1 = flag;
        this.addParamDetail(value, reflectionParamType, boolean1, boolean2, boolean3);
    }

    public void addParamDetail(int count, ReflectionParamType reflectionParamType, Boolean boolean1, Boolean boolean2,
            Boolean boolean3) {
        List list1;
        if (this.paramDetails.size() > 0) {
            ReflectionParamDetail reflectionParamDetail = (ReflectionParamDetail) this.paramDetails.get(this.paramDetails.size() - 1);
            if (reflectionParamDetail.getPosition() >= count) {
                throw new IllegalArgumentException(
                        "Parameter details must be added in ascending position order. " + reflectionParamDetail.getPosition() + " > " + count
                );
            }

            list1 = this.paramDetails;
        } else {
            list1 = this.paramDetails;
        }

        list1.add(new ReflectionParamDetail(count, reflectionParamType, boolean1, boolean2, boolean3, null));
    }

    public boolean hasLookupTemplate() {
        return this.lookupTemplate != null;
    }

    public ReflectionLookupTemplate getLookupTemplate() {
        return this.lookupTemplate;
    }

    public String getMethodSignature() {
        return this.methodSignature;
    }

    public boolean isSpecificConstructorLookup() {
        return this.targetKind == ReflectionTargetKind.SPECIFIC_CONSTRUCTOR_CALL_TYPE;
    }

    public void addParamDetail(int value, ReflectionParamType reflectionParamType) {
        Boolean boolean3 = false;
        Boolean boolean2 = true;
        Boolean boolean1 = false;
        this.addParamDetail(value, reflectionParamType, boolean1, boolean2, boolean3);
    }

    public boolean isFunctionalInterfaceLookup() {
        return this.targetKind == ReflectionTargetKind.FUNCTIONAL_INTERFACE_METHOD_TYPE;
    }

    public ReflectionTargetScope getTargetScope() {
        return this.targetScope;
    }

    public int getParamDetailCount() {
        return this.paramDetails.size();
    }

    public boolean isDefaultConstructorCall() {
        return this.targetKind == ReflectionTargetKind.DEFAULT_CONSTRUCTOR_CALL_TYPE;
    }

    public boolean isReportable() {
        return this.reportable;
    }

    public boolean isMethodLookup() {
        return this.targetKind == ReflectionTargetKind.METHOD_TYPE;
    }

    public boolean isObjectNameLookup() {
        return this.targetKind == ReflectionTargetKind.OBJECT_NAME_TYPE;
    }

    public ReflectionParamDetail getParamDetail(int value) {
        return (ReflectionParamDetail) this.paramDetails.get(value);
    }

    public boolean isAllConstructorsLookup() {
        return this.targetKind == ReflectionTargetKind.ALL_CONSTRUCTORS_CALL_TYPE;
    }

    public boolean hasFieldNameParam() {
        Iterator iterator = this.paramDetails.iterator();

        while (iterator.hasNext()) {
            if (((ReflectionParamDetail) iterator.next()).isFieldNameParam()) {
                return true;
            }
        }

        return false;
    }
}
