package com.gal.afiliaciones.infrastructure.dao.repository.affiliationtaxidriverindependent;

import com.gal.afiliaciones.domain.model.UserMain;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;

import java.util.Optional;

public interface AffiliationTaxiDriverIndependentDAO {

    Affiliate createAffiliation(Affiliate affiliate);

    Optional<UserMain> findPreloadedData(String identificationType, String identification);

}
