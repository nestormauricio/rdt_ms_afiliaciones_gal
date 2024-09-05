package com.gal.afiliaciones.infrastructure.dto.affiliationtaxidriverindependent;

import com.gal.afiliaciones.infrastructure.dto.EconomicActivityDTO;
import com.gal.afiliaciones.infrastructure.dto.WorkCenterDTO;
import com.gal.afiliaciones.infrastructure.dto.address.AddressDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AffiliationTaxiDriverIndependentUpdateDTO {

    private Long id;  // ID de la afiliación
    private AddressDTO address;
    private LocalDate startDate;
    private LocalDate endDate;
    private String duration;
    private BigDecimal totalContractValue;
    private BigDecimal monthlyContractValue;
    private BigDecimal baseIncome;
    private String contractType;
    private WorkCenterDTO workCenter;  // DTO para WorkCenter
    private EconomicActivityDTO economicActivity;  // DTO para EconomicActivity

    // Nuevos campos agregados
    private String phone1;  // Primer teléfono de contacto
    private String phone2;  // Segundo teléfono de contacto

}
