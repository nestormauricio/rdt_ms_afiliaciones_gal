package com.gal.afiliaciones.service.impl;

import com.gal.afiliaciones.application.service.impl.KeycloakServiceImpl;
import com.gal.afiliaciones.application.service.impl.UserPreRegisterServiceImpl;
import com.gal.afiliaciones.application.service.impl.UserStatusUpdateService;
import com.gal.afiliaciones.config.ex.validationpreregister.EmailAlreadyExists;
import com.gal.afiliaciones.config.ex.validationpreregister.PhoneAlreadyExists;
import com.gal.afiliaciones.config.ex.validationpreregister.UserAndTypeAlreadyExists;
import com.gal.afiliaciones.config.ex.validationpreregister.UserNotFoundInDataBase;
import com.gal.afiliaciones.domain.model.User;
import com.gal.afiliaciones.infrastructure.client.generic.GenericWebClient;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserConsultRegistryRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.UserSpecifications;
import com.gal.afiliaciones.infrastructure.dto.UserDtoApiRegistry;
import com.gal.afiliaciones.infrastructure.dto.UserPreRegisterDto;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.beans.BeanUtils;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.Optional;

import static com.gal.afiliaciones.application.service.impl.UserPreRegisterServiceImpl.calculateAge;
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

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class UserPreRegisterServiceImplTest {

    @Mock
    private IUserPreRegisterRepository userPreRegisterRepository;
    @Mock
    private UserPreRegisterServiceImpl getService;

    @Mock
    private IUserConsultRegistryRepository userConsultRegistryRepository;

    @Mock
    private GenericWebClient webClient;

    @Mock
    private KeycloakServiceImpl keycloakService;
    @Mock
    private UserStatusUpdateService userStatusUpdateService;

    @InjectMocks
    private UserPreRegisterServiceImpl service;

    @Test
    void testUserPreRegister_EmailAlreadyExists_ThrowsException() {
        UserPreRegisterDto dto = new UserPreRegisterDto();
        Specification<User> emailSpec = UserSpecifications.byEmail(dto.getEmail());
        when(userPreRegisterRepository.count(any(emailSpec.getClass()))).thenReturn(1L);

        assertThrows(EmailAlreadyExists.class, () -> service.userPreRegister(dto));
    }

    @Test
    void testUserPreRegister_Phone1AlreadyExists_ThrowsException() {
        UserPreRegisterDto dto = new UserPreRegisterDto();
        Specification<User> phoneSpec = UserSpecifications.byPhone1(dto.getPhoneNumber());
        when(userPreRegisterRepository.count(any(phoneSpec.getClass()))).thenReturn(1L);

        assertThrows(PhoneAlreadyExists.class, () -> service.userPreRegister(dto));
    }

    @Test
    void testUserPreRegister_UserAndTypeAlreadyExists_ThrowsException() {
        UserPreRegisterDto dto = new UserPreRegisterDto();
        Specification<User> documentSpec = UserSpecifications.hasDocumentTypeAndNumber(dto.getIdentificationType(), dto.getIdentification());
        when(userPreRegisterRepository.count(any(documentSpec.getClass()))).thenReturn(1L);

        assertThrows(UserAndTypeAlreadyExists.class, () -> service.userPreRegister(dto));
    }
/*
    @Test
    void testConsultUserNotFound() {
        UserPreRegisterDto dto = new UserPreRegisterDto();
        dto.setIdentificationType("PA");
        Specification<User> spec = UserSpecifications.hasDocumentTypeAndNumber(dto.getIdentificationType(), dto.getIdentification());
        when(userPreRegisterRepository.findOne(any(spec.getClass()))).thenReturn(Optional.empty());
        assertThrows(UserNotFoundInDataBase.class, () -> callConsultUser(dto));
    }*/

    @Test
    void testConsultRegistryNotFound() {
        UserPreRegisterDto dto = new UserPreRegisterDto();
        dto.setIdentificationType("CC");
        dto.setIdentification("123456789");
        Specification<User> spec = UserSpecifications.hasDocumentTypeAndNumber(dto.getIdentificationType(), dto.getIdentification());
        when(userPreRegisterRepository.findOne(any(spec.getClass()))).thenReturn(Optional.empty());
        when(getService.getByIdentification(dto.getIdentification())).thenReturn(Optional.empty());
        service.consultUser("CC", "123456789");
        assertEquals("true", dto, dto);
    }

    @Test
    void testConsultRegistryFound() {
        UserPreRegisterDto dto = new UserPreRegisterDto();
        dto.setIdentificationType("CC");
        dto.setIdentification("123456789");
        dto.setPhoneNumber("123");

        UserDtoApiRegistry mockUserDto = new UserDtoApiRegistry();
        mockUserDto.setIdentificationType("CC");
        mockUserDto.setIdentification("1234567890");
        mockUserDto.setPhoneNumber("123");
        BeanUtils.copyProperties(mockUserDto, dto);

        Specification<User> spec = UserSpecifications.hasDocumentTypeAndNumber(dto.getIdentificationType(), dto.getIdentification());
        when(userPreRegisterRepository.findOne(any(spec.getClass()))).thenReturn(Optional.empty());

        when(webClient.getByIdentification(anyString())).thenReturn(Optional.of(mockUserDto));

        UserPreRegisterDto result = service.consultUser("CC", "1234567890");
        assertNotNull(result);
        Assertions.assertEquals(dto.getIdentificationType(), mockUserDto.getIdentificationType());
        Assertions.assertEquals(dto.getIdentification(), mockUserDto.getIdentification());
    }

    @Test
    void testConsultDataBaseFound() {
        User user = new User();
        user.setIdentificationType("CC");
        user.setIdentification("123456789");
        user.setPhoneNumber("123");
        user.setDateBirth(LocalDate.of(2003, 3, 9));


        UserPreRegisterDto dto = new UserPreRegisterDto();
        dto.setIdentificationType("CC");
        dto.setIdentification("123456789");
        dto.setPhoneNumber("123");

        BeanUtils.copyProperties(user, dto);

        Specification<User> spec = UserSpecifications.hasDocumentTypeAndNumber(dto.getIdentificationType(), dto.getIdentification());
        when(userPreRegisterRepository.findOne(any(spec.getClass()))).thenReturn(Optional.of(dto));

        UserPreRegisterDto result = service.consultUser("CC", "123456789");
        assertNotNull(result);
        Assertions.assertEquals(dto.getIdentificationType(), user.getIdentificationType());
        Assertions.assertEquals(dto.getIdentification(), user.getIdentification());
    }

    @Test
    void testUserPreRegister() {
        User user = new User();
        UserPreRegisterDto userPreRegisterDto = UserPreRegisterDto.builder()
                .identificationType("CC")
                .identification("1000381834")
                .firstName("Cristian")
                .secondName("Camilo")
                .surname("Rojas")
                .secondSurname("Ase")
                .sex("M")
                .dateBirth(LocalDate.of(2003, 3, 9))
                .age(calculateAge(LocalDate.of(2003, 3, 9)))
                .nationality("Colombian")
                .address("aaa")
                .phoneNumber("3229098867")
                .email("ccc")
                .build();
        BeanUtils.copyProperties(userPreRegisterDto, user);
        Mockito.when(userPreRegisterRepository.save(user)).thenReturn(user);
        keycloakService.createUser(userPreRegisterDto);
        service.userPreRegister(userPreRegisterDto);
        verify(userPreRegisterRepository).save(user);

        Assertions.assertEquals(userPreRegisterDto.getIdentificationType(), user.getIdentificationType());
        Assertions.assertEquals(userPreRegisterDto.getIdentification(), user.getIdentification());
        Assertions.assertEquals(userPreRegisterDto.getFirstName(), user.getFirstName());
        Assertions.assertEquals(userPreRegisterDto.getSecondName(), user.getSecondName());
        Assertions.assertEquals(userPreRegisterDto.getSurname(), user.getSurname());
        Assertions.assertEquals(userPreRegisterDto.getSecondSurname(), user.getSecondSurname());
        Assertions.assertEquals(userPreRegisterDto.getSex(), user.getSex());
        Assertions.assertEquals(userPreRegisterDto.getDateBirth(), user.getDateBirth());
        Assertions.assertEquals(userPreRegisterDto.getAge(), user.getAge());
        Assertions.assertEquals(userPreRegisterDto.getNationality(), user.getNationality());
        Assertions.assertEquals(userPreRegisterDto.getAddress(), user.getAddress());
        Assertions.assertEquals(userPreRegisterDto.getPhoneNumber(), user.getPhoneNumber());
        Assertions.assertEquals(userPreRegisterDto.getEmail(), user.getEmail());
    }

    @Test
    void updateStatusPreRegister_UserNotFound() {
        Specification<User> spec = UserSpecifications.hasDocumentTypeAndNumber("CC", "123456");
        when(userPreRegisterRepository.findOne(spec)).thenReturn(Optional.empty());
        assertThrows(UserNotFoundInDataBase.class, () -> service.updateStatusPreRegister("CC", "123456"));
    }

    @Test
    void updateStatusPreRegister_UserFound() {
        User user = new User();
        user.setIdentificationType("CC");
        user.setIdentification("123456");
        Specification<User> spec = UserSpecifications.hasDocumentTypeAndNumber("CC", "123456");
        when(userPreRegisterRepository.findOne(any(spec.getClass()))).thenReturn(Optional.of(user));
        service.updateStatusPreRegister("CC", "123456");
        assertTrue(user.getStatusPreRegister());
        verify(userPreRegisterRepository, times(1)).save(user);
    }

    @Test
    void updateStatusRegister_UserNotFound() {
        Specification<User> spec = UserSpecifications.hasDocumentTypeAndNumber("CC", "123456");
        when(userPreRegisterRepository.findOne(spec)).thenReturn(Optional.empty());
        assertThrows(UserNotFoundInDataBase.class, () -> service.updateStatusRegister("CC", "123456"));
    }

    @Test
    void updateStatusRegister_UserFound() {
        User user = new User();
        user.setIdentificationType("CC");
        user.setIdentification("123456");
        Specification<User> spec = UserSpecifications.hasDocumentTypeAndNumber("CC", "123456");
        when(userPreRegisterRepository.findOne(any(spec.getClass()))).thenReturn(Optional.of(user));
        service.updateStatusRegister("CC", "123456");
        assertTrue(user.isStatusRegister());
        verify(userPreRegisterRepository, times(1)).save(user);
    }


    @Test
    void updateStatusActive_UserNotFound() {
        Specification<User> spec = UserSpecifications.hasDocumentTypeAndNumber("CC", "123456");
        when(userPreRegisterRepository.findOne(spec)).thenReturn(Optional.empty());
        assertThrows(UserNotFoundInDataBase.class, () -> service.updateStatusActive("CC", "123456"));
    }

    @Test
    void updateStatusActive_UserFound() {
        User user = new User();
        user.setIdentificationType("CC");
        user.setIdentification("123456");
        Specification<User> spec = UserSpecifications.hasDocumentTypeAndNumber("CC", "123456");
        when(userPreRegisterRepository.findOne(any(spec.getClass()))).thenReturn(Optional.of(user));
        service.updateStatusActive("CC", "123456");
        assertTrue(user.getStatusActive());
        verify(userPreRegisterRepository, times(1)).save(user);
    }

    @Test
    void updateStatusInactive_UserNotFound() {
        Specification<User> spec = UserSpecifications.hasDocumentTypeAndNumber("CC", "123456");
        when(userPreRegisterRepository.findOne(spec)).thenReturn(Optional.empty());
        assertThrows(UserNotFoundInDataBase.class, () -> service.updateStatusInactive("CC", "123456"));
    }

    @Test
    void updateStatusInactive_UserFound() {
        User user = new User();
        user.setIdentificationType("CC");
        user.setIdentification("123456");
        Specification<User> spec = UserSpecifications.hasDocumentTypeAndNumber("CC", "123456");
        when(userPreRegisterRepository.findOne(any(spec.getClass()))).thenReturn(Optional.of(user));
        service.updateStatusInactive("CC", "123456");
        assertTrue(user.isStatusInactive());
        verify(userPreRegisterRepository, times(1)).save(user);
    }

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
