package com.gal.afiliaciones.application.service.observationsaffiliation.impl;

import com.gal.afiliaciones.application.service.observationsaffiliation.ObservationsAffiliationService;
import com.gal.afiliaciones.domain.model.ObservationsAffiliation;
import com.gal.afiliaciones.infrastructure.dao.repository.observationsaffiliation.ObservationsAffiliationRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.ObservationsAffiliationSpecifications;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ObservationsAffiliationServiceImpl implements ObservationsAffiliationService {

    private final ObservationsAffiliationRepository observationsAffiliationRepository;

    @Override
    public ObservationsAffiliation create(String observation, String filedNumber) {

        ObservationsAffiliation observationsAffiliation =  new ObservationsAffiliation();
        observationsAffiliation.setObservations(observation);
        observationsAffiliation.setFiledNumber(filedNumber);
        observationsAffiliation.setDate(LocalDateTime.now());
        return observationsAffiliationRepository.save(observationsAffiliation);
    }

    @Override
    public List<ObservationsAffiliation> findByFiledNumber(String filedNumber) {

        Specification<ObservationsAffiliation> spec = ObservationsAffiliationSpecifications.findByNumberFiled(filedNumber);
        return observationsAffiliationRepository.findAll(spec);
    }
}
