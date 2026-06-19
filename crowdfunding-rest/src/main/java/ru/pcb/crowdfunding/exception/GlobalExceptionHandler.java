package ru.pcb.crowdfunding.exception;

import ru.pcb.crowdfunding.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.time.Instant;
import java.util.List;

@ControllerAdvice
public class GlobalExceptionHandler {
    private static final String BASE_URI = "https://api.pcb-crowdfunding.ru/problems/";

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException ex, HttpServletRequest req) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse(
                404,
                BASE_URI + "resource-not-found",
                "Ресурс не найден",
                ex.getMessage(),
                req.getRequestURI(),
                Instant.now(),
                null
        ));
    }

    @ExceptionHandler(CampaignAlreadyExistsException.class)
    public ResponseEntity<ErrorResponse> handleConflict(CampaignAlreadyExistsException ex, HttpServletRequest req) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErrorResponse(
                409,
                BASE_URI + "campaign-exists",
                "Конфликт",
                ex.getMessage(),
                req.getRequestURI(),
                Instant.now(),
                null
        ));
    }

    @ExceptionHandler(BusinessRuleViolationException.class)
    public ResponseEntity<ErrorResponse> handleBusinessRuleViolation(BusinessRuleViolationException ex, HttpServletRequest req) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErrorResponse(
                400,
                BASE_URI + "business-rule-violation",
                "Нарушение бизнес-правила",
                ex.getMessage(),
                req.getRequestURI(),
                Instant.now(),
                null
        ));
    }

    @ExceptionHandler(InvalidPageRequestException.class)
    public ResponseEntity<ErrorResponse> handleInvalidPageRequest(InvalidPageRequestException ex, HttpServletRequest req) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErrorResponse(
                400,
                BASE_URI + "invalid-page-request",
                "Некорректные параметры пагинации",
                ex.getMessage(),
                req.getRequestURI(),
                Instant.now(),
                null
        ));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest req) {
        List<ErrorResponse.FieldError> fieldErrors = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> new ErrorResponse.FieldError(fe.getField(), fe.getRejectedValue(), fe.getDefaultMessage()))
                .toList();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErrorResponse(
                400,
                BASE_URI + "validation-error",
                "Ошибка валидации",
                "Некорректные данные",
                req.getRequestURI(),
                Instant.now(),
                fieldErrors
        ));
    }
}