package com.dstack.deliverycalc.adapter.web;

import com.dstack.deliverycalc.application.InvalidQuoteRequestException;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Maps validation failures — syntactic (Bean Validation) and semantic
 * (unknown city/option) — to the RFC 7807 shape from API_CONTRACT.md: a 422
 * with an {@code errors} array of field/message pairs. Extending
 * {@link ResponseEntityExceptionHandler} keeps Spring's own Problem Details
 * handling for every other framework exception.
 */
@RestControllerAdvice
class ProblemDetailsAdvice extends ResponseEntityExceptionHandler {

    @ExceptionHandler(InvalidQuoteRequestException.class)
    ProblemDetail invalidQuoteRequest(InvalidQuoteRequestException e) {
        return validationProblem(e.field() + " " + e.getMessage(),
                List.of(Map.of("field", e.field(), "message", e.getMessage())));
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException e,
                                                                  HttpHeaders headers,
                                                                  HttpStatusCode status,
                                                                  WebRequest request) {
        List<Map<String, String>> errors = e.getBindingResult().getFieldErrors().stream()
                .map(f -> Map.of("field", f.getField(), "message", messageOf(f)))
                .toList();
        ProblemDetail problem = validationProblem("request validation failed", errors);
        return ResponseEntity.unprocessableEntity().body(problem);
    }

    private static ProblemDetail validationProblem(String detail, List<Map<String, String>> errors) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_ENTITY, detail);
        problem.setTitle("Validation failed");
        problem.setProperty("errors", errors);
        return problem;
    }

    private static String messageOf(FieldError error) {
        return error.getDefaultMessage() != null ? error.getDefaultMessage() : "invalid value";
    }
}
