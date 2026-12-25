package com.jagadesh.productCommandService.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Validates that each word in a string has an uppercase first letter.
 */
@Documented
@Constraint(validatedBy = TitleCaseValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
public @interface TitleCase {

    String message() default "Product name must be in title format (first letter uppercase in each word)";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
