package com.gal.afiliaciones.infrastructure.dto.affiliationtaxidriverindependent;

import com.gal.afiliaciones.infrastructure.dto.EconomicActivityDTO;
import com.gal.afiliaciones.infrastructure.dto.address.AddressDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationindependentvolunteer.DataContributionVolunteerDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AffiliationTaxiDriverIndependentResponseDTO {

    private Long id;

    private String identificationDocumentType;

    private String identificationDocumentNumber;

    private AffiliationTaxiDriverIndependentCreateDTO affiliationTaxiDriverIndependentCreateDTO;

    private AffiliationTaxiDriverIndependentUpdateDTO affiliationTaxiDriverIndependentUpdateDTO;

    private DataContributionVolunteerDTO dataContributionVolunteerDTO;

    private EconomicActivityDTO economicActivity;

    private AddressDTO address;

    private String filedNumber;

    private String stageManagement;

    private String affiliationSubType;

}
