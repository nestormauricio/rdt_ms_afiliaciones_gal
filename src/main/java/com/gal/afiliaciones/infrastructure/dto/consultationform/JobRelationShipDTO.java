package com.gal.afiliaciones.infrastructure.dto.consultationform;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobRelationShipDTO {

    private String documentNumber;

    private String employerName;

    private String typeOfLinkage;

    private LocalDate linkDate;

    private LocalDate coverageStartDate;

    private LocalDate retirementDate;

    private String affiliationStatus;

    private String paymentStatus;

    private String filedNumber;
}
