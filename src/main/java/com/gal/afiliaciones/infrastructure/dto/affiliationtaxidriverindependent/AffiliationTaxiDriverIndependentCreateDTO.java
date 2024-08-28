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

    private LocalDate dateOfBirth;

    private String nationality;

    private String gender;

    private AddressDTO address;

}
