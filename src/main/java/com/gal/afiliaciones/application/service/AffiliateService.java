package com.gal.afiliaciones.application.service;

import com.gal.afiliaciones.domain.model.Affiliate.Affiliate;


import java.util.Optional;

public interface AffiliateService {
    Optional<Affiliate> getAffiliateById(String id);
    Affiliate createAffiliate(Affiliate affiliate);
}
