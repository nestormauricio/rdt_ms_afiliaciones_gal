package com.gal.afiliaciones.config.ex;

import org.springframework.http.HttpStatus;

public class LoginException extends AffiliationsExceptionBase {

    public LoginException(String message) {
        super(Error.builder().type(Error.Type.AUTHENTICATION_FAILED).message(message).build(), HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
