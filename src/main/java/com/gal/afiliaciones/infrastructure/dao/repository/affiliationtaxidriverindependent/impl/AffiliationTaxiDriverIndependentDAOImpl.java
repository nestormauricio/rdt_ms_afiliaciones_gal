package com.gal.afiliaciones.infrastructure.dao.repository.affiliationtaxidriverindependent.impl;

import com.gal.afiliaciones.domain.model.UserMain;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliationtaxidriverindependent.AffiliationTaxiDriverIndependentDAO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class AffiliationTaxiDriverIndependentDAOImpl implements AffiliationTaxiDriverIndependentDAO {

    private final IUserPreRegisterRepository iUserPreRegisterRepository;
    private final AffiliateRepository affiliateRepository;

    @Override
    public Affiliate createAffiliation(Affiliate affiliate) {
        return affiliateRepository.save(affiliate);
    }

    @Override
    public Optional<UserMain> findPreloadedData(String identificationType, String identification) {
        return iUserPreRegisterRepository.findByIdentificationTypeAndIdentification(identificationType, identification);
    }

}
