package com.gal.afiliaciones.application.service.impl;

import com.gal.afiliaciones.application.service.IUserRegisterService;
import com.gal.afiliaciones.domain.model.User;
import com.gal.afiliaciones.domain.model.UserConsultRegistry;
import com.gal.afiliaciones.infrastructure.client.generic.GenericWebClient;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserConsultRegistryRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.UserSpecifications;
import com.gal.afiliaciones.infrastructure.dto.RegistryConsultationDto;
import com.gal.afiliaciones.infrastructure.dto.UpdatePasswordDTO;
import com.gal.afiliaciones.infrastructure.dto.UserDtoApiRegistry;
import com.gal.afiliaciones.infrastructure.dto.UserPreRegisterDto;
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
    private final GenericWebClient webClient;
    private final IUserPreRegisterRepository iUserPreRegisterRepository;
    private final IUserConsultRegistryRepository iUserConsultRegistryRepository;
    private final KeycloakServiceImpl keycloakServiceImpl;

    @Override
    public User userPreRegister(UserPreRegisterDto userPreRegisterDto) {
        Specification<User> emailSpec = UserSpecifications.byEmail(userPreRegisterDto.getEmail());
        Specification<User> phoneSpec = UserSpecifications.byPhone1(userPreRegisterDto.getPhoneNumber());
        Specification<User> documentSpec = UserSpecifications.hasDocumentTypeAndNumber(userPreRegisterDto.getIdentificationType(), userPreRegisterDto.getIdentification());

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
    public UserPreRegisterDto consultUser(String identificationType, String identification) {
        Specification<User> spec = UserSpecifications.hasDocumentTypeAndNumber(identificationType, identification);
        Optional<User> user = iUserPreRegisterRepository.findOne(spec);
        if (user.isPresent()) {
            UserPreRegisterDto dto = new UserPreRegisterDto();
            BeanUtils.copyProperties(user.get(), dto);
            return dto;
        }
        /*
         * If it is not found and the document is CC, consult the National Registry
         */
        if (identificationType.equals("CC")) {
            UserDtoApiRegistry apiRegistry = getByIdentification(identification);
            UserPreRegisterDto userPreRegisterDto = new UserPreRegisterDto();
            BeanUtils.copyProperties(apiRegistry, userPreRegisterDto);
            return userPreRegisterDto;
        }

        throw new IllegalStateException(Constant.USER_NOT_FOUND_IN_NATIONAL_REGISTRY + " AND " + Constant.USER_NOT_FOUND_IN_DATA_BASE);
    }
    @Override
    public Map<String, Object> registerPassword(UpdatePasswordDTO registerPassword) {
        User user = new User();
        UserDtoApiRegistry apiRegistry = getByIdentification(registerPassword.getDocumentNumber());
        BeanUtils.copyProperties(apiRegistry, user);
        if(validatePassword(user, registerPassword.getPassword())){
            throw new IllegalStateException(Constant.PASSWORD_NOT_CONTAIN_DATA_PERSONAL);
        }
        return keycloakServiceImpl.updateUser(apiRegistry.getEmail(), registerPassword.getPassword());
    }

    @Override
    public UserDtoApiRegistry getByIdentification(String identification) {
        return webClient.getByIdentification(identification).block();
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
        return  password.contains(user.getFirstName()) || password.contains(user.getSurname()) || password.contains(user.getIdentification());
    }
}
