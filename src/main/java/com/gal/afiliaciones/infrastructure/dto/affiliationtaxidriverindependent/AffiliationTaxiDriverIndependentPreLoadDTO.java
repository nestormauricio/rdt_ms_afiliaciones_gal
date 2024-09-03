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

    private String legalRepCompanyName;

    private String legalRepFirstName;

    private String legalRepSecondName;

    private String legalRepSurname;

    private String legalRepSecondSurname;

    private String legalRepEmail;

    private String legalRepIdentificationType;

    private String legalRepIdentificationNumber;

    private String verificationDigit;

    private String companyName;

    private String currentARL;

}
