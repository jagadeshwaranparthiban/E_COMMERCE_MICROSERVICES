package com.jagadesh.productCommandService.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Validator ensuring every whitespace-separated word's first letter is uppercase.
 */
public class TitleCaseValidator implements ConstraintValidator<TitleCase, String> {

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        // Null/blank handling is delegated to @NotBlank to avoid duplicate validation errors.
        if (value == null || value.isBlank()) {
            return true;
        }

        String[] words = value.trim().split("\\s+");
        boolean hasLetter = false;

        for (String word : words) {
            int firstLetterIndex = findFirstLetterCodePointIndex(word);
            if (firstLetterIndex >= 0) {
                hasLetter = true;
                int codePoint = word.codePointAt(firstLetterIndex);
                if (!Character.isUpperCase(codePoint)) {
                    return false;
                }
            }
        }

        return hasLetter;
    }

    private int findFirstLetterCodePointIndex(String word) {
        for (int i = 0; i < word.length(); ) {
            int codePoint = word.codePointAt(i);
            if (Character.isLetter(codePoint)) {
                return i;
            }
            i += Character.charCount(codePoint);
        }
        return -1;
    }
}
