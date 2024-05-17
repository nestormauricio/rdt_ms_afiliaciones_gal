package com.gal.afiliaciones.application.service;

import com.gal.afiliaciones.domain.model.User;
import com.gal.afiliaciones.infrastructure.dto.RegistryConsultationDto;
import com.gal.afiliaciones.infrastructure.dto.UserPreRegisterDto;
import com.gal.afiliaciones.infrastructure.enums.DocumentTypeEnumExclNI;

public interface IUserRegisterService {
    User userPreRegister(UserPreRegisterDto userPreRegisterDto);
    UserPreRegisterDto consultUser(DocumentTypeEnumExclNI documentType, String documentNumber);
    RegistryConsultationDto consultRegistry(String documentNumber);
}

