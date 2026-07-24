package com.unigraph.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class VietnamesePhoneValidator
        implements ConstraintValidator<VietnamesePhone, String> {

    @Override
    public boolean isValid(
            String value,
            ConstraintValidatorContext context) {

        if (value == null || value.trim().isEmpty()) {
            return false;
        }

        return value.matches(
                "^(\\+84|84|0)(3|5|7|8|9)[0-9]{8}$"
        );
    }
}