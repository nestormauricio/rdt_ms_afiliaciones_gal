package com.gal.afiliaciones.infrastructure.dto.employeeupdateinfo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.NotNull;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateInfoEmployeeIndependentRequest {

    private Long id;
    private String filedNumer;

    private String typeIdentification;
    private String identification;

    @NotNull
    private String department;
    @NotNull
    private String city;
    @NotNull
    private String mainStreet;

    private String mainStreetLetter1;
    private boolean bis;
    private String mainStreetLetter2;
    private String mainStreetDirection;

    @NotNull
    private Long idNum1SecondStreet;
    private Long idLetterSecondStreet;
    @NotNull
    private Long idNum2SecondStreet;
    private Long idCardinalPoint2;

    @NotNull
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
    @NotNull
    private String primaryPhone;
    private String secondaryPhone;

    @NotNull
    private String email;
    @NotNull
    private String healthPromoterEntity;
    @NotNull
    private String pensionFund;
}
