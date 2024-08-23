package com.gal.afiliaciones.application.service.affiliationemployerdomesticserviceindependent;

import com.gal.afiliaciones.infrastructure.dto.affiliationemployerdomesticserviceindependent.DocumentsDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerdomesticserviceindependent.DomesticServiceAffiliationStep1DTO;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.Affiliation;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerdomesticserviceindependent.DomesticServiceAffiliationStep2DTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerdomesticserviceindependent.ManagementDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerdomesticserviceindependent.StateAffiliation;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerdomesticserviceindependent.VisualizationPendingPerformDTO;
import com.gal.afiliaciones.infrastructure.dto.alfresco.DocumentBase64;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

public interface AffiliationEmployerDomesticServiceIndependentService {

    VisualizationPendingPerformDTO visualizationPendingPerform();
    Map<String, Object> managementAffiliation(Pageable pageable, String search);
    ManagementDTO management(Long id);
    Affiliation createAffiliationStep1(DomesticServiceAffiliationStep1DTO dto);
    Affiliation createAffiliationStep2(DomesticServiceAffiliationStep2DTO dto);
    Affiliation createAffiliationStep3(Long idAffiliation, MultipartFile document);
    List<DocumentBase64> consultDocument(String id);
    void stateAffiliation(StateAffiliation stateAffiliation) ;
    void sing(String numberDocument, String typeDocument);
    void stateDocuments(List<DocumentsDTO> listDocumentsDTOS, Long idAffiliate);

}
