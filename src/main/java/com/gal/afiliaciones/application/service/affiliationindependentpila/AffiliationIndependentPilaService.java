package com.gal.afiliaciones.application.service.affiliationindependentpila;

import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.Affiliation;
import com.gal.afiliaciones.infrastructure.dto.novelty.NoveltyIndependentRequestDTO;

public interface AffiliationIndependentPilaService {

    Affiliation createAffiliationProvisionServicePila(NoveltyIndependentRequestDTO dto);
    Affiliation createAffiliationTaxiDriverPila(NoveltyIndependentRequestDTO dto);
    Affiliation createAffiliationCouncillorPila(NoveltyIndependentRequestDTO dto);
    Affiliation createAffiliationVolunteerPila(NoveltyIndependentRequestDTO dto);

}
