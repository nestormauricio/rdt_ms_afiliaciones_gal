package com.gal.afiliaciones.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.jpa.domain.Specification;

import com.gal.afiliaciones.application.service.OtpService;
import com.gal.afiliaciones.application.service.affiliationemployerdomesticserviceindependent.SendEmails;
import com.gal.afiliaciones.application.service.impl.KeycloakServiceImpl;
import com.gal.afiliaciones.application.service.impl.UserPreRegisterServiceImpl;
import com.gal.afiliaciones.config.ex.validationpreregister.EmailAlreadyExists;
import com.gal.afiliaciones.config.ex.validationpreregister.ErrorDocumentConditions;
import com.gal.afiliaciones.config.ex.validationpreregister.ErrorDocumentType;
import com.gal.afiliaciones.config.ex.validationpreregister.PhoneAlreadyExists;
import com.gal.afiliaciones.config.ex.validationpreregister.UserAndTypeAlreadyExists;
import com.gal.afiliaciones.config.ex.validationpreregister.UserNotFoundInDataBase;
import com.gal.afiliaciones.domain.model.UserMain;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
import com.gal.afiliaciones.infrastructure.dto.ResponseUserDTO;
import com.gal.afiliaciones.infrastructure.dto.UpdatePasswordDTO;
import com.gal.afiliaciones.infrastructure.dto.UserPreRegisterDto;
import com.gal.afiliaciones.infrastructure.dto.address.AddressDTO;
import com.gal.afiliaciones.infrastructure.dto.otp.OTPDataResponseDTO;
import com.gal.afiliaciones.infrastructure.enums.TypeUser;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import com.gal.afiliaciones.infrastructure.validation.document.ValidationDocument;


@ExtendWith(MockitoExtension.class)
class UserPreRegisterServiceImplTest {

    @Mock
    private IUserPreRegisterRepository iUserPreRegisterRepository;

    @Mock
    private KeycloakServiceImpl keycloakServiceImpl;

    @Mock
    private OtpService otpService;

    @Mock
    private SendEmails sendEmails;

    @InjectMocks
    private UserPreRegisterServiceImpl userPreRegisterService;

    private UserPreRegisterDto userPreRegisterDto;
    private UserMain userMain;

    @BeforeEach
    void setUp() {
        AddressDTO addressDto = new AddressDTO();
        addressDto.setAddress("123 Main St");

        userPreRegisterDto = new UserPreRegisterDto();
        userPreRegisterDto.setIdentificationType("CC");
        userPreRegisterDto.setIdentification("123456789");
        userPreRegisterDto.setEmail("test@example.com");
        userPreRegisterDto.setPhoneNumber("1234567890");
        userPreRegisterDto.setDateBirth(LocalDate.of(1990, 1, 1));
        userPreRegisterDto.setAddress(addressDto);
        userPreRegisterDto.setFirstName("John");
        userPreRegisterDto.setSurname("Doe");

        userMain = new UserMain();
        userMain.setId(1L);
        userMain.setIdentificationType("CC");
        userMain.setIdentification("123456789");
        userMain.setEmail("test@example.com");
        userMain.setFirstName("John");
        userMain.setSurname("Doe");
    }

    @Test
    void userPreRegister_Success() throws Exception {
        try (MockedStatic<ValidationDocument> mockedValidation = mockStatic(ValidationDocument.class)) {
            mockedValidation.when(() -> ValidationDocument.isValidDocument(anyString())).thenReturn(true);
            mockedValidation.when(() -> ValidationDocument.isValid(anyString(), anyString())).thenReturn(true);

            when(iUserPreRegisterRepository.count(any(Specification.class))).thenReturn(0L);
            when(iUserPreRegisterRepository.save(any(UserMain.class))).thenAnswer(invocation -> invocation.getArgument(0));
            when(otpService.generarOtp(any())).thenReturn(new OTPDataResponseDTO());
            doNothing().when(keycloakServiceImpl).createUser(any());

            ResponseUserDTO result = userPreRegisterService.userPreRegister(userPreRegisterDto);

            assertNotNull(result);
            assertEquals(userPreRegisterDto.getEmail(), result.getEmail());
            verify(iUserPreRegisterRepository, times(3)).count(any(Specification.class));
            verify(iUserPreRegisterRepository).save(any(UserMain.class));
            verify(otpService).generarOtp(any());
            verify(keycloakServiceImpl).createUser(any());
        }
    }

    @Test
    void userPreRegister_InvalidDocumentType() {
        try (MockedStatic<ValidationDocument> mockedValidation = mockStatic(ValidationDocument.class)) {
            mockedValidation.when(() -> ValidationDocument.isValidDocument("INVALID")).thenReturn(false);
            userPreRegisterDto.setIdentificationType("INVALID");

            assertThrows(ErrorDocumentType.class,
                    () -> userPreRegisterService.userPreRegister(userPreRegisterDto));

        }
    }

