package com.gal.afiliaciones.application.service.affiliationindependentcouncillor;

import com.gal.afiliaciones.domain.model.Occupation;
import com.gal.afiliaciones.infrastructure.dto.affiliationtaxidriverindependent.AffiliationTaxiDriverIndependentCreateDTO;

import java.util.List;

public interface AffiliationIndependentCouncillorService {

    AffiliationTaxiDriverIndependentCreateDTO createAffiliationStep1(AffiliationTaxiDriverIndependentCreateDTO dto);
    List<Occupation> findOccupationsCouncillor();

}
