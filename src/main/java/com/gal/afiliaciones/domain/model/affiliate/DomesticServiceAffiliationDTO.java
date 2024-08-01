package com.gal.afiliaciones.domain.model.affiliate;

import com.gal.afiliaciones.domain.model.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DomesticServiceAffiliationDTO {

    private Affiliate affiliate;
    private User usuario;
    private User userLegalRepresentative;
    private MainOffice mainOffice;
    private WorkCenter workCenter;

}
