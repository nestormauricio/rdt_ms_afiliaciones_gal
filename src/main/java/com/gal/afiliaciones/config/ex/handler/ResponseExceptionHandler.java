package com.gal.afiliaciones.config.ex.handler;

import com.gal.afiliaciones.config.ex.BusException;
import com.gal.afiliaciones.config.ex.validationpreregister.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@Slf4j
@RestControllerAdvice
public class ResponseExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(value = {BusException.class})
    public ResponseEntity<ErrorResponse> handlerNoFoundInRegistryEx(BusException exception) {
        log.error("User not found in registry: {}", exception.getError().getMessage());
        return new ResponseEntity<>(new ErrorResponse(exception.getError().getType(), exception.getError().getMessage()),
                HttpStatus.INTERNAL_SERVER_ERROR);
    }
    @ExceptionHandler(value = {EmailAlreadyExists.class})
    public ResponseEntity<ErrorResponse> handlerEmailAlreadyExistsEx(EmailAlreadyExists exception) {
        log.error("Email already exists exception: {}", exception.getError().getMessage());
        return new ResponseEntity<>(new ErrorResponse(exception.getError().getType(), exception.getError().getMessage()),
                HttpStatus.BAD_REQUEST);
    }
    @ExceptionHandler(value = {PhoneAlreadyExists.class})
    public ResponseEntity<ErrorResponse> handlerPhoneAlreadyExistsEx(PhoneAlreadyExists exception) {
        log.error("Phone already exists exception: {}", exception.getError().getMessage());
        return new ResponseEntity<>(new ErrorResponse(exception.getError().getType(), exception.getError().getMessage()),
                HttpStatus.BAD_REQUEST);
    }
    @ExceptionHandler(value = {UserAndTypeAlreadyExists.class})
    public ResponseEntity<ErrorResponse> handlerUserAndTypeAlreadyExistsEx(UserAndTypeAlreadyExists exception) {
        log.error("User and Type already exists exception: {}", exception.getError().getMessage());
        return new ResponseEntity<>(new ErrorResponse(exception.getError().getType(), exception.getError().getMessage()),
                HttpStatus.BAD_REQUEST);
    }
    @ExceptionHandler(value = {UserNotFoundInDataBase.class})
    public ResponseEntity<ErrorResponse> handlerUserNotFoundInDataBaseEx(UserNotFoundInDataBase exception) {
        log.error("User not found in data base: {}", exception.getError().getMessage());
        return new ResponseEntity<>(new ErrorResponse(exception.getError().getType(), exception.getError().getMessage()),
                HttpStatus.NOT_FOUND);
    }
    @ExceptionHandler(value = {ErrorValidateCode.class})
    public ResponseEntity<ErrorResponse> handlerErrorSendEmailEx(ErrorValidateCode exception) {

        log.error("Error validate code: {}", exception.getError().getMessage());

        return new ResponseEntity<>(new ErrorResponse(exception.getError().getType(), exception.getError().getMessage()),
                HttpStatus.INTERNAL_SERVER_ERROR);
    }
    @ExceptionHandler(value = {ErrorUpdateUserKeycloak.class})
    public ResponseEntity<ErrorResponse> handlerErrorUpdateUserKeycloak(ErrorUpdateUserKeycloak exception) {

        log.error("Error update user keycloak: {}", exception.getError().getMessage());

        return new ResponseEntity<>(new ErrorResponse(exception.getError().getType(), exception.getError().getMessage()),
                HttpStatus.INTERNAL_SERVER_ERROR);
    }
    @ExceptionHandler(value = {ErrorContainDataPersonal.class})
    public ResponseEntity<ErrorResponse> handlerErrorContainDataPersonal(ErrorContainDataPersonal exception){

        log.error("Error password not contain data personal: {}", exception.getError().getMessage());

        return new ResponseEntity<>(new ErrorResponse(exception.getError().getType(), exception.getError().getMessage()),
                HttpStatus.BAD_REQUEST);
    }
    @ExceptionHandler(value = {ErrorCreateSequence.class})
    public ResponseEntity<ErrorResponse> handlerErrorCreateSequence(ErrorCreateSequence exception){

        log.error("Error create sequence: {}", exception.getError().getMessage());

        return new ResponseEntity<>(new ErrorResponse(exception.getError().getType(), exception.getError().getMessage()),
                HttpStatus.INTERNAL_SERVER_ERROR);
    }
    @ExceptionHandler(value = {ErrorFindCard.class})
    public ResponseEntity<ErrorResponse> handlerErrorFindCard(ErrorFindCard exception){

        log.error("Error found card: {}", exception.getError().getMessage());

        return new ResponseEntity<>(new ErrorResponse(exception.getError().getType(), exception.getError().getMessage()),
                HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(value = {AffiliateNotFound.class})
    public ResponseEntity<ErrorResponse> handlerAffiliateNotFound(AffiliateNotFound exception){

        log.error("Error found affiliate: {}", exception.getError().getMessage());

        return new ResponseEntity<>(new ErrorResponse(exception.getError().getType(), exception.getError().getMessage()),
                HttpStatus.NOT_FOUND);
    }
}
