package com.gal.afiliaciones.infrastructure.dto.affiliationemployerprovisionserviceindependent;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProvisionServiceAffiliationStep2DTO {
    private AddressWorkDataCenterDTO addressWorkDataCenterDTO;
    private ContractorDataStep2DTO contractorDataStep2DTO;
    private EconomicActivityStep2 economicActivityStep2;
}
