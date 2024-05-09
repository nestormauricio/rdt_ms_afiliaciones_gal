package com.gal.afiliaciones.infrastructure.controller.usuarios;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handlerNotFoundException(MethodArgumentNotValidException ex){
        System.out.println(ex);
        Map<String, Object> error = new HashMap<>();
        //error.put("date", new Date() + "");
        //error.put("Message", ex.getMessage());
        //error.put("Status", HttpStatus.NOT_FOUND.value() + "");


        ex.getBindingResult().getAllErrors().forEach((err) -> {
             error.put("errors", err.getDefaultMessage());

        });



        return ResponseEntity.status(HttpStatus.NOT_FOUND.value()).body(error);
    }
}
