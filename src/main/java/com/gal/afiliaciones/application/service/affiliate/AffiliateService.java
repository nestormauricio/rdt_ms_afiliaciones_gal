package com.gal.afiliaciones.application.service.affiliate;

import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.domain.model.affiliate.FindAffiliateReqDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliate.DataStatusAffiliationDTO;

import java.util.List;

public interface AffiliateService {

  List<Affiliate> findAffiliationsByTypeAndNumber(String documentType, String documentNumber);
    Affiliate createAffiliate(Affiliate affiliate);
    Affiliate findAffiliate(FindAffiliateReqDTO findAffiliateReqDTO);
    List<Affiliate> findAll();
    String findLastConsecutive(String prefix);
    List<DataStatusAffiliationDTO> getDataStatusAffiliations(String numberDocument, String typeDocument);
    void sing(String numberDocument, String typeDocument);

}
