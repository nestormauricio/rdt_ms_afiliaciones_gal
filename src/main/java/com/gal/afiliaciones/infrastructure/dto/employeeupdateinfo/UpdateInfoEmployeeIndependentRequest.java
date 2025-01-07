package com.gal.afiliaciones.infrastructure.dto.employeeupdateinfo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateInfoEmployeeIndependentRequest {

    private Long id;
    private String filedNumer;


    private String department;
    private String city;
    private String mainStreet;
    private String mainStreetLetter1;
    private boolean bis;
    private String mainStreetLetter2;
    private String mainStreetDirection;

    private Long idNum1SecondStreet;
    private Long idLetterSecondStreet;
    private Long idNum2SecondStreet;
    private Long idCardinalPoint2;

    private String mainStreetNumber;
    private String mainStreetNumberDirection;
    private Long additionalHorizontalProperty1;
    private Long additionalHorizontalProperty1Number;
    private Long additionalHorizontalProperty2;
    private Long additionalHorizontalProperty2Number;
    private Long additionalHorizontalProperty3;
    private Long additionalHorizontalProperty3Number;
    private Long additionalHorizontalProperty4;
    private Long additionalHorizontalProperty4Number;
    private String fullAddress;
    private String primaryPhone;
    private String secondaryPhone;
    private String email;
    private String confirmEmail;
    private String healthPromoterEntity;
    private String pensionFund;
}
