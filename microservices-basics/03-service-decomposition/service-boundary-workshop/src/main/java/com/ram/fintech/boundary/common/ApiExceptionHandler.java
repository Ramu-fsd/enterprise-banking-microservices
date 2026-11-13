package com.ram.fintech.boundary.common;

import com.ram.fintech.boundary.account.AccountNotFoundException;
import com.ram.fintech.boundary.payment.PaymentNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler({AccountNotFoundException.class, PaymentNotFoundException.class})
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiError handleNotFound(RuntimeException exception) {
        return new ApiError(exception.getMessage());
    }

    public record ApiError(String message) {}
}
