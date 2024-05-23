//package com.gal.afiliaciones.service.impl;
//
//import com.gal.afiliaciones.application.service.impl.UserPreRegisterServiceImpl;
//import com.gal.afiliaciones.domain.model.User;
//import com.gal.afiliaciones.domain.model.UserConsultRegistry;
//import com.gal.afiliaciones.infrastructure.dao.repository.IUserConsultRegistryRepository;
//import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
//import com.gal.afiliaciones.infrastructure.dao.repository.specifications.UserSpecifications;
//import com.gal.afiliaciones.infrastructure.dto.RegistryConsultationDto;
//import com.gal.afiliaciones.infrastructure.dto.UserPreRegisterDto;
//import com.gal.afiliaciones.infrastructure.enums.DocumentTypeEnumExclNI;
//import com.gal.afiliaciones.infrastructure.enums.NationalityEnum;
//import com.gal.afiliaciones.infrastructure.enums.SexEnum;
//import com.gal.afiliaciones.infrastructure.utils.Constant;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.Mockito;
//import org.mockito.junit.jupiter.MockitoExtension;
//import org.mockito.junit.jupiter.MockitoSettings;
//import org.mockito.quality.Strictness;
//import org.springframework.beans.BeanUtils;
//import org.springframework.data.jpa.domain.Specification;
//
//import java.time.LocalDate;
//import java.util.Optional;
//
//import static com.gal.afiliaciones.application.service.impl.UserPreRegisterServiceImpl.calculateAge;
//import static org.junit.jupiter.api.Assertions.assertThrows;
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.Mockito.when;
//import static org.springframework.test.util.AssertionErrors.assertEquals;
//
//@ExtendWith(MockitoExtension.class)
//@MockitoSettings(strictness = Strictness.LENIENT)
//public class UserPreRegisterServiceImplTest {
//
//    @Mock
//    private IUserPreRegisterRepository userPreRegisterRepository;
//
//    @Mock
//    private IUserConsultRegistryRepository userConsultRegistryRepository;
//
//
//    @InjectMocks
//    private UserPreRegisterServiceImpl service;
//
//    @Test
//    void testUserPreRegister_EmailAlreadyExists_ThrowsException() {
//        // Arrange
//        UserPreRegisterDto dto = new UserPreRegisterDto();
//        Specification<User> emailSpec = UserSpecifications.byEmail(dto.getEmail());
//        when(userPreRegisterRepository.count(any(emailSpec.getClass()))).thenReturn(1L);
//
//        assertThrows(IllegalStateException.class, () -> service.userPreRegister(dto));
//    }
//    @Test
//    void testUserPreRegister_Phone1AlreadyExists_ThrowsException() {
//        // Arrange
//        UserPreRegisterDto dto = new UserPreRegisterDto();
//        Specification<User> phoneSpec = UserSpecifications.byPhone1(dto.getPhone1());
//        when(userPreRegisterRepository.count(any(phoneSpec.getClass()))).thenReturn(1L);
//
//        assertThrows(IllegalStateException.class, () -> service.userPreRegister(dto));
//    }
//    @Test
//    void testUserPreRegister_DocumentTypeAndNumber_AlreadyExists_ThrowsException() {
//        // Arrange
//        UserPreRegisterDto dto = new UserPreRegisterDto();
//        Specification<User> documentSpec = UserSpecifications.hasDocumentTypeAndNumber(dto.getDocumentType(), dto.getDocumentNumber());
//        when(userPreRegisterRepository.count(any(documentSpec.getClass()))).thenReturn(1L);
//
//        assertThrows(IllegalStateException.class, () -> service.userPreRegister(dto));
//    }
//    @Test
//    void testConsultUserNotFound() {
//        // Arrange
//        UserPreRegisterDto dto = new UserPreRegisterDto();
//        Specification<User> spec = UserSpecifications.hasDocumentTypeAndNumber(dto.getDocumentType(), dto.getDocumentNumber());
//        when(userPreRegisterRepository.findOne(any(spec.getClass()))).thenReturn(Optional.empty());
//        assertThrows(IllegalStateException.class, () -> service.consultUser(dto.getDocumentType(), dto.getDocumentNumber()));
//    }
//    @Test
//    void testConsultRegistryUserNotFound() {
//        // Arrange
//        User user = new User();
//        UserPreRegisterDto userPreRegisterDto = UserPreRegisterDto.builder()
//                .documentType(DocumentTypeEnumExclNI.CC)
//                .documentNumber("1000381834")
//                .fistName("Cristian")
//                .secondName("Camilo")
//                .fistLastName("Rojas")
//                .secondLastName("Ase")
//                .sex(SexEnum.M)
//                .dateBirth(LocalDate.of(2003, 3, 9))
//                .age(calculateAge(LocalDate.of(2003, 3, 9)))
//                .nationality(NationalityEnum.COLOMBIANO)
//                .address("aaa")
//                .phone1(3229098867L)
//                .email("ccc")
//                .build();
//        BeanUtils.copyProperties(userPreRegisterDto, user);
//        Specification<User> spec = UserSpecifications.hasDocumentTypeAndNumber(userPreRegisterDto.getDocumentType(), userPreRegisterDto.getDocumentNumber());
//        when(userPreRegisterRepository.findOne(any(spec.getClass()))).thenReturn(Optional.empty());
//        assertThrows(IllegalStateException.class, () -> service.consultUser(userPreRegisterDto.getDocumentType(), userPreRegisterDto.getDocumentNumber()));
//    }
//    @Test
//    void testUserPreRegister() {
//        User user = new User();
//        UserPreRegisterDto userPreRegisterDto = UserPreRegisterDto.builder()
//                .documentType(DocumentTypeEnumExclNI.CC)
//                .documentNumber("1000381834")
//                .fistName("Cristian")
//                .secondName("Camilo")
//                .fistLastName("Rojas")
//                .secondLastName("Ase")
//                .sex(SexEnum.M)
//                .dateBirth(LocalDate.of(2003, 3, 9))
//                .age(calculateAge(LocalDate.of(2003, 3, 9)))
//                .nationality(NationalityEnum.COLOMBIANO)
//                .address("aaa")
//                .phone1(3229098867L)
//                .email("ccc")
//                .build();
//        BeanUtils.copyProperties(userPreRegisterDto, user);
//        Mockito.when(userPreRegisterRepository.save(user)).thenReturn(user);
//        service.userPreRegister(userPreRegisterDto);
//    }
//    @Test
//    public void testConsultUser() {
//        User user = new User();
//        UserPreRegisterDto userPreRegisterDto = UserPreRegisterDto.builder()
//                .documentType(DocumentTypeEnumExclNI.CC)
//                .documentNumber("1000381834")
//                .fistName("Cristian")
//                .secondName("Camilo")
//                .fistLastName("Rojas")
//                .secondLastName("Ase")
//                .sex(SexEnum.M)
//                .dateBirth(LocalDate.of(2003, 3, 9))
//                .age(calculateAge(LocalDate.of(2003, 3, 9)))
//                .nationality(NationalityEnum.COLOMBIANO)
//                .address("aaa")
//                .phone1(3229098867L)
//                .email("ccc")
//                .build();
//        BeanUtils.copyProperties(userPreRegisterDto, user);
//        Specification<User> spec = UserSpecifications.hasDocumentTypeAndNumber(userPreRegisterDto.getDocumentType(), userPreRegisterDto.getDocumentNumber());
//        when(userPreRegisterRepository.findOne(any(spec.getClass()))).thenReturn(Optional.of(user));
//        service.consultUser(DocumentTypeEnumExclNI.CC,"1000381834");
//    }
//    @Test
//    public void testConsultRegistry() {
//        UserConsultRegistry userConsultRegistry = new UserConsultRegistry();
//        RegistryConsultationDto registryConsultationDto = RegistryConsultationDto.builder()
//                .documentType(DocumentTypeEnumExclNI.CC)
//                .documentNumber("1000381834")
//                .fistName("Cristian")
//                .secondName("Camilo")
//                .fistLastName("Rojas")
//                .secondLastName("Ase")
//                .sex(SexEnum.M)
//                .dateBirth(LocalDate.of(2003, 3, 9))
//                .age(calculateAge(LocalDate.of(2003, 3, 9)))
//                .build();
//        UserPreRegisterDto user = new UserPreRegisterDto();
//        BeanUtils.copyProperties(registryConsultationDto, userConsultRegistry);
//        BeanUtils.copyProperties(registryConsultationDto, user);
//        Specification<UserConsultRegistry> spec = UserSpecifications.byDocumentNumber(registryConsultationDto.getDocumentNumber());
//        when(userConsultRegistryRepository.findOne(any(spec.getClass()))).thenReturn(Optional.of(userConsultRegistry));
//        service.consultUser(DocumentTypeEnumExclNI.CC,"1000381834");
//    }
//}
