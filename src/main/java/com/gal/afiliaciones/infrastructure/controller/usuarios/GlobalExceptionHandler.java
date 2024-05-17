package com.gal.afiliaciones.infrastructure.controller.usuarios;
   
import com.gal.afiliaciones.infrastructure.dto.MessageResponse;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
    MessageResponse response = new MessageResponse();
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<MessageResponse> handleIllegalStateException(IllegalStateException e) {
        response.setStatus(HttpStatus.BAD_REQUEST);
        response.setCodeStatus(HttpStatus.BAD_REQUEST.value());
        response.setMessage(e.getMessage());
        response.setObject(null);
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<MessageResponse> handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        Map<String, String> errors = new HashMap<>();
        e.getBindingResult().getFieldErrors().forEach(fieldError ->
                errors.put(fieldError.getField(), fieldError.getDefaultMessage()));

        response.setStatus(HttpStatus.BAD_REQUEST);
        response.setCodeStatus(HttpStatus.BAD_REQUEST.value());
        response.setMessage("Validation error");
        response.setObject(errors);
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handlerNotFoundException(MethodArgumentNotValidException ex){

        Map<String, Object> error = new HashMap<>();
        error.put("date", new Date() + "");
        error.put("status", HttpStatus.NOT_FOUND.value() + "");

        ex.getBindingResult().getAllErrors().forEach((err) -> {
             error.put("error", err.getDefaultMessage());

        });

        return ResponseEntity.status(HttpStatus.NOT_FOUND.value()).body(error);
    }

}
