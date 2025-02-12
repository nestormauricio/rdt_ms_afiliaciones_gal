package com.gal.afiliaciones.infrastructure.dto.consultationform;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HeadquartersAffiliationDTO {

    private String branch;

    private Long branchId;

    private Long department;

    private Long cityOrMunicipality;

    private String fullAddress;
}