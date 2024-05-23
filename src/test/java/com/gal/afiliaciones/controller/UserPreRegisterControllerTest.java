//package com.gal.afiliaciones.controller;
//
//import com.gal.afiliaciones.application.service.IUserRegisterService;
//import com.gal.afiliaciones.domain.model.User;
//import com.gal.afiliaciones.domain.model.UserConsultRegistry;
//import com.gal.afiliaciones.infrastructure.controller.usuarios.GlobalExceptionHandler;
//import com.gal.afiliaciones.infrastructure.controller.usuarios.UserPreRegisterController;
//import com.gal.afiliaciones.infrastructure.dao.repository.IUserConsultRegistryRepository;
//import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
//import com.gal.afiliaciones.infrastructure.dao.repository.specifications.UserSpecifications;
//import com.gal.afiliaciones.infrastructure.dto.RegistryConsultationDto;
//import com.gal.afiliaciones.infrastructure.dto.UserPreRegisterDto;
//import com.gal.afiliaciones.infrastructure.enums.DocumentTypeEnumExclNI;
//import com.gal.afiliaciones.infrastructure.enums.NationalityEnum;
//import com.gal.afiliaciones.infrastructure.enums.SexEnum;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.Mockito;
//import org.mockito.MockitoAnnotations;
//import org.springframework.beans.BeanUtils;
//import org.springframework.data.jpa.domain.Specification;
//import org.springframework.http.ResponseEntity;
//
//import java.time.LocalDate;
//import java.util.Optional;
//
//import static com.gal.afiliaciones.application.service.impl.UserPreRegisterServiceImpl.calculateAge;
//import static org.junit.jupiter.api.Assertions.assertEquals;
//import static org.junit.jupiter.api.Assertions.assertNotNull;
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.Mockito.when;
//
//
//public class UserPreRegisterControllerTest {
//
//    @Mock
//    private IUserRegisterService iUserRegisterService;
//    @Mock
//    private IUserPreRegisterRepository iUserPreRegisterRepository;
//    @Mock
//    private GlobalExceptionHandler globalExceptionHandler;
//    @Mock
//    private IUserConsultRegistryRepository iUserConsultRegistryRepository;
//    @InjectMocks
//    private UserPreRegisterController userPreRegisterController;
//    @BeforeEach
//    void setUp() {
//        MockitoAnnotations.openMocks(this);
//    }
//    @Test
//    void preRegister(){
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
//        userPreRegisterController.registerUser(userPreRegisterDto);
//    }
//
//    @Test
//    void testRegisterUserException() {
//        // Arrange
//        UserPreRegisterDto userPreRegisterDto = createUserPreRegisterDto();
//        IllegalStateException illegalStateException = new IllegalStateException("error message");
//        when(iUserRegisterService.userPreRegister(userPreRegisterDto)).thenThrow(illegalStateException);
//        when(globalExceptionHandler.handleIllegalStateException(illegalStateException)).thenReturn(ResponseEntity.badRequest().build());
//
//        // Act
//        ResponseEntity<?> responseEntity = userPreRegisterController.registerUser(userPreRegisterDto);
//
//        // Assert
//        assertNotNull(responseEntity);
//        assertEquals(400, responseEntity.getStatusCodeValue());
//    }
//
//    private UserPreRegisterDto createUserPreRegisterDto() {
//        return UserPreRegisterDto.builder()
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
//    }
//    @Test
//    void testConsultException() {
//        // Arrange
//        String documentNumber = "1000381834";
//        IllegalStateException illegalStateException = new IllegalStateException("error message");
//        when(iUserRegisterService.consultUser(DocumentTypeEnumExclNI.CC,documentNumber)).thenThrow(illegalStateException);
//        when(globalExceptionHandler.handleIllegalStateException(illegalStateException)).thenReturn(ResponseEntity.badRequest().build());
//
//        // Act
//        ResponseEntity<?> responseEntity = userPreRegisterController.consultUser(DocumentTypeEnumExclNI.CC,documentNumber);
//
//        // Assert
//        assertNotNull(responseEntity);
//        assertEquals(400, responseEntity.getStatusCodeValue());
//    }
//    @Test
//    void testConsult() {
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
//        when(iUserPreRegisterRepository.findOne(any(spec.getClass()))).thenReturn(Optional.of(user));
//        iUserRegisterService.consultUser(DocumentTypeEnumExclNI.CC,"1000381834");
//        userPreRegisterController.consultUser(userPreRegisterDto.getDocumentType(),userPreRegisterDto.getDocumentNumber());
//    }
//    @Test
//    void testConsultRegistry() {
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
//        when(iUserConsultRegistryRepository.findOne(any(spec.getClass()))).thenReturn(Optional.of(user));
//        iUserRegisterService.consultUser(DocumentTypeEnumExclNI.CC,"1000381834");
//        userPreRegisterController.consultUser(registryConsultationDto.getDocumentType(),registryConsultationDto.getDocumentNumber());
//    }
//}