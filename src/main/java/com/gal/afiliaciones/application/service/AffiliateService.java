package com.gal.afiliaciones.application.service;

import com.gal.afiliaciones.domain.model.Affiliate.Affiliate;

public interface AffiliateService {
    Affiliate getAffiliateByDocument(String documentType, String documentNumber);
    Affiliate createAffiliate(Affiliate affiliate);
}
