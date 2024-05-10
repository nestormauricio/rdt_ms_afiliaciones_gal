package com.gal.afiliaciones.application.service.impl;

import com.gal.afiliaciones.application.service.IUserRegisterService;
import com.gal.afiliaciones.domain.model.User;
import com.gal.afiliaciones.domain.model.UserConsultRegistry;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserConsultRegistryRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
import com.gal.afiliaciones.infrastructure.dto.RegistryConsultationDto;
import com.gal.afiliaciones.infrastructure.dto.UserPreRegisterDto;
import com.gal.afiliaciones.infrastructure.enums.DocumentTypeEnumExclNI;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Period;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserPreRegisterServiceImpl implements IUserRegisterService {
    private final IUserPreRegisterRepository iUserPreRegisterRepository;
    private final IUserConsultRegistryRepository iUserConsultRegistryRepository;
    @Override
    public User userPreRegister(UserPreRegisterDto userPreRegisterDto) {
        if (iUserPreRegisterRepository.existsByDocumentTypeAndDocumentNumber(userPreRegisterDto.getDocumentType(), userPreRegisterDto.getDocumentNumber())) {
            throw new IllegalStateException(Constant.USER_AND_TYPE_ALREADY_EXISTS);
        }
        User userRegister = new User();
        int age = calculateAge(userPreRegisterDto.getDateBirth());
        BeanUtils.copyProperties(userPreRegisterDto, userRegister);
        userRegister.setAge(age);
        userRegister = iUserPreRegisterRepository.save(userRegister);

        return userRegister;
    }

    @Override
    public UserPreRegisterDto consultUser(DocumentTypeEnumExclNI documentType, String documentNumber) {
        Optional<User> userOptional = iUserPreRegisterRepository.findByDocumentTypeAndDocumentNumber(documentType, documentNumber);

        /*
         * ARL database is queried
         */
            if (userOptional.isPresent()) {
            UserPreRegisterDto userPreRegisterDto = new UserPreRegisterDto();
            BeanUtils.copyProperties(userOptional.get(), userPreRegisterDto);
            return userPreRegisterDto;
        }

        /*
         * If it is not found and the document is CC, consult the National Registry
         */
        if (DocumentTypeEnumExclNI.CC.equals(documentType)) {
            RegistryConsultationDto registryConsultationDto = consultRegistry(documentNumber);
            UserPreRegisterDto userPreRegisterDto = new UserPreRegisterDto();
            BeanUtils.copyProperties(registryConsultationDto, userPreRegisterDto);
            return userPreRegisterDto;
        }

        throw new IllegalStateException(Constant.USER_NOT_FOUND_IN_NATIONAL_REGISTRY);
    }


    private RegistryConsultationDto consultRegistry(String documentNumber) {

        /*
         * Here, in this part, the logic for consumption must go at the service of the registry
         */

        /*
         * It simulates data that comes from finding that the type of ID is CC
         */
        Optional<UserConsultRegistry> registryConsultationDto = iUserConsultRegistryRepository.findByDocumentNumber(documentNumber);
        if (registryConsultationDto.isPresent()) {
            RegistryConsultationDto consultationDto = new RegistryConsultationDto();
            BeanUtils.copyProperties(registryConsultationDto.get(), consultationDto);
            return consultationDto;
        }
        throw new IllegalStateException(Constant.USER_NOT_FOUND_IN_NATIONAL_REGISTRY);
    }
    /*
     * Method of Calculating Age
     */
    public static int calculateAge(LocalDate localDate) {
        LocalDate currentDate = LocalDate.now();
        Period age = Period.between(localDate, currentDate);
        return age.getYears();
    }
}
