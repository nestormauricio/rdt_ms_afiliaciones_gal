package com.gal.afiliaciones.controller;

import com.gal.afiliaciones.application.service.IUserRegisterService;
import com.gal.afiliaciones.domain.model.User;
import com.gal.afiliaciones.infrastructure.controller.usuarios.GlobalExceptionHandler;
import com.gal.afiliaciones.infrastructure.controller.usuarios.UserPreRegisterController;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
import com.gal.afiliaciones.infrastructure.dto.UserPreRegisterDto;
import com.gal.afiliaciones.infrastructure.enums.DocumentTypeEnumExclNI;
import com.gal.afiliaciones.infrastructure.enums.NationalityEnum;
import com.gal.afiliaciones.infrastructure.enums.SexEnum;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.beans.BeanUtils;

import java.time.LocalDate;

import static com.gal.afiliaciones.application.service.impl.UserPreRegisterServiceImpl.calculateAge;


public class UserPreRegisterControllerTest {

    @Mock
    private IUserRegisterService iUserRegisterService;
    @Mock
    private IUserPreRegisterRepository iUserPreRegisterRepository;
    @Mock
    private GlobalExceptionHandler globalExceptionHandler;
    @InjectMocks
    private UserPreRegisterController userPreRegisterController;
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }
    @Test
    void preRegister(){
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
        userPreRegisterController.registerUser(userPreRegisterDto);
    }
}