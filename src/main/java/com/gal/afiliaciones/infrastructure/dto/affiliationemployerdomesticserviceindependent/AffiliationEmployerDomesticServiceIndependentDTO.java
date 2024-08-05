package com.gal.afiliaciones.infrastructure.dto.affiliationemployerdomesticserviceindependent;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AffiliationEmployerDomesticServiceIndependentDTO {

    private String identificationDocumentType;
    private String identificationDocumentNumber;
    private String personType;
    private String firstName;
    private String middleName;
    private String lastName;
    private String secondLastName;
    private LocalDate dateOfBirth;
    private String age;
    private String gender;
    private String nationality;
    private String healthPromotingEntity;
    private String pensionFundAdministrator;
    private String phone1;
    private String phone2;
    private String email;
    private String department;
    private String cityMunicipality;
    private String address;
    private String secondaryPhone1;
    private String secondaryPhone2;
    private String secondaryEmail;
    private String filedNumber;
    private String dateRequest;
    private String typeAffiliation;
    private String stageManagement;

}
