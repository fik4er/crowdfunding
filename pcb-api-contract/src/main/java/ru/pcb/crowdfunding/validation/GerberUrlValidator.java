package ru.pcb.crowdfunding.validation;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class GerberUrlValidator implements ConstraintValidator<ValidGerberUrl, String> {
    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) return true;
        String lower = value.toLowerCase();
        return lower.endsWith(".zip") || lower.endsWith(".rar");
    }
}