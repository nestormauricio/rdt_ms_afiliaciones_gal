package com.gal.afiliaciones.infrastructure.dto.affiliate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DataStatusAffiliationDTO {

    private String affiliationStatus;
    private String stageManagement;
    private String filedNumber;
    private String dateRequest;
    private String typeAffiliation;
    private String affiliationSubType;

}
