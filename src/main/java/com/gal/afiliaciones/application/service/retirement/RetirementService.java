package com.gal.afiliaciones.application.service.retirement;

import com.gal.afiliaciones.config.BodyResponseConfig;
import com.gal.afiliaciones.infrastructure.dto.workerretirement.DataWorkerRetirementDTO;

public interface RetirementService {

    BodyResponseConfig<DataWorkerRetirementDTO> consultWorker(String documentType, String documentNumber, Long idUser, String subType);
    String retirementWorker(DataWorkerRetirementDTO dataWorkerRetirementDTO);
    Boolean cancelRetirementWorker(Long idAffiliation);

}
