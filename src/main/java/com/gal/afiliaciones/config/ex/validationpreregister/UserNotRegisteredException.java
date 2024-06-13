package com.gal.afiliaciones.config.ex.validationpreregister;

import com.gal.afiliaciones.config.ex.AffiliationsExceptionBase;
import com.gal.afiliaciones.config.ex.Error;
import org.springframework.http.HttpStatus;

public class UserNotRegisteredException extends AffiliationsExceptionBase {
    public UserNotRegisteredException(String message){
        super(Error.builder()
                .type(Error.Type.USER_NOT_FOUND_KEYCLOAK)
                .message(message)
                .build(), HttpStatus.INTERNAL_SERVER_ERROR);
    }
}