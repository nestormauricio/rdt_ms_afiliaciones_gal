package com.gal.afiliaciones.infrastructure.validation;
import java.util.regex.Pattern;
import com.gal.afiliaciones.infrastructure.utils.Constantes;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.apache.commons.lang3.ObjectUtils;


public class ValidacionesContraseniaValidacion implements ConstraintValidator<ValidacionesContrasenia, String> {


    @Override
    public boolean isValid(String password, ConstraintValidatorContext context) {

        context.disableDefaultConstraintViolation();

        if (password == null) {
            context.buildConstraintViolationWithTemplate(Constantes.CAMPO_NULO).addConstraintViolation();
            return false;
        }

        if (password.length() < 8) {
            context.buildConstraintViolationWithTemplate(Constantes.TAMANIO_CONTRASENA).addConstraintViolation();
            return false;
        }

        if (!password.matches(".*[a-z].*")) {
            context.buildConstraintViolationWithTemplate(Constantes.CONTENER_LETRAS_MINUSCULAS).addConstraintViolation();
            return false;
        }

        if (!password.matches(".*[A-Z].*")) {
            context.buildConstraintViolationWithTemplate(Constantes.CONTENER_LETRAS_MAYUSCULAS).addConstraintViolation();
            return false;
        }

        if (!password.matches(".*\\d.*")) {
            context.buildConstraintViolationWithTemplate(Constantes.CONTENER_NUMEROS).addConstraintViolation();
            return false;
        }

        if(!Pattern.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?].*",password)){
            context.buildConstraintViolationWithTemplate(Constantes.CONTENER_CARACTERES_ESPECIALES).addConstraintViolation();
            return false;
        }

        return true;
    }

}
