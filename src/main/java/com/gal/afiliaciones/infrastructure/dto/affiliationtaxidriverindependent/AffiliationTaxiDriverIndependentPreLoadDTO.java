package com.gal.afiliaciones.infrastructure.dto.affiliationtaxidriverindependent;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AffiliationTaxiDriverIndependentPreLoadDTO {

    private String identificationDocumentType;

    private String identificationDocumentNumber;

    private String verificationDigit;

    private String companyName;

    private String firstName;

    private String secondName;

    private String surname;

    private String secondSurname;

    private String email;

    private String currentARL;

}
