package com.gal.afiliaciones.application.service.affiliationindependentvolunteer;

import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.Affiliation;
import com.gal.afiliaciones.infrastructure.dto.affiliationindependentvolunteer.AffiliationIndependentVolunteerStep1DTO;

public interface AffiliationIndependentVolunteerService {

    Affiliation createAffiliationStep1(AffiliationIndependentVolunteerStep1DTO dto);

}
