package com.gal.afiliaciones.infrastructure.dto;


import com.gal.afiliaciones.infrastructure.dto.address.AddressDTO;
import com.gal.afiliaciones.infrastructure.utils.Constant;

import jakarta.persistence.Column;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserPreRegisterDto {
    private String identificationType;
    @Size(max = 16, message = Constant.VALIDATION_ADDRESS)
    @NotBlank(message = Constant.NULL_FIELD)
    private String identification;
    @NotBlank(message = Constant.NULL_FIELD)
    private String firstName;
    private String secondName;
    @NotBlank(message = Constant.NULL_FIELD)
    private String surname;
    private String secondSurname;
    @NotNull(value = Constant.NULL_FIELD)
    private LocalDate dateBirth;
    private int age;
    private String sex;
    @Size(max = 50, message = Constant.VALIDATION_OTHER_SEX)
    private String otherSex;
    private String nationality;
    private String address;
    @NotNull(value = Constant.NULL_FIELD)
    private String phoneNumber;
    private Long phone2;
    @NotBlank(message = Constant.NULL_FIELD)
    @Size(max = 100, message = Constant.VALIDATION_EMAIL)
    private String email;
    private Long idMainStreet;
    private Long idNumberMainStreet;
    private Long idLetter1MainStreet;
    private Boolean isBis;
    private Long idLetter2MainStreet;
    private Long idCardinalPointMainStreet;
    private Long idNum1SecondStreet;
    private Long idLetterSecondStreet;
    private Long idNum2SecondStreet;
    private Long idCardinalPoint2;
    private Long idHorizontalProperty1;
    private Long idNumHorizontalProperty1;
    private Long idHorizontalProperty2;
    private Long idNumHorizontalProperty2;
    private Long idHorizontalProperty3;
    private Long idNumHorizontalProperty3;
    private Long idHorizontalProperty4;
    private Long idNumHorizontalProperty4;
}
