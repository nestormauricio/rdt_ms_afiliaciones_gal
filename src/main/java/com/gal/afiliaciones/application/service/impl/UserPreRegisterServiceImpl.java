package com.gal.afiliaciones.application.service.impl;

import com.gal.afiliaciones.application.service.IUserRegisterService;
import com.gal.afiliaciones.domain.model.User;
import com.gal.afiliaciones.domain.model.UserConsultRegistry;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserConsultRegistryRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
import com.gal.afiliaciones.infrastructure.dto.RegistryConsultationDto;
import com.gal.afiliaciones.infrastructure.dto.UpdatePasswordDTO;
import com.gal.afiliaciones.infrastructure.dto.UserPreRegisterDto;
import com.gal.afiliaciones.infrastructure.enums.DocumentTypeEnumExclNI;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import lombok.RequiredArgsConstructor;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.BeanUtils;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserPreRegisterServiceImpl implements IUserRegisterService {
    private final IUserPreRegisterRepository iUserPreRegisterRepository;
    private final IUserConsultRegistryRepository iUserConsultRegistryRepository;
    private final KeycloakServiceImpl keycloakServiceImpl;
    @Override
    public User userPreRegister(UserPreRegisterDto userPreRegisterDto) {

        if (existEmail(userPreRegisterDto.getEmail())){
            throw new IllegalStateException(Constant.EMAIL_ALREADY_EXISTS);
        }
        if (existPhone1(userPreRegisterDto.getPhone1())){
            throw new IllegalStateException(Constant.PHONE1_ALREADY_EXISTS);
        }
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
        throw new IllegalStateException(Constant.USER_NOT_FOUND_IN_DATA_BASE);
    }
    @Override
    public RegistryConsultationDto consultRegistry(String documentNumber) {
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

    @Override
    public Map<String, Object> registerPassword(UpdatePasswordDTO registerPassword) {

        DocumentTypeEnumExclNI documentType = registerPassword.getTypeDocument();
        Optional<User> userOptional = iUserPreRegisterRepository.findByDocumentTypeAndDocumentNumber(documentType, registerPassword.getNumberDocument());
        User user = userOptional.orElseThrow(() ->  new IllegalStateException(Constant.USER_NOT_FOUND));

        if(validatePassword(user, registerPassword.getPassword())){
            throw new IllegalStateException(Constant.PASSWORD_NOT_CONTAIN_DATA_PERSONAL);
        }

        Map<String, Object> responseKeycloak = keycloakServiceImpl.updateUser(user.getDocumentNumber(), registerPassword.getPassword());

        return responseKeycloak;


    }

    /*
     * Method of Calculating Age
     */
    public static int calculateAge(LocalDate localDate) {
        LocalDate currentDate = LocalDate.now();
        Period age = Period.between(localDate, currentDate);
        return age.getYears();
    }
    private boolean existEmail(String email) {
        return iUserPreRegisterRepository.existsByEmail(email);
    }
    private boolean existPhone1(Long phone1) {
        return iUserPreRegisterRepository.existsByPhone1(phone1);
    }
    private boolean validatePassword(User user, String password) {
        return  password.contains(user.getFistName()) || password.contains(user.getFistLastName()) || password.contains(user.getDocumentNumber());
    }
}
