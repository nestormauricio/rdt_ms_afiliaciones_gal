package com.gal.afiliaciones.application.service.affiliationemployerdomesticserviceindependent;

import com.gal.afiliaciones.infrastructure.dto.affiliationemployerdomesticserviceindependent.DomesticServiceAffiliationDTO;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.Affiliation;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerdomesticserviceindependent.ManagementDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerdomesticserviceindependent.VisualizationPendingPerformDTO;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

public interface AffiliationEmployerDomesticServiceIndependentService {

    VisualizationPendingPerformDTO visualizationPendingPerform();
    Map<String, Object> managementAffiliation(Pageable pageable, String search);
    ManagementDTO management(Long id);
    Affiliation createAffiliation(DomesticServiceAffiliationDTO dto, MultipartFile document);
    String consultDocument(String id);
    void stateAffiliation(ManagementDTO managementDTO) ;
    void sing(String numberDocument, String typeDocument);

}
