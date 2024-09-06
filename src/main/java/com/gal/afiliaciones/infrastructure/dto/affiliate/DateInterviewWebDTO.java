package com.gal.afiliaciones.infrastructure.dto.affiliate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DateInterviewWebDTO {

    private Long idOfficial;
    private Boolean onlyAuthorized;
    private LocalDate day;
    private LocalTime hourStart;
    private LocalTime hourEnd;
    private String idAffiliate;
}
