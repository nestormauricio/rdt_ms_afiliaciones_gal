package com.gal.afiliaciones.application.service.workermanagement;

import com.gal.afiliaciones.config.BodyResponseConfig;
import com.gal.afiliaciones.domain.model.affiliationdependent.AffiliationDependent;
import com.gal.afiliaciones.infrastructure.dto.workermanagement.FiltersWorkerManagementDTO;
import com.gal.afiliaciones.infrastructure.dto.workermanagement.WorkerManagementDTO;

import java.util.List;

public interface WorkerManagementService {

    List<WorkerManagementDTO> findWorkersByEmployer(FiltersWorkerManagementDTO filters);
    BodyResponseConfig findDataDependentById(String filedNumber);

}
