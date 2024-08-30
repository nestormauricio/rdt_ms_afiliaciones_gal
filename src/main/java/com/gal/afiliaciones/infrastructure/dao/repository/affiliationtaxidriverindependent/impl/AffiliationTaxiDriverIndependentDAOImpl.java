package com.gal.afiliaciones.infrastructure.dao.repository.affiliationtaxidriverindependent.impl;

import com.gal.afiliaciones.domain.model.UserMain;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.Affiliation;
import com.gal.afiliaciones.infrastructure.dao.repository.IAffiliationEmployerDomesticServiceIndependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliationtaxidriverindependent.AffiliationTaxiDriverIndependentDAO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class AffiliationTaxiDriverIndependentDAOImpl implements AffiliationTaxiDriverIndependentDAO {

    private final IUserPreRegisterRepository iUserPreRegisterRepository;
    private final IAffiliationEmployerDomesticServiceIndependentRepository affiliationTaxiDriverIndependentRepository;

    @Override
    public Affiliation createAffiliation(Affiliation affiliation) {
        return affiliationTaxiDriverIndependentRepository.save(affiliation);
    }

    @Override
    public Optional<UserMain> findPreloadedData(String identificationType, String identification) {
        return iUserPreRegisterRepository.findByIdentificationTypeAndIdentification(identificationType, identification);
    }

    @Override
    public Optional<Affiliation> updateAffiliation(Affiliation affiliation) {
        return Optional.of(affiliationTaxiDriverIndependentRepository.save(affiliation));
    }

    @Override
    public Optional<Affiliation> findAffiliationById(Long id) {
        return affiliationTaxiDriverIndependentRepository.findById(id);
    }

}
