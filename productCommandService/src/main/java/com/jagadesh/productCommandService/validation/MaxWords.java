package com.jagadesh.productCommandService.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Validates that a string contains at most the configured number of whitespace-delimited words.
 */
@Documented
@Constraint(validatedBy = MaxWordsValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
public @interface MaxWords {

    int value() default 15;

    String message() default "Description must not exceed {value} words";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
