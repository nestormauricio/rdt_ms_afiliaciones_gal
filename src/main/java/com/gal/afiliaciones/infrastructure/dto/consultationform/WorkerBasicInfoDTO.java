package com.gal.afiliaciones.infrastructure.dto.consultationform;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkerBasicInfoDTO implements InfoConsultDTO {

    private String documentType;
    private String documentNumber;
    private String firstName;
    private String middleName;
    private String lastName;
    private String secondLastName;
    private LocalDate birthDate;
    private String gender;
    private String departmentOfResidence;
    private String cityOfResidence;
    private String fullAddress;
    private String healthProvider;
    private String pensionFund;
    private String phoneNumber1;
    private String phoneNumber2;
    private String email;
    private Boolean isActive;
    private String typeInfo;
    private String affiliateNumber;
}