package com.HireHub.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.lang.reflect.Method;
import java.time.LocalDate;

public class DateRangeValidator implements ConstraintValidator<ValidDateRange, Object> {
    private String startGetter;
    private String endGetter;
    private String currentGetter;

    @Override
    public void initialize(ValidDateRange annotation) {
        startGetter = getter(annotation.startField());
        endGetter = getter(annotation.endField());
        currentGetter = getter(annotation.currentField());
    }

    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {
        if (value == null) return true;
        try {
            LocalDate start = (LocalDate) value.getClass().getMethod(startGetter).invoke(value);
            LocalDate end = (LocalDate) value.getClass().getMethod(endGetter).invoke(value);
            boolean current = (boolean) value.getClass().getMethod(currentGetter).invoke(value);
            return current
                    ? end == null
                    : start != null && end != null && !end.isBefore(start);
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException("Could not validate date range", ex);
        }
    }

    private String getter(String field) {
        return (field.startsWith("currently") ? "is" : "get")
                + Character.toUpperCase(field.charAt(0)) + field.substring(1);
    }
}
