package com.gal.afiliaciones.application.service.impl;

import com.gal.afiliaciones.application.service.IUserRegisterService;
import com.gal.afiliaciones.domain.model.User;
import com.gal.afiliaciones.domain.model.UserConsultRegistry;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserConsultRegistryRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.UserSpecifications;
import com.gal.afiliaciones.infrastructure.dto.RegistryConsultationDto;
import com.gal.afiliaciones.infrastructure.dto.UserPreRegisterDto;
import com.gal.afiliaciones.infrastructure.enums.DocumentTypeEnumExclNI;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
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
        Specification<User> emailSpec = UserSpecifications.byEmail(userPreRegisterDto.getEmail());
        Specification<User> phoneSpec = UserSpecifications.byPhone1(userPreRegisterDto.getPhone1());
        Specification<User> documentSpec = UserSpecifications.hasDocumentTypeAndNumber(userPreRegisterDto.getDocumentType(), userPreRegisterDto.getDocumentNumber());

        if (iUserPreRegisterRepository.count(emailSpec) > 0) {
            throw new IllegalStateException("Email already exists");
        }
        if (iUserPreRegisterRepository.count(phoneSpec) > 0) {
            throw new IllegalStateException("Phone1 already exists");
        }
        if (iUserPreRegisterRepository.count(documentSpec) > 0) {
            throw new IllegalStateException("User with given type and document number already exists");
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
        Specification<UserConsultRegistry> spec = UserSpecifications.byDocumentNumber(documentNumber);
        Optional<UserConsultRegistry> registry = iUserConsultRegistryRepository.findOne(spec);
        if (registry.isPresent()) {
            RegistryConsultationDto dto = new RegistryConsultationDto();
            BeanUtils.copyProperties(registry.get(), dto);
            return dto;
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
