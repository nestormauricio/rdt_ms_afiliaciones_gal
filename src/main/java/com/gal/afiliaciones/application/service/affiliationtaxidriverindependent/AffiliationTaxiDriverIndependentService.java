package com.gal.afiliaciones.application.service.affiliationtaxidriverindependent;

import com.gal.afiliaciones.infrastructure.dto.affiliationtaxidriverindependent.AffiliationTaxiDriverIndependentCreateDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationtaxidriverindependent.AffiliationTaxiDriverIndependentPreLoadDTO;

import java.util.Optional;

public interface AffiliationTaxiDriverIndependentService {

    Optional<AffiliationTaxiDriverIndependentPreLoadDTO> preloadAffiliationData(String identificationType, String identification);

    void createAffiliation(AffiliationTaxiDriverIndependentCreateDTO affiliationTaxiDriverIndependentCreateDTO);

}
