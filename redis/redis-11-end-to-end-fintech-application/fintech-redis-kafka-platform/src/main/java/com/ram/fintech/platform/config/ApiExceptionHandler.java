package com.ram.fintech.platform.config;
import java.util.Map;
import com.ram.fintech.platform.account.AccountNotFoundException;
import com.ram.fintech.platform.transfer.InsufficientFundsException;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
@RestControllerAdvice
public class ApiExceptionHandler {
 @ExceptionHandler(AccountNotFoundException.class) public ResponseEntity<Map<String,String>> notFound(AccountNotFoundException e){
  return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error",e.getMessage()));}
 @ExceptionHandler(InsufficientFundsException.class) public ResponseEntity<Map<String,String>> insufficient(InsufficientFundsException e){
  return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error",e.getMessage()));}
 @ExceptionHandler(IllegalArgumentException.class) public ResponseEntity<Map<String,String>> badRequest(IllegalArgumentException e){
  return ResponseEntity.badRequest().body(Map.of("error",e.getMessage()));}
}
