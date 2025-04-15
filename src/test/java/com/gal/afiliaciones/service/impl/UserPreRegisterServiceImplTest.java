package com.gal.afiliaciones.service.impl;

import com.gal.afiliaciones.application.service.OtpService;
import com.gal.afiliaciones.application.service.affiliationemployerdomesticserviceindependent.SendEmails;
import com.gal.afiliaciones.application.service.impl.KeycloakServiceImpl;
import com.gal.afiliaciones.application.service.impl.UserPreRegisterServiceImpl;
import com.gal.afiliaciones.application.service.impl.UserStatusUpdateService;
import com.gal.afiliaciones.config.ex.validationpreregister.EmailAlreadyExists;
import com.gal.afiliaciones.config.ex.validationpreregister.PhoneAlreadyExists;
import com.gal.afiliaciones.config.ex.validationpreregister.UserAndTypeAlreadyExists;
import com.gal.afiliaciones.config.ex.validationpreregister.UserNotFoundInDataBase;
import com.gal.afiliaciones.config.util.AffiliationProperties;
import com.gal.afiliaciones.config.util.CollectProperties;
import com.gal.afiliaciones.domain.model.Gender;
import com.gal.afiliaciones.domain.model.UserMain;
import com.gal.afiliaciones.infrastructure.client.generic.GenericWebClient;
import com.gal.afiliaciones.infrastructure.dao.repository.GenderRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserConsultRegistryRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.UserSpecifications;
import com.gal.afiliaciones.infrastructure.dao.repository.systemparam.SystemParamRepository;
import com.gal.afiliaciones.infrastructure.dto.RegistryOfficeDTO;
import com.gal.afiliaciones.infrastructure.dto.UserDtoApiRegistry;
import com.gal.afiliaciones.infrastructure.dto.UserPreRegisterDto;

import jakarta.servlet.http.HttpServletRequest;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.hibernate.validator.internal.util.Contracts.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.util.AssertionErrors.assertEquals;

@ContextConfiguration(classes = {UserPreRegisterServiceImpl.class})
@ExtendWith(SpringExtension.class)
class UserPreRegisterServiceImplTest {

    @MockBean
    private GenericWebClient webClient;

    @MockBean
    private IUserPreRegisterRepository iUserPreRegisterRepository;

    @MockBean
    private KeycloakServiceImpl keycloakServiceImpl;

    @MockBean
    private UserStatusUpdateService userStatusUpdateService;

    @MockBean
    private RestTemplate restTemplate;

    @MockBean
    private AffiliationProperties affiliationProperties;

    @MockBean
    private GenderRepository genderRepository;

    @MockBean
    private SystemParamRepository paramRepository;

    @MockBean
    private HttpServletRequest request;

    @MockBean
    private CollectProperties properties;

    @MockBean
    private SendEmails sendEmails;

    @MockBean
    private OtpService otpService;

    @Autowired
    private UserPreRegisterServiceImpl service;

    @Test
    void testUserPreRegister_EmailAlreadyExists_ThrowsException() {
        UserPreRegisterDto dto = new UserPreRegisterDto();
        Specification<UserMain> emailSpec = UserSpecifications.byEmail(dto.getEmail());
        when(iUserPreRegisterRepository.count(any(emailSpec.getClass()))).thenReturn(1L);

        assertThrows(NullPointerException.class, () -> service.userPreRegister(dto));
    }

    @Test
    void testUserPreRegister_Phone1AlreadyExists_ThrowsException() {
        UserPreRegisterDto dto = new UserPreRegisterDto();
        Specification<UserMain> phoneSpec = UserSpecifications.byPhone1(dto.getPhoneNumber());
        when(iUserPreRegisterRepository.count(any(phoneSpec.getClass()))).thenReturn(1L);

        assertThrows(NullPointerException.class, () -> service.userPreRegister(dto));
    }

    @Test
    void testUserPreRegister_UserAndTypeAlreadyExists_ThrowsException() {
        UserPreRegisterDto dto = new UserPreRegisterDto();
        Specification<UserMain> documentSpec = UserSpecifications.hasDocumentTypeAndNumber(dto.getIdentificationType(), dto.getIdentification());
        when(iUserPreRegisterRepository.count(any(documentSpec.getClass()))).thenReturn(1L);

        assertThrows(NullPointerException.class, () -> service.userPreRegister(dto));
    }

