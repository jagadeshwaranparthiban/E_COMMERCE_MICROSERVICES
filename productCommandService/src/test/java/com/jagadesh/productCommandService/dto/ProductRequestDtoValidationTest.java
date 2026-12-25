package com.jagadesh.productCommandService.dto;

import com.jagadesh.event.product.ProductCategory;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProductRequestDtoValidationTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void tearDownValidator() {
        if (validatorFactory != null) {
            validatorFactory.close();
        }
    }

    @Test
    void validProductRequestDto_passesValidation() {
        ProductRequestDto dto = new ProductRequestDto(
                "Wireless Noise-Canceling Headphones 4K",
                "One two three four five six seven eight nine ten eleven twelve thirteen fourteen fifteen",
                new BigDecimal("0.01"),
                ProductCategory.ELECTRONICS
        );

        Set<ConstraintViolation<ProductRequestDto>> violations = validator.validate(dto);
        assertTrue(violations.isEmpty());
    }

    @Test
    void name_mustBeTitleCaseAndNotBlank() {
        assertInvalidField(new ProductRequestDto("onePlus 11R 5G", "Flagship smartphone with 256GB storage and AMOLED display", BigDecimal.valueOf(24999), ProductCategory.ELECTRONICS), "name");
        assertInvalidField(new ProductRequestDto("wireless Headphones", "Valid desc", BigDecimal.TEN, ProductCategory.ELECTRONICS), "name");
        assertInvalidField(new ProductRequestDto("Wireless headphones", "Valid desc", BigDecimal.TEN, ProductCategory.ELECTRONICS), "name");
        assertInvalidField(new ProductRequestDto("   ", "Valid desc", BigDecimal.TEN, ProductCategory.ELECTRONICS), "name");
        assertInvalidField(new ProductRequestDto("12345", "Valid desc", BigDecimal.TEN, ProductCategory.ELECTRONICS), "name");
    }

    @Test
    void description_mustNotExceedFifteenWords() {
        ProductRequestDto sixteenWords = new ProductRequestDto(
                "Valid Product",
                "w1 w2 w3 w4 w5 w6 w7 w8 w9 w10 w11 w12 w13 w14 w15 w16",
                BigDecimal.TEN,
                ProductCategory.BOOKS
        );
        assertInvalidField(sixteenWords, "description");

        ProductRequestDto nullDesc = new ProductRequestDto("Valid Product", null, BigDecimal.TEN, ProductCategory.BOOKS);
        assertTrue(validator.validate(nullDesc).isEmpty());
    }

    @Test
    void price_mustBeGreaterThanZero() {
        assertInvalidField(new ProductRequestDto("Valid Product", "Short", BigDecimal.ZERO, ProductCategory.BOOKS), "price");
        assertInvalidField(new ProductRequestDto("Valid Product", "Short", new BigDecimal("0.00"), ProductCategory.BOOKS), "price");
        assertInvalidField(new ProductRequestDto("Valid Product", "Short", new BigDecimal("-1.50"), ProductCategory.BOOKS), "price");
        assertInvalidField(new ProductRequestDto("Valid Product", "Short", null, ProductCategory.BOOKS), "price");
    }

    @Test
    void category_mustNotBeNull() {
        assertInvalidField(new ProductRequestDto("Valid Product", "Short", BigDecimal.TEN, null), "category");
    }

    private void assertInvalidField(ProductRequestDto dto, String expectedField) {
        Set<ConstraintViolation<ProductRequestDto>> violations = validator.validate(dto);
        assertFalse(violations.isEmpty());
        assertTrue(
                violations.stream().anyMatch(v -> expectedField.equals(v.getPropertyPath().toString())),
                "Expected violation on field '" + expectedField + "' but got: " + violations
        );
    }
}
