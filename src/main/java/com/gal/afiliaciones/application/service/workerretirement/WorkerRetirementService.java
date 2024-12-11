package com.gal.afiliaciones.application.service.workerretirement;

import com.gal.afiliaciones.infrastructure.dto.workerretirement.DataWorkerRetirementDTO;

public interface WorkerRetirementService {

    DataWorkerRetirementDTO consultWorker(String documentType, String documentNumber, Long idUser, String subType);
    String retirementWorker(DataWorkerRetirementDTO dataWorkerRetirementDTO);

}
