package com.cems.common.exception;

import com.cems.common.result.ErrorCode;
import com.cems.common.result.Result;
import jakarta.validation.ConstraintViolationException;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice(basePackages = "com.cems")
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Result<Object>> business(BusinessException ex) {
        HttpHeaders headers = new HttpHeaders();
        if (ex.error() == ErrorCode.INVALID_TOKEN) headers.set(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
        if (ex.retryAfterSeconds() != null) {
            headers.set(HttpHeaders.RETRY_AFTER, ex.retryAfterSeconds().toString());
        }
        return new ResponseEntity<>(Result.fail(ex.error(), ex.data()), headers, ex.error().httpStatus());
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Result<Object>> validation(ConstraintViolationException ex) {
        return ResponseEntity.badRequest().body(Result.fail(ErrorCode.INVALID_PARAMETER));
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        if (status.value() == 400) {
            return super.handleExceptionInternal(ex, Result.fail(ErrorCode.INVALID_PARAMETER), headers, status, request);
        }
        if (status.is5xxServerError()) {
            log.error("MVC failure traceId={} exceptionType={}", UUID.randomUUID(), ex.getClass().getSimpleName());
            return super.handleExceptionInternal(ex, Result.fail(ErrorCode.INTERNAL_ERROR), headers,
                    ErrorCode.INTERNAL_ERROR.httpStatus(), request);
        }
        // Preserve framework protocol errors such as 405/415 rather than inventing business codes.
        return super.handleExceptionInternal(ex, body, headers, status, request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Result<Object>> unknown(Exception ex) {
        log.error("Unhandled failure traceId={} exceptionType={}", UUID.randomUUID(), ex.getClass().getSimpleName());
        return ResponseEntity.internalServerError().body(Result.fail(ErrorCode.INTERNAL_ERROR));
    }
}
