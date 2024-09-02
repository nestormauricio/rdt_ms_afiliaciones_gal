package com.gal.afiliaciones.application.service.affiliationindependentvolunteer;

import com.gal.afiliaciones.domain.model.affiliate.Danger;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.Affiliation;
import com.gal.afiliaciones.infrastructure.dto.affiliationindependentvolunteer.AffiliationIndependentVolunteerStep1DTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationindependentvolunteer.AffiliationIndependentVolunteerStep2DTO;

public interface AffiliationIndependentVolunteerService {

    Affiliation createAffiliationStep1(AffiliationIndependentVolunteerStep1DTO dto);
    Danger createAffiliationStep2(AffiliationIndependentVolunteerStep2DTO dto);

}
