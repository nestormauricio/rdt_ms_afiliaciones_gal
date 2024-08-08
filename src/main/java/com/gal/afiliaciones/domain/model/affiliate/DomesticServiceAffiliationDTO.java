package com.gal.afiliaciones.domain.model.affiliate;

import com.gal.afiliaciones.infrastructure.dto.address.AddressDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerdomesticserviceindependent.AffiliationEmployerDomesticServiceIndependentDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerdomesticserviceindependent.EconomicActivityDomesticService;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DomesticServiceAffiliationDTO {

    // Economic activities
    private EconomicActivityDomesticService economicActivity;
    // Basic information
    private Boolean isRuralZoneEmployer;
    private String departmentEmployer;
    private String municipalityEmployer;
    private AddressDTO addressEmployer;
    private String phone1;
    private String phone2;
    private String email;
    // Legal representative information
    private AffiliationEmployerDomesticServiceIndependentDTO userLegalRepresentative;

}
