package com.gal.afiliaciones.application.service.affiliationemployerdomesticserviceindependent;

import com.gal.afiliaciones.domain.model.AffiliationsView;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.Affiliation;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.DataDocumentAffiliate;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerdomesticserviceindependent.*;
import com.gal.afiliaciones.infrastructure.dto.alfresco.DocumentBase64;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

public interface AffiliationEmployerDomesticServiceIndependentService {

    VisualizationPendingPerformDTO visualizationPendingPerform();
    Page<AffiliationsView> managementAffiliation(Pageable pageable, AffiliationsFilterDTO filter);
    ManagementDTO management(String field);
    Affiliation createAffiliationStep1(DomesticServiceAffiliationStep1DTO dto);
    Affiliation createAffiliationStep2(DomesticServiceAffiliationStep2DTO dto);
    Affiliation createAffiliationStep3(Long idAffiliation, MultipartFile document);
    List<DocumentBase64> consultDocument(String id);
    void stateAffiliation(StateAffiliation stateAffiliation) ;
    void stateDocuments(List<DocumentsDTO> listDocumentsDTOS, Long idAffiliate);
    List<DataDocumentAffiliate> findDocuments(Long idAffiliate);
}
