package com.alvaro.streaming.buissness.controllers;

import com.alvaro.streaming.buissness.entities.api.dto.ErrorDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotWritableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class ErrorHanderExceptionControler {

    @ExceptionHandler(ArithmeticException.class)
    public ResponseEntity<ErrorDto>error(Exception ex){
        ErrorDto er = new ErrorDto(ex.getMessage(), "Error division por 0", HttpStatus.INTERNAL_SERVER_ERROR.value(), new Date());
        return ResponseEntity.internalServerError().body(er);
    }

    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<ErrorDto>errorNotFound(NoHandlerFoundException ex){
        ErrorDto er = new ErrorDto(ex.getMessage(), "Api Rest No encontrado", 404, new Date());
        return ResponseEntity.status(404).body(er);
    }

    @ExceptionHandler({NullPointerException.class, HttpMessageNotWritableException.class} )
    public ResponseEntity<ErrorDto>errornull(Exception ex){
        ErrorDto er = new ErrorDto(ex.getMessage(), "El valor es nulo", HttpStatus.INTERNAL_SERVER_ERROR.value(), new Date());
        return ResponseEntity.status(500).body(er);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });
        return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST);
    }

}
