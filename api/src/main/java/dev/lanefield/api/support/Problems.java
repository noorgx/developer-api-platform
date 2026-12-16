package dev.lanefield.api.support;

import java.net.URI;
import java.util.List;
import java.util.Map;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/** Every error as RFC 9457 problem+json, with a stable type URI per kind. */
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class Problems {

    public static class ApiException extends RuntimeException {
        public final HttpStatus status;
        public final String type;

        public ApiException(HttpStatus status, String type, String detail) {
            super(detail);
            this.status = status;
            this.type = type;
        }
    }

    public static ApiException notFound(String what) {
        return new ApiException(HttpStatus.NOT_FOUND, "not-found", what + " not found");
    }

    public static ApiException conflict(String type, String detail) {
        return new ApiException(HttpStatus.CONFLICT, type, detail);
    }

    public static ProblemDetail problem(HttpStatus status, String type, String detail) {
        ProblemDetail p = ProblemDetail.forStatusAndDetail(status, detail);
        p.setType(URI.create("https://developers.lanefield.example/errors/" + type));
        return p;
    }

    @ExceptionHandler(ApiException.class)
    ResponseEntity<ProblemDetail> api(ApiException e) {
        return ResponseEntity.status(e.status).body(problem(e.status, e.type, e.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ProblemDetail> invalid(MethodArgumentNotValidException e) {
        ProblemDetail p = problem(HttpStatus.UNPROCESSABLE_CONTENT, "validation", "The request body has invalid fields.");
        List<Map<String, String>> errors = e.getBindingResult().getFieldErrors().stream()
                .map(f -> Map.of("field", f.getField(), "message", String.valueOf(f.getDefaultMessage())))
                .toList();
        p.setProperty("errors", errors);
        return ResponseEntity.unprocessableContent().body(p);
    }

    /** Method validation (@Validated controllers): request bodies and query parameters alike. */
    @ExceptionHandler(HandlerMethodValidationException.class)
    ResponseEntity<ProblemDetail> invalidParams(HandlerMethodValidationException e) {
        List<Map<String, String>> errors = new java.util.ArrayList<>();
        for (var r : e.getParameterValidationResults()) {
            if (r instanceof org.springframework.validation.method.ParameterErrors pe) {
                pe.getFieldErrors().forEach(f -> errors.add(Map.of("field", f.getField(), "message", String.valueOf(f.getDefaultMessage()))));
            } else {
                String name = r.getMethodParameter().getParameterName();
                r.getResolvableErrors().forEach(err -> errors.add(Map.of("field", String.valueOf(name), "message", String.valueOf(err.getDefaultMessage()))));
            }
        }
        ProblemDetail p = problem(HttpStatus.UNPROCESSABLE_CONTENT, "validation", "The request has invalid fields.");
        p.setProperty("errors", errors);
        return ResponseEntity.unprocessableContent().body(p);
    }

    /** A query parameter of the wrong type ("limit=abc", or a number too large for an int). */
    @ExceptionHandler(org.springframework.web.method.annotation.MethodArgumentTypeMismatchException.class)
    ResponseEntity<ProblemDetail> typeMismatch(org.springframework.web.method.annotation.MethodArgumentTypeMismatchException e) {
        ProblemDetail p = problem(HttpStatus.UNPROCESSABLE_CONTENT, "validation", "Parameter " + e.getName() + " has the wrong type.");
        p.setProperty("errors", List.of(Map.of("field", e.getName(), "message", "wrong type")));
        return ResponseEntity.unprocessableContent().body(p);
    }

    /** Class-level @Validated on controllers raises this for query parameters. */
    @ExceptionHandler(jakarta.validation.ConstraintViolationException.class)
    ResponseEntity<ProblemDetail> constraint(jakarta.validation.ConstraintViolationException e) {
        List<Map<String, String>> errors = e.getConstraintViolations().stream()
                .map(v -> {
                    String path = v.getPropertyPath().toString();
                    return Map.of("field", path.substring(path.lastIndexOf('.') + 1), "message", v.getMessage());
                })
                .toList();
        ProblemDetail p = problem(HttpStatus.UNPROCESSABLE_CONTENT, "validation", "The request has invalid fields.");
        p.setProperty("errors", errors);
        return ResponseEntity.unprocessableContent().body(p);
    }

    /** A query string Tomcat cannot parse, such as "?=false" (a value with no name). */
    @ExceptionHandler(org.apache.tomcat.util.http.InvalidParameterException.class)
    ResponseEntity<ProblemDetail> badQuery(Exception e) {
        return ResponseEntity.badRequest().body(problem(HttpStatus.BAD_REQUEST, "bad-request", "The query string is malformed."));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<ProblemDetail> unreadable(HttpMessageNotReadableException e) {
        return ResponseEntity.badRequest().body(problem(HttpStatus.BAD_REQUEST, "malformed-json", "The body is not valid JSON for this operation."));
    }

    @ExceptionHandler(MissingRequestHeaderException.class)
    ResponseEntity<ProblemDetail> header(MissingRequestHeaderException e) {
        return ResponseEntity.badRequest().body(problem(HttpStatus.BAD_REQUEST, "missing-header", "Header " + e.getHeaderName() + " is required."));
    }

    @ExceptionHandler(NoResourceFoundException.class)
    ResponseEntity<ProblemDetail> noRoute(NoResourceFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(problem(HttpStatus.NOT_FOUND, "not-found", "No such route."));
    }
}
