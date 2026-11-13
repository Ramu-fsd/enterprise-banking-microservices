package com.ram.fintech.payment.bulkhead;
public class BulkheadFullException extends RuntimeException {
    public BulkheadFullException(String message, Throwable cause) { super(message, cause); }
}
