package com.gal.afiliaciones.infrastructure.dto.affiliationtaxidriverindependent;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AffiliationTaxiDriverContractResponseDTO {

    private WorkCenterAddressDTO workCenter;
    private LocalDate contractStartDate;
    private LocalDate contractEndDate;
    private String contractDuration;
    private BigDecimal contractTotalValue;
    private BigDecimal contractMonthlyValue;
    private BigDecimal contractIbcValue;
    private String codeMainEconomicActivity;

}
