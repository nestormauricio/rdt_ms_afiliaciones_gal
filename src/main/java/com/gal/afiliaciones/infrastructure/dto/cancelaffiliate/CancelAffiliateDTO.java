package com.gal.afiliaciones.infrastructure.dto.cancelaffiliate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CancelAffiliateDTO {
    private Long id;
    private String documentType;
    private String documentNumber;
    private String firstName;
    private String secondName;
    private String surname;
    private String secondSurname;
    private LocalDateTime affiliationDate;
    private String filedNumber;
    private String typeLinkage;
    private String observation;
}
