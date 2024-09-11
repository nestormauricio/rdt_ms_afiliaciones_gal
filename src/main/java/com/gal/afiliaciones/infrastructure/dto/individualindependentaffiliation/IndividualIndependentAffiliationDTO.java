package com.gal.afiliaciones.infrastructure.dto.individualindependentaffiliation;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Builder
@Getter
@Setter
@AllArgsConstructor
public class IndividualIndependentAffiliationDTO {

    //Encabezados de trámite
    private String filedNumber;
    private String affiliationStartDate;
    private String affiliationEndDate;

    //General information of the independent worker
    private String identificationDocumentTypeGI;
    private String identificationDocumentNumberGI;
    private String fullNameOrBusinessNameGI;
    private String dateOfBirthGI;
    private String genderGI;
    private String nationalityGI;
    private String currentHealthInsuranceGI;
    private String currentPensionFundGI;
    private String addressGI;
    private String stateOrProvinceGI;
    private String cityOrDistrictGI;
    private String mobileOrLandlineGI;
    private String emailGI;

    //Affiliation or contract information
    private String contractTypeACI;
    private String qualityContractACI;
    private String transportationSupplyACI;
    private String contractStartDateACI;
    private String contractEndDateACI;
    private String numberOfMonthsACI;
    private String establishedWorkShiftACI;
    private String totalContractValueACI;
    private String monthlyContractValueACI;
    private String baseContributionIncomeACI;
    private String activityCarriedACI;
    private String economicActivityCodeACI;
    private String jobPositionACI;
    private String taxiDriverACI;
    private String addressACI;
    private String stateOrProvinceACI;
    private String cityOrDistrictACI;

    //contractor information
    private String identificationDocumentTypeCI;
    private String identificationDocumentNumberCI;
    private String verificationDigitCI;
    private String fullNameOrBusinessNameCI;
    private String economicActivityCodeCI;
    private String addressCI;
    private String stateOrProvinceCI;
    private String cityOrDistrictCI;
    private String mobileOrLandlineCI;
    private String faxCI;
    private String emailCI;

    //Information of the contract signer
    private String identificationDocumentTypeICS;
    private String identificationDocumentNumberICS;
    private String emailICS;

    //ARL
    private String economicActivityCodeARL;
    private String riskClassARL;
    private String feeARL;

}