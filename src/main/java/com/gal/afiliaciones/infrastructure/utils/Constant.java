package com.gal.afiliaciones.infrastructure.utils;

public class Constant {
    public static final String NULL_FIELD = "This field cannot be null";
    public static final String USER_AND_TYPE_ALREADY_EXISTS = "A user with this document type and number already exists.";
    public static final String EMAIL_ALREADY_EXISTS = "A user with this email already exists.";
    public static final String PHONE1_ALREADY_EXISTS = "A user with this phone already exists.";
    public static final String USER_NOT_FOUND_IN_NATIONAL_REGISTRY = "The user was not found and the query to the National Registry is not applicable.";
    public static final String USER_NOT_FOUND_IN_DATA_BASE = "The user was not found and the query to the data base is not applicable.";
    public static final String ERROR_REGISTER_USER = "Error when registering the user: ";
    public static final String ERROR_CONSULT_USER = "Error when consulting the user: ";
    public static final String VALIDATION_OTHER_SEX = "The Other Gender field cannot be longer than 50 characters.";
    public static final String VALIDATION_ADDRESS = "The address cannot be longer than 200 characters.";
    public static final String VALIDATION_PHONE = "The phone number must be a maximum of 15 digits.";
    public static final String CC = "CC";
    public static final String VALIDATION_EMAIL = "The email cannot be longer than 100 characters.";
    public static final String EXCEEDS_LENGTH  = "The number exceeds the maximum allowable length.";
    public static final String PASSWORD_SIZE = "La contraseña debe contener al menos 8 caracteres";
    public static final String PASSWORD_NOT_CONTAIN_LETTERS_CAPITAL = "La contraseña debe contener al menos una letra mayuscula";
    public static final String PASSWORD_NOT_CONTAIN_LETTERS_LOWERCASE = "La contraseña debe contener al menos una letra miniscula";
    public static final String PASSWORD_NOT_CONTAIN_NUMBERS = "La contraseña debe contener al menos un numero";
    public static final String PASSWORD_NOT_CONTAIN_CHARACTERISTICS_SPECIAL = "La contraseña debe contener al menos un caracter especial";
    public static final String PASSWORD_CHANGE_SUCCESSFUL = "Cambio de contraseña exitoso. Por favor, dirigete al inicio de sesion para acceder al portal con tu nueva contraseña";
    public static final String PASSWORD_NOT_CONTAIN_DATA_PERSONAL = "La contraseña no debe tener el nombre, apellido o numero de documento";
    public static final String PASSWORD_NOT_CONTAIN_SEQUENCES = "Error, la contraseña no puede tener secuencias de numeros o letras de mas de tres caracteres";
    public static final String USER_NOT_FOUND = "Usuario no existente. Lo sentimos no estos dentro del sistema te invitamos a que te registres";
    public static final String ERROR_REGISTER_USER_KEYCLOAK = "No se pudo registrar el usuario en keycloak";
    public static final String ERROR_UPDATE_USER_KEYCLOAK = "No se pudo actualizar el usuario en keycloak";
    public static final String VALIDATION_DOCUMENT_NUMBER = "The document number cannot be longer than 16 characters.";
    public static final String USER_NOT_AFFILIATE = "El número de documento ingresado no se encuentra registrado en nuestra ARL, Puedes obtener el Certificado de No afiliado dando clic en el botón Descargar certificado";
    public static final String NUMBER_MAX_ATTEMPTS_FOR_DAY = "Haz excedido el máximo de intentos, inténtalo nuevamente dentro de las próximas 12 horas";
    public static final String CERTIFICATE_CODE_VALIDATION_MESSAGE = "No ha sido posible validar  tu identidad, por favor solicita la de actualización de tus datos a tu empleador, si eres independiente debes actualizar tus datos en el portal o puedes comunicarte con nuestros canales de atención";
    public static final String MESSAGE = "message";

    public static final String VALIDATION_CODE_INCORRET = "Código de validación incorrecto";
    public static final String VALIDATION_CODE_HAS_EXPIRED = "Código de validación ha expirado";
    public static final String VALIDATION_SUCCESULF = "Verificación exitosa";
    public static final String PLANTILLA_OTP = "plantilla-otp.html";
    public static final String USER = "Usuario";
    public static final String VALIDITY = "vigencia";
    public static final String ERROR_SEND_EMAIL = "Error al enviar el email, vuelva a intentarlo, si el error persiste, pongase en contacto con el administrador";




}