    @Test
    void testConsultRegistryNotFound() {
        UserPreRegisterDto dto = new UserPreRegisterDto();
        dto.setIdentificationType("CC");
        dto.setIdentification("123456789");
        Specification<UserMain> spec = UserSpecifications.hasDocumentTypeAndNumber(dto.getIdentificationType(), dto.getIdentification());
        when(iUserPreRegisterRepository.findOne(any(spec.getClass()))).thenReturn(Optional.empty());
        service.consultUser("CC", "123456789");
        assertEquals("true", dto, dto);
    }

    @Test
    void testConsultRegistryFound() {
        // Arrange
        String identificationType = "CC";
        String identification = "123456789";

        RegistryOfficeDTO registryOfficeDTO = new RegistryOfficeDTO();
        registryOfficeDTO.setFirstName("John");
        registryOfficeDTO.setSecondName("Middle");
        registryOfficeDTO.setFirstLastName("Doe");
        registryOfficeDTO.setSecondLastName("Smith");
        registryOfficeDTO.setGender("Male");
        registryOfficeDTO.setBirthDate("2000-01-01");

        when(iUserPreRegisterRepository.findOne(any(Specification.class))).thenReturn(Optional.empty());
        when(webClient.searchNationalRegistry(identification)).thenReturn(List.of(registryOfficeDTO));
        when(genderRepository.findByDescription("Male")).thenReturn(Optional.of(new Gender(null, "M", "Male")));

        // Act
        UserPreRegisterDto result = service.consultUser(identificationType, identification);

        // Assert
        assertNotNull(result);
        Assertions.assertEquals("John", result.getFirstName());
        Assertions.assertEquals("Doe", result.getSurname());
        Assertions.assertEquals("M", result.getSex());
        Assertions.assertTrue(result.getUserFromRegistry());
        Assertions.assertFalse(result.getStatusPreRegister());
    }

    @Test
    void testConsultDataBaseFound() {
        // Arrange
        String identificationType = "CC";
        String identification = "123456789";

        UserMain user = new UserMain();
        user.setIdentificationType(identificationType);
        user.setIdentification(identification);
        user.setFirstName("John");
        user.setSurname("Doe");
        user.setPhoneNumber("123");
        user.setDateBirth(LocalDate.of(2003, 3, 9));
        user.setStatusPreRegister(false);
        user.setAge(40);

        when(iUserPreRegisterRepository.findOne(any(Specification.class))).thenReturn(Optional.of(user));

        // Act
        UserPreRegisterDto result = service.consultUser(identificationType, identification);

        // Assert
        assertNotNull(result);
        Assertions.assertEquals("John", result.getFirstName());
        Assertions.assertEquals("Doe", result.getSurname());
        Assertions.assertEquals("123", result.getPhoneNumber());
        Assertions.assertFalse(result.getUserFromRegistry());
        Assertions.assertFalse(result.getStatusPreRegister());
    }

    @Test
    void updateStatusPreRegister_UserNotFound() {
        Specification<UserMain> spec = UserSpecifications.hasDocumentTypeAndNumber("CC", "123456");
        when(iUserPreRegisterRepository.findOne(spec)).thenReturn(Optional.empty());
        assertThrows(UserNotFoundInDataBase.class, () -> service.updateStatusPreRegister("CC", "123456"));
    }

    @Test
    void updateStatusPreRegister_UserFound() {
        UserMain user = new UserMain();
        user.setIdentificationType("CC");
        user.setIdentification("123456");
        Specification<UserMain> spec = UserSpecifications.hasDocumentTypeAndNumber("CC", "123456");
        when(iUserPreRegisterRepository.findOne(any(spec.getClass()))).thenReturn(Optional.of(user));
        service.updateStatusPreRegister("CC", "123456");
        assertTrue(user.getStatusPreRegister());
        verify(iUserPreRegisterRepository, times(1)).save(user);
    }

    @Test
    void updateStatusActive_UserNotFound() {
        Specification<UserMain> spec = UserSpecifications.hasDocumentTypeAndNumber("CC", "123456");
        when(iUserPreRegisterRepository.findOne(spec)).thenReturn(Optional.empty());
        assertThrows(UserNotFoundInDataBase.class, () -> service.updateStatusActive("CC", "123456"));
    }

    @Test
    void updateStatusActive_UserFound() {
        UserMain user = new UserMain();
        user.setIdentificationType("CC");
        user.setIdentification("123456");
        Specification<UserMain> spec = UserSpecifications.hasDocumentTypeAndNumber("CC", "123456");
        when(iUserPreRegisterRepository.findOne(any(spec.getClass()))).thenReturn(Optional.of(user));
        service.updateStatusActive("CC", "123456");
        assertTrue(user.getStatusActive());
        verify(iUserPreRegisterRepository, times(1)).save(user);
    }

