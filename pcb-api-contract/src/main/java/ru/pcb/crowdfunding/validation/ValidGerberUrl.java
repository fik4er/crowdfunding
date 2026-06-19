package ru.pcb.crowdfunding.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = GerberUrlValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidGerberUrl {
    String message() default "Ссылка на проект должна вести на .zip или .rar архив";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}