package com.gal.afiliaciones.infrastructure.dto.affiliationemployerdomesticserviceindependent;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.gal.afiliaciones.infrastructure.dto.address.AddressDTO;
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

    private Long id;
    private String identificationDocumentType;
    private String identificationDocumentNumber;
    private String personType;
    private String firstName;
    private String secondName;
    private String surname;
    private String secondSurname;
    private LocalDate dateOfBirth;
    private String age;
    private String gender;
    private String nationality;
    private String healthPromotingEntity;
    private String pensionFundAdministrator;
    private String department;
    private String cityMunicipality;
    private AddressDTO address;
    private String secondaryPhone1;
    private String secondaryPhone2;
    private String secondaryEmail;

}
