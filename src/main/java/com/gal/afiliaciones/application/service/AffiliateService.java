package com.gal.afiliaciones.application.service;

import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.domain.model.affiliate.FindAffiliateReqDTO;

import java.util.List;

public interface AffiliateService {
    List<Affiliate> findAffiliationsByTypeAndNumber(String documentType, String documentNumber);
  //  Affiliate getAffiliateByDocument(String documentType, String documentNumber);
    Affiliate createAffiliate(Affiliate affiliate);
    Affiliate findAffiliate(FindAffiliateReqDTO findAffiliateReqDTO);
}
