package com.zelix.annotation;

import java.lang.annotation.*;

@Documented
@Retention(RetentionPolicy.CLASS)
@Target(ElementType.METHOD)
public @interface ZKMMethodLevel {
    FlowObfuscationPolicy obfuscateFlow() default FlowObfuscationPolicy.LIGHT;

    ExceptionObfuscationPolicy exceptionObfuscation() default ExceptionObfuscationPolicy.LIGHT;
}
