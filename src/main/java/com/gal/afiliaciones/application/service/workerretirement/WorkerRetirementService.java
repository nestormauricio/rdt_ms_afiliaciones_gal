package com.gal.afiliaciones.application.service.workerretirement;

import com.gal.afiliaciones.config.BodyResponseConfig;
import com.gal.afiliaciones.domain.model.affiliate.RetirementReason;
import com.gal.afiliaciones.infrastructure.dto.workerretirement.DataWorkerRetirementDTO;

public interface WorkerRetirementService {

    BodyResponseConfig consultWorker(String documentType, String documentNumber, Long idUser, String subType);
    String retirementWorker(DataWorkerRetirementDTO dataWorkerRetirementDTO);
    Boolean cancelRetirementWorker(Long idAffiliation);

}
