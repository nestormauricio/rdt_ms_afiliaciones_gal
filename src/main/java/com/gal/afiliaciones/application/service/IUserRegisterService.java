package com.gal.afiliaciones.application.service;

import com.gal.afiliaciones.domain.model.User;
import com.gal.afiliaciones.infrastructure.dto.UpdatePasswordDTO;
import com.gal.afiliaciones.infrastructure.dto.UserDtoApiRegistry;
import com.gal.afiliaciones.infrastructure.dto.UserPreRegisterDto;
import com.gal.afiliaciones.infrastructure.enums.DocumentTypeEnumExclNI;

import java.util.Map;

public interface IUserRegisterService {
    User userPreRegister(UserPreRegisterDto userPreRegisterDto);
    UserPreRegisterDto consultUser(String documentType, String documentNumber);
    Map<String, Object> registerPassword(UpdatePasswordDTO registrarContrasenia);
    UserDtoApiRegistry getByIdentification(String identification);
}

