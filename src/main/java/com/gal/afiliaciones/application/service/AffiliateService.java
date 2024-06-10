package com.gal.afiliaciones.application.service;

import com.gal.afiliaciones.domain.model.Affiliate.Affiliate;


import java.util.Optional;

public interface AffiliateService {
    Optional<Affiliate> getAffiliateByDocument(String documentType, String documentNumber);
    Affiliate createAffiliate(Affiliate affiliate);
}
