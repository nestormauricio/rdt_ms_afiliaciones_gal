package com.gal.afiliaciones.infrastructure.dto.affiliationtaxidriverindependent;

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
public class AffiliationTaxiDriverIndependentCreateDTO {

    private String identificationDocumentType;

    private String identificationDocumentNumber;

    private String companyName;

    private String firstName;

    private String secondName;

    private String surname;

    private String secondSurname;

    private String email;

    private String currentARL;

    private String healthPromotingEntity;

    private String pensionFundAdministrator;

    private Boolean isForeignPension;

    private LocalDate dateOfBirth;

    private String nationality;

    private String gender;

    private String department;

    private String cityMunicipality;

    private Boolean isRuralZone;

    private String address;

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

    private String phone1;

    private String phone2;

    private String occupation;

}
