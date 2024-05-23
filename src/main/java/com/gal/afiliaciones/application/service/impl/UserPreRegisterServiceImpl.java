package com.gal.afiliaciones.application.service.impl;

import com.gal.afiliaciones.application.service.IUserRegisterService;
import com.gal.afiliaciones.domain.model.User;
import com.gal.afiliaciones.domain.model.UserConsultRegistry;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserConsultRegistryRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.UserSpecifications;
import com.gal.afiliaciones.infrastructure.dto.RegistryConsultationDto;
import com.gal.afiliaciones.infrastructure.dto.UpdatePasswordDTO;
import com.gal.afiliaciones.infrastructure.dto.UserPreRegisterDto;
import com.gal.afiliaciones.infrastructure.enums.DocumentTypeEnumExclNI;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Period;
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
        Specification<User> emailSpec = UserSpecifications.byEmail(userPreRegisterDto.getEmail());
        Specification<User> phoneSpec = UserSpecifications.byPhone1(userPreRegisterDto.getPhone1());
        Specification<User> documentSpec = UserSpecifications.hasDocumentTypeAndNumber(userPreRegisterDto.getDocumentType(), userPreRegisterDto.getDocumentNumber());

        if (iUserPreRegisterRepository.count(emailSpec) > 0) {
            throw new IllegalStateException(Constant.EMAIL_ALREADY_EXISTS);
        }
        if (iUserPreRegisterRepository.count(phoneSpec) > 0) {
            throw new IllegalStateException(Constant.PHONE1_ALREADY_EXISTS);
        }
        if (iUserPreRegisterRepository.count(documentSpec) > 0) {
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
        Specification<User> spec = UserSpecifications.hasDocumentTypeAndNumber(documentType, documentNumber);
        Optional<User> user = iUserPreRegisterRepository.findOne(spec);
        if (user.isPresent()) {
            UserPreRegisterDto dto = new UserPreRegisterDto();
            BeanUtils.copyProperties(user.get(), dto);
            return dto;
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

        throw new IllegalStateException(Constant.USER_NOT_FOUND_IN_NATIONAL_REGISTRY + " AND " + Constant.USER_NOT_FOUND_IN_DATA_BASE);
    }

    private RegistryConsultationDto consultRegistry(String documentNumber) {
        /*
         * Here, in this part, the logic for consumption must go at the service of the registry
         */

        /*
         * It simulates data that comes from finding that the type of ID is CC
         */
        Specification<UserConsultRegistry> spec = UserSpecifications.byDocumentNumber(documentNumber);
        Optional<UserConsultRegistry> registry = iUserConsultRegistryRepository.findOne(spec);
        if (registry.isPresent()) {
            RegistryConsultationDto dto = new RegistryConsultationDto();
            BeanUtils.copyProperties(registry.get(), dto);
            return dto;
        }
        throw new IllegalStateException(Constant.USER_NOT_FOUND_IN_NATIONAL_REGISTRY + " AND " + Constant.USER_NOT_FOUND_IN_DATA_BASE);
    }

    @Override
    public Map<String, Object> registerPassword(UpdatePasswordDTO registerPassword) {
        User user = new User();
        Specification<User> spec = UserSpecifications.hasDocumentTypeAndNumber(registerPassword.getDocumentType(),registerPassword.getDocumentNumber());
        Optional<User> userSpecification = iUserPreRegisterRepository.findOne(spec);
        user.setFistName(userSpecification.get().getFistName());
        user.setFistLastName(userSpecification.get().getFistLastName());
        user.setEmail(userSpecification.get().getEmail());
        user.setDocumentNumber(userSpecification.get().getDocumentNumber());
        if(validatePassword(user, registerPassword.getPassword())){
            throw new IllegalStateException(Constant.PASSWORD_NOT_CONTAIN_DATA_PERSONAL);
        }
        return keycloakServiceImpl.updateUser(userSpecification.get().getEmail(), registerPassword.getPassword());
    }

    /*
     * Method of Calculating Age
     */

    public static int calculateAge(LocalDate localDate) {
        LocalDate currentDate = LocalDate.now();
        Period age = Period.between(localDate, currentDate);
        return age.getYears();
    }

    private boolean validatePassword(User user, String password) {
        return  password.contains(user.getFistName()) || password.contains(user.getFistLastName()) || password.contains(user.getDocumentNumber());
    }
}
