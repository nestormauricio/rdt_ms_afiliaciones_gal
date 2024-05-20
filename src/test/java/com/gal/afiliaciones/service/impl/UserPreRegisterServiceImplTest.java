package com.gal.afiliaciones.service.impl;

import com.gal.afiliaciones.application.service.impl.UserPreRegisterServiceImpl;
import com.gal.afiliaciones.domain.model.User;
import com.gal.afiliaciones.domain.model.UserConsultRegistry;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserConsultRegistryRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
import com.gal.afiliaciones.infrastructure.dto.RegistryConsultationDto;
import com.gal.afiliaciones.infrastructure.dto.UserPreRegisterDto;
import com.gal.afiliaciones.infrastructure.enums.DocumentTypeEnumExclNI;
import com.gal.afiliaciones.infrastructure.enums.NationalityEnum;
import com.gal.afiliaciones.infrastructure.enums.SexEnum;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.BeanUtils;

import java.time.LocalDate;
import java.util.Optional;

import static com.gal.afiliaciones.application.service.impl.UserPreRegisterServiceImpl.calculateAge;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class UserPreRegisterServiceImplTest {
/*
    @Mock
    private IUserPreRegisterRepository userPreRegisterRepository;

    @Mock
    private IUserConsultRegistryRepository userConsultRegistryRepository;


    @InjectMocks
    private UserPreRegisterServiceImpl service;

    @Test
    public void testUserPreRegister_ExistingUser_ThrowsException() {
        UserPreRegisterDto dto = new UserPreRegisterDto();
        dto.setDocumentType(DocumentTypeEnumExclNI.CC);
        dto.setDocumentNumber("1000381834");

        when(userPreRegisterRepository.existsByDocumentTypeAndDocumentNumber(dto.getDocumentType(), dto.getDocumentNumber())).thenReturn(true);

        assertThrows(IllegalStateException.class, () -> service.userPreRegister(dto));
    }
    @Test
    public void testEmailExistingUser_ThrowsException() {
        UserPreRegisterDto dto = new UserPreRegisterDto();
        dto.setEmail("cc@gmail.com");

        when(userPreRegisterRepository.existsByEmail(dto.getEmail())).thenReturn(true);

        assertThrows(IllegalStateException.class, () -> service.userPreRegister(dto));
    }
    @Test
    public void testPhone1ExistingUser_ThrowsException() {
        UserPreRegisterDto dto = new UserPreRegisterDto();
        dto.setPhone1(3229098867L);

        when(userPreRegisterRepository.existsByPhone1(dto.getPhone1())).thenReturn(true);

        assertThrows(IllegalStateException.class, () -> service.userPreRegister(dto));
    }
    @Test
    void testUserPreRegister() {
        User user = new User();
        UserPreRegisterDto userPreRegisterDto = UserPreRegisterDto.builder()
                .documentType(DocumentTypeEnumExclNI.CC)
                .documentNumber("1000381834")
                .fistName("Cristian")
                .secondName("Camilo")
                .fistLastName("Rojas")
                .secondLastName("Ase")
                .sex(SexEnum.M)
                .dateBirth(LocalDate.of(2003, 3, 9))
                .age(calculateAge(LocalDate.of(2003, 3, 9)))
                .nationality(NationalityEnum.COLOMBIANO)
                .address("aaa")
                .phone1(3229098867L)
                .email("ccc")
                .build();
        BeanUtils.copyProperties(userPreRegisterDto, user);
        Mockito.when(userPreRegisterRepository.save(user)).thenReturn(user);
        service.userPreRegister(userPreRegisterDto);
    }

    @Test
    public void testConsultUser() {
        User user = new User();
        UserPreRegisterDto userPreRegisterDto = UserPreRegisterDto.builder()
                .documentType(DocumentTypeEnumExclNI.CC)
                .documentNumber("1000381834")
                .fistName("Cristian")
                .secondName("Camilo")
                .fistLastName("Rojas")
                .secondLastName("Ase")
                .sex(SexEnum.M)
                .dateBirth(LocalDate.of(2003, 3, 9))
                .age(calculateAge(LocalDate.of(2003, 3, 9)))
                .nationality(NationalityEnum.COLOMBIANO)
                .address("aaa")
                .phone1(3229098867L)
                .email("ccc")
                .build();
        BeanUtils.copyProperties(userPreRegisterDto, user);
        Mockito.when(userPreRegisterRepository.findByDocumentTypeAndDocumentNumber(userPreRegisterDto.getDocumentType(), userPreRegisterDto.getDocumentNumber())).thenReturn(Optional.of(user));
        service.consultUser(DocumentTypeEnumExclNI.CC,"1000381834");
    }
    @Test
    public void testConsultRegistry() {
        UserConsultRegistry userConsultRegistry = new UserConsultRegistry();
        RegistryConsultationDto registryConsultationDto = RegistryConsultationDto.builder()
                .documentType(DocumentTypeEnumExclNI.CC)
                .documentNumber("1000381834")
                .fistName("Cristian")
                .secondName("Camilo")
                .fistLastName("Rojas")
                .secondLastName("Ase")
                .sex(SexEnum.M)
                .dateBirth(LocalDate.of(2003, 3, 9))
                .age(calculateAge(LocalDate.of(2003, 3, 9)))
                .build();
        BeanUtils.copyProperties(registryConsultationDto, userConsultRegistry);
        Mockito.when(userConsultRegistryRepository.findByDocumentNumber(registryConsultationDto.getDocumentNumber())).thenReturn(Optional.of(userConsultRegistry));
        service.consultRegistry("1000381834");
    }
    @Test
    void testConsultUser_UserNotFoundAndNonCCDocumentType_ThrowsException() {
        when(userPreRegisterRepository.findByDocumentTypeAndDocumentNumber(any(), any())).thenReturn(Optional.empty());

        assertThrows(IllegalStateException.class, () -> {
            service.consultUser(DocumentTypeEnumExclNI.PA, "123456");
        });
    }
    @Test
    void testConsultUser_CCTypeUserNotInRegistry_ThrowsException() {
        when(userConsultRegistryRepository.findByDocumentNumber("123456")).thenReturn(Optional.empty());
        assertThrows(IllegalStateException.class, () -> {
            service.consultRegistry( "123456");
        });
    }*/
}
