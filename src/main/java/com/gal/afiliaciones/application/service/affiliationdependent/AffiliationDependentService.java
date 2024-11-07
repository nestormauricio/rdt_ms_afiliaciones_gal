package com.gal.afiliaciones.application.service.affiliationdependent;

import com.gal.afiliaciones.domain.model.BondingTypeDependent;
import com.gal.afiliaciones.infrastructure.dto.affiliationdependent.DependentWorkerDTO;

import java.util.List;

public interface AffiliationDependentService {

    List<BondingTypeDependent> findAll();
    DependentWorkerDTO consultUser(String documentType, String documentNumber);

}
