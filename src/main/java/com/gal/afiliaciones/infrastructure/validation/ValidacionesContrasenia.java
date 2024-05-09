package com.gal.afiliaciones.infrastructure.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Constraint(validatedBy = ValidacionesContraseniaValidacion.class)
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidacionesContrasenia {

    String message() default "La contraseña tiene un formato invalido";

    Class<?>[] groups() default { };

    Class<? extends Payload>[] payload() default { };


}