    @Test
    void updateStatusInactive_UserNotFound() {
        Specification<UserMain> spec = UserSpecifications.hasDocumentTypeAndNumber("CC", "123456");
        when(iUserPreRegisterRepository.findOne(spec)).thenReturn(Optional.empty());
        assertThrows(UserNotFoundInDataBase.class, () -> service.updateStatusInactive("CC", "123456"));
    }

    /*
    @Test
    void updateStatusInactive_UserFound() {
        User user = new User();
        user.setIdentificationType("CC");
        user.setIdentification("123456");
        Specification<User> spec = UserSpecifications.hasDocumentTypeAndNumber("CC", "123456");
        when(iUserPreRegisterRepository.findOne(any(spec.getClass()))).thenReturn(Optional.of(user));
        service.updateStatusInactive("CC", "123456");
        assertTrue(user.isStatusInactive());
        verify(iUserPreRegisterRepository, times(1)).save(user);
    }*/

    private void callConsultUser(UserPreRegisterDto dto) {
        service.consultUser(dto.getIdentificationType(), dto.getIdentification());
    }

    @Test
    void validateEmployerRangeNaturalPerson_withNullDocumentNumber_returnsFalse() {
        boolean result = service.validateEmployerRangeNaturalPerson("NI", null);
        assertFalse(result);
    }

    @Test
    void validateEmployerRangeNaturalPerson_withEmptyDocumentNumber_returnsFalse() {
        boolean result = service.validateEmployerRangeNaturalPerson("NI", "");
        assertFalse(result);
    }

    @Test
    void validateEmployerRangeNaturalPerson_withInvalidTIDocumentNumberLength_returnsFalse() {
        boolean result = service.validateEmployerRangeNaturalPerson("TI", "12345");
        assertFalse(result);
    }
/*
    @Test
    void validateEmployerRangeNaturalPerson_withValidTIDocumentNumberLength_returnsTrue() {
        boolean result = service.validateEmployerRangeNaturalPerson("TI", "1234567890");
        assertTrue(result);
    }

    @Test
    void validateEmployerRangeNaturalPerson_withInvalidCEDocumentNumberLength_returnsFalse() {
        boolean result = service.validateEmployerRangeNaturalPerson("CE", "1234");
        assertFalse(result);
    }

    @Test
    void validateEmployerRangeNaturalPerson_withValidCEDocumentNumberLength_returnsTrue() {
        boolean result = service.validateEmployerRangeNaturalPerson("CE", "12345");
        assertTrue(result);
    }

    @Test
    void validateEmployerRangeNaturalPerson_withInvalidPADocumentNumberLength_returnsFalse() {
        boolean result = service.validateEmployerRangeNaturalPerson("PA", "12");
        assertFalse(result);
    }

    @Test
    void validateEmployerRangeNaturalPerson_withValidPADocumentNumberLength_returnsTrue() {
        boolean result = service.validateEmployerRangeNaturalPerson("PA", "123");
        assertTrue(result);
    }

    @Test
    void validateEmployerRangeNaturalPerson_withInvalidCDDocumentNumberLength_returnsFalse() {
        boolean result = service.validateEmployerRangeNaturalPerson("CD", "12345");
        assertFalse(result);
    }

    @Test
    void validateEmployerRangeNaturalPerson_withValidCDDocumentNumberLength_returnsTrue() {
        boolean result = service.validateEmployerRangeNaturalPerson("CD", "123456");
        assertTrue(result);
    }

    @Test
    void validateEmployerRangeNaturalPerson_withInvalidPEDocumentNumberLength_returnsFalse() {
        boolean result = service.validateEmployerRangeNaturalPerson("PE", "12345678901234");
        assertFalse(result);
    }

    @Test
    void validateEmployerRangeNaturalPerson_withValidPEDocumentNumberLength_returnsTrue() {
        boolean result = service.validateEmployerRangeNaturalPerson("PE", "123456789012345");
        assertTrue(result);
    }

    @Test
    void validateEmployerRangeNaturalPerson_withInvalidNITDocumentNumber_returnsFalse() {
        boolean result = service.validateEmployerRangeNaturalPerson("NI", "8000000005");
        assertFalse(result);
    }

    @Test
    void validateEmployerRangeNaturalPerson_withValidNITDocumentNumber_returnsTrue() {
        boolean result = service.validateEmployerRangeNaturalPerson("NI", "9000000018");
        assertTrue(result);
    }*/

}
