package com.gal.afiliaciones.application.service.affiliationemployerdomesticserviceindependent;

import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.Affiliation;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerdomesticserviceindependent.AffiliationEmployerDomesticServiceIndependentDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerdomesticserviceindependent.ManagementDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerdomesticserviceindependent.VisualizationPendingPerformDTO;
import org.springframework.data.domain.Pageable;

import java.util.Map;

public interface AffiliationEmployerDomesticServiceIndependentService {

    VisualizationPendingPerformDTO visualizationPendingPerform();
    Map<String, Object> managementAffiliation(Pageable pageable, String search);
    ManagementDTO management(ManagementDTO managementDTO);
    Affiliation createAffiliation(AffiliationEmployerDomesticServiceIndependentDTO dto);
    void rejectDocuments(ManagementDTO managementDTO) ;
    void acceptDocuments(ManagementDTO managementDTO) ;
    void sing(ManagementDTO managementDTO);

}
