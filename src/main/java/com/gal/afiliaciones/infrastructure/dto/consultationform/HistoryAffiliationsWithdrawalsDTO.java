package com.gal.afiliaciones.infrastructure.dto.consultationform;


import lombok.*;
import lombok.experimental.SuperBuilder;

@Builder
@AllArgsConstructor
@NoArgsConstructor
public class HistoryAffiliationsWithdrawalsDTO {

    private String channel;
    private String updateDate;
    private String affiliationWithdrawal;
    private String employerDocumentNumber;
    private String employerName;
    private String typeOfLinkage;
    private String affiliationStatus;
}
