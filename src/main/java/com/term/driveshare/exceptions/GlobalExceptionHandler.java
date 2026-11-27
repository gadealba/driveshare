package com.term.driveshare.exceptions;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import com.github.cliftonlabs.json_simple.JsonException;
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
    // @ExceptionHandler({
    //     JsonException.class,
    //     NumberFormatException.class,
    //     ClassCastException.class
    // })
    // public ResponseEntity<List<String>> handleJsonErrors(
    //     Exception ex) {

    //     return ResponseEntity
    //         .badRequest()
    //         .body(List.of(ex.getMessage()));
    // }
    // @ExceptionHandler(JsonException.class)
    // public ResponseEntity<List <String>> jsonNumber(JsonException je){
    //         List<String> errors = List.of(
    //             "Ivalid JSON object",
    //             je.getMessage()
    //         );
    //         return ResponseEntity.badRequest().body(errors);
    // } 
}
