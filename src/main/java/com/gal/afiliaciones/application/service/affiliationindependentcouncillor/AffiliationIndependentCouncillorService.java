package com.gal.afiliaciones.application.service.affiliationindependentcouncillor;

import com.gal.afiliaciones.domain.model.Occupation;
import com.gal.afiliaciones.infrastructure.dto.affiliationindependentcouncillor.AffiliationCouncillorStep1DTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationtaxidriverindependent.AffiliationTaxiDriverIndependentCreateDTO;

import java.util.List;

public interface AffiliationIndependentCouncillorService {

    AffiliationCouncillorStep1DTO createAffiliationStep1(AffiliationCouncillorStep1DTO dto);
    List<Occupation> findOccupationsCouncillor();

}
