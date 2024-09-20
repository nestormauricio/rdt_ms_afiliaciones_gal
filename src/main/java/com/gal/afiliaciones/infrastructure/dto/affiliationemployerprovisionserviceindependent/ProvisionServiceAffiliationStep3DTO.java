package com.gal.afiliaciones.infrastructure.dto.affiliationemployerprovisionserviceindependent;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProvisionServiceAffiliationStep3DTO {

    private Long id;
    private ContractSignatureDTO contractSignature;
    private ContributionDTO contribution;

}
