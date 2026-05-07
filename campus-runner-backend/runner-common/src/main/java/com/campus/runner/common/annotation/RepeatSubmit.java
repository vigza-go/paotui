package com.campus.runner.common.annotation;

import java.lang.annotation.*;
import java.util.concurrent.TimeUnit;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RepeatSubmit {
    int interval() default 5;
    TimeUnit timeUnit() default TimeUnit.SECONDS;
    String message() default "请勿重复提交";
}
