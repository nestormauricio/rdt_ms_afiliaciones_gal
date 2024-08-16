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

    private Boolean state;
    private String stageManagement;
    private String filedNumber;
    private String dateRequest;

}