    @Test
    void userPreRegister_InvalidDocumentConditions() {
        try (MockedStatic<ValidationDocument> mockedValidation = mockStatic(ValidationDocument.class)) {
            mockedValidation.when(() -> ValidationDocument.isValidDocument(anyString())).thenReturn(true);
            mockedValidation.when(() -> ValidationDocument.isValid(anyString(), anyString())).thenReturn(false);

            assertThrows(ErrorDocumentConditions.class,
                    () -> userPreRegisterService.userPreRegister(userPreRegisterDto));

        }
    }

    @Test
    void userPreRegister_EmailAlreadyExists() {
        try (MockedStatic<ValidationDocument> mockedValidation = mockStatic(ValidationDocument.class)) {
            mockedValidation.when(() -> ValidationDocument.isValidDocument(anyString())).thenReturn(true);
            mockedValidation.when(() -> ValidationDocument.isValid(anyString(), anyString())).thenReturn(true);

            when(iUserPreRegisterRepository.count(any(Specification.class))).thenReturn(1L);

            assertThrows(EmailAlreadyExists.class,
                    () -> userPreRegisterService.userPreRegister(userPreRegisterDto));

        }
    }

    @Test
    void userPreRegister_PhoneAlreadyExists() {
        try (MockedStatic<ValidationDocument> mockedValidation = mockStatic(ValidationDocument.class)) {
            mockedValidation.when(() -> ValidationDocument.isValidDocument(anyString())).thenReturn(true);
            mockedValidation.when(() -> ValidationDocument.isValid(anyString(), anyString())).thenReturn(true);

            when(iUserPreRegisterRepository.count(any(Specification.class))).thenReturn(0L).thenReturn(1L);

            assertThrows(PhoneAlreadyExists.class,
                    () -> userPreRegisterService.userPreRegister(userPreRegisterDto));
        }
    }

    @Test
    void userPreRegister_UserAndTypeAlreadyExists() {
        try (MockedStatic<ValidationDocument> mockedValidation = mockStatic(ValidationDocument.class)) {
            mockedValidation.when(() -> ValidationDocument.isValidDocument(anyString())).thenReturn(true);
            mockedValidation.when(() -> ValidationDocument.isValid(anyString(), anyString())).thenReturn(true);

            when(iUserPreRegisterRepository.count(any(Specification.class))).thenReturn(0L).thenReturn(0L).thenReturn(1L);

            assertThrows(UserAndTypeAlreadyExists.class,
                    () -> userPreRegisterService.userPreRegister(userPreRegisterDto));

        }
    }

    void registerPassword_UserNotFound() {
        UpdatePasswordDTO updatePasswordDTO = new UpdatePasswordDTO();
        updatePasswordDTO.setDocumentType("CC");
        updatePasswordDTO.setDocumentNumber("123456789");
        updatePasswordDTO.setTypeUser(TypeUser.EXT);

        when(iUserPreRegisterRepository.findOne(any(Specification.class))).thenReturn(Optional.empty());

        UserNotFoundInDataBase exception = assertThrows(UserNotFoundInDataBase.class,
                () -> userPreRegisterService.registerPassword(updatePasswordDTO));

        assertEquals(Constant.USER_NOT_FOUND_IN_DATA_BASE, exception.getMessage());
    }

    void registerPassword_Success() {
        UpdatePasswordDTO updatePasswordDTO = new UpdatePasswordDTO();
        updatePasswordDTO.setDocumentType("CC");
        updatePasswordDTO.setDocumentNumber("123456789");
        updatePasswordDTO.setTypeUser(TypeUser.EXT);
        updatePasswordDTO.setPassword("newPassword123");

        when(iUserPreRegisterRepository.findOne(any(Specification.class))).thenReturn(Optional.of(userMain));
        when(iUserPreRegisterRepository.findOne(any(Specification.class))).thenReturn(Optional.of(userMain));
        when(iUserPreRegisterRepository.save(any(UserMain.class))).thenReturn(userMain);
        doNothing().when(sendEmails).emailWelcomeRegister(any(UserMain.class));
        when(keycloakServiceImpl.updateUser(anyString(), anyString())).thenReturn(Map.of("status", "success"));

        Map<String, Object> result = userPreRegisterService.registerPassword(updatePasswordDTO);

        assertNotNull(result);
        assertEquals("success", result.get("status"));
        verify(iUserPreRegisterRepository).save(any(UserMain.class));
        verify(sendEmails).emailWelcomeRegister(any(UserMain.class));
        verify(keycloakServiceImpl).updateUser(eq("test@example.com"), eq("newPassword123"));
    }

    @Test
    void updateStatusPreRegister_UserNotFound() {
        when(iUserPreRegisterRepository.findOne(any(Specification.class))).thenReturn(Optional.empty());

        assertThrows(UserNotFoundInDataBase.class,
                () -> userPreRegisterService.updateStatusPreRegister("CC", "123"));
    }

    @Test
    void updateStatusPreRegister_Success() {
        when(iUserPreRegisterRepository.findOne(any(Specification.class))).thenReturn(Optional.of(userMain));

        userPreRegisterService.updateStatusPreRegister("CC", "123456789");

        verify(iUserPreRegisterRepository).save(argThat(user ->
                user.getStatusPreRegister() && user.getLastAffiliationAttempt() != null
        ));
    }
}
