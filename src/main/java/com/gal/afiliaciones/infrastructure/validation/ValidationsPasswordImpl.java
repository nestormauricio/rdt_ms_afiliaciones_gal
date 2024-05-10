package com.gal.afiliaciones.infrastructure.validation;
import java.util.regex.Pattern;
import com.gal.afiliaciones.infrastructure.utils.Constantes;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;


public class ValidationsPasswordImpl implements ConstraintValidator<ValidationPassword, String> {


    @Override
    public boolean isValid(String password, ConstraintValidatorContext context) {

        context.disableDefaultConstraintViolation();

        if (password == null) {
            context.buildConstraintViolationWithTemplate(Constantes.CAMPO_NULO).addConstraintViolation();
            return false;
        }

        if (password.length() < 8) {
            context.buildConstraintViolationWithTemplate(Constantes.SIZE_PASSWORD).addConstraintViolation();
            return false;
        }

        if (!password.matches(".*[a-z].*")) {
            context.buildConstraintViolationWithTemplate(Constantes.CONTAIN_LETTERS_LOWERCASE).addConstraintViolation();
            return false;
        }

        if (!password.matches(".*[A-Z].*")) {
            context.buildConstraintViolationWithTemplate(Constantes.CONTAIN_LETTERS_CAPITAL).addConstraintViolation();
            return false;
        }

        if (!password.matches(".*\\d.*")) {
            context.buildConstraintViolationWithTemplate(Constantes.CONTAIN_NUMBERS).addConstraintViolation();
            return false;
        }

        if(!Pattern.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?].*",password)){
            context.buildConstraintViolationWithTemplate(Constantes.CONTAIN_CHARACTERISTICS_SPECIAL).addConstraintViolation();
            return false;
        }

        return true;
    }

}
