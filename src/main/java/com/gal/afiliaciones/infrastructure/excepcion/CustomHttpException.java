package com.gal.afiliaciones.infrastructure.excepcion;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;

@Data
@NoArgsConstructor

@EqualsAndHashCode(callSuper = true)
public class CustomHttpException extends Exception{

    private HttpStatus httpStatus;

    public CustomHttpException(String message, HttpStatus httpStatus) {
        super(message);
        this.httpStatus = httpStatus;
    }
}
