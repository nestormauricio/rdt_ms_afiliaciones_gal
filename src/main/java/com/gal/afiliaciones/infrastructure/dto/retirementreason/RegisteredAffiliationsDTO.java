package com.gal.afiliaciones.infrastructure.dto.retirementreason;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegisteredAffiliationsDTO {
    private int riskClass;
    private String ciuuCode;
    private String additionalCode;
    private String description;
    private String economicActivityCode;
    private Boolean typeActivity;
}
