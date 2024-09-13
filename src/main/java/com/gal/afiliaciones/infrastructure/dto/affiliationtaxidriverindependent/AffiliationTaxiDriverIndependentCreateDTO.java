package com.gal.afiliaciones.infrastructure.dto.affiliationtaxidriverindependent;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AffiliationTaxiDriverIndependentCreateDTO {

    private Long affiliationId;

    // Datos de identificación del contratante
    private String identificationDocumentTypeContractor;
    private String identificationDocumentNumberContractor;
    private String dv;
    private String companyName;

    // Datos del representante legal
    private String identificationDocumentTypeLegalRepresentative;
    private String identificationDocumentNumberContractorLegalRepresentative;
    private String legalRepFirstName;
    private String legalRepSecondName;
    private String legalRepSurname;
    private String legalRepSecondSurname;

    private String emailContractor;
    private String currentARL;

    // Información del trabajador
    private String identificationDocumentType;
    private String identificationDocumentNumber;
    private String firstNameIndependentWorker;
    private String secondNameIndependentWorker;
    private String surnameIndependentWorker;
    private String secondSurnameIndependentWorker;
    private LocalDate dateOfBirthIndependentWorker;
    private int age;
    private String nationalityIndependentWorker;
    private String gender;
    private String otherGender;
    private String pensionFundAdministrator;
    private Boolean isForeignPension;
    private String healthPromotingEntity;

    // Dirección
    private Long idDepartmentIndependentWorker;
    private Long idCityIndependentWorker;
    private String addressIndependentWorker;
    private Long idMainStreetIndependentWorker;
    private Long idNumberMainStreetIndependentWorker;
    private Long idLetter1MainStreetIndependentWorker;
    private Boolean isBisIndependentWorker;
    private Long idLetter2MainStreetIndependentWorker;
    private Long idCardinalPointMainStreetIndependentWorker;
    private Long idNumber1SecondStreetIndependentWorker;
    private Long idLetterSecondStreetIndependentWorker;
    private Long idNumber2SecondStreetIndependentWorker;
    private Long idCardinalPoint2IndependentWorker;
    private Long idHorizontalProperty1IndependentWorker;
    private Long idNumberHorizontalProperty1IndependentWorker;
    private Long idHorizontalProperty2IndependentWorker;
    private Long idNumberHorizontalProperty2IndependentWorker;
    private Long idHorizontalProperty3IndependentWorker;
    private Long idNumberHorizontalProperty3IndependentWorker;
    private Long idHorizontalProperty4IndependentWorker;
    private Long idNumberHorizontalProperty4IndependentWorker;

    private String phone1;
    private String phone2;
    private String emailIndependentWorker;
    private String occupation;

}
