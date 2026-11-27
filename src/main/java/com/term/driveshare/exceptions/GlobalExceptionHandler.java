package com.term.driveshare.exceptions;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.util.List;

@RestControllerAdvice 
public class GlobalExceptionHandler {
    @ExceptionHandler (MethodArgumentNotValidException.class)
    public ResponseEntity<List <String>> handleValidation(
            MethodArgumentNotValidException manve) {

        List<String> errors =
            manve.getBindingResult()
              .getFieldErrors()
              .stream()
              .map(error->error.getDefaultMessage())
              .toList();

        return ResponseEntity
                .badRequest()
                .body(errors);
    }
}
