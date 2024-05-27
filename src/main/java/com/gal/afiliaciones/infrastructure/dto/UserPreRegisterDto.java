package com.gal.afiliaciones.infrastructure.dto;

import com.gal.afiliaciones.infrastructure.enums.NationalityEnum;
import com.gal.afiliaciones.infrastructure.enums.SexEnum;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import com.gal.afiliaciones.validate.NumberLength;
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
    private SexEnum sex;
    @Size(max = 50, message = Constant.VALIDATION_OTHER_SEX)
    private String otherSex;
    private NationalityEnum nationality;
    @NotBlank(message = Constant.NULL_FIELD)
    @Size(max = 200, message = Constant.VALIDATION_ADDRESS)
    private String address;
    @NotNull(value = Constant.NULL_FIELD)
    private String phoneNumber;
    private Long phone2;
    @NotBlank(message = Constant.NULL_FIELD)
    @Size(max = 100, message = Constant.VALIDATION_EMAIL)
    private String email;
}
