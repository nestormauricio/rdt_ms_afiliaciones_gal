package com.gal.afiliaciones.infrastructure.dto.affiliationemployerprovisionserviceindependent;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProvisionServiceAffiliationStep2DTO {
    private Long id;
    private AddressWorkDataCenterDTO addressWorkDataCenterDTO;
    private ContractorDataStep2DTO contractorDataStep2DTO;
    private List<EconomicActivityStep2> economicActivityStep2;
}
